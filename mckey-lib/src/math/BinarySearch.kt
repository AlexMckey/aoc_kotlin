package math

/**
 * First value in inclusive `[lo, hi]` for which [pred] is true.
 *
 * Requires monotonicity: `false…false, true…true` (or never true → `null`).
 * Classic "binary search the answer" (min feasible value).
 */
fun binSearchFirst(
    lo: Long,
    hi: Long,
    pred: (Long) -> Boolean,
): Long? {
    if (lo > hi) return null
    var l = lo
    var r = hi
    var ans: Long? = null
    while (l <= r) {
        val mid = l + (r - l) / 2
        if (pred(mid)) {
            ans = mid
            r = mid - 1
        } else {
            l = mid + 1
        }
    }
    return ans
}

/**
 * Last value in inclusive `[lo, hi]` for which [pred] is true.
 *
 * Requires monotonicity: `true…true, false…false` (or never true → `null`).
 * Max value that still satisfies the predicate.
 */
fun binSearchLast(
    lo: Long,
    hi: Long,
    pred: (Long) -> Boolean,
): Long? {
    if (lo > hi) return null
    var l = lo
    var r = hi
    var ans: Long? = null
    while (l <= r) {
        val mid = l + (r - l) / 2
        if (pred(mid)) {
            ans = mid
            l = mid + 1
        } else {
            r = mid - 1
        }
    }
    return ans
}

/** [binSearchFirst] or error if none. */
fun binSearchMin(
    lo: Long,
    hi: Long,
    pred: (Long) -> Boolean,
): Long =
    binSearchFirst(lo, hi, pred)
        ?: error("No value in [$lo, $hi] satisfies predicate")

/** [binSearchLast] or error if none. */
fun binSearchMax(
    lo: Long,
    hi: Long,
    pred: (Long) -> Boolean,
): Long =
    binSearchLast(lo, hi, pred)
        ?: error("No value in [$lo, $hi] satisfies predicate")

// --- Int overloads ---

fun binSearchFirst(
    lo: Int,
    hi: Int,
    pred: (Int) -> Boolean,
): Int? =
    binSearchFirst(lo.toLong(), hi.toLong()) { pred(it.toInt()) }?.toInt()

fun binSearchLast(
    lo: Int,
    hi: Int,
    pred: (Int) -> Boolean,
): Int? =
    binSearchLast(lo.toLong(), hi.toLong()) { pred(it.toInt()) }?.toInt()

fun binSearchMin(
    lo: Int,
    hi: Int,
    pred: (Int) -> Boolean,
): Int =
    binSearchFirst(lo, hi, pred)
        ?: error("No value in [$lo, $hi] satisfies predicate")

fun binSearchMax(
    lo: Int,
    hi: Int,
    pred: (Int) -> Boolean,
): Int =
    binSearchLast(lo, hi, pred)
        ?: error("No value in [$lo, $hi] satisfies predicate")
