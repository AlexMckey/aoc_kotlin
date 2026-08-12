package grid

import pos.PosXY
import kotlin.test.*
import org.junit.jupiter.api.Test

class ArrayGridTest {

    // ==================== Factory methods ====================
    @Test
    fun `of with init function`() {
        val g = ArrayGrid.of(3, 2) { x, y -> "${x},${y}" }
        assertEquals("0,0", g.rawGet(0, 0))
        assertEquals("1,0", g.rawGet(1, 0))
        assertEquals("2,0", g.rawGet(2, 0))
        assertEquals("0,1", g.rawGet(0, 1))
        assertEquals("1,1", g.rawGet(1, 1))
        assertEquals("2,1", g.rawGet(2, 1))
    }

    @Test
    fun `of with default value`() {
        val g = ArrayGrid.of(3, 2, "X")
        assertEquals("X", g.rawGet(0, 0))
        assertEquals("X", g.rawGet(2, 1))
    }

    @Test
    fun `of from single string with char parse`() {
        val g = ArrayGrid.of("123") { it.digitToInt() }
        assertEquals(3, g.width)
        assertEquals(1, g.height)
        assertEquals(1, g.rawGet(0, 0))
        assertEquals(3, g.rawGet(2, 0))
    }

    @Test
    fun `of from list of strings with char parse`() {
        val g = ArrayGrid.of(listOf("123", "456")) { it.digitToInt() }
        assertEquals(3, g.width)
        assertEquals(2, g.height)
        assertEquals(1, g.rawGet(0, 0))
        assertEquals(6, g.rawGet(2, 1))
    }

    // ==================== rawGet ====================
    @Test
    fun `rawGet returns value in bounds`() {
        val g = ArrayGrid.of(3, 3, 0)
        assertEquals(0, g.rawGet(1, 1))
    }

    @Test
    fun `rawGet returns null out of bounds`() {
        val g = ArrayGrid.of(3, 3, 0)
        assertNull(g.rawGet(3, 3))
        assertNull(g.rawGet(-1, 0))
    }

    // ==================== rawSet ====================
    @Test
    fun `rawSet returns new grid with updated value`() {
        val g = ArrayGrid.of(3, 3, 0)
        val updated = g.rawSet(1, 1, 42)
        assertEquals(42, updated.rawGet(1, 1))
        assertEquals(0, g.rawGet(1, 1))
    }

    @Test
    fun `rawSet does not mutate original`() {
        val g = ArrayGrid.of(2, 2, "A")
        val updated = g.rawSet(0, 0, "B")
        assertEquals("A", g.rawGet(0, 0))
        assertEquals("B", updated.rawGet(0, 0))
    }

    // ==================== rawContains ====================
    @Test
    fun `rawContains in bounds`() {
        val g = ArrayGrid.of(3, 3, 0)
        assertTrue(g.rawContains(0, 0))
        assertTrue(g.rawContains(2, 2))
    }

    @Test
    fun `rawContains out of bounds`() {
        val g = ArrayGrid.of(3, 3, 0)
        assertFalse(g.rawContains(3, 3))
        assertFalse(g.rawContains(-1, 0))
        assertFalse(g.rawContains(0, -1))
    }

    // ==================== map ====================
    @Test
    fun `map transforms all values`() {
        val g = ArrayGrid.of(2, 2) { x, y -> x + y }
        val mapped = g.map { it * 10 }
        assertEquals(0, mapped.rawGet(0, 0))
        assertEquals(10, mapped.rawGet(1, 0))
        assertEquals(10, mapped.rawGet(0, 1))
        assertEquals(20, mapped.rawGet(1, 1))
    }

    // ==================== mapWithPos ====================
    @Test
    fun `mapWithPos uses position`() {
        val g = ArrayGrid.of(2, 2, 0)
        val mapped = g.mapWithPos { pos, _ -> "${pos.x},${pos.y}" }
        assertEquals("0,0", mapped.rawGet(0, 0))
        assertEquals("1,0", mapped.rawGet(1, 0))
        assertEquals("0,1", mapped.rawGet(0, 1))
        assertEquals("1,1", mapped.rawGet(1, 1))
    }

    // ==================== transpose ====================
    @Test
    fun `transpose swaps dimensions`() {
        val g = ArrayGrid.of(3, 2) { x, y -> x + y * 10 }
        val t = g.transpose()
        assertEquals(2, t.width)
        assertEquals(3, t.height)
    }

    @Test
    fun `transpose swaps values`() {
        val g = ArrayGrid.of(3, 2) { x, y -> x + y * 10 }
        val t = g.transpose()
        assertEquals(g.rawGet(1, 0), t.rawGet(0, 1))
        assertEquals(g.rawGet(2, 1), t.rawGet(1, 2))
    }

    @Test
    fun `double transpose returns original layout`() {
        val g = ArrayGrid.of(3, 2) { x, y -> x + y * 10 }
        val tt = g.transpose().transpose()
        assertEquals(g.width, tt.width)
        assertEquals(g.height, tt.height)
        for (y in 0 until g.height)
            for (x in 0 until g.width)
                assertEquals(g.rawGet(x, y), tt.rawGet(x, y))
    }

    // ==================== countOf ====================
    @Test
    fun `countOf counts matching`() {
        val g = ArrayGrid.of(3, 3) { x, y -> (x + y) % 2 }
        assertEquals(5, g.countOf { it == 0 })
        assertEquals(4, g.countOf { it == 1 })
    }

    // ==================== posOf ====================
    @Test
    fun `posOf finds first match`() {
        val g = ArrayGrid.of(3, 3) { x, y -> x + y * 10 }
        assertEquals(PosXY(1, 1), g.posOf { it == 11 })
    }

    @Test
    fun `posOf returns null when not found`() {
        val g = ArrayGrid.of(3, 3, 0)
        assertNull(g.posOf { it == 99 })
    }

    // ==================== allPosOf ====================
    @Test
    fun `allPosOf finds all matches`() {
        val g = ArrayGrid.of(3, 3) { x, y -> (x + y) % 2 }
        val zeros = g.allPosOf { it == 0 }
        assertEquals(5, zeros.size)
    }

    // ==================== toString ====================
    @Test
    fun `toString produces grid string`() {
        val g = ArrayGrid.of(2, 2) { x, y -> if (x == y) "X" else "." }
        assertEquals("X.\n.X", g.toString())
    }

    // ==================== get / set (PosXY-based) ====================
    @Test
    fun `get returns value at position`() {
        val g = ArrayGrid.of(3, 3) { x, y -> "${x},${y}" }
        assertEquals("1,1", g.get(PosXY(1, 1)))
    }

    @Test
    fun `get returns null for out-of-bounds`() {
        val g = ArrayGrid.of(3, 3, 0)
        assertNull(g.get(PosXY(5, 5)))
    }

    @Test
    fun `set updates value at position`() {
        val g = ArrayGrid.of(3, 3, 0)
        val updated = g.set(PosXY(1, 1), 42)
        assertEquals(42, updated.get(PosXY(1, 1)))
    }

    @Test
    fun `set ignores out-of-bounds`() {
        val g = ArrayGrid.of(3, 3, 0)
        val updated = g.set(PosXY(10, 10), 42)
        assertSame(g, updated)
    }

    // ==================== containsPos ====================
    @Test
    fun `containsPos inside bounds`() {
        val g = ArrayGrid.of(3, 3, 0)
        assertTrue(g.containsPos(PosXY(0, 0)))
        assertTrue(g.containsPos(PosXY(2, 2)))
    }

    @Test
    fun `containsPos outside bounds`() {
        val g = ArrayGrid.of(3, 3, 0)
        assertFalse(g.containsPos(PosXY(3, 3)))
        assertFalse(g.containsPos(PosXY(-1, 0)))
    }

    // ==================== getOrElse ====================
    @Test
    fun `getOrElse returns value when present`() {
        val g = ArrayGrid.of(3, 3) { x, y -> x + y }
        assertEquals(2, g.getOrElse(PosXY(1, 1), 99))
    }

    @Test
    fun `getOrElse returns default when out-of-bounds`() {
        val g = ArrayGrid.of(3, 3, 0)
        assertEquals(99, g.getOrElse(PosXY(10, 10), 99))
    }

    // ==================== isEqAt ====================
    @Test
    fun `isEqAt returns true when equal`() {
        val g = ArrayGrid.of(3, 3) { x, y -> x + y }
        assertTrue(g.isEqAt(PosXY(1, 1), 2))
    }

    @Test
    fun `isEqAt returns false when not equal`() {
        val g = ArrayGrid.of(3, 3) { x, y -> x + y }
        assertFalse(g.isEqAt(PosXY(1, 1), 99))
    }

    @Test
    fun `isEqAt returns false when out of bounds`() {
        val g = ArrayGrid.of(3, 3, 0)
        assertFalse(g.isEqAt(PosXY(10, 10), 0))
    }

    // ==================== allPos ====================
    @Test
    fun `allPos returns all positions`() {
        val g = ArrayGrid.of(2, 2, 0)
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
        val g = ArrayGrid.of(2, 2) { x, y -> x + y * 10 }
        val pairs = g.sequence().toList()
        assertEquals(4, pairs.size)
        assertTrue(pairs.any { it.first == PosXY(0, 0) && it.second == 0 })
        assertTrue(pairs.any { it.first == PosXY(1, 0) && it.second == 1 })
        assertTrue(pairs.any { it.first == PosXY(0, 1) && it.second == 10 })
        assertTrue(pairs.any { it.first == PosXY(1, 1) && it.second == 11 })
    }

    // ==================== gridBox ====================
    @Test
    fun `gridBox returns correct box`() {
        val g = ArrayGrid.of(5, 3, 0)
        val box = g.gridBox
        assertEquals(PosXY(0, 0), box.lb)
        assertEquals(PosXY(4, 2), box.ru)
    }

    // ==================== filter ====================
    @Test
    fun `filter keeps matching values`() {
        val g = ArrayGrid.of(3, 3) { x, y -> (x + y) % 2 }
        val filtered = g.filter { it == 0 }
        assertEquals(5, filtered.allPos.size)
        assertEquals(0, filtered.get(PosXY(0, 0)))
        assertEquals(0, filtered.get(PosXY(2, 0)))
        assertNull(filtered.get(PosXY(1, 0)))
    }

    // ==================== filterWithPos ====================
    @Test
    fun `filterWithPos uses position in predicate`() {
        val g = ArrayGrid.of(3, 3) { x, y -> x + y }
        val filtered = g.filterWithPos { pos, _ -> pos.x == pos.y }
        assertEquals(3, filtered.allPos.size)
        assertEquals(0, filtered.get(PosXY(0, 0)))
        assertEquals(2, filtered.get(PosXY(1, 1)))
        assertEquals(4, filtered.get(PosXY(2, 2)))
    }

    // ==================== mkString ====================
    @Test
    fun `mkString default format`() {
        val g = ArrayGrid.of(2, 2) { x, y -> if (x == y) "X" else "." }
        assertEquals("X.\n.X", g.mkString())
    }

    @Test
    fun `mkString with custom mapping`() {
        val g = ArrayGrid.of(2, 2) { x, y -> x + y }
        val result = g.mkString(mapf = { "[$it]" })
        assertEquals("[0][1]\n[1][2]", result)
    }
}
