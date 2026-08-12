package traverse

import common.Neighbors

/**
 * Connected components among [nodes] under undirected [neighbors]
 * (only edges that stay inside the remaining set are followed).
 *
 * Typical AoC use: garden plots / letter regions on a grid.
 */
fun <A> components(
    nodes: Iterable<A>,
    neighbors: Neighbors<A>,
): List<Set<A>> {
    val remaining = nodes.toMutableSet()
    val result = ArrayList<Set<A>>()
    while (remaining.isNotEmpty()) {
        val start = remaining.first()
        val flood = bfs(start, neighbors = { a ->
            neighbors(a).filter { it in remaining }
        })
        val comp = flood.dist.keys
        remaining.removeAll(comp)
        result += comp
    }
    return result
}

// ---------------------------------------------------------------------------
// Planned (not implemented yet)
// ---------------------------------------------------------------------------

/**
 * Disjoint-set / Union–Find for incremental merges.
 * Alternative to [components] when unions arrive as edge stream.
 *
 * // class UnionFind<A>(nodes: Iterable<A>) {
 * //     fun find(a: A): A
 * //     fun union(a: A, b: A): Boolean
 * //     fun connected(a: A, b: A): Boolean
 * //     fun components(): List<Set<A>>
 * // }
 */
class UnionFind {
    // placeholder for future implementation
}
