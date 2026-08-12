package exts

/**
 * Invert map to multimap: each value → list of keys that mapped to it.
 * Safe when values collide (unlike a plain value→key swap).
 */
fun <K, V> Map<K, V>.invert(): Map<V, List<K>> =
    entries.groupBy({ it.value }, { it.key })

/**
 * Build multimap from pairs: `listOf(1 to "a", 1 to "b", 2 to "c").toMultimap()`
 * → `{1=[a, b], 2=[c]}` (insertion order of first key sighting).
 */
fun <K, V> Iterable<Pair<K, V>>.toMultimap(): Map<K, List<V>> =
    groupBy({ it.first }, { it.second })

/** Immutable: append [value] to the list at [key]. */
fun <K, V> Map<K, List<V>>.appendTo(key: K, value: V): Map<K, List<V>> =
    this + (key to ((this[key] ?: emptyList()) + value))

fun <K, V> Map<K, List<V>>.appendTo(entry: Pair<K, V>): Map<K, List<V>> =
    appendTo(entry.first, entry.second)

/** Immutable: add [value] to the set at [key]. */
fun <K, V> Map<K, Set<V>>.addTo(key: K, value: V): Map<K, Set<V>> =
    this + (key to ((this[key] ?: emptySet()) + value))

/** Remove [value] from set at [key]; drop key if the set becomes empty. */
fun <K, V> Map<K, Set<V>>.removeFrom(key: K, value: V): Map<K, Set<V>> {
    val cur = this[key] ?: return this
    val next = cur - value
    return if (next.isEmpty()) this - key else this + (key to next)
}

/** Counter: `map[key] = (map[key] ?: 0) + delta`. */
fun <K> Map<K, Long>.plusAt(key: K, delta: Long = 1L): Map<K, Long> =
    this + (key to ((this[key] ?: 0L) + delta))

fun <K> Map<K, Int>.plusAt(key: K, delta: Int = 1): Map<K, Int> =
    this + (key to ((this[key] ?: 0) + delta))
