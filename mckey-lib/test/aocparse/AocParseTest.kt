package aocparse

import org.junit.jupiter.api.Test
import pos.Dirs
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AocParseTest {

    // ======================================================================
    // Cursor
    // ======================================================================

    @Test
    fun `Cursor takeWord and takeUntilLiteral`() {
        val c = Cursor("Game 42: rest")
        assertTrue(c.expectLiteral("Game ").isOk)
        assertEquals("42", c.takeUntilLiteral(": ").getOrThrow())
        assertEquals("rest", c.takeRest())

        val c2 = Cursor("red blue")
        assertEquals("red", c2.takeWord().getOrThrow())
        assertEquals("blue", c2.takeWord().getOrThrow())
    }

    @Test
    fun `Cursor line col for errors`() {
        val c = Cursor("a\nbX")
        c.expectLiteral("a\nb")
        val err = c.error("boom")
        assertEquals(2, err.line)
        assertEquals(2, err.col)
    }

    // ======================================================================
    // Primitives
    // ======================================================================

    @Test
    fun `Parse Int Long with sign and trailing junk rejection`() {
        assertEquals(Parsed.ok(42), Parse.int.parse(" 42 "))
        assertEquals(Parsed.ok(-7), Parse.int.parse("-7"))
        assertTrue(Parse.int.parse("x").isErr)
        assertEquals(Parsed.ok(1234567890123L), Parse.long.parse("1234567890123"))
    }

    @Test
    fun `Word Rest Line Digits Bits`() {
        assertEquals("COM", Parse.word.parse("COM").getOrThrow().value)
        assertEquals(" anything here ", Parse.rest.parse(" anything here ").getOrThrow().value)
        assertEquals(" 45 64  387 23", Parse.line.parse(" 45 64  387 23").getOrThrow().value)
        assertEquals(
            listOf("a b", "c d"),
            Parse.lines(Parse.line).parse("a b\nc d").getOrThrow().map { it.value }
        )
        assertEquals(listOf(9, 8, 7, 6, 5, 4), Parse.digits.parse("987654").getOrThrow().toList())
        assertEquals(
            listOf(false, true, true, false),
            Parse.bits.parse(".##.").getOrThrow().toList()
        )
    }

    @Test
    fun `Parse extract pulls every regex match`() {
        val muls = Parse.extract(Regex("""mul\(\d+,\d+\)"""), Parse.rest)
            .parse("xmul(2,4)%mul(3,7)!")
        assertEquals(listOf("mul(2,4)", "mul(3,7)"), muls.getOrThrow().map { it.value })
        assertEquals(listOf(-3, 10), Parse.extract(Regex("""-?\d+"""), Parse.int).parse("x=-3 y=10").getOrThrow())
    }

    @Test
    fun `String is Word Boolean tokens`() {
        assertEquals(Parsed.ok("hello"), Parse.string.parse("hello"))
        assertEquals(Parsed.ok(true), Parse.boolean.parse("1"))
        assertEquals(Parsed.ok(false), Parse.boolean.parse("false"))
    }

    @Test
    fun `Dir consumes one character so glued tokens work`() {
        val c = Cursor("R8")
        assertEquals(Dirs.E, Parse.dir.parseFrom(c).getOrThrow())
        assertEquals(8, Parse.int.parseFrom(c).getOrThrow())
        assertTrue(c.expectEnd().isOk)
    }

    // ======================================================================
    // Ladder helpers (full type-driven of<T> is M2)
    // ======================================================================

    @Test
    fun `chooseSeparator lines commas whitespace`() {
        assertTrue(Parse.explainSeparator("12\n14").contains("lines"))
        assertTrue(Parse.explainSeparator("1,2,3").contains("comma"))
        assertEquals(",", Parse.chooseSeparator("1, 2, 3"))
        assertTrue(Parse.explainSeparator("10 20 30").contains("whitespace"))
    }

    // ======================================================================
    // Layer 2 — combinators
    // ======================================================================

    @Test
    fun `sepBy explicit`() {
        val p = Parse.int.sepBy(",")
        assertEquals(Parsed.ok(listOf(10, 20, 30)), p.parse("10,20,30"))
        assertEquals("1,2,3", p.render(listOf(1, 2, 3)))
    }

    @Test
    fun `lines and blocks combinators`() {
        assertEquals(Parsed.ok(listOf(1, 2, 3)), Parse.lines(Parse.int).parse("1\n2\n\n3"))
        val blocks = Parse.blocks(Parse.rest).parse("a\nb\n\nc")
        assertEquals(listOf("a\nb", "c"), blocks.getOrThrow().map { it.value })
    }

    @Test
    fun `pair of comma lists`() {
        val p = Parse.pair(Parse.int.sepBy(","), sep = "\n")
        assertEquals(Parsed.ok(listOf(1, 2, 3) to listOf(4, 5)), p.parse("1,2,3\n4,5"))
    }

    @Test
    fun `valueUntil plus lit for pipe pair`() {
        val c = Cursor("47|53")
        val a = Parse.valueUntil("|", Parse.int).parseFrom(c)
        val b = Parse.int.parseFrom(c)
        assertEquals(Parsed.ok(47), a)
        assertEquals(Parsed.ok(53), b)
    }

    @Test
    fun `many and opt`() {
        val c = Cursor("12")
        assertEquals(Parsed.ok(12), Parse.int.parseFrom(c))

        assertEquals(Parsed.ok(null), Parse.opt(Parse.int).parse(""))
        assertEquals(Parsed.ok(9), Parse.opt(Parse.int).parse("9"))
    }

    @Test
    fun `either without consume`() {
        val p = Parse.either(Parse.lit("foo"), Parse.lit("bar"))
        assertTrue(p.parse("bar").isOk)
        assertTrue(p.parse("foo").isOk)
        assertTrue(p.parse("baz").isErr)
    }

    @Test
    fun `Move from dir then int without regex`() {
        val move = Parse.from(
            { c ->
                Parse.dir.parseFrom(c).flatMap { d ->
                    Parse.int.parseFrom(c).map { n -> d to n }
                }
            },
            { (d, n) -> Parse.dir.render(d) + Parse.int.render(n) }
        )
        val wire = move.sepBy(",")
        assertEquals(
            listOf(Dirs.E to 8, Dirs.N to 5, Dirs.W to 5, Dirs.S to 3),
            wire.parse("R8,U5,L5,D3").getOrThrow()
        )
        assertEquals("E8,N5", wire.render(listOf(Dirs.E to 8, Dirs.N to 5)))
    }

    @Test
    fun `render roundtrip for Int list via sepBy`() {
        val p = Parse.int.sepBy(",")
        val original = listOf(1, 2, 3)
        assertEquals(Parsed.ok(original), p.parse(p.render(original)))
    }

    @Test
    fun `ParseError path accumulation`() {
        val err = ParseError.at(2, 3, "bad").inField("cnt").inField("cube")
        assertEquals("cube.cnt", err.path)
        assertTrue(err.toString().contains("2:3"))
        assertTrue(err.toString().contains("cube.cnt"))
    }

    @Test
    fun `ints extract from noisy text`() {
        assertEquals(listOf(-3, 10, 0), Parse.ints.parse("x=-3 y=10 z=0").getOrThrow())
    }
}
