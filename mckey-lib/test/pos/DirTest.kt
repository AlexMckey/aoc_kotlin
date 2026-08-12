package pos

import kotlin.test.*
import org.junit.jupiter.api.Test

class DirTest {

    // ==================== Dirs constants ====================
    @Test
    fun `Dirs cardinal directions`() {
        assertEquals(PosXY(0, -1), Dirs.N)
        assertEquals(PosXY(1, 0), Dirs.E)
        assertEquals(PosXY(0, 1), Dirs.S)
        assertEquals(PosXY(-1, 0), Dirs.W)
    }

    @Test
    fun `Dirs diagonal directions`() {
        assertEquals(PosXY(1, -1), Dirs.NE)
        assertEquals(PosXY(1, 1), Dirs.SE)
        assertEquals(PosXY(-1, -1), Dirs.NW)
        assertEquals(PosXY(-1, 1), Dirs.SW)
    }

    @Test
    fun `Dirs Nop is Zero`() {
        assertEquals(PosXY.Zero, Dirs.Nop)
    }

    @Test
    fun `Dirs Axis contains 4 cardinal directions`() {
        assertEquals(4, Dirs.Axis.size)
        assertTrue(Dirs.Axis.contains(Dirs.N))
        assertTrue(Dirs.Axis.contains(Dirs.E))
        assertTrue(Dirs.Axis.contains(Dirs.S))
        assertTrue(Dirs.Axis.contains(Dirs.W))
    }

    @Test
    fun `Dirs Diag contains 4 diagonal directions`() {
        assertEquals(4, Dirs.Diag.size)
        assertTrue(Dirs.Diag.contains(Dirs.NE))
        assertTrue(Dirs.Diag.contains(Dirs.SE))
        assertTrue(Dirs.Diag.contains(Dirs.SW))
        assertTrue(Dirs.Diag.contains(Dirs.NW))
    }

    @Test
    fun `Dirs All contains 8 directions`() {
        assertEquals(8, Dirs.All.size)
        assertTrue(Dirs.All.containsAll(Dirs.Axis))
        assertTrue(Dirs.All.containsAll(Dirs.Diag))
    }

    // ==================== GridDir ====================
    @Test
    fun `GridDir aliases`() {
        assertEquals(Dirs.W, GridDir.L)
        assertEquals(Dirs.E, GridDir.R)
        assertEquals(Dirs.N, GridDir.U)
        assertEquals(Dirs.S, GridDir.D)
    }

    @Test
    fun `GridDir of arrow chars`() {
        assertEquals(Dirs.N, GridDir.of('^'))
        assertEquals(Dirs.E, GridDir.of('>'))
        assertEquals(Dirs.S, GridDir.of('v'))
        assertEquals(Dirs.W, GridDir.of('<'))
    }

    @Test
    fun `GridDir of letter chars`() {
        assertEquals(Dirs.N, GridDir.of('U'))
        assertEquals(Dirs.E, GridDir.of('R'))
        assertEquals(Dirs.S, GridDir.of('D'))
        assertEquals(Dirs.W, GridDir.of('L'))
    }

    @Test
    fun `GridDir of cardinal chars`() {
        assertEquals(Dirs.N, GridDir.of('N'))
        assertEquals(Dirs.E, GridDir.of('E'))
        assertEquals(Dirs.S, GridDir.of('S'))
        assertEquals(Dirs.W, GridDir.of('W'))
    }

    // ==================== Char conversions ====================
    @Test
    fun `toArrowChar`() {
        assertEquals('^', Dirs.N.toArrowChar())
        assertEquals('>', Dirs.E.toArrowChar())
        assertEquals('v', Dirs.S.toArrowChar())
        assertEquals('<', Dirs.W.toArrowChar())
    }

    @Test
    fun `toLetterChar`() {
        assertEquals('U', Dirs.N.toLetterChar())
        assertEquals('R', Dirs.E.toLetterChar())
        assertEquals('D', Dirs.S.toLetterChar())
        assertEquals('L', Dirs.W.toLetterChar())
    }

    @Test
    fun `toCardinalChar`() {
        assertEquals('N', Dirs.N.toCardinalChar())
        assertEquals('E', Dirs.E.toCardinalChar())
        assertEquals('S', Dirs.S.toCardinalChar())
        assertEquals('W', Dirs.W.toCardinalChar())
    }

    @Test
    fun `toStr cardinal`() {
        assertEquals("N", Dirs.N.toStr())
        assertEquals("E", Dirs.E.toStr())
        assertEquals("S", Dirs.S.toStr())
        assertEquals("W", Dirs.W.toStr())
    }

    @Test
    fun `toStr diagonal`() {
        assertEquals("NE", Dirs.NE.toStr())
        assertEquals("SE", Dirs.SE.toStr())
        assertEquals("SW", Dirs.SW.toStr())
        assertEquals("NW", Dirs.NW.toStr())
    }

    // ==================== 45-degree rotations ====================
    @Test
    fun `rotL45 from cardinal`() {
        assertEquals(Dirs.NW, Dirs.N.rotL45)
        assertEquals(Dirs.NE, Dirs.E.rotL45)
        assertEquals(Dirs.SE, Dirs.S.rotL45)
        assertEquals(Dirs.SW, Dirs.W.rotL45)
    }

    @Test
    fun `rotL45 from diagonal`() {
        assertEquals(Dirs.N, Dirs.NE.rotL45)
        assertEquals(Dirs.E, Dirs.SE.rotL45)
        assertEquals(Dirs.S, Dirs.SW.rotL45)
        assertEquals(Dirs.W, Dirs.NW.rotL45)
    }

    @Test
    fun `rotR45 from cardinal`() {
        assertEquals(Dirs.NE, Dirs.N.rotR45)
        assertEquals(Dirs.SE, Dirs.E.rotR45)
        assertEquals(Dirs.SW, Dirs.S.rotR45)
        assertEquals(Dirs.NW, Dirs.W.rotR45)
    }

    @Test
    fun `rotR45 from diagonal`() {
        assertEquals(Dirs.E, Dirs.NE.rotR45)
        assertEquals(Dirs.S, Dirs.SE.rotR45)
        assertEquals(Dirs.W, Dirs.SW.rotR45)
        assertEquals(Dirs.N, Dirs.NW.rotR45)
    }

    @Test
    fun `rotL45 and rotR45 from Nop`() {
        assertEquals(Dirs.Nop, Dirs.Nop.rotL45)
        assertEquals(Dirs.Nop, Dirs.Nop.rotR45)
    }

    @Test
    fun `rotL45 then rotR45 returns original for cardinals`() {
        for (d in Dirs.Axis) {
            assertEquals(d, d.rotL45.rotR45)
        }
    }

    @Test
    fun `rotR45 then rotL45 returns original for cardinals`() {
        for (d in Dirs.Axis) {
            assertEquals(d, d.rotR45.rotL45)
        }
    }

    // ==================== simplify ====================
    @Test
    fun `simplify axis direction returns single element`() {
        val result = Dirs.N.simplify()
        assertEquals(1, result.size)
        assertEquals(Dirs.N, result[0])
    }

    @Test
    fun `simplify diagonal direction returns two axis directions`() {
        val result = Dirs.NE.simplify()
        assertEquals(2, result.size)
        assertTrue(result.contains(Dirs.N))
        assertTrue(result.contains(Dirs.E))
    }

    @Test
    fun `simplify SE diagonal`() {
        val result = Dirs.SE.simplify()
        assertEquals(2, result.size)
        assertTrue(result.contains(Dirs.E))
        assertTrue(result.contains(Dirs.S))
    }

    // ==================== toDir ====================
    @Test
    fun `toDir default count`() {
        assertEquals(PosXY(3, 3), PosXY(2, 3).toDir(Dirs.E))
        assertEquals(PosXY(2, 2), PosXY(2, 3).toDir(Dirs.N))
    }

    @Test
    fun `toDir custom count`() {
        assertEquals(PosXY(7, 3), PosXY(2, 3).toDir(Dirs.E, 5))
        assertEquals(PosXY(2, -2), PosXY(2, 3).toDir(Dirs.N, 5))
    }

    // ==================== goToDir ====================
    @Test
    fun `goToDir generates sequence`() {
        val seq = PosXY(0, 0).goToDir(Dirs.E).take(4).toList()
        assertEquals(listOf(PosXY(0, 0), PosXY(1, 0), PosXY(2, 0), PosXY(3, 0)), seq)
    }

    @Test
    fun `goToDir diagonal`() {
        val seq = PosXY(0, 0).goToDir(Dirs.SE).take(3).toList()
        assertEquals(listOf(PosXY(0, 0), PosXY(1, 1), PosXY(2, 2)), seq)
    }

    // ==================== Properties ====================
    @Test
    fun `opposite`() {
        assertEquals(Dirs.S, Dirs.N.opposite)
        assertEquals(Dirs.N, Dirs.S.opposite)
        assertEquals(Dirs.W, Dirs.E.opposite)
        assertEquals(Dirs.E, Dirs.W.opposite)
    }

    @Test
    fun `opposite diagonal`() {
        assertEquals(Dirs.SW, Dirs.NE.opposite)
        assertEquals(Dirs.NW, Dirs.SE.opposite)
    }

    @Test
    fun `isAxis`() {
        assertTrue(Dirs.N.isAxis)
        assertTrue(Dirs.E.isAxis)
        assertTrue(Dirs.S.isAxis)
        assertTrue(Dirs.W.isAxis)
        assertFalse(Dirs.NE.isAxis)
        assertFalse(Dirs.Nop.isAxis)
    }

    @Test
    fun `isDiag`() {
        assertTrue(Dirs.NE.isDiag)
        assertTrue(Dirs.SE.isDiag)
        assertTrue(Dirs.SW.isDiag)
        assertTrue(Dirs.NW.isDiag)
        assertFalse(Dirs.N.isDiag)
        assertFalse(Dirs.Nop.isDiag)
    }

    @Test
    fun `isStand`() {
        assertTrue(Dirs.Nop.isStand)
        assertFalse(Dirs.N.isStand)
        assertFalse(Dirs.NE.isStand)
    }

    // ==================== directionTo ====================
    @Test
    fun `directionTo horizontal`() {
        assertEquals(Dirs.E, PosXY(0, 0).directionTo(PosXY(5, 0)))
        assertEquals(Dirs.W, PosXY(5, 0).directionTo(PosXY(0, 0)))
    }

    @Test
    fun `directionTo vertical`() {
        assertEquals(Dirs.S, PosXY(0, 0).directionTo(PosXY(0, 5)))
        assertEquals(Dirs.N, PosXY(0, 5).directionTo(PosXY(0, 0)))
    }

    @Test
    fun `directionTo diagonal`() {
        assertEquals(Dirs.SE, PosXY(0, 0).directionTo(PosXY(3, 3)))
        assertEquals(Dirs.NW, PosXY(3, 3).directionTo(PosXY(0, 0)))
    }

    // ==================== Coordinate system conversions ====================
    @Test
    fun `gridToMath flips y`() {
        assertEquals(PosXY(0, 1), Dirs.N.gridToMath)
        assertEquals(PosXY(0, -1), Dirs.S.gridToMath)
        assertEquals(PosXY(1, 0), Dirs.E.gridToMath)
        assertEquals(PosXY(-1, 0), Dirs.W.gridToMath)
    }

    @Test
    fun `mathToGrid is inverse of gridToMath`() {
        assertEquals(Dirs.N, Dirs.N.gridToMath.mathToGrid)
        assertEquals(Dirs.S, Dirs.S.gridToMath.mathToGrid)
        assertEquals(Dirs.E, Dirs.E.gridToMath.mathToGrid)
        assertEquals(Dirs.W, Dirs.W.gridToMath.mathToGrid)
    }

    // ==================== orderIndex ====================
    @Test
    fun `orderIndex`() {
        assertEquals(0, Dirs.Nop.orderIndex)
        assertEquals(1, Dirs.N.orderIndex)
        assertEquals(2, Dirs.NE.orderIndex)
        assertEquals(3, Dirs.E.orderIndex)
        assertEquals(4, Dirs.SE.orderIndex)
        assertEquals(5, Dirs.S.orderIndex)
        assertEquals(6, Dirs.SW.orderIndex)
        assertEquals(7, Dirs.W.orderIndex)
        assertEquals(8, Dirs.NW.orderIndex)
    }

    @Test
    fun `orderIndex rejects non-unit dir`() {
        assertFailsWith<IllegalStateException> {
            PosXY(2, 0).orderIndex
        }
    }
}

