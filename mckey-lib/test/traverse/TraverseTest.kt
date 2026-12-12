package traverse

import common.Neighbors
import common.NeighborsWithLongWeight
import common.NeighborsWithWeight
import pos.PosXY
import pos.Dirs
import kotlin.test.*
import org.junit.jupiter.api.Test

class TraverseTest {

    /** Small open 3x3 grid graph (4-way, all cells free). */
    private val cells = (0..2).flatMap { y -> (0..2).map { x -> PosXY(x, y) } }.toSet()

    private val n4: Neighbors<PosXY> = { p ->
        Dirs.Axis.map { p + it }.filter { it in cells }
    }

    // ==================== BFS ====================

    @Test
    fun `bfs finds shortest path length`() {
        val start = PosXY(0, 0)
        val end = PosXY(2, 2)
        val r = bfs(start, n4, isGoal = { it == end })
        assertTrue(r.found)
        assertEquals(end, r.goal)
        assertEquals(4, r.distanceTo(end))
    }

    @Test
    fun `bfs pathTo reconstructs path`() {
        val start = PosXY(0, 0)
        val end = PosXY(2, 0)
        val r = bfs(start, n4, isGoal = { it == end })
        val path = r.pathTo()!!
        assertEquals(start, path.first())
        assertEquals(end, path.last())
        assertEquals(3, path.size)
        assertEquals(2, r.distanceTo(end))
    }

    @Test
    fun `bfs flood fill without goal`() {
        val r = bfs(PosXY(1, 1), n4)
        assertFalse(r.found)
        assertEquals(9, r.dist.size)
    }

    @Test
    fun `bfsMulti multi-source distances`() {
        val starts = listOf(PosXY(0, 0), PosXY(2, 2))
        val r = bfsMulti(starts, n4)
        assertEquals(0, r.distanceTo(PosXY(0, 0)))
        assertEquals(0, r.distanceTo(PosXY(2, 2)))
        assertEquals(2, r.distanceTo(PosXY(1, 1)))
    }

    @Test
    fun `bfs unreachable goal`() {
        val blocked: Neighbors<PosXY> = { emptyList() }
        val r = bfs(PosXY(0, 0), blocked, isGoal = { it == PosXY(1, 0) })
        assertFalse(r.found)
        assertNull(r.pathTo(PosXY(1, 0)))
        assertEquals(1, r.dist.size)
    }

    // ==================== Dijkstra / A* ====================

    @Test
    fun `dijkstra uniform weights matches bfs`() {
        val w: NeighborsWithWeight<PosXY> = { p -> n4(p).map { it to 1 } }
        val end = PosXY(2, 2)
        val r = dijkstra(PosXY(0, 0), w, isGoal = { it == end })
        assertEquals(4, r.distanceTo(end))
        assertEquals(5, r.pathTo()!!.size)
    }

    @Test
    fun `dijkstra prefers cheaper edge`() {
        // 0 --1-- 1 --100-- 2
        //  \------1------/
        val edges = mapOf(
            "A" to listOf("B" to 1, "C" to 1),
            "B" to listOf("C" to 100),
            "C" to emptyList()
        )
        val n: NeighborsWithWeight<String> = { edges.getValue(it) }
        val r = dijkstra("A", n, isGoal = { it == "C" })
        assertEquals(1, r.distanceTo("C"))
        assertEquals(listOf("A", "C"), r.pathTo())
    }

    @Test
    fun `astar finds goal with manhattan`() {
        val end = PosXY(2, 2)
        val w: NeighborsWithWeight<PosXY> = { p -> n4(p).map { it to 1 } }
        val r = astar(
            PosXY(0, 0),
            w,
            h = { it.manhattanDistance(end) },
            isGoal = { it == end }
        )
        assertTrue(r.found)
        assertEquals(4, r.distanceTo(end))
    }

    @Test
    fun `dijkstraLong keeps costs past Int range`() {
        val big = Int.MAX_VALUE.toLong() + 10L
        val n: NeighborsWithLongWeight<String> = {
            when (it) {
                "A" -> listOf("B" to big)
                else -> emptyList()
            }
        }
        val r = dijkstraLong("A", n) { it == "B" }
        assertEquals(big, r.distanceTo("B"))
        assertNull(r.distanceTo("C"))
    }

    @Test
    fun `dijkstra rejects negative weight`() {
        val n: NeighborsWithWeight<String> = { listOf("B" to -1) }
        assertFailsWith<IllegalArgumentException> {
            dijkstra("A", n)
        }
    }

    // ==================== Components ====================

    @Test
    fun `components splits disconnected nodes`() {
        // two pairs: (0,0)-(1,0) and (0,2)-(1,2)
        val nodes = listOf(
            PosXY(0, 0), PosXY(1, 0),
            PosXY(0, 2), PosXY(1, 2)
        )
        val n: Neighbors<PosXY> = { p ->
            Dirs.Axis.map { p + it }.filter { it in nodes }
        }
        val comps = components(nodes, n)
        assertEquals(2, comps.size)
        assertTrue(comps.any { it == setOf(PosXY(0, 0), PosXY(1, 0)) })
        assertTrue(comps.any { it == setOf(PosXY(0, 2), PosXY(1, 2)) })
    }

    @Test
    fun `components single cell each when no edges`() {
        val nodes = listOf(PosXY(0, 0), PosXY(5, 5))
        val comps = components(nodes) { emptyList() }
        assertEquals(2, comps.size)
        assertTrue(comps.all { it.size == 1 })
    }

    // ==================== PathResult ====================

    @Test
    fun `pathTo default uses goal`() {
        val r = PathResult(
            goal = "C",
            dist = mapOf("A" to 0, "B" to 1, "C" to 2),
            prev = mapOf("B" to "A", "C" to "B")
        )
        assertEquals(listOf("A", "B", "C"), r.pathTo())
        assertEquals(2, r.distanceTo("C"))
        assertEquals(
            listOf("A" to 0, "B" to 1, "C" to 2),
            r.pathWithCosts()
        )
    }

    @Test
    fun `bfs goal with distance`() {
        val r = bfs(PosXY(0, 0), n4) { _, d -> d >= 2 }
        assertTrue(r.found)
        assertEquals(2, r.distanceTo(r.goal!!))
    }

    // ==================== Shortest path count ====================

    @Test
    fun `countShortestPaths on grid`() {
        // 2x2 square: two shortest paths of length 2 from (0,0) to (1,1)
        val cells2 = setOf(PosXY(0, 0), PosXY(1, 0), PosXY(0, 1), PosXY(1, 1))
        val n: Neighbors<PosXY> = { p -> Dirs.Axis.map { p + it }.filter { it in cells2 } }
        assertEquals(2L, countShortestPaths(PosXY(0, 0), PosXY(1, 1), n))
        assertEquals(1L, countShortestPaths(PosXY(0, 0), PosXY(0, 0), n))
        assertEquals(0L, countShortestPaths(PosXY(0, 0), PosXY(5, 5), n))
    }

    @Test
    fun `allShortestPaths matches count`() {
        val cells2 = setOf(PosXY(0, 0), PosXY(1, 0), PosXY(0, 1), PosXY(1, 1))
        val n: Neighbors<PosXY> = { p -> Dirs.Axis.map { p + it }.filter { it in cells2 } }
        val paths = allShortestPaths(PosXY(0, 0), PosXY(1, 1), n)
        assertEquals(2, paths.size)
        assertTrue(paths.all { it.size == 3 })
        assertTrue(paths.all { it.first() == PosXY(0, 0) && it.last() == PosXY(1, 1) })
    }

    // ==================== DFS / simple paths ====================

    @Test
    fun `findAllSimplePaths diamond`() {
        // A -> B, A -> C, B -> D, C -> D
        val edges = mapOf(
            "A" to listOf("B", "C"),
            "B" to listOf("D"),
            "C" to listOf("D"),
            "D" to emptyList()
        )
        val n: Neighbors<String> = { edges.getValue(it) }
        val paths = findAllSimplePathsTo("A", "D", n)
        assertEquals(2, paths.size)
        assertTrue(listOf("A", "B", "D") in paths)
        assertTrue(listOf("A", "C", "D") in paths)
    }

    @Test
    fun `findAllSimplePaths maxDepth`() {
        val edges = mapOf(
            "A" to listOf("B"),
            "B" to listOf("C"),
            "C" to emptyList()
        )
        val n: Neighbors<String> = { edges.getValue(it) }
        assertEquals(1, findAllSimplePathsTo("A", "C", n, maxDepth = 2).size)
        assertTrue(findAllSimplePathsTo("A", "C", n, maxDepth = 1).isEmpty())
    }

    // ==================== Topo sort ====================

    @Test
    fun `topologicalSort linear`() {
        val edges = listOf("A" to "B", "B" to "C")
        val order = topologicalSortFromEdges(edges)!!
        assertEquals(listOf("A", "B", "C"), order)
    }

    @Test
    fun `topologicalSort detects cycle`() {
        assertNull(topologicalSortFromEdges(listOf("A" to "B", "B" to "A")))
    }

    @Test
    fun `topologicalSort diamond order constraints`() {
        // A before B and C; B and C before D
        val succ: Neighbors<String> = {
            when (it) {
                "A" -> listOf("B", "C")
                "B", "C" -> listOf("D")
                else -> emptyList()
            }
        }
        val order = topologicalSort(listOf("A", "B", "C", "D"), succ)!!
        assertTrue(order.indexOf("A") < order.indexOf("B"))
        assertTrue(order.indexOf("A") < order.indexOf("C"))
        assertTrue(order.indexOf("B") < order.indexOf("D"))
        assertTrue(order.indexOf("C") < order.indexOf("D"))
    }
}
