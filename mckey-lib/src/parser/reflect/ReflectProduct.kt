package parser.reflect

import parser.core.P
import parser.core.Parsed
import parser.core.Parser
import parser.core.applyParsers
import kotlin.reflect.KClass
import kotlin.reflect.KClassifier
import kotlin.reflect.KParameter
import kotlin.reflect.KType
import kotlin.reflect.full.primaryConstructor

/**
 * Layer C: reified product parsers via reflection (sugar over [parser.product]).
 *
 * Prefer explicit [parser.product.splitAs] when field types need custom parsers.
 * Supported parameter types: Int, Long, Double, Float, String, Char, Boolean.
 */

/** Split by [delim] (regex) and build [T] from primary constructor parameters. */
inline fun <reified T : Any> P.splitAs(delim: String): Parser<T> =
    reflectedSplit(T::class, delim)

/** Full-match [regex]; capture groups map to constructor parameters in order. */
inline fun <reified T : Any> P.matchedAs(regex: Regex): Parser<T> =
    reflectedMatched(T::class, regex)

fun <T : Any> reflectedSplit(klass: KClass<T>, delim: String): Parser<T> = Parser { s ->
    parseTokens(klass, s.split(Regex(delim)))
}

fun <T : Any> reflectedMatched(klass: KClass<T>, regex: Regex): Parser<T> = Parser { s ->
    val groups = regex.matchEntire(s)?.groupValues?.drop(1)
        ?: return@Parser Parsed.err("Regex did not match input")
    parseTokens(klass, groups)
}

fun <T : Any> parseTokens(klass: KClass<T>, tokens: List<String>): Parsed<T> {
    val ctor = klass.primaryConstructor
        ?: return Parsed.err("No primary constructor for ${klass.simpleName}")
    val params = ctor.parameters.filter { it.kind == KParameter.Kind.VALUE }
    val labels = params.map { it.name ?: "_" }
    val parsers = params.map { p -> parserFor(p.type) }
    return applyParsers(tokens, parsers, labels).flatMap { values ->
        try {
            Parsed.ok(ctor.call(*values.toTypedArray()))
        } catch (e: Exception) {
            Parsed.err("Failed to construct ${klass.simpleName}: ${e.message}")
        }
    }
}

fun parserFor(type: KType): Parser<*> {
    val classifier = type.classifier
    val nullable = type.isMarkedNullable
    val base = parserForClassifier(classifier)
        ?: error("Unsupported parser type: $type (layer C supports scalars only)")
    return if (nullable) {
        Parser { s ->
            if (s.isEmpty()) Parsed.ok(null)
            else base.parse(s)
        }
    } else base
}

private fun parserForClassifier(classifier: KClassifier?): Parser<*>? = when (classifier) {
    Int::class -> P.int
    Long::class -> P.long
    Double::class -> P.double
    Float::class -> Parser { s ->
        val t = s.trim()
        t.toFloatOrNull()?.let { Parsed.ok(it) } ?: Parsed.err("'$t' is not Float")
    }
    String::class -> P.string
    Char::class -> P.char
    Boolean::class -> P.boolean
    else -> null
}
