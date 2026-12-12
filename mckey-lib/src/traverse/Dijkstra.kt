package traverse

import common.NeighborsWithLongWeight
import common.NeighborsWithWeight
import java.util.PriorityQueue

/**
 * Dijkstra shortest path (non-negative edge weights).
 * Stops early when [isGoal] matches; otherwise explores all reachable nodes.
 */
fun <A> dijkstra(
    start: A,
    neighbors: NeighborsWithWeight<A>,
    isGoal: (A) -> Boolean = { false },
): PathResult<A> =
    dijkstra(start, neighbors) { a, _ -> isGoal(a) }

fun <A> dijkstra(
    start: A,
    neighbors: NeighborsWithWeight<A>,
    isGoal: (A, Int) -> Boolean,
): PathResult<A> {
    val dist = HashMap<A, Int>()
    val prev = HashMap<A, A>()
    data class Node(val a: A, val d: Int)
    val pq = PriorityQueue(compareBy(Node::d))
    dist[start] = 0
    pq.add(Node(start, 0))
    while (pq.isNotEmpty()) {
        val (u, du) = pq.poll()
        if (du != dist[u]) continue // stale heap entry
        if (isGoal(u, du)) return PathResult(u, dist, prev)
        for ((v, w) in neighbors(u)) {
            require(w >= 0) { "Dijkstra requires non-negative weights, got $w" }
            val nd = du + w
            if (nd < (dist[v] ?: Int.MAX_VALUE)) {
                dist[v] = nd
                prev[v] = u
                pq.add(Node(v, nd))
            }
        }
    }
    return PathResult(null, dist, prev)
}

/**
 * Dijkstra with [Long] costs. Same search as [dijkstra], for totals past [Int.MAX_VALUE].
 * Only distances are kept — there is no path reconstruction.
 */
fun <A> dijkstraLong(
    start: A,
    neighbors: NeighborsWithLongWeight<A>,
    isGoal: (A) -> Boolean = { false },
): LongPathResult<A> {
    val dist = HashMap<A, Long>()
    data class Node(val a: A, val d: Long)
    val pq = PriorityQueue(compareBy(Node::d))
    dist[start] = 0L
    pq.add(Node(start, 0L))
    while (pq.isNotEmpty()) {
        val (u, du) = pq.poll()
        if (du != dist[u]) continue
        if (isGoal(u)) return LongPathResult(u, dist)
        for ((v, w) in neighbors(u)) {
            require(w >= 0L) { "Dijkstra requires non-negative weights, got $w" }
            val nd = du + w
            if (nd < (dist[v] ?: Long.MAX_VALUE)) {
                dist[v] = nd
                pq.add(Node(v, nd))
            }
        }
    }
    return LongPathResult(null, dist)
}

/**
 * A* search: Dijkstra with admissible heuristic [h].
 * [h] must never overestimate remaining cost to goal.
 */
fun <A> astar(
    start: A,
    neighbors: NeighborsWithWeight<A>,
    h: (A) -> Int,
    isGoal: (A) -> Boolean,
): PathResult<A> {
    val dist = HashMap<A, Int>()
    val prev = HashMap<A, A>()
    data class Node(val a: A, val g: Int, val f: Int)
    val pq = PriorityQueue(compareBy(Node::f))
    dist[start] = 0
    pq.add(Node(start, 0, h(start)))
    while (pq.isNotEmpty()) {
        val (u, gu, _) = pq.poll()
        if (gu != dist[u]) continue
        if (isGoal(u)) return PathResult(u, dist, prev)
        for ((v, w) in neighbors(u)) {
            require(w >= 0) { "A* requires non-negative weights, got $w" }
            val ng = gu + w
            if (ng < (dist[v] ?: Int.MAX_VALUE)) {
                dist[v] = ng
                prev[v] = u
                pq.add(Node(v, ng, ng + h(v)))
            }
        }
    }
    return PathResult(null, dist, prev)
}

// ---------------------------------------------------------------------------
// Planned (not implemented yet)
// ---------------------------------------------------------------------------

/**
 * Bellman–Ford (handles negative weights; detects negative cycles).
 *
 * // fun <A> bellmanFord(
 * //     start: A,
 * //     nodes: Iterable<A>,
 * //     edges: (A) -> List<Pair<A, Int>>,
 * // ): PathResult<A>
 */
class BellmanFord {
    // placeholder for future implementation
}

/**
 * Floyd–Warshall all-pairs shortest paths (dense graphs / small node sets).
 *
 * // fun <A> floydWarshall(
 * //     nodes: List<A>,
 * //     weight: (A, A) -> Int?,  // null = no edge
 * // ): Map<Pair<A, A>, Int>
 */
class FloydWarshall {
    // placeholder for future implementation
}
