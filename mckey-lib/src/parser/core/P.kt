package parser.core

/**
 * Entry point for declarative parsers (variant B).
 *
 * Structure combinators live in [parser.structure], product builders in
 * [parser.product], reflection sugar in [parser.reflect].
 */
object P {
    val string: Parser<String> = Parser { Parsed.ok(it) }

    val int: Parser<Int> = Parser { s ->
        val t = s.trim()
        t.toIntOrNull()?.let { Parsed.ok(it) }
            ?: Parsed.err("'$t' is not Int")
    }

    val long: Parser<Long> = Parser { s ->
        val t = s.trim()
        t.toLongOrNull()?.let { Parsed.ok(it) }
            ?: Parsed.err("'$t' is not Long")
    }

    val double: Parser<Double> = Parser { s ->
        val t = s.trim()
        t.toDoubleOrNull()?.let { Parsed.ok(it) }
            ?: Parsed.err("'$t' is not Double")
    }

    val boolean: Parser<Boolean> = Parser { s ->
        when (s.trim().lowercase()) {
            "true", "1" -> Parsed.ok(true)
            "false", "0" -> Parsed.ok(false)
            else -> Parsed.err("'${s.trim()}' is not Boolean")
        }
    }

    /** Strict: exactly one character after trim. */
    val char: Parser<Char> = Parser { s ->
        val t = s.trim()
        when {
            t.isEmpty() -> Parsed.err("Char on empty string")
            t.length == 1 -> Parsed.ok(t[0])
            else -> Parsed.err("'$t' is not Char")
        }
    }

    /** Lenient: first non-whitespace character (AoC markers). */
    val charHead: Parser<Char> = Parser { s ->
        val t = s.trim()
        if (t.isEmpty()) Parsed.err("Char on empty string")
        else Parsed.ok(t[0])
    }

    fun literal(expected: String): Parser<String> = Parser { s ->
        if (s == expected) Parsed.ok(s)
        else Parsed.err("Expected '$expected', got '$s'")
    }

    fun regex(pattern: Regex): Parser<MatchResult> = Parser { s ->
        pattern.matchEntire(s)?.let { Parsed.ok(it) }
            ?: Parsed.err("Regex did not match input")
    }
}
