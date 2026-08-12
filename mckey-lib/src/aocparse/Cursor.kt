package aocparse

/**
 * Mutable view into remaining input for sequential [Parse] parsing.
 *
 * Holds an absolute offset into the original string so large AoC inputs
 * stay cheap to scan.
 */
class Cursor(val origin: String, private var pos: Int = 0) {

    /** Remaining unparsed text. */
    val rest: String get() = origin.substring(pos)

    val isEmpty: Boolean get() = pos >= origin.length

    /** Absolute character offset in [origin]. */
    val absolutePos: Int get() = pos

    val lineCol: Pair<Int, Int> get() = lineColAt(origin, pos)

    fun error(message: String): ParseError {
        val (line, col) = lineCol
        return ParseError.at(line, col, message)
    }

    /** Skip Unicode whitespace. */
    fun skipWs() {
        val r = rest
        val n = r.indexOfFirst { !it.isWhitespace() }
        pos += if (n < 0) r.length else n
    }

    /** Skip horizontal spaces/tabs only (not newlines). */
    fun skipHSpace() {
        val r = rest
        val n = r.indexOfFirst { it != ' ' && it != '\t' }
        pos += if (n < 0) r.length else n
    }

    /** Require at least one whitespace character. */
    fun expectWs(): Parsed<Unit> {
        val before = pos
        skipWs()
        return if (pos == before) Parsed.err(error("expected whitespace"))
        else Parsed.ok(Unit)
    }

    /** Match exact literal at the current position (no auto-ws). */
    fun expectLiteral(lit: String): Parsed<Unit> {
        val r = rest
        return if (r.startsWith(lit)) {
            pos += lit.length
            Parsed.ok(Unit)
        } else {
            Parsed.err(
                error(
                    "expected literal ${preview(lit)}, got ${preview(r, lit.length.coerceAtLeast(8))}"
                )
            )
        }
    }

    /**
     * Match a template literal: a pure whitespace run is one-or-more whitespace;
     * otherwise an exact match.
     */
    fun expectTemplateLiteral(lit: String): Parsed<Unit> = when {
        lit.isEmpty() -> Parsed.ok(Unit)
        lit.all { it.isWhitespace() } -> {
            if (lit.contains('\n')) {
                if (rest.startsWith(lit)) expectLiteral(lit)
                else {
                    val before = pos
                    skipWs()
                    if (pos == before) Parsed.err(error("expected whitespace ${preview(lit)}"))
                    else Parsed.ok(Unit)
                }
            } else expectWs()
        }
        else -> expectLiteral(lit)
    }

    /** Take the next run of non-whitespace characters (leading h-space skipped). */
    fun takeWord(): Parsed<String> {
        skipHSpace()
        val r = rest
        if (r.isEmpty()) return Parsed.err(error("expected word"))
        val n = r.indexOfFirst { it.isWhitespace() }
        val end = if (n < 0) r.length else n
        if (end == 0) return Parsed.err(error("expected word"))
        val word = r.substring(0, end)
        pos += end
        return Parsed.ok(word)
    }

    /**
     * Consume the current line, not including the line terminator.
     * Empty lines are valid. Fails only when the cursor is already at the end.
     */
    fun takeLine(): Parsed<String> {
        if (isEmpty) return Parsed.err(error("expected line"))
        val r = rest
        val n = r.indexOf('\n')
        return if (n < 0) {
            Parsed.ok(takeRest().trimEnd('\r'))
        } else {
            val raw = r.substring(0, n)
            val line = if (raw.endsWith('\r')) raw.dropLast(1) else raw
            advance(n + 1)
            Parsed.ok(line)
        }
    }

    /** Consume and return all remaining input. */
    fun takeRest(): String {
        val r = rest
        pos = origin.length
        return r
    }

    val peek: String get() = rest

    /** Independent cursor at the same absolute position (for speculative parses). */
    fun fork(): Cursor = Cursor(origin, pos)

    fun advance(n: Int) {
        require(n >= 0) { "advance by negative" }
        pos = (pos + n).coerceAtMost(origin.length)
    }

    /** Find [pat] in rest; return text before it and advance past [pat]. */
    fun takeUntilLiteral(pat: String): Parsed<String> {
        if (pat.isEmpty()) return Parsed.ok(takeRest())
        val r = rest
        val i = r.indexOf(pat)
        return if (i < 0) {
            Parsed.err(error("expected to find ${preview(pat)} in ${preview(r, 40)}"))
        } else {
            val before = r.substring(0, i)
            pos += i + pat.length
            Parsed.ok(before)
        }
    }

    /** Split remaining input by [sep] and parse each non-empty chunk with [f]. */
    fun <T> takeSep(sep: String, f: (String) -> Parsed<T>): Parsed<List<T>> {
        val whole = takeRest()
        if (whole.isEmpty()) return Parsed.ok(emptyList())
        val chunks = if (sep.isEmpty()) {
            whole.split(Regex("\\s+")).filter { it.isNotEmpty() }
        } else {
            whole.split(sep).filter { it.isNotEmpty() }
        }
        return sequenceParsed(chunks.map(f))
    }

    /** Require that only trailing whitespace remains. */
    fun expectEnd(): Parsed<Unit> {
        skipWs()
        return if (!isEmpty) Parsed.err(error("unexpected trailing input: ${preview(rest, 40)}"))
        else Parsed.ok(Unit)
    }

    companion object {
        operator fun invoke(input: String): Cursor = Cursor(input, 0)

        fun preview(s: String, max: Int = 16): String {
            val t = s.take(max)
            return if (s.length > max) "$t…" else "\"$t\""
        }

        fun lineColAt(s: String, index: Int): Pair<Int, Int> {
            val byte = index.coerceAtMost(s.length)
            var line = 1
            var col = 1
            var i = 0
            while (i < byte) {
                if (s[i] == '\n') {
                    line += 1
                    col = 1
                } else {
                    col += 1
                }
                i += 1
            }
            return line to col
        }
    }
}
