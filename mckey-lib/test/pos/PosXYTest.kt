package pos

import kotlin.test.*
import org.junit.jupiter.api.Test

class PosXYTest {

    @Test
    fun `toString formats correctly`() {
        assertEquals("(3;5)", PosXY(3, 5).toString())
        assertEquals("(0;0)", PosXY.Zero.toString())
        assertEquals("(-2;-7)", PosXY(-2, -7).toString())
    }

    @Test
    fun `Zero is origin`() {
        assertEquals(PosXY(0, 0), PosXY.Zero)
    }

    @Test
    fun `plus PosXY`() {
        assertEquals(PosXY(4, 6), PosXY(1, 2) + PosXY(3, 4))
        assertEquals(PosXY(0, 0), PosXY(-5, -3) + PosXY(5, 3))
    }

    @Test
    fun `plus Int`() {
        assertEquals(PosXY(6, 7), PosXY(3, 4) + 3)
        assertEquals(PosXY(-2, -1), PosXY(-5, -4) + 3)
    }

    @Test
    fun `minus PosXY`() {
        assertEquals(PosXY(-2, -2), PosXY(1, 2) - PosXY(3, 4))
        assertEquals(PosXY(8, 6), PosXY(3, 4) - PosXY(-5, -2))
    }

    @Test
    fun `unaryMinus`() {
        assertEquals(PosXY(-3, -5), -PosXY(3, 5))
        assertEquals(PosXY(2, -7), -PosXY(-2, 7))
    }

    @Test
    fun `times Int`() {
        assertEquals(PosXY(6, 10), PosXY(3, 5) * 2)
        assertEquals(PosXY(-9, -15), PosXY(3, 5) * -3)
    }

    @Test
    fun `div Int`() {
        assertEquals(PosXY(3, 5), PosXY(6, 10) / 2)
        assertEquals(PosXY(-3, -5), PosXY(-6, -10) / 2)
    }

    @Test
    fun `cross product`() {
        assertEquals(1L, PosXY(1, 0).cross(PosXY(0, 1)))
        assertEquals(-1L, PosXY(0, 1).cross(PosXY(1, 0)))
        assertEquals(2L, PosXY(3, 5).cross(PosXY(2, 4)))
    }

    @Test
    fun `dot product`() {
        assertEquals(0L, PosXY(1, 0).dot(PosXY(0, 1)))
        assertEquals(26L, PosXY(3, 5).dot(PosXY(2, 4)))
    }

    @Test
    fun `min`() {
        assertEquals(PosXY(1, 2), PosXY(1, 4) min PosXY(3, 2))
        assertEquals(PosXY(-5, -3), PosXY(-2, -3) min PosXY(-5, 0))
    }

    @Test
    fun `max`() {
        assertEquals(PosXY(3, 4), PosXY(1, 4) max PosXY(3, 2))
        assertEquals(PosXY(-2, 0), PosXY(-2, -3) max PosXY(-5, 0))
    }

    @Test
    fun `abs`() {
        assertEquals(PosXY(3, 5), PosXY(-3, -5).abs)
        assertEquals(PosXY(3, 5), PosXY(3, 5).abs)
    }

    @Test
    fun `sign`() {
        assertEquals(PosXY(1, 1), PosXY(3, 5).sign)
        assertEquals(PosXY(-1, -1), PosXY(-3, -5).sign)
        assertEquals(PosXY(0, 0), PosXY.Zero.sign)
    }

    @Test
    fun `swap`() {
        assertEquals(PosXY(5, 3), PosXY(3, 5).swap)
        assertEquals(PosXY(-5, -3), PosXY(-3, -5).swap)
    }

    @Test
    fun `wrap`() {
        assertEquals(PosXY(1, 2), PosXY(7, 8) wrap PosXY(3, 3))
        assertEquals(PosXY(0, 0), PosXY(3, 3) wrap PosXY(3, 3))
    }

    @Test
    fun `manhattanDistance to Zero`() {
        assertEquals(8, PosXY(3, 5).manhattanDistance())
        assertEquals(7, PosXY(-3, -4).manhattanDistance())
    }

    @Test
    fun `manhattanDistance to other point`() {
        assertEquals(4, PosXY(1, 2).manhattanDistance(PosXY(3, 4)))
        assertEquals(10, PosXY(-3, -4).manhattanDistance(PosXY(2, 1)))
    }

    @Test
    fun `distance`() {
        assertEquals(5.0, PosXY(0, 0).distance(PosXY(3, 4)), 0.001)
        assertEquals(5.0, PosXY(1, 1).distance(PosXY(4, 5)), 0.001)
    }

    @Test
    fun `rotL single`() {
        assertEquals(PosXY(0, -1), PosXY(1, 0).rotL)
        assertEquals(PosXY(1, 0), PosXY(0, 1).rotL)
    }

    @Test
    fun `rotL count`() {
        val p = PosXY(1, 0)
        assertEquals(p, p.rotL(0))
        assertEquals(PosXY(0, -1), p.rotL(1))
        assertEquals(PosXY(-1, 0), p.rotL(2))
        assertEquals(PosXY(0, 1), p.rotL(3))
    }

    @Test
    fun `rotR single`() {
        assertEquals(PosXY(0, 1), PosXY(1, 0).rotR)
        assertEquals(PosXY(-1, 0), PosXY(0, 1).rotR)
    }

    @Test
    fun `rotR count`() {
        val p = PosXY(1, 0)
        assertEquals(p, p.rotR(0))
        assertEquals(PosXY(0, 1), p.rotR(1))
        assertEquals(PosXY(-1, 0), p.rotR(2))
        assertEquals(PosXY(0, -1), p.rotR(3))
    }

    @Test
    fun `rotLMath and rotRMath`() {
        assertEquals(PosXY(0, 1), PosXY(1, 0).rotLMath)
        assertEquals(PosXY(0, -1), PosXY(1, 0).rotRMath)
    }

    @Test
    fun `flip`() {
        assertEquals(PosXY(-3, -5), PosXY(3, 5).flip)
        assertEquals(PosXY(3, 5), PosXY(-3, -5).flip)
    }

    @Test
    fun `of parses comma separated`() {
        assertEquals(PosXY(3, 5), PosXY.of("3,5"))
        assertEquals(PosXY(-2, 7), PosXY.of("-2,7"))
    }

    @Test
    fun `of parses semicolon separated`() {
        assertEquals(PosXY(3, 5), PosXY.of("3;5"))
        assertEquals(PosXY(-2, 7), PosXY.of("-2;7"))
    }

    @Test
    fun `Pair of extension`() {
        assertEquals(PosXY(3, 5), (3 to 5).of)
    }

    @Test
    fun `inArea`() {
        val box = Box(PosXY(0, 0), PosXY(5, 5))
        assertTrue(PosXY(3, 3).inArea(box))
        assertTrue(PosXY(0, 0).inArea(box))
        assertTrue(PosXY(5, 5).inArea(box))
        assertFalse(PosXY(6, 3).inArea(box))
        assertFalse(PosXY(-1, 3).inArea(box))
    }

    @Test
    fun `boundingBox of points`() {
        val points = listOf(PosXY(1, 2), PosXY(5, 8), PosXY(3, 4))
        val box = points.boundingBox()
        assertEquals(PosXY(1, 2), box.lb)
        assertEquals(PosXY(5, 8), box.ru)
    }

    @Test
    fun `asPosXY extension`() {
        assertEquals(PosXY(3, 5), "3,5".asPosXY)
        assertEquals(PosXY(-2, 7), "-2;7".asPosXY)
    }
}
