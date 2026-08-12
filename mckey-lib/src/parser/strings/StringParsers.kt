package parser.strings

import exts.pair
import parser.core.P
import parser.core.Parser
import parser.structure.ints
import parser.structure.longs

/**
 * Variant A+: ergonomic [String] helpers for AoC input.
 *
 * Prefer [parser.core.P] combinators for composable typed pipelines;
 * these extensions stay short for simple one-off parsing.
 *
 * **Trim policy:** [asInts]/[asLongs]/[asIntPair] trim tokens via `toInt`/`toLong`
 * (whitespace around numbers is OK). [asPair]/[asLines] preserve surrounding spaces
 * on parts unless you trim yourself. [allInts]/[ints] match numbers anywhere.
 */

val numsReg = """(-?\d+)""".toRegex()

// --- number extraction ---

fun String.allInts(): List<Int> =
    numsReg.findAll(this).map { it.value.toInt() }.toList()

fun String.allLongs(): List<Long> =
    numsReg.findAll(this).map { it.value.toLong() }.toList()

/** Alias of [allInts] (Scala-style name). */
fun String.ints(): List<Int> = allInts()

/** Alias of [allLongs]. */
fun String.longs(): List<Long> = allLongs()

/** All ints chunked into pairs (odd trailing element is dropped). */
fun String.intPairs(): List<Pair<Int, Int>> =
    allInts().chunked(2).mapNotNull { c -> if (c.size == 2) c[0] to c[1] else null }

fun String.allRegs(regexStr: String): List<String> =
    regexStr.toRegex().findAll(this).flatMap { it.groupValues.drop(1) }.toList()

// --- split / lines / blocks ---

fun <Out> String.parseSplit(sep: String = "\n", out: (String) -> Out): List<Out> =
    this.split(sep).map(out)

fun String.asLines(): List<String> = this.lines()

/** Non-empty lines only (blank lines dropped). */
fun String.nonEmptyLines(): List<String> = lines().filter { it.isNotEmpty() }

fun <Out> String.parseLines(out: (String) -> Out): List<Out> = asLines().map(out)

fun <Out> String.parseNonEmptyLines(out: (String) -> Out): List<Out> =
    nonEmptyLines().map(out)

fun String.asInts(sep: String = "\n"): List<Int> = parseSplit(sep, String::toInt)

fun String.asLongs(sep: String = "\n"): List<Long> = parseSplit(sep, String::toLong)

fun String.asPair(pairSep: String = " "): Pair<String, String> =
    parseSplit(pairSep) { it }.pair

fun String.asIntPair(pairSep: String = " "): Pair<Int, Int> {
    val (a, b) = asPair(pairSep)
    return a.trim().toInt() to b.trim().toInt()
}

fun <Out> String.parsePair(
    pairSep: String = " ",
    out: (Pair<String, String>) -> Out
): Out = asPair(pairSep).let(out)

/**
 * Flat capture groups → map each group string (legacy).
 * Prefer [parseMatches] when one match should become one value.
 */
fun <Out> String.parseRegex(regexStr: String, out: (String) -> Out): List<Out> =
    allRegs(regexStr).map(out)

/** Each regex match → one [Out] (groups available as full [MatchResult]). */
fun <Out> String.parseMatches(regex: Regex, out: (MatchResult) -> Out): List<Out> =
    regex.findAll(this).map(out).toList()

fun <Out> String.parseMatches(regexStr: String, out: (MatchResult) -> Out): List<Out> =
    parseMatches(regexStr.toRegex(), out)

/** Capture groups of each match as [List]<[String]> (group 1..n). */
fun <Out> String.parseGroupLists(regexStr: String, out: (List<String>) -> Out): List<Out> =
    regexStr.toRegex().findAll(this).map { out(it.groupValues.drop(1)) }.toList()

fun String.asBlocks(): List<String> = this.split("\n\n")

fun <T1, T2> String.parseBlocks(
    f1: (String) -> T1,
    f2: (String) -> T2
): Pair<T1, T2> = asBlocks().let { f1(it[0]) to f2(it[1]) }

fun <T1, T2, T3> String.parseBlocks(
    f1: (String) -> T1,
    f2: (String) -> T2,
    f3: (String) -> T3
): Triple<T1, T2, T3> = asBlocks().let { Triple(f1(it[0]), f2(it[1]), f3(it[2])) }

fun String.replaceAll(vararg pairs: Pair<Char, Char>): String =
    pairs.fold(this) { acc, (from, to) -> acc.replace(from, to) }

fun String.splitMultiple(vararg delimiters: String): List<String> =
    delimiters.fold(listOf(this)) { acc, delim ->
        acc.flatMap { it.split(delim) }
    }

// --- bridge to variant B (B4) ---

/** Parse with a [Parser], throwing on failure. */
fun <A> String.parse(p: Parser<A>): A = p.parse(this).getOrThrow()

/** Parse with a [Parser], returning [parser.core.Parsed]. */
fun <A> String.parseOrError(p: Parser<A>) = p.parse(this)

/** Convenience: extract ints via declarative [P.ints]. */
fun String.parseInts(): List<Int> = parse(P.ints)

fun String.parseLongs(): List<Long> = parse(P.longs)
