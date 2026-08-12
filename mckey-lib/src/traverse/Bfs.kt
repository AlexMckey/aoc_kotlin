package traverse

import common.Neighbors
import java.util.ArrayDeque

/**
 * Breadth-first search (unweighted shortest path / flood fill).
 *
 * If [isGoal] is never true, explores the full reachable component from [start]
 * and returns [PathResult] with `goal == null`.
 */
fun <A> bfs(
    start: A,
    neighbors: Neighbors<A>,
    isGoal: (A) -> Boolean = { false },
): PathResult<A> =
    bfsMulti(listOf(start), neighbors) { a, _ -> isGoal(a) }

/**
 * BFS with access to distance in the goal test (e.g. stop when `d >= k`).
 */
fun <A> bfs(
    start: A,
    neighbors: Neighbors<A>,
    isGoal: (A, Int) -> Boolean,
): PathResult<A> =
    bfsMulti(listOf(start), neighbors, isGoal)

/**
 * Multi-source BFS: all [starts] begin at distance 0.
 * Useful for "distance to nearest X" maps.
 */
fun <A> bfsMulti(
    starts: Iterable<A>,
    neighbors: Neighbors<A>,
    isGoal: (A) -> Boolean = { false },
): PathResult<A> =
    bfsMulti(starts, neighbors) { a, _ -> isGoal(a) }

/**
 * Multi-source BFS with `(node, distance)` goal predicate.
 */
fun <A> bfsMulti(
    starts: Iterable<A>,
    neighbors: Neighbors<A>,
    isGoal: (A, Int) -> Boolean,
): PathResult<A> {
    val dist = LinkedHashMap<A, Int>()
    val prev = LinkedHashMap<A, A>()
    val q = ArrayDeque<A>()
    for (s in starts) {
        if (s in dist) continue
        dist[s] = 0
        q.addLast(s)
    }
    while (q.isNotEmpty()) {
        val u = q.removeFirst()
        val du = dist.getValue(u)
        if (isGoal(u, du)) return PathResult(u, dist, prev)
        for (v in neighbors(u)) {
            if (v in dist) continue
            dist[v] = du + 1
            prev[v] = u
            q.addLast(v)
        }
    }
    return PathResult(null, dist, prev)
}

/**
 * Number of distinct **shortest** unweighted paths from [start] to [goal].
 * Uses BFS; O(V+E). Returns 0 if unreachable.
 */
fun <A> countShortestPaths(
    start: A,
    goal: A,
    neighbors: Neighbors<A>,
): Long {
    if (start == goal) return 1L
    val dist = HashMap<A, Int>()
    val ways = HashMap<A, Long>()
    val q = ArrayDeque<A>()
    dist[start] = 0
    ways[start] = 1L
    q.addLast(start)
    while (q.isNotEmpty()) {
        val u = q.removeFirst()
        val du = dist.getValue(u)
        if (du >= (dist[goal] ?: Int.MAX_VALUE)) continue
        val wu = ways.getValue(u)
        for (v in neighbors(u)) {
            val cand = du + 1
            val dv = dist[v]
            when {
                dv == null -> {
                    dist[v] = cand
                    ways[v] = wu
                    q.addLast(v)
                }
                dv == cand -> {
                    ways[v] = Math.addExact(ways.getValue(v), wu)
                }
            }
        }
    }
    return ways[goal] ?: 0L
}

/**
 * All **shortest** unweighted paths from [start] to [goal] (may be exponential).
 * Prefer [countShortestPaths] when only the count is needed.
 */
fun <A> allShortestPaths(
    start: A,
    goal: A,
    neighbors: Neighbors<A>,
): List<List<A>> {
    if (start == goal) return listOf(listOf(start))
    val dist = HashMap<A, Int>()
    val parents = HashMap<A, MutableList<A>>()
    val q = ArrayDeque<A>()
    dist[start] = 0
    q.addLast(start)
    while (q.isNotEmpty()) {
        val u = q.removeFirst()
        val du = dist.getValue(u)
        val goalD = dist[goal]
        if (goalD != null && du >= goalD) continue
        for (v in neighbors(u)) {
            val cand = du + 1
            val dv = dist[v]
            when {
                dv == null -> {
                    dist[v] = cand
                    parents.getOrPut(v) { ArrayList() }.add(u)
                    q.addLast(v)
                }
                dv == cand -> {
                    parents.getOrPut(v) { ArrayList() }.add(u)
                }
            }
        }
    }
    if (goal !in dist) return emptyList()

    val result = ArrayList<List<A>>()
    val path = ArrayList<A>()
    fun build(node: A) {
        path.add(node)
        if (node == start) {
            result.add(path.asReversed().toList())
        } else {
            for (p in parents[node].orEmpty()) build(p)
        }
        path.removeAt(path.lastIndex)
    }
    build(goal)
    return result
}

// ---------------------------------------------------------------------------
// Planned (not implemented yet)
// ---------------------------------------------------------------------------

/**
 * 0-1 BFS (edges of weight 0 or 1) via deque.
 *
 * // fun <A> bfs01(start, neighbors: NeighborsWithWeight, isGoal): PathResult
 */
class Bfs01

/**
 * Bidirectional BFS from start and goal.
 *
 * // fun <A> bfsBidirectional(start, goal, neighbors): PathResult
 */
class BfsBidirectional
