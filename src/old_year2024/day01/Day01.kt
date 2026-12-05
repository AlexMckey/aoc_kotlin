package old_year2024.day01

import puzzle.core.*
import puzzle.runner.DayRunner
import parser.strings.allInts
import exts.groupCount
import exts.pair
import year2024.DayOf2024
import kotlin.math.absoluteValue

object Day01 : DayOf2024<Pair<List<Int>, List<Int>>>(1, "Historian Hysteria") {

    override val expected = ExpectedResult(1151792, 21790168)

    override val tests = listOf(
        Test(
            "Official sample",
            """
            3   4
            4   3
            2   5
            1   3
            3   9
            3   3
            """.trimIndent(),
            11,
            31
        )
    )

    override fun parse(raw: String): Pair<List<Int>, List<Int>> =
        raw.allInts().chunked(2) { it.pair }.unzip()

    override fun part1(input: Pair<List<Int>, List<Int>>): Any? {
        val (ids1, ids2) = input
        return ids1.sorted().zip(ids2.sorted())
            .sumOf { (a, b) -> (a - b).absoluteValue }
    }

    override fun part2(input: Pair<List<Int>, List<Int>>): Any? {
        val (ids1, ids2) = input
        val ids2Cnt = ids2.groupCount()
        return ids1.sumOf { it * ids2Cnt.getOrDefault(it, 0) }
    }
}

fun main() { DayRunner.runAndPrint(Day01) }

//Year 2024 Day 01 : Historian Hysteria
//=== TEST: Official sample ===
// [V] Part 1: 11
// [V] Part 2: 31
//=== Running on Real Data ===
//Year 2024 Day 01 : Historian Hysteria
//     Load  : [   13ms |    1.22MB ]
// [V] Part 1: [   13ms |     823KB ] -> 1151792
// [V] Part 2: [    3ms |     830KB ] -> 21790168

