package aocparse

/**
 * Mutable view into remaining input for sequential [Parse] parsing.
 *
 * Zero-copy windows over normalized input: an absolute `[pos, limit)` range into
 * a newline-normalized origin, so sub-parses keep real line/column positions
 * without slicing the source. This is not allocation-free — normalization,
 * tokens, collections, and split bounds still allocate.
 */
class Cursor internal constructor(
    val origin: String,
    private var pos: Int,
    val limit: Int,
    private val base: Int,
) {
    internal constructor(origin: String, pos: Int, limit: Int) :
        this(origin, pos, limit, pos)

    init {
        require(base >= 0) { "negative cursor base" }
        require(base <= pos) { "cursor position before base" }
        require(pos <= limit) { "cursor position after limit" }
        require(limit <= origin.length) { "cursor limit after source end" }
    }

    val remaining: Int get() = (limit - pos).coerceAtLeast(0)

    val isEmpty: Boolean get() = pos >= limit

    /** Absolute character offset in [origin]. */
    val absolutePos: Int get() = pos

    val lineCol: Pair<Int, Int> get() = lineColAt(origin, pos)

    /** Remaining window (allocates). Prefer index-based methods on hot paths. */
    val rest: String get() = origin.substring(pos, limit)

    /** Lookahead copy of up to [n] characters. Does not move the cursor. */
    fun peek(n: Int): String {
        val count = n.coerceAtLeast(0).coerceAtMost(remaining)
        return origin.substring(pos, pos + count)
    }

    fun charAt(rel: Int): Char {
        require(rel >= 0 && rel < remaining) { "charAt outside cursor window" }
        return origin[pos + rel]
    }

    internal fun sliceString(relFrom: Int, relTo: Int): String {
        require(relFrom >= 0 && relTo >= relFrom && relTo <= remaining) {
            "sliceString outside cursor window"
        }
        return origin.substring(pos + relFrom, pos + relTo)
    }

    fun startsWith(lit: String): Boolean {
        val n = lit.length
        return pos + n <= limit && origin.startsWith(lit, pos)
    }

    fun error(message: String): ParseError = errorAt(pos, message)

    fun errorAt(absPos: Int, message: String): ParseError =
        ParseError.at(origin, absPos.coerceAtLeast(base).coerceAtMost(limit), message)

    fun currentLine(): String = ParseError.currentLineAt(origin, pos)

    fun skipHSpace() {
        while (pos < limit && (origin[pos] == ' ' || origin[pos] == '\t')) pos++
    }

    fun skipNewlines() {
        while (pos < limit && origin[pos] == '\n') pos++
    }

    fun expectHSpace(): Parsed<Unit> {
        val before = pos
        skipHSpace()
        return if (pos == before) Parsed.err(error("expected horizontal whitespace"))
        else Parsed.ok(Unit)
    }

    fun expectLiteral(lit: String): Parsed<Unit> {
        return if (startsWith(lit)) {
            pos += lit.length
            Parsed.ok(Unit)
        } else {
            Parsed.err(
                error("expected literal ${preview(lit)}, got ${preview(peek(lit.length.coerceAtLeast(8)))}")
            )
        }
    }

    /** Word at the current character — no skip. */
    fun takeWordHere(): Parsed<String> {
        if (isEmpty || origin[pos].isWhitespace()) return Parsed.err(error("expected word"))
        val start = pos
        while (pos < limit && !origin[pos].isWhitespace()) pos++
        return Parsed.ok(origin.substring(start, pos))
    }

    /**
     * Consume the current line, not including the line terminator.
     * An empty window is a valid blank line (`""`), not an error.
     */
    fun takeLine(): Parsed<String> {
        if (isEmpty) return Parsed.ok("")
        val start = pos
        val nl = origin.indexOf('\n', pos)
        return if (nl < 0 || nl >= limit) {
            pos = limit
            Parsed.ok(origin.substring(start, limit))
        } else {
            pos = nl + 1
            Parsed.ok(origin.substring(start, nl))
        }
    }

    fun takeRest(): String {
        val r = rest
        pos = limit
        return r
    }

    /** Window inside `[base, limit)`. May begin before current `pos`, but not before [base]. */
    fun absoluteWindow(from: Int, until: Int): Cursor {
        val lo = from.coerceAtLeast(base).coerceAtMost(limit)
        val hi = until.coerceAtLeast(lo).coerceAtMost(limit)
        return Cursor(origin, lo, hi, lo)
    }

    /**
     * Move forward by [n] characters. [n] must fit in the remaining window
     * (`0 <= n <= remaining`). To consume the rest, use `advance(remaining)`.
     */
    fun advance(n: Int) {
        require(n >= 0 && n <= remaining) { "advance outside cursor window" }
        pos += n
    }

    fun advanceToEnd() {
        pos = limit
    }

    /**
     * Roll the cursor back to a previously saved [absolutePos] in this window.
     * [saved] must come from this cursor before the parse being undone.
     */
    fun restore(saved: Int) {
        require(saved in base..limit) { "restore out of window" }
        pos = saved
    }

    /** Isolate the fragment before [pat]. [pat] is consumed on this cursor. */
    fun takeUntilWindow(pat: String): Parsed<Cursor> {
        if (pat.isEmpty()) {
            return Parsed.err(error("stop literal must be non-empty (use :glued for no separator)"))
        }
        val i = indexOfInWindow(pat)
        return if (i < 0) {
            Parsed.err(error("expected to find ${preview(pat)} in ${preview(peek(40), 40)}"))
        } else {
            val sub = Cursor(origin, pos, i)
            pos = i + pat.length
            Parsed.ok(sub)
        }
    }

    /** Trailing newlines are allowed (AoC files always end with LF). */
    fun expectEnd(): Parsed<Unit> {
        skipNewlines()
        return if (!isEmpty) Parsed.err(error("unexpected trailing input: ${preview(peek(40), 40)}"))
        else Parsed.ok(Unit)
    }

    /** Nothing may remain, including a trailing newline. */
    fun expectEndExact(): Parsed<Unit> {
        return if (!isEmpty) Parsed.err(error("unexpected trailing input: ${preview(peek(40), 40)}"))
        else Parsed.ok(Unit)
    }

    private fun indexOfInWindow(pat: String): Int {
        val i = origin.indexOf(pat, pos)
        return if (i >= 0 && i + pat.length <= limit) i else -1
    }

    companion object {
        operator fun invoke(input: String): Cursor {
            val n = normalizeNewlines(input)
            return Cursor(n, 0, n.length, 0)
        }

        /** Single CRLF/CR → LF conversion used by every parse path. */
        fun normalizeNewlines(s: String): String =
            if (s.indexOf('\r') < 0) s else s.replace("\r\n", "\n").replace('\r', '\n')

        fun preview(s: String, max: Int = 16): String {
            val shown = buildString {
                for (ch in s.take(max)) {
                    when (ch) {
                        '\n' -> append("\\n")
                        '\r' -> append("\\r")
                        '\t' -> append("\\t")
                        '\\' -> append("\\\\")
                        '"' -> append("\\\"")
                        else -> if (ch.isISOControl()) append("\\u%04x".format(ch.code)) else append(ch)
                    }
                }
            }
            val suffix = if (s.length > max) "…" else ""
            return "\"$shown$suffix\""
        }

        fun lineColAt(s: String, index: Int): Pair<Int, Int> {
            val at = index.coerceAtMost(s.length).coerceAtLeast(0)
            var line = 1
            var col = 1
            var i = 0
            while (i < at) {
                if (s[i] == '\n') {
                    line += 1
                    col = 1
                } else {
                    col += 1
                }
                i++
            }
            return line to col
        }
    }
}
