package traverse

import common.Neighbors
import java.util.ArrayDeque

/**
 * Topological order of a directed graph.
 *
 * [successors](u) = nodes v with edge u → v (**u before v** in a valid order).
 * Returns `null` if a cycle is detected.
 *
 * Kahn's algorithm O(V+E).
 */
fun <A> topologicalSort(
    nodes: Iterable<A>,
    successors: Neighbors<A>,
): List<A>? {
    val all = LinkedHashSet<A>()
    for (n in nodes) all.add(n)
    val succ = HashMap<A, List<A>>()
    for (u in all.toList()) {
        val vs = successors(u)
        succ[u] = vs
        for (v in vs) all.add(v)
    }
    for (u in all) if (u !in succ) succ[u] = successors(u)

    val indeg = HashMap<A, Int>()
    for (u in all) indeg[u] = 0
    for (u in all) {
        for (v in succ.getValue(u)) {
            indeg[v] = indeg.getValue(v) + 1
        }
    }

    val q = ArrayDeque<A>()
    for (u in all) if (indeg.getValue(u) == 0) q.addLast(u)

    val order = ArrayList<A>(all.size)
    while (q.isNotEmpty()) {
        val u = q.removeFirst()
        order.add(u)
        for (v in succ.getValue(u)) {
            val d = indeg.getValue(v) - 1
            indeg[v] = d
            if (d == 0) q.addLast(v)
        }
    }
    return if (order.size == all.size) order else null
}

/**
 * Topological sort from directed edges `(from, to)` meaning from → to (from before to).
 * Nodes are inferred from endpoints. `null` if cycle.
 */
fun <A> topologicalSortFromEdges(edges: Iterable<Pair<A, A>>): List<A>? {
    val succ = LinkedHashMap<A, MutableList<A>>()
    val nodes = LinkedHashSet<A>()
    for ((u, v) in edges) {
        nodes.add(u)
        nodes.add(v)
        succ.getOrPut(u) { ArrayList() }.add(v)
        succ.putIfAbsent(v, ArrayList())
    }
    return topologicalSort(nodes) { succ[it].orEmpty() }
}
