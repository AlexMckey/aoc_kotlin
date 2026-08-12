package aocparse

/** Result of [Parse.parse] — success or a [ParseError]. */
sealed class Parsed<out A> {
    data class Ok<A>(val value: A) : Parsed<A>()
    data class Err(val error: ParseError) : Parsed<Nothing>()

    val isOk: Boolean get() = this is Ok
    val isErr: Boolean get() = this is Err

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

    fun errorOrNull(): ParseError? = when (this) {
        is Ok -> null
        is Err -> error
    }

    companion object {
        fun <A> ok(value: A): Parsed<A> = Ok(value)
        fun err(error: ParseError): Parsed<Nothing> = Err(error)
        fun err(message: String): Parsed<Nothing> = Err(ParseError(message))
    }
}

fun <A> sequenceParsed(values: Iterable<Parsed<A>>): Parsed<List<A>> {
    val acc = ArrayList<A>()
    for (v in values) {
        when (v) {
            is Parsed.Ok -> acc.add(v.value)
            is Parsed.Err -> return v
        }
    }
    return Parsed.ok(acc)
}
