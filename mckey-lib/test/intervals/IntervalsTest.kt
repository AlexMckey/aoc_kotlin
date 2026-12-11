package intervals

import kotlin.test.*
import org.junit.jupiter.api.Test

class IntervalsTest {

    @Test
    fun `empty set`() {
        assertTrue(Intervals.Empty.isEmpty)
        assertEquals(0, Intervals.Empty.count)
        assertEquals(0L, Intervals.Empty.size)
        assertEquals("∅", Intervals.Empty.toString())
    }

    @Test
    fun `fromPairs merges adjacent`() {
        val s = Intervals.fromPairs(1L to 3L, 4L to 6L, 10L to 12L)
        assertEquals(
            listOf(Interval.of(1, 6), Interval.of(10, 12)),
            s.toList()
        )
        assertEquals(9L, s.size)
        assertEquals(2, s.count)
    }

    @Test
    fun `of merges overlapping on create`() {
        val s = Intervals.of(Interval.of(5, 8), Interval.of(1, 6))
        assertEquals(listOf(Interval.of(1, 8)), s.toList())
    }

    @Test
    fun `add merges`() {
        val s = Intervals.of(Interval.of(1, 3))
            .add(Interval.of(4, 6))
            .add(Interval.of(10, 12))
        assertEquals(
            listOf(Interval.of(1, 6), Interval.of(10, 12)),
            s.toList()
        )
    }

    @Test
    fun `remove cuts middle`() {
        val s = Intervals.of(Interval.of(1, 10)).remove(Interval.of(4, 6))
        assertEquals(
            listOf(Interval.of(1, 3), Interval.of(7, 10)),
            s.toList()
        )
    }

    @Test
    fun `minus set`() {
        val left = Intervals.fromPairs(1L to 10L, 20L to 30L)
        val right = Intervals.fromPairs(3L to 5L, 25L to 28L)
        val result = left.minus(right)
        assertEquals(
            listOf(
                Interval.of(1, 2),
                Interval.of(6, 10),
                Interval.of(20, 24),
                Interval.of(29, 30),
            ),
            result.toList()
        )
    }

    @Test
    fun `intersect sets`() {
        val left = Intervals.fromPairs(1L to 8L, 20L to 30L)
        val right = Intervals.fromPairs(5L to 10L, 25L to 40L)
        assertEquals(
            listOf(Interval.of(5, 8), Interval.of(25, 30)),
            left.intersect(right).toList()
        )
    }

    @Test
    fun `union sets`() {
        val left = Intervals.fromPairs(1L to 3L, 20L to 22L)
        val right = Intervals.fromPairs(4L to 6L, 10L to 12L)
        assertEquals(
            listOf(Interval.of(1, 6), Interval.of(10, 12), Interval.of(20, 22)),
            left.union(right).toList()
        )
    }

    @Test
    fun `contains point and interval`() {
        val s = Intervals.fromPairs(1L to 3L, 10L to 12L)
        assertTrue(s.contains(2L))
        assertTrue(s.contains(10L))
        assertFalse(s.contains(5L))
        assertTrue(s.contains(Interval.of(1, 2)))
        assertFalse(s.contains(Interval.of(2, 5)))
    }

    @Test
    fun `overlaps`() {
        val left = Intervals.fromPairs(1L to 3L, 10L to 12L)
        assertTrue(left.overlaps(Intervals.fromPairs(3L to 5L)))
        assertFalse(left.overlaps(Intervals.fromPairs(5L to 7L)))
    }

    @Test
    fun `complement inside universe`() {
        val s = Intervals.fromPairs(3L to 5L, 8L to 10L)
        val result = s.complement(Interval.of(1, 12))
        assertEquals(
            listOf(Interval.of(1, 2), Interval.of(6, 7), Interval.of(11, 12)),
            result.toList()
        )
    }

    @Test
    fun `complement of empty is universe`() {
        val result = Intervals.Empty.complement(Interval.of(1, 5))
        assertEquals(listOf(Interval.of(1, 5)), result.toList())
    }

    @Test
    fun `span`() {
        val s = Intervals.fromPairs(10L to 12L, 1L to 3L, 20L to 25L)
        assertEquals(Interval.of(1, 25), s.span())
        assertTrue(Intervals.Empty.span().isEmpty)
    }

    @Test
    fun `gaps`() {
        val s = Intervals.fromPairs(1L to 3L, 10L to 12L)
        assertEquals(listOf(Interval.of(4, 9)), s.gaps().toList())
        assertTrue(Intervals.of(Interval.of(1, 5)).gaps().isEmpty)
    }

    @Test
    fun `shift set`() {
        val s = Intervals.fromPairs(1L to 3L, 10L to 12L).shift(100)
        assertEquals(
            listOf(Interval.of(101, 103), Interval.of(110, 112)),
            s.toList()
        )
        assertSame(s, s.shift(0))
    }

    @Test
    fun `operators plus minus`() {
        val s = Intervals.of(Interval.of(1, 5)) + Interval.of(6, 8)
        assertEquals(listOf(Interval.of(1, 8)), s.toList())
        val t = s - Interval.of(3, 3)
        assertEquals(listOf(Interval.of(1, 2), Interval.of(4, 8)), t.toList())
    }

    @Test
    fun `equals by components`() {
        val a = Intervals.fromPairs(1L to 3L, 5L to 7L)
        val b = Intervals.of(Interval.of(5, 7), Interval.of(1, 3))
        assertEquals(a, b)
        assertEquals(a.hashCode(), b.hashCode())
    }

    @Test
    fun `reflect reverses and merges adjacent images`() {
        val s = Intervals.fromPairs(1L to 2L, 8L to 9L).reflect(10)
        assertEquals(listOf(Interval.of(1, 2), Interval.of(8, 9)), s.toList())
        val adjacent = Intervals.fromPairs(1L to 2L, 3L to 4L).reflect(5)
        assertEquals(listOf(Interval.of(1, 4)), adjacent.toList())
    }

    @Test
    fun `cuts keep each side and drop the other`() {
        val s = Intervals.fromPairs(1L to 4L, 10L to 12L)
        assertEquals(listOf(Interval.of(1, 4)), s.below(5).toList())
        assertEquals(listOf(Interval.of(10, 12)), s.atLeast(5).toList())
        assertEquals(listOf(Interval.of(1, 4), Interval.of(10, 10)), s.atMost(10).toList())
        assertEquals(listOf(Interval.of(11, 12)), s.above(10).toList())
        assertTrue(Intervals.Empty.below(3).isEmpty)
    }

    @Test
    fun `size overflow on set throws`() {
        assertFailsWith<ArithmeticException> {
            Intervals.of(Interval.of(Long.MIN_VALUE, Long.MAX_VALUE)).size
        }
    }
}
