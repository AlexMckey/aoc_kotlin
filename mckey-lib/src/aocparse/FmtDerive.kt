package aocparse

import pos.PosXY
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.KType
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.primaryConstructor

/**
 * Runtime Layer 2: `@Fmt("…")` / [Parse.fmt] → compiled parse steps.
 */
internal object FmtDerive {

    private sealed class Step {
        class Effect(val run: (Cursor) -> Parsed<Unit>) : Step()
        class Bind(val idx: Int, val run: (Cursor) -> Parsed<Any?>) : Step()
    }

    fun tryOf(cls: KClass<*>): Parse<*>? {
        if (cls.java.isEnum) return null
        if (cls.isSealed) return null
        val ctor = cls.primaryConstructor ?: return null
        val params = ctor.parameters.filter { it.kind == KParameter.Kind.VALUE }
        if (params.isEmpty()) return null
        val fmtAnn = cls.findAnnotation<Fmt>()
        val template = fmtAnn?.template
            ?: if (cls.isData && params.size == 1) {
                val name = params[0].name ?: return null
                "{$name}"
            } else return null
        val margin = fmtAnn?.margin ?: false
        return buildUntyped(cls, ctor, params, template, margin)
    }

    fun <T : Any> build(klass: KClass<T>, template: String, margin: Boolean = false): Parse<T> {
        val ctor = klass.primaryConstructor
            ?: error("Parse.fmt: no primary constructor for ${klass.simpleName}")
        val params = ctor.parameters.filter { it.kind == KParameter.Kind.VALUE }
        @Suppress("UNCHECKED_CAST")
        return buildUntyped(klass, ctor, params, template, margin) as Parse<T>
    }

    private fun buildUntyped(
        cls: KClass<*>,
        ctor: KFunction<Any>,
        params: List<KParameter>,
        template: String,
        margin: Boolean,
    ): Parse<Any> {
        val typeName = cls.simpleName ?: cls.toString()
        if (margin && !Template.hasMarginMarker(template)) {
            error("@Fmt for $typeName: margin = true requires a | margin marker on at least one line")
        }
        val labels = params.map { it.name ?: error("Parse.fmt: unnamed parameter on $typeName") }
        val items = try {
            Template.parse(template, margin)
        } catch (e: IllegalStateException) {
            error("@Fmt template error for $typeName: ${e.message}")
        }

        FmtCheck.validateFieldNames(items, labels.toSet(), typeName)
        val nameToType = labels.zip(params.map { it.type }).toMap()
        FmtCheck.validateCollectionSpecs(items, nameToType, typeName)
        FmtCheck.validateUnboundedBoundaries(items, nameToType, typeName)
        FmtCheck.warnAdjacentNumericFields(items, nameToType, typeName)

        val nameToIdx = labels.withIndex().associate { it.value to it.index }
        val nameToParam = labels.zip(params).toMap()

        val steps = compileSteps(items, nameToIdx, nameToParam, typeName)

        return object : Parse<Any> {
            override fun parseFrom(c: Cursor): Parsed<Any> {
                val slots = arrayOfNulls<Any?>(labels.size)
                for (step in steps) {
                    when (step) {
                        is Step.Effect -> when (val r = step.run(c)) {
                            is Parsed.Ok -> Unit
                            is Parsed.Err -> return r
                        }
                        is Step.Bind -> when (val r = step.run(c)) {
                            is Parsed.Ok -> slots[step.idx] = r.value
                            is Parsed.Err -> return r
                        }
                    }
                }
                return try {
                    Parsed.ok(ctor.call(*slots))
                } catch (e: Exception) {
                    Parsed.err(c.error("Failed to construct $typeName: ${e.message}"))
                }
            }
        }
    }

    private fun compileSteps(
        items: List<TItem>,
        nameToIdx: Map<String, Int>,
        nameToParam: Map<String, KParameter>,
        typeName: String
    ): List<Step> {
        val steps = ArrayList<Step>()
        var i = 0
        while (i < items.size) {
            when (val item = items[i]) {
                is TItem.Lit -> {
                    val litP = Parse.lit(item.text)
                    steps.add(Step.Effect { c -> litP.parseFrom(c) })
                    i++
                }
                is TItem.SoftWs -> {
                    steps.add(Step.Effect { c -> Parse.softWs.parseFrom(c) })
                    i++
                }
                is TItem.Field -> {
                    val idx = nameToIdx.getValue(item.name)
                    val param = nameToParam.getValue(item.name)
                    val fieldType = param.type
                    if (item.spec != null) requireCollection(fieldType, item.name)
                    val nextLit = (items.getOrNull(i + 1) as? TItem.Lit)?.text?.takeIf { it.isNotEmpty() }
                    val isolate = nextLit != null && (item.spec != null || !FmtCheck.isBoundedLeaf(fieldType))
                    val bind = bindField(item.name, fieldType, item.spec, nextLit, isolate, typeName)
                    steps.add(Step.Bind(idx, bind))
                    i += if (isolate) 2 else 1
                }
            }
        }
        return steps
    }

    private fun requireCollection(type: KType, name: String) {
        if (!FmtCheck.isCollectionType(type)) {
            error("Field '$name: $type' uses :separator but is not List/Set/Array")
        }
    }

    private fun bindField(
        name: String,
        type: KType,
        spec: String?,
        nextLit: String?,
        isolate: Boolean,
        typeName: String,
    ): (Cursor) -> Parsed<Any?> {
        val inner: Parse<Any?> = when {
            spec != null && isolate && nextLit != null -> collParse(type, name, spec, nextLit, typeName)
            spec != null -> collParse(type, name, spec, null, typeName)
            isolate && nextLit != null -> Parse.field(name, Parse.valueUntil(nextLit, fieldParser(type)))
            else -> Parse.field(name, fieldParser(type))
        }
        return { c -> inner.parseFrom(c) }
    }

    private fun fieldParser(type: KType): Parse<Any?> {
        val cls = type.classifier as? KClass<*>
        // Dir is a typealias of PosXY, so it cannot live in of<>. Template fields of
        // that type are the one-character direction parser (Scala `Parse[Dir]`).
        @Suppress("UNCHECKED_CAST")
        if (cls == PosXY::class) return Parse.dir as Parse<Any?>
        @Suppress("UNCHECKED_CAST")
        return Parse.of(type) as Parse<Any?>
    }

    private fun collElemParser(type: KType, name: String, typeName: String): Parse<Any?> {
        val cls = type.classifier as? KClass<*>
            ?: error("Field '$name' on $typeName: expected a collection type")
        val elemType = type.arguments.firstOrNull()?.type
        return if (elemType != null) {
            fieldParser(elemType)
        } else if (cls == IntArray::class) {
            @Suppress("UNCHECKED_CAST")
            Parse.int as Parse<Any?>
        } else if (cls == LongArray::class) {
            @Suppress("UNCHECKED_CAST")
            Parse.long as Parse<Any?>
        } else {
            error("Field '$name: $type' uses :separator but is not List/Set/Array")
        }
    }

    private fun collParse(
        type: KType,
        name: String,
        spec: String,
        stop: String?,
        typeName: String
    ): Parse<Any?> {
        val cls = type.classifier as? KClass<*>
            ?: error("Field '$name' on $typeName: expected a collection type")
        val elemType = type.arguments.firstOrNull()?.type
        val elem = collElemParser(type, name, typeName)

        val listP: Parse<List<Any?>> =
            if (stop != null) Parse.sepUntil(spec, stop, elem)
            else Parse.sepBy(elem, spec)
        val named = Parse.field(name, listP)

        return named.map { xs ->
            when {
                isList(cls) -> xs
                isSet(cls) -> xs.toSet()
                isKotlinArray(cls) -> {
                    val ecls = (elemType?.classifier as? KClass<*>) ?: Any::class
                    toTypedArray(xs, ecls)
                }
                cls == IntArray::class -> xs.map { it as Int }.toIntArray()
                cls == LongArray::class -> xs.map { it as Long }.toLongArray()
                else -> error(
                    "Field '$name: $type' uses :separator but is not List/Set/Array"
                )
            }
        }
    }

    private fun isList(cls: KClass<*>): Boolean =
        cls == List::class || cls == MutableList::class || cls == ArrayList::class

    private fun isSet(cls: KClass<*>): Boolean =
        cls == Set::class || cls == MutableSet::class ||
            cls == HashSet::class || cls == LinkedHashSet::class

    private fun isKotlinArray(cls: KClass<*>?): Boolean =
        cls == Array::class || cls?.qualifiedName == "kotlin.Array" || cls?.simpleName == "Array"

    private fun toTypedArray(list: List<Any?>, elemClass: KClass<*>): Array<*> {
        val jvm = elemClass.javaObjectType
        val arr = java.lang.reflect.Array.newInstance(jvm, list.size)
        for (i in list.indices) java.lang.reflect.Array.set(arr, i, list[i])
        return arr as Array<*>
    }
}
