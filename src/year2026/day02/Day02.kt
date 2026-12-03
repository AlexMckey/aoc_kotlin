package year2026.day02

import puzzle.core.ExpectedResult
import puzzle.core.Test
import puzzle.runner.DayRunner
import year2026.DayOf2026

object Day02 : DayOf2026<List<Char>>(2, "Fulminating Farmland") {

    override val expected = ExpectedResult(3937, 6397)

    override val tests = listOf(
        Test(
            "Original Sample",
            "obbvb",
            16
        ),
        Test(
            "Sample 1",
            "roygbv",
            11
        ),
        Test(
            "Sample 2",
            "vbgyor",
            30
        ),
        Test(
            "Sample 3",
            "vvvvvv",
            35
        ),
        Test(
            "Sample 4",
            "rybryb",
            null,
            32
        ),
        Test(
            "Sample 5",
            "vrvbvg",
            null,
            33
        ),
        Test(
            "Sample 6",
            "groovyyoyo",
            null,
            55
        ),
        Test(
            "Sample 7",
            "roygbvroygbvroygbv",
            null,
            103
        )
    )
    
    private const val COLORS = "roygbv"
    private const val LEN = COLORS.length
    
    private fun jump(ch: Char): Int =
        COLORS.indexOf(ch).let { if (it == 0) LEN else it }
    
    private fun calcDistance(input: List<Char>): Int {
        val idxs = input.map(::jump)
        return (listOf(0) + idxs).zipWithNext()
            //.map { [a, b] -> b - a }
            .map { (a, b) -> b - a }
            .sumOf { if (it <= 0) LEN + it else it }
    }

    override fun part1(input: List<Char>): Any? =
        calcDistance(input)

    override fun part2(input: List<Char>): Any? =
        calcDistance(input.sortedByDescending(::jump))
}

fun main() { DayRunner.runAndPrint(Day02) }

//Year 2026 Day 02 : Fulminating Farmland
//=== TEST: Original Sample ===
// [V] Part 1: 16
// [V] Part 2: 25
//=== TEST: Sample 1 ===
// [V] Part 1: 11
// [V] Part 2: 31
//=== TEST: Sample 2 ===
// [V] Part 1: 30
// [V] Part 2: 31
//=== TEST: Sample 3 ===
// [V] Part 1: 35
// [V] Part 2: 35
//=== TEST: Sample 4 ===
// [V] Part 1: 16
// [V] Part 2: 32
//=== TEST: Sample 5 ===
// [V] Part 1: 21
// [V] Part 2: 33
//=== TEST: Sample 6 ===
// [V] Part 1: 37
// [V] Part 2: 55
//=== TEST: Sample 7 ===
// [V] Part 1: 23
// [V] Part 2: 103
//=== Running on Real Data ===
//Year 2026 Day 02 : Fulminating Farmland
//     Load  : [    7ms |     901KB ]
//     Parse : [    1ms |     145KB ]
// [V] Part 1: [    0ms |     198KB ] -> 3937
// [V] Part 2: [    2ms |     198KB ] -> 6397