package exts

import kotlin.test.*
import org.junit.jupiter.api.Test

class MapsTest {

    @Test
    fun `invert groups keys by value`() {
        val m = mapOf("a" to 1, "b" to 1, "c" to 2)
        val inv = m.invert()
        assertEquals(listOf("a", "b"), inv[1])
        assertEquals(listOf("c"), inv[2])
        assertNull(inv[3])
    }

    @Test
    fun `invert empty`() {
        assertTrue(emptyMap<String, Int>().invert().isEmpty())
    }

    @Test
    fun `appendTo list multimap`() {
        val m = emptyMap<String, List<Int>>()
            .appendTo("a", 1)
            .appendTo("a", 2)
            .appendTo("b" to 9)
        assertEquals(listOf(1, 2), m["a"])
        assertEquals(listOf(9), m["b"])
    }

    @Test
    fun `addTo and removeFrom set multimap`() {
        var m = emptyMap<Char, Set<Int>>()
            .addTo('x', 1)
            .addTo('x', 2)
            .addTo('x', 1)
        assertEquals(setOf(1, 2), m['x'])

        m = m.removeFrom('x', 1)
        assertEquals(setOf(2), m['x'])

        m = m.removeFrom('x', 2)
        assertFalse(m.containsKey('x'))
        assertTrue(m.isEmpty())
    }

    @Test
    fun `removeFrom missing key is no-op`() {
        val m = mapOf('a' to setOf(1))
        assertEquals(m, m.removeFrom('b', 1))
        assertEquals(m, m.removeFrom('a', 99))
    }

    @Test
    fun `plusAt Long counter`() {
        val m = emptyMap<String, Long>()
            .plusAt("a")
            .plusAt("a")
            .plusAt("a", 3L)
            .plusAt("b", 10L)
        assertEquals(5L, m["a"])
        assertEquals(10L, m["b"])
    }

    @Test
    fun `plusAt Int counter`() {
        val m = emptyMap<Int, Int>()
            .plusAt(1)
            .plusAt(1, 2)
        assertEquals(3, m[1])
    }

    @Test
    fun `appendTo does not mutate original`() {
        val orig = mapOf("a" to listOf(1))
        val next = orig.appendTo("a", 2)
        assertEquals(listOf(1), orig["a"])
        assertEquals(listOf(1, 2), next["a"])
    }

    @Test
    fun `toMultimap from pairs`() {
        val m = listOf(1 to "a", 1 to "b", 2 to "c").toMultimap()
        assertEquals(listOf("a", "b"), m[1])
        assertEquals(listOf("c"), m[2])
        assertTrue(emptyList<Pair<Int, String>>().toMultimap().isEmpty())
    }
}
