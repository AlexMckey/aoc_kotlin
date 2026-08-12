package aocparse

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

enum class Turn { U, D, L, R }

enum class Cell {
    @lit("#") Wall,
    @lit(".") Open,
    @lit("S") Start,
}

@Fmt("{dir}{len}")
data class Step(val dir: Turn, val len: Int)

enum class DupLit {
    @lit("#") A,
    @lit("#") B,
}

class AocParseEnumTest {

    @Test
    fun `enum by case name`() {
        assertEquals(Turn.U, "U".parse<Turn>())
        assertEquals(Turn.R, "R".parse<Turn>())
        assertEquals("D", Parse.of<Turn>().render(Turn.D))
        assertTrue("X".parseOrError<Turn>().isErr)
    }

    @Test
    fun `enum with lit tokens`() {
        assertEquals(Cell.Wall, "#".parse<Cell>())
        assertEquals(Cell.Open, ".".parse<Cell>())
        assertEquals(Cell.Start, "S".parse<Cell>())
        assertEquals("#", Parse.of<Cell>().render(Cell.Wall))
        assertTrue("Wall".parseOrError<Cell>().isErr)
    }

    @Test
    fun `glued enum then int`() {
        assertEquals(Step(Turn.R, 8), "R8".parse<Step>())
        assertEquals(Step(Turn.U, 12), "U12".parse<Step>())
        assertEquals("R8", Parse.of<Step>().render(Step(Turn.R, 8)))
    }

    @Test
    fun `many cells`() {
        assertEquals(
            listOf(Cell.Open, Cell.Wall, Cell.Open),
            Parse.many(Parse.of<Cell>()).parse(".#.").getOrThrow()
        )
    }

    @Test
    fun `list of named enums via ladder`() {
        assertEquals(listOf(Turn.U, Turn.D, Turn.L), "U\nD\nL".parse<List<Turn>>())
    }

    @Test
    fun `unknown enum token message lists options`() {
        val err = Parse.of<Turn>().parse("X").errorOrNull()
        assertTrue(err != null && err.toString().contains("U|D|L|R"), err.toString())
    }

    @Test
    fun `duplicate lit is rejected`() {
        val ex = assertFailsWith<IllegalStateException> { Parse.of<DupLit>() }
        assertTrue(ex.message!!.contains("duplicate"), ex.message)
    }
}
