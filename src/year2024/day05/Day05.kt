package year2024.day05

import aocparse.Fmt
import aocparse.parse
import exts.middle
import puzzle.core.*
import puzzle.runner.DayRunner
import year2024.DayOf2024

@Fmt("{before}|{after}")
data class Rule(val before: Int, val after: Int)

@Fmt("{rules:\n}\n\n{prints:\n}")
data class Day05Input(val rules: Set<Rule>, val prints: List<List<Int>>)

object Day05 : DayOf2024(5, "Print Queue") {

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

    private fun parseInput(input: String): Day05Input = input.parse()

    fun cmpr(rules: Set<Rule>): Comparator<Int> =
        Comparator { i1: Int, i2: Int ->
            when {
                Rule(i1, i2) in rules -> -1
                Rule(i2, i1) in rules -> 1
                else -> 0
            }
        }

    override fun part1(input: String): Any? {
        val (rules, prints) = parseInput(input)
        return prints
            .filter { it == it.sortedWith(cmpr(rules)) }
            .sumOf { it.middle }
    }

    override fun part2(input: String): Any? {
        val (rules, prints) = parseInput(input)
        return prints
            .filter { it != it.sortedWith(cmpr(rules)) }
            .map { it.sortedWith(cmpr(rules)) }
            .sumOf { it.middle }
    }
}

fun main() { DayRunner.runAndPrint(Day05) }
