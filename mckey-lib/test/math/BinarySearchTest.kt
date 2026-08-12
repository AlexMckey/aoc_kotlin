package math

import kotlin.test.*
import org.junit.jupiter.api.Test

class BinarySearchTest {

    @Test
    fun `first true in middle`() {
        // false for x < 5, true for x >= 5
        val ans = binSearchFirst(0L, 10L) { it >= 5 }
        assertEquals(5L, ans)
    }

    @Test
    fun `first true at lo`() {
        assertEquals(0L, binSearchFirst(0L, 10L) { true })
    }

    @Test
    fun `first true at hi`() {
        assertEquals(10L, binSearchFirst(0L, 10L) { it >= 10 })
    }

    @Test
    fun `first never true returns null`() {
        assertNull(binSearchFirst(0L, 10L) { false })
    }

    @Test
    fun `first empty range returns null`() {
        assertNull(binSearchFirst(5L, 4L) { true })
    }

    @Test
    fun `last true in middle`() {
        // true for x <= 5, false for x > 5
        val ans = binSearchLast(0L, 10L) { it <= 5 }
        assertEquals(5L, ans)
    }

    @Test
    fun `last true at hi`() {
        assertEquals(10L, binSearchLast(0L, 10L) { true })
    }

    @Test
    fun `last true at lo`() {
        assertEquals(0L, binSearchLast(0L, 10L) { it <= 0 })
    }

    @Test
    fun `last never true returns null`() {
        assertNull(binSearchLast(0L, 10L) { false })
    }

    @Test
    fun `single element range`() {
        assertEquals(7L, binSearchFirst(7L, 7L) { it >= 7 })
        assertNull(binSearchFirst(7L, 7L) { it >= 8 })
        assertEquals(7L, binSearchLast(7L, 7L) { it <= 7 })
    }

    @Test
    fun `min and max throw when none`() {
        assertFailsWith<IllegalStateException> {
            binSearchMin(0L, 5L) { false }
        }
        assertFailsWith<IllegalStateException> {
            binSearchMax(0L, 5L) { false }
        }
    }

    @Test
    fun `min and max return extremes`() {
        assertEquals(3L, binSearchMin(0L, 10L) { it >= 3 })
        assertEquals(3L, binSearchMax(0L, 10L) { it <= 3 })
    }

    @Test
    fun `large range mid does not overflow`() {
        val lo = Long.MAX_VALUE - 10
        val hi = Long.MAX_VALUE
        val ans = binSearchFirst(lo, hi) { it >= Long.MAX_VALUE - 2 }
        assertEquals(Long.MAX_VALUE - 2, ans)
    }

    @Test
    fun `int overloads`() {
        assertEquals(4, binSearchFirst(0, 10) { x: Int -> x >= 4 })
        assertEquals(4, binSearchLast(0, 10) { x: Int -> x <= 4 })
        assertEquals(4, binSearchMin(0, 10) { x: Int -> x >= 4 })
        assertEquals(4, binSearchMax(0, 10) { x: Int -> x <= 4 })
    }

    @Test
    fun `classic min capacity style`() {
        // need sum of 1..n >= 100 → n(n+1)/2 >= 100 → n >= 14
        fun feasible(n: Long): Boolean = n * (n + 1) / 2 >= 100
        assertEquals(14L, binSearchFirst(1L, 100L, ::feasible))
    }
}
