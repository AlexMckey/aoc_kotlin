package math

import java.math.BigInteger

/**
 * Exact rational in lowest terms. The denominator is always positive.
 */
class Rational private constructor(
    val numerator: BigInteger,
    val denominator: BigInteger,
) : Comparable<Rational> {

    val isZero: Boolean get() = numerator.signum() == 0

    operator fun plus(other: Rational): Rational =
        of(
            numerator * other.denominator + other.numerator * denominator,
            denominator * other.denominator,
        )

    operator fun minus(other: Rational): Rational =
        of(
            numerator * other.denominator - other.numerator * denominator,
            denominator * other.denominator,
        )

    operator fun times(other: Rational): Rational =
        of(numerator * other.numerator, denominator * other.denominator)

    operator fun div(other: Rational): Rational {
        require(!other.isZero) { "division by zero" }
        return of(numerator * other.denominator, denominator * other.numerator)
    }

    operator fun unaryMinus(): Rational = of(numerator.negate(), denominator)

    /** Integer value when this rational is a whole [Int], otherwise null. */
    fun toIntOrNull(): Int? {
        if (denominator != BigInteger.ONE) return null
        if (numerator < INT_MIN || numerator > INT_MAX) return null
        return numerator.toInt()
    }

    override fun compareTo(other: Rational): Int =
        (numerator * other.denominator).compareTo(other.numerator * denominator)

    override fun equals(other: Any?): Boolean =
        other is Rational && numerator == other.numerator && denominator == other.denominator

    override fun hashCode(): Int = 31 * numerator.hashCode() + denominator.hashCode()

    override fun toString(): String =
        if (denominator == BigInteger.ONE) numerator.toString() else "$numerator/$denominator"

    companion object {
        val ZERO: Rational = Rational(BigInteger.ZERO, BigInteger.ONE)
        val ONE: Rational = Rational(BigInteger.ONE, BigInteger.ONE)

        private val INT_MIN: BigInteger = Int.MIN_VALUE.toBigInteger()
        private val INT_MAX: BigInteger = Int.MAX_VALUE.toBigInteger()

        operator fun invoke(value: Int): Rational = of(value.toLong())

        operator fun invoke(numerator: Int, denominator: Int): Rational =
            of(numerator.toBigInteger(), denominator.toBigInteger())

        fun of(value: Long): Rational = of(value.toBigInteger(), BigInteger.ONE)

        fun of(numerator: BigInteger, denominator: BigInteger = BigInteger.ONE): Rational {
            require(denominator.signum() != 0) { "zero denominator" }
            val gcd = numerator.gcd(denominator)
            var n = numerator / gcd
            var d = denominator / gcd
            if (d.signum() < 0) {
                n = n.negate()
                d = d.negate()
            }
            return Rational(n, d)
        }
    }
}
