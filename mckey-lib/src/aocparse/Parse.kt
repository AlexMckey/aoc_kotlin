package aocparse

import grid.Board
import grid.MapGrid
import grid.asBoard
import grid.asMapGrid
import pos.Dir
import pos.Dirs
import pos.PosXY
import java.math.BigInteger

/**
 * Declarative AoC input parsing (aligned with Scala `Parse`).
 *
 * Four user-facing layers; combinators + cursor windows are the only runtime:
 *
 * | Layer | How | Role |
 * |-------|-----|------|
 * | **1** | type-driven [of] + separator ladder | `List<Int>`, `List<Pair<Int,Int>>`, … |
 * | **2** | `@Fmt` + runtime derive | expands into Layer 3 |
 * | **3** | combinators on [Parse] | `sepBy`, `lines`, `blocks`, `many`, `.opt`, `.attempt` |
 * | **4** | domain parsers next to the type | `Dir`, `PosXY`, `Board` |
 */
interface Parse<A> {
    fun parseFrom(c: Cursor): Parsed<A>

    /** Parse a complete fragment. Trailing newlines are allowed; other leftover is an error. */
    fun parse(input: String): Parsed<A> {
        val c = Cursor(input)
        return parseFrom(c).flatMap { v -> c.expectEnd().map { v } }
    }

    /**
     * Parse a complete fragment of newline-normalized input.
     *
     * Nothing may remain in the cursor window after the parser runs. Combinators
     * that already consumed trailing LFs as terminators still succeed. This is
     * not a byte-for-byte check of the original string.
     */
    fun parseExact(input: String): Parsed<A> {
        val c = Cursor(input)
        return parseFrom(c).flatMap { v -> c.expectEndExact().map { v } }
    }

    fun <B> map(f: (A) -> B): Parse<B> {
        val self = this
        return object : Parse<B> {
            override fun parseFrom(c: Cursor): Parsed<B> = self.parseFrom(c).map(f)
        }
    }

    fun <B> into(f: (A) -> B): Parse<B> = map(f)

    /**
     * Convert a successful value. A detached [ParseError] is attached to the
     * start of this token; an already positioned error is kept as-is.
     */
    fun <B> emap(f: (A) -> Parsed<B>): Parse<B> {
        val self = this
        return Parse.from { c ->
            val mark = c.absolutePos
            self.parseFrom(c).flatMap { value ->
                when (val r = f(value)) {
                    is Parsed.Ok -> r
                    is Parsed.Err -> Parsed.err(r.error.positionedIfDetached(c.origin, mark))
                }
            }
        }
    }

    /** Convert a successful value. Failure is attached to the start of this token. */
    fun <B> validate(f: (A) -> Result<B>): Parse<B> {
        val self = this
        return Parse.from { c ->
            val mark = c.absolutePos
            self.parseFrom(c).flatMap { value ->
                f(value).fold(
                    onSuccess = { Parsed.ok(it) },
                    onFailure = { Parsed.err(c.errorAt(mark, it.message ?: "invalid")) },
                )
            }
        }
    }

    /** Sequential continuation. Does not restore this parser if the continuation fails. */
    fun <B> flatMap(f: (A) -> Parse<B>): Parse<B> {
        val self = this
        return Parse.from { c -> self.parseFrom(c).flatMap { a -> f(a).parseFrom(c) } }
    }

    fun <B> zip(pb: Parse<B>): Parse<Pair<A, B>> =
        flatMap { a -> pb.map { b -> a to b } }

    /** Run [pb] after this parser and keep [pb]'s value. */
    fun <B> thenKeep(pb: Parse<B>): Parse<B> = flatMap { pb }

    /** Run [pb] after this parser and keep this parser's value. */
    fun <B> keepThen(pb: Parse<B>): Parse<A> = flatMap { a -> pb.map { a } }

    fun <O, C> between(open: Parse<O>, close: Parse<C>): Parse<A> =
        open.thenKeep(this).keepThen(close)

    /** Prefer this parser; if it is an empty failure, try [other]. */
    infix fun or(other: Parse<A>): Parse<A> = Parse.either(this, other)

    fun sepBy(sep: Sep): Parse<List<A>> = Parse.sepBy(this, sep)

    fun sepBy(spec: String): Parse<List<A>> = Parse.sepBy(this, spec)

    fun sepBy(spec: String, dropEmpty: Boolean): Parse<List<A>> = Parse.sepBy(this, spec, dropEmpty)

    fun sepBy1(sep: Sep): Parse<List<A>> = Parse.sepBy1(this, sep)

    fun sepBy1(spec: String): Parse<List<A>> = Parse.sepBy1(this, spec)

    fun sepBy1(spec: String, dropEmpty: Boolean): Parse<List<A>> = Parse.sepBy1(this, spec, dropEmpty)

    fun many(): Parse<List<A>> = Parse.many(this)

    fun many1(): Parse<List<A>> = Parse.many1(this)

    fun opt(): Parse<A?> = Parse.opt(this)

    /** Horizontal-whitespace separated list (`Sep.Hws`). Not [Word]. */
    fun words(): Parse<List<A>> = Parse.words(this)

    /** Comma-separated list with optional spaces/tabs around chunks (`Sep.comma`). */
    fun csv(): Parse<List<A>> = Parse.csv(this)

    fun glued(): Parse<List<A>> = Parse.glued(this)

    /** On failure, restore the cursor and report an empty failure. */
    fun attempt(): Parse<A> = Parse.attempt(this)

    /** On failure, report a committed failure (`or` / `.opt` will not retry). */
    fun cut(): Parse<A> = Parse.cut(this)

    fun lines(): Parse<List<A>> = Parse.lines(this)

    fun lines1(): Parse<List<A>> = Parse.lines1(this)

    fun blocks(): Parse<List<A>> = Parse.blocks(this)

    fun blocks1(): Parse<List<A>> = Parse.blocks1(this)

    companion object {

    fun <A> from(f: (Cursor) -> Parsed<A>): Parse<A> =
        object : Parse<A> {
            override fun parseFrom(c: Cursor): Parsed<A> = f(c)
        }

    fun <A> whole(f: (String) -> Parsed<A>): Parse<A> =
        from({ c -> f(c.takeRest()) })

    /** Total fragment parser for valid puzzle input — no error branch. */
    fun <A> total(f: (String) -> A): Parse<A> =
        whole({ s -> Parsed.ok(f(s)) })

    fun <A> pure(a: A): Parse<A> = from({ Parsed.ok(a) })

    // ---------------------------------------------------------------------------
    // Leaves — no leading whitespace skip
    // ---------------------------------------------------------------------------

    private fun isAsciiDigit(ch: Char): Boolean = ch >= '0' && ch <= '9'

    /** Optional `+`/`-`, then digits. `+123` is accepted. Overflow is a committed failure. */
    private fun <A> parseSignedIntegral(
        c: Cursor,
        label: String,
        convert: (String) -> A?,
    ): Parsed<A> {
        if (c.isEmpty) return Parsed.err(c.error("expected $label"))
        var end = 0
        val first = c.charAt(0)
        if (first == '+' || first == '-') end = 1
        val startDigits = end
        while (end < c.remaining && isAsciiDigit(c.charAt(end))) end++
        if (end == startDigits) {
            return Parsed.err(c.error("expected $label, got ${Cursor.preview(c.peek(8), 8)}"))
        }
        val token = c.sliceString(0, end)
        val v = convert(token)
        return if (v != null) {
            c.advance(end)
            Parsed.ok(v)
        } else {
            val err = c.error("invalid $label: $token").asCommitted()
            c.advance(end)
            Parsed.err(err)
        }
    }

    /**
     * Sign, digits, optional fraction, optional exponent. Stops before the next delimiter.
     * An incomplete exponent (`1e`, `1e+`) is not part of the token — the mantissa is kept.
     */
    private fun parseDoubleToken(c: Cursor): Parsed<Double> {
        if (c.isEmpty) return Parsed.err(c.error("expected Double"))
        var end = 0
        val first = c.charAt(0)
        if (first == '+' || first == '-') end = 1
        val startMantissa = end
        while (end < c.remaining && isAsciiDigit(c.charAt(end))) end++
        if (end < c.remaining && c.charAt(end) == '.') {
            end++
            while (end < c.remaining && isAsciiDigit(c.charAt(end))) end++
        }
        if (end == startMantissa || (end == startMantissa + 1 && c.charAt(startMantissa) == '.')) {
            return Parsed.err(c.error("expected Double, got ${Cursor.preview(c.peek(8), 8)}"))
        }
        if (end < c.remaining && (c.charAt(end) == 'e' || c.charAt(end) == 'E')) {
            val expMark = end
            end++
            if (end < c.remaining && (c.charAt(end) == '+' || c.charAt(end) == '-')) end++
            val expDigits = end
            while (end < c.remaining && isAsciiDigit(c.charAt(end))) end++
            if (end == expDigits) end = expMark
        }
        val token = c.sliceString(0, end)
        val v = token.toDoubleOrNull()
        return if (v != null) {
            c.advance(end)
            Parsed.ok(v)
        } else {
            val err = c.error("invalid Double: $token").asCommitted()
            c.advance(end)
            Parsed.err(err)
        }
    }

    val int: Parse<Int> = object : Parse<Int> {
        override fun parseFrom(c: Cursor): Parsed<Int> =
            parseSignedIntegral(c, "Int") { it.toIntOrNull() }
    }

    val long: Parse<Long> = object : Parse<Long> {
        override fun parseFrom(c: Cursor): Parsed<Long> =
            parseSignedIntegral(c, "Long") { it.toLongOrNull() }
    }

    val double: Parse<Double> = object : Parse<Double> {
        override fun parseFrom(c: Cursor): Parsed<Double> = parseDoubleToken(c)
    }

    val bigInt: Parse<BigInteger> = object : Parse<BigInteger> {
        override fun parseFrom(c: Cursor): Parsed<BigInteger> =
            parseSignedIntegral(c, "BigInt") { token ->
                try {
                    BigInteger(token)
                } catch (_: NumberFormatException) {
                    null
                }
            }
    }

    val char: Parse<Char> = object : Parse<Char> {
        override fun parseFrom(c: Cursor): Parsed<Char> {
            return if (c.isEmpty) Parsed.err(c.error("expected char"))
            else {
                val ch = c.charAt(0)
                c.advance(1)
                Parsed.ok(ch)
            }
        }
    }

    val boolean: Parse<Boolean> = object : Parse<Boolean> {
        override fun parseFrom(c: Cursor): Parsed<Boolean> {
            val mark = c.absolutePos
            return when (val token = c.takeWordHere()) {
                is Parsed.Err -> token
                is Parsed.Ok -> when (token.value.lowercase()) {
                    "true" -> Parsed.ok(true)
                    "false" -> Parsed.ok(false)
                    else -> Parsed.err(
                        c.errorAt(mark, "expected bool, got ${Cursor.preview(token.value)}").asCommitted()
                    )
                }
            }
        }
    }

    val word: Parse<Word> = object : Parse<Word> {
        override fun parseFrom(c: Cursor): Parsed<Word> = c.takeWordHere().map(::Word)
    }

    val line: Parse<Line> = object : Parse<Line> {
        override fun parseFrom(c: Cursor): Parsed<Line> = c.takeLine().map(::Line)
    }

    val rest: Parse<Rest> = object : Parse<Rest> {
        override fun parseFrom(c: Cursor): Parsed<Rest> = Parsed.ok(Rest(c.takeRest()))
    }

    val digits: Parse<Digits> = object : Parse<Digits> {
        override fun parseFrom(c: Cursor): Parsed<Digits> {
            val mark = c.absolutePos
            var i = 0
            val out = ArrayList<Int>()
            while (i < c.remaining && isAsciiDigit(c.charAt(i))) {
                out.add(c.charAt(i) - '0')
                i++
            }
            return if (out.isEmpty()) {
                c.restore(mark)
                Parsed.err(c.error("expected digits"))
            } else {
                c.advance(i)
                Parsed.ok(Digits(out))
            }
        }
    }

    val bits: Parse<Bits> = object : Parse<Bits> {
        override fun parseFrom(c: Cursor): Parsed<Bits> {
            val mark = c.absolutePos
            var i = 0
            val out = ArrayList<Boolean>()
            var done = false
            while (i < c.remaining && !done) {
                when (c.charAt(i)) {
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
            return if (out.isEmpty()) {
                c.restore(mark)
                Parsed.err(c.error("expected bits (#. or 10)"))
            } else {
                c.advance(i)
                Parsed.ok(Bits(out))
            }
        }
    }

    /**
     * One cardinal character: N/U/^, S/D/v, E/R/>, W/L/<.
     * Consumes only that character so glued tokens like `R8` work.
     * Unknown char is an empty failure (cursor is not advanced).
     */
    val dir: Parse<Dir> = object : Parse<Dir> {
        override fun parseFrom(c: Cursor): Parsed<Dir> {
            if (c.isEmpty) return Parsed.err(c.error("expected direction"))
            val ch = c.charAt(0)
            val d = dirFromChar[ch]
            return if (d != null) {
                c.advance(1)
                Parsed.ok(d)
            } else {
                Parsed.err(c.error("expected direction, got '$ch'"))
            }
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
     * Ragged rows are a [ParseError].
     */
    val board: Parse<Board> = from({ c ->
        val start = c.absolutePos
        val coreEnd = Sep.stripTrailingLFs(c.origin, start, c.limit)
        val lines = ArrayList<String>()
        var i = start
        while (i <= coreEnd) {
            val nl = c.origin.indexOf('\n', i)
            val rowEnd = if (nl < 0 || nl >= coreEnd) coreEnd else nl
            lines.add(c.origin.substring(i, rowEnd))
            i = if (nl < 0 || nl >= coreEnd) coreEnd + 1 else nl + 1
        }
        val w = lines.firstOrNull()?.length ?: 0
        val ragged = lines.indexOfFirst { it.length != w }
        if (ragged >= 0) {
            val rowStart = run {
                var p = start
                repeat(ragged) {
                    val nl = c.origin.indexOf('\n', p)
                    p = if (nl < 0 || nl >= coreEnd) coreEnd else nl + 1
                }
                p
            }
            Parsed.err(
                ParseError.at(
                    c.origin,
                    rowStart,
                    "ragged grid row: expected width $w, got ${lines[ragged].length}",
                )
            )
        } else {
            c.advanceToEnd()
            Parsed.ok(c.origin.substring(start, c.limit).asBoard())
        }
    })

    /**
     * Whole remaining fragment as a sparse char map ([grid.asMapGrid], skips `.`).
     */
    val mapGrid: Parse<MapGrid<Char>> = total({ it.asMapGrid() })

    /**
     * Coordinate pair: `3,4`, `3 4`, `3;4`, `(3,4)`.
     * Not in [of] — [pos.Dir] is a typealias of [PosXY], so `parse<PosXY>()`
     * would collide with a one-char direction. Use this combinator or `@Fmt`.
     */
    val pos: Parse<PosXY> = from({ c ->
        val paren = c.startsWith("(")
        if (paren) {
            c.advance(1)
            c.skipHSpace()
        }
        int.parseFrom(c).flatMap { x ->
            c.skipHSpace()
            if (c.startsWith(",") || c.startsWith(";")) {
                c.advance(1)
                c.skipHSpace()
            }
            int.parseFrom(c).flatMap { y ->
                if (paren) {
                    c.skipHSpace()
                    c.expectLiteral(")").map { PosXY(x, y) }
                } else Parsed.ok(PosXY(x, y))
            }
        }
    })

    // ---------------------------------------------------------------------------
    // Layer 1 — separator ladder
    // ---------------------------------------------------------------------------

    /** Strongest-to-weakest separators for type-driven `List<A>` parsing. */
    val SeparatorLadder: List<String> = Sep.Ladder.map { it.key }

    fun chooseSeparator(s: String): String {
        val core = Sep.stripTrailingLFs(Cursor.normalizeNewlines(s))
        return Sep.choose(core).key
    }

    /** Debug helper: which ladder separator Layer 1 would pick, and why. */
    fun explainSeparator(input: String): String {
        val core = Sep.stripTrailingLFs(Cursor.normalizeNewlines(input))
        val selected = Sep.choose(core)
        val present = Sep.Ladder.filter { sep ->
            when (sep) {
                Sep.Hws -> core.any { it == ' ' || it == '\t' }
                is Sep.Newline -> core.contains('\n')
                is Sep.Blank -> core.contains("\n\n")
                is Sep.Exact -> core.contains(sep.value)
                Sep.Glued -> false
            }
        }
        val shown = present.map { Cursor.preview(it.key) }
        return "selected separator: ${Cursor.preview(selected.key)}\ncandidates found: [${shown.joinToString(", ")}]"
    }

    internal fun ladderHint(sep: Sep): String =
        "separator ${Cursor.preview(sep.key)} was selected by Layer 1; consider List<List<*>> / List<Pair<*, *>> or explicit .sepBy(...)"

    internal fun <A> parseWindow(origin: String, lo: Int, hi: Int, p: Parse<A>): Parsed<A> {
        val sub = Cursor(origin, lo, hi)
        return p.parseFrom(sub).flatMap { v -> sub.expectEndExact().map { v } }
    }

    internal fun <A> collectWindows(
        origin: String,
        ranges: List<Pair<Int, Int>>,
        p: Parse<A>,
        path: (Int) -> String,
    ): Parsed<List<A>> {
        val out = ArrayList<A>(ranges.size)
        for (i in ranges.indices) {
            val (lo, hi) = ranges[i]
            when (val r = parseWindow(origin, lo, hi, p)) {
                is Parsed.Ok -> out.add(r.value)
                is Parsed.Err -> return Parsed.err(r.error.inField(path(i)))
            }
        }
        return Parsed.ok(out)
    }

    // ---------------------------------------------------------------------------
    // Layer 3 — combinators
    // ---------------------------------------------------------------------------

    fun <A> field(name: String, p: Parse<A>): Parse<A> =
        object : Parse<A> {
            override fun parseFrom(c: Cursor): Parsed<A> =
                p.parseFrom(c).let { r ->
                    when (r) {
                        is Parsed.Ok -> r
                        is Parsed.Err -> Parsed.err(r.error.inField(name))
                    }
                }
        }

    /** Optional horizontal whitespace (template `~`). */
    val softWs: Parse<Unit> = from(
        { c ->
            c.skipHSpace()
            Parsed.ok(Unit)
        }
    )

    /** Exact template literal, including any whitespace as written. */
    fun lit(s: String): Parse<Unit> =
        from({ c ->
            if (s.isEmpty()) Parsed.ok(Unit)
            else c.expectLiteral(s)
        })

    fun <A, B> zip(pa: Parse<A>, pb: Parse<B>): Parse<Pair<A, B>> = pa.zip(pb)

    fun <A, B> thenKeep(pa: Parse<A>, pb: Parse<B>): Parse<B> = pa.thenKeep(pb)

    fun <A, B> keepThen(pa: Parse<A>, pb: Parse<B>): Parse<A> = pa.keepThen(pb)

    fun <A, O, C> between(p: Parse<A>, open: Parse<O>, close: Parse<C>): Parse<A> =
        p.between(open, close)

    /**
     * Parse [A] in the fragment before [stop]. The stop literal is consumed even
     * if the fragment parser fails, so a later `or` alternative is not tried.
     */
    fun <A> valueUntil(stop: String, p: Parse<A>): Parse<A> =
        from({ c ->
            when (val w = c.takeUntilWindow(stop)) {
                is Parsed.Err -> w
                is Parsed.Ok -> {
                    val frag = w.value
                    val parsed = p.parseFrom(frag).flatMap { v -> frag.expectEndExact().map { v } }
                    when (parsed) {
                        is Parsed.Ok -> parsed
                        is Parsed.Err -> Parsed.err(parsed.error.asCommitted())
                    }
                }
            }
        })

    /**
     * Like [valueUntil], then split the fragment with [spec]. The stop literal
     * is consumed even if the collection parser fails.
     */
    fun <A> sepUntil(spec: String, stop: String, p: Parse<A>): Parse<List<A>> =
        from({ c ->
            when (val w = c.takeUntilWindow(stop)) {
                is Parsed.Err -> w
                is Parsed.Ok -> {
                    val frag = w.value
                    val parsed = sepBy(p, spec).parseFrom(frag).flatMap { xs ->
                        frag.expectEndExact().map { xs }
                    }
                    when (parsed) {
                        is Parsed.Ok -> parsed
                        is Parsed.Err -> Parsed.err(parsed.error.asCommitted())
                    }
                }
            }
        })

    fun <A> sepBy(p: Parse<A>, spec: String): Parse<List<A>> {
        val sep = Sep.parseSpec(spec).getOrElse { return specError(it.message ?: spec) }
        return sepBy(p, sep)
    }

    fun <A> sepBy(p: Parse<A>, spec: String, dropEmpty: Boolean): Parse<List<A>> {
        val sep = Sep.parseSpec(spec).getOrElse { return specError(it.message ?: spec) }
        return sepBySep(p, sep.withDropEmpty(dropEmpty))
    }

    fun <A> sepBy(p: Parse<A>, sep: Sep): Parse<List<A>> =
        if (sep is Sep.Exact && sep.value.isEmpty()) specError("empty separator (use Sep.Glued)")
        else sepBySep(p, sep)

    fun <A> sepBy1(p: Parse<A>, spec: String): Parse<List<A>> {
        val sep = Sep.parseSpec(spec).getOrElse { return specError(it.message ?: spec) }
        return sepBy1(p, sep)
    }

    fun <A> sepBy1(p: Parse<A>, spec: String, dropEmpty: Boolean): Parse<List<A>> {
        val sep = Sep.parseSpec(spec).getOrElse { return specError(it.message ?: spec) }
        return sepBy1Sep(p, sep.withDropEmpty(dropEmpty))
    }

    fun <A> sepBy1(p: Parse<A>, sep: Sep): Parse<List<A>> =
        if (sep is Sep.Exact && sep.value.isEmpty()) specError("empty separator (use Sep.Glued)")
        else sepBy1Sep(p, sep)

    private fun <A> specError(msg: String): Parse<A> =
        from({ c -> Parsed.err(c.error(msg)) })

    private fun <A> sepBy1Sep(p: Parse<A>, sep: Sep): Parse<List<A>> =
        from({ c ->
            val mark = c.absolutePos
            sepBySep(p, sep).parseFrom(c).flatMap { xs ->
                if (xs.isEmpty()) {
                    c.restore(mark)
                    Parsed.err(c.error("expected at least one element"))
                } else Parsed.ok(xs)
            }
        })

    private fun <A> sepBySep(p: Parse<A>, sep: Sep): Parse<List<A>> =
        if (sep is Sep.Glued) glued(p)
        else from({ c -> splitAndCollect(c, sep, { i -> "[$i]" }, p) })

    /**
     * Repeat [p] with no separator. Newlines between items are skipped (wrapped paths).
     * A window of only newlines is `emptyList()`, not an error.
     */
    fun <A> glued(p: Parse<A>): Parse<List<A>> =
        object : Parse<List<A>> {
            override fun parseFrom(c: Cursor): Parsed<List<A>> {
                val out = ArrayList<A>()
                var i = 0
                var continueLoop = true
                var err: ParseError? = null
                while (continueLoop && !c.isEmpty) {
                    val beforeSkip = c.absolutePos
                    c.skipNewlines()
                    if (c.isEmpty) {
                        continueLoop = false
                    } else {
                        val mark = c.absolutePos
                        when (val r = p.parseFrom(c)) {
                            is Parsed.Ok ->
                                if (c.absolutePos == mark) {
                                    c.restore(beforeSkip)
                                    continueLoop = false
                                } else {
                                    out.add(r.value)
                                    i++
                                }
                            is Parsed.Err -> {
                                if (c.absolutePos == mark) c.restore(beforeSkip)
                                val labeled = r.error.inField("[$i]")
                                err = if (labeled.committed || c.absolutePos > beforeSkip) {
                                    labeled.asCommitted()
                                } else labeled
                                continueLoop = false
                            }
                        }
                    }
                }
                return if (err != null) Parsed.err(err) else Parsed.ok(out)
            }
        }

    /** Split the remaining window, parse each range, restore the outer cursor on failure. */
    internal fun <A> splitAndCollect(
        c: Cursor,
        sep: Sep,
        path: (Int) -> String,
        p: Parse<A>,
    ): Parsed<List<A>> {
        val start = c.absolutePos
        val end = c.limit
        val coreEnd = Sep.stripTrailingLFs(c.origin, start, end)
        val ranges = Sep.splitRanges(c.origin, start, coreEnd, sep)
        return when (val collected = collectWindows(c.origin, ranges, p, path)) {
            is Parsed.Ok -> {
                c.advanceToEnd()
                collected
            }
            is Parsed.Err -> {
                c.restore(start)
                val started = collected.error.committed || ranges.any { (lo, hi) -> hi > lo }
                Parsed.err(if (started) collected.error.asCommitted() else collected.error)
            }
        }
    }

    fun <A> lines(p: Parse<A>): Parse<List<A>> =
        from({ c -> splitAndCollect(c, Sep.Newline(dropEmpty = true), { i -> "line[$i]" }, p) })

    fun <A> lines1(p: Parse<A>): Parse<List<A>> =
        from({ c ->
            val mark = c.absolutePos
            lines(p).parseFrom(c).flatMap { xs ->
                if (xs.isEmpty()) {
                    c.restore(mark)
                    Parsed.err(c.error("expected at least one line"))
                } else Parsed.ok(xs)
            }
        })

    fun <A> blocks(p: Parse<A>): Parse<List<A>> =
        from({ c -> splitAndCollect(c, Sep.Blank(dropEmpty = true), { i -> "block[$i]" }, p) })

    fun <A> blocks1(p: Parse<A>): Parse<List<A>> =
        from({ c ->
            val mark = c.absolutePos
            blocks(p).parseFrom(c).flatMap { xs ->
                if (xs.isEmpty()) {
                    c.restore(mark)
                    Parsed.err(c.error("expected at least one block"))
                } else Parsed.ok(xs)
            }
        })

    fun <A> many(p: Parse<A>): Parse<List<A>> =
        object : Parse<List<A>> {
            override fun parseFrom(c: Cursor): Parsed<List<A>> {
                val out = ArrayList<A>()
                var err: ParseError? = null
                var continueLoop = true
                while (continueLoop && !c.isEmpty) {
                    val mark = c.absolutePos
                    when (val r = p.parseFrom(c)) {
                        is Parsed.Ok ->
                            if (c.absolutePos == mark) continueLoop = false
                            else out.add(r.value)
                        is Parsed.Err -> {
                            if (c.absolutePos == mark && !r.error.committed) continueLoop = false
                            else {
                                err = r.error.asCommitted()
                                continueLoop = false
                            }
                        }
                    }
                }
                return if (err != null) Parsed.err(err) else Parsed.ok(out)
            }
        }

    fun <A> many1(p: Parse<A>): Parse<List<A>> =
        from({ c ->
            many(p).parseFrom(c).flatMap { xs ->
                if (xs.isEmpty()) Parsed.err(c.error("expected at least one element"))
                else Parsed.ok(xs)
            }
        })

    fun <A> opt(p: Parse<A>): Parse<A?> =
        object : Parse<A?> {
            override fun parseFrom(c: Cursor): Parsed<A?> {
                val mark = c.absolutePos
                return when (val r = p.parseFrom(c)) {
                    is Parsed.Ok -> Parsed.ok(r.value)
                    is Parsed.Err ->
                        if (isEmptyFailure(c, mark, r.error)) Parsed.ok(null) else r
                }
            }
        }

    /** Prefer [left]; if it is an empty failure, try [right]. */
    fun <A> either(left: Parse<A>, right: Parse<A>): Parse<A> =
        object : Parse<A> {
            override fun parseFrom(c: Cursor): Parsed<A> {
                val mark = c.absolutePos
                return when (val r = left.parseFrom(c)) {
                    is Parsed.Ok -> r
                    is Parsed.Err ->
                        if (!isEmptyFailure(c, mark, r.error)) r
                        else when (val r2 = right.parseFrom(c)) {
                            is Parsed.Ok -> r2
                            is Parsed.Err -> Parsed.err(mergeErrors(r.error, r2.error))
                        }
                }
            }
        }

    /** Restore the cursor and report any failure as empty. */
    fun <A> attempt(p: Parse<A>): Parse<A> =
        from({ c ->
            val mark = c.absolutePos
            when (val r = p.parseFrom(c)) {
                is Parsed.Ok -> r
                is Parsed.Err -> {
                    c.restore(mark)
                    Parsed.err(r.error.asEmpty())
                }
            }
        })

    /** Report any failure as committed. */
    fun <A> cut(p: Parse<A>): Parse<A> =
        from({ c ->
            when (val r = p.parseFrom(c)) {
                is Parsed.Ok -> r
                is Parsed.Err -> Parsed.err(r.error.asCommitted())
            }
        })

    /** Horizontal-whitespace separated list. Not [Word]. */
    fun <A> words(p: Parse<A>): Parse<List<A>> = p.sepBy(Sep.Hws)

    /** Comma-separated list with optional spaces/tabs around every chunk. */
    fun <A> csv(p: Parse<A>): Parse<List<A>> = p.sepBy(Sep.comma)

    private fun isEmptyFailure(c: Cursor, mark: Int, e: ParseError): Boolean =
        !e.committed && c.absolutePos == mark

    private fun expectationBody(message: String): String? {
        val oneOf = "expected one of: "
        val expected = "expected "
        return when {
            message.startsWith(oneOf) -> message.substring(oneOf.length)
            message.startsWith(expected) -> message.substring(expected.length)
            else -> null
        }
    }

    private fun splitExpectationValues(body: String): List<String> =
        body.split(Regex("\\s*\\|\\s*")).map { it.trim() }.filter { it.isNotEmpty() }

    private fun renderExpected(values: List<String>): String =
        when (val distinct = values.distinct()) {
            emptyList<String>() -> "expected value"
            else -> if (distinct.size == 1) "expected ${distinct[0]}"
            else "expected one of: ${distinct.joinToString(" | ")}"
        }

    private fun preferredBase(e1: ParseError, e2: ParseError): ParseError =
        when {
            e1.source != null && e2.source == null -> e1
            e1.source == null && e2.source != null -> e2
            else -> e1
        }

    private fun chooseMoreSpecific(e1: ParseError, e2: ParseError): ParseError {
        val base = preferredBase(e1, e2)
        val b1 = expectationBody(e1.message)
        val b2 = expectationBody(e2.message)
        return when {
            b1 != null && b2 == null -> base.withMessage(e2.message)
            b1 == null && b2 != null -> base.withMessage(e1.message)
            else -> base
        }
    }

    internal fun betterError(current: ParseError?, next: ParseError): ParseError =
        if (current == null) next else mergeErrors(current, next)

    internal fun mergeErrors(e1: ParseError, e2: ParseError): ParseError =
        when {
            e1.offset > e2.offset -> e1
            e2.offset > e1.offset -> e2
            else -> mergeExpectedAtSameOffset(e1, e2)
        }

    private fun mergeExpectedAtSameOffset(e1: ParseError, e2: ParseError): ParseError {
        val mergedPath = if (e1.path == e2.path) e1.path else ""
        val base = preferredBase(e1, e2)
        val left = expectationBody(e1.message)
        val right = expectationBody(e2.message)
        return if (left != null && right != null) {
            val values = splitExpectationValues(left) + splitExpectationValues(right)
            base.withMessage(renderExpected(values)).withPath(mergedPath)
        } else {
            chooseMoreSpecific(e1, e2).withPath(mergedPath)
        }
    }

    /** Succeed if only trailing newlines remain (same rule as [parse]). */
    val end: Parse<Unit> = from({ it.expectEnd() })

    fun <A> unsafe(p: Parse<A>, input: String): A =
        p.parse(input).getOrThrow()

    private val NumRegex = Regex("-?\\d+")

    /**
     * One token at the current position (`Matcher.region` + `lookingAt`).
     * Does not search the remainder — that is [extract]. Empty matches are
     * rejected (empty failure). Not part of `@Fmt`.
     */
    fun regex(pattern: Regex, expected: String): Parse<String> =
        from({ c ->
            val m = pattern.toPattern().matcher(c.origin)
            m.region(c.absolutePos, c.limit)
            if (!m.lookingAt()) Parsed.err(c.error("expected $expected"))
            else {
                val n = m.end() - m.start()
                if (n == 0) Parsed.err(c.error("regex for $expected matched an empty string"))
                else {
                    val token = c.origin.substring(m.start(), m.end())
                    c.advance(n)
                    Parsed.ok(token)
                }
            }
        })

    /**
     * Collect every non-overlapping match of [regex] in the remaining window and
     * parse each match as [A]. A zero-width match is an error — use a pattern
     * that always consumes characters (`\\d+`, not `\\d*`).
     */
    fun <A> extract(regex: Regex, p: Parse<A>): Parse<List<A>> =
        from({ c ->
            val start = c.absolutePos
            val matcher = regex.toPattern().matcher(c.origin)
            matcher.region(start, c.limit)
            val ranges = ArrayList<Pair<Int, Int>>()
            var zeroWidthAt = -1
            while (matcher.find() && zeroWidthAt < 0) {
                if (matcher.end() == matcher.start()) zeroWidthAt = matcher.start()
                else ranges.add(matcher.start() to matcher.end())
            }
            if (zeroWidthAt >= 0) {
                Parsed.err(c.errorAt(zeroWidthAt, "extract regex matched an empty string"))
            } else when (val collected = collectWindows(c.origin, ranges, p) { i -> "extract[$i]" }) {
                is Parsed.Ok -> {
                    c.advanceToEnd()
                    collected
                }
                is Parsed.Err -> {
                    c.restore(start)
                    Parsed.err(collected.error.asCommitted())
                }
            }
        })

    val ints: Parse<List<Int>> = extract(NumRegex, int)

    val longs: Parse<List<Long>> = extract(NumRegex, long)

    // ---------------------------------------------------------------------------
    // Layer 1 — type-driven
    // ---------------------------------------------------------------------------

    inline fun <reified T> of(): Parse<T> {
        @Suppress("UNCHECKED_CAST")
        return of(kotlin.reflect.typeOf<T>()) as Parse<T>
    }

    fun of(type: kotlin.reflect.KType): Parse<*> = Layer0.of(type)

    inline fun <reified T : Any> register(parser: Parse<T>) {
        register(T::class, parser)
    }

    fun <T : Any> register(klass: kotlin.reflect.KClass<T>, parser: Parse<T>) {
        Layer0.register(klass, parser)
    }

    inline fun <reified T : Any> fmt(template: String, margin: Boolean = false): Parse<T> =
        fmt(T::class, template, margin)

    fun <T : Any> fmt(klass: kotlin.reflect.KClass<T>, template: String, margin: Boolean = false): Parse<T> {
        val p = FmtDerive.build(klass, template, margin)
        register(klass, p)
        return p
    }

    inline fun <reified T> explain(sample: String): String =
        explain(kotlin.reflect.typeOf<T>(), sample)

    fun explain(type: kotlin.reflect.KType, sample: String): String =
        Layer0.explain(type, sample)
    }
}

fun <A> String.parse(p: Parse<A>): A = p.parse(this).getOrThrow()

fun <A> String.parseOrError(p: Parse<A>): Parsed<A> = p.parse(this)
