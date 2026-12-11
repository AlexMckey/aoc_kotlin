package intervals

import kotlin.test.*
import org.junit.jupiter.api.Test

class IntervalTest {

    @Test
    fun `of creates closed interval`() {
        val i = Interval.of(1, 5)
        assertFalse(i.isEmpty)
        assertEquals(1L, i.start)
        assertEquals(5L, i.end)
        assertEquals(5L, i.size)
    }

    @Test
    fun `Empty is start greater than end`() {
        assertTrue(Interval.Empty.isEmpty)
        assertTrue(Interval.Empty.start > Interval.Empty.end)
        assertEquals(0L, Interval.Empty.size)
        assertEquals(Interval.Empty, Interval.of(5, 1))
    }

    @Test
    fun `point`() {
        val p = Interval.point(3)
        assertTrue(p.isPoint)
        assertEquals(1L, p.size)
        assertTrue(3L in p)
    }

    @Test
    fun `contains value and interval`() {
        val i = Interval.of(1, 10)
        assertTrue(i.contains(1L))
        assertTrue(i.contains(10L))
        assertFalse(i.contains(0L))
        assertTrue(Interval.of(3, 5) in i)
        assertTrue(Interval.Empty in i)
        assertFalse(i in Interval.Empty)
    }

    @Test
    fun `overlaps and intersect`() {
        val a = Interval.of(1, 5)
        val b = Interval.of(5, 8)
        val c = Interval.of(6, 9)
        assertTrue(a.overlaps(b))
        assertFalse(Interval.of(1, 4).overlaps(c))
        assertEquals(Interval.of(5, 5), a.intersect(b))
        assertTrue(a.intersect(c).isEmpty)
    }

    @Test
    fun `span fills gap`() {
        assertEquals(Interval.of(1, 12), Interval.of(1, 3).span(Interval.of(10, 12)))
    }

    @Test
    fun `isAdjacent`() {
        assertTrue(Interval.of(1, 3).isAdjacent(Interval.of(4, 6)))
        assertFalse(Interval.of(1, 3).isAdjacent(Interval.of(5, 6)))
        assertFalse(Interval.of(1, 3).isAdjacent(Interval.of(2, 4)))
    }

    @Test
    fun `difference cuts middle`() {
        val parts = Interval.of(1, 10).difference(Interval.of(4, 6))
        assertEquals(listOf(Interval.of(1, 3), Interval.of(7, 10)), parts)
    }

    @Test
    fun `difference cuts left edge`() {
        val parts = Interval.of(1, 10).difference(Interval.of(1, 3))
        assertEquals(listOf(Interval.of(4, 10)), parts)
    }

    @Test
    fun `difference no overlap returns self`() {
        val src = Interval.of(1, 3)
        assertEquals(listOf(src), src.difference(Interval.of(5, 7)))
    }

    @Test
    fun `difference empty other`() {
        val src = Interval.of(1, 3)
        assertEquals(listOf(src), src.difference(Interval.Empty))
    }

    @Test
    fun `shift expand shrink clamp`() {
        val i = Interval.of(10, 20)
        assertEquals(Interval.of(15, 25), i.shift(5))
        assertEquals(Interval.of(9, 21), i.expand(1))
        assertEquals(Interval.of(11, 19), i.shrink(1))
        assertEquals(Interval.of(10, 12), i.clamp(Interval.of(0, 12)))
    }

    @Test
    fun `of string supports negatives`() {
        assertEquals(Interval.of(-3, 10), Interval.of("-3..10"))
        assertEquals(Interval.of(1, 5), Interval.of("[1, 5]"))
    }

    @Test
    fun `of IntRange LongRange`() {
        assertEquals(Interval.of(1, 5), Interval.of(1..5))
        assertEquals(Interval.of(1, 5), Interval.of(1L..5L))
    }

    @Test
    fun `size overflow throws`() {
        assertFailsWith<ArithmeticException> {
            Interval.of(Long.MIN_VALUE, Long.MAX_VALUE).size
        }
    }

    @Test
    fun `compareTo empty first then by start`() {
        val list = listOf(
            Interval.of(5, 6),
            Interval.Empty,
            Interval.of(1, 2),
        ).sorted()
        assertEquals(Interval.Empty, list[0])
        assertEquals(Interval.of(1, 2), list[1])
        assertEquals(Interval.of(5, 6), list[2])
    }

    @Test
    fun `string representation`() {
        assertEquals("∅", Interval.Empty.toString())
        assertEquals("[1..5]", Interval.of(1, 5).toString())
    }

    @Test
    fun `reflect swaps ends around origin`() {
        assertEquals(Interval.of(4, 7), Interval.of(1, 4).reflect(8))
        assertEquals(Interval.point(5), Interval.point(5).reflect(10))
        assertTrue(Interval.Empty.reflect(3).isEmpty)
    }

    @Test
    fun `cuts are closed and partition the interval`() {
        val i = Interval.of(1, 10)
        assertEquals(Interval.of(1, 4), i.below(5))
        assertEquals(Interval.of(5, 10), i.atLeast(5))
        assertEquals(Interval.of(1, 5), i.atMost(5))
        assertEquals(Interval.of(6, 10), i.above(5))
        assertTrue(i.below(1).isEmpty)
        assertTrue(i.above(10).isEmpty)
        assertTrue(Interval.Empty.below(5).isEmpty)
    }
}
