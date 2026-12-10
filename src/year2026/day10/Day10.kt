package year2026.day10

import common.NeighborsWithWeight
import grid.Board
import pos.Dirs
import pos.PosXY
import puzzle.core.ExpectedResult
import puzzle.core.Test
import puzzle.runner.DayRunner
import traverse.astar
import traverse.bfs
import traverse.bfsMulti
import year2026.DayOf2026

private typealias State = List<PosXY>

object Day10 : DayOf2026<List<Board>>(10, "Icy Expanse") {

    override val expected = ExpectedResult(48467607552L, 1118870972L)

    override val tests = listOf(
        Test(
            "Test1",
            """
            ###################
            #@#...#@....#@....#
            #.#.#.#.###.#.#####
            #...#.#.#.#.#.#...#
            #.#####.#.#.#.#.#.#
            #....S#...#S#...#S#
            ###################

            #########################
            #@..#.#@....#@..#.#@....#
            #.###.#.#####.#.#.#####.#
            #.....#.#...#.#.#.#.#...#
            #####.#.#.###.###.#.#.###
            #....S#....S#....S#....S#
            #########################

            #########################
            #@..#...#@....#.#@......#
            #.#.#.#.#.#####.#.#.#####
            #.#...#.#.#.....#.#.....#
            #.#######.#.###.#.#####.#
            #...#...#.#...#.#.#...#.#
            #.#.#.###.###.#.#.###.#.#
            #.#....S#.....#S#...#..S#
            #########################
            """.trimIndent(),
            48384L,
            11424,
        ),
    )

    private fun openNear(g: Board) = g.near { _, _, n -> g[n] != '#' }

    /** Sum of each robot's shortest walk to the nearest shelter. */
    private fun eachDist(g: Board): Int {
        val near = openNear(g)
        return g.allPosOf('@').sumOf { p ->
            val found = bfs(p, near) { g[it] == 'S' }
            found.dist.getValue(found.goal!!)
        }
    }

    /**
     * One shared direction per step. A robot blocked by a wall (or the border) stays.
     * Heuristic is the max distance to a shelter: every step helps each robot by at most one.
     */
    private fun synchroDist(g: Board): Int {
        val near = openNear(g)
        val distToShelters = bfsMulti(g.allPosOf('S'), near).dist
        val start = g.allPosOf('@')
        val neighbors: NeighborsWithWeight<State> = { st ->
            Dirs.Axis.map { d ->
                st.map { p ->
                    val next = p + d
                    if (g.getOrElse(next, '#') != '#') next else p
                } to 1
            }
        }
        val found = astar(
            start,
            neighbors,
            h = { cur -> cur.maxOf { distToShelters.getValue(it) } },
            isGoal = { cur -> cur.all { distToShelters.getValue(it) == 0 } },
        )
        return found.dist.getValue(found.goal!!)
    }

    private fun calcDists(regions: List<Board>, f: (Board) -> Int): Long =
        regions.fold(1L) { acc, g -> acc * f(g) }

    override fun part1(input: List<Board>): Any = calcDists(input, ::eachDist)

    override fun part2(input: List<Board>): Any = calcDists(input, ::synchroDist)
}

fun main() { DayRunner.runAndPrint(Day10) }

//Year 2026 Day 10 : Icy Expanse
//=== TEST: Test1 ===
// [V] Part 1: 48384
// [V] Part 2: 11424
//=== Running on Real Data ===
//Year 2026 Day 10 : Icy Expanse
//     Load  : [    7ms |     901KB ]
//     Parse : [    1ms |     146KB ]
// [V] Part 1: [    4ms |    1.28MB ] -> 48467607552
// [V] Part 2: [  638ms |   87.95MB ] -> 1118870972