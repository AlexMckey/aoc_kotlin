package exts

fun <T> Iterable<T>.headAndTail(): Pair<T, List<T>> =
    first() to drop(1)

val <T> Iterable<T>.tail: List<T>
    get() = drop(1)

val <T> Iterable<T>.head: T
    get() = first()

val <T> Iterable<T>.first: T
    get() = first()

val <T> Iterable<T>.second: T
    get() = drop(1).first()

/** Exactly two elements → [Pair]. */
val <T> Iterable<T>.pair: Pair<T, T>
    get() {
        require(count() == 2) { "Iterable must have exactly 2 elements" }
        return first to second
    }

/** Each inner iterable must have exactly 2 elements. */
fun <T> Iterable<Iterable<T>>.pairs(): Iterable<Pair<T, T>> =
    map { it.pair }

val <T> List<T>.middle: T
    get() = this[(size - 1) / 2]

/**
 * Adjacent pairs: `(a0,a1), (a1,a2), …`. Empty / single-element → empty.
 * Not [pairs] (row→Pair) and not [chunkedPairs] (non-overlapping).
 */
fun <T> Iterable<T>.slidingPairs(): List<Pair<T, T>> {
    val it = iterator()
    if (!it.hasNext()) return emptyList()
    var prev = it.next()
    if (!it.hasNext()) return emptyList()
    val out = ArrayList<Pair<T, T>>()
    while (it.hasNext()) {
        val cur = it.next()
        out.add(prev to cur)
        prev = cur
    }
    return out
}

/**
 * Each element with previous: `(null, a0), (a0, a1), (a1, a2), …`.
 */
fun <T> Iterable<T>.zipWithPrev(): List<Pair<T?, T>> {
    val out = ArrayList<Pair<T?, T>>()
    var prev: T? = null
    for (cur in this) {
        out.add(prev to cur)
        prev = cur
    }
    return out
}

/**
 * Non-overlapping pairs from a flat list: `[a,b,c,d]` → `(a,b), (c,d)`.
 * Requires even size. Distinct from [pairs] (iterable-of-rows) and [slidingPairs].
 */
fun <T> List<T>.chunkedPairs(): List<Pair<T, T>> {
    require(size % 2 == 0) { "chunkedPairs requires even size, got $size" }
    return List(size / 2) { i -> this[i * 2] to this[i * 2 + 1] }
}

/**
 * Split into runs where each consecutive pair satisfies [pred].
 * A new group starts when [pred] fails for `(last, current)`.
 *
 * Example: `listOf(1,2,3,10,11).groupWhen { a, b -> b == a + 1 }`
 * → `[[1,2,3],[10,11]]`
 */
fun <T> List<T>.groupWhen(pred: (T, T) -> Boolean): List<List<T>> {
    if (isEmpty()) return emptyList()
    val groups = ArrayList<List<T>>()
    var cur = ArrayList<T>()
    cur.add(this[0])
    for (i in 1 until size) {
        val a = this[i]
        if (pred(cur.last(), a)) {
            cur.add(a)
        } else {
            groups.add(cur)
            cur = ArrayList()
            cur.add(a)
        }
    }
    groups.add(cur)
    return groups
}
