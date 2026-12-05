package old_year2024.day03

import puzzle.core.*
import puzzle.runner.DayRunner
import match.int
import year2024.DayOf2024

object Day03 : DayOf2024<String>(3, "Mull It Over") {

    override val expected = ExpectedResult(170778545, 82868252)

    override val tests = listOf(
        Test(
        "Sample",
        "xmul(2,4)%&mul[3,7]!@^do_not_mul(5,5)+mul(32,64]then(mul(11,8)mul(8,5))",
        161,161
        ),
        Test(
        "Sample with switches",
        "xmul(2,4)&mul[3,7]!^don't()_mul(5,5)+mul(32,64](mul(11,8)undo()?mul(8,5))",
        161,48
        )
    )

    private val r = "mul\\((?<x>\\d{1,3}),(?<y>\\d{1,3})\\)|do(?:n't)?\\(\\)".toRegex()

    private fun calc(input: String, ignoreCtrl: Boolean = false): Int =
        r.findAll(input).fold(0 to true) { (acc, on), m ->
            when {
                m.value == "do()" -> if (ignoreCtrl) acc to on else acc to true
                m.value == "don't()" -> if (ignoreCtrl) acc to on else acc to false
                on || ignoreCtrl -> acc + m.int("x") * m.int("y") to on
                else -> acc to on
            }
        }.first

    override fun parse(raw: String): String = raw

    override fun part1(input: String): Any? = calc(input, ignoreCtrl = true)
    override fun part2(input: String): Any? = calc(input)
}

fun main() { DayRunner.runAndPrint(Day03) }

//Year 2024 Day 03 : Mull It Over
//=== TEST: Sample ===
// [V] Part 1: 161
// [V] Part 2: 161
//=== TEST: Sample with switches ===
// [V] Part 1: 161
// [V] Part 2: 48
//=== Running on Real Data ===
//Year 2024 Day 03 : Mull It Over
//     Load  : [   14ms |    1.22MB ]
// [V] Part 1: [   10ms |     675KB ] -> 170778545
// [V] Part 2: [    2ms |     464KB ] -> 82868252