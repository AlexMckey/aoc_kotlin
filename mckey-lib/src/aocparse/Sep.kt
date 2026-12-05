package aocparse

/**
 * How a collection window is split.
 *
 * Closed language used by `{field:spec}`, `.sepBy(spec)`, and the Layer-1 ladder.
 * Named specs drop empty chunks. Quoted / other literals are exact and keep empties.
 */
sealed class Sep {
    /**
     * Exact string. Empty chunks are kept unless [dropEmpty] is true.
     * [padHws] trims one run of spaces/tabs from each chunk edge, including the
     * outer edges of the whole collection (Layer-1 / `:comma`).
     */
    data class Exact(
        val value: String,
        val dropEmpty: Boolean = false,
        val padHws: Boolean = false,
    ) : Sep()

    /** A run of horizontal whitespace (space / tab). Empty chunks are dropped. */
    data object Hws : Sep()

    /** One newline. Interior empty lines are kept unless [dropEmpty]. */
    data class Newline(val dropEmpty: Boolean) : Sep()

    /**
     * Blank line: a run of two or more LFs (like [Hws] is a run of spaces).
     * Extra LFs are part of the separator, so `dropEmpty = false` does not invent
     * interior empty blocks between them. Keep empty blocks with exact `"\n\n"`.
     */
    data class Blank(val dropEmpty: Boolean) : Sep()

    /** No split: repeat the element parser. Newlines between items are skipped. */
    data object Glued : Sep()

    val dropsEmpty: Boolean
        get() = when (this) {
            is Exact -> dropEmpty
            Hws -> true
            is Newline -> dropEmpty
            is Blank -> dropEmpty
            Glued -> false
        }

    /**
     * Named specs ignore [dropEmpty]: [Hws] always drops empty chunks, [Glued]
     * has no chunks to drop.
     */
    fun withDropEmpty(drop: Boolean): Sep = when (this) {
        is Exact -> Exact(value, drop, padHws)
        is Newline -> Newline(drop)
        is Blank -> Blank(drop)
        else -> this
    }

    /**
     * Canonical string used in errors and `chooseSeparator`.
     * Keep-empty newline/blank forms use the raw control characters (`"\n"`,
     * `"\n\n"`), matching the exact-separator spelling.
     */
    val key: String
        get() = when (this) {
            is Exact -> value
            Hws -> "hws"
            is Newline -> if (dropEmpty) "line" else "\n"
            is Blank -> if (dropEmpty) "blocks" else "\n\n"
            Glued -> "glued"
        }

    companion object {
        /** Named spec `:comma` — comma-separated chunks with optional spaces/tabs around
         * every chunk, including the start and end of the collection.
         */
        val comma: Sep = Exact(",", padHws = true)

        /** Named spec `:line` — newline, empty lines dropped. */
        val line: Sep = Newline(true)

        /** Named spec `:blocks` — blank line, empty blocks dropped. */
        val blocks: Sep = Blank(true)

        val Ladder: List<Sep> = listOf(
            Blank(true),
            Newline(true),
            comma,
            Hws,
        )

        fun parseSpec(raw: String): Result<Sep> {
            if (raw.isEmpty()) {
                return Result.failure(
                    IllegalArgumentException(
                        "empty separator after ':' (use :glued, :hws, :line, :blocks, :comma, or a literal)"
                    )
                )
            }
            return when (raw[0]) {
                '\'' -> quotedExact(raw, '\'')
                '"' -> quotedExact(raw, '"')
                else -> parseBare(raw)
            }
        }

        private fun quotedExact(raw: String, q: Char): Result<Sep> =
            readQuoted(raw, q).mapCatching { s ->
                if (s.isEmpty()) error("empty quoted separator (use :glued)")
                Exact(s)
            }

        fun parseBare(raw: String): Result<Sep> = when (raw) {
            "hws" -> Result.success(Hws)
            "line" -> Result.success(Newline(true))
            "blocks" -> Result.success(Blank(true))
            "glued" -> Result.success(Glued)
            "comma" -> Result.success(comma)
            "ws", "nl", "lines", "blank" -> Result.failure(
                IllegalArgumentException(
                    "'$raw' is not a separator spec; use :hws, :line, :blocks, :glued, :comma, or a quoted/exact literal"
                )
            )
            else -> Result.success(Exact(raw))
        }

        fun choose(core: String): Sep = choose(core, 0, core.length)

        fun choose(origin: String, from: Int, until: Int): Sep = when {
            containsAt(origin, from, until, '\n', '\n') -> Blank(true)
            containsChar(origin, from, until, '\n') -> Newline(true)
            containsChar(origin, from, until, ',') -> Exact(",", padHws = true)
            existsHSpace(origin, from, until) -> Hws
            else -> Glued
        }

        fun stripTrailingLFs(origin: String, from: Int, until: Int): Int {
            var end = until
            while (end > from && origin[end - 1] == '\n') end--
            return end
        }

        fun stripTrailingLFs(s: String): String {
            val end = stripTrailingLFs(s, 0, s.length)
            return if (end == s.length) s else s.substring(0, end)
        }

        /** Half-open `[from, until)` ranges. [origin] must already be LF-normalized. */
        fun splitRanges(origin: String, from: Int, until: Int, sep: Sep): List<Pair<Int, Int>> =
            when (sep) {
                Glued -> if (until > from) listOf(from to until) else emptyList()
                Hws -> splitHws(origin, from, until)
                is Newline -> splitNewline(origin, from, until, sep.dropEmpty)
                is Blank -> splitBlank(origin, from, until, sep.dropEmpty)
                is Exact -> splitExact(origin, from, until, sep.value, sep.dropEmpty, sep.padHws)
            }

        private fun isHSpace(ch: Char): Boolean = ch == ' ' || ch == '\t'

        private fun containsChar(origin: String, from: Int, until: Int, ch: Char): Boolean {
            val i = origin.indexOf(ch, from)
            return i >= 0 && i < until
        }

        private fun containsAt(origin: String, from: Int, until: Int, a: Char, b: Char): Boolean {
            var i = from
            while (i + 1 < until) {
                if (origin[i] == a && origin[i + 1] == b) return true
                i++
            }
            return false
        }

        private fun existsHSpace(origin: String, from: Int, until: Int): Boolean {
            var i = from
            while (i < until) {
                if (isHSpace(origin[i])) return true
                i++
            }
            return false
        }

        private fun splitHws(origin: String, from: Int, until: Int): List<Pair<Int, Int>> {
            val out = ArrayList<Pair<Int, Int>>()
            var i = from
            while (i < until) {
                while (i < until && isHSpace(origin[i])) i++
                if (i < until) {
                    val start = i
                    while (i < until && !isHSpace(origin[i])) i++
                    out.add(start to i)
                }
            }
            return out
        }

        private fun splitNewline(
            origin: String,
            from: Int,
            until: Int,
            dropEmpty: Boolean,
        ): List<Pair<Int, Int>> {
            val out = ArrayList<Pair<Int, Int>>()
            var i = from
            while (i <= until) {
                val nl = origin.indexOf('\n', i)
                val end = if (nl < 0 || nl >= until) until else nl
                if (!dropEmpty || end > i) out.add(i to end)
                i = if (nl < 0 || nl >= until) until + 1 else nl + 1
            }
            return out
        }

        private fun splitBlank(
            origin: String,
            from: Int,
            until: Int,
            dropEmpty: Boolean,
        ): List<Pair<Int, Int>> {
            val out = ArrayList<Pair<Int, Int>>()
            var i = from
            while (i <= until) {
                val blank = indexOfBlankLine(origin, i, until)
                val end = if (blank < 0) until else blank
                if (!dropEmpty || end > i) out.add(i to end)
                if (blank < 0) i = until + 1
                else {
                    var j = blank
                    while (j < until && origin[j] == '\n') j++
                    i = j
                }
            }
            return out
        }

        private fun splitExact(
            origin: String,
            from: Int,
            until: Int,
            value: String,
            dropEmpty: Boolean,
            padHws: Boolean,
        ): List<Pair<Int, Int>> {
            val out = ArrayList<Pair<Int, Int>>()
            val n = value.length
            if (n == 0) {
                val (lo, hi) = trimHws(origin, from, until, padHws)
                if (!dropEmpty || hi > lo) out.add(lo to hi)
            } else {
                var i = from
                while (i <= until) {
                    val found = origin.indexOf(value, i)
                    val inWindow = found >= 0 && found + n <= until
                    val end = if (inWindow) found else until
                    val (lo, hi) = trimHws(origin, i, end, padHws)
                    if (!dropEmpty || hi > lo) out.add(lo to hi)
                    i = if (!inWindow) until + 1 else found + n
                }
            }
            return out
        }

        private fun trimHws(origin: String, from: Int, until: Int, pad: Boolean): Pair<Int, Int> {
            if (!pad) return from to until
            var lo = from
            var hi = until
            while (lo < hi && isHSpace(origin[lo])) lo++
            while (hi > lo && isHSpace(origin[hi - 1])) hi--
            return lo to hi
        }

        private fun indexOfBlankLine(s: String, from: Int, until: Int): Int {
            var i = from
            while (i + 1 < until) {
                if (s[i] == '\n' && s[i + 1] == '\n') return i
                i++
            }
            return -1
        }

        private fun readQuoted(raw: String, q: Char): Result<String> {
            if (raw.length < 2 || raw[0] != q) {
                return Result.failure(IllegalArgumentException("expected $q-quoted separator"))
            }
            val sb = StringBuilder()
            var i = 1
            var closed = false
            while (i < raw.length && !closed) {
                when (val c = raw[i]) {
                    q -> {
                        closed = true
                        i++
                    }
                    '\\' if i + 1 < raw.length -> {
                        when (val e = raw[i + 1]) {
                            'n' -> {
                                sb.append('\n')
                                i += 2
                            }
                            't' -> {
                                sb.append('\t')
                                i += 2
                            }
                            'r' -> return Result.failure(
                                IllegalArgumentException(
                                    "\\r separator is unavailable because input newlines are normalized to \\n"
                                )
                            )
                            '\\' -> {
                                sb.append('\\')
                                i += 2
                            }
                            q -> {
                                sb.append(e)
                                i += 2
                            }
                            else -> return Result.failure(
                                IllegalArgumentException(
                                    "unknown escape '\\$e' in quoted separator (use \\n, \\t, \\\\ )"
                                )
                            )
                        }
                    }
                    else -> {
                        sb.append(c)
                        i++
                    }
                }
            }
            return when {
                !closed -> Result.failure(IllegalArgumentException("unclosed $q-quoted separator"))
                i != raw.length -> Result.failure(
                    IllegalArgumentException("trailing junk after separator: '${raw.substring(i)}'")
                )
                else -> Result.success(sb.toString())
            }
        }
    }
}
