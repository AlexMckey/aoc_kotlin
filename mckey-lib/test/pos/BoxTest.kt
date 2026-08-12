package pos

import kotlin.test.*
import org.junit.jupiter.api.Test

class BoxTest {

    // ==================== Construction ====================
    @Test
    fun `Box normalizes corners`() {
        val box1 = Box(PosXY(5, 5), PosXY(0, 0))
        assertEquals(PosXY(0, 0), box1.lb)
        assertEquals(PosXY(5, 5), box1.ru)

        val box2 = Box(PosXY(3, 1), PosXY(7, 9))
        assertEquals(PosXY(3, 1), box2.lb)
        assertEquals(PosXY(7, 9), box2.ru)
    }

    @Test
    fun `Box of pair`() {
        val box = Box.of(PosXY(2, 3) to PosXY(8, 9))
        assertEquals(PosXY(2, 3), box.lb)
        assertEquals(PosXY(8, 9), box.ru)
    }

    @Test
    fun `Box of single point from origin`() {
        val box = Box.of(PosXY(5, 7))
        assertEquals(PosXY(0, 0), box.lb)
        assertEquals(PosXY(5, 7), box.ru)
    }

    @Test
    fun `first and second aliases`() {
        val box = Box(PosXY(1, 2), PosXY(3, 4))
        assertEquals(box.lb, box.first)
        assertEquals(box.ru, box.second)
    }

    // ==================== Dimensions ====================
    @Test
    fun `width and height`() {
        val box = Box(PosXY(2, 3), PosXY(7, 8))
        assertEquals(6, box.width)
        assertEquals(6, box.height)
    }

    @Test
    fun `width and height for unit box`() {
        val box = Box(PosXY(0, 0), PosXY(0, 0))
        assertEquals(1, box.width)
        assertEquals(1, box.height)
    }

    @Test
    fun `area`() {
        val box = Box(PosXY(0, 0), PosXY(4, 5))
        assertEquals(30L, box.area)
    }

    @Test
    fun `size`() {
        val box = Box(PosXY(0, 0), PosXY(4, 5))
        assertEquals(30, box.size)
    }

    // ==================== toString ====================
    @Test
    fun `toString format`() {
        val box = Box(PosXY(1, 2), PosXY(3, 4))
        assertEquals("[(1;2):(3;4)]", box.toString())
    }

    // ==================== sequence ====================
    @Test
    fun `sequence generates all positions`() {
        val box = Box(PosXY(0, 0), PosXY(2, 1))
        val positions = box.sequence().toList()
        assertEquals(6, positions.size)
        assertTrue(positions.contains(PosXY(0, 0)))
        assertTrue(positions.contains(PosXY(1, 0)))
        assertTrue(positions.contains(PosXY(2, 0)))
        assertTrue(positions.contains(PosXY(0, 1)))
        assertTrue(positions.contains(PosXY(1, 1)))
        assertTrue(positions.contains(PosXY(2, 1)))
    }

    @Test
    fun `sequence for unit box`() {
        val box = Box(PosXY(5, 5), PosXY(5, 5))
        val positions = box.sequence().toList()
        assertEquals(1, positions.size)
        assertEquals(PosXY(5, 5), positions[0])
    }

    // ==================== contains point ====================
    @Test
    fun `contains point inside`() {
        val box = Box(PosXY(0, 0), PosXY(5, 5))
        assertTrue(box.contains(PosXY(2, 3)))
        assertTrue(box.contains(PosXY(0, 0)))
        assertTrue(box.contains(PosXY(5, 5)))
    }

    @Test
    fun `contains point outside`() {
        val box = Box(PosXY(0, 0), PosXY(5, 5))
        assertFalse(box.contains(PosXY(6, 3)))
        assertFalse(box.contains(PosXY(-1, 3)))
        assertFalse(box.contains(PosXY(3, 6)))
        assertFalse(box.contains(PosXY(3, -1)))
    }

    // ==================== contains box ====================
    @Test
    fun `contains box inside`() {
        val outer = Box(PosXY(0, 0), PosXY(10, 10))
        val inner = Box(PosXY(2, 2), PosXY(8, 8))
        assertTrue(outer.contains(inner))
    }

    @Test
    fun `contains box same`() {
        val box = Box(PosXY(0, 0), PosXY(5, 5))
        assertTrue(box.contains(box))
    }

    @Test
    fun `contains box partially outside`() {
        val outer = Box(PosXY(0, 0), PosXY(10, 10))
        val partial = Box(PosXY(5, 5), PosXY(15, 15))
        assertFalse(outer.contains(partial))
    }

    // ==================== union ====================
    @Test
    fun `union of overlapping boxes`() {
        val box1 = Box(PosXY(0, 0), PosXY(5, 5))
        val box2 = Box(PosXY(3, 3), PosXY(8, 8))
        val union = box1.union(box2)
        assertEquals(PosXY(0, 0), union.lb)
        assertEquals(PosXY(8, 8), union.ru)
    }

    @Test
    fun `union of disjoint boxes`() {
        val box1 = Box(PosXY(0, 0), PosXY(2, 2))
        val box2 = Box(PosXY(5, 5), PosXY(7, 7))
        val union = box1.union(box2)
        assertEquals(PosXY(0, 0), union.lb)
        assertEquals(PosXY(7, 7), union.ru)
    }

    // ==================== intersect ====================
    @Test
    fun `intersect of overlapping boxes`() {
        val box1 = Box(PosXY(0, 0), PosXY(5, 5))
        val box2 = Box(PosXY(3, 3), PosXY(8, 8))
        val intersection = box1.intersect(box2)
        assertNotNull(intersection)
        assertEquals(PosXY(3, 3), intersection.lb)
        assertEquals(PosXY(5, 5), intersection.ru)
    }

    @Test
    fun `intersect of disjoint boxes returns null`() {
        val box1 = Box(PosXY(0, 0), PosXY(2, 2))
        val box2 = Box(PosXY(5, 5), PosXY(7, 7))
        assertNull(box1.intersect(box2))
    }

    @Test
    fun `intersect of touching boxes`() {
        val box1 = Box(PosXY(0, 0), PosXY(2, 2))
        val box2 = Box(PosXY(2, 2), PosXY(4, 4))
        val intersection = box1.intersect(box2)
        assertNotNull(intersection)
        assertEquals(PosXY(2, 2), intersection.lb)
        assertEquals(PosXY(2, 2), intersection.ru)
    }

    // ==================== expandToInclude ====================
    @Test
    fun `expandToInclude point inside`() {
        val box = Box(PosXY(0, 0), PosXY(5, 5))
        val expanded = box.expandToInclude(PosXY(2, 3))
        assertEquals(box.lb, expanded.lb)
        assertEquals(box.ru, expanded.ru)
    }

    @Test
    fun `expandToInclude point outside`() {
        val box = Box(PosXY(0, 0), PosXY(5, 5))
        val expanded = box.expandToInclude(PosXY(7, 8))
        assertEquals(PosXY(0, 0), expanded.lb)
        assertEquals(PosXY(7, 8), expanded.ru)
    }

    @Test
    fun `expandToInclude point negative`() {
        val box = Box(PosXY(0, 0), PosXY(5, 5))
        val expanded = box.expandToInclude(PosXY(-3, -2))
        assertEquals(PosXY(-3, -2), expanded.lb)
        assertEquals(PosXY(5, 5), expanded.ru)
    }

    // ==================== inflate ====================
    @Test
    fun `inflate expands box`() {
        val box = Box(PosXY(2, 2), PosXY(5, 5))
        val inflated = box.inflate(1)
        assertEquals(PosXY(1, 1), inflated.lb)
        assertEquals(PosXY(6, 6), inflated.ru)
    }

    @Test
    fun `inflate by zero`() {
        val box = Box(PosXY(2, 2), PosXY(5, 5))
        val inflated = box.inflate(0)
        assertEquals(box.lb, inflated.lb)
        assertEquals(box.ru, inflated.ru)
    }

    @Test
    fun `inflate negative throws`() {
        val box = Box(PosXY(0, 0), PosXY(5, 5))
        assertFailsWith<IllegalArgumentException> {
            box.inflate(-1)
        }
    }

    // ==================== deflate ====================
    @Test
    fun `deflate shrinks box`() {
        val box = Box(PosXY(0, 0), PosXY(5, 5))
        val deflated = box.deflate(1)
        assertNotNull(deflated)
        assertEquals(PosXY(1, 1), deflated.lb)
        assertEquals(PosXY(4, 4), deflated.ru)
    }

    @Test
    fun `deflate by zero`() {
        val box = Box(PosXY(0, 0), PosXY(5, 5))
        val deflated = box.deflate(0)
        assertNotNull(deflated)
        assertEquals(box.lb, deflated.lb)
        assertEquals(box.ru, deflated.ru)
    }

    @Test
    fun `deflate to nothing returns null`() {
        val box = Box(PosXY(0, 0), PosXY(2, 2))
        val deflated = box.deflate(2)
        assertNull(deflated)
    }

    @Test
    fun `deflate negative throws`() {
        val box = Box(PosXY(0, 0), PosXY(5, 5))
        assertFailsWith<IllegalArgumentException> {
            box.deflate(-1)
        }
    }
}
