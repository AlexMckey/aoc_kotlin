package year2026.day12

import aocparse.Fmt
import common.NeighborsWithLongWeight
import exts.unorderedPairs
import grid.Board
import pos.Dir
import pos.Dirs
import pos.PosXY
import puzzle.core.ExpectedResult
import puzzle.core.Test
import puzzle.runner.DayRunner
import traverse.bfs
import traverse.dijkstraLong
import year2026.DayOf2026

private typealias ExitDistances = Map<Set<Dir>, Long>

private fun door(side: Dir, size: PosXY): PosXY {
    val center = size / 2
    return when (side) {
        Dirs.W -> PosXY(0, center.y)
        Dirs.E -> PosXY(size.x - 1, center.y)
        Dirs.N -> PosXY(center.x, 0)
        Dirs.S -> PosXY(center.x, size.y - 1)
        else -> error("door is only defined for an axis direction, got $side")
    }
}

@Fmt("Room \"{name}\":\n\n{rec}\n\n{mun}")
data class Room(val name: Char, val rec: Board, val mun: Board) {

    fun exitDistances(): ExitDistances {
        val doors = Dirs.Axis.map { it to door(it, PosXY(mun.width, mun.height)) }
            .filter { (_, pos) -> mun[pos] != '#' }
        val open = mun.near(Dirs.Axis) { g, _, next -> g[next] != '#' }
        return doors.unorderedPairs().mapNotNull { (a, b) ->
            val (sideA, posA) = a
            val (sideB, posB) = b
            bfs(posA, open) { it == posB }.distanceTo(posB)?.let { setOf(sideA, sideB) to it.toLong() }
        }.toMap()
    }

    fun exits(costs: (Char) -> ExitDistances): ExitDistances {
        fun shorter(left: Long?, right: Long?): Long? = when {
            left == null -> right
            right == null -> left
            else -> minOf(left, right)
        }

        fun cross(entry: Dir, exit: Dir): Long? {
            val size = PosXY(rec.width, rec.height)
            val neighbors: NeighborsWithLongWeight<Pair<Dir, PosXY>> = { (fromDir, curPos) ->
                val type = rec[curPos]
                if (curPos !in rec || type == null) emptyList()
                else {
                    val table = costs(type)
                    Dirs.Axis.mapNotNull { dir ->
                        table[setOf(fromDir, dir)]?.let { dist ->
                            (dir.flip to curPos + dir) to (dist + 1L)
                        }
                    }
                }
            }
            val goal = exit.flip to (door(exit, size) + exit)
            return dijkstraLong(entry to door(entry, size), neighbors) { it == goal }
                .distanceTo(goal)
                ?.minus(1L)
        }

        return Dirs.Axis.unorderedPairs().mapNotNull { (a, b) ->
            shorter(cross(a, b), cross(b, a))?.let { setOf(a, b) to it }
        }.toMap()
    }
}

@Fmt("{rooms:'\n\n\n'}")
data class Input(val rooms: List<Room>) {
    private val byName: Map<Char, Room> = rooms.associateBy { it.name }

    fun westEast(expansions: Int): Long? {
        val mundane = byName.mapValues { (_, room) -> room.exitDistances() }
        val expanded = (1..expansions + 1).fold(mundane) { tables, _ ->
            byName.mapValues { (_, room) -> room.exits { tables.getValue(it) } }
        }
        return expanded.getValue('T')[setOf(Dirs.W, Dirs.E)]
    }
}

object Day12 : DayOf2026<Input>(12, "Unfathomable Workshop") {

    private const val expansions = 8

    override val expected = ExpectedResult(999_931_864_271_214L)

    override val tests = listOf(
        Test(
            "Sample",
            """
            Room "T":

            92tt9
            2929t
            TTt2T
            ttt29
            99t9t

            ##.##
            ##..#
            ..#..
            #...#
            ##.##


            Room "t":

            t9tt9
            9t2tt
            t9t9t
            tt22t
            9tt29

            ##.##
            ##..#
            ..#..
            #..##
            ##.##


            Room "9":

            92229
            ttt9t
            t2ttt
            t9t29
            9tt9t

            ##.##
            ###.#
            ..#..
            #.###
            ##.##


            Room "2":

            92299
            222t2
            222t2
            9t222
            29229

            ##.##
            #..##
            ..#..
            ##..#
            ##.##
            """.trimIndent(),
            19_472_200L,
        ),
    )

    override fun part1(input: Input): Any = input.westEast(expansions)!!

    override fun part2(input: Input): Any? = null
}

fun main() { DayRunner.runAndPrint(Day12) }

//Year 2026 Day 12 : Unfathomable Workshop
//=== TEST: Sample ===
// [V] Part 1: 19472200
// [?] Part 2: unsolved
//=== Running on Real Data ===
//Year 2026 Day 12 : Unfathomable Workshop
//     Load  : [    8ms |     901KB ]
//     Parse : [    4ms |     438KB ]
// [V] Part 1: [  470ms |   41.10MB ] -> 999931864271214
// [?] Part 2: [    0ms |       0KB ] -> unsolved
