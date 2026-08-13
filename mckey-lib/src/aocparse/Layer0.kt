package aocparse

import java.math.BigInteger
import kotlin.reflect.KClass
import kotlin.reflect.KType
import kotlin.reflect.full.isSubclassOf
import kotlin.reflect.full.withNullability

/**
 * Layer 0 — type-driven [Parse] via [typeOf] and the separator ladder.
 *
 * `String` is a word (`\S+`), not the rest of the fragment: use [Rest] / [Line].
 * `pos.Dir` is an alias of `PosXY`, so it is **not** in [of] (use [Parse.dir] / [Parse.pos]).
 *
 * Extra types: [register] a [Parse] (library init or day code), or put `@Fmt` on a data class.
 */
internal object Layer0 {

    private val cache = HashMap<KType, Parse<*>>()
    private val byClass = HashMap<KClass<*>, Parse<*>>()

    init {
        registerAtom(Int::class, Parse.int)
        registerAtom(Long::class, Parse.long)
        registerAtom(Double::class, Parse.double)
        registerAtom(BigInteger::class, Parse.bigInt)
        registerAtom(Char::class, Parse.char)
        registerAtom(Boolean::class, Parse.boolean)
        registerAtom(String::class, Parse.string)
        registerAtom(Unit::class, Parse.unit)
        registerAtom(Word::class, Parse.word)
        registerAtom(Line::class, Parse.line)
        registerAtom(Rest::class, Parse.rest)
        registerAtom(Digits::class, Parse.digits)
        registerAtom(Bits::class, Parse.bits)
        registerAtom(grid.Board::class, Parse.board)
    }

    fun <T : Any> register(klass: KClass<T>, parser: Parse<T>) {
        byClass[klass] = parser
        cache.keys.removeAll { (it.classifier as? KClass<*>) == klass }
    }

    private fun <T : Any> registerAtom(klass: KClass<T>, parser: Parse<T>) {
        byClass[klass] = parser
    }

    fun of(type: KType): Parse<*> = cache.getOrPut(type) { build(type) }

    fun explain(type: KType, sample: String): String = buildString {
        explainInto(type, sample, 0, this)
    }

    private fun build(type: KType): Parse<*> {
        if (type.isMarkedNullable) {
            val inner = of(type.withNullability(false))
            @Suppress("UNCHECKED_CAST")
            return Parse.opt(inner as Parse<Any?>)
        }

        val cls = type.classifier as? KClass<*>
            ?: error("Parse.of: unsupported type $type")

        if (type.arguments.isEmpty()) {
            byClass[cls]?.let { return it }
        }

        when {
            cls == grid.Grid::class -> {
                val cell = type.arguments.firstOrNull()?.type?.classifier
                if (cell == null || cell == Char::class) return Parse.board
                error("Parse.of: only Grid<Char> (and Board) is built-in")
            }
            isList(cls) -> return listFromLadder(elem(type))
            isSet(cls) -> {
                val e = elem(type)
                return listFromLadder(e).map({ it.toSet() }, { it.toList() })
            }
            isKotlinArray(cls) -> {
                val e = elem(type)
                val elemClass = (type.arguments.first().type?.classifier as? KClass<*>)
                    ?: error("Parse.of: Array element type missing in $type")
                return listFromLadder(e).map(
                    { list -> toTypedArray(list, elemClass) },
                    { arr -> arr.toList() }
                )
            }
            cls == IntArray::class ->
                return intListFromLadder().map({ it.toIntArray() }, { it.toList() })
            cls == LongArray::class ->
                return longListFromLadder().map({ it.toLongArray() }, { it.toList() })
            cls == Pair::class -> {
                val a = arg(type, 0)
                val b = arg(type, 1)
                return product2(a, b)
            }
            cls == Triple::class -> {
                val a = arg(type, 0)
                val b = arg(type, 1)
                val c = arg(type, 2)
                return product3(a, b, c)
            }
            cls == Lines::class -> {
                val e = elem(type)
                return Parse.lines(e).map({ Lines(it) }, { it.value })
            }
            cls == Blocks::class -> {
                val e = elem(type)
                return Parse.blocks(e).map({ Blocks(it) }, { it.value })
            }
            cls == Sep::class -> {
                val e = elem(type)
                return Parse.sepBy(e, ",").map({ Sep(it) }, { it.value })
            }
        }

        byClass[cls]?.let { return it }

        if (cls.java.isEnum) return EnumParse.of(cls)

        GeneratedParses.lookup(cls)?.let { return it }

        FmtDerive.tryOf(cls)?.let { return it }

        error(
            "No Parse for $type. Built-ins: primitives, Word/Line/Rest/Digits/Bits, " +
                "Board/Grid<Char>, List/Set/Array, Pair/Triple, Lines/Blocks/Sep. " +
                "Data classes need Parse.fmt / @Fmt (layer 1). " +
                "Or Parse.register<T>(…)."
        )
    }

    private fun elem(type: KType): Parse<Any?> = arg(type, 0)

    private fun arg(type: KType, index: Int): Parse<Any?> {
        val t = type.arguments.getOrNull(index)?.type
            ?: error("Parse.of: missing type argument $index of $type")
        @Suppress("UNCHECKED_CAST")
        return of(t) as Parse<Any?>
    }

    private fun isKotlinArray(cls: KClass<*>): Boolean =
        cls == Array::class || cls.qualifiedName == "kotlin.Array" || cls.simpleName == "Array"

    private fun isList(cls: KClass<*>): Boolean =
        cls == List::class || cls == MutableList::class || cls == ArrayList::class

    private fun isSet(cls: KClass<*>): Boolean =
        cls == Set::class || cls == MutableSet::class ||
            cls == HashSet::class || cls == LinkedHashSet::class ||
            cls.isSubclassOf(Set::class)

    private fun intListFromLadder(): Parse<List<Int>> = typedListFromLadder(Parse.int)

    private fun longListFromLadder(): Parse<List<Long>> = typedListFromLadder(Parse.long)

    private fun <A> typedListFromLadder(p: Parse<A>): Parse<List<A>> =
        object : Parse<List<A>> {
            override fun parseFrom(c: Cursor): Parsed<List<A>> {
                val s = c.takeRest()
                if (s.trim().isEmpty()) return Parsed.ok(emptyList())
                val sep = Parse.chooseSeparator(s)
                val chunks = Parse.splitByChosen(s, sep)
                return sequenceParsed(
                    chunks.mapIndexed { i, chunk ->
                        when (val r = p.parse(chunk)) {
                            is Parsed.Ok -> r
                            is Parsed.Err -> Parsed.err(r.error.inField("[$i]"))
                        }
                    }
                )
            }

            override fun render(a: List<A>): String {
                val sep =
                    if (a.any { x -> p.render(x).contains('\n') }) "\n\n"
                    else "\n"
                return a.joinToString(sep) { p.render(it) }
            }
        }

    private fun listFromLadder(p: Parse<Any?>): Parse<List<Any?>> = typedListFromLadder(p)

    private fun product2(pa: Parse<Any?>, pb: Parse<Any?>): Parse<Pair<Any?, Any?>> =
        object : Parse<Pair<Any?, Any?>> {
            override fun parseFrom(c: Cursor): Parsed<Pair<Any?, Any?>> =
                pa.parseFrom(c).flatMap { a ->
                    c.expectWs().flatMap {
                        pb.parseFrom(c).map { b -> a to b }
                    }
                }
            override fun render(a: Pair<Any?, Any?>): String =
                "${renderVal(pa, a.first)} ${renderVal(pb, a.second)}"
        }

    private fun product3(pa: Parse<Any?>, pb: Parse<Any?>, pc: Parse<Any?>): Parse<Triple<Any?, Any?, Any?>> =
        object : Parse<Triple<Any?, Any?, Any?>> {
            override fun parseFrom(c: Cursor): Parsed<Triple<Any?, Any?, Any?>> =
                pa.parseFrom(c).flatMap { a ->
                    c.expectWs().flatMap {
                        pb.parseFrom(c).flatMap { b ->
                            c.expectWs().flatMap {
                                pc.parseFrom(c).map { c0 -> Triple(a, b, c0) }
                            }
                        }
                    }
                }
            override fun render(a: Triple<Any?, Any?, Any?>): String =
                "${renderVal(pa, a.first)} ${renderVal(pb, a.second)} ${renderVal(pc, a.third)}"
        }

    private fun renderVal(p: Parse<Any?>, v: Any?): String =
        if (v == null) "" else p.render(v)

    private fun toTypedArray(list: List<Any?>, elemClass: KClass<*>): Array<*> {
        val jvm = elemClass.javaObjectType
        val arr = java.lang.reflect.Array.newInstance(jvm, list.size)
        for (i in list.indices) java.lang.reflect.Array.set(arr, i, list[i])
        return arr as Array<*>
    }

    private fun explainInto(type: KType, sample: String, depth: Int, sb: StringBuilder) {
        val pad = "  ".repeat(depth)
        val cls = type.classifier as? KClass<*>
        val name = typeName(type)
        when {
            type.isMarkedNullable -> {
                sb.appendLine("$pad$name?")
                explainInto(type.withNullability(false), sample, depth + 1, sb)
            }
            cls != null && isList(cls) -> {
                val sep = Parse.chooseSeparator(sample)
                sb.appendLine("$pad$name — ${Parse.explainSeparator(sample)}")
                val child = type.arguments.firstOrNull()?.type
                val chunk = Parse.splitByChosen(sample, sep).firstOrNull()
                if (child != null && chunk != null) explainInto(child, chunk, depth + 1, sb)
            }
            cls != null && isSet(cls) -> {
                sb.appendLine("$pad$name (via list ladder) — ${Parse.explainSeparator(sample)}")
            }
            cls == Lines::class -> sb.appendLine("$pad$name — forced lines")
            cls == Blocks::class -> sb.appendLine("$pad$name — forced blocks")
            cls == Sep::class -> sb.appendLine("$pad$name — forced comma")
            cls == Pair::class -> sb.appendLine("$pad$name — whitespace product")
            cls == Triple::class -> sb.appendLine("$pad$name — whitespace product")
            else -> sb.appendLine("$pad$name")
        }
    }

    private fun typeName(type: KType): String {
        val cls = (type.classifier as? KClass<*>)?.simpleName ?: type.toString()
        val args = type.arguments.mapNotNull { it.type?.let(::typeName) }
        return if (args.isEmpty()) cls else "$cls<${args.joinToString(", ")}>"
    }
}

/** Type-driven parse (layer 0). */
inline fun <reified T> String.parse(): T = Parse.of<T>().parse(this).getOrThrow()

/** Type-driven parse returning [Parsed]. */
inline fun <reified T> String.parseOrError(): Parsed<T> = Parse.of<T>().parse(this)
