package math

/**
 * Binomial coefficient C(n, k). Returns 0 if k ∉ [0, n].
 * Alternatives: `choose(n, k)`.
 */
fun binomial(n: Int, k: Int): Long {
    if (k < 0 || k > n) return 0L
    var kk = k
    if (kk > n - kk) kk = n - kk
    var result = 1L
    for (i in 1..kk) {
        result = Math.multiplyExact(result, (n - kk + i).toLong()) / i
    }
    return result
}

/** k-th triangular number `k * (k + 1) / 2`. The even factor is divided first, so the product fits whenever the result does. */
fun triangle(k: Long): Long {
    require(k >= 0L) { "Triangular number is defined for non-negative values, got $k" }
    return if ((k and 1L) == 0L) Math.multiplyExact(k shr 1, k + 1)
    else Math.multiplyExact(k, (k ushr 1) + 1L)
}

/**
 * Largest `k >= 0` such that [triangle]`(k) <= n`.
 *
 * A `Double` square root rounds the wrong way just below large triangular
 * numbers, so the index is a binary search over values whose triangular number
 * still fits in a [Long].
 */
fun triangleRoot(n: Long): Long {
    require(n >= 0L) { "Triangular root is defined for non-negative values, got $n" }
    // T(4294967295) fits in a Long; T(4294967296) does not.
    val maxK = 4294967295L
    var lo = 0L
    var hi = if (n < maxK) n else maxK
    while (lo != hi) {
        val mid = lo + (hi - lo) / 2
        if (triangle(mid + 1) <= n) lo = mid + 1 else hi = mid
    }
    return lo
}

fun Int.wrap(d: Int): Int {
    require(d > 0)
    return (this % d + d) % d
}
fun Long.wrap(d: Long): Long {
    require(d > 0)
    return (this % d + d) % d
}

/**
 * Ceiling division toward +∞ for positive [d].
 * Examples: `5.ceilDiv(2) == 3`, `(-5).ceilDiv(2) == -2`.
 */
fun Int.ceilDiv(d: Int): Int {
    require(d > 0) { "ceilDiv requires positive divisor, got $d" }
    val q = Math.floorDiv(this, d)
    return if (Math.floorMod(this, d) == 0) q else Math.addExact(q, 1)
}

fun Long.ceilDiv(d: Long): Long {
    require(d > 0) { "ceilDiv requires positive divisor, got $d" }
    val q = Math.floorDiv(this, d)
    return if (Math.floorMod(this, d) == 0L) q else Math.addExact(q, 1L)
}

/** Absolute difference `|this - other|`. */
fun Int.absDiff(other: Int): Int = kotlin.math.abs(this - other)

fun Long.absDiff(other: Long): Long = kotlin.math.abs(this - other)

/** Number of decimal digits (ignores sign). `0` has 1 digit. */
fun Int.digitCount(): Int = toLong().digitCount()

fun Long.digitCount(): Int {
    if (this == 0L) return 1
    var n = kotlin.math.abs(this)
    var c = 0
    while (n > 0) {
        n /= 10
        c++
    }
    return c
}

/** Approximate equality with absolute epsilon (default `1e-9`). */
fun Double.approxEq(other: Double, eps: Double = 1e-9): Boolean =
    kotlin.math.abs(this - other) < eps

/**
 * Apply [f] to [this] exactly [n] times (n ≤ 0 returns [this]).
 */
fun <A> A.repeatApply(n: Int, f: (A) -> A): A {
    var acc = this
    var i = n
    while (i > 0) {
        acc = f(acc)
        i--
    }
    return acc
}

fun pow2(n: Int): Int {
    require(n in 0..30) { "n must be in 0..30" }
    return 1 shl n
}

fun Int.pow(n: Int): Int {
    require(n >= 0) { "Negative exponent" }
    if (n == 0) return 1
    var base = this
    var exp = n
    var result = 1
    while (exp > 0) {
        if (exp % 2 == 1) result *= base
        base *= base
        exp /= 2
    }
    return result
}

fun Long.pow(n: Int): Long {
    require(n >= 0) { "Negative exponent" }
    if (n == 0) return 1
    var base = this
    var exp = n
    var result = 1L
    while (exp > 0) {
        if (exp % 2 == 1) result *= base
        base *= base
        exp /= 2
    }
    return result
}

fun lcm(a: Int, b: Int): Long =
    if (a == 0 || b == 0) 0L
    else a.toLong() / gcd(a, b) * b.toLong()

fun lcm(a: Long, b: Long): Long =
    if (a == 0L || b == 0L) 0L
    else a / gcd(a, b) * b

fun lcm(numbers: List<Int>): Long =
    numbers.fold(1L) { acc, n -> lcm(acc, n.toLong()) }

fun gcd(a: Int, b: Int): Int {
    val result = if (b == 0) kotlin.math.abs(a) else gcd(b, a % b)
    return result
}

fun gcd(a: Long, b: Long): Long {
    val result = if (b == 0L) kotlin.math.abs(a) else gcd(b, a % b)
    return result
}