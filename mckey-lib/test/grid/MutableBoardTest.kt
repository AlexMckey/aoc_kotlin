package grid

import pos.PosXY
import kotlin.test.*
import org.junit.jupiter.api.Test

class MutableBoardTest {

    @Test
    fun `of from text`() {
        val m = MutableBoard.of("AB\nCD")
        assertEquals(2, m.width)
        assertEquals(2, m.height)
        assertEquals('A', m[PosXY(0, 0)])
        assertEquals('D', m[1, 1])
    }

    @Test
    fun `set mutates in place`() {
        val m = "AB\nCD".asMutableBoard()
        m[PosXY(0, 0)] = 'X'
        assertEquals('X', m[PosXY(0, 0)])
        assertEquals("XB\nCD", m.toString())
    }

    @Test
    fun `set out of bounds is no-op`() {
        val m = "AB".asMutableBoard()
        m[PosXY(5, 0)] = 'Z'
        assertEquals("AB", m.toString())
    }

    @Test
    fun `contains and get null out of bounds`() {
        val m = "AB\nCD".asMutableBoard()
        assertTrue(PosXY(0, 0) in m)
        assertFalse(PosXY(2, 0) in m)
        assertNull(m[PosXY(2, 0)])
    }

    @Test
    fun `near clips bounds`() {
        val m = "AB\nCD".asMutableBoard()
        val n = m.neighbors(PosXY(0, 0))
        assertEquals(2, n.size)
        assertTrue(PosXY(1, 0) in n)
        assertTrue(PosXY(0, 1) in n)
    }

    @Test
    fun `posOf and countChar`() {
        val m = "#.#\n.#.".asMutableBoard()
        assertEquals(PosXY(0, 0), m.posOf('#'))
        assertEquals(3, m.countChar('#'))
        assertEquals(3, m.allPosOf('#').size)
    }

    @Test
    fun `copy is independent`() {
        val m = "AB".asMutableBoard()
        val c = m.copy()
        m[0, 0] = 'Z'
        assertEquals('A', c[0, 0])
    }

    @Test
    fun `toBoard and toMutable roundtrip`() {
        val board = "AB\nCD".asBoard()
        val mut = board.toMutable()
        mut[PosXY(0, 0)] = 'X'
        val frozen = mut.toBoard()
        assertEquals('X', frozen[PosXY(0, 0)])
        assertEquals('A', board[PosXY(0, 0)]) // original immutable board unchanged
    }

    @Test
    fun `of fill`() {
        val m = MutableBoard.of(3, 2, '.')
        assertEquals("...\n...", m.toString())
        m[1, 0] = '#'
        assertEquals(".#.\n...", m.toString())
    }
}
