package parser.structure

import parser.core.P
import parser.core.Parsed
import parser.core.Parser
import parser.core.traverseIndexed

private val BLOCK_SEP = Regex("""(?:\r?\n){2}""")
private val NUM = Regex("""-?\d+""")

/** Parses every physical line (empty lines significant). */
fun <A> P.lines(p: Parser<A>): Parser<List<A>> = Parser { s ->
    val items = s.lineSequence().mapIndexed { i, line -> line to i }.toList()
    traverseIndexed(items, { "Line[$it]" }, p)
}

/** Parses non-empty physical lines; paths keep original line indices. */
fun <A> P.nonEmptyLines(p: Parser<A>): Parser<List<A>> = Parser { s ->
    val items = s.lineSequence()
        .mapIndexed { i, line -> line to i }
        .filter { (line, _) -> line.isNotEmpty() }
        .toList()
    traverseIndexed(items, { "Line[$it]" }, p)
}

/** Non-empty blocks separated by blank lines. */
fun <A> P.blocks(p: Parser<A>): Parser<List<A>> = Parser { s ->
    val items = s.split(BLOCK_SEP)
        .mapIndexed { i, block -> block to i }
        .filter { (block, _) -> block.isNotEmpty() }
    traverseIndexed(items, { "Block[$it]" }, p)
}

/**
 * Splits by [delim] (regex) and parses each token with [p].
 * Empty tokens dropped unless [keepEmpty] is true.
 */
fun <A> P.splitSeq(
    delim: String,
    p: Parser<A>,
    keepEmpty: Boolean = false
): Parser<List<A>> = Parser { s ->
    val parts = s.split(Regex(delim), limit = 0)
    val filtered = if (keepEmpty) parts else parts.filter { it.isNotEmpty() }
    val items = filtered.mapIndexed { i, t -> t to i }
    traverseIndexed(items, { "Split[$it]" }, p)
}

/** Every regex match, parsed with [p]. */
fun <A> P.matchedSeq(regex: Regex, p: Parser<A>): Parser<List<A>> = Parser { s ->
    val items = regex.findAll(s).map { it.value }.mapIndexed { i, t -> t to i }.toList()
    traverseIndexed(items, { "Match[$it]" }, p)
}

/** Extract every signed integer from noisy text. */
val P.ints: Parser<List<Int>>
    get() = matchedSeq(NUM, int)

/** Extract every signed long from noisy text. */
val P.longs: Parser<List<Long>>
    get() = matchedSeq(NUM, long)
