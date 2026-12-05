package grid

import pos.PosXY
import kotlin.test.*
import org.junit.jupiter.api.Test

class BoardTest {

    // ==================== Factory methods ====================
    @Test
    fun `of from lines`() {
        val g = Board.of(listOf("ABC", "DEF"))
        assertEquals(3, g.width)
        assertEquals(2, g.height)
        assertEquals('A', g.rawGet(0, 0))
        assertEquals('F', g.rawGet(2, 1))
    }

    @Test
    fun `of from single string`() {
        val g = Board.of("ABC")
        assertEquals(3, g.width)
        assertEquals(1, g.height)
        assertEquals('A', g.rawGet(0, 0))
        assertEquals('C', g.rawGet(2, 0))
    }

    @Test
    fun `of from empty list`() {
        val g = Board.of(emptyList())
        assertEquals(0, g.width)
        assertEquals(0, g.height)
    }

    // ==================== Extension functions ====================
    @Test
    fun `asBoard from string`() {
        val g = "AB\nCD".asBoard()
        assertEquals(2, g.width)
        assertEquals(2, g.height)
        assertEquals('A', g.rawGet(0, 0))
        assertEquals('D', g.rawGet(1, 1))
    }

    // ==================== rawGet ====================
    @Test
    fun `rawGet returns char in bounds`() {
        val g = "ABC".asBoard()
        assertEquals('B', g.rawGet(1, 0))
    }

    @Test
    fun `rawGet returns null out of bounds`() {
        val g = "AB".asBoard()
        assertNull(g.rawGet(2, 0))
        assertNull(g.rawGet(0, 1))
    }

    // ==================== rawSet ====================
    @Test
    fun `rawSet returns new grid`() {
        val g = "AB\nCD".asBoard()
        val updated = g.rawSet(0, 0, 'X')
        assertEquals('X', updated.rawGet(0, 0))
        assertEquals('A', g.rawGet(0, 0))
    }

    // ==================== mapChar ====================
    @Test
    fun `mapChar transforms characters`() {
        val g = "abc".asBoard()
        val upper = g.mapChar { it.uppercaseChar() }
        assertEquals('A', upper.rawGet(0, 0))
        assertEquals('B', upper.rawGet(1, 0))
        assertEquals('C', upper.rawGet(2, 0))
    }

    @Test
    fun `mapChar returns Board`() {
        val g = "abc".asBoard()
        val mapped: Board = g.mapChar { it }
        assertEquals("abc", mapped.toString())
    }

    // ==================== countChar ====================
    @Test
    fun `countChar counts occurrences`() {
        val g = "AABCA".asBoard()
        assertEquals(3, g.countChar('A'))
        assertEquals(1, g.countChar('B'))
        assertEquals(1, g.countChar('C'))
        assertEquals(0, g.countChar('Z'))
    }

    // ==================== allPosOfChar ====================
    @Test
    fun `allPosOfChar finds all positions`() {
        val g = "ABA\nBAB".asBoard()
        val aPositions = g.allPosOfChar('A')
        assertEquals(3, aPositions.size)
        assertTrue(aPositions.contains(PosXY(0, 0)))
        assertTrue(aPositions.contains(PosXY(2, 0)))
        assertTrue(aPositions.contains(PosXY(1, 1)))
    }

    @Test
    fun `allPosOfChar returns empty for missing char`() {
        val g = "ABC".asBoard()
        assertTrue(g.allPosOfChar('Z').isEmpty())
    }

    // ==================== posOfChar ====================
    @Test
    fun `posOfChar finds first position`() {
        val g = "ABC".asBoard()
        assertEquals(PosXY(1, 0), g.posOfChar('B'))
    }

    @Test
    fun `posOfChar returns null for missing char`() {
        val g = "ABC".asBoard()
        assertNull(g.posOfChar('Z'))
    }

    // ==================== transpose ====================
    @Test
    fun `transpose swaps dimensions`() {
        val g = "ABC\nDEF".asBoard()
        val t = g.transpose()
        assertEquals(2, t.width)
        assertEquals(3, t.height)
    }

    @Test
    fun `transpose swaps values`() {
        val g = "AB\nCD".asBoard()
        val t = g.transpose()
        assertEquals('A', t.rawGet(0, 0))
        assertEquals('B', t.rawGet(0, 1))
        assertEquals('C', t.rawGet(1, 0))
        assertEquals('D', t.rawGet(1, 1))
    }

    @Test
    fun `double transpose returns original`() {
        val g = "ABC\nDEF".asBoard()
        val tt = g.transpose().transpose()
        assertEquals(g.width, tt.width)
        assertEquals(g.height, tt.height)
        for (y in 0 until g.height)
            for (x in 0 until g.width)
                assertEquals(g.rawGet(x, y), tt.rawGet(x, y))
    }

    // ==================== countOf ====================
    @Test
    fun `countOf with predicate`() {
        val g = "aAbBcC".asBoard()
        assertEquals(3, g.countOf { it.isUpperCase() })
        assertEquals(3, g.countOf { it.isLowerCase() })
    }

    // ==================== posOf ====================
    @Test
    fun `posOf with predicate`() {
        val g = "abcXdef".asBoard()
        assertEquals(PosXY(3, 0), g.posOf { it == 'X' })
    }

    // ==================== allPosOf ====================
    @Test
    fun `allPosOf with predicate`() {
        val g = "a1b2c3".asBoard()
        val digits = g.allPosOf { it.isDigit() }
        assertEquals(3, digits.size)
        assertTrue(digits.contains(PosXY(1, 0)))
        assertTrue(digits.contains(PosXY(3, 0)))
        assertTrue(digits.contains(PosXY(5, 0)))
    }

    // ==================== toString ====================
    @Test
    fun `toString produces grid string`() {
        val g = "AB\nCD".asBoard()
        assertEquals("AB\nCD", g.toString())
    }

    // ==================== rawContains ====================
    @Test
    fun `rawContains in bounds`() {
        val g = "ABC\nDEF".asBoard()
        assertTrue(g.rawContains(0, 0))
        assertTrue(g.rawContains(2, 1))
    }

    @Test
    fun `rawContains out of bounds`() {
        val g = "ABC\nDEF".asBoard()
        assertFalse(g.rawContains(3, 0))
        assertFalse(g.rawContains(0, 2))
        assertFalse(g.rawContains(-1, 0))
    }

    // ==================== map (returns ArrayGrid) ====================
    @Test
    fun `map transforms chars to other type`() {
        val g = "ab\ncd".asBoard()
        val mapped = g.map { it.uppercaseChar() }
        assertEquals('A', mapped.rawGet(0, 0))
        assertEquals('B', mapped.rawGet(1, 0))
        assertEquals('C', mapped.rawGet(0, 1))
        assertEquals('D', mapped.rawGet(1, 1))
    }

    // ==================== mapWithPos (returns ArrayGrid) ====================
    @Test
    fun `mapWithPos uses position`() {
        val g = "ab\ncd".asBoard()
        val mapped = g.mapWithPos { pos, _ -> "${pos.x},${pos.y}" }
        assertEquals("0,0", mapped.rawGet(0, 0))
        assertEquals("1,0", mapped.rawGet(1, 0))
        assertEquals("0,1", mapped.rawGet(0, 1))
        assertEquals("1,1", mapped.rawGet(1, 1))
    }

    // ==================== get / set (PosXY-based) ====================
    @Test
    fun `get returns value at position`() {
        val g = "ABC\nDEF".asBoard()
        assertEquals('B', g.get(PosXY(1, 0)))
    }

    @Test
    fun `get returns null for out-of-bounds`() {
        val g = "ABC".asBoard()
        assertNull(g.get(PosXY(5, 5)))
    }

    @Test
    fun `set updates value at position`() {
        val g = "AB\nCD".asBoard()
        val updated = g.set(PosXY(0, 0), 'X')
        assertEquals('X', updated.get(PosXY(0, 0)))
    }

    @Test
    fun `set ignores out-of-bounds`() {
        val g = "AB".asBoard()
        val updated = g.set(PosXY(10, 10), 'X')
        assertSame(g, updated)
    }

    // ==================== containsPos ====================
    @Test
    fun `containsPos inside bounds`() {
        val g = "ABC\nDEF".asBoard()
        assertTrue(g.containsPos(PosXY(0, 0)))
        assertTrue(g.containsPos(PosXY(2, 1)))
    }

    @Test
    fun `containsPos outside bounds`() {
        val g = "ABC\nDEF".asBoard()
        assertFalse(g.containsPos(PosXY(3, 0)))
        assertFalse(g.containsPos(PosXY(-1, 0)))
    }

    // ==================== getOrElse ====================
    @Test
    fun `getOrElse returns value when present`() {
        val g = "ABC".asBoard()
        assertEquals('B', g.getOrElse(PosXY(1, 0), 'Z'))
    }

    @Test
    fun `getOrElse returns default when out-of-bounds`() {
        val g = "ABC".asBoard()
        assertEquals('Z', g.getOrElse(PosXY(10, 10), 'Z'))
    }

    // ==================== isEqAt ====================
    @Test
    fun `isEqAt returns true when equal`() {
        val g = "ABC".asBoard()
        assertTrue(g.isEqAt(PosXY(1, 0), 'B'))
    }

    @Test
    fun `isEqAt returns false when not equal`() {
        val g = "ABC".asBoard()
        assertFalse(g.isEqAt(PosXY(1, 0), 'X'))
    }

    @Test
    fun `isEqAt returns false when out of bounds`() {
        val g = "ABC".asBoard()
        assertFalse(g.isEqAt(PosXY(10, 10), 'A'))
    }

    // ==================== allPos ====================
    @Test
    fun `allPos returns all positions`() {
        val g = "AB\nCD".asBoard()
        val positions = g.allPos
        assertEquals(4, positions.size)
        assertTrue(positions.contains(PosXY(0, 0)))
        assertTrue(positions.contains(PosXY(1, 0)))
        assertTrue(positions.contains(PosXY(0, 1)))
        assertTrue(positions.contains(PosXY(1, 1)))
    }

    // ==================== sequence ====================
    @Test
    fun `sequence yields position-value pairs`() {
        val g = "AB\nCD".asBoard()
        val pairs = g.sequence().toList()
        assertEquals(4, pairs.size)
        assertTrue(pairs.any { it.first == PosXY(0, 0) && it.second == 'A' })
        assertTrue(pairs.any { it.first == PosXY(1, 0) && it.second == 'B' })
        assertTrue(pairs.any { it.first == PosXY(0, 1) && it.second == 'C' })
        assertTrue(pairs.any { it.first == PosXY(1, 1) && it.second == 'D' })
    }

    // ==================== gridBox ====================
    @Test
    fun `gridBox returns correct box`() {
        val g = "ABCDE\nFGHIJ".asBoard()
        val box = g.gridBox
        assertEquals(PosXY(0, 0), box.lb)
        assertEquals(PosXY(4, 1), box.ru)
    }

    // ==================== operators / near / toMapGrid ====================
    @Test
    fun `operator get and contains`() {
        val g = "AB\nCD".asBoard()
        assertEquals('A', g[PosXY(0, 0)])
        assertTrue(PosXY(1, 1) in g)
        assertFalse(PosXY(2, 0) in g)
    }

    @Test
    fun `near clips to bounds`() {
        val g = "AB\nCD".asBoard()
        val n = g.neighbors(PosXY(0, 0))
        assertEquals(2, n.size)
        assertTrue(n.contains(PosXY(1, 0)))
        assertTrue(n.contains(PosXY(0, 1)))
    }

    @Test
    fun `toMapGrid skips dots`() {
        val g = "#.#\n...".asBoard()
        val m = g.toMapGrid()
        assertEquals(2, m.size)
        assertEquals('#', m[PosXY(0, 0)])
        assertEquals('#', m[PosXY(2, 0)])
        assertFalse(m.containsPos(PosXY(1, 0)))
        assertEquals(3, m.width)
        assertEquals(2, m.height)
    }

    // ==================== filter ====================
    @Test
    fun `filter keeps matching values`() {
        val g = "aAbBcC".asBoard()
        val filtered = g.filter { it.isUpperCase() }
        assertEquals(3, filtered.allPos.size)
        assertEquals('A', filtered.get(PosXY(1, 0)))
        assertEquals('B', filtered.get(PosXY(3, 0)))
        assertEquals('C', filtered.get(PosXY(5, 0)))
    }

    // ==================== filterWithPos ====================
    @Test
    fun `filterWithPos uses position in predicate`() {
        val g = "ABC\nDEF".asBoard()
        val filtered = g.filterWithPos { pos, _ -> pos.y == 0 }
        assertEquals(3, filtered.allPos.size)
        assertEquals('A', filtered.get(PosXY(0, 0)))
        assertEquals('B', filtered.get(PosXY(1, 0)))
        assertEquals('C', filtered.get(PosXY(2, 0)))
    }
}
