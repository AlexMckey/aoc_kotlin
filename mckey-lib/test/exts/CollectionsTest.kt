package exts

import kotlin.test.*
import org.junit.jupiter.api.Test

class CollectionsTest {

    // ==================== groupCount ====================
    @Test
    fun `groupCount counts occurrences`() {
        val list = listOf("a", "b", "a", "c", "b", "a")
        val result = list.groupCount()
        assertEquals(3, result["a"])
        assertEquals(2, result["b"])
        assertEquals(1, result["c"])
    }

    @Test
    fun `groupCount empty list`() {
        val result = emptyList<String>().groupCount()
        assertTrue(result.isEmpty())
    }

    @Test
    fun `groupCount with numbers`() {
        val list = listOf(1, 2, 2, 3, 3, 3)
        val result = list.groupCount()
        assertEquals(1, result[1])
        assertEquals(2, result[2])
        assertEquals(3, result[3])
    }

    // ==================== groupMapCount ====================
    @Test
    fun `groupMapCount with mapping function`() {
        val list = listOf("apple", "banana", "apricot", "blueberry")
        val result = list.groupMapCount { it[0] }
        assertEquals(2, result['a'])
        assertEquals(2, result['b'])
    }

    @Test
    fun `groupMapCount by length`() {
        val list = listOf("a", "bb", "cc", "ddd")
        val result = list.groupMapCount { it.length }
        assertEquals(1, result[1])
        assertEquals(2, result[2])
        assertEquals(1, result[3])
    }

    // ==================== headAndTail ====================
    @Test
    fun `headAndTail returns first and rest`() {
        val list = listOf(1, 2, 3, 4)
        val (head, tail) = list.headAndTail()
        assertEquals(1, head)
        assertEquals(listOf(2, 3, 4), tail)
    }

    @Test
    fun `headAndTail single element`() {
        val list = listOf(42)
        val (head, tail) = list.headAndTail()
        assertEquals(42, head)
        assertEquals(emptyList(), tail)
    }

    // ==================== head ====================
    @Test
    fun `head returns first element`() {
        assertEquals(1, listOf(1, 2, 3).head)
        assertEquals("a", listOf("a", "b", "c").head)
    }

    // ==================== tail ====================
    @Test
    fun `tail returns all except first`() {
        assertEquals(listOf(2, 3), listOf(1, 2, 3).tail)
        assertEquals(listOf("b", "c"), listOf("a", "b", "c").tail)
    }

    @Test
    fun `tail of single element is empty`() {
        assertEquals(emptyList(), listOf(1).tail)
    }

    // ==================== first ====================
    @Test
    fun `first returns first element`() {
        assertEquals(1, listOf(1, 2, 3).first)
        assertEquals("x", listOf("x", "y").first)
    }

    // ==================== second ====================
    @Test
    fun `second returns second element`() {
        assertEquals(2, listOf(1, 2, 3).second)
        assertEquals("b", listOf("a", "b", "c").second)
    }

    // ==================== pair ====================
    @Test
    fun `pair converts two-element iterable`() {
        val result = listOf(1, 2).pair
        assertEquals(1 to 2, result)
    }

    @Test
    fun `pair with strings`() {
        val result = listOf("a", "b").pair
        assertEquals("a" to "b", result)
    }

    @Test
    fun `pair throws on wrong size`() {
        assertFailsWith<IllegalArgumentException> { listOf(1).pair }
        assertFailsWith<IllegalArgumentException> { listOf(1, 2, 3).pair }
        assertFailsWith<IllegalArgumentException> { emptyList<Int>().pair }
    }

    // ==================== pairs ====================
    @Test
    fun `pairs converts iterable of iterables`() {
        val input = listOf(listOf(1, 2), listOf(3, 4), listOf(5, 6))
        val result = input.pairs().toList()
        assertEquals(listOf(1 to 2, 3 to 4, 5 to 6), result)
    }

    // ==================== transpose ====================
    @Test
    fun `transpose 2D array`() {
        val array = arrayOf(
            arrayOf(1, 2, 3),
            arrayOf(4, 5, 6)
        )
        val result = array.transpose()
        assertEquals(3, result.size)
        assertEquals(2, result[0].size)
        assertEquals(1, result[0][0])
        assertEquals(4, result[0][1])
        assertEquals(2, result[1][0])
        assertEquals(5, result[1][1])
        assertEquals(3, result[2][0])
        assertEquals(6, result[2][1])
    }

    @Test
    fun `transpose square array`() {
        val array = arrayOf(
            arrayOf(1, 2),
            arrayOf(3, 4)
        )
        val result = array.transpose()
        assertEquals(1, result[0][0])
        assertEquals(3, result[0][1])
        assertEquals(2, result[1][0])
        assertEquals(4, result[1][1])
    }

    // ==================== middle ====================
    @Test
    fun `middle of odd-sized list`() {
        assertEquals(3, listOf(1, 2, 3, 4, 5).middle)
        assertEquals("c", listOf("a", "b", "c", "d", "e").middle)
    }

    @Test
    fun `middle of even-sized list`() {
        assertEquals(2, listOf(1, 2, 3, 4).middle)
        assertEquals("b", listOf("a", "b", "c", "d").middle)
    }

    @Test
    fun `middle of single element`() {
        assertEquals(42, listOf(42).middle)
    }

    // ==================== slidingPairs ====================
    @Test
    fun `slidingPairs adjacent`() {
        assertEquals(
            listOf(1 to 2, 2 to 3, 3 to 4),
            listOf(1, 2, 3, 4).slidingPairs()
        )
    }

    @Test
    fun `slidingPairs empty and single`() {
        assertEquals(emptyList(), emptyList<Int>().slidingPairs())
        assertEquals(emptyList(), listOf(1).slidingPairs())
    }

    // ==================== zipWithPrev ====================
    @Test
    fun `zipWithPrev first prev is null`() {
        assertEquals(
            listOf(null to 1, 1 to 2, 2 to 3),
            listOf(1, 2, 3).zipWithPrev()
        )
        assertEquals(emptyList(), emptyList<Int>().zipWithPrev())
    }

    // ==================== chunkedPairs ====================
    @Test
    fun `chunkedPairs non-overlapping`() {
        assertEquals(
            listOf(1 to 2, 3 to 4),
            listOf(1, 2, 3, 4).chunkedPairs()
        )
    }

    @Test
    fun `chunkedPairs requires even size`() {
        assertFailsWith<IllegalArgumentException> { listOf(1, 2, 3).chunkedPairs() }
        assertEquals(emptyList(), emptyList<Int>().chunkedPairs())
    }

    // ==================== groupWhen ====================
    @Test
    fun `groupWhen consecutive runs`() {
        val groups = listOf(1, 2, 3, 10, 11, 5).groupWhen { a, b -> b == a + 1 }
        assertEquals(
            listOf(listOf(1, 2, 3), listOf(10, 11), listOf(5)),
            groups
        )
    }

    @Test
    fun `groupWhen empty and all one group`() {
        assertEquals(emptyList(), emptyList<Int>().groupWhen { _, _ -> true })
        assertEquals(listOf(listOf(1, 2, 3)), listOf(1, 2, 3).groupWhen { _, _ -> true })
        assertEquals(
            listOf(listOf(1), listOf(2), listOf(3)),
            listOf(1, 2, 3).groupWhen { _, _ -> false }
        )
    }

    // ==================== rangeOf ====================
    @Test
    fun `rangeOf min max`() {
        assertEquals(2 to 9, listOf(5, 2, 9, 3).rangeOf { it })
        data class P(val x: Int, val y: Int)
        assertEquals(1 to 4, listOf(P(2, 0), P(1, 9), P(4, 1)).rangeOf { it.x })
        assertNull(emptyList<Int>().rangeOf { it })
    }

    // ==================== sumToMap ====================
    @Test
    fun `sumToMap accumulates by key`() {
        val m = listOf("a", "b", "a").sumToMap { it to 1L }
        assertEquals(mapOf("a" to 2L, "b" to 1L), m)

        val weighted = listOf("x" to 3L, "y" to 1L, "x" to 2L).sumPairsToMap()
        assertEquals(mapOf("x" to 5L, "y" to 1L), weighted)
    }

    @Test
    fun `sumToMapInt`() {
        assertEquals(
            mapOf('a' to 3, 'b' to 1),
            listOf("aa", "b", "a").sumToMapInt { it[0] to it.length }
        )
    }

    // ==================== cycle ====================
    @Test
    fun `cycle repeats`() {
        assertEquals(listOf(1, 2, 3, 1, 2), listOf(1, 2, 3).cycle().take(5).toList())
        assertEquals(emptyList(), emptyList<Int>().cycle().take(3).toList())
    }
}
