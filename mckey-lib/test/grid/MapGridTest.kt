package grid

import pos.PosXY
import kotlin.test.*
import org.junit.jupiter.api.Test

class MapGridTest {

    // ==================== Factory methods ====================
    @Test
    fun `of with entries`() {
        val g = MapGrid.of(5, 5,
            PosXY(0, 0) to "A",
            PosXY(2, 3) to "B"
        )
        assertEquals("A", g.rawGet(0, 0))
        assertEquals("B", g.rawGet(2, 3))
        assertNull(g.rawGet(1, 1))
    }

    @Test
    fun `of with auto-bounds from entries`() {
        val g = MapGrid.of(
            PosXY(0, 0) to "A",
            PosXY(2, 3) to "B"
        )
        assertEquals(3, g.width)
        assertEquals(4, g.height)
        assertEquals("A", g.rawGet(0, 0))
        assertEquals("B", g.rawGet(2, 3))
    }

    @Test
    fun `of with positions and single value`() {
        val positions = listOf(PosXY(0, 0), PosXY(1, 1), PosXY(2, 2))
        val g = MapGrid.of(positions, "X")
        assertEquals(3, g.width)
        assertEquals(3, g.height)
        assertEquals("X", g.rawGet(0, 0))
        assertEquals("X", g.rawGet(1, 1))
        assertEquals("X", g.rawGet(2, 2))
        assertNull(g.rawGet(1, 0))
    }

    @Test
    fun `empty creates grid with no entries`() {
        val g = MapGrid.empty<String>(5, 5)
        assertTrue(g.isEmpty())
        assertEquals(0, g.size)
        assertNull(g.rawGet(0, 0))
    }

    // ==================== rawGet ====================
    @Test
    fun `rawGet returns value for existing entry`() {
        val g = MapGrid.of(3, 3, PosXY(1, 1) to 42)
        assertEquals(42, g.rawGet(1, 1))
    }

    @Test
    fun `rawGet returns null for missing entry`() {
        val g = MapGrid.of(3, 3, PosXY(1, 1) to 42)
        assertNull(g.rawGet(0, 0))
    }

    // ==================== rawSet ====================
    @Test
    fun `rawSet adds new entry`() {
        val g = MapGrid.empty<Int>(3, 3)
        val updated = g.rawSet(1, 1, 42)
        assertEquals(42, updated.rawGet(1, 1))
    }

    @Test
    fun `rawSet does not mutate original`() {
        val g = MapGrid.of(3, 3, PosXY(0, 0) to "A")
        val updated = g.rawSet(1, 1, "B") as MapGrid<String>
        assertEquals(1, g.size)
        assertEquals(2, updated.size)
    }

    // ==================== rawContains ====================
    @Test
    fun `rawContains checks map entries`() {
        val g = MapGrid.of(3, 3, PosXY(1, 1) to "X")
        assertTrue(g.rawContains(1, 1))
        assertFalse(g.rawContains(0, 0))
        assertFalse(g.rawContains(3, 3))
        assertFalse(g.rawContains(-1, 0))
    }

    // ==================== size and isEmpty ====================
    @Test
    fun `size returns entry count`() {
        val g = MapGrid.of(5, 5,
            PosXY(0, 0) to "A", PosXY(1, 1) to "B", PosXY(2, 2) to "C"
        )
        assertEquals(3, g.size)
    }

    @Test
    fun `isEmpty for empty grid`() {
        val g = MapGrid.empty<Int>(3, 3)
        assertTrue(g.isEmpty())
    }

    @Test
    fun `isEmpty for non-empty grid`() {
        val g = MapGrid.of(3, 3, PosXY(0, 0) to 1)
        assertFalse(g.isEmpty())
    }

    // ==================== allPos ====================
    @Test
    fun `allPos returns only positions with values`() {
        val g = MapGrid.of(5, 5,
            PosXY(0, 0) to "A", PosXY(4, 4) to "B"
        )
        val positions = g.allPos
        assertEquals(2, positions.size)
        assertTrue(positions.contains(PosXY(0, 0)))
        assertTrue(positions.contains(PosXY(4, 4)))
    }

    // ==================== sequence ====================
    @Test
    fun `sequence yields all entries`() {
        val g = MapGrid.of(3, 3,
            PosXY(0, 0) to "A", PosXY(1, 1) to "B"
        )
        val pairs = g.sequence().toList()
        assertEquals(2, pairs.size)
    }

    // ==================== map ====================
    @Test
    fun `map transforms values`() {
        val g = MapGrid.of(3, 3,
            PosXY(0, 0) to 1, PosXY(1, 1) to 2
        )
        val mapped = g.map { it * 10 }
        assertEquals(10, mapped.rawGet(0, 0))
        assertEquals(20, mapped.rawGet(1, 1))
    }

    // ==================== mapWithPos ====================
    @Test
    fun `mapWithPos uses position`() {
        val g = MapGrid.of(3, 3,
            PosXY(0, 0) to "a", PosXY(1, 1) to "b"
        )
        val mapped = g.mapWithPos { pos, v -> "$v@${pos.x},${pos.y}" }
        assertEquals("a@0,0", mapped.rawGet(0, 0))
        assertEquals("b@1,1", mapped.rawGet(1, 1))
    }

    // ==================== transpose ====================
    @Test
    fun `transpose swaps coordinates`() {
        val g = MapGrid.of(5, 3,
            PosXY(1, 0) to "A", PosXY(0, 2) to "B"
        )
        val t = g.transpose()
        assertEquals(3, t.width)
        assertEquals(5, t.height)
        assertEquals("A", t.rawGet(0, 1))
        assertEquals("B", t.rawGet(2, 0))
    }

    // ==================== countOf ====================
    @Test
    fun `countOf counts matching values`() {
        val g = MapGrid.of(5, 5,
            PosXY(0, 0) to 1, PosXY(1, 1) to 2, PosXY(2, 2) to 1
        )
        assertEquals(2, g.countOf { it == 1 })
        assertEquals(1, g.countOf { it == 2 })
    }

    // ==================== posOf ====================
    @Test
    fun `posOf finds matching position`() {
        val g = MapGrid.of(5, 5,
            PosXY(0, 0) to "A", PosXY(3, 4) to "B"
        )
        assertEquals(PosXY(3, 4), g.posOf { it == "B" })
    }

    @Test
    fun `posOf returns null when not found`() {
        val g = MapGrid.of(3, 3, PosXY(0, 0) to "A")
        assertNull(g.posOf { it == "Z" })
    }

    // ==================== allPosOf ====================
    @Test
    fun `allPosOf finds all matching positions`() {
        val g = MapGrid.of(5, 5,
            PosXY(0, 0) to "X", PosXY(1, 1) to "Y", PosXY(2, 2) to "X"
        )
        val positions = g.allPosOf { it == "X" }
        assertEquals(2, positions.size)
        assertTrue(positions.contains(PosXY(0, 0)))
        assertTrue(positions.contains(PosXY(2, 2)))
    }

    // ==================== filter ====================
    @Test
    fun `filter keeps matching values`() {
        val g = MapGrid.of(5, 5,
            PosXY(0, 0) to 1, PosXY(1, 1) to 5, PosXY(2, 2) to 3
        )
        val filtered = g.filter { it > 2 }
        assertEquals(2, filtered.size)
        assertNull(filtered.rawGet(0, 0))
        assertEquals(5, filtered.rawGet(1, 1))
        assertEquals(3, filtered.rawGet(2, 2))
    }

    // ==================== filterWithPos ====================
    @Test
    fun `filterWithPos uses position in predicate`() {
        val g = MapGrid.of(5, 5,
            PosXY(0, 0) to "A", PosXY(1, 1) to "B", PosXY(0, 2) to "C"
        )
        val filtered = g.filterWithPos { pos, _ -> pos.x == 0 }
        assertEquals(2, filtered.size)
        assertEquals("A", filtered.rawGet(0, 0))
        assertEquals("C", filtered.rawGet(0, 2))
    }

    // ==================== toString ====================
    @Test
    fun `toString produces grid string`() {
        val g = MapGrid.of(2, 2,
            PosXY(0, 0) to "X", PosXY(1, 0) to "Y",
            PosXY(0, 1) to "Z", PosXY(1, 1) to "W"
        )
        assertEquals("XY\nZW", g.toString())
    }

    // ==================== get / set (PosXY-based) ====================
    @Test
    fun `get returns value at position`() {
        val g = MapGrid.of(3, 3, PosXY(1, 1) to "X")
        assertEquals("X", g.get(PosXY(1, 1)))
    }

    @Test
    fun `get returns null for empty position`() {
        val g = MapGrid.of(3, 3, PosXY(1, 1) to "X")
        assertNull(g.get(PosXY(0, 0)))
    }

    @Test
    fun `get returns null for out-of-bounds`() {
        val g = MapGrid.of(3, 3, PosXY(1, 1) to "X")
        assertNull(g.get(PosXY(5, 5)))
    }

    @Test
    fun `set updates value at position`() {
        val g = MapGrid.of(3, 3, PosXY(0, 0) to "A")
        val updated = g.set(PosXY(0, 0), "B")
        assertEquals("B", updated.get(PosXY(0, 0)))
    }

    @Test
    fun `set expands into negative coordinates`() {
        val g = MapGrid.of(3, 3, PosXY(0, 0) to "A")
        val updated = g.set(PosXY(-2, -1), "X")
        assertEquals("X", updated.rawGet(-2, -1))
        assertEquals("A", updated.rawGet(0, 0))
        assertEquals(PosXY(-2, -1), updated.gridBox.lb)
        assertEquals(PosXY(2, 2), updated.gridBox.ru)
        assertEquals(5, updated.width)
        assertEquals(4, updated.height)
    }

    @Test
    fun `set adds new entry within bounds`() {
        val g = MapGrid.empty<String>(3, 3)
        val updated = g.set(PosXY(1, 1), "X")
        assertEquals("X", updated.rawGet(1, 1))
    }

    @Test
    fun `set expands bounds for out-of-bounds position`() {
        val g = MapGrid.of(3, 3, PosXY(0, 0) to "A")
        val updated = g.set(PosXY(5, 4), "X")
        assertEquals(6, updated.width)
        assertEquals(5, updated.height)
        assertEquals("X", updated.rawGet(5, 4))
        assertEquals("A", updated.rawGet(0, 0))
    }

    @Test
    fun `of auto-bounds supports negative coordinates`() {
        val g = MapGrid.of(
            PosXY(-1, -2) to "A",
            PosXY(1, 1) to "B"
        )
        assertEquals(PosXY(-1, -2), g.gridBox.lb)
        assertEquals(PosXY(1, 1), g.gridBox.ru)
        assertEquals(3, g.width)
        assertEquals(4, g.height)
        assertEquals("A", g[PosXY(-1, -2)])
    }

    @Test
    fun `operator get and contains`() {
        val g = MapGrid.of(3, 3, PosXY(1, 1) to "X")
        assertEquals("X", g[PosXY(1, 1)])
        assertTrue(PosXY(1, 1) in g)
        assertFalse(PosXY(0, 0) in g)
    }

    @Test
    fun `cellDefault returned by get for missing cells`() {
        val g = MapGrid.of(3, 3, PosXY(0, 0) to '#').withDefault('.')
        assertEquals('#', g[PosXY(0, 0)])
        assertEquals('.', g[PosXY(1, 1)])
        assertFalse(g.containsPos(PosXY(1, 1)))
    }

    @Test
    fun `ofChars skips characters and keeps full box`() {
        val g = MapGrid.ofChars(
            """
            #.#
            ...
            .#.
            """.trimIndent()
        )
        assertEquals(3, g.width)
        assertEquals(3, g.height)
        assertEquals(3, g.size)
        assertEquals('#', g[PosXY(0, 0)])
        assertNull(g.rawGet(1, 0))
        assertFalse(g.containsPos(PosXY(1, 0)))
    }

    @Test
    fun `near returns in-map neighbors only`() {
        val g = MapGrid.of(
            PosXY(0, 0) to 1,
            PosXY(1, 0) to 1,
            PosXY(0, 1) to 1
        )
        val n = g.neighbors(PosXY(0, 0))
        assertEquals(2, n.size)
        assertTrue(n.contains(PosXY(1, 0)))
        assertTrue(n.contains(PosXY(0, 1)))
    }

    @Test
    fun `near filter excludes walls`() {
        val g = MapGrid.ofChars("#.\n..", skip = emptySet())
        val open = g.near { grid, _, to -> grid[to] != '#' }
        val n = open(PosXY(1, 0))
        assertTrue(PosXY(0, 0) !in n)
        assertTrue(PosXY(1, 1) in n)
    }

    // ==================== containsPos ====================
    @Test
    fun `containsPos for existing entry`() {
        val g = MapGrid.of(3, 3, PosXY(1, 1) to "X")
        assertTrue(g.containsPos(PosXY(1, 1)))
    }

    @Test
    fun `containsPos for missing entry`() {
        val g = MapGrid.of(3, 3, PosXY(1, 1) to "X")
        assertFalse(g.containsPos(PosXY(0, 0)))
    }

    @Test
    fun `containsPos outside bounds`() {
        val g = MapGrid.of<String>(3, 3)
        assertFalse(g.containsPos(PosXY(3, 3)))
        assertFalse(g.containsPos(PosXY(-1, 0)))
    }

    // ==================== getOrElse ====================
    @Test
    fun `getOrElse returns value when present`() {
        val g = MapGrid.of(3, 3, PosXY(1, 1) to "X")
        assertEquals("X", g.getOrElse(PosXY(1, 1), "default"))
    }

    @Test
    fun `getOrElse returns default when absent`() {
        val g = MapGrid.of<String>(3, 3)
        assertEquals("default", g.getOrElse(PosXY(1, 1), "default"))
    }

    // ==================== isEqAt ====================
    @Test
    fun `isEqAt returns true when equal`() {
        val g = MapGrid.of(3, 3, PosXY(1, 1) to "X")
        assertTrue(g.isEqAt(PosXY(1, 1), "X"))
    }

    @Test
    fun `isEqAt returns false when not equal`() {
        val g = MapGrid.of(3, 3, PosXY(1, 1) to "X")
        assertFalse(g.isEqAt(PosXY(1, 1), "Y"))
    }

    @Test
    fun `isEqAt returns false when out of bounds`() {
        val g = MapGrid.of(3, 3, PosXY(1, 1) to "X")
        assertFalse(g.isEqAt(PosXY(10, 10), "X"))
    }

    // ==================== gridBox ====================
    @Test
    fun `gridBox returns correct box`() {
        val g = MapGrid.of<String>(5, 3)
        val box = g.gridBox
        assertEquals(PosXY(0, 0), box.lb)
        assertEquals(PosXY(4, 2), box.ru)
    }

    // ==================== mkString ====================
    @Test
    fun `mkString with gaps shows spaces`() {
        val g = MapGrid.of(3, 3,
            PosXY(0, 0) to "A", PosXY(2, 2) to "B"
        )
        val result = g.mkString()
        assertEquals("A  \n   \n  B", result)
    }

    @Test
    fun `mkString with custom mapping`() {
        val g = MapGrid.of(2, 2,
            PosXY(0, 0) to 1, PosXY(1, 1) to 2
        )
        val result = g.mkString(mapf = { "[$it]" })
        assertEquals("[1] \n [2]", result)
    }
}
