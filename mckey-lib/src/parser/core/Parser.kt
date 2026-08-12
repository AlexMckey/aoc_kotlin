package parser.core

/**
 * Parses a whole string fragment into [A], or returns a [ParserError].
 *
 * Combinators prepend path segments so nested failures stay readable
 * (e.g. `Line[2].y`).
 */
fun interface Parser<out A> {
    fun parse(s: String): Parsed<A>
}

fun <A, B> Parser<A>.map(f: (A) -> B): Parser<B> =
    Parser { parse(it).map(f) }

fun <A, B> Parser<A>.flatMap(f: (A) -> Parsed<B>): Parser<B> =
    Parser { parse(it).flatMap(f) }

/** Chains a parser that depends on the previous value. */
fun <A, B> Parser<A>.andThen(f: (A) -> Parser<B>): Parser<B> =
    Parser { s -> parse(s).flatMap { f(it).parse(s) } }

fun <A> Parser<A>.trimmed(): Parser<A> =
    Parser { parse(it.trim()) }

infix fun <A> Parser<A>.or(other: Parser<@UnsafeVariance A>): Parser<A> = Parser { s ->
    when (val r = parse(s)) {
        is Parsed.Ok -> r
        is Parsed.Err -> other.parse(s)
    }
}

/** Symbolic alias for [or]. */
operator fun <A> Parser<A>.div(other: Parser<@UnsafeVariance A>): Parser<A> = this or other

/** Turns multiple [Parsed] values into one list, stopping at the first error. */
fun <A> sequence(values: Iterable<Parsed<A>>): Parsed<List<A>> {
    val acc = ArrayList<A>()
    for (v in values) {
        when (v) {
            is Parsed.Ok -> acc.add(v.value)
            is Parsed.Err -> return v
        }
    }
    return Parsed.ok(acc)
}

/** Parses multiple values with the same function. */
fun <A, B> traverse(values: Iterable<A>, f: (A) -> Parsed<B>): Parsed<List<B>> =
    sequence(values.map(f))

/**
 * Applies field parsers to tokens in order.
 * Rejects extra tokens; reports missing fields by label.
 */
fun applyParsers(
    tokens: List<String>,
    parsers: List<Parser<*>>,
    labels: List<String>,
    context: (Int) -> String? = { null }
): Parsed<List<Any?>> {
    var ti = 0
    var pi = 0
    val acc = ArrayList<Any?>(parsers.size)
    while (pi < parsers.size) {
        if (ti >= tokens.size) {
            val label = labels.getOrElse(pi) { "_" }
            return Parsed.err(ParserError("Missing field '$label'", label))
        }
        val label = labels.getOrElse(pi) { "_" }
        val idx = ti
        when (val r = parsers[pi].parse(tokens[ti])) {
            is Parsed.Ok -> {
                acc.add(r.value)
                ti++
                pi++
            }
            is Parsed.Err -> {
                var err = r.error.prepend(label)
                context(idx)?.let { err = err.prepend(it) }
                return Parsed.Err(err)
            }
        }
    }
    if (ti < tokens.size) {
        val extra = tokens.subList(ti, tokens.size).joinToString(", ")
        return Parsed.err("Extra tokens: [$extra]")
    }
    return Parsed.ok(acc)
}

/**
 * Parses indexed fragments with the same [p], prepending [context] to errors.
 */
fun <A> traverseIndexed(
    items: List<Pair<String, Int>>,
    context: (Int) -> String,
    p: Parser<A>
): Parsed<List<A>> {
    val acc = ArrayList<A>(items.size)
    for ((item, idx) in items) {
        when (val r = p.parse(item)) {
            is Parsed.Ok -> acc.add(r.value)
            is Parsed.Err -> return Parsed.Err(r.error.prepend(context(idx)))
        }
    }
    return Parsed.ok(acc)
}
