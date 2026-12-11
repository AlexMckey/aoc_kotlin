package year2026.day11

import aocparse.Fmt
import intervals.Interval
import intervals.Intervals
import puzzle.core.ExpectedResult
import puzzle.core.Test
import puzzle.runner.DayRunner
import year2026.DayOf2026

sealed interface Op {
    operator fun invoke(acc: Long): Long
    operator fun invoke(set: Intervals): Intervals

    @Fmt("acc + {value}")
    data class Add(val value: Long) : Op {
        override fun invoke(acc: Long): Long = acc + value
        override fun invoke(set: Intervals): Intervals = set.shift(-value)
    }

    @Fmt("{value} - acc")
    data class Sub(val value: Long) : Op {
        override fun invoke(acc: Long): Long = value - acc
        override fun invoke(set: Intervals): Intervals = set.reflect(value)
    }
}

sealed interface Rel {
    operator fun invoke(acc: Long): Boolean

    @Fmt("< {bound}")
    data class LT(val bound: Long) : Rel {
        override fun invoke(acc: Long): Boolean = acc < bound
    }

    @Fmt("> {bound}")
    data class GT(val bound: Long) : Rel {
        override fun invoke(acc: Long): Boolean = acc > bound
    }
}

sealed interface Cmd {
    operator fun invoke(acc: Long): Long

    /** Values this command sends into [targets]. The two branches sit on opposite sides of the bound. */
    operator fun invoke(targets: Intervals): Intervals

    @Fmt("acc = {op} if acc {rel}")
    data class When(val op: Op, val rel: Rel) : Cmd {
        override fun invoke(acc: Long): Long = if (rel(acc)) op(acc) else acc

        override fun invoke(targets: Intervals): Intervals = when (rel) {
            is Rel.LT -> targets.atLeast(rel.bound) + op(targets).below(rel.bound)
            is Rel.GT -> targets.atMost(rel.bound) + op(targets).above(rel.bound)
        }
    }

    @Fmt("acc = {op}")
    data class Run(val op: Op) : Cmd {
        override fun invoke(acc: Long): Long = op(acc)
        override fun invoke(targets: Intervals): Intervals = op(targets)
    }
}

object Day11 : DayOf2026<List<Cmd>>(11, "Sprawling Warehouse") {

    private const val targetID = 2026L

    override val expected = ExpectedResult(114416610143L, 192157933204408L)

    override val tests = listOf(
        Test(
            "Test1",
            """
            acc = acc + 48 if acc < 460
            acc = 1538 - acc
            acc = 2109 - acc if acc > 1055
            acc = acc + 513
            acc = acc + -8 if acc > 1554
            acc = 3937 - acc
            acc = 4773 - acc if acc > 2385
            acc = acc + 1 if acc > 2380
            acc = 4765 - acc if acc < 2382
            acc = acc + -1 if acc < 2384
            acc = 4769 - acc if acc < 2385
            acc = acc + -359
            """.trimIndent(),
            3545L,
            40,
        ),
    )

    private fun locationID(program: List<Cmd>, id: Long): Long =
        program.fold(id) { acc, cmd -> cmd(acc) }

    private fun idLocations(program: List<Cmd>, loc: Intervals): Intervals =
        program.foldRight(loc) { cmd, acc -> cmd(acc) }

    override fun part1(input: List<Cmd>): Any = locationID(input, targetID)

    override fun part2(input: List<Cmd>): Any =
        idLocations(input, Intervals.of(Interval.point(targetID))).size
}

fun main() { DayRunner.runAndPrint(Day11) }

//Year 2026 Day 11 : Sprawling Warehouse
//=== TEST: Test1 ===
// [V] Part 1: 3545
// [V] Part 2: 40
//=== Running on Real Data ===
//Year 2026 Day 11 : Sprawling Warehouse
//     Load  : [    7ms |     901KB ]
//     Parse : [   12ms |     345KB ]
// [V] Part 1: [    0ms |     146KB ] -> 114416610143
// [V] Part 2: [   73ms |   25.79MB ] -> 192157933204408