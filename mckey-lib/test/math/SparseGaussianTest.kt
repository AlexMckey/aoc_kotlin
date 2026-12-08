package math

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SparseGaussianTest {

    @Test
    fun `solves a unique system`() {
        val solved = SparseGaussian.solve(listOf(
            SparseGaussian.Equation(3, "x" to 1, "y" to 1),
            SparseGaussian.Equation(8, "x" to 2, "y" to 3),
        ))!!

        assertEquals(Rational(1), solved.fixed("x"))
        assertEquals(Rational(2), solved.fixed("y"))
        assertTrue(solved.free.isEmpty())
    }

    @Test
    fun `returns null for an inconsistent system`() {
        assertNull(SparseGaussian.solve(listOf(
            SparseGaussian.Equation(1, "x" to 1),
            SparseGaussian.Equation(2, "x" to 1),
        )))
        assertNull(SparseGaussian.solve(listOf(SparseGaussian.Equation<String>(5))))
        assertNull(SparseGaussian.solve(listOf(
            SparseGaussian.Equation(1, "y" to 1, "x" to -1),
            SparseGaussian.Equation(2, "y" to 1, "x" to -1),
        )))
    }

    @Test
    fun `omits a variable that is not unique`() {
        val solved = SparseGaussian.solve(listOf(
            SparseGaussian.Equation(5, "x" to 1, "y" to 1),
        ))!!

        assertNull(solved.fixed("x"))
        assertNull(solved.fixed("y"))
        assertEquals(listOf("x"), solved.dependent)
        assertEquals(listOf("y"), solved.free)
    }

    @Test
    fun `returns a fixed variable beside free ones`() {
        val solved = SparseGaussian.solve(listOf(
            SparseGaussian.Equation(3, "x" to 1),
            SparseGaussian.Equation(10, "y" to 1, "z" to 1),
        ))!!

        assertEquals(Rational(3), solved.fixed("x"))
        assertNull(solved.fixed("y"))
        assertNull(solved.fixed("z"))
        assertEquals(listOf("z"), solved.free)
    }

    @Test
    fun `returns a fractional value`() {
        val solved = SparseGaussian.solve(listOf(
            SparseGaussian.Equation(1, "x" to 2),
        ))!!

        assertEquals(Rational(1, 2), solved.fixed("x"))
    }

    @Test
    fun `keeps an integer answer when another variable is fractional`() {
        val solved = SparseGaussian.solve(listOf(
            SparseGaussian.Equation(1, "a" to 1),
            SparseGaussian.Equation(2, "b" to 1),
            SparseGaussian.Equation(0, "m" to 2, "a" to -1, "b" to -1),
            SparseGaussian.Equation(0, "x" to 1, "m" to -2),
        ))!!

        assertEquals(Rational(3, 2), solved.fixed("m"))
        assertEquals(Rational(3), solved.fixed("x"))
    }

    @Test
    fun `keeps a redundant consistent equation`() {
        val solved = SparseGaussian.solve(listOf(
            SparseGaussian.Equation(4, "x" to 1),
            SparseGaussian.Equation(8, "x" to 2),
        ))!!

        assertEquals(Rational(4), solved.fixed("x"))
    }

    @Test
    fun `omits an unknown variable and accepts an empty system`() {
        val solved = SparseGaussian.solve(listOf(SparseGaussian.Equation(4, "x" to 1)))!!

        assertNull(solved.fixed("missing"))
        assertEquals(0, SparseGaussian.solve(emptyList<SparseGaussian.Equation<String>>())!!.rank)
    }

    @Test
    fun `drops zero coefficients when scaling`() {
        val scaled = SparseGaussian.Equation(4, "x" to 2, "y" to -2) * Rational.ZERO

        assertTrue(scaled.coefficients.isEmpty())
        assertEquals(Rational.ZERO, scaled.constant)
    }
}
