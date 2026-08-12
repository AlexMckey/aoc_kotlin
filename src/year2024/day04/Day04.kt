package year2024.day04

import aocparse.parse
import grid.Board
import puzzle.core.*
import puzzle.runner.DayRunner
import pos.Dirs
import year2024.DayOf2024

object Day04 : DayOf2024(4, "Ceres Search") {

    override val expected = ExpectedResult(2549, 2003)

    override val tests = listOf(
        Test(
            "Sample",
            """
            |MMMSXXMASM
            |MSAMXMSMSA
            |AMXSXMAAMM
            |MSAMASMSMX
            |XMASAMXAMM
            |XXAMMXXAMA
            |SMSMSASXSS
            |SAXAMASAAA
            |MAMMMXMMMM
            |MXMXAXMASX
            """.trimMargin(),
            expectedPart1 = 18,
            expectedPart2 = 9
        )
    )

    override fun part1(input: String): Any? {
        val g = input.parse<Board>()
        return g.filter { ch: Char -> ch == 'X' }
            .allPos
            .sumOf { p -> Dirs.All
                .count { d -> (0..<4)
                    .map { g.getOrElse(p + d * it, ' ') }
                    .joinToString("") == "XMAS" } }
    }

    override fun part2(input: String): Any? {
        val g = input.parse<Board>()
        val pat = listOf("MSSM", "SMMS", "MMSS", "SSMM")
        return g.filter { ch: Char -> ch == 'A' }
            .allPos
                .count { p -> Dirs.Diag
                    .map { d -> g.getOrElse(p + d, ' ') }
                    .joinToString("")
                    .let { pat.contains(it) }
                }
    }
}

fun main() { DayRunner.runAndPrint(Day04) }

//Year 2024 Day 04 : Ceres Search
//=== TEST: Sample ===
// [V] Part 1: 18
// [V] Part 2: 9
//=== Running on Real Data ===
//Year 2024 Day 04 : Ceres Search
//     Load  : [   14ms |    1.22MB ]
// [V] Part 1: [   48ms |    9.21MB ] -> 2549
// [V] Part 2: [   11ms |    3.00MB ] -> 2003