package math

/**
 * Extended Euclidean algorithm: returns `(x, y, g)` with `a*x + b*y = g = gcd(|a|,|b|)`.
 * Coefficients follow the usual Bezout identity for the inputs as passed to the loop
 * (same shape as Scala `IntegralOps.extendedGcd`).
 */
fun extendedGcd(a: Long, b: Long): Triple<Long, Long, Long> {
    var oldR = a
    var r = b
    var oldS = 1L
    var s = 0L
    var oldT = 0L
    var t = 1L
    while (r != 0L) {
        val q = oldR / r
        val nr = oldR - q * r
        oldR = r
        r = nr
        val ns = oldS - q * s
        oldS = s
        s = ns
        val nt = oldT - q * t
        oldT = t
        t = nt
    }
    return Triple(oldS, oldT, kotlin.math.abs(oldR))
}

/**
 * Multiplicative inverse of `this` modulo [mod] (`this * inv ≡ 1 (mod mod)`).
 * @return null if not invertible (gcd ≠ 1)
 */
fun Long.modInverse(mod: Long): Long? {
    require(mod > 1) { "mod must be > 1, got $mod" }
    val a = Math.floorMod(this, mod)
    val (x, _, g) = extendedGcd(a, mod)
    if (g != 1L) return null
    return Math.floorMod(x, mod)
}

/**
 * Chinese Remainder Theorem for system `x ≡ remainders_i (mod moduli_i)`.
 *
 * Moduli need not be pairwise coprime; returns `null` if inconsistent.
 * Solution is in `0 until lcm(moduli)` when it exists.
 * Uses exact Long arithmetic (throws [ArithmeticException] on overflow).
 *
 * @param congruences pairs `(remainder, modulus)` with modulus > 0
 */
fun chineseRemainder(congruences: List<Pair<Long, Long>>): Long? {
    if (congruences.isEmpty()) return 0L
    var accRem = 0L
    var accMod = 1L
    for ((rem, mod) in congruences) {
        require(mod > 0) { "Modulus must be positive, got $mod" }
        val a = Math.floorMod(rem, mod)
        val (s, _, g) = extendedGcd(accMod, mod)
        val difference = Math.subtractExact(a, accRem)
        if (difference % g != 0L) return null
        val mod1 = accMod / g
        val mod2 = mod / g
        val diff = difference / g
        val inv = Math.floorMod(s, mod2)
        val k = Math.floorMod(Math.multiplyExact(diff, inv), mod2)
        val newMod = Math.multiplyExact(mod1, mod)
        accRem = Math.floorMod(
            Math.addExact(accRem, Math.multiplyExact(accMod, k)),
            newMod
        )
        accMod = newMod
    }
    return accRem
}

fun chineseRemainder(vararg congruences: Pair<Long, Long>): Long? =
    chineseRemainder(congruences.asList())
