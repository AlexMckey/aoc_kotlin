package year2026.day08

import aocparse.Fmt
import aocparse.Word
import math.triangle
import math.triangleRoot
import puzzle.core.ExpectedResult
import puzzle.core.Test
import puzzle.runner.DayRunner
import year2026.DayOf2026

@Fmt("Seed: {seedWord}\nPassword start: {from}\nPassword length: {len}")
data class WordPass(val seedWord: Word, val from: Long, val len: Int) {
    val seed: String get() = seedWord.value
    val seedLen: Int get() = seed.length
}

object Day08 : DayOf2026<WordPass>(8, "Word Pass") {

    override val expected = ExpectedResult("vvbgdvckbqrdkvcq", "cqrkdgbvdgbvcqqb")

    override val tests = listOf(
        Test(
            "Test1",
            "Seed: abcde\nPassword start: 60\nPassword length: 8",
            "dceacbed",
            "edebcaac",
        ),
    )

    private fun passGen(input: WordPass): String {
        val need = input.from + input.len
        val acc = StringBuilder(input.seed)
        var i = 1
        while (acc.length.toLong() < need) {
            val pref = acc.substring(i - 1, i + i - 1)
            acc.append(pref.reversed())
            i++
        }
        val start = input.from.toInt() - 1
        return acc.substring(start, start + input.len)
    }

    private fun findPassword(input: WordPass): String = buildString(input.len) {
        tailrec fun find(i: Long): Char {
            if (i < input.seedLen) return input.seed[i.toInt()]
            val n = i - input.seedLen
            val step = triangleRoot(n)
            val newI = step + (step - (n - triangle(step)))
            return find(newI)
        }
        for (offset in 0 until input.len) append(find(input.from + offset - 1))
    }

    override fun part1(input: WordPass): Any = passGen(input)

    override fun part2(input: WordPass): Any =
        findPassword(input.copy(from = input.from + 100_000_000_000_000L))
}

fun main() { DayRunner.runAndPrint(Day08) }

//Year 2026 Day 08 : Word Pass
//=== TEST: Test1 ===
// [V] Part 1: dceacbed
// [V] Part 2: edebcaac
//=== Running on Real Data ===
//Year 2026 Day 08 : Word Pass
//     Load  : [    7ms |     901KB ]
//     Parse : [    1ms |     146KB ]
// [V] Part 1: [    0ms |     146KB ] -> vvbgdvckbqrdkvcq
// [V] Part 2: [    0ms |     146KB ] -> cqrkdgbvdgbvcqqb