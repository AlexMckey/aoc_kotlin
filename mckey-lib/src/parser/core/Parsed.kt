package parser.core

/** Result of a parse: success value or [ParserError] (not a generic Throwable). */
sealed class Parsed<out A> {
    data class Ok<A>(val value: A) : Parsed<A>()
    data class Err(val error: ParserError) : Parsed<Nothing>()

    inline fun <B> map(f: (A) -> B): Parsed<B> = when (this) {
        is Ok -> Ok(f(value))
        is Err -> this
    }

    inline fun <B> flatMap(f: (A) -> Parsed<B>): Parsed<B> = when (this) {
        is Ok -> f(value)
        is Err -> this
    }

    fun getOrNull(): A? = when (this) {
        is Ok -> value
        is Err -> null
    }

    fun getOrThrow(): A = when (this) {
        is Ok -> value
        is Err -> error("Parse failed: $error")
    }

    fun errorOrNull(): ParserError? = when (this) {
        is Ok -> null
        is Err -> error
    }

    companion object {
        fun <A> ok(value: A): Parsed<A> = Ok(value)
        fun err(msg: String, path: String = ""): Parsed<Nothing> = Err(ParserError(msg, path))
        fun err(error: ParserError): Parsed<Nothing> = Err(error)
    }
}

fun <A> Parsed<A>.getOrElse(default: A): A = when (this) {
    is Parsed.Ok -> value
    is Parsed.Err -> default
}
