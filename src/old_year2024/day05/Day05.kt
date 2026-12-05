package old_year2024.day05

import exts.middle
import puzzle.core.*
import puzzle.runner.DayRunner
import year2024.DayOf2024

// for parsing with parser.strings
import parser.strings.asIntPair
import parser.strings.asInts
import parser.strings.intPairs
import parser.strings.nonEmptyLines
import parser.strings.parseBlocks

private fun parseInputStrings(input: String): Pair<Rules, Prints> =
    input.parseBlocks(
        //{ it.nonEmptyLines().map { it.asIntPair("|") } }, // rules
        { it.intPairs().toSet() },
        { it.nonEmptyLines().map { it.asInts(",") } }        // prints
    )

typealias Rules = Set<Pair<Int, Int>>
typealias Prints = List<List<Int>>

object Day05 : DayOf2024<Pair<Rules, Prints>>(5, "Print Queue") {

    override val expected = ExpectedResult(part1 = 6267, part2 = 5184)

    override val tests = listOf(
        Test(
            "Sample",
            """
            |47|53
            |97|13
            |97|61
            |97|47
            |75|29
            |61|13
            |75|53
            |29|13
            |97|29
            |53|29
            |61|53
            |97|53
            |61|29
            |47|13
            |75|47
            |97|75
            |47|61
            |75|61
            |47|29
            |75|13
            |53|13
            |
            |75,47,61,53,29
            |97,61,53,29,13
            |75,29,13
            |75,97,47,61,53
            |61,13,29
            |97,13,75,29,47
            """.trimMargin(),
            expectedPart1 = 143,
            expectedPart2 = 123
        )
    )

    fun cmpr(rules: Rules): Comparator<Int> =
        Comparator {i1: Int, i2: Int ->
            when {
                rules.contains(i1 to i2) -> -1
                rules.contains(i2 to i1) -> 1
                else -> 0
            }
        }

    override fun parse(raw: String): Pair<Rules, Prints> = parseInputStrings(raw)

    override fun part1(input: Pair<Rules, Prints>): Any? {
        val (rules, prints) = input
        return prints
            .filter { it == it.sortedWith(cmpr(rules)) }
            .sumOf { it.middle }
    }


    override fun part2(input: Pair<Rules, Prints>): Any? {
        val (rules, prints) = input
        return prints
            .filter { it != it.sortedWith(cmpr(rules)) }
            .map { it.sortedWith(cmpr(rules)) }
            .sumOf { it.middle }
    }
}

fun main() { DayRunner.runAndPrint(Day05) }

//Year 2024 Day 05 : Print Queue
//=== TEST: Sample ===
// [V] Part 1: 143
// [V] Part 2: 123
//=== Running on Real Data ===
//Year 2024 Day 05 : Print Queue
//     Load  : [   14ms |    1.22MB ]
// [V] Part 1: [   38ms |    1.38MB ] -> 6267
// [V] Part 2: [   19ms |    1.23MB ] -> 5184