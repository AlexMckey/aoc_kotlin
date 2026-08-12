package math

import kotlin.test.*
import org.junit.jupiter.api.Test

class MathExtrasTest {

    @Test
    fun `ceilDiv positive`() {
        assertEquals(3, 5.ceilDiv(2))
        assertEquals(2, 4.ceilDiv(2))
        assertEquals(1, 1.ceilDiv(2))
        assertEquals(0, 0.ceilDiv(2))
    }

    @Test
    fun `ceilDiv negative dividend`() {
        assertEquals(-2, (-5).ceilDiv(2)) // toward +∞ from -2.5 → -2
        assertEquals(-2, (-4).ceilDiv(2))
    }

    @Test
    fun `ceilDiv Long`() {
        assertEquals(3L, 5L.ceilDiv(2L))
    }

    @Test
    fun `ceilDiv rejects non-positive`() {
        assertFailsWith<IllegalArgumentException> { 5.ceilDiv(0) }
        assertFailsWith<IllegalArgumentException> { 5L.ceilDiv(-1L) }
    }

    @Test
    fun `absDiff`() {
        assertEquals(5, 2.absDiff(7))
        assertEquals(5, 7.absDiff(2))
        assertEquals(5L, (-1L).absDiff(4L))
    }

    @Test
    fun `digitCount`() {
        assertEquals(1, 0.digitCount())
        assertEquals(1, 9.digitCount())
        assertEquals(2, 10.digitCount())
        assertEquals(3, 100.digitCount())
        assertEquals(3, (-100).digitCount())
        assertEquals(1, 0L.digitCount())
        assertEquals(19, Long.MAX_VALUE.digitCount()) // 9223372036854775807
    }

    @Test
    fun `approxEq`() {
        assertTrue(1.0.approxEq(1.0 + 1e-10))
        assertFalse(1.0.approxEq(1.0 + 1e-6))
        assertTrue(1.0.approxEq(1.001, eps = 0.01))
    }

    @Test
    fun `repeatApply`() {
        assertEquals(8, 1.repeatApply(3) { it * 2 })
        assertEquals(5, 5.repeatApply(0) { it + 1 })
        assertEquals(5, 5.repeatApply(-3) { it + 1 })
        assertEquals(listOf(1, 2, 3), emptyList<Int>().repeatApply(3) { it + (it.size + 1) })
    }
}
