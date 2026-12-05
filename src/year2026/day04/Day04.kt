package year2026.day04

import aocparse.Line
import puzzle.core.ExpectedResult
import puzzle.core.Test
import puzzle.runner.DayRunner
import year2026.DayOf2026

object Day04 : DayOf2026<List<Line>>(4, "Perilous Pier") {

    override val expected = ExpectedResult(8221, 1837)

    override val tests = listOf(
        Test("Test1", "rgbrgbrgbr\n?rv\no??v???y\n??bg?v??\n??b?????\n???", 16),
        Test("Test2", "rro??\n?g\n?g???\n??r?????\n??g?\n??\nyy?v?o\n???v\nb?g??\n?y??v?or\n????r?o\n??\n?????\n?r??v?r", expectedPart2 = 16),
    )

    private fun isPattern(source: String, len: Int): Boolean {
        val pattern = source.take(len).toCharArray()
        for ((i, element) in source.withIndex()) {
            if (element == '?') continue
            if (pattern[i % len] == '?') pattern[i % len] = element
            else if (pattern[i % len] != element) return false
        }
        return true
    }

    private fun findPatternLen(pattern: String): Int =
        (1 .. pattern.length).first{ isPattern(pattern, it) }

    override fun part1(input: List<Line>): Any =
        input.map{ it.value }.sumOf(::findPatternLen)

    override fun part2(input: List<Line>): Any =
        findPatternLen(input.joinToString("") { it.value })
}

fun main() { DayRunner.runAndPrint(Day04) }

//Year 2026 Day 04 : Perilous Pier
//=== TEST: Test1 ===
// [V] Part 1: 16
// [V] Part 2: 29
//=== TEST: Test2 ===
// [V] Part 1: 31
// [V] Part 2: 16
//=== Running on Real Data ===
//Year 2026 Day 04 : Perilous Pier
//     Load  : [    8ms |     901KB ]
//     Parse : [    4ms |    1.04MB ]
// [V] Part 1: [    3ms |     923KB ] -> 8221
// [V] Part 2: [   10ms |    5.16MB ] -> 1837
