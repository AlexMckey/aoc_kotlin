package aocparse

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

enum class Turn { U, D, L, R }

enum class Cell {
    @Fmt("#") Wall,
    @Fmt(".") Open,
    @Fmt("S") Start,
}

@Fmt("{dir}{len}")
data class Step(val dir: Turn, val len: Int)

@Fmt("{dir}{len}")
data class DirStep(val dir: pos.Dir, val len: Int)

enum class Color { Red, Green, Blue }

enum class DupFmt {
    @Fmt("#") A,
    @Fmt("#") B,
}

sealed interface Cmd {
    @Fmt("toggle x={x}, y={y}")
    data class Toggle(val x: Int, val y: Int) : Cmd
    @Fmt("turn on x={xStart}..{xEnd}, y={yStart}..{yEnd}")
    data class TurnOn(val xStart: Int, val xEnd: Int, val yStart: Int, val yEnd: Int) : Cmd
}

sealed interface Move {
    @Fmt("move from {a} to {b}")
    data class FromTo(val a: Int, val b: Int) : Move
    @Fmt("move {x}")
    data class StepN(val x: Int) : Move
}

/** The short case succeeds on a prefix of the long case, so declaration order is the try order. */
sealed interface PrefixCmd {
    @Fmt("acc = {n} if acc < {bound}")
    data class When(val n: Int, val bound: Int) : PrefixCmd
    @Fmt("acc = {n}")
    data class Run(val n: Int) : PrefixCmd
}

sealed interface Token {
    @Fmt("mul({x},{y})")
    data class Mul(val x: Int, val y: Int) : Token
    @Fmt("don't()")
    data object Disable : Token
    @Fmt("do()")
    data object Enable : Token
}

class AocParseEnumTest {

    @Test
    fun `enum by case name ignore case`() {
        assertEquals(Turn.U, "U".parse<Turn>())
        assertEquals(Turn.R, "R".parse<Turn>())
        assertEquals(Color.Red, "red".parse<Color>())
        assertEquals(Color.Green, "GREEN".parse<Color>())
        assertTrue("G".parseOrError<Color>().isErr)
        assertTrue("X".parseOrError<Turn>().isErr)
    }

    @Test
    fun `enum with Fmt literal tokens`() {
        assertEquals(Cell.Wall, "#".parse<Cell>())
        assertEquals(Cell.Open, ".".parse<Cell>())
        assertEquals(Cell.Start, "S".parse<Cell>())
        assertTrue("Wall".parseOrError<Cell>().isErr)
    }

    @Test
    fun `glued enum then int uses whole-word names so R8 needs Dir or Fmt char`() {
        // Turn without @Fmt is a whole word and is not SelfDelimited, so `{dir}{len}`
        // is a derive error (unbounded field without a literal boundary).
        val err = assertFailsWith<IllegalStateException> { "R8".parse<Step>() }
        assertTrue(err.message!!.contains("literal boundary"), err.message)
        assertEquals(DirStep(pos.Dirs.E, 8), "R8".parse<DirStep>())
        assertEquals(DirStep(pos.Dirs.N, 12), "U12".parse<DirStep>())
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
        assertEquals(
            listOf(Color.Red, Color.Green, Color.Blue),
            "Red Green Blue".parse<List<Color>>()
        )
    }

    @Test
    fun `unknown enum token message lists options`() {
        val err = Parse.of<Turn>().parse("X").errorOrNull()
        assertTrue(err != null && err.toString().contains("U | D | L | R"), err.toString())
    }

    @Test
    fun `duplicate Fmt literal is tried in declaration order`() {
        // Both map to "#"; first wins. Not a build error (order is a feature).
        assertEquals(DupFmt.A, "#".parse<DupFmt>())
    }

    @Test
    fun `sealed product cases via Fmt`() {
        assertEquals(Cmd.Toggle(10, 20), "toggle x=10, y=20".parse<Cmd>())
        assertEquals(Cmd.TurnOn(5, 12, 9, 10), "turn on x=5..12, y=9..10".parse<Cmd>())
        val lines = "toggle x=1, y=2\nturn on x=0..1, y=0..1".parse<List<Cmd>>()
        assertEquals(Cmd.Toggle(1, 2), lines.first())
    }

    @Test
    fun `sealed longer case wins when the shorter one is a successful prefix`() {
        assertEquals(PrefixCmd.When(48, 460), "acc = 48 if acc < 460".parse<PrefixCmd>())
        assertEquals(PrefixCmd.Run(1538), "acc = 1538".parse<PrefixCmd>())
    }

    @Test
    fun `enum overlapping prefixes rewind between cases`() {
        assertEquals(Move.StepN(5), "move 5".parse<Move>())
        assertEquals(Move.FromTo(1, 2), "move from 1 to 2".parse<Move>())
    }

    @Test
    fun `sealed singleton Fmt matches the template not the case name`() {
        assertEquals(Token.Mul(2, 4), "mul(2,4)".parse<Token>())
        assertEquals(Token.Enable, "do()".parse<Token>())
        assertEquals(Token.Disable, "don't()".parse<Token>())
        assertTrue("Enable".parseOrError<Token>().isErr)
        val noisy = Parse.extract(
            Regex("""mul\(\d{1,3},\d{1,3}\)|do\(\)|don't\(\)"""),
            Parse.of<Token>(),
        )
        assertEquals(
            listOf(Token.Mul(2, 4), Token.Disable, Token.Mul(5, 5), Token.Enable, Token.Mul(8, 5)),
            noisy.parse("xmul(2,4)%don't()_mul(5,5)do()?mul(8,5)").getOrThrow()
        )
    }

    @Test
    fun `enum singleton empty Fmt is rejected`() {
        val err = assertFailsWith<IllegalStateException> { "".parse<EmptyFmt>() }
        assertTrue(err.message!!.contains("literal character"), err.message)
    }
}

enum class EmptyFmt {
    @Fmt("") Empty,
}
