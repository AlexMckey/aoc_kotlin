package math

/**
 * Sparse Gauss–Jordan elimination over [Rational].
 *
 * [solve] returns null when the equations contradict each other.
 * [Solution.fixed] is the unique value of one variable. That value may be
 * fractional. A variable that still depends on a free one is not fixed.
 */
object SparseGaussian {

    class Equation<V> internal constructor(
        val coefficients: Map<V, Rational>,
        val constant: Rational,
    ) {
        operator fun times(k: Rational): Equation<V> {
            if (k.isZero) return Equation(emptyMap(), Rational.ZERO)
            val scaled = buildMap {
                for ((variable, coefficient) in coefficients) {
                    val next = coefficient * k
                    if (!next.isZero) put(variable, next)
                }
            }
            return Equation(scaled, constant * k)
        }

        operator fun minus(other: Equation<V>): Equation<V> {
            val diff = buildMap {
                for (variable in coefficients.keys + other.coefficients.keys) {
                    val coefficient = (coefficients[variable] ?: Rational.ZERO) -
                        (other.coefficients[variable] ?: Rational.ZERO)
                    if (!coefficient.isZero) put(variable, coefficient)
                }
            }
            return Equation(diff, constant - other.constant)
        }

        /** Remove [variable] using a pivot equation whose coefficient of it is 1. */
        fun eliminate(variable: V, pivot: Equation<V>): Equation<V> {
            val coefficient = coefficients[variable] ?: return this
            return this - pivot * coefficient
        }

        companion object {
            operator fun <V> invoke(constant: Int, vararg terms: Pair<V, Int>): Equation<V> {
                val coefficients = LinkedHashMap<V, Rational>()
                for ((variable, coefficient) in terms) {
                    val sum = (coefficients[variable] ?: Rational.ZERO) + Rational(coefficient)
                    if (sum.isZero) coefficients.remove(variable) else coefficients[variable] = sum
                }
                return Equation(coefficients, Rational(constant))
            }
        }
    }

    /**
     * Solved system. [dependent] variables have a pivot row. [free] variables do not.
     * [fixed] is a dependent variable whose row no longer mentions a free one.
     */
    class Solution<V> internal constructor(
        private val rows: Map<V, Equation<V>>,
    ) {
        val dependent: List<V> = rows.keys.toList()

        val free: List<V> = buildList {
            val pivot = rows.keys
            val seen = HashSet<V>()
            for (equation in rows.values) {
                for (variable in equation.coefficients.keys) {
                    if (variable !in pivot && seen.add(variable)) add(variable)
                }
            }
        }

        val rank: Int get() = dependent.size

        fun fixed(variable: V): Rational? {
            val equation = rows[variable] ?: return null
            val onlyThis = equation.coefficients.size == 1 && variable in equation.coefficients
            return if (onlyThis) equation.constant else null
        }

        override fun toString(): String =
            "Solution(rank=$rank, dependent=$dependent, free=$free)"
    }

    fun <V> solve(equations: Iterable<Equation<V>>): Solution<V>? {
        var rows = LinkedHashMap<V, Equation<V>>()
        for (equation in equations) {
            rows = add(rows, equation) ?: return null
        }
        return Solution(rows)
    }

    private fun <V> add(
        rows: LinkedHashMap<V, Equation<V>>,
        equation: Equation<V>,
    ): LinkedHashMap<V, Equation<V>>? {
        var reduced = equation
        for ((variable, row) in rows) reduced = reduced.eliminate(variable, row)
        val pivot = choosePivot(reduced.coefficients, rows)
            ?: return if (reduced.constant.isZero) rows else null
        val (variable, coefficient) = pivot
        val normalized = reduced * (Rational.ONE / coefficient)
        val cleared = LinkedHashMap<V, Equation<V>>(rows.size + 1)
        for ((name, row) in rows) cleared[name] = row.eliminate(variable, normalized)
        cleared[variable] = normalized
        return cleared
    }

    /** Fewest existing rows first, then the shortest coefficient, then a stable name. */
    private fun <V> choosePivot(
        coefficients: Map<V, Rational>,
        rows: Map<V, Equation<V>>,
    ): Pair<V, Rational>? {
        if (coefficients.isEmpty()) return null
        val uses = coefficients.keys.associateWith { variable ->
            rows.values.count { variable in it.coefficients }
        }
        var best: Pair<V, Rational>? = null
        for ((variable, coefficient) in coefficients) {
            if (coefficient.isZero) continue
            val current = best
            if (current == null || prefer(variable, coefficient, current, uses)) {
                best = variable to coefficient
            }
        }
        return best
    }

    private fun <V> prefer(
        variable: V,
        coefficient: Rational,
        current: Pair<V, Rational>,
        uses: Map<V, Int>,
    ): Boolean {
        val (currentVariable, currentCoefficient) = current
        val byUse = uses.getValue(variable).compareTo(uses.getValue(currentVariable))
        if (byUse != 0) return byUse < 0
        val byWeight = weight(coefficient).compareTo(weight(currentCoefficient))
        if (byWeight != 0) return byWeight < 0
        val byName = variable.toString().compareTo(currentVariable.toString())
        if (byName != 0) return byName < 0
        return variable.hashCode() < currentVariable.hashCode()
    }

    private fun weight(value: Rational): Int =
        value.numerator.abs().bitLength() + value.denominator.bitLength()
}
