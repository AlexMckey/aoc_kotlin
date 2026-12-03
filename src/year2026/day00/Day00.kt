package year2026.day00

import puzzle.core.*
import puzzle.runner.DayRunner
import exts.groupCount
import year2026.DayOf2026
import kotlin.math.absoluteValue

object Day00 : DayOf2026<List<Int>>(0, "Simple Sample") {

    override val expected = ExpectedResult(120, 20_118_067_200L)

    override val tests = listOf(
        Test(
            "Simple Sample",
            "1,2,3,4,5,6,7,8,9",
            45,
            362_880
        )
    )

    override fun part1(input: List<Int>): Any? = input.sum()

    override fun part2(input: List<Int>): Any? =
        input.fold(1L) { acc, cur -> cur * acc }
}

fun main() { DayRunner.runAndPrint(Day00) }

//Year 2026 Day 00 : Simple Sample
//=== TEST: Simple Sample ===
// [V] Part 1: 45
// [V] Part 2: 362880
//=== Running on Real Data ===
//Year 2026 Day 00 : Simple Sample
//     Load  : [   13ms |    1.22MB ]
//     Parse : [    0ms |      70KB ]
// [V] Part 1: [    0ms |      70KB ] -> 120
// [V] Part 2: [    0ms |      70KB ] -> 20118067200

