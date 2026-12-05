package aocparse

import grid.MapGrid
import java.math.BigInteger
import java.util.concurrent.ConcurrentHashMap
import kotlin.reflect.KClass
import kotlin.reflect.KType
import kotlin.reflect.full.isSubclassOf

/**
 * Layer 1 — type-driven [Parse] via [typeOf] and the separator ladder.
 *
 * There is no `Parse<String>`: use [Word] / [Line] / [Rest].
 * `pos.Dir` is an alias of `PosXY`, so it is **not** in [of] (use [Parse.dir] / [Parse.pos]).
 * There is no `Parse<A?>`; use `.opt` at Layer 3.
 *
 * Extra types: [Parse.register] a [Parse] (library init or day code), or put `@Fmt` on a data class.
 *
 * Thread-safe: [of] is lock-free on cache hits (safe under concurrent day runs);
 * builds and [register] are serialized. Cyclic type dependencies fail with a clear error.
 */
internal object Layer0 {

    private val cache = ConcurrentHashMap<KType, Parse<*>>()
    private val byClass = HashMap<KClass<*>, Parse<*>>()
    private val lock = Any()

    /** Types currently being built on this thread (cycle detection). */
    private val inProgress = ThreadLocal.withInitial { HashSet<KType>() }

    init {
        registerAtom(Int::class, Parse.int)
        registerAtom(Long::class, Parse.long)
        registerAtom(Double::class, Parse.double)
        registerAtom(BigInteger::class, Parse.bigInt)
        registerAtom(Char::class, Parse.char)
        registerAtom(Boolean::class, Parse.boolean)
        registerAtom(Word::class, Parse.word)
        registerAtom(Line::class, Parse.line)
        registerAtom(Rest::class, Parse.rest)
        registerAtom(Digits::class, Parse.digits)
        registerAtom(Bits::class, Parse.bits)
        registerAtom(grid.Board::class, Parse.board)
    }

    fun <T : Any> register(klass: KClass<T>, parser: Parse<T>) {
        synchronized(lock) {
            byClass[klass] = parser
            cache.keys.removeAll { (it.classifier as? KClass<*>) == klass }
        }
    }

    private fun <T : Any> registerAtom(klass: KClass<T>, parser: Parse<T>) {
        byClass[klass] = parser
    }

    fun of(type: KType): Parse<*> {
        cache[type]?.let { return it }
        synchronized(lock) {
            cache[type]?.let { return it }
            val building = inProgress.get()
            if (!building.add(type)) error("Cyclic type dependency: $type")
            try {
                val p = build(type)
                cache[type] = p
                return p
            } finally {
                building.remove(type)
            }
        }
    }

    fun explain(type: KType, sample: String): String = buildString {
        explainInto(type, sample, 0, this)
    }

    private fun build(type: KType): Parse<*> {
        if (type.isMarkedNullable) {
            error(
                "No Parse for $type. There is no Parse<A?>; use Parse.opt at Layer 3."
            )
        }

        val cls = type.classifier as? KClass<*>
            ?: error("Parse.of: unsupported type $type")

        if (type.arguments.isEmpty()) {
            byClass[cls]?.let { return it }
        }

        when {
            isList(cls) -> return listFromLadder(elem(type))
            isSet(cls) -> {
                val e = elem(type)
                return listFromLadder(e).map { it.toSet() }
            }
            isKotlinArray(cls) -> {
                val e = elem(type)
                val elemClass = (type.arguments.first().type?.classifier as? KClass<*>)
                    ?: error("Parse.of: Array element type missing in $type")
                return listFromLadder(e).map { list -> toTypedArray(list, elemClass) }
            }
            cls == IntArray::class ->
                return typedListFromLadder(Parse.int).map { it.toIntArray() }
            cls == LongArray::class ->
                return typedListFromLadder(Parse.long).map { it.toLongArray() }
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
                return Parse.lines(e).map { Lines(it) }
            }
            cls == Blocks::class -> {
                val e = elem(type)
                return Parse.blocks(e).map { Blocks(it) }
            }
            cls == MapGrid::class -> {
                val elemCls = type.arguments.firstOrNull()?.type?.classifier
                if (elemCls == Char::class) return Parse.mapGrid
                error(
                    "Parse.of: only MapGrid<Char> is built-in (got $type). " +
                        "Use asMapGrid / MapGrid.of / Parse.register."
                )
            }
        }

        byClass[cls]?.let { return it }

        if (cls.java.isEnum) return EnumParse.of(cls)

        if (cls.isSealed) {
            SumParse.tryOf(cls)?.let { return it }
        }

        FmtDerive.tryOf(cls)?.let { return it }

        error(
            "No Parse for $type. Built-ins: primitives, Word/Line/Rest/Digits/Bits, " +
                "Board, MapGrid<Char>, List/Set/Array, Pair/Triple, Lines/Blocks. " +
                "There is no Parse<String> (use Word/Line/Rest) and no Parse<A?>. " +
                "Data classes need Parse.fmt / @Fmt (layer 2). " +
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

    internal fun <A> typedListFromLadder(p: Parse<A>): Parse<List<A>> =
        object : Parse<List<A>> {
            override fun parseFrom(c: Cursor): Parsed<List<A>> {
                val start = c.absolutePos
                val end = c.limit
                val coreEnd = Sep.stripTrailingLFs(c.origin, start, end)
                if (coreEnd == start) {
                    c.advanceToEnd()
                    return Parsed.ok(emptyList())
                }
                val sep = Sep.choose(c.origin, start, coreEnd)
                val parsed = when (sep) {
                    Sep.Glued -> {
                        val sub = Cursor(c.origin, start, coreEnd)
                        when (val g = Parse.glued(p).parseFrom(sub)) {
                            is Parsed.Err -> {
                                val e = if (g.error.committed || sub.absolutePos > start) {
                                    g.error.asCommitted()
                                } else g.error
                                Parsed.err(e)
                            }
                            is Parsed.Ok -> when (val end = sub.expectEndExact()) {
                                is Parsed.Err -> Parsed.err(end.error.asCommitted())
                                is Parsed.Ok -> g
                            }
                        }
                    }
                    else -> {
                        val ranges = Sep.splitRanges(c.origin, start, coreEnd, sep)
                        when (val collected = Parse.collectWindows(c.origin, ranges, p) { i -> "[$i]" }) {
                            is Parsed.Ok -> collected
                            is Parsed.Err -> Parsed.err(collected.error.asCommitted())
                        }
                    }
                }
                return when (parsed) {
                    is Parsed.Ok -> {
                        c.advanceToEnd()
                        parsed
                    }
                    is Parsed.Err -> Parsed.err(
                        parsed.error.withMessage("${parsed.error.message}; ${Parse.ladderHint(sep)}")
                    )
                }
            }
        }

    private fun listFromLadder(p: Parse<Any?>): Parse<List<Any?>> = typedListFromLadder(p)

    private fun product2(pa: Parse<Any?>, pb: Parse<Any?>): Parse<Pair<Any?, Any?>> =
        object : Parse<Pair<Any?, Any?>> {
            override fun parseFrom(c: Cursor): Parsed<Pair<Any?, Any?>> =
                pa.parseFrom(c).flatMap { a ->
                    c.expectHSpace().flatMap {
                        pb.parseFrom(c).map { b -> a to b }
                    }
                }
        }

    private fun product3(pa: Parse<Any?>, pb: Parse<Any?>, pc: Parse<Any?>): Parse<Triple<Any?, Any?, Any?>> =
        object : Parse<Triple<Any?, Any?, Any?>> {
            override fun parseFrom(c: Cursor): Parsed<Triple<Any?, Any?, Any?>> =
                pa.parseFrom(c).flatMap { a ->
                    c.expectHSpace().flatMap {
                        pb.parseFrom(c).flatMap { b ->
                            c.expectHSpace().flatMap {
                                pc.parseFrom(c).map { c0 -> Triple(a, b, c0) }
                            }
                        }
                    }
                }
        }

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
                sb.appendLine("$pad$name? — no Parse<A?>; use .opt")
            }
            cls != null && isList(cls) -> {
                sb.appendLine("$pad$name — ${Parse.explainSeparator(sample)}")
                val child = type.arguments.firstOrNull()?.type
                val core = Sep.stripTrailingLFs(Cursor.normalizeNewlines(sample))
                val sep = Sep.choose(core)
                val chunk = Sep.splitRanges(core, 0, core.length, sep).firstOrNull()
                    ?.let { (lo, hi) -> core.substring(lo, hi) }
                if (child != null && chunk != null) explainInto(child, chunk, depth + 1, sb)
            }
            cls != null && isSet(cls) -> {
                sb.appendLine("$pad$name (via list ladder) — ${Parse.explainSeparator(sample)}")
            }
            cls == Lines::class -> sb.appendLine("$pad$name — forced lines")
            cls == Blocks::class -> sb.appendLine("$pad$name — forced blocks")
            cls == Pair::class -> sb.appendLine("$pad$name — horizontal-whitespace product")
            cls == Triple::class -> sb.appendLine("$pad$name — horizontal-whitespace product")
            else -> sb.appendLine("$pad$name")
        }
    }

    private fun typeName(type: KType): String {
        val cls = (type.classifier as? KClass<*>)?.simpleName ?: type.toString()
        val args = type.arguments.mapNotNull { it.type?.let(::typeName) }
        return if (args.isEmpty()) cls else "$cls<${args.joinToString(", ")}>"
    }
}

/** Type-driven parse (layer 1). */
inline fun <reified T> String.parse(): T = Parse.of<T>().parse(this).getOrThrow()

/** Type-driven parse returning [Parsed]. */
inline fun <reified T> String.parseOrError(): Parsed<T> = Parse.of<T>().parse(this)
