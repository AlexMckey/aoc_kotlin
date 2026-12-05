package aocparse

import kotlin.reflect.KClass

/**
 * Unit enums: declaration order, full rewind.
 *
 * - No `@Fmt` — case-insensitive match of the case name (whole word). First-letter
 *   shortcuts are not used. The match is a whitespace word, so the enum is not
 *   [SelfDelimited] (`{color},{n}` isolates to the comma).
 * - `@Fmt("…")` on the entry — the template is a literal (fields are an error)
 *   and must consume at least one literal character.
 *
 * This is not public `or`: a product case may consume a shared prefix and then
 * fail, and the next case still sees the start. Diagnostic offset and commit
 * are separate: the error with the largest offset is kept, equal offsets are
 * merged, and the cursor is restored to how far a case actually consumed.
 */
internal object EnumParse {

    fun of(cls: KClass<*>): Parse<Any> {
        val constants = cls.java.enumConstants
            ?: error("Parse.of: ${cls.simpleName} is not an enum")
        val cases = constants.map { raw ->
            val e = raw as Enum<*>
            childParse(cls, e)
        }
        warnPrefixConflicts(cls.simpleName ?: "enum", constants.map { it as Enum<*> })
        val expected = constants.joinToString(" | ") { (it as Enum<*>).name }
        return rewindChoice(cases, expected)
    }

    private fun childParse(cls: KClass<*>, e: Enum<*>): Parse<Any> {
        val fmt = fmtOnEnum(e)
        val instance: Any = e
        return if (fmt != null) {
            singletonFmtParse(e.name, fmt.template, instance, fmt.margin)
        } else {
            val lit = e.name
            Parse.from { c ->
                val mark = c.absolutePos
                when (val w = c.takeWordHere()) {
                    is Parsed.Err -> w
                    is Parsed.Ok ->
                        if (w.value.equals(lit, ignoreCase = true)) Parsed.ok(instance)
                        else {
                            c.restore(mark)
                            Parsed.err(c.error("expected $lit"))
                        }
                }
            }
        }
    }

    internal fun singletonFmtParse(
        label: String,
        template: String,
        instance: Any,
        margin: Boolean = false,
    ): Parse<Any> {
        if (margin && !Template.hasMarginMarker(template)) {
            error("@Fmt for enum case '$label': margin = true requires a | margin marker on at least one line")
        }
        val items = try {
            Template.parse(template, margin)
        } catch (e: IllegalStateException) {
            error("@Fmt template error for enum case '$label': ${e.message}")
        }
        val fields = items.mapNotNull { (it as? TItem.Field)?.name }
        if (fields.isNotEmpty()) {
            error(
                "enum singleton '$label' @Fmt cannot bind fields (${fields.joinToString(", ")}); use a product case"
            )
        }
        val hasMandatoryInput = items.any { it is TItem.Lit && it.text.isNotEmpty() }
        if (!hasMandatoryInput) {
            error("enum singleton '$label' @Fmt must consume at least one literal character")
        }
        val parts: List<Parse<Unit>> = items.map { item ->
            when (item) {
                is TItem.Lit -> Parse.lit(item.text)
                is TItem.SoftWs -> Parse.softWs
                is TItem.Field -> error("internal: unexpected field '${item.name}' on singleton @Fmt")
            }
        }
        return object : Parse<Any> {
            override fun parseFrom(c: Cursor): Parsed<Any> {
                for (p in parts) {
                    when (val r = p.parseFrom(c)) {
                        is Parsed.Err -> return r
                        is Parsed.Ok -> Unit
                    }
                }
                return Parsed.ok(instance)
            }
        }
    }

    /**
     * Try each case from the same mark with a full rewind.
     * On total failure the cursor is restored to the farthest *consumption*,
     * which may belong to a different case than the best diagnostic error.
     */
    internal fun rewindChoice(cases: List<Parse<Any>>, expected: String): Parse<Any> =
        object : Parse<Any> {
            override fun parseFrom(c: Cursor): Parsed<Any> {
                val mark = c.absolutePos
                if (cases.isEmpty()) return Parsed.err(c.error("expected $expected"))
                var bestError: ParseError? = null
                var committedTo = mark
                for (p in cases) {
                    c.restore(mark)
                    when (val r = p.parseFrom(c)) {
                        is Parsed.Ok -> return r
                        is Parsed.Err -> {
                            val consumedTo = c.absolutePos
                            if (consumedTo > committedTo) committedTo = consumedTo
                            bestError = Parse.betterError(bestError, r.error)
                        }
                    }
                }
                val err = bestError
                return if (err != null && (committedTo > mark || err.offset > mark)) {
                    c.restore(committedTo)
                    Parsed.err(err)
                } else {
                    c.restore(mark)
                    Parsed.err(c.error("expected $expected"))
                }
            }
        }

    internal fun fmtOnEnum(e: Enum<*>): Fmt? {
        val field = e.declaringJavaClass.getField(e.name)
        return field.getAnnotation(Fmt::class.java)
    }

    private fun isAllLiteralFmt(template: String, margin: Boolean): Boolean =
        try {
            Template.parse(template, margin).none { it is TItem.Field }
        } catch (_: IllegalStateException) {
            false
        }

    private fun templateLead(template: String, margin: Boolean): String {
        val items = try {
            Template.parse(template, margin)
        } catch (_: IllegalStateException) {
            return ""
        }
        val sb = StringBuilder()
        for (item in items) {
            when (item) {
                is TItem.Lit -> sb.append(item.text)
                is TItem.SoftWs, is TItem.Field -> return sb.toString()
            }
        }
        return sb.toString()
    }

    private fun warnPrefixConflicts(enumName: String, cases: List<Enum<*>>) {
        val leads = cases.mapNotNull { e ->
            val fmt = fmtOnEnum(e) ?: return@mapNotNull null
            if (!isAllLiteralFmt(fmt.template, fmt.margin)) return@mapNotNull null
            Triple(e.name, fmt.template, templateLead(fmt.template, fmt.margin))
        }
        for (i in leads.indices) {
            for (j in i + 1 until leads.size) {
                val (ni, fi, li) = leads[i]
                val (nj, fj, lj) = leads[j]
                if (li.isNotEmpty() && lj.startsWith(li)) {
                    // Scala issues a compile warning. Runtime: keep going; order is a feature.
                    System.err.println(
                        "enum '$enumName' — case '$ni' (@Fmt(\"$fi\")) is a prefix of '$nj' (@Fmt(\"$fj\")); " +
                            "'$nj' may be shadowed — put the longer case first"
                    )
                }
            }
        }
    }
}
