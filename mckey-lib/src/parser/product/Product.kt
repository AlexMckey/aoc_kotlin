package parser.product

import parser.core.P
import parser.core.Parsed
import parser.core.Parser
import parser.core.applyParsers

private val BLOCK_SEP = Regex("""(?:\r?\n){2}""")

// ---------------------------------------------------------------------------
// splitAs — fixed fields from delimiter split (empty tokens significant)
// labels before build so trailing lambda / ::Ctor works
// ---------------------------------------------------------------------------

fun <A, B, R> P.splitAs(
    delim: String,
    pa: Parser<A>,
    pb: Parser<B>,
    labels: List<String> = listOf("_1", "_2"),
    build: (A, B) -> R
): Parser<R> = splitAsImpl(delim, listOf(pa, pb), labels) { v ->
    @Suppress("UNCHECKED_CAST")
    build(v[0] as A, v[1] as B)
}

fun <A, B, C, R> P.splitAs(
    delim: String,
    pa: Parser<A>,
    pb: Parser<B>,
    pc: Parser<C>,
    labels: List<String> = listOf("_1", "_2", "_3"),
    build: (A, B, C) -> R
): Parser<R> = splitAsImpl(delim, listOf(pa, pb, pc), labels) { v ->
    @Suppress("UNCHECKED_CAST")
    build(v[0] as A, v[1] as B, v[2] as C)
}

fun <A, B, C, D, R> P.splitAs(
    delim: String,
    pa: Parser<A>,
    pb: Parser<B>,
    pc: Parser<C>,
    pd: Parser<D>,
    labels: List<String> = listOf("_1", "_2", "_3", "_4"),
    build: (A, B, C, D) -> R
): Parser<R> = splitAsImpl(delim, listOf(pa, pb, pc, pd), labels) { v ->
    @Suppress("UNCHECKED_CAST")
    build(v[0] as A, v[1] as B, v[2] as C, v[3] as D)
}

fun <A, B, C, D, E, R> P.splitAs(
    delim: String,
    pa: Parser<A>,
    pb: Parser<B>,
    pc: Parser<C>,
    pd: Parser<D>,
    pe: Parser<E>,
    labels: List<String> = listOf("_1", "_2", "_3", "_4", "_5"),
    build: (A, B, C, D, E) -> R
): Parser<R> = splitAsImpl(delim, listOf(pa, pb, pc, pd, pe), labels) { v ->
    @Suppress("UNCHECKED_CAST")
    build(v[0] as A, v[1] as B, v[2] as C, v[3] as D, v[4] as E)
}

fun <A, B, C, D, E, F, R> P.splitAs(
    delim: String,
    pa: Parser<A>,
    pb: Parser<B>,
    pc: Parser<C>,
    pd: Parser<D>,
    pe: Parser<E>,
    pf: Parser<F>,
    labels: List<String> = listOf("_1", "_2", "_3", "_4", "_5", "_6"),
    build: (A, B, C, D, E, F) -> R
): Parser<R> = splitAsImpl(delim, listOf(pa, pb, pc, pd, pe, pf), labels) { v ->
    @Suppress("UNCHECKED_CAST")
    build(v[0] as A, v[1] as B, v[2] as C, v[3] as D, v[4] as E, v[5] as F)
}

private fun <R> splitAsImpl(
    delim: String,
    parsers: List<Parser<*>>,
    labels: List<String>,
    build: (List<Any?>) -> R
): Parser<R> = Parser { s ->
    val tokens = s.split(Regex(delim))
    applyParsers(tokens, parsers, labels).map(build)
}

// ---------------------------------------------------------------------------
// matchedAs — capture groups → fields (full match required)
// ---------------------------------------------------------------------------

fun <A, B, R> P.matchedAs(
    regex: Regex,
    pa: Parser<A>,
    pb: Parser<B>,
    labels: List<String> = listOf("_1", "_2"),
    build: (A, B) -> R
): Parser<R> = matchedAsImpl(regex, listOf(pa, pb), labels) { v ->
    @Suppress("UNCHECKED_CAST")
    build(v[0] as A, v[1] as B)
}

fun <A, B, C, R> P.matchedAs(
    regex: Regex,
    pa: Parser<A>,
    pb: Parser<B>,
    pc: Parser<C>,
    labels: List<String> = listOf("_1", "_2", "_3"),
    build: (A, B, C) -> R
): Parser<R> = matchedAsImpl(regex, listOf(pa, pb, pc), labels) { v ->
    @Suppress("UNCHECKED_CAST")
    build(v[0] as A, v[1] as B, v[2] as C)
}

fun <A, B, C, D, R> P.matchedAs(
    regex: Regex,
    pa: Parser<A>,
    pb: Parser<B>,
    pc: Parser<C>,
    pd: Parser<D>,
    labels: List<String> = listOf("_1", "_2", "_3", "_4"),
    build: (A, B, C, D) -> R
): Parser<R> = matchedAsImpl(regex, listOf(pa, pb, pc, pd), labels) { v ->
    @Suppress("UNCHECKED_CAST")
    build(v[0] as A, v[1] as B, v[2] as C, v[3] as D)
}

fun <A, B, C, D, E, R> P.matchedAs(
    regex: Regex,
    pa: Parser<A>,
    pb: Parser<B>,
    pc: Parser<C>,
    pd: Parser<D>,
    pe: Parser<E>,
    labels: List<String> = listOf("_1", "_2", "_3", "_4", "_5"),
    build: (A, B, C, D, E) -> R
): Parser<R> = matchedAsImpl(regex, listOf(pa, pb, pc, pd, pe), labels) { v ->
    @Suppress("UNCHECKED_CAST")
    build(v[0] as A, v[1] as B, v[2] as C, v[3] as D, v[4] as E)
}

fun <A, B, C, D, E, F, R> P.matchedAs(
    regex: Regex,
    pa: Parser<A>,
    pb: Parser<B>,
    pc: Parser<C>,
    pd: Parser<D>,
    pe: Parser<E>,
    pf: Parser<F>,
    labels: List<String> = listOf("_1", "_2", "_3", "_4", "_5", "_6"),
    build: (A, B, C, D, E, F) -> R
): Parser<R> = matchedAsImpl(regex, listOf(pa, pb, pc, pd, pe, pf), labels) { v ->
    @Suppress("UNCHECKED_CAST")
    build(v[0] as A, v[1] as B, v[2] as C, v[3] as D, v[4] as E, v[5] as F)
}

private fun <R> matchedAsImpl(
    regex: Regex,
    parsers: List<Parser<*>>,
    labels: List<String>,
    build: (List<Any?>) -> R
): Parser<R> = Parser { s ->
    val m = regex.matchEntire(s)
        ?: return@Parser Parsed.err("Regex did not match input")
    val groups = m.groupValues.drop(1)
    applyParsers(groups, parsers, labels).map(build)
}

// ---------------------------------------------------------------------------
// linesAs / blocksAs — fixed number of fragments as product
// ---------------------------------------------------------------------------

fun <A, B, R> P.linesAs(
    pa: Parser<A>,
    pb: Parser<B>,
    labels: List<String> = listOf("_1", "_2"),
    build: (A, B) -> R
): Parser<R> = fragmentsAs(
    listOf(pa, pb),
    labels,
    { v ->
        @Suppress("UNCHECKED_CAST")
        build(v[0] as A, v[1] as B)
    }
) { s -> s.lineSequence().mapIndexed { i, line -> line to i }.toList() }

fun <A, B, C, R> P.linesAs(
    pa: Parser<A>,
    pb: Parser<B>,
    pc: Parser<C>,
    labels: List<String> = listOf("_1", "_2", "_3"),
    build: (A, B, C) -> R
): Parser<R> = fragmentsAs(
    listOf(pa, pb, pc),
    labels,
    { v ->
        @Suppress("UNCHECKED_CAST")
        build(v[0] as A, v[1] as B, v[2] as C)
    }
) { s -> s.lineSequence().mapIndexed { i, line -> line to i }.toList() }

/** Two lines with the same element parser → [Pair]. */
fun <A> P.linesAsPair(p: Parser<A>): Parser<Pair<A, A>> =
    linesAs(p, p) { a, b -> a to b }

fun <A, B, R> P.blocksAs(
    pa: Parser<A>,
    pb: Parser<B>,
    labels: List<String> = listOf("_1", "_2"),
    build: (A, B) -> R
): Parser<R> = fragmentsAs(
    listOf(pa, pb),
    labels,
    { v ->
        @Suppress("UNCHECKED_CAST")
        build(v[0] as A, v[1] as B)
    }
) { s ->
    s.split(BLOCK_SEP)
        .mapIndexed { i, b -> b to i }
        .filter { (b, _) -> b.isNotEmpty() }
}

fun <A, B, C, R> P.blocksAs(
    pa: Parser<A>,
    pb: Parser<B>,
    pc: Parser<C>,
    labels: List<String> = listOf("_1", "_2", "_3"),
    build: (A, B, C) -> R
): Parser<R> = fragmentsAs(
    listOf(pa, pb, pc),
    labels,
    { v ->
        @Suppress("UNCHECKED_CAST")
        build(v[0] as A, v[1] as B, v[2] as C)
    }
) { s ->
    s.split(BLOCK_SEP)
        .mapIndexed { i, b -> b to i }
        .filter { (b, _) -> b.isNotEmpty() }
}

/**
 * @param extract pairs of (fragment text, original index for error paths)
 */
private fun <R> fragmentsAs(
    parsers: List<Parser<*>>,
    labels: List<String>,
    build: (List<Any?>) -> R,
    extract: (String) -> List<Pair<String, Int>>
): Parser<R> = Parser { s ->
    val fragments = extract(s)
    val tokens = fragments.map { it.first }
    applyParsers(tokens, parsers, labels) { idx ->
        fragments.getOrNull(idx)?.second?.let { i -> "Frag[$i]" }
    }.map(build)
}
