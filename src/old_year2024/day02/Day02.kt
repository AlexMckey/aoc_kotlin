package old_year2024.day02

import puzzle.core.*
import puzzle.runner.DayRunner
import parser.strings.asInts
import parser.strings.parseLines
import year2024.DayOf2024

import kotlin.math.absoluteValue
import kotlin.math.sign

object Day02 : DayOf2024<List<Day02.Report>>(2, "Red-Nosed Reports") {

    override val expected = ExpectedResult(432, 488)

    override val tests = listOf(
        Test(
        "Sample",
        """7 6 4 2 1
            |1 2 7 8 9
            |9 7 6 2 1
            |1 3 2 4 5
            |8 6 4 4 1
            |1 3 6 7 9""".trimMargin(),
        2,4
        )
    )

    override fun parse(raw: String): List<Report> = raw.parseLines { Report(it.asInts(" ")) }

    class Report(private val report: List<Int>){
        private val goalSign = (report.first() - report.last()).sign
        fun isSafe(): Boolean = report.zipWithNext(Int::minus)
            .all { it.sign == goalSign && it.absoluteValue in 1..3 }
        fun isSafeWithOneBad(): Boolean = report.indices
            .any{ Report(report.slice(report.indices - it)).isSafe() }
    }

    override fun part1(input: List<Report>): Any? = input.count { it.isSafe() }

    override fun part2(input: List<Report>): Any? = input.count { it.isSafe() || it.isSafeWithOneBad() }
}

fun main() { DayRunner.runAndPrint(Day02) }

//Year 2024 Day 02 : Red-Nosed Reports
//=== TEST: Sample ===
// [V] Part 1: 2
// [V] Part 2: 4
//=== Running on Real Data ===
//Year 2024 Day 02 : Red-Nosed Reports
//     Load  : [   12ms |    1.22MB ]
// [V] Part 1: [    7ms |     807KB ] -> 432
// [V] Part 2: [   10ms |     478KB ] -> 488
