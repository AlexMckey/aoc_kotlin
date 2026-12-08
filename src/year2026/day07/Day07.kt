package year2026.day07

import aocparse.Fmt
import aocparse.Word
import math.SparseGaussian
import math.SparseGaussian.Equation
import puzzle.core.ExpectedResult
import puzzle.core.Test
import puzzle.runner.DayRunner
import year2026.DayOf2026

@Fmt("{x},{y}")
data class Coord(val x: Int, val y: Int)

sealed interface Location {
    @Fmt("{name} is at {at}")
    data class At(val name: Word, val at: Coord) : Location

    @Fmt("{name} is between {a} and {b}")
    data class Between(val name: Word, val a: Word, val b: Word) : Location

    @Fmt("{name} is {delta} from {from}")
    data class Offset(val name: Word, val delta: Coord, val from: Word) : Location
}

object Day07 : DayOf2026<List<Location>>(7, "Lava Flows") {

    override val expected = ExpectedResult("10364,15127", "17387,11625")

    override val tests = listOf(
        Test(
            "Test1",
            """
            A is at 10606,13707
            B is +17,-161 from A
            C is -91,+60 from D
            E is at 10379,13888
            G is +0,-0 from H
            SHOVEL is between F and C
            F is at 9960,13817
            D is between E and B
            """.trimIndent(),
            "10185,13797",
        ),
    )

    private fun mentions(locations: List<Location>, name: String): Boolean =
        locations.any { location ->
            when (location) {
                is Location.At -> location.name.value == name
                is Location.Offset -> location.name.value == name || location.from.value == name
                is Location.Between ->
                    location.name.value == name || location.a.value == name || location.b.value == name
            }
        }

    private fun coordinate(
        locations: List<Location>,
        name: String,
        coord: (Coord) -> Int,
    ): Int? {
        val equations = locations.map { location ->
            when (location) {
                is Location.At -> Equation(coord(location.at), location.name.value to 1)
                is Location.Offset -> Equation(
                    coord(location.delta),
                    location.name.value to 1,
                    location.from.value to -1,
                )
                is Location.Between -> Equation(
                    0,
                    location.name.value to 2,
                    location.a.value to -1,
                    location.b.value to -1,
                )
            }
        }
        return SparseGaussian.solve(equations)?.fixed(name)?.toIntOrNull()
    }

    private fun locate(locations: List<Location>, name: String): String? {
        if (!mentions(locations, name)) return null
        val x = coordinate(locations, name) { it.x } ?: return null
        val y = coordinate(locations, name) { it.y } ?: return null
        return "$x,$y"
    }

    override fun part1(input: List<Location>): Any? = locate(input, "SHOVEL")

    override fun part2(input: List<Location>): Any? = locate(input, "X")
}

fun main() { DayRunner.runAndPrint(Day07) }

//Year 2026 Day 07 : Lava Flows
//=== TEST: Test1 ===
// [V] Part 1: 10185,13797
// [?] Part 2: unsolved
//=== Running on Real Data ===
//Year 2026 Day 07 : Lava Flows
//     Load  : [    7ms |     901KB ]
//     Parse : [   45ms |    3.15MB ]
// [V] Part 1: [  166ms |   30.06MB ] -> 10364,15127
// [V] Part 2: [  132ms |    5.63MB ] -> 17387,11625