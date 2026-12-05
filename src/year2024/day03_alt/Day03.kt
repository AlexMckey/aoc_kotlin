package year2024.day03_alt

import puzzle.core.*
import puzzle.runner.DayRunner
import match.int
import year2024.DayOf2024

object Day03alt : DayOf2024<List<Day03alt.Instr>>(3, "Mull It Over", alt = "alt") {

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
            161, 48
        )
    )

    private val r = "mul\\((?<x>\\d{1,3}),(?<y>\\d{1,3})\\)|do(?:n't)?\\(\\)".toRegex()

    sealed class Instr
    data class Mul(val x: Int, val y: Int) : Instr()
    data object Do : Instr()
    data object Dont : Instr()

    override fun parse(raw: String): List<Instr> = r.findAll(raw).map { m ->
        when {
            m.value == "do()" -> Do
            m.value == "don't()" -> Dont
            else -> Mul(m.int("x"), m.int("y"))
        }
    }.toList()

    override fun part1(input: List<Instr>): Any? = input.filterIsInstance<Mul>().sumOf { it.x * it.y }

    override fun part2(input: List<Instr>): Any? =
        input.fold(0 to true) { (acc, on), instr ->
            when (instr) {
                Do -> acc to true
                Dont -> acc to false
                is Mul -> if (on) acc + instr.x * instr.y to on else acc to on
            }
        }.first
}

fun main() { DayRunner.runAndPrint(Day03alt) }

//Year 2024 Day 03 alt : Mull It Over
//=== TEST: Sample ===
// [V] Part 1: 161
// [V] Part 2: 161
//=== TEST: Sample with switches ===
// [V] Part 1: 161
// [V] Part 2: 48
//=== Running on Real Data ===
//Year 2024 Day 03 alt : Mull It Over
//     Load  : [   14ms |    1.22MB ]
// [V] Part 1: [   11ms |     678KB ] -> 170778545
// [V] Part 2: [    5ms |     644KB ] -> 82868252