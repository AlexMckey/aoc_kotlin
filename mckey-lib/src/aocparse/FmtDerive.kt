package aocparse

import pos.Dir
import pos.Dirs
import pos.PosXY
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.KType
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.primaryConstructor

/**
 * Runtime Layer 1: `@Fmt("…")` / [Parse.fmt] → combinators + [Parse.render].
 */
internal object FmtDerive {

    private sealed class Step {
        class Effect(val run: (Cursor) -> Parsed<Unit>) : Step()
        class Bind(val idx: Int, val run: (Cursor) -> Parsed<Any?>) : Step()
    }

    private sealed class Rend {
        class Lit(val text: String) : Rend()
        data object Soft : Rend()
        class Field(val get: (Any) -> String) : Rend()
    }

    fun tryOf(cls: KClass<*>): Parse<*>? {
        if (cls.java.isEnum) return null
        val ctor = cls.primaryConstructor ?: return null
        val params = ctor.parameters.filter { it.kind == KParameter.Kind.VALUE }
        if (params.isEmpty()) return null
        val template = cls.findAnnotation<Fmt>()?.template
            ?: if (cls.isData && params.size == 1) {
                val name = params[0].name ?: return null
                "{$name}"
            } else return null
        return buildUntyped(cls, ctor, params, template)
    }

    fun <T : Any> build(klass: KClass<T>, template: String): Parse<T> {
        val ctor = klass.primaryConstructor
            ?: error("Parse.fmt: no primary constructor for ${klass.simpleName}")
        val params = ctor.parameters.filter { it.kind == KParameter.Kind.VALUE }
        @Suppress("UNCHECKED_CAST")
        return buildUntyped(klass, ctor, params, template) as Parse<T>
    }

    private fun buildUntyped(
        cls: KClass<*>,
        ctor: KFunction<Any>,
        params: List<KParameter>,
        template: String
    ): Parse<Any> {
        val typeName = cls.simpleName ?: cls.toString()
        val labels = params.map { it.name ?: error("Parse.fmt: unnamed parameter on $typeName") }
        val items = try {
            Template.parse(template)
        } catch (e: IllegalStateException) {
            error("@Fmt template error for $typeName: ${e.message}")
        }

        validateFieldNames(items, labels.toSet(), typeName)

        val nameToIdx = labels.withIndex().associate { it.value to it.index }
        val nameToParam = labels.zip(params).toMap()

        val steps = compileSteps(items, nameToIdx, nameToParam, typeName)
        val rends = compileRender(items, nameToIdx, nameToParam)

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

            override fun render(a: Any): String = buildString {
                for (part in rends) {
                    when (part) {
                        is Rend.Lit -> append(part.text)
                        is Rend.Soft -> Unit
                        is Rend.Field -> append(part.get(a))
                    }
                }
            }
        }
    }

    private fun validateFieldNames(items: List<TItem>, known: Set<String>, typeName: String) {
        val used = items.mapNotNull { (it as? TItem.Field)?.name?.takeIf { n -> n != "_" } }
        val unknown = used.filter { it !in known }.distinct()
        if (unknown.isNotEmpty()) {
            error(
                "@Fmt for $typeName references unknown field(s): ${unknown.joinToString(", ")}. " +
                    "Available: ${known.sorted().joinToString(", ")}"
            )
        }
        val missing = known - used.toSet()
        if (missing.isNotEmpty()) {
            error(
                "@Fmt for $typeName must bind all fields; missing: ${missing.sorted().joinToString(", ")}"
            )
        }
        val dup = used.groupingBy { it }.eachCount().filter { it.value > 1 }.keys
        if (dup.isNotEmpty()) {
            error("@Fmt for $typeName binds field(s) more than once: ${dup.joinToString(", ")}")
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
                    val text = item.text
                    steps.add(Step.Effect { c -> Parse.lit(text).parseFrom(c) })
                    i++
                }
                is TItem.SoftWs -> {
                    steps.add(Step.Effect { c -> Parse.softWs.parseFrom(c) })
                    i++
                }
                is TItem.Field -> if (item.name == "_") {
                    when (val next = items.getOrNull(i + 1)) {
                        is TItem.Lit -> {
                            val stop = next.text
                            steps.add(Step.Effect { c -> Parse.discardUntil(stop).parseFrom(c) })
                            i += 2
                        }
                        is TItem.Field if next.name != "_" -> {
                            val p = fieldParser(nameToParam.getValue(next.name).type)
                            steps.add(Step.Effect { c -> Parse.discardUntilReady(p).parseFrom(c) })
                            i++
                        }
                        else -> {
                            steps.add(Step.Effect { c -> Parse.discardWord.parseFrom(c) })
                            i++
                        }
                    }
                } else {
                    val idx = nameToIdx.getValue(item.name)
                    val param = nameToParam.getValue(item.name)
                    val sep = item.sep ?: param.findAnnotation<sepBy>()?.separator
                    val mode = item.mode
                        ?: if (param.findAnnotation<chars>() != null) "chars"
                        else if (param.findAnnotation<dirs>() != null) "dirs"
                        else null
                    val nextLit = (items.getOrNull(i + 1) as? TItem.Lit)?.text
                    val bind = bindField(item.name, param.type, sep, mode, nextLit, typeName)
                    steps.add(Step.Bind(idx, bind))
                    // valueUntil / sepUntil / takeUntilLiteral consume the following literal
                    i += if (nextLit != null) 2 else 1
                }
            }
        }
        return steps
    }

    private fun bindField(
        name: String,
        type: KType,
        sep: String?,
        mode: String?,
        nextLit: String?,
        typeName: String
    ): (Cursor) -> Parsed<Any?> {
        if (mode != null) {
            if (sep != null) error("field '$name' cannot combine #$mode with :separator")
            return modeParse(mode, type, name, nextLit)
        }
        return when {
            sep != null && nextLit != null -> collParse(type, name, sep, nextLit, typeName)
            sep != null -> collParse(type, name, sep, null, typeName)
            nextLit != null -> { c ->
                val p = fieldParser(type)
                Parse.field(name, Parse.valueUntil(nextLit, p)).parseFrom(c)
            }
            else -> { c ->
                Parse.field(name, fieldParser(type)).parseFrom(c)
            }
        }
    }

    private fun fieldParser(type: KType): Parse<Any?> {
        val cls = type.classifier as? KClass<*>
        @Suppress("UNCHECKED_CAST")
        if (cls == PosXY::class) return Parse.dir as Parse<Any?>
        @Suppress("UNCHECKED_CAST")
        return Parse.of(type) as Parse<Any?>
    }

    private fun modeParse(
        mode: String,
        type: KType,
        name: String,
        stop: String?
    ): (Cursor) -> Parsed<Any?> {
        val raw: (Cursor) -> Parsed<String> = { c ->
            if (stop != null) c.takeUntilLiteral(stop) else Parsed.ok(c.takeRest())
        }
        val stripped: (Cursor) -> Parsed<String> = { c -> raw(c).map { it.filterNot(Char::isWhitespace) } }
        val cls = type.classifier as? KClass<*>
        return when (mode) {
            "chars" -> { c ->
                stripped(c).flatMap { s ->
                    when {
                        cls == String::class -> Parsed.ok(s)
                        cls == CharArray::class -> Parsed.ok(s.toCharArray())
                        isKotlinArray(cls) && type.arguments.firstOrNull()?.type?.classifier == Char::class ->
                            Parsed.ok(s.map { it }.toTypedArray())
                        isListOf(type, Char::class) -> Parsed.ok(s.toList())
                        else -> Parsed.err(
                            c.error("#chars field '$name' must be Array<Char>, List<Char>, CharArray, or String")
                        )
                    }
                }
            }
            "dirs" -> { c ->
                stripped(c).flatMap { s ->
                    val dirs = ArrayList<Dir>(s.length)
                    for (ch in s) {
                        val d = dirFromChar[ch]
                            ?: return@flatMap Parsed.err(c.error("expected direction, got '$ch'"))
                        dirs.add(d)
                    }
                    when {
                        isKotlinArray(cls) -> Parsed.ok(dirs.toTypedArray())
                        isListOf(type, PosXY::class) -> Parsed.ok(dirs.toList())
                        else -> Parsed.err(
                            c.error("#dirs field '$name' must be Array<Dir> or List<Dir>")
                        )
                    }
                }
            }
            else -> error("unknown field mode '#$mode' on '$name'")
        }
    }

    private val dirFromChar: Map<Char, Dir> = buildMap {
        "NU^".forEach { put(it, Dirs.N) }
        "SDv".forEach { put(it, Dirs.S) }
        "ER>".forEach { put(it, Dirs.E) }
        "WL<".forEach { put(it, Dirs.W) }
    }

    private fun collParse(
        type: KType,
        name: String,
        sep: String,
        stop: String?,
        typeName: String
    ): (Cursor) -> Parsed<Any?> {
        val cls = type.classifier as? KClass<*>
            ?: error("Field '$name' on $typeName: expected a collection type")
        val elemType = type.arguments.firstOrNull()?.type
        val elem: Parse<Any?> = if (elemType != null) {
            fieldParser(elemType)
        } else if (cls == IntArray::class) {
            @Suppress("UNCHECKED_CAST")
            Parse.int as Parse<Any?>
        } else {
            error("Field '$name: $type' uses :separator but is not List/Set/Array")
        }

        val listP: Parse<List<Any?>> =
            if (stop != null) Parse.sepUntil(sep, stop, elem)
            else Parse.sepRest(sep, elem)
        val named = Parse.field(name, listP)

        return { c ->
            named.parseFrom(c).map { xs ->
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
    }

    private fun compileRender(
        items: List<TItem>,
        nameToIdx: Map<String, Int>,
        nameToParam: Map<String, KParameter>
    ): List<Rend> {
        val parts = ArrayList<Rend>()
        var i = 0
        while (i < items.size) {
            when (val item = items[i]) {
                is TItem.Lit -> {
                    parts.add(Rend.Lit(item.text))
                    i++
                }
                is TItem.SoftWs -> {
                    parts.add(Rend.Soft)
                    i++
                }
                is TItem.Field -> if (item.name == "_") {
                    when (val next = items.getOrNull(i + 1)) {
                        is TItem.Lit -> {
                            parts.add(Rend.Lit(next.text))
                            i += 2
                        }
                        else -> i++
                    }
                } else {
                    val idx = nameToIdx.getValue(item.name)
                    val param = nameToParam.getValue(item.name)
                    val sep = item.sep ?: param.findAnnotation<sepBy>()?.separator
                    val mode = item.mode
                        ?: if (param.findAnnotation<chars>() != null) "chars"
                        else if (param.findAnnotation<dirs>() != null) "dirs"
                        else null
                    parts.add(Rend.Field { a -> renderField(a, idx, param.type, sep, mode, item.name) })
                    i++
                }
            }
        }
        return parts
    }

    private fun renderField(
        a: Any,
        idx: Int,
        type: KType,
        sep: String?,
        mode: String?,
        name: String
    ): String {
        val v = productElement(a, idx)
        return when (mode) {
            "chars" -> when (v) {
                is String -> v
                is CharArray -> String(v)
                is Array<*> -> v.joinToString("")
                is Iterable<*> -> v.joinToString("")
                else -> v.toString()
            }
            "dirs" -> {
                fun ch(d: Any?): Char {
                    val dir = d as Dir
                    return when (dir) {
                        Dirs.N -> '^'
                        Dirs.E -> '>'
                        Dirs.S -> 'v'
                        Dirs.W -> '<'
                        else -> '?'
                    }
                }
                when (v) {
                    is Array<*> -> v.joinToString("") { ch(it).toString() }
                    is Iterable<*> -> v.joinToString("") { ch(it).toString() }
                    else -> v.toString()
                }
            }
            else -> {
                if (sep == null) {
                    fieldParser(type).render(v)
                } else {
                    val xs: Iterable<*> = when (v) {
                        is Iterable<*> -> v
                        is IntArray -> v.toList()
                        is LongArray -> v.toList()
                        is Array<*> -> v.toList()
                        else -> error("Field '$name' has separator but is not a collection")
                    }
                    val elemType = type.arguments.firstOrNull()?.type
                    val ep = if (elemType != null) fieldParser(elemType) else Parse.int as Parse<Any?>
                    xs.joinToString(sep) { x -> if (x == null) "" else ep.render(x) }
                }
            }
        }
    }

    private fun productElement(a: Any, idx: Int): Any? {
        val cls = a::class
        val ctor = cls.primaryConstructor
            ?: error("cannot render ${cls.simpleName}: no primary constructor")
        val params = ctor.parameters.filter { it.kind == KParameter.Kind.VALUE }
        val p = params[idx]
        val prop = cls.members.firstOrNull { it.name == p.name }
            ?: error("cannot render field ${p.name}")
        return prop.call(a)
    }

    private fun isList(cls: KClass<*>): Boolean =
        cls == List::class || cls == MutableList::class || cls == ArrayList::class

    private fun isSet(cls: KClass<*>): Boolean =
        cls == Set::class || cls == MutableSet::class ||
            cls == HashSet::class || cls == LinkedHashSet::class

    private fun isKotlinArray(cls: KClass<*>?): Boolean =
        cls == Array::class || cls?.qualifiedName == "kotlin.Array" || cls?.simpleName == "Array"

    private fun isListOf(type: KType, elem: KClass<*>): Boolean {
        val cls = type.classifier as? KClass<*> ?: return false
        return isList(cls) && type.arguments.firstOrNull()?.type?.classifier == elem
    }

    private fun toTypedArray(list: List<Any?>, elemClass: KClass<*>): Array<*> {
        val jvm = elemClass.javaObjectType
        val arr = java.lang.reflect.Array.newInstance(jvm, list.size)
        for (i in list.indices) java.lang.reflect.Array.set(arr, i, list[i])
        return arr as Array<*>
    }
}


