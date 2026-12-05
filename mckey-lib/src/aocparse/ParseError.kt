package aocparse

/** Error produced by [Parse]. Line, column, and snippet are computed only when shown.
 *
 * `source = null` is a detached semantic error (`ParseError("invalid turn")`) and
 * is not shown as position `1:1`. `source = ""` is a real empty input.
 */
data class ParseError(
    val message: String,
    val offset: Int = 0,
    val source: String? = null,
    val path: String = "",
    val committed: Boolean = false,
) {
    val lineCol: Pair<Int, Int> by lazy {
        source?.let { Cursor.lineColAt(it, offset) } ?: (1 to 1)
    }

    val snippet: String by lazy {
        source?.let { currentLineAt(it, offset) } ?: ""
    }

    val line: Int get() = lineCol.first

    val col: Int get() = lineCol.second

    fun inField(field: String): ParseError {
        val next = when {
            path.isEmpty() -> field
            path.startsWith("[") -> "$field$path"
            else -> "$field.$path"
        }
        return copy(path = next)
    }

    fun withMessage(next: String): ParseError = copy(message = next)

    fun withPath(next: String): ParseError = copy(path = next)

    /** Mark this failure as committed: `or` / `.opt` must not try another branch. */
    fun asCommitted(): ParseError = copy(committed = true)

    /** Mark this failure as empty: `or` / `.opt` may retry from the same cursor. */
    fun asEmpty(): ParseError = copy(committed = false)

    /** Attach this error to [source] at [offset] if it has no source yet. */
    fun positionedIfDetached(source: String, offset: Int): ParseError =
        if (this.source != null) this
        else at(source, offset, message).withPath(path).copy(committed = committed)

    override fun toString(): String {
        if (source == null) {
            val where = if (path.isEmpty()) "" else " ($path)"
            return "parse error$where: $message"
        }
        val loc = "$line:$col"
        val where = if (path.isEmpty()) loc else "$loc ($path)"
        val head = "parse error at $where: $message"
        if (snippet.isEmpty()) return head
        val (shown, caretCol) = fitSnippet(snippet, col)
        val caret = " ".repeat((caretCol - 1).coerceAtLeast(0)) + "^"
        return "$head\n$shown\n$caret"
    }

    companion object {
        fun at(source: String, offset: Int, message: String): ParseError =
            ParseError(
                message,
                offset.coerceAtLeast(0).coerceAtMost(source.length),
                source,
            )

        internal fun currentLineAt(source: String, offset: Int): String {
            if (source.isEmpty()) return ""
            val at = offset.coerceAtLeast(0).coerceAtMost(source.length)
            var lo = at
            while (lo > 0 && source[lo - 1] != '\n') lo--
            var hi = at
            while (hi < source.length && source[hi] != '\n') hi++
            return source.substring(lo, hi)
        }

        /** Keep long lines readable; return the shown text and a 1-based caret column in that text. */
        internal fun fitSnippet(line: String, col: Int, max: Int = 80): Pair<String, Int> {
            val safeCol = col.coerceAtLeast(1)
            if (line.length <= max) return line to safeCol.coerceAtMost(line.length + 1)
            val idx = (safeCol - 1).coerceAtMost(line.length)
            val preferredStart = (idx - max / 3).coerceAtLeast(0)
            val start = preferredStart.coerceAtMost((line.length - max).coerceAtLeast(0))
            val end = (start + max).coerceAtMost(line.length)
            val prefix = if (start > 0) "…" else ""
            val suffix = if (end < line.length) "…" else ""
            val shown = prefix + line.substring(start, end) + suffix
            val caretCol = (idx - start + prefix.length + 1).coerceAtLeast(1)
            return shown to caretCol
        }
    }
}
