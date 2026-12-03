package year2026.day01

import exts.groupCount
import exts.mul
import puzzle.core.ExpectedResult
import puzzle.core.Test
import puzzle.runner.DayRunner
import year2026.DayOf2026

object Day01 : DayOf2026<List<Int>>(1, "Dusty Shed") {

    override val expected = ExpectedResult(145_344_468, 11_290_448)

    override val tests = listOf(
        Test(
            "Original Sample",
            "57\n57\n55\n57\n76\n78\n57\n45\n43\n78\n43\n76\n43\n78\n57\n45\n57\n76\n43\n43\n76",
            186_276,
            193_050
        )
    )

    fun part(input: List<Int>, sortDescending: Boolean = false): Long =
        input.groupCount()
            .toList()
            .let { if (sortDescending) it.sortedByDescending { it.second } else it.sortedBy { it.second } }
            .take(3)
            .map { it.first }
            .mul()

    override fun part1(input: List<Int>): Any? =
        part(input, sortDescending = true)

    override fun part2(input: List<Int>): Any? =
        part(input)
}

fun main() { DayRunner.runAndPrint(Day01) }

//Year 2026 Day 01 : Dusty Shed
//=== TEST: Original Sample ===
// [V] Part 1: 186276
// [V] Part 2: 193050
//=== Running on Real Data ===
//Year 2026 Day 01 : Dusty Shed
//     Load  : [   17ms |    1.22MB ]
//     Parse : [    5ms |     501KB ]
// [V] Part 1: [    2ms |      81KB ] -> 145344468
// [V] Part 2: [    2ms |      81KB ] -> 11290448