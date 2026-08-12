package exts

import math.binomial
import kotlin.test.*
import org.junit.jupiter.api.Test

class CombinatoricsTest {

    @Test
    fun `combinations k=2`() {
        assertEquals(
            listOf(listOf(1, 2), listOf(1, 3), listOf(2, 3)),
            listOf(1, 2, 3).combinations(2).toList()
        )
    }

    @Test
    fun `combinations k=0 and k=n`() {
        assertEquals(listOf(emptyList()), listOf(1, 2).combinations(0).toList())
        assertEquals(listOf(listOf(1, 2, 3)), listOf(1, 2, 3).combinations(3).toList())
    }

    @Test
    fun `combinations empty when k out of range`() {
        assertTrue(listOf(1, 2).combinations(3).toList().isEmpty())
        assertTrue(listOf(1, 2).combinations(-1).toList().isEmpty())
    }

    @Test
    fun `unorderedPairs`() {
        assertEquals(
            listOf(1 to 2, 1 to 3, 2 to 3),
            listOf(1, 2, 3).unorderedPairs().toList()
        )
    }

    @Test
    fun `combinationsWithRep`() {
        assertEquals(
            listOf(listOf(1, 1), listOf(1, 2), listOf(2, 2)),
            listOf(1, 2).combinationsWithRep(2).toList()
        )
    }

    @Test
    fun `permutations full`() {
        val perms = listOf(1, 2, 3).permutations().toList()
        assertEquals(6, perms.size)
        assertTrue(listOf(1, 2, 3) in perms)
        assertTrue(listOf(3, 2, 1) in perms)
        assertEquals(6, perms.toSet().size)
    }

    @Test
    fun `permutations k`() {
        val p = listOf(1, 2, 3).permutations(2).toList()
        assertEquals(6, p.size) // P(3,2)
        assertTrue(listOf(1, 2) in p)
        assertTrue(listOf(2, 1) in p)
    }

    @Test
    fun `cartesian pair`() {
        assertEquals(
            listOf("a" to 1, "a" to 2, "b" to 1, "b" to 2),
            listOf("a", "b").cartesian(listOf(1, 2)).toList()
        )
    }

    @Test
    fun `cartesianProduct n-way`() {
        val r = listOf(listOf(1, 2), listOf(3), listOf(4, 5)).cartesianProduct().toList()
        assertEquals(
            listOf(
                listOf(1, 3, 4), listOf(1, 3, 5),
                listOf(2, 3, 4), listOf(2, 3, 5),
            ),
            r
        )
    }

    @Test
    fun `cartesian vararg`() {
        assertEquals(
            listOf(listOf(1, 3), listOf(2, 3)),
            cartesian(listOf(1, 2), listOf(3)).toList()
        )
    }

    @Test
    fun `cartesianProduct empty outer yields one empty`() {
        assertEquals(listOf(emptyList<Int>()), emptyList<List<Int>>().cartesianProduct().toList())
    }

    @Test
    fun `powerset`() {
        val p = listOf(1, 2).powerset().toList()
        assertEquals(4, p.size)
        assertTrue(emptyList<Int>() in p)
        assertTrue(listOf(1, 2) in p)
    }

    @Test
    fun `powerset rejects large n`() {
        assertFailsWith<IllegalArgumentException> {
            List(21) { it }.powerset().first()
        }
    }

    @Test
    fun `binomial`() {
        assertEquals(1L, binomial(5, 0))
        assertEquals(5L, binomial(5, 1))
        assertEquals(10L, binomial(5, 2))
        assertEquals(1L, binomial(5, 5))
        assertEquals(0L, binomial(5, 6))
        assertEquals(120L, binomial(10, 3))
    }

    @Test
    fun `combinations count matches binomial`() {
        val n = 8
        val k = 3
        assertEquals(binomial(n, k), List(n) { it }.combinations(k).count().toLong())
    }
}
