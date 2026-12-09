package year2026.day09

import grid.asBoard
import pos.Dir
import pos.Dirs
import pos.GridDir
import pos.PosXY
import pos.directionTo
import puzzle.core.ExpectedResult
import puzzle.core.Test
import puzzle.runner.DayRunner
import traverse.components
import year2026.DayOf2026

private val shapes: Map<Char, Set<Dir>> =
        mapOf(
                        '|' to "UD",
                        '-' to "LR",
                        'F' to "DR",
                        '7' to "DL",
                        'L' to "UR",
                        'J' to "UL",
                )
                .mapValues { (_, letters) -> letters.map { GridDir.of(it) }.toSet() }

private val shapeOf: Map<Set<Dir>, Char> = shapes.entries.associate { (tile, dirs) -> dirs to tile }

private val baseTime = mapOf('|' to 2, '-' to 3, 'F' to 5, '7' to 7, 'L' to 11, 'J' to 13)

/** Undirected edge between two open cells, ordered so the pair is unique. */
private data class Edge(val a: PosXY, val b: PosXY) {
    fun other(p: PosXY): PosXY = if (p == a) b else a

    companion object {
        fun of(p: PosXY, q: PosXY): Edge =
                if (p.x < q.x || (p.x == q.x && p.y <= q.y)) Edge(p, q) else Edge(q, p)
    }
}

/**
 * Pipes on open cells (anything except `#`). A finished pipe touches exactly two neighbors. Known
 * glyphs fix their edges; the rest are filled by that rule. Part 2 also forbids closing a loop
 * while another pipe segment is still separate.
 */
class Parlor(raw: String) {
    private val tiles: Set<PosXY>
    private val edgesAt: Map<PosXY, List<Edge>>
    private val startOn: Set<Edge>
    private val startOff: Set<Edge>

    init {
        val grid = raw.asBoard()
        tiles = grid.sequence().mapNotNull { (p, tile) -> if (tile != '#') p else null }.toSet()
        edgesAt =
                tiles.associateWith { p ->
                    Dirs.Axis.mapNotNull { d ->
                        val q = p + d
                        if (q in tiles) Edge.of(p, q) else null
                    }
                }
        val on = HashSet<Edge>()
        val off = HashSet<Edge>()
        for ((p, tile) in grid.sequence()) {
            val dirs = shapes[tile] ?: continue
            val linked =
                    dirs
                            .mapNotNull { d ->
                                val q = p + d
                                if (q in tiles) Edge.of(p, q) else null
                            }
                            .toSet()
            on += linked
            for (edge in edgesAt.getValue(p)) if (edge !in linked) off += edge
        }
        startOn = on
        startOff = off
    }

    fun printTime(singleLoop: Boolean): Long {
        val on = HashSet(startOn)
        val off = HashSet(startOff)
        repair(on, off, singleLoop, ArrayDeque(tiles))
        var sum = 0L
        for (p in tiles) {
            val dirs = ArrayList<Dir>(2)
            for (edge in edgesAt.getValue(p)) {
                if (edge in on) dirs += p.directionTo(edge.other(p))
            }
            if (dirs.size != 2) continue
            val tile = shapeOf.getValue(dirs.toSet())
            sum += baseTime.getValue(tile).toLong() * (1L + p.y + 1000L * p.x)
        }
        return sum
    }

    private fun settle(on: MutableSet<Edge>, off: MutableSet<Edge>, todo: ArrayDeque<PosXY>) {
        while (todo.isNotEmpty()) {
            val p = todo.removeFirst()
            var connected = 0
            val open = ArrayList<Edge>(4)
            for (edge in edgesAt.getValue(p)) {
                when {
                    edge in on -> connected++
                    edge !in off -> open += edge
                }
            }
            if (open.isEmpty()) continue
            val enable = connected != 2 && connected + open.size <= 2
            val disable = connected == 2
            if (!enable && !disable) continue
            for (edge in open) {
                if (enable) on += edge else off += edge
                todo.addFirst(edge.other(p))
            }
        }
    }

    /** Undecided edges that would close one segment while another segment still exists. */
    private fun earlyLoopEdges(on: Set<Edge>, off: Set<Edge>): Set<Edge> {
        val parts =
                components(tiles) { p ->
                    edgesAt.getValue(p).mapNotNull { edge ->
                        if (edge in on) edge.other(p) else null
                    }
                }
        if (parts.size <= 1) return emptySet()
        val segment = HashMap<PosXY, Int>(tiles.size)
        parts.forEachIndexed { id, part -> for (p in part) segment[p] = id }
        val closing = HashSet<Edge>()
        for (p in tiles) {
            for (edge in edgesAt.getValue(p)) {
                if (edge in on || edge in off) continue
                if (segment[edge.a] == segment[edge.b]) closing += edge
            }
        }
        return closing
    }

    private fun repair(
            on: MutableSet<Edge>,
            off: MutableSet<Edge>,
            singleLoop: Boolean,
            todo: ArrayDeque<PosXY>,
    ) {
        while (true) {
            settle(on, off, todo)
            if (!singleLoop) return
            val closing = earlyLoopEdges(on, off)
            if (closing.isEmpty()) return
            todo.clear()
            for (edge in closing) {
                off += edge
                todo.add(edge.a)
                todo.add(edge.b)
            }
        }
    }
}

object Day09 : DayOf2026<Parlor>(9, "Peaceful Parlor") {

    override val expected = ExpectedResult(7968858132L, 8735546897L)

    override val tests =
            listOf(
                    Test(
                            "Test1",
                            """
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..
            """.trimIndent(),
                            290521,
                            662985,
                    ),
                    Test(
                            "Test2",
                            """
            ..........
            .|.F..|...
            ..|....-..
            ...L.F-..J
            L...#...-.
            .....-...|
            ..7#L..|..
            |.........
            ..||..-.-.
            ..........
            """.trimIndent(),
                            1853455,
                            2663193,
                    ),
            )

    override fun parse(raw: String) = Parlor(raw)

    override fun part1(input: Parlor): Any = input.printTime(singleLoop = false)

    override fun part2(input: Parlor): Any = input.printTime(singleLoop = true)
}

fun main() {
    DayRunner.runAndPrint(Day09)
}

// Year 2026 Day 09 : Peaceful Parlor
// === TEST: Test1 ===
//  [V] Part 1: 290521
//  [V] Part 2: 662985
// === TEST: Test2 ===
//  [V] Part 1: 1853455
//  [V] Part 2: 2663193
// === Running on Real Data ===
// Year 2026 Day 09 : Peaceful Parlor
//      Load  : [    8ms |     901KB ]
//      Parse : [   62ms |   11.98MB ]
//  [V] Part 1: [   58ms |    1.91MB ] -> 7968858132
//  [V] Part 2: [  222ms |   33.15MB ] -> 8735546897
