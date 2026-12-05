package old_year2024.day06

import grid.Board
import pos.Dirs
import pos.PosXY
import pos.Walker
import puzzle.core.*
import puzzle.runner.DayRunner
import year2024.DayOf2024

data class GuardTravel(private val input: String) {
    private var grid = Board.of(input)
    private val start = Walker(grid.posOfChar('^')!!, Dirs.N)

    private fun withObstacle(p: PosXY): Board =
        grid.set(p, '#')

    private fun patrol(): Pair<Set<PosXY>, Boolean> {
        val seen = mutableSetOf<Walker>()
        var cur = start
        while (cur.p in grid && !seen.contains(cur)) {
            seen.add(cur)
            cur = nextState(cur)
        }
        return seen.map { it.p }.toSet() to (cur.p in grid)
    }

    private fun nextState(cur: Walker): Walker {
        val fwd = cur.step
        return if (grid.isEqAt(fwd.p, '#')) cur.turnR else fwd
    }
}

object Day06 : DayOf2024<String>(6, "Guard Gallivant") {

    override fun parse(raw: String): String = raw
    override fun part1(input: String): Any? = TODO()
    override fun part2(input: String): Any? = TODO()

    override val expected = ExpectedResult(part1 = 4580, part2 = 1480)

    override val tests = listOf(
        Test(
            "Sample",
            """
            |....#.....
            |.........#
            |..........
            |..#.......
            |.......#..
            |..........
            |.#..^.....
            |........#.
            |#.........
            |......#...
            """.trimIndent(),
            expectedPart1 = 41,
            expectedPart2 = 6
        )
    )
}

//fun main() { DayRunner.runAndPrint(Day06) }
fun main() { DayRunner.runTestOnly(Day06) }
