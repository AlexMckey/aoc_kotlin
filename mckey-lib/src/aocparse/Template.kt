package aocparse

/**
 * Format-template AST (Scala `TItem`).
 *
 * Shared by runtime [FmtDerive] and the KSP processor — do not fork the grammar.
 */
sealed class TItem {
    data class Lit(val text: String) : TItem()
    data class Field(val name: String, val sep: String?, val mode: String?) : TItem()
    data object SoftWs : TItem()
}

/** Compile-once format template parser. Used at runtime and by KSP. */
object Template {

    fun normalize(raw: String): String {
        val s =
            if (raw.contains('\n') && raw.lineSequence().any { it.trimStart().startsWith("|") }) {
                raw.trimMargin()
            } else raw
        val t = if (s.startsWith("\n")) s.drop(1) else s
        return if (t.endsWith("\n")) t.dropLast(1) else t
    }

    /**
     * Grammar (Scala / final AocParse):
     *
     * ```
     * template ::= (literal | field | softWs)*
     * field    ::= '{' name ('#' mode)? (':' sep)? '}'
     * mode     ::= 'chars' | 'dirs'
     * softWs   ::= '~'
     * escape   ::= '{{' | '}}'
     * ```
     */
    fun parse(fmt0: String): List<TItem> {
        val fmt = normalize(fmt0)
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
                    val start = i
                    var depth = 1
                    while (i < fmt.length && depth > 0) {
                        when (fmt[i]) {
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
                    if (depth != 0) error("unclosed '{...}' in format template")
                    val inside = fmt.substring(start, i)
                    i++ // skip '}'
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
     * Do **not** trim the whole inside — trailing spaces after `:` are
     * significant (`{win: }` → separator is a single space).
     */
    private fun parseFieldInside(inside0: String): TItem.Field {
        if (inside0.trim().isEmpty()) error("empty {} in format template")
        if (inside0.trim() == "_") return TItem.Field("_", null, null)

        val colon = inside0.indexOf(':')
        val headRaw: String
        val sepOpt: String?
        if (colon < 0) {
            headRaw = inside0
            sepOpt = null
        } else {
            val sepRaw = inside0.substring(colon + 1)
            if (sepRaw.isEmpty()) {
                error("empty separator after ':' in {} (use a space for ws: `{field: }`)")
            }
            headRaw = inside0.substring(0, colon)
            sepOpt = parseSepLiteral(sepRaw)
        }

        val head = headRaw.trim()
        if (head == "_") return TItem.Field("_", sepOpt, null)

        val hash = head.indexOf('#')
        val name: String
        val mode: String?
        if (hash < 0) {
            name = head
            mode = null
        } else {
            name = head.substring(0, hash).trim()
            val m = head.substring(hash + 1).trim()
            if (m.isEmpty()) error("empty #mode in {}")
            if (m != "chars" && m != "dirs") error("unknown field mode '#$m' (use #chars or #dirs)")
            mode = m
        }

        if (name.isEmpty()) error("empty field name in {}")
        if (mode != null && sepOpt != null) {
            error("field '$name' cannot combine #$mode with :separator")
        }
        return TItem.Field(name, sepOpt, mode)
    }

    private fun parseSepLiteral(raw: String): String {
        if (raw.isNotEmpty() && (raw[0] == '\'' || raw[0] == '"' || raw[0] == '/')) {
            return readQuoted(raw, raw[0])
        }
        return raw
    }

    private fun readQuoted(raw: String, q: Char): String {
        if (raw.length < 2 || raw[0] != q) error("expected $q-quoted separator")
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
                    sb.append(raw[i + 1])
                    i += 2
                }
                else -> {
                    sb.append(c)
                    i++
                }
            }
        }
        if (!closed) error("unclosed $q-quoted separator")
        if (i != raw.length) error("trailing junk after separator: '${raw.substring(i)}'")
        return sb.toString()
    }
}
