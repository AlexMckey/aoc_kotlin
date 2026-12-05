package year2026.day05

import aocparse.Fmt
import exts.cartesian
import traverse.bfs
import puzzle.core.ExpectedResult
import puzzle.core.Test
import puzzle.runner.DayRunner
import year2026.DayOf2026

sealed interface Key {
    fun eval(v: Int): Int

    @Fmt("[{d}]")
    data class Dig(val d: Int): Key {
        override fun eval(v: Int): Int  = if (v == 0) d else v * 10 + d
    }

    @Fmt("[*{d}]")
    data class Mul(val d: Int): Key {
        override fun eval(v: Int): Int = v * d
    }

    @Fmt("[/{d}]")
    data class Div(val d: Int): Key {
        override fun eval(v: Int): Int = v / d
    }

    @Fmt("[{d1}->{d2}]")
    data class Rep(val d1: Char, val d2: Char): Key {
        override fun eval(v: Int): Int = v.toString().replace(d1, d2).toInt()
    }

    @Fmt("[oct]")
    data object Oct: Key {
        override fun eval(v: Int): Int = v.toString(8).toInt()
    }

    @Fmt("[bksp]")
    data object Bksp: Key {
        override fun eval(v: Int): Int = if (v >= 10) v / 10 else 0
    }
}

fun List<Key>.evalProg() = this.fold(0){ acc, i -> i.eval(acc) }
fun threeKeyProg(keys: List<Key>): Sequence<List<Key>> =
    cartesian(keys, keys, keys)

object Day05 : DayOf2026<List<Key>>(5, "Rhythmic Factory") {

    override val expected = ExpectedResult(21813, 41811222)

    override val tests = listOf(
        Test("Test1", "[9] [*9] [/2] [1->9] [oct] [bksp]", 4268, 35332647),
    )

    override fun part1(input: List<Key>): Any? =
        threeKeyProg(input).map { it.evalProg() }.distinct().sum()

    override fun part2(input: List<Key>): Any? =
        bfs(0, { cur: Int -> input.map { it.eval(cur) }.filter { it <= 9999 } }).dist.keys.sum()
}

fun main() { DayRunner.runAndPrint(Day05) }

//Year 2026 Day 05 : Rhythmic Factory
//=== TEST: Test1 ===
// [V] Part 1: 4268
// [V] Part 2: 35332647
//=== Running on Real Data ===
//Year 2026 Day 05 : Rhythmic Factory
//     Load  : [    6ms |     901KB ]
//     Parse : [    0ms |     142KB ]
// [V] Part 1: [    2ms |     176KB ] -> 21813
// [V] Part 2: [   15ms |    6.28MB ] -> 41811222
