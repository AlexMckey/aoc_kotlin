package exts

import kotlin.test.*
import org.junit.jupiter.api.Test

class PairTest {

    // ==================== swap ====================
    @Test
    fun `swap exchanges elements`() {
        val pair = 1 to "one"
        val swapped = pair.swap()
        assertEquals("one" to 1, swapped)
    }

    @Test
    fun `swap with same types`() {
        val pair = "a" to "b"
        val swapped = pair.swap()
        assertEquals("b" to "a", swapped)
    }

    @Test
    fun `swap with numbers`() {
        val pair = 10 to 20
        val swapped = pair.swap()
        assertEquals(20 to 10, swapped)
    }

    @Test
    fun `swap with null values`() {
        val pair = "key" to null
        val swapped = pair.swap()
        assertEquals(null to "key", swapped)
    }

    @Test
    fun `double swap returns original`() {
        val original = 1 to "test"
        val doubleSwapped = original.swap().swap()
        assertEquals(original, doubleSwapped)
    }
}
