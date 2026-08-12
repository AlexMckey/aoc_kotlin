package math

import kotlin.test.*
import org.junit.jupiter.api.Test

class ModularTest {

    @Test
    fun `extendedGcd basic`() {
        val (x, y, g) = extendedGcd(30, 18)
        assertEquals(6L, g)
        assertEquals(6L, 30 * x + 18 * y)
    }

    @Test
    fun `extendedGcd with zero`() {
        val (x, y, g) = extendedGcd(42, 0)
        assertEquals(42L, g)
        assertEquals(1L, x)
        assertEquals(0L, y)
    }

    @Test
    fun `modInverse`() {
        assertEquals(4L, 3L.modInverse(11)) // 3*4=12≡1
        assertEquals(1L, 1L.modInverse(7))
        assertNull(2L.modInverse(4)) // gcd=2
    }

    @Test
    fun `chineseRemainder coprime`() {
        // x ≡ 2 (mod 3), x ≡ 3 (mod 5), x ≡ 2 (mod 7) → 23
        val x = chineseRemainder(
            2L to 3L,
            3L to 5L,
            2L to 7L,
        )
        assertEquals(23L, x)
        assertEquals(2L, x!! % 3)
        assertEquals(3L, x % 5)
        assertEquals(2L, x % 7)
    }

    @Test
    fun `chineseRemainder non-coprime consistent`() {
        // x ≡ 2 (mod 4), x ≡ 4 (mod 6) → x ≡ 10 (mod 12)
        val x = chineseRemainder(2L to 4L, 4L to 6L)
        assertEquals(10L, x)
    }

    @Test
    fun `chineseRemainder inconsistent`() {
        assertNull(chineseRemainder(1L to 4L, 2L to 6L))
    }

    @Test
    fun `chineseRemainder empty`() {
        assertEquals(0L, chineseRemainder(emptyList()))
    }

    @Test
    fun `chineseRemainder rejects non-positive mod`() {
        assertFailsWith<IllegalArgumentException> {
            chineseRemainder(1L to 0L)
        }
    }
}
