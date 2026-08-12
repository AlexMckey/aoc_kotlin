package traverse

import common.Neighbors
import java.util.ArrayDeque

/**
 * Iterative DFS discovery (depth ≠ BFS distance). Early-stops on [isGoal].
 * Prefer [bfs] for shortest paths.
 */
fun <A> dfs(
    start: A,
    neighbors: Neighbors<A>,
    isGoal: (A) -> Boolean = { false },
): PathResult<A> {
    val dist = LinkedHashMap<A, Int>() // discovery depth
    val prev = LinkedHashMap<A, A>()
    val stack = ArrayDeque<A>()
    dist[start] = 0
    stack.addLast(start)
    while (stack.isNotEmpty()) {
        val u = stack.removeLast()
        val du = dist.getValue(u)
        if (isGoal(u)) return PathResult(u, dist, prev)
        for (v in neighbors(u)) {
            if (v in dist) continue
            dist[v] = du + 1
            prev[v] = u
            stack.addLast(v)
        }
    }
    return PathResult(null, dist, prev)
}

/**
 * All simple paths from [start] to nodes matching [isGoal] (no vertex reuse on a path).
 * Can be exponential — optional [maxDepth] (edge count) caps search.
 */
fun <A> findAllSimplePaths(
    start: A,
    neighbors: Neighbors<A>,
    isGoal: (A) -> Boolean,
    maxDepth: Int = Int.MAX_VALUE,
): List<List<A>> {
    require(maxDepth >= 0)
    if (isGoal(start)) return listOf(listOf(start))

    data class Frame(val node: A, val neigh: Iterator<A>)

    val result = ArrayList<List<A>>()
    val path = ArrayList<A>()
    val onPath = HashSet<A>()
    path.add(start)
    onPath.add(start)
    val stack = ArrayDeque<Frame>()
    stack.addLast(Frame(start, neighbors(start).iterator()))

    while (stack.isNotEmpty()) {
        val frame = stack.last()
        if (frame.neigh.hasNext()) {
            val next = frame.neigh.next()
            if (next in onPath) continue
            if (path.size - 1 >= maxDepth) continue
            path.add(next)
            onPath.add(next)
            if (isGoal(next)) {
                result.add(path.toList())
                onPath.remove(next)
                path.removeAt(path.lastIndex)
            } else {
                stack.addLast(Frame(next, neighbors(next).iterator()))
            }
        } else {
            stack.removeLast()
            if (stack.isNotEmpty()) {
                val done = path.removeAt(path.lastIndex)
                onPath.remove(done)
            }
        }
    }
    return result
}

fun <A> findAllSimplePathsTo(
    start: A,
    goal: A,
    neighbors: Neighbors<A>,
    maxDepth: Int = Int.MAX_VALUE,
): List<List<A>> =
    findAllSimplePaths(start, neighbors, isGoal = { it == goal }, maxDepth = maxDepth)
