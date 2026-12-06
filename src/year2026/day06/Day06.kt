package year2026.day06

import aocparse.Fmt
import aocparse.parse
import exts.toMultimap
import pos.PosXY
import puzzle.core.ExpectedResult
import puzzle.core.Test
import puzzle.runner.DayRunner
import traverse.bfs
import traverse.bfsMulti
import year2026.DayOf2026

typealias LightID = Int

val realAnchors = mapOf(1 to PosXY(47, 30), 2 to PosXY(29, 59), 3 to PosXY(56, 35))
const val realTarget = 2026

@Fmt("{from}-{to:comma}")
data class Wires(val from: LightID, val to: Set<LightID>) {
    val connections: List<Pair<LightID, LightID>> =
        to.flatMap { listOf(from to it, it to from) }
}

data class Task(val wires: List<Wires>, val anchors: Map<LightID, PosXY>, val target: LightID)

object Day06 : DayOf2026<Task>(6, "Obscured Airfield") {

    override val expected = ExpectedResult(1079, "31,40")

    override val tests = listOf(
        Test("Test1",
            "7-8\n6-9,8\n1-4,6\n5-7,6,2\n9-2,4\n3-1\n8-3\n\n1 11,20\n2 10,22\n3 12,20\n7",
            6, "12,22"),
    )

    private data class Graph(
        val near: (LightID) -> List<LightID>,
        val corners: Collection<LightID>,
    )
    private fun graph(input: List<Wires>): Graph {
        val adj = input.flatMap { it.connections }.toMultimap()
        return Graph(
            near = { adj[it].orEmpty() },
            corners = adj.filterValues { it.size == 2 }.keys,
        )
    }

    override fun parse(raw: String): Task {
        val parts = raw.split("\n\n", limit = 2)
        val wires = parts[0].parse<List<Wires>>()
        val tail = parts.getOrNull(1) ?: return Task(wires, realAnchors, realTarget)
        val lines = tail.lines()
        val anchors = lines.dropLast(1).associate { line ->
            val (id, xy) = line.split(" ")
            id.toInt() to PosXY.of(xy)
        }
        return Task(wires, anchors, lines.last().toInt())
    }

    override fun part1(input: Task): Any? {
        val g = graph(input.wires)
        return bfsMulti(g.corners, g.near).dist.maxBy { it.value }.key
    }

    private fun locate(input: List<Wires>, anchors: Map<LightID, PosXY>, target: LightID): String? {
        val g = graph(input)
        val c1 = g.corners.first()
        val dist1 = bfs(c1, g.near).dist
        val c2 = (g.corners - c1).minBy { dist1.getValue(it) }
        val dist2 = bfs(c2, g.near).dist
        val side = dist2.maxOf { it.value } / 2
        val grid = dist1.mapValues { (id, d) ->
            val x = (d - dist2.getValue(id) + side) / 2
            PosXY(x, d - x)
        }
        val pivot = anchors.keys.first()
        val origin = anchors.getValue(pivot)
        val local = grid.getValue(pivot)
        val checks = anchors.filterKeys { it != pivot }
        val transform = PosXY.allTransformations.firstOrNull { t ->
            checks.all { (id, pos) -> origin + t(grid.getValue(id) - local) == pos }
        } ?: return null
        val p = origin + transform(grid.getValue(target) - local)
        return "${p.x},${p.y}"
    }

    override fun part2(input: Task): Any? =
        locate(input.wires, input.anchors, input.target)

}

fun main() { DayRunner.runAndPrint(Day06) }

//Year 2026 Day 06 : Obscured Airfield
//=== TEST: Test1 ===
// [V] Part 1: 6
// [V] Part 2: 12,22
//=== Running on Real Data ===
//Year 2026 Day 06 : Obscured Airfield
//     Load  : [    8ms |     901KB ]
//     Parse : [   31ms |    2.85MB ]
// [V] Part 1: [    5ms |     851KB ] -> 1079
// [V] Part 2: [    6ms |    1.08MB ] -> 31,40
