package traverse

/**
 * Distances from a [dijkstraLong] search. [goal] is set when the search stopped on a match.
 * [dist] holds every node dequeued before that, including [goal].
 */
data class LongPathResult<A>(
    val goal: A? = null,
    val dist: Map<A, Long>,
) {
    val found: Boolean get() = goal != null

    fun distanceTo(node: A): Long? = dist[node]
}

/**
 * Result of a graph traversal / path search over nodes of type [A].
 *
 * @param goal first node that satisfied [isGoal], or null if none / full flood
 * @param dist distance (or cost) from start to each reached node
 * @param prev predecessor map for path reconstruction (start has no entry)
 */
data class PathResult<A>(
    val goal: A? = null,
    val dist: Map<A, Int>,
    val prev: Map<A, A> = emptyMap(),
) {
    val found: Boolean get() = goal != null

    fun distanceTo(node: A): Int? = dist[node]

    /** Reconstruct path from start to [node] (default: [goal]). Null if unreachable. */
    fun pathTo(node: A? = goal): List<A>? {
        if (node == null || node !in dist) return null
        val path = ArrayList<A>()
        var cur: A? = node
        while (cur != null) {
            path.add(cur)
            cur = prev[cur]
        }
        path.reverse()
        return path
    }

    /**
     * Path nodes paired with cumulative distance/cost from start.
     * Null if [node] unreachable.
     */
    fun pathWithCosts(node: A? = goal): List<Pair<A, Int>>? {
        val path = pathTo(node) ?: return null
        return path.map { it to dist.getValue(it) }
    }
}
