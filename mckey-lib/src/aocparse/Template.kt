package aocparse

/**
 * Format-template AST (Scala `TItem`). Used by the runtime [FmtDerive].
 */
sealed class TItem {
    data class Lit(val text: String) : TItem()
    data class Field(val name: String, val spec: String?) : TItem()
    data object SoftWs : TItem()
}

/** Compile-once format template parser used by [FmtDerive]. */
object Template {

    fun hasMarginMarker(raw: String): Boolean {
        val lf = raw.replace("\r\n", "\n").replace('\r', '\n')
        return lf.lineSequence().any { it.trimStart().startsWith("|") }
    }

    fun normalize(raw: String, margin: Boolean = false): String {
        val lf = raw.replace("\r\n", "\n").replace('\r', '\n')
        val s = if (margin) lf.trimMargin() else lf
        val t = if (s.startsWith("\n")) s.drop(1) else s
        return if (t.endsWith("\n")) t.dropLast(1) else t
    }

    /**
     * Grammar (Scala v1):
     *
     * ```
     * template ::= (literal | field | softWs)*
     * field    ::= '{' name (':' spec)? '}'
     * softWs   ::= '~'
     * escape   ::= '{{' | '}}' | '~~'
     * ```
     */
    fun parse(fmt0: String, margin: Boolean = false): List<TItem> {
        val fmt = normalize(fmt0, margin)
        val out = ArrayList<TItem>()
        val lit = StringBuilder()
        var i = 0

        fun flushLit() {
            if (lit.isNotEmpty()) {
                out.add(TItem.Lit(lit.toString()))
                lit.clear()
            }
        }

        while (i < fmt.length) {
            when (val ch = fmt[i]) {
                '~' if i + 1 < fmt.length && fmt[i + 1] == '~' -> {
                    lit.append('~')
                    i += 2
                }
                '~' -> {
                    flushLit()
                    out.add(TItem.SoftWs)
                    i++
                }
                '{' if i + 1 < fmt.length && fmt[i + 1] == '{' -> {
                    lit.append('{')
                    i += 2
                }
                '}' if i + 1 < fmt.length && fmt[i + 1] == '}' -> {
                    lit.append('}')
                    i += 2
                }
                '{' -> {
                    flushLit()
                    i++
                    val close = scanFieldClose(fmt, i)
                    val inside = fmt.substring(i, close)
                    i = close + 1
                    out.add(parseFieldInside(inside))
                }
                '}' -> error("unmatched '}' in format template (use '}}' for a literal brace)")
                else -> {
                    lit.append(ch)
                    i++
                }
            }
        }
        flushLit()
        return out
    }

    /**
     * Index of the `}` that closes a `{...}` field starting at [from].
     * Quotes and backslash escapes inside the field are respected so a spec
     * like `'}'` is not treated as the closer. An unquoted `{` still raises
     * depth (`{name:{inner}}`); a quoted `{` / `}` does not (`{xs:'{'}`).
     */
    private fun scanFieldClose(fmt: String, from: Int): Int {
        var i = from
        var depth = 1
        var quote = '\u0000'
        var escaped = false
        while (i < fmt.length && depth > 0) {
            val ch = fmt[i]
            if (quote != '\u0000') {
                if (escaped) {
                    escaped = false
                    i++
                } else if (ch == '\\') {
                    escaped = true
                    i++
                } else if (ch == quote) {
                    quote = '\u0000'
                    i++
                } else {
                    i++
                }
            } else {
                when (ch) {
                    '\'', '"' -> {
                        quote = ch
                        i++
                    }
                    '{' -> {
                        depth++
                        i++
                    }
                    '}' -> {
                        depth--
                        if (depth > 0) i++
                    }
                    else -> i++
                }
            }
        }
        if (quote != '\u0000') error("unclosed quote in format field")
        if (depth != 0) error("unclosed '{...}' in format template")
        return i
    }

    /**
     * Do **not** trim the whole inside — trailing spaces after `:` are
     * significant (`{win: }` → separator is a single space).
     */
    private fun parseFieldInside(inside0: String): TItem.Field {
        if (inside0.trim().isEmpty()) error("empty {} in format template")

        val colon = inside0.indexOf(':')
        val headRaw: String
        val specRaw: String?
        if (colon < 0) {
            headRaw = inside0
            specRaw = null
        } else {
            val spec = inside0.substring(colon + 1)
            Sep.parseSpec(spec).getOrElse { error(it.message ?: "bad separator spec") }
            headRaw = inside0.substring(0, colon)
            specRaw = spec
        }

        val head = headRaw.trim()
        if (head == "_") error("{_} is not in v1 — drop junk with a Word field or a combinator")
        if (head.endsWith("?")) {
            error("optional fields ({name?}) are not supported; use Parse.opt at Layer 3")
        }
        if (head.contains('#')) {
            error("field modes (#chars / #dirs) are not in v1 — use :glued or a combinator")
        }
        if (head.isEmpty()) error("empty field name in {}")
        return TItem.Field(head, specRaw)
    }
}
