package aocparse

import grid.Board
import grid.Grid
import org.junit.jupiter.api.Test
import pos.Dir
import pos.Dirs
import pos.PosXY
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

@Fmt("{board}\n\n{path#dirs}")
data class Maze(val board: Board, val path: List<Dir>)

class AocParseGridTest {

    @Test
    fun `parse Board from whole input`() {
        val g = "##.\n.#.".parse<Board>()
        assertEquals(3, g.width)
        assertEquals(2, g.height)
        assertEquals("##.\n.#.", g.toString())
        assertEquals("##.\n.#.", Parse.of<Grid<Char>>().parse("##.\n.#.").getOrThrow().toString())
    }

    @Test
    fun `Board as Fmt field then path dirs`() {
        val maze = """
            |##.
            |.#.
            |
            |<v>>
        """.trimMargin().parse<Maze>()
        assertEquals("##.\n.#.", maze.board.toString())
        assertEquals(listOf(Dirs.W, Dirs.S, Dirs.E, Dirs.E), maze.path)
    }

    @Test
    fun `Board render roundtrip`() {
        val p = Parse.of<Board>()
        val raw = "AB\nCD"
        assertEquals(raw, p.render(p.parse(raw).getOrThrow()))
    }

    @Test
    fun `Parse pos combinator not in of`() {
        assertEquals(PosXY(1, 2), Parse.pos.parse("1,2").getOrThrow())
        assertEquals(PosXY(1, 2), Parse.pos.parse("1, 2").getOrThrow())
        assertEquals(PosXY(1, 2), Parse.pos.parse("1 2").getOrThrow())
        val err = assertFailsWith<IllegalStateException> { "1,2".parse<PosXY>() }
        assertTrue(err.message!!.contains("No Parse") || err.message!!.contains("PosXY"), err.message)
    }
}
