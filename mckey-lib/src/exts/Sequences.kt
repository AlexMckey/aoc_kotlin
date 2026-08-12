package exts

/**
 * Infinite cyclic sequence of this iterable's elements (materialized once).
 * Empty receiver → empty sequence.
 *
 * ```
 * listOf(1, 2, 3).cycle().take(5).toList() // [1, 2, 3, 1, 2]
 * ```
 */
fun <T> Iterable<T>.cycle(): Sequence<T> {
    val list = toList()
    if (list.isEmpty()) return emptySequence()
    return sequence {
        while (true) yieldAll(list)
    }
}
