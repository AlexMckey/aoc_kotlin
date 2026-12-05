package aocparse

import grid.Board
import grid.MapGrid
import org.junit.jupiter.api.Test
import pos.Dir
import pos.Dirs
import pos.PosXY
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

@Fmt("{board}\n\n{path:glued}")
data class Maze(val board: Board, val path: List<Dir>)

class AocParseGridTest {

    @Test
    fun `parse MapGrid Char from whole input`() {
        val g = "##.\n.#.".parse<MapGrid<Char>>()
        assertEquals(3, g.width)
        assertEquals(2, g.height)
        assertEquals('#', g[PosXY(0, 0)])
        assertTrue(PosXY(2, 0) !in g)
        val err = assertFailsWith<IllegalStateException> { "##.\n.#.".parse<MapGrid<Int>>() }
        assertTrue(err.message!!.contains("MapGrid<Char>"), err.message)
    }

    @Test
    fun `parse Board from whole input`() {
        val g = "##.\n.#.".parse<Board>()
        assertEquals(3, g.width)
        assertEquals(2, g.height)
        assertEquals("##.\n.#.", g.toString())
    }

    @Test
    fun `Board as Fmt field then path glued`() {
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
    fun `Parse board rejects ragged rows`() {
        val err = Parse.board.parse("maze:\n\n#.#\n.#\n#..").errorOrNull()
            ?: Parse.board.parse("#.#\n.#\n#..").errorOrNull()
        assertTrue(err != null, "expected ragged error")
        assertTrue(err.message.contains("ragged"), err.toString())
    }

    @Test
    fun `Parse pos combinator not in of`() {
        assertEquals(PosXY(1, 2), Parse.pos.parse("1,2").getOrThrow())
        assertEquals(PosXY(1, 2), Parse.pos.parse("1, 2").getOrThrow())
        assertEquals(PosXY(1, 2), Parse.pos.parse("1 2").getOrThrow())
        assertEquals(PosXY(3, 4), Parse.pos.parse("3;4").getOrThrow())
        assertEquals(PosXY(3, 4), Parse.pos.parse("(3,4)").getOrThrow())
        assertEquals(PosXY(3, 4), Parse.pos.parse("(3;4)").getOrThrow())
        assertEquals(PosXY(3, 4), Parse.pos.parse("( 3 , 4 )").getOrThrow())
        val err = assertFailsWith<IllegalStateException> { "1,2".parse<PosXY>() }
        assertTrue(err.message!!.contains("No Parse") || err.message!!.contains("PosXY"), err.message)
    }
}
