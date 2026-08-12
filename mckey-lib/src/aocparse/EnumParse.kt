package aocparse

import kotlin.reflect.KClass

/** Layer 1 / M4: unit enums by name or [@lit] token. Longest token wins (glued `R8`). */
internal object EnumParse {

    fun of(cls: KClass<*>): Parse<Any> {
        val constants = cls.java.enumConstants
            ?: error("Parse.of: ${cls.simpleName} is not an enum")
        val tokens = constants.map { raw ->
            val e = raw as Enum<*>
            val token = tokenOf(e)
            if (token.isEmpty()) error("@lit on ${cls.simpleName}.${e.name} must not be empty")
            token to e
        }
        val dup = tokens.groupingBy { it.first }.eachCount().filter { it.value > 1 }.keys
        if (dup.isNotEmpty()) {
            error(
                "Parse.of(${cls.simpleName}): duplicate enum tokens: ${dup.joinToString(", ")}"
            )
        }
        val byLongest = tokens.sortedByDescending { it.first.length }
        val renderMap = tokens.associate { (tok, e) -> e to tok }
        val label = cls.simpleName ?: "enum"
        val expected = tokens.joinToString("|") { it.first }

        return object : Parse<Any> {
            override fun parseFrom(c: Cursor): Parsed<Any> {
                c.skipHSpace()
                val r = c.rest
                if (r.isEmpty()) return Parsed.err(c.error("expected $label ($expected)"))
                val hit = byLongest.firstOrNull { (tok, _) -> r.startsWith(tok) }
                    ?: return Parsed.err(c.error("expected $label ($expected), got ${Cursor.preview(r, 8)}"))
                c.advance(hit.first.length)
                return Parsed.ok(hit.second)
            }

            override fun render(a: Any): String =
                renderMap[a] ?: (a as Enum<*>).name
        }
    }

    private fun tokenOf(e: Enum<*>): String {
        val field = e.declaringJavaClass.getField(e.name)
        return field.getAnnotation(lit::class.java)?.value ?: e.name
    }
}
