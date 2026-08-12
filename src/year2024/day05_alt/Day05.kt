package year2024.day05_alt

import aocparse.Fmt
import aocparse.parse
import exts.middle
import puzzle.core.*
import puzzle.runner.DayRunner
import traverse.topologicalSort
import year2024.DayOf2024

object Day05alt : DayOf2024(5, "Print Queue", alt = "topo") {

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

    @Fmt("{before}|{after}")
    data class Rule(val before: Int, val after: Int)

    @Fmt("{rules:\n}\n\n{prints:\n}")
    data class Day05Input(val rules: Set<Rule>, val prints: List<List<Int>>)

    /** Only rules whose both pages appear in [pages]; edge before → after. */
    private fun orderPages(pages: List<Int>, rules: Set<Rule>): List<Int> {
        val set = pages.toSet()
        val succ = HashMap<Int, MutableList<Int>>()
        for (p in pages) succ[p] = ArrayList()
        for ((before, after) in rules) {
            if (before in set && after in set) {
                succ.getValue(before).add(after)
            }
        }
        return topologicalSort(pages) { succ[it].orEmpty() }
            ?: error("cycle among pages $pages")
    }

    private fun isValid(pages: List<Int>, rules: Set<Rule>): Boolean {
        val pos = pages.withIndex().associate { (i, v) -> v to i }
        return rules.all { (before, after) ->
            val ib = pos[before] ?: return@all true
            val ia = pos[after] ?: return@all true
            ib < ia
        }
    }

    override fun part1(input: String): Any? {
        val data = input.parse<Day05Input>()
        return data.prints.filter { isValid(it, data.rules) }.sumOf { it.middle }
    }

    override fun part2(input: String): Any? {
        val data = input.parse<Day05Input>()
        return data.prints
            .filterNot { isValid(it, data.rules) }
            .sumOf { orderPages(it, data.rules).middle }
    }
}

fun main() { DayRunner.runAndPrint(Day05alt) }

//Year 2024 Day 05 topo : Print Queue
//=== TEST: Sample ===
// [V] Part 1: 143
// [V] Part 2: 123
//=== Running on Real Data ===
//Year 2024 Day 05 topo : Print Queue
//     Load  : [   14ms |    1.22MB ]
// [V] Part 1: [   36ms |     686KB ] -> 6267
// [V] Part 2: [   31ms |    1.28MB ] -> 5184