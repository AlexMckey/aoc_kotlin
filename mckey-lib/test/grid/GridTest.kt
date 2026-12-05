package grid

import pos.PosXY
import kotlin.test.*
import org.junit.jupiter.api.Test

class GridTest {

    private fun <A> gridOf(width: Int, height: Int, vararg entries: Pair<PosXY, A>): MapGrid<A> =
        MapGrid.of(width, height, *entries)

    // ==================== get / set ====================
    @Test
    fun `get returns value at position`() {
        val g = gridOf(3, 3, PosXY(1, 1) to "X")
        assertEquals("X", g.get(PosXY(1, 1)))
        assertEquals("X", g[PosXY(1, 1)])
    }

    @Test
    fun `operator contains delegates to containsPos`() {
        val g = gridOf(3, 3, PosXY(1, 1) to "X")
        assertTrue(PosXY(1, 1) in g)
        assertFalse(PosXY(0, 0) in g)
    }

    @Test
    fun `get returns null for empty position`() {
        val g = gridOf(3, 3, PosXY(1, 1) to "X")
        assertNull(g.get(PosXY(0, 0)))
    }

    @Test
    fun `get returns null for out-of-bounds`() {
        val g = gridOf(3, 3, PosXY(1, 1) to "X")
        assertNull(g.get(PosXY(5, 5)))
    }

    @Test
    fun `set updates value at position`() {
        val g = gridOf(3, 3, PosXY(0, 0) to "A")
        val updated = g.set(PosXY(0, 0), "B")
        assertEquals("B", updated.get(PosXY(0, 0)))
    }

    @Test
    fun `set expands bounds for out-of-bounds`() {
        val g = gridOf(3, 3, PosXY(0, 0) to "A")
        val updated = g.set(PosXY(5, 5), "X")
        assertEquals("X", updated.get(PosXY(5, 5)))
        assertEquals("A", updated.get(PosXY(0, 0)))
    }

    // ==================== containsPos ====================
    @Test
    fun `containsPos for existing entry`() {
        val g = gridOf(3, 3, PosXY(0, 0) to "A", PosXY(2, 2) to "B")
        assertTrue(g.containsPos(PosXY(0, 0)))
        assertTrue(g.containsPos(PosXY(2, 2)))
    }

    @Test
    fun `containsPos for missing entry`() {
        val g = gridOf(3, 3, PosXY(1, 1) to "X")
        assertFalse(g.containsPos(PosXY(0, 0)))
    }

    @Test
    fun `containsPos outside bounds`() {
        val g = gridOf<String>(3, 3)
        assertFalse(g.containsPos(PosXY(3, 3)))
        assertFalse(g.containsPos(PosXY(-1, 0)))
    }

    // ==================== getOrElse ====================
    @Test
    fun `getOrElse returns value when present`() {
        val g = gridOf(3, 3, PosXY(1, 1) to "X")
        assertEquals("X", g.getOrElse(PosXY(1, 1), "default"))
    }

    @Test
    fun `getOrElse returns default when absent`() {
        val g = gridOf<String>(3, 3)
        assertEquals("default", g.getOrElse(PosXY(10, 10), "default"))
    }

    // ==================== isEqAt ====================
    @Test
    fun `isEqAt returns true when equal`() {
        val g = gridOf(3, 3, PosXY(1, 1) to "X")
        assertTrue(g.isEqAt(PosXY(1, 1), "X"))
    }

    @Test
    fun `isEqAt returns false when not equal`() {
        val g = gridOf(3, 3, PosXY(1, 1) to "X")
        assertFalse(g.isEqAt(PosXY(1, 1), "Y"))
    }

    @Test
    fun `isEqAt returns false when out of bounds`() {
        val g = gridOf(3, 3, PosXY(1, 1) to "X")
        assertFalse(g.isEqAt(PosXY(10, 10), "X"))
    }

    // ==================== allPos ====================
    @Test
    fun `allPos returns all positions with values`() {
        val g = gridOf(3, 3, PosXY(0, 0) to "A", PosXY(2, 2) to "B")
        val positions = g.allPos
        assertTrue(positions.contains(PosXY(0, 0)))
        assertTrue(positions.contains(PosXY(2, 2)))
        assertEquals(2, positions.size)
    }

    // ==================== sequence ====================
    @Test
    fun `sequence yields position-value pairs`() {
        val g = gridOf(3, 3, PosXY(0, 0) to "A", PosXY(1, 1) to "B")
        val pairs = g.sequence().toList()
        assertEquals(2, pairs.size)
        assertTrue(pairs.any { it.first == PosXY(0, 0) && it.second == "A" })
        assertTrue(pairs.any { it.first == PosXY(1, 1) && it.second == "B" })
    }

    // ==================== gridBox ====================
    @Test
    fun `gridBox returns correct box`() {
        val g = gridOf<String>(5, 3)
        val box = g.gridBox
        assertEquals(PosXY(0, 0), box.lb)
        assertEquals(PosXY(4, 2), box.ru)
    }

    // ==================== countOf ====================
    @Test
    fun `countOf counts matching values`() {
        val g = gridOf(3, 3,
            PosXY(0, 0) to 1, PosXY(1, 0) to 2,
            PosXY(2, 0) to 1, PosXY(0, 1) to 3
        )
        assertEquals(2, g.countOf { it == 1 })
        assertEquals(1, g.countOf { it == 2 })
        assertEquals(0, g.countOf { it == 99 })
    }

    // ==================== posOf ====================
    @Test
    fun `posOf finds first matching position`() {
        val g = gridOf(3, 3, PosXY(0, 0) to "A", PosXY(2, 1) to "B")
        assertEquals(PosXY(2, 1), g.posOf { it == "B" })
    }

    @Test
    fun `posOf returns null when not found`() {
        val g = gridOf(3, 3, PosXY(0, 0) to "A")
        assertNull(g.posOf { it == "Z" })
    }

    @Test
    fun `posOf value overload`() {
        val g = gridOf(3, 3, PosXY(1, 2) to "X")
        assertEquals(PosXY(1, 2), g.posOf("X"))
    }

    // ==================== allPosOf ====================
    @Test
    fun `allPosOf finds all matching positions`() {
        val g = gridOf(3, 3,
            PosXY(0, 0) to "A", PosXY(1, 1) to "B", PosXY(2, 2) to "A"
        )
        val positions = g.allPosOf { it == "A" }
        assertEquals(2, positions.size)
        assertTrue(positions.contains(PosXY(0, 0)))
        assertTrue(positions.contains(PosXY(2, 2)))
    }

    // ==================== filter ====================
    @Test
    fun `filter keeps matching values`() {
        val g = gridOf(3, 3,
            PosXY(0, 0) to 1, PosXY(1, 1) to 2, PosXY(2, 2) to 3
        )
        val filtered = g.filter { it > 1 }
        assertNull(filtered.get(PosXY(0, 0)))
        assertEquals(2, filtered.get(PosXY(1, 1)))
        assertEquals(3, filtered.get(PosXY(2, 2)))
    }

    // ==================== filterWithPos ====================
    @Test
    fun `filterWithPos uses position in predicate`() {
        val g = gridOf(3, 3,
            PosXY(0, 0) to "A", PosXY(1, 1) to "B", PosXY(2, 2) to "C"
        )
        val filtered = g.filterWithPos { pos, _ -> pos.x == pos.y }
        assertEquals(3, filtered.allPos.size)
    }

    // ==================== mkString ====================
    @Test
    fun `mkString default format`() {
        val g = gridOf(2, 2,
            PosXY(0, 0) to "A", PosXY(1, 0) to "B",
            PosXY(0, 1) to "C", PosXY(1, 1) to "D"
        )
        val result = g.mkString()
        assertEquals("AB\nCD", result)
    }

    @Test
    fun `mkString with custom mapping`() {
        val g = gridOf(2, 2,
            PosXY(0, 0) to 1, PosXY(1, 0) to 2,
            PosXY(0, 1) to 3, PosXY(1, 1) to 4
        )
        val result = g.mkString(mapf = { "[$it]" })
        assertEquals("[1][2]\n[3][4]", result)
    }

    @Test
    fun `asString equals mkString`() {
        val g = gridOf(2, 2,
            PosXY(0, 0) to "X", PosXY(1, 0) to "Y",
            PosXY(0, 1) to "Z", PosXY(1, 1) to "W"
        )
        assertEquals(g.mkString(), g.asString())
    }

    // ==================== map ====================
    @Test
    fun `map transforms all values`() {
        val g = gridOf(2, 2,
            PosXY(0, 0) to 1, PosXY(1, 0) to 2,
            PosXY(0, 1) to 3, PosXY(1, 1) to 4
        )
        val mapped = g.map { it * 10 }
        assertEquals(10, mapped.get(PosXY(0, 0)))
        assertEquals(20, mapped.get(PosXY(1, 0)))
        assertEquals(30, mapped.get(PosXY(0, 1)))
        assertEquals(40, mapped.get(PosXY(1, 1)))
    }

    // ==================== mapWithPos ====================
    @Test
    fun `mapWithPos uses position`() {
        val g = gridOf(2, 2,
            PosXY(0, 0) to "a", PosXY(1, 0) to "b",
            PosXY(0, 1) to "c", PosXY(1, 1) to "d"
        )
        val mapped = g.mapWithPos { pos, v -> "$v@${pos.x},${pos.y}" }
        assertEquals("a@0,0", mapped.get(PosXY(0, 0)))
        assertEquals("b@1,0", mapped.get(PosXY(1, 0)))
        assertEquals("c@0,1", mapped.get(PosXY(0, 1)))
        assertEquals("d@1,1", mapped.get(PosXY(1, 1)))
    }

    // ==================== transpose ====================
    @Test
    fun `transpose swaps dimensions`() {
        val g = gridOf(3, 2,
            PosXY(0, 0) to "A", PosXY(1, 0) to "B", PosXY(2, 0) to "C",
            PosXY(0, 1) to "D", PosXY(1, 1) to "E", PosXY(2, 1) to "F"
        )
        val t = g.transpose()
        assertEquals(2, t.width)
        assertEquals(3, t.height)
    }

    @Test
    fun `transpose swaps values`() {
        val g = gridOf(3, 2,
            PosXY(0, 0) to "A", PosXY(1, 0) to "B", PosXY(2, 0) to "C",
            PosXY(0, 1) to "D", PosXY(1, 1) to "E", PosXY(2, 1) to "F"
        )
        val t = g.transpose()
        assertEquals("A", t.get(PosXY(0, 0)))
        assertEquals("B", t.get(PosXY(0, 1)))
        assertEquals("D", t.get(PosXY(1, 0)))
        assertEquals("E", t.get(PosXY(1, 1)))
    }

    // ==================== mkString with gaps ====================
    @Test
    fun `mkString with gaps shows spaces`() {
        val g = gridOf(3, 3,
            PosXY(0, 0) to "A", PosXY(2, 2) to "B"
        )
        val result = g.mkString()
        assertEquals("A  \n   \n  B", result)
    }

    // ==================== mkString with custom separators ====================
    @Test
    fun `mkString with custom separators`() {
        val g = gridOf(2, 2,
            PosXY(0, 0) to "A", PosXY(1, 0) to "B",
            PosXY(0, 1) to "C", PosXY(1, 1) to "D"
        )
        val result = g.mkString(
            firstRow = "[",
            rowSep = "|",
            lastRow = "]",
            firstPos = "(",
            posSep = ",",
            lastPos = ")"
        )
        assertEquals("[(A,B)|(C,D)]", result)
    }
}
