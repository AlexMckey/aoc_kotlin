package exts

fun <T> Iterable<T>.groupCount(): Map<T, Int> =
    groupingBy { it }.eachCount()

fun <T, B> Iterable<T>.groupMapCount(f: (T) -> B): Map<B, Int> =
    groupingBy { f(it) }.eachCount()

/**
 * `(min, max)` of [selector] in one pass. Empty → `null`.
 */
inline fun <T, R : Comparable<R>> Iterable<T>.rangeOf(selector: (T) -> R): Pair<R, R>? {
    val it = iterator()
    if (!it.hasNext()) return null
    var min = selector(it.next())
    var max = min
    while (it.hasNext()) {
        val v = selector(it.next())
        if (v < min) min = v
        if (v > max) max = v
    }
    return min to max
}

/**
 * Accumulate numeric deltas by key: each [f] returns `(key, delta)`.
 * Missing keys start at 0. Last write wins on key collision only via sum.
 */
inline fun <T, K> Iterable<T>.sumToMap(f: (T) -> Pair<K, Long>): Map<K, Long> {
    val m = LinkedHashMap<K, Long>()
    for (a in this) {
        val (k, v) = f(a)
        m[k] = (m[k] ?: 0L) + v
    }
    return m
}

/** Same as [sumToMap] for [Int] deltas. */
inline fun <T, K> Iterable<T>.sumToMapInt(f: (T) -> Pair<K, Int>): Map<K, Int> {
    val m = LinkedHashMap<K, Int>()
    for (a in this) {
        val (k, v) = f(a)
        m[k] = (m[k] ?: 0) + v
    }
    return m
}

/** Sum pair values by key: `listOf("a" to 1L, "a" to 2L).sumPairsToMap()` → `{a=3}`. */
fun <K> Iterable<Pair<K, Long>>.sumPairsToMap(): Map<K, Long> =
    sumToMap { it }

fun <K> Iterable<Pair<K, Int>>.sumPairsToMapInt(): Map<K, Int> =
    sumToMapInt { it }

fun Iterable<Int>.mul(): Long =
    this.fold(1L) { acc, cur -> acc * cur }