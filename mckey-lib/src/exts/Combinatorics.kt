package exts

/**
 * Combinatorial generators as lazy [Sequence]s.
 *
 * Naming (chosen → alternatives): see [README](README.md).
 * Duplicates in the receiver are treated as distinct by index (like Python itertools).
 */

// --- combinations C(n,k) ---

/**
 * Unordered subsets of size [k] (indices increasing).
 * Alternatives: `choose(k)`, `combos(k)`.
 */
fun <T> List<T>.combinations(k: Int): Sequence<List<T>> = sequence {
    if (k < 0 || k > size) return@sequence
    if (k == 0) {
        yield(emptyList())
        return@sequence
    }
    val n = size
    val idx = IntArray(k) { it }
    while (true) {
        yield(List(k) { i -> this@combinations[idx[i]] })
        var i = k - 1
        while (i >= 0 && idx[i] == n - k + i) i--
        if (i < 0) break
        idx[i]++
        for (j in i + 1 until k) idx[j] = idx[j - 1] + 1
    }
}

/**
 * Multisets of size [k] (combinations with repetition): non-decreasing indices.
 * Alternatives: `combinationsWithReplacement`, `multichoose`.
 */
fun <T> List<T>.combinationsWithRep(k: Int): Sequence<List<T>> = sequence {
    if (k < 0) return@sequence
    if (k == 0) {
        yield(emptyList())
        return@sequence
    }
    if (isEmpty()) return@sequence
    val n = size
    val idx = IntArray(k) { 0 }
    while (true) {
        yield(List(k) { i -> this@combinationsWithRep[idx[i]] })
        var i = k - 1
        while (i >= 0 && idx[i] == n - 1) i--
        if (i < 0) break
        val v = idx[i] + 1
        for (j in i until k) idx[j] = v
    }
}

/**
 * All unordered pairs as [Pair] (same as `combinations(2)` mapped to Pair).
 * Alternatives: `choose2()`, `combinationPairs()` — not [pairs] (that parses 2-element rows).
 */
fun <T> List<T>.unorderedPairs(): Sequence<Pair<T, T>> =
    combinations(2).map { it[0] to it[1] }

// --- permutations P(n) / P(n,k) ---

/**
 * Ordered selections without replacement.
 * [k] defaults to full list size. Alternatives: `perms`.
 */
fun <T> List<T>.permutations(k: Int = size): Sequence<List<T>> = sequence {
    if (k < 0 || k > size) return@sequence
    if (k == 0) {
        yield(emptyList())
        return@sequence
    }
    val items = this@permutations
    val used = BooleanArray(items.size)
    val path = ArrayList<T>(k)

    suspend fun SequenceScope<List<T>>.dfs() {
        if (path.size == k) {
            yield(path.toList())
            return
        }
        for (i in items.indices) {
            if (used[i]) continue
            used[i] = true
            path.add(items[i])
            dfs()
            path.removeAt(path.lastIndex)
            used[i] = false
        }
    }
    dfs()
}

// --- cartesian product ---

/**
 * A × B. Alternatives: `product`, `cross`.
 */
fun <A, B> Iterable<A>.cartesian(other: Iterable<B>): Sequence<Pair<A, B>> = sequence {
    val right = other.toList()
    for (a in this@cartesian) {
        for (b in right) yield(a to b)
    }
}

/**
 * Product of several lists (odometer order).
 * Alternatives: `product()`, top-level `cartesian(lists)`.
 */
fun <T> List<List<T>>.cartesianProduct(): Sequence<List<T>> = sequence {
    if (isEmpty()) {
        yield(emptyList())
        return@sequence
    }
    if (any { it.isEmpty() }) return@sequence
    val lists = this@cartesianProduct
    val idx = IntArray(lists.size)
    while (true) {
        yield(List(lists.size) { i -> lists[i][idx[i]] })
        var i = lists.lastIndex
        while (i >= 0) {
            idx[i]++
            if (idx[i] < lists[i].size) break
            idx[i] = 0
            i--
        }
        if (i < 0) break
    }
}

fun <T> cartesian(vararg lists: List<T>): Sequence<List<T>> =
    lists.toList().cartesianProduct()

// --- powerset ---

/**
 * All subsets (including empty), as lists in mask order.
 * Alternatives: `subsets()`, `allSubsets()`.
 * Only for `size <= 20` (bitmask).
 */
fun <T> List<T>.powerset(): Sequence<List<T>> = sequence {
    require(size <= 20) { "powerset requires size <= 20, got $size" }
    val n = size
    val total = 1 shl n
    for (mask in 0 until total) {
        yield(indices.filter { mask and (1 shl it) != 0 }.map { this@powerset[it] })
    }
}
