package old_year2024.day05_alt2

import exts.middle
import parser.core.P
import parser.product.blocksAs
import parser.reflect.splitAs
import parser.strings.parse
import parser.structure.nonEmptyLines
import parser.structure.splitSeq
import puzzle.core.*
import puzzle.runner.DayRunner
import year2024.DayOf2024

// Top-level so parser.reflect can call the primary constructor.
data class Rule(val before: Int, val after: Int)

data class DayInput(
    val rules: List<Rule>,
    val prints: List<List<Int>>
)

/**
 * Alt: reflection parser (variant C) + position checks / bubble-fix reorder.
 *
 * Validity: every applicable rule must have `before` left of `after` (index map).
 * Part 2: bubble-swap adjacent pages that violate a rule (no full sort/comparator).
 */
object Day05alt2 : DayOf2024(5, "Print Queue", alt = "idx") {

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

    private val inputP = P.blocksAs(
        pa = P.nonEmptyLines(P.splitAs<Rule>("\\|")),
        pb = P.nonEmptyLines(P.splitSeq(",", P.int)),
        labels = listOf("rules", "prints"),
        build = ::DayInput
    )

    private fun parseInput(input: String): DayInput = input.parse(inputP)

    private fun isValid(pages: List<Int>, rules: List<Rule>): Boolean {
        val pos = pages.withIndex().associate { (i, v) -> v to i }
        return rules.all { (before, after) ->
            val ib = pos[before] ?: return@all true
            val ia = pos[after] ?: return@all true
            ib < ia
        }
    }

    /**
     * Bubble-fix: swap adjacent pages when they appear in reverse of a rule.
     * Rule (a|b) means a before b → if we see b immediately before a and a|b exists, swap.
     */
    private fun fixOrder(pages: List<Int>, ruleSet: Set<Pair<Int, Int>>): List<Int> {
        val arr = pages.toMutableList()
        var changed = true
        while (changed) {
            changed = false
            for (i in 0 until arr.lastIndex) {
                if ((arr[i + 1] to arr[i]) in ruleSet) {
                    val t = arr[i]
                    arr[i] = arr[i + 1]
                    arr[i + 1] = t
                    changed = true
                }
            }
        }
        return arr
    }

    override fun part1(input: String): Any? {
        val (rules, prints) = parseInput(input)
        return prints.filter { isValid(it, rules) }.sumOf { it.middle }
    }

    override fun part2(input: String): Any? {
        val (rules, prints) = parseInput(input)
        val ruleSet = rules.map { it.before to it.after }.toSet()
        return prints
            .filterNot { isValid(it, rules) }
            .sumOf { fixOrder(it, ruleSet).middle }
    }
}

fun main() {
    DayRunner.runAndPrint(Day05alt2)
}

//Year 2024 Day 05 idx : Print Queue
//=== TEST: Sample ===
// [V] Part 1: 143
// [V] Part 2: 123
//=== Running on Real Data ===
//Year 2024 Day 05 idx : Print Queue
//     Load  : [   12ms |     900KB ]
// [V] Part 1: [   42ms |    2.86MB ] -> 6267
// [V] Part 2: [   21ms |    3.26MB ] -> 5184