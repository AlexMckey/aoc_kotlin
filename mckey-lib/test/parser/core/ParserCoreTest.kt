package parser.core

import kotlin.test.*
import org.junit.jupiter.api.Test
import parser.structure.ints
import parser.structure.lines
import parser.structure.nonEmptyLines
import parser.structure.splitSeq
import parser.product.splitAs
import parser.product.matchedAs
import parser.product.linesAsPair

class ParserCoreTest {

    @Test
    fun `int primitive trims`() {
        assertEquals(Parsed.ok(42), P.int.parse(" 42 "))
        assertTrue(P.int.parse("x") is Parsed.Err)
    }

    @Test
    fun `char strict vs charHead`() {
        assertEquals(Parsed.ok('x'), P.char.parse("x"))
        assertTrue(P.char.parse("xy") is Parsed.Err)
        assertEquals(Parsed.ok('x'), P.charHead.parse("xy"))
    }

    @Test
    fun `map and or`() {
        val p = P.int.map { it * 2 } or P.string.map { -1 }
        assertEquals(Parsed.ok(10), p.parse("5"))
        assertEquals(Parsed.ok(-1), p.parse("nope"))
    }

    @Test
    fun `ints from noisy text`() {
        assertEquals(listOf(-3, 10, 0), P.ints.parse("x=-3 y=10 z=0").getOrThrow())
    }

    @Test
    fun `lines with path error`() {
        val r = P.lines(P.int).parse("1\nbad\n3")
        val err = r.errorOrNull()
        assertNotNull(err)
        assertTrue(err.toString().contains("Line[1]"), err.toString())
    }

    @Test
    fun `nonEmptyLines skips blanks keeps indices`() {
        val r = P.nonEmptyLines(P.int).parse("1\n\nbad")
        val err = r.errorOrNull()
        assertNotNull(err)
        assertTrue(err.toString().contains("Line[2]"), err.toString())
    }

    @Test
    fun `splitSeq drops empty by default`() {
        assertEquals(listOf(1, 2, 3), P.splitSeq(",", P.int).parse("1, 2,, 3").getOrThrow())
    }

    @Test
    fun `splitAs point with labels`() {
        data class Point(val x: Int, val y: Int)
        val p = P.splitAs(",", P.int, P.int, listOf("x", "y"), ::Point)
        assertEquals(Point(3, 7), p.parse("3, 7").getOrThrow())
        val err = p.parse("1, oops").errorOrNull()
        assertNotNull(err)
        assertTrue(err.toString().contains("y"), err.toString())
    }

    @Test
    fun `splitAs missing and extra`() {
        data class Vec3(val x: Int, val y: Int, val z: Int)
        val p = P.splitAs(",", P.int, P.int, P.int, listOf("x", "y", "z"), ::Vec3)
        assertTrue(p.parse("1, 2").errorOrNull()!!.toString().contains("z"))
        assertTrue(p.parse("1, 2, 3, 4").errorOrNull()!!.toString().contains("Extra"))
    }

    @Test
    fun `matchedAs move`() {
        data class Move(val dir: Char, val n: Int)
        val p = P.matchedAs("""([UDLR])(\d+)""".toRegex(), P.char, P.int, listOf("dir", "n"), ::Move)
        assertEquals(Move('R', 8), p.parse("R8").getOrThrow())
    }

    @Test
    fun `linesAsPair`() {
        val p = P.linesAsPair(P.int)
        assertEquals(1 to 2, p.parse("1\n2").getOrThrow())
    }

    @Test
    fun `nested lines splitAs path`() {
        data class Vec3(val x: Int, val y: Int, val z: Int)
        val row = P.splitAs(",", P.int, P.int, P.int, listOf("x", "y", "z"), ::Vec3)
        val r = P.lines(row).parse("1, 2, 3\n4, oops, 6")
        val err = r.errorOrNull()
        assertNotNull(err)
        assertTrue(err.toString().contains("Line[1]"), err.toString())
        assertTrue(err.toString().contains("y"), err.toString())
    }
}
