package pos

import kotlin.test.*
import org.junit.jupiter.api.Test

class GeometryTest {

    @Test
    fun `latticeLine to same point with end`() {
        val line = Geometry.latticeLine(PosXY(3, 4), PosXY(3, 4)).toList()
        assertEquals(listOf(PosXY(3, 4)), line)
    }

    @Test
    fun `latticeLine to same point without end`() {
        val line = Geometry.latticeLine(PosXY(3, 4), PosXY(3, 4), includeEnd = false).toList()
        assertTrue(line.isEmpty())
    }

    @Test
    fun `latticeLine horizontal`() {
        val line = Geometry.latticeLine(PosXY(0, 0), PosXY(3, 0)).toList()
        assertEquals(listOf(PosXY(0, 0), PosXY(1, 0), PosXY(2, 0), PosXY(3, 0)), line)
    }

    @Test
    fun `latticeLine diagonal`() {
        val line = Geometry.latticeLine(PosXY(0, 0), PosXY(3, 3)).toList()
        assertEquals(listOf(PosXY(0, 0), PosXY(1, 1), PosXY(2, 2), PosXY(3, 3)), line)
    }

    @Test
    fun `latticeLine with gcd`() {
        val line = Geometry.latticeLine(PosXY(0, 0), PosXY(4, 6)).toList()
        assertEquals(listOf(PosXY(0, 0), PosXY(2, 3), PosXY(4, 6)), line)
    }

    @Test
    fun `latticeLine exclude end`() {
        val line = Geometry.latticeLine(PosXY(0, 0), PosXY(2, 0), includeEnd = false).toList()
        assertEquals(listOf(PosXY(0, 0), PosXY(1, 0)), line)
    }

    @Test
    fun `shoelace2 for triangle`() {
        val triangle = listOf(PosXY(0, 0), PosXY(4, 0), PosXY(0, 3))
        assertEquals(12L, Geometry.shoelace2(triangle))
    }

    @Test
    fun `shoelace for triangle`() {
        val triangle = listOf(PosXY(0, 0), PosXY(4, 0), PosXY(0, 3))
        assertEquals(6L, Geometry.shoelace(triangle))
    }

    @Test
    fun `shoelace for square`() {
        val square = listOf(PosXY(0, 0), PosXY(3, 0), PosXY(3, 3), PosXY(0, 3))
        assertEquals(9L, Geometry.shoelace(square))
    }

    @Test
    fun `picks2`() {
        assertEquals(10L, Geometry.picks2(4, 4))
        assertEquals(0L, Geometry.picks2(0, 2))
    }

    @Test
    fun `picks`() {
        assertEquals(5L, Geometry.picks(4, 4))
        assertEquals(0L, Geometry.picks(0, 2))
    }
}
