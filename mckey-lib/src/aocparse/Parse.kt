package aocparse

import grid.Board
import grid.asBoard
import pos.Dir
import pos.Dirs
import pos.PosXY
import java.math.BigInteger

/**
 * Declarative AoC input parsing (AocParse — Kotlin, aligned with Scala `Parse`).
 *
 * Not a SAM: two abstract methods. Use [Parse.from] / [Parse.whole] / [Parse.total]
 * for the escape hatch.
 */
interface Parse<A> {
    /** Parse from a cursor, consuming only what this type needs. */
    fun parseFrom(c: Cursor): Parsed<A>

    /** Inverse of parse (best-effort for sets — order may differ). */
    fun render(a: A): String

    /** Parse a complete fragment (trailing whitespace allowed). */
    fun parse(input: String): Parsed<A> {
        val c = Cursor(input)
        return parseFrom(c).flatMap { v -> c.expectEnd().map { v } }
    }

    fun <B> map(f: (A) -> B, g: (B) -> A): Parse<B> {
        val self = this
        return object : Parse<B> {
            override fun parseFrom(c: Cursor): Parsed<B> = self.parseFrom(c).map(f)
            override fun render(a: B): String = self.render(g(a))
        }
    }

    fun <B> mapParse(f: (A) -> B): Parse<B> {
        val self = this
        return object : Parse<B> {
            override fun parseFrom(c: Cursor): Parsed<B> = self.parseFrom(c).map(f)
            override fun render(a: B): String = ""
        }
    }

    /** Wrap a successful parse. Prefer this over [Parse.total] for newtypes. */
    fun <B> into(f: (A) -> B): Parse<B> = mapParse(f)

    fun <B> emap(f: (A) -> Parsed<B>, g: (B) -> A): Parse<B> {
        val self = this
        return object : Parse<B> {
            override fun parseFrom(c: Cursor): Parsed<B> = self.parseFrom(c).flatMap(f)
            override fun render(a: B): String = self.render(g(a))
        }
    }

    /** Split remaining input by [sep] into `List<A>`. */
    fun sepBy(sep: String): Parse<List<A>> = Parse.sepBy(this, sep)

    fun many(): Parse<List<A>> = Parse.many(this)

    fun many1(): Parse<List<A>> = Parse.many1(this)

    fun opt(): Parse<A?> = Parse.opt(this)

    fun lines(): Parse<List<A>> = Parse.lines(this)

    fun blocks(): Parse<List<A>> = Parse.blocks(this)

    /** Split remaining input into exactly two `A`s. */
    fun pair(sep: String = "\n"): Parse<Pair<A, A>> = Parse.pair(this, sep)

    companion object {

    /** Escape hatch from a cursor function. */
    fun <A> from(f: (Cursor) -> Parsed<A>, r: (A) -> String = { "" }): Parse<A> =
        object : Parse<A> {
            override fun parseFrom(c: Cursor): Parsed<A> = f(c)
            override fun render(a: A): String = r(a)
        }

    /** Escape hatch from a whole-fragment function. */
    fun <A> whole(f: (String) -> Parsed<A>, r: (A) -> String = { "" }): Parse<A> =
        from({ c -> f(c.takeRest()) }, r)

    /** Total fragment parser for valid puzzle input — no error branch. */
    fun <A> total(f: (String) -> A, r: (A) -> String = { "" }): Parse<A> =
        whole({ s -> Parsed.ok(f(s)) }, r)

    fun <A> pure(a: A, r: (A) -> String = { "" }): Parse<A> =
        from({ Parsed.ok(a) }, r)

    // ---------------------------------------------------------------------------
    // Primitives
    // ---------------------------------------------------------------------------

    private fun <A> parseSignedIntegral(
        c: Cursor,
        label: String,
        convert: (String) -> A?
    ): Parsed<A> {
        c.skipWs()
        val r = c.rest
        if (r.isEmpty()) return Parsed.err(c.error("expected $label"))
        var end = 0
        if (r[0] == '+' || r[0] == '-') end = 1
        val startDigits = end
        while (end < r.length && r[end].isDigit()) end++
        if (end == startDigits) {
            return Parsed.err(c.error("expected $label, got ${Cursor.preview(r, 8)}"))
        }
        val token = r.substring(0, end)
        val v = convert(token)
        return if (v != null) {
            c.advance(end)
            Parsed.ok(v)
        } else {
            Parsed.err(c.error("invalid $label: $token"))
        }
    }

    val int: Parse<Int> = object : Parse<Int> {
        override fun parseFrom(c: Cursor): Parsed<Int> =
            parseSignedIntegral(c, "Int") { it.toIntOrNull() }
        override fun render(a: Int): String = a.toString()
    }

    val long: Parse<Long> = object : Parse<Long> {
        override fun parseFrom(c: Cursor): Parsed<Long> =
            parseSignedIntegral(c, "Long") { it.toLongOrNull() }
        override fun render(a: Long): String = a.toString()
    }

    val double: Parse<Double> = object : Parse<Double> {
        override fun parseFrom(c: Cursor): Parsed<Double> =
            c.takeWord().flatMap { token ->
                token.toDoubleOrNull()?.let { Parsed.ok(it) }
                    ?: Parsed.err(c.error("expected Double, got ${Cursor.preview(token)}"))
            }
        override fun render(a: Double): String = a.toString()
    }

    val bigInt: Parse<BigInteger> = object : Parse<BigInteger> {
        override fun parseFrom(c: Cursor): Parsed<BigInteger> {
            c.skipWs()
            val r = c.rest
            if (r.isEmpty()) return Parsed.err(c.error("expected BigInt"))
            var end = 0
            if (r[0] == '+' || r[0] == '-') end = 1
            val startDigits = end
            while (end < r.length && r[end].isDigit()) end++
            if (end == startDigits) {
                return Parsed.err(c.error("expected BigInt, got ${Cursor.preview(r, 8)}"))
            }
            val token = r.substring(0, end)
            return try {
                val v = BigInteger(token)
                c.advance(end)
                Parsed.ok(v)
            } catch (_: NumberFormatException) {
                Parsed.err(c.error("invalid BigInt: $token"))
            }
        }
        override fun render(a: BigInteger): String = a.toString()
    }

    val char: Parse<Char> = object : Parse<Char> {
        override fun parseFrom(c: Cursor): Parsed<Char> {
            c.skipHSpace()
            val r = c.rest
            return if (r.isEmpty()) Parsed.err(c.error("expected char"))
            else {
                val ch = r[0]
                c.advance(1)
                Parsed.ok(ch)
            }
        }
        override fun render(a: Char): String = a.toString()
    }

    val boolean: Parse<Boolean> = object : Parse<Boolean> {
        override fun parseFrom(c: Cursor): Parsed<Boolean> {
            c.skipWs()
            val r = c.rest
            val candidates = listOf("true" to true, "false" to false, "1" to true, "0" to false)
            val hit = candidates.firstOrNull { (lit, _) -> r.startsWith(lit) }
            return if (hit != null) {
                c.advance(hit.first.length)
                Parsed.ok(hit.second)
            } else {
                Parsed.err(c.error("expected bool"))
            }
        }
        override fun render(a: Boolean): String = a.toString()
    }

    /** `String` parses as a single word (`\S+`) — use [Rest] for the remainder. */
    val string: Parse<String> = object : Parse<String> {
        override fun parseFrom(c: Cursor): Parsed<String> = c.takeWord()
        override fun render(a: String): String = a
    }

    val unit: Parse<Unit> = object : Parse<Unit> {
        override fun parseFrom(c: Cursor): Parsed<Unit> {
            c.skipWs()
            return Parsed.ok(Unit)
        }
        override fun render(a: Unit): String = ""
    }

    val word: Parse<Word> = object : Parse<Word> {
        override fun parseFrom(c: Cursor): Parsed<Word> = c.takeWord().map(::Word)
        override fun render(a: Word): String = a.value
    }

    val line: Parse<Line> = object : Parse<Line> {
        override fun parseFrom(c: Cursor): Parsed<Line> = c.takeLine().map(::Line)
        override fun render(a: Line): String = a.value
    }

    val rest: Parse<Rest> = object : Parse<Rest> {
        override fun parseFrom(c: Cursor): Parsed<Rest> = Parsed.ok(Rest(c.takeRest()))
        override fun render(a: Rest): String = a.value
    }

    val digits: Parse<Digits> = object : Parse<Digits> {
        override fun parseFrom(c: Cursor): Parsed<Digits> {
            c.skipWs()
            val r = c.rest
            var i = 0
            val out = ArrayList<Int>()
            while (i < r.length && r[i].isDigit()) {
                out.add(r[i] - '0')
                i++
            }
            return if (out.isEmpty()) Parsed.err(c.error("expected digits"))
            else {
                c.advance(i)
                Parsed.ok(Digits(out))
            }
        }
        override fun render(a: Digits): String =
            a.value.joinToString("") { d -> ('0' + d).toString() }
    }

    val bits: Parse<Bits> = object : Parse<Bits> {
        override fun parseFrom(c: Cursor): Parsed<Bits> {
            c.skipWs()
            val r = c.rest
            var i = 0
            val out = ArrayList<Boolean>()
            var done = false
            while (i < r.length && !done) {
                when (r[i]) {
                    '#', '1' -> {
                        out.add(true)
                        i++
                    }
                    '.', '0' -> {
                        out.add(false)
                        i++
                    }
                    else -> done = true
                }
            }
            return if (out.isEmpty()) Parsed.err(c.error("expected bits (#. or 10)"))
            else {
                c.advance(i)
                Parsed.ok(Bits(out))
            }
        }
        override fun render(a: Bits): String =
            a.value.joinToString("") { b -> if (b) "#" else "." }
    }

    /**
     * One cardinal character: N/U/^, S/D/v, E/R/>, W/L/<.
     * Consumes only that character so glued tokens like `R8` work.
     */
    val dir: Parse<Dir> = object : Parse<Dir> {
        override fun parseFrom(c: Cursor): Parsed<Dir> {
            c.skipHSpace()
            if (c.isEmpty) return Parsed.err(c.error("expected direction"))
            val ch = c.rest[0]
            val d = dirFromChar[ch]
            return if (d != null) {
                c.advance(1)
                Parsed.ok(d)
            } else {
                Parsed.err(c.error("expected direction, got '$ch'"))
            }
        }
        override fun render(a: Dir): String = when (a) {
            Dirs.N -> "N"
            Dirs.E -> "E"
            Dirs.S -> "S"
            Dirs.W -> "W"
            else -> "?"
        }
    }

    private val dirFromChar: Map<Char, Dir> = buildMap {
        "NU^".forEach { put(it, Dirs.N) }
        "SDv".forEach { put(it, Dirs.S) }
        "ER>".forEach { put(it, Dirs.E) }
        "WL<".forEach { put(it, Dirs.W) }
    }

    /**
     * Whole remaining fragment as a char rectangle ([grid.asBoard]).
     * Registered for [of]`<Board>()` / [of]`<Grid<Char>>()`.
     */
    val board: Parse<Board> = total({ it.asBoard() }, { it.toString() })

    /**
     * Coordinate pair: `1,2`, `1, 2`, or `1 2`.
     * Not in [of] — [pos.Dir] is a typealias of [PosXY], so `parse<PosXY>()`
     * would collide with a one-char direction. Use this combinator or `@Fmt`.
     */
    val pos: Parse<PosXY> = from(
        { c ->
            int.parseFrom(c).flatMap { x ->
                val afterX = c.absolutePos
                c.skipHSpace()
                when {
                    c.rest.startsWith(",") -> {
                        c.advance(1)
                        c.skipHSpace()
                    }
                    c.absolutePos > afterX -> Unit
                    else -> {
                        val before = c.absolutePos
                        c.skipWs()
                        if (c.absolutePos == before) {
                            return@flatMap Parsed.err(c.error("expected Pos separator"))
                        }
                    }
                }
                int.parseFrom(c).map { y -> PosXY(x, y) }
            }
        },
        { p -> "${p.x},${p.y}" }
    )

    // ---------------------------------------------------------------------------
    // Layer 0 helpers (used by pair; full type-driven of<T> is M2)
    // ---------------------------------------------------------------------------

    /**
     * Strongest-to-weakest separators for type-driven `List<A>` parsing.
     *
     * Scala refinement of RFC §3.1: comma ranks above bare whitespace so that
     * `"1, 2, 3"` splits on `,` rather than spaces.
     *
     * Ladder: `"\n\n\n" ≻ "\n\n" ≻ "\n" ≻ "," ≻ whitespace`
     */
    val SeparatorLadder: List<String> = listOf("\n\n\n", "\n\n", "\n", ",", " ")

    fun chooseSeparator(s: String): String {
        val normalized = s.replace("\r\n", "\n").replace('\r', '\n')
        return SeparatorLadder.firstOrNull { sep ->
            if (sep == " ") normalized.any { it == ' ' || it == '\t' }
            else normalized.contains(sep)
        } ?: " "
    }

    fun explainSeparator(s: String): String {
        val label = when (val sep = chooseSeparator(s)) {
            "\n\n\n" -> "\"\\n\\n\\n\" (triple blank)"
            "\n\n" -> "\"\\n\\n\" (blocks)"
            "\n" -> "\"\\n\" (lines)"
            " " -> "whitespace"
            "," -> "comma"
            else -> "'$sep'"
        }
        return "chosen separator: $label"
    }

    internal fun splitByChosen(s: String, sep: String): List<String> {
        val normalized = s.replace("\r\n", "\n").replace('\r', '\n')
        val parts = when (sep) {
            " " -> normalized.split(Regex("\\s+"))
            "\n" -> normalized.split("\n")
            "\n\n" -> normalized.split(Regex("\n{2,}"))
            "\n\n\n" -> normalized.split(Regex("\n{3,}"))
            else -> normalized.split(sep)
        }
        return parts.map { it.trim() }.filter { it.isNotEmpty() }
    }

    // ---------------------------------------------------------------------------
    // Layer 2 — combinators
    // ---------------------------------------------------------------------------

    /** Attach a field name to error paths (used by Layer 1). */
    fun <A> field(name: String, p: Parse<A>): Parse<A> =
        object : Parse<A> {
            override fun parseFrom(c: Cursor): Parsed<A> =
                p.parseFrom(c).let { r ->
                    when (r) {
                        is Parsed.Ok -> r
                        is Parsed.Err -> Parsed.err(r.error.inField(name))
                    }
                }
            override fun render(a: A): String = p.render(a)
        }

    /** Optional whitespace (`~` in templates) — zero or more. */
    val softWs: Parse<Unit> = from(
        { c ->
            c.skipWs()
            Parsed.ok(Unit)
        },
        { "" }
    )

    /** Discard one whitespace-separated word (`{_}` without a following literal/field). */
    val discardWord: Parse<Unit> = from({ c -> c.takeWord().map { } }, { "" })

    /**
     * Discard characters until [p] can succeed at the current position
     * (leave cursor at the start of that successful parse). Used for `{_}` before a field.
     */
    fun <A> discardUntilReady(p: Parse<A>): Parse<Unit> = from(
        { c ->
            var guard = 0
            val limit = c.rest.length + 1
            var done = false
            var err: ParseError? = null
            while (!done && guard < limit) {
                guard++
                val trial = c.fork()
                when (val r = p.parseFrom(trial)) {
                    is Parsed.Ok -> done = true
                    is Parsed.Err -> {
                        if (c.isEmpty) {
                            err = r.error
                            done = true
                        } else {
                            c.advance(1)
                        }
                    }
                }
            }
            if (err != null) Parsed.err(err) else Parsed.ok(Unit)
        },
        { "" }
    )

    /** Collection over the remaining input, split by [sep]. */
    fun <A> sepRest(sep: String, p: Parse<A>): Parse<List<A>> = sepBy(p, sep)

    /** Collection over text until [stop] (exclusive; [stop] is consumed). */
    fun <A> sepUntil(sep: String, stop: String, p: Parse<A>): Parse<List<A>> =
        object : Parse<List<A>> {
            override fun parseFrom(c: Cursor): Parsed<List<A>> =
                c.takeUntilLiteral(stop).flatMap { frag -> sepBy(p, sep).parse(frag) }
            override fun render(a: List<A>): String = a.joinToString(sep) { p.render(it) }
        }

    fun <A> renderColl(xs: Iterable<A>, sep: String, p: Parse<A>): String =
        xs.joinToString(sep) { p.render(it) }

    fun <A> sepBy(p: Parse<A>, sep: String): Parse<List<A>> =
        object : Parse<List<A>> {
            override fun parseFrom(c: Cursor): Parsed<List<A>> =
                c.takeSep(sep) { chunk ->
                    when (val r = p.parse(chunk)) {
                        is Parsed.Ok -> r
                        is Parsed.Err -> Parsed.err(r.error.inField("sep"))
                    }
                }
            override fun render(a: List<A>): String = a.joinToString(sep) { p.render(it) }
        }

    fun <A> lines(p: Parse<A>): Parse<List<A>> =
        object : Parse<List<A>> {
            override fun parseFrom(c: Cursor): Parsed<List<A>> {
                val rest = c.takeRest()
                val indexed = rest.lineSequence()
                    .mapIndexed { i, line -> line to i }
                    .filter { (line, _) -> line.isNotEmpty() }
                    .toList()
                return sequenceParsed(
                    indexed.map { (line, i) ->
                        when (val r = p.parse(line)) {
                            is Parsed.Ok -> r
                            is Parsed.Err -> Parsed.err(r.error.inField("line[$i]"))
                        }
                    }
                )
            }
            override fun render(a: List<A>): String = a.joinToString("\n") { p.render(it) }
        }

    fun <A> blocks(p: Parse<A>): Parse<List<A>> =
        object : Parse<List<A>> {
            override fun parseFrom(c: Cursor): Parsed<List<A>> {
                val rest = c.takeRest().replace("\r\n", "\n").replace('\r', '\n')
                val parts = rest.split(Regex("\n{2,}")).map { it.trim() }.filter { it.isNotEmpty() }
                return sequenceParsed(
                    parts.mapIndexed { i, block ->
                        when (val r = p.parse(block)) {
                            is Parsed.Ok -> r
                            is Parsed.Err -> Parsed.err(r.error.inField("block[$i]"))
                        }
                    }
                )
            }
            override fun render(a: List<A>): String = a.joinToString("\n\n") { p.render(it) }
        }

    fun <A> many(p: Parse<A>): Parse<List<A>> =
        object : Parse<List<A>> {
            override fun parseFrom(c: Cursor): Parsed<List<A>> {
                val out = ArrayList<A>()
                var err: ParseError? = null
                while (!c.isEmpty && err == null) {
                    val mark = c.absolutePos
                    when (val r = p.parseFrom(c)) {
                        is Parsed.Ok -> out.add(r.value)
                        is Parsed.Err -> {
                            if (c.absolutePos == mark) break
                            else err = r.error
                        }
                    }
                }
                return if (err != null) Parsed.err(err) else Parsed.ok(out)
            }
            override fun render(a: List<A>): String = a.joinToString("") { p.render(it) }
        }

    fun <A> many1(p: Parse<A>): Parse<List<A>> =
        many(p).emap(
            { xs ->
                if (xs.isEmpty()) Parsed.err(ParseError("expected at least one element"))
                else Parsed.ok(xs)
            },
            { it }
        )

    fun <A> opt(p: Parse<A>): Parse<A?> =
        object : Parse<A?> {
            override fun parseFrom(c: Cursor): Parsed<A?> {
                if (c.isEmpty) return Parsed.ok(null)
                val mark = c.absolutePos
                return when (val r = p.parseFrom(c)) {
                    is Parsed.Ok -> Parsed.ok(r.value)
                    is Parsed.Err ->
                        if (c.absolutePos == mark) Parsed.ok(null) else r
                }
            }
            override fun render(a: A?): String = a?.let { p.render(it) } ?: ""
        }

    /** Prefer [left]; if it fails without consuming input, try [right]. */
    fun <A> either(left: Parse<A>, right: Parse<A>): Parse<A> =
        object : Parse<A> {
            override fun parseFrom(c: Cursor): Parsed<A> {
                val mark = c.absolutePos
                return when (val r = left.parseFrom(c)) {
                    is Parsed.Ok -> r
                    is Parsed.Err ->
                        if (c.absolutePos != mark) r else right.parseFrom(c)
                }
            }
            override fun render(a: A): String = left.render(a)
        }

    fun <A> pair(p: Parse<A>, sep: String = "\n"): Parse<Pair<A, A>> =
        object : Parse<Pair<A, A>> {
            override fun parseFrom(c: Cursor): Parsed<Pair<A, A>> {
                val rest = c.takeRest()
                val chosen = if (rest.contains(sep)) sep else chooseSeparator(rest)
                val parts = splitByChosen(rest, chosen)
                return if (parts.size == 2) {
                    p.parse(parts[0]).flatMap { x ->
                        p.parse(parts[1]).map { y -> x to y }
                    }
                } else {
                    Parsed.err(
                        ParseError(
                            "expected exactly 2 parts separated by ${Cursor.preview(sep)}, got ${parts.size}"
                        )
                    )
                }
            }
            override fun render(a: Pair<A, A>): String =
                "${p.render(a.first)}$sep${p.render(a.second)}"
        }

    fun lit(s: String): Parse<Unit> =
        from({ c -> c.expectTemplateLiteral(s) }, { s })

    fun <A> value(p: Parse<A>): Parse<A> = p

    fun <A> valueUntil(stop: String, p: Parse<A>): Parse<A> = from(
        { c -> c.takeUntilLiteral(stop).flatMap { frag -> p.parse(frag) } },
        p::render
    )

    fun discardUntil(stop: String): Parse<Unit> =
        from({ c -> c.takeUntilLiteral(stop).map { } }, { "" })

    val end: Parse<Unit> = from({ it.expectEnd() }, { "" })

    /** Parse or throw with a short label (handy in worksheets). */
    fun <A> unsafe(p: Parse<A>, input: String): A =
        p.parse(input).getOrThrow()

    private val NumRegex = Regex("-?\\d+")

    /** Find every [regex] match in the remaining fragment and parse each match as [A]. */
    fun <A> extract(regex: Regex, p: Parse<A>): Parse<List<A>> =
        whole({ s ->
            sequenceParsed(
                regex.findAll(s).map { it.value }.toList().mapIndexed { i, matched ->
                    when (val r = p.parse(matched)) {
                        is Parsed.Ok -> r
                        is Parsed.Err -> Parsed.err(r.error.inField("extract[$i]"))
                    }
                }
            )
        })

    /** Extract every signed integer from noisy text. */
    val ints: Parse<List<Int>> = extract(NumRegex, int)

    /** Extract every signed long from noisy text. */
    val longs: Parse<List<Long>> = extract(NumRegex, long)

    // ---------------------------------------------------------------------------
    // Layer 0 — type-driven
    // ---------------------------------------------------------------------------

    /** Build a parser from [T] (atoms, collections via the separator ladder, products). */
    inline fun <reified T> of(): Parse<T> {
        @Suppress("UNCHECKED_CAST")
        return of(kotlin.reflect.typeOf<T>()) as Parse<T>
    }

    fun of(type: kotlin.reflect.KType): Parse<*> = Layer0.of(type)

    /** Register a custom [Parse] for [T] (used by layer 1 companions). */
    inline fun <reified T : Any> register(parser: Parse<T>) {
        register(T::class, parser)
    }

    fun <T : Any> register(klass: kotlin.reflect.KClass<T>, parser: Parse<T>) {
        Layer0.register(klass, parser)
    }

    /**
     * Layer 1: build a product parser from a format template (`{name}`, `{name:sep}`).
     * Field names are checked against the primary constructor immediately.
     */
    inline fun <reified T : Any> fmt(template: String): Parse<T> = fmt(T::class, template)

    fun <T : Any> fmt(klass: kotlin.reflect.KClass<T>, template: String): Parse<T> {
        val p = FmtDerive.build(klass, template)
        register(klass, p)
        return p
    }

    /** Print the separator ladder / structure [of] would use on [sample]. */
    inline fun <reified T> explain(sample: String): String =
        explain(kotlin.reflect.typeOf<T>(), sample)

    fun explain(type: kotlin.reflect.KType, sample: String): String =
        Layer0.explain(type, sample)
    }
}

/** Parse with [p], throwing on failure. */
fun <A> String.parse(p: Parse<A>): A = p.parse(this).getOrThrow()

/** Parse with [p], returning [Parsed]. */
fun <A> String.parseOrError(p: Parse<A>): Parsed<A> = p.parse(this)
