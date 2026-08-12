package exts

import kotlin.test.*
import org.junit.jupiter.api.Test

class MD5Test {

    // ==================== of ====================
    @Test
    fun `of empty string`() {
        val result = MD5.of("")
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", result)
    }

    @Test
    fun `of simple string`() {
        val result = MD5.of("hello")
        assertEquals("5d41402abc4b2a76b9719d911017c592", result)
    }

    @Test
    fun `of another string`() {
        val result = MD5.of("test")
        assertEquals("098f6bcd4621d373cade4e832627b4f6", result)
    }

    @Test
    fun `of returns 32 character hex string`() {
        val result = MD5.of("anything")
        assertEquals(32, result.length)
        assertTrue(result.all { it in '0'..'9' || it in 'a'..'f' })
    }

    @Test
    fun `of with numbers`() {
        val result = MD5.of("12345")
        assertEquals("827ccb0eea8a706c4c34a16891f84e7b", result)
    }

    // ==================== ofIdx ====================
    @Test
    fun `ofIdx concatenates string and index`() {
        val result1 = MD5.ofIdx("test", 1)
        val result2 = MD5.of("test1")
        assertEquals(result2, result1)
    }

    @Test
    fun `ofIdx with different indices`() {
        val result0 = MD5.ofIdx("abc", 0)
        val result1 = MD5.ofIdx("abc", 1)
        val result2 = MD5.ofIdx("abc", 2)
        assertNotEquals(result0, result1)
        assertNotEquals(result1, result2)
        assertNotEquals(result0, result2)
    }

    @Test
    fun `ofIdx with large index`() {
        val result = MD5.ofIdx("prefix", 999999999L)
        assertEquals(32, result.length)
    }
}
