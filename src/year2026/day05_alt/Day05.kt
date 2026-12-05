package year2026.day05_alt

import aocparse.Fmt
import exts.cartesian
import puzzle.core.ExpectedResult
import puzzle.core.Test
import puzzle.runner.DayRunner
import year2026.DayOf2026

sealed interface Key {
    companion object {
        fun eval(key: Key, v: Int): Int = when (key) {
            is Dig -> if (v == 0) key.d else v * 10 + key.d
            is Mul -> v * key.d
            is Div -> v / key.d
            is Rep -> v.toString().replace(key.d1, key.d2).toInt()
            Oct -> v.toString(8).toInt()
            Bksp -> v.toString().dropLast(1).toIntOrNull() ?: 0
        }
    }

    @Fmt("[{d}]")
    data class Dig(val d: Int) : Key

    @Fmt("[*{d}]")
    data class Mul(val d: Int) : Key

    @Fmt("[/{d}]")
    data class Div(val d: Int) : Key

    @Fmt("[{d1}->{d2}]")
    data class Rep(val d1: Char, val d2: Char) : Key

    @Fmt("[oct]")
    data object Oct : Key

    @Fmt("[bksp]")
    data object Bksp : Key
}

fun List<Key>.evalProg() = this.fold(0) { acc, key -> Key.eval(key, acc) }

fun threeKeyProg(keys: List<Key>): Sequence<List<Key>> =
    cartesian(keys, keys, keys)

object Day05alt : DayOf2026<List<Key>>(5, "Rhythmic Factory", alt = "alt") {

    override val expected = ExpectedResult(21813, 41811222)

    override val tests = listOf(
        Test("Test1", "[9] [*9] [/2] [1->9] [oct] [bksp]", 4268, 35332647),
    )

    override fun part1(input: List<Key>): Any? =
        threeKeyProg(input).map { it.evalProg() }.distinct().sum()

    /** Same reachability as [traverse.bfs] over `0..9999`, without its maps. */
    override fun part2(input: List<Key>): Long {
        val seen = BooleanArray(10_000)
        val q = IntArray(10_000)
        var head = 0
        var tail = 0
        var sum = 0L

        seen[0] = true
        q[tail++] = 0
        while (head < tail) {
            val u = q[head++]
            sum += u
            for (k in input) {
                val v = Key.eval(k,u)
                if (v in seen.indices && !seen[v]) {
                    seen[v] = true
                    q[tail++] = v
                }
            }
        }
        return sum
    }
}

fun main() { DayRunner.runAndPrint(Day05alt) }

//Year 2026 Day 05 alt : Rhythmic Factory
//=== TEST: Test1 ===
// [V] Part 1: 4268
// [V] Part 2: 35332647
//=== Running on Real Data ===
//Year 2026 Day 05 alt : Rhythmic Factory
//     Load  : [    7ms |     901KB ]
//     Parse : [    0ms |     146KB ]
// [V] Part 1: [    1ms |     199KB ] -> 21813
// [V] Part 2: [    9ms |    3.28MB ] -> 41811222