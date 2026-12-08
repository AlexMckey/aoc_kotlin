package math

import kotlin.test.*
import org.junit.jupiter.api.Test

class MathTest {

    // ==================== Int.wrap ====================
    @Test
    fun `Int wrap positive value`() {
        assertEquals(1, 7.wrap(3))
        assertEquals(0, 6.wrap(3))
        assertEquals(2, 2.wrap(3))
    }

    @Test
    fun `Int wrap negative value`() {
        assertEquals(2, (-1).wrap(3))
        assertEquals(1, (-5).wrap(3))
        assertEquals(0, (-6).wrap(3))
    }

    @Test
    fun `Int wrap zero`() {
        assertEquals(0, 0.wrap(5))
    }

    @Test
    fun `Int wrap large negative`() {
        assertEquals(0, (-10).wrap(5))
        assertEquals(4, (-1).wrap(5))
    }

    @Test
    fun `Int wrap d equals 1`() {
        assertEquals(0, 100.wrap(1))
        assertEquals(0, (-100).wrap(1))
    }

    @Test
    fun `Int wrap throws on non-positive d`() {
        assertFailsWith<IllegalArgumentException> { 5.wrap(0) }
        assertFailsWith<IllegalArgumentException> { 5.wrap(-1) }
    }

    // ==================== Long.wrap ====================
    @Test
    fun `Long wrap positive value`() {
        assertEquals(1L, 7L.wrap(3L))
        assertEquals(0L, 6L.wrap(3L))
    }

    @Test
    fun `Long wrap negative value`() {
        assertEquals(2L, (-1L).wrap(3L))
        assertEquals(1L, (-5L).wrap(3L))
    }

    @Test
    fun `Long wrap zero`() {
        assertEquals(0L, 0L.wrap(5L))
    }

    @Test
    fun `Long wrap large values`() {
        assertEquals(0L, 1_000_000_000_000L.wrap(10L))
        assertEquals(9L, 999_999_999_999L.wrap(10L))
    }

    @Test
    fun `Long wrap throws on non-positive d`() {
        assertFailsWith<IllegalArgumentException> { 5L.wrap(0L) }
        assertFailsWith<IllegalArgumentException> { 5L.wrap(-1L) }
    }

    // ==================== pow2 ====================
    @Test
    fun `pow2 base cases`() {
        assertEquals(1, pow2(0))
        assertEquals(2, pow2(1))
        assertEquals(4, pow2(2))
        assertEquals(8, pow2(3))
    }

    @Test
    fun `pow2 larger values`() {
        assertEquals(1024, pow2(10))
        assertEquals(1_048_576, pow2(20))
        assertEquals(1_073_741_824, pow2(30))
    }

    @Test
    fun `pow2 throws out of range`() {
        assertFailsWith<IllegalArgumentException> { pow2(-1) }
        assertFailsWith<IllegalArgumentException> { pow2(31) }
    }

    // ==================== Int.pow ====================
    @Test
    fun `Int pow zero exponent`() {
        assertEquals(1, 5.pow(0))
        assertEquals(1, 0.pow(0))
        assertEquals(1, (-3).pow(0))
    }

    @Test
    fun `Int pow one exponent`() {
        assertEquals(5, 5.pow(1))
        assertEquals(0, 0.pow(1))
        assertEquals(-3, (-3).pow(1))
    }

    @Test
    fun `Int pow small exponents`() {
        assertEquals(8, 2.pow(3))
        assertEquals(27, 3.pow(3))
        assertEquals(100, 10.pow(2))
        assertEquals(1024, 2.pow(10))
    }

    @Test
    fun `Int pow negative base`() {
        assertEquals(9, (-3).pow(2))
        assertEquals(-27, (-3).pow(3))
    }

    @Test
    fun `Int pow throws on negative exponent`() {
        assertFailsWith<IllegalArgumentException> { 2.pow(-1) }
    }

    // ==================== Long.pow ====================
    @Test
    fun `Long pow zero exponent`() {
        assertEquals(1L, 5L.pow(0))
        assertEquals(1L, 0L.pow(0))
    }

    @Test
    fun `Long pow small exponents`() {
        assertEquals(8L, 2L.pow(3))
        assertEquals(1000000L, 10L.pow(6))
    }

    @Test
    fun `Long pow large values`() {
        assertEquals(1_000_000_000_000L, 10L.pow(12))
    }

    @Test
    fun `Long pow negative base`() {
        assertEquals(9L, (-3L).pow(2))
        assertEquals(-27L, (-3L).pow(3))
    }

    @Test
    fun `Long pow throws on negative exponent`() {
        assertFailsWith<IllegalArgumentException> { 2L.pow(-1) }
    }

    // ==================== gcd Int ====================
    @Test
    fun `gcd Int basic`() {
        assertEquals(6, gcd(12, 18))
        assertEquals(1, gcd(7, 13))
        assertEquals(5, gcd(25, 15))
    }

    @Test
    fun `gcd Int with zero`() {
        assertEquals(5, gcd(5, 0))
        assertEquals(5, gcd(0, 5))
        assertEquals(0, gcd(0, 0))
    }

    @Test
    fun `gcd Int negative values`() {
        assertEquals(6, gcd(-12, 18))
        assertEquals(6, gcd(12, -18))
        assertEquals(6, gcd(-12, -18))
    }

    @Test
    fun `gcd Int same values`() {
        assertEquals(7, gcd(7, 7))
        assertEquals(3, gcd(-3, -3))
    }

    @Test
    fun `gcd Int one is divisor`() {
        assertEquals(3, gcd(3, 9))
        assertEquals(5, gcd(25, 5))
    }

    // ==================== gcd Long ====================
    @Test
    fun `gcd Long basic`() {
        assertEquals(6L, gcd(12L, 18L))
        assertEquals(1L, gcd(7L, 13L))
    }

    @Test
    fun `gcd Long with zero`() {
        assertEquals(5L, gcd(5L, 0L))
        assertEquals(5L, gcd(0L, 5L))
        assertEquals(0L, gcd(0L, 0L))
    }

    @Test
    fun `gcd Long large values`() {
        assertEquals(100L, gcd(1_000_000L, 300L))
    }

    // ==================== lcm Int ====================
    @Test
    fun `lcm Int basic`() {
        assertEquals(12L, lcm(4, 6))
        assertEquals(6L, lcm(2, 3))
        assertEquals(15L, lcm(3, 5))
    }

    @Test
    fun `lcm Int with zero`() {
        assertEquals(0L, lcm(0, 5))
        assertEquals(0L, lcm(5, 0))
        assertEquals(0L, lcm(0, 0))
    }

    @Test
    fun `lcm Int same values`() {
        assertEquals(7L, lcm(7, 7))
    }

    @Test
    fun `lcm Int coprime`() {
        assertEquals(35L, lcm(5, 7))
    }

    @Test
    fun `lcm Int one divides other`() {
        assertEquals(12L, lcm(4, 12))
        assertEquals(12L, lcm(12, 4))
    }

    // ==================== lcm Long ====================
    @Test
    fun `lcm Long basic`() {
        assertEquals(12L, lcm(4L, 6L))
        assertEquals(6L, lcm(2L, 3L))
    }

    @Test
    fun `lcm Long with zero`() {
        assertEquals(0L, lcm(0L, 5L))
        assertEquals(0L, lcm(5L, 0L))
    }

    @Test
    fun `lcm Long large values`() {
        assertEquals(10_000L, lcm(1_000L, 10_000L))
    }

    // ==================== lcm List ====================
    @Test
    fun `lcm List basic`() {
        assertEquals(12L, lcm(listOf(4, 6)))
        assertEquals(60L, lcm(listOf(3, 4, 5)))
    }

    @Test
    fun `lcm List single element`() {
        assertEquals(7L, lcm(listOf(7)))
    }

    @Test
    fun `lcm List with duplicates`() {
        assertEquals(12L, lcm(listOf(4, 6, 12)))
    }

    @Test
    fun `lcm List coprime`() {
        assertEquals(210L, lcm(listOf(2, 3, 5, 7)))
    }

    // ==================== triangle ====================
    @Test
    fun `triangle and triangleRoot`() {
        assertEquals(0L, triangle(0))
        assertEquals(1L, triangle(1))
        assertEquals(3L, triangle(2))
        assertEquals(55L, triangle(10))
        assertEquals(9223372034707292160L, triangle(4294967295L))
        assertFailsWith<ArithmeticException> { triangle(4294967296L) }
        assertFailsWith<IllegalArgumentException> { triangle(-1) }

        assertEquals(0L, triangleRoot(0))
        assertEquals(1L, triangleRoot(1))
        assertEquals(1L, triangleRoot(2))
        assertEquals(2L, triangleRoot(3))
        assertEquals(9L, triangleRoot(54))
        assertEquals(10L, triangleRoot(55))
        assertEquals(4294967295L, triangleRoot(Long.MAX_VALUE))
        assertFailsWith<IllegalArgumentException> { triangleRoot(-1) }

        for (k in listOf(1L, 2L, 8L, 14_142_135L, 50_000_000L, 1_000_000_000L, 4294967295L)) {
            val value = triangle(k)
            assertEquals(k, triangleRoot(value))
            assertEquals(k - 1, triangleRoot(value - 1))
        }
        val index = triangleRoot(100_000_000_000_000L)
        assertTrue(triangle(index) <= 100_000_000_000_000L)
        assertTrue(triangle(index + 1) > 100_000_000_000_000L)
    }
}
