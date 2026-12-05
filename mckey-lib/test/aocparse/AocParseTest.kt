package aocparse

import org.junit.jupiter.api.Test
import pos.Dirs
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class AocParseTest {

    @Test
    fun `Cursor takeWordHere and takeUntilWindow`() {
        val c = Cursor("Game 42: rest")
        assertTrue(c.expectLiteral("Game ").isOk)
        assertEquals("42", c.takeUntilWindow(": ").map { it.rest }.getOrThrow())
        assertEquals("rest", c.takeRest())

        val c2 = Cursor("red blue")
        assertEquals("red", c2.takeWordHere().getOrThrow())
        c2.skipHSpace()
        assertEquals("blue", c2.takeWordHere().getOrThrow())
    }

    @Test
    fun `Cursor line col for errors`() {
        val c = Cursor("a\nbX")
        c.expectLiteral("a\nb")
        val err = c.error("boom")
        assertEquals(2, err.line)
        assertEquals(2, err.col)
    }

    @Test
    fun `Cursor normalizes CRLF in one place`() {
        val c = Cursor("a\r\n\r\nb")
        assertEquals("a\n\nb", c.origin)
    }

    @Test
    fun `Parse Int Long with sign and trailing junk rejection`() {
        assertEquals(Parsed.ok(42), Parse.int.parse("42"))
        assertEquals(Parsed.ok(42), Parse.int.parse("42\n"))
        assertEquals(Parsed.ok(42), Parse.int.parseExact("42"))
        assertTrue(Parse.int.parseExact("42\n").isErr)
        assertTrue(Parse.int.parse(" 42").isErr)
        assertEquals(Parsed.ok(-7), Parse.int.parse("-7"))
        assertEquals(Parsed.ok(7), Parse.int.parse("+7"))
        assertTrue(Parse.int.parse("+").isErr)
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
    fun `Word token Boolean is a whole token`() {
        assertEquals("hello", Parse.word.parse("hello").getOrThrow().value)
        assertEquals(Parsed.ok(true), Parse.boolean.parse("true"))
        assertEquals(Parsed.ok(false), Parse.boolean.parse("false"))
        assertEquals(Parsed.ok(false), Parse.boolean.parse("FALSE"))
        assertTrue(Parse.boolean.parse("1").isErr)
        assertTrue(Parse.boolean.parse("yes").isErr)
        assertTrue(Parse.boolean.parse("ON").isErr)
        assertTrue(Parse.boolean.parse("10").isErr)
        assertTrue(Parse.boolean.parse("trueish").isErr)
        assertTrue(Parse.boolean.parse("2").isErr)
    }

    @Test
    fun `Dir consumes one character so glued tokens work`() {
        val c = Cursor("R8")
        assertEquals(Dirs.E, Parse.dir.parseFrom(c).getOrThrow())
        assertEquals(8, Parse.int.parseFrom(c).getOrThrow())
        assertTrue(c.expectEnd().isOk)
    }

    @Test
    fun `chooseSeparator lines commas whitespace`() {
        assertEquals("line", Parse.chooseSeparator("12\n14"))
        assertEquals(",", Parse.chooseSeparator("1,2,3"))
        assertEquals(",", Parse.chooseSeparator("1, 2, 3"))
        assertEquals("hws", Parse.chooseSeparator("10 20 30"))
        assertEquals("glued", Parse.chooseSeparator("^>v<"))
    }

    @Test
    fun `chooseSeparator ignores trailing line breaks`() {
        assertEquals(",", Parse.chooseSeparator("1,2,3\n"))
        assertEquals(",", Parse.chooseSeparator("1,2,3\r\n"))
        assertEquals("hws", Parse.chooseSeparator("10 20 30\n"))
        assertEquals("line", Parse.chooseSeparator("12\n14\n"))
        assertEquals("blocks", Parse.chooseSeparator("1\n2\n\n3\n4\n"))
        assertEquals("line", Parse.chooseSeparator("1\n2\n3\n\n"))
        assertEquals("glued", Parse.chooseSeparator("1\n\n"))
    }

    @Test
    fun `sepBy explicit`() {
        val p = Parse.int.sepBy(",")
        assertEquals(Parsed.ok(listOf(10, 20, 30)), p.parse("10,20,30"))
    }

    @Test
    fun `sepBy keeps empty comma fields and drops empty space fields`() {
        assertTrue(Parse.int.sepBy(",").parse("1,,2").isErr)
        assertEquals(listOf(1, 2), Parse.int.sepBy(",", dropEmpty = true).parse("1,,2").getOrThrow())
        assertEquals(listOf(41, 48, 83), Parse.int.sepBy("hws").parse("41  48  83").getOrThrow())
    }

    @Test
    fun `lines and blocks combinators`() {
        assertEquals(Parsed.ok(listOf(1, 2, 3)), Parse.lines(Parse.int).parse("1\n2\n\n3"))
        val blocks = Parse.blocks(Parse.rest).parse("a\nb\n\nc")
        assertEquals(listOf("a\nb", "c"), blocks.getOrThrow().map { it.value })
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
        val p = Parse.lit("foo") or Parse.lit("bar")
        assertTrue(p.parse("bar").isOk)
        assertTrue(p.parse("foo").isOk)
        assertTrue(p.parse("baz").isErr)
    }

    @Test
    fun `either merges expected tokens at the same offset`() {
        val err = (Parse.lit("foo") or Parse.lit("bar")).parse("baz").errorOrNull()
        assertTrue(err != null && (err.message.contains("one of") || err.message.contains("foo")), err.toString())
    }

    @Test
    fun `Move from dir then int without regex`() {
        val move = Parse.from(
            { c ->
                Parse.dir.parseFrom(c).flatMap { d ->
                    Parse.int.parseFrom(c).map { n -> d to n }
                }
            }
        )
        val wire = move.sepBy(",")
        assertEquals(
            listOf(Dirs.E to 8, Dirs.N to 5, Dirs.W to 5, Dirs.S to 3),
            wire.parse("R8,U5,L5,D3").getOrThrow()
        )
    }

    @Test
    fun `ParseError path accumulation`() {
        val err = ParseError("bad").inField("cnt").inField("cube")
        assertEquals("cube.cnt", err.path)
        assertTrue(err.toString().contains("cube.cnt"))
    }

    @Test
    fun `ParseError prints snippet and caret`() {
        val err = Parse.of<Int>().parse("xx").errorOrNull()
        assertTrue(err != null, "expected error")
        val text = err.toString()
        assertTrue(text.contains("xx"), text)
        assertTrue(text.contains("^"), text)
        assertEquals("xx", err.snippet)
        assertEquals(1, err.col)
    }

    @Test
    fun `empty comma chunk is an error`() {
        assertTrue(Parse.int.sepBy(",").parse("1,,2").isErr)
        assertTrue("1,,2".parseOrError<List<Int>>().isErr)
    }

    @Test
    fun `ints extract from noisy text`() {
        assertEquals(listOf(-3, 10, 0), Parse.ints.parse("x=-3 y=10 z=0").getOrThrow())
    }

    @Test
    fun `leaves do not skip leading space`() {
        assertTrue(Parse.int.parse(" 42").isErr)
        assertEquals(listOf(1, 2, 3), "1 2 3".parse<List<Int>>())
    }

    @Test
    fun `Double stops at the next delimiter like Int`() {
        assertEquals(listOf(3.14, 2.0), Parse.double.sepBy(",").parse("3.14,2").getOrThrow())
        assertEquals(-25.0, Parse.double.parse("-2.5e1").getOrThrow())
    }

    @Test
    fun `sepBy is strict and does not consult the ladder`() {
        assertTrue(Parse.int.sepBy(";").parse("1\n2").isErr)
        assertEquals(listOf(1, 2), Parse.int.sepBy(";").parse("1;2").getOrThrow())
    }

    @Test
    fun `named Sep specs`() {
        assertEquals(Sep.Hws, Sep.parseSpec("hws").getOrThrow())
        assertEquals(Sep.Newline(true), Sep.parseSpec("line").getOrThrow())
        assertEquals(Sep.Blank(true), Sep.parseSpec("blocks").getOrThrow())
        assertEquals(Sep.Glued, Sep.parseSpec("glued").getOrThrow())
        assertEquals(Sep.comma, Sep.parseSpec("comma").getOrThrow())
        assertEquals(Sep.Exact(","), Sep.parseSpec(",").getOrThrow())
        assertEquals(listOf(1, 2, 3), Parse.int.sepBy("comma").parse("1, 2, 3").getOrThrow())
        assertEquals(listOf(1, 2), Parse.int.sepBy(Sep.comma).parse("1,\t2").getOrThrow())
        assertTrue(Parse.int.sepBy(",").parse("1, 2, 3").isErr)
        assertTrue(Sep.parseSpec("nl").isFailure)
        assertTrue(Sep.parseSpec("ws").isFailure)
        assertTrue(Sep.parseSpec("").isFailure)
        assertEquals(listOf(1, 2), Parse.int.sepBy("hws").parse("1  2").getOrThrow())
        assertTrue(Parse.int.sepBy("nl").parse("1\n2").isErr)
        assertTrue(Parse.int.sepBy("").parse("1,2").isErr)
    }

    @Test
    fun `glued repeats an element across newlines`() {
        assertEquals(
            listOf(Dirs.N, Dirs.E, Dirs.S, Dirs.W, Dirs.N),
            Parse.glued(Parse.dir).parse("^>v<\n^").getOrThrow()
        )
        assertEquals(
            listOf(Dirs.N, Dirs.E, Dirs.S, Dirs.W),
            Parse.glued(Parse.dir).parse("^>v<").getOrThrow()
        )
        assertTrue(Parse.glued(Parse.dir).parse("^>v<x").isErr)
    }

    @Test
    fun `Cursor preview always quotes`() {
        assertEquals("\"short\"", Cursor.preview("short"))
        assertTrue(Cursor.preview("abcdefghijklmnopqr").startsWith("\"abcdefghijklmnop"))
        assertTrue(Cursor.preview("abcdefghijklmnopqr").endsWith("…\""))
    }

    @Test
    fun `Layer 1 wrong nesting names the selected separator`() {
        val err = "1 2\n3 4".parseOrError<List<Int>>()
        assertTrue(err.isErr, err.toString())
        val text = err.errorOrNull()!!.message
        assertTrue(text.contains("separator"), text)
        assertTrue(text.contains("Layer 1"), text)
    }

    @Test
    fun `explainSeparator reports the ladder choice`() {
        val text = Parse.explainSeparator("1,2,3\n")
        assertTrue(text.contains("\",\""), text)
    }

    @Test
    fun `Parse regex is anchored at the current position`() {
        val hex = Parse.regex("[0-9a-fA-F]+".toRegex(), "hex")
        assertEquals("dead", hex.parse("dead").getOrThrow())
        assertEquals("DEAD", hex.parse("DEAD").getOrThrow())
        assertTrue(hex.parseFrom(Cursor("zzdead")).isErr)
        assertEquals(
            listOf("dead"),
            Parse.extract("[0-9a-fA-F]+".toRegex(), Parse.rest).parse("zzdead").getOrThrow().map { it.value }
        )
        assertEquals("ff", Parse.lit("0x").thenKeep(hex).parse("0xff").getOrThrow())
        assertTrue(hex.parse("dead!").isErr)
        val asStar = Parse.regex("a*".toRegex(), "as")
        assertTrue(asStar.parseFrom(Cursor("bbb")).isErr)
        assertEquals(null, asStar.opt().parseFrom(Cursor("bbb")).getOrThrow())
        assertEquals("aaa", asStar.parse("aaa").getOrThrow())
    }

    @Test
    fun `short names words csv glued int`() {
        assertEquals(42, Parse.int.parse("42").getOrThrow())
        assertEquals(9L, Parse.long.parse("9").getOrThrow())
        assertEquals(listOf(1, 2, 3), Parse.int.words().parse("1  2  3").getOrThrow())
        assertEquals(listOf(1, 2), Parse.words(Parse.int).parse("1  2").getOrThrow())
        assertEquals(listOf(1, 2, 3), Parse.int.csv().parse("1, 2, 3").getOrThrow())
        assertEquals(listOf(1, 2), Parse.csv(Parse.int).parse("1,2").getOrThrow())
        assertEquals(
            listOf(listOf(1, 2), listOf(3, 4)),
            Parse.int.words().lines().parse("1 2\n3 4").getOrThrow()
        )
        assertEquals(
            listOf(Dirs.N, Dirs.E, Dirs.S, Dirs.W),
            Parse.dir.glued().parse("^>v<").getOrThrow()
        )
    }

    @Test
    fun `parseExact is leftover on normalized window`() {
        assertEquals(42, Parse.int.parseExact("42").getOrThrow())
        assertTrue(Parse.int.parseExact("42\n").isErr)
        assertEquals(listOf(42), Parse.of<List<Int>>().parseExact("42\n").getOrThrow())
    }

    @Test
    fun `malformed collection is committed attempt restores empty failure`() {
        val list = Parse.int.sepBy(",")
        val c = Cursor("1,x")
        assertTrue(list.parseFrom(c).isErr)
        assertEquals(0, c.absolutePos)
        assertTrue(list.opt().parseFrom(Cursor("1,x")).isErr)
        assertTrue((list or Parse.pure(listOf(0))).parse("1,x").isErr)
        assertEquals(null, list.attempt().opt().parseFrom(Cursor("1,x")).getOrThrow())
        assertEquals(listOf(0), (list.attempt() or Parse.pure(listOf(0))).parseFrom(Cursor("1,x")).getOrThrow())
        val overflow = "1,2147483648"
        assertTrue(list.opt().parse(overflow).isErr)
        assertEquals(null, list.attempt().opt().parseFrom(Cursor(overflow)).getOrThrow())
    }

    @Test
    fun `cut makes even empty failure committed`() {
        val p = Parse.lit("foo").cut() or Parse.lit("bar")
        assertTrue(p.parse("bar").isErr)
        assertTrue((Parse.lit("foo") or Parse.lit("bar")).parse("bar").isOk)
    }

    @Test
    fun `flatMap zip thenKeep keepThen between`() {
        val int = Parse.int
        val pair = int.keepThen(Parse.lit(",")).zip(int)
        assertEquals(3 to 4, pair.parse("3,4").getOrThrow())
        assertEquals(3 to 4, Parse.zip(int, Parse.lit("x").thenKeep(int)).parse("3x4").getOrThrow())
        assertEquals(7, int.keepThen(Parse.lit("x")).parse("7x").getOrThrow())
        assertEquals(9, Parse.lit("x").thenKeep(int).parse("x9").getOrThrow())
        assertEquals(8, int.between(Parse.lit("("), Parse.lit(")")).parse("(8)").getOrThrow())
        assertTrue(int.between(Parse.lit("("), Parse.lit(")")).parse("8").isErr)
        val twice = int.flatMap { n -> Parse.lit(",").thenKeep(int).map { n to it } }
        assertEquals(2 to 9, twice.parse("2,9").getOrThrow())
        assertTrue(pair.opt().parseFrom(Cursor("3,x")).isErr)
    }

    @Test
    fun `sepBy error path uses the element index`() {
        val err = Parse.int.sepBy(",").parse("1,2,x").errorOrNull()!!
        assertTrue(err.path.contains("[2]"), err.path)
        assertEquals(5, err.col)
    }

    @Test
    fun `ParseError line col snippet are derived from offset`() {
        val err = ParseError.at("a\nbX", 3, "boom")
        assertEquals(2, err.line)
        assertEquals(2, err.col)
        assertEquals("bX", err.snippet)
        assertTrue(err.toString().contains("2:2"))
    }

    @Test
    fun `incomplete Double exponent is not consumed`() {
        val incomplete = Cursor("1e+")
        assertEquals(1.0, Parse.double.parseFrom(incomplete).getOrThrow())
        assertEquals("e+", incomplete.rest)
    }

    @Test
    fun `Blank extra LFs are one separator not interior empty blocks`() {
        val text = "a\n\n\n\nb"
        val blank = Sep.splitRanges(text, 0, text.length, Sep.Blank(false))
        assertEquals(listOf(0 to 1, 5 to 6), blank)
        val exact = Sep.splitRanges(text, 0, text.length, Sep.Exact("\n\n"))
        assertEquals(listOf(0 to 1, 3 to 3, 5 to 6), exact)
    }

    @Test
    fun `Boolean unknown word is a committed failure`() {
        assertTrue(Parse.boolean.opt().parseFrom(Cursor("truth")).isErr)
        assertTrue((Parse.boolean or Parse.pure(false)).parse("truth").isErr)
        assertEquals(null, Parse.boolean.opt().parse("").getOrThrow())
    }

    @Test
    fun `Int overflow is a committed failure`() {
        val overflow = "2147483648"
        assertTrue(Parse.int.parse(overflow).isErr)
        assertTrue(Parse.int.opt().parseFrom(Cursor(overflow)).isErr)
        assertTrue((Parse.int or Parse.word.map { 0 }).parse(overflow).isErr)
        val longOverflow = "9223372036854775808"
        assertTrue(Parse.long.opt().parseFrom(Cursor(longOverflow)).isErr)
    }

    @Test
    fun `ParseError path joins an index without a dot`() {
        val err = ParseError("bad").inField("cnt").inField("[2]").inField("rounds")
        assertEquals("rounds[2].cnt", err.path)
    }

    @Test
    fun `Cursor restore cannot move left of the window base`() {
        val sub = Cursor("abcdef").absoluteWindow(2, 6)
        assertFailsWith<IllegalArgumentException> { sub.restore(0) }
        sub.restore(2)
        assertEquals(2, sub.absolutePos)
    }

    @Test
    fun `empty quoted separator is rejected`() {
        assertTrue(Sep.parseSpec("''").isFailure)
        assertTrue(Sep.parseSpec("\"\"").isFailure)
        assertTrue(Parse.int.sepBy("''").parse("123").isErr)
    }

    @Test
    fun `empty takeUntil stop is rejected`() {
        assertTrue(Cursor("abc").takeUntilWindow("").isErr)
        assertTrue(Parse.valueUntil("", Parse.int).parse("42").isErr)
    }

    @Test
    fun `Line on an empty window is an empty line`() {
        assertEquals("", Parse.line.parse("").getOrThrow().value)
        assertEquals("", Parse.line.parse("\n").getOrThrow().value)
        assertEquals(
            listOf("a", "", "b"),
            Parse.line.sepBy("\n").parse("a\n\nb").getOrThrow().map { it.value }
        )
    }

    @Test
    fun `quoted separator escapes`() {
        assertEquals(Sep.Exact("\n"), Sep.parseSpec("'\\n'").getOrThrow())
        assertEquals(Sep.Exact("\t"), Sep.parseSpec("'\\t'").getOrThrow())
        assertEquals(Sep.Exact("\\"), Sep.parseSpec("'\\\\'").getOrThrow())
        assertEquals(Sep.Exact("\n"), Sep.parseSpec("'\n'").getOrThrow())
        assertEquals(Sep.Exact(","), Sep.parseSpec("\",\"").getOrThrow())
        assertTrue(Sep.parseSpec("'\\x'").isFailure)
        assertTrue(Sep.parseSpec("'\\r'").isFailure)
    }

    @Test
    fun `sepBy1 lines1 blocks1 on empty input are empty failures`() {
        val one = Parse.int.sepBy1(",") or Parse.pure(listOf(0))
        assertEquals(listOf(0), one.parse("").getOrThrow())
        val lines = Parse.lines1(Parse.int) or Parse.pure(listOf(-1))
        assertEquals(listOf(-1), lines.parse("").getOrThrow())
        val blocks = Parse.blocks1(Parse.int) or Parse.pure(listOf(-2))
        assertEquals(listOf(-2), blocks.parse("").getOrThrow())
        assertEquals(listOf(1, 2), Parse.int.sepBy1(",").parse("1,2").getOrThrow())
    }

    @Test
    fun `Char always consumes one character`() {
        assertEquals(null, Parse.char.opt().parse("").getOrThrow())
        assertEquals('x', Parse.char.opt().parse("x").getOrThrow())
        val onlyA = Parse.from<Char> { c ->
            Parse.char.parseFrom(c).flatMap { ch ->
                if (ch == 'a') Parsed.ok(ch) else Parsed.err(c.error("expected 'a', got '$ch'"))
            }
        }
        assertTrue(onlyA.opt().parseFrom(Cursor("b")).isErr)
        assertEquals(null, onlyA.opt().parse("").getOrThrow())
    }

    @Test
    fun `detached ParseError has no fake 1-1 position`() {
        assertEquals("parse error: bad value", ParseError("bad value").toString())
        assertEquals("parse error (n): bad value", ParseError("bad value").inField("n").toString())
        val empty = Cursor("").error("expected Int")
        assertTrue(empty.toString().contains("1:1"))
        assertTrue(empty.toString().contains("expected Int"))
    }

    @Test
    fun `validate attaches a semantic error to the token start`() {
        val turn = Parse.regex("[LR]\\d+".toRegex(), "turn").validate { s ->
            s.drop(1).toIntOrNull()?.let { n ->
                Result.success(if (s.first() == 'L') -n else n)
            } ?: Result.failure(IllegalArgumentException("invalid turn"))
        }
        assertEquals(-12, turn.parse("L12").getOrThrow())
        assertEquals(4, turn.parse("R4").getOrThrow())
        val positive = Parse.int.validate { n ->
            if (n > 0) Result.success(n) else Result.failure(IllegalArgumentException("must be positive"))
        }
        val err = positive.parse("-4").errorOrNull()!!
        assertEquals("must be positive", err.message)
        assertEquals(1, err.col)
        assertTrue(err.source != null)
    }

    @Test
    fun `Cursor preview escapes control characters`() {
        assertEquals("\"a\\nb\"", Cursor.preview("a\nb"))
        assertEquals("\"a\\t\\\"\\\\\"", Cursor.preview("a\t\"\\"))
        assertTrue(Cursor.preview("\u0001").contains("\\u0001"))
    }

    @Test
    fun `Cursor charAt stays inside the window`() {
        val sub = Cursor("abcdef").absoluteWindow(2, 6)
        assertEquals('c', sub.charAt(0))
        assertEquals('f', sub.charAt(sub.remaining - 1))
        assertFailsWith<IllegalArgumentException> { sub.charAt(sub.remaining) }
        assertFailsWith<IllegalArgumentException> { sub.charAt(-1) }
    }

    @Test
    fun `empty typed separator is rejected`() {
        val err = Parse.int.sepBy(Sep.Exact("")).parse("123").errorOrNull()!!
        assertTrue(err.message.contains("empty separator"), err.message)
        assertEquals(listOf(1, 2), Parse.int.sepBy(Sep.Exact(",", dropEmpty = true)).parse("1,,2").getOrThrow())
    }

    @Test
    fun `Layer 1 comma trims outer horizontal padding`() {
        assertEquals(listOf(1, 2, 3), "  1,2,3  ".parse<List<Int>>())
    }

    @Test
    fun `either drops a conflicting path when merging`() {
        val left = Parse.field("a", Parse.lit("foo"))
        val right = Parse.field("b", Parse.lit("bar"))
        val err = (left or right).parse("x").errorOrNull()!!
        assertEquals("", err.path)
        assertTrue(err.message.contains("one of"), err.message)
    }

    @Test
    fun `either flattens nested expected one of`() {
        val a = Parse.from<Int> { c -> Parsed.err(c.error("expected A")) }
        val b = Parse.from<Int> { c -> Parsed.err(c.error("expected B")) }
        val c = Parse.from<Int> { c -> Parsed.err(c.error("expected C")) }
        val err = (a or b or c).parse("x").errorOrNull()!!
        assertEquals("expected one of: A | B | C", err.message)
        assertTrue(!err.message.contains("one of: one of:"))
    }

    @Test
    fun `either does not merge a semantic error into expected one of`() {
        val expected = Parse.from<Int> { c -> Parsed.err(c.error("expected identifier")) }
        val semantic = Parse.from<Int> { c -> Parsed.err(c.error("invalid Int: 999999999999")) }
        val err = (expected or semantic).parse("x").errorOrNull()!!
        assertEquals("invalid Int: 999999999999", err.message)
        assertTrue(!err.message.contains("one of"))
    }

    @Test
    fun `emap positions a detached error at the token start`() {
        val parser = Parse.regex("\\d+".toRegex(), "number").emap { _ ->
            Parsed.err(ParseError("semantic failure"))
        }
        val c = Cursor("xx42yy")
        c.advance(2)
        val err = parser.parseFrom(c).errorOrNull()!!
        assertEquals(c.origin, err.source)
        assertEquals(2, err.offset)
        assertEquals(3, err.col)
        assertEquals(4, c.absolutePos)
        val kept = Parse.regex("\\d+".toRegex(), "number").emap { _ ->
            Parsed.err(ParseError.at("explicitly-positioned", 9, "explicit"))
        }
        val explicit = kept.parse("42").errorOrNull()!!
        assertEquals("explicitly-positioned", explicit.source)
        assertEquals(9, explicit.offset)
    }

    @Test
    fun `Cursor peek does not overflow advance is strict`() {
        val c = Cursor("abc")
        c.advance(1)
        assertEquals("bc", c.peek(Int.MAX_VALUE))
        assertEquals("", c.peek(-3))
        assertFailsWith<IllegalArgumentException> { c.advance(c.remaining + 1) }
        c.advance(c.remaining)
        assertTrue(c.isEmpty)
    }

    @Test
    fun `extract rejects a zero-width match`() {
        val err = Parse.extract("\\d*".toRegex(), Parse.int).parse("a1").errorOrNull()!!
        assertTrue(err.message.contains("empty string"), err.message)
        assertEquals(1, err.col)
        val c = Cursor("a1")
        assertTrue(Parse.extract("\\d*".toRegex(), Parse.int).parseFrom(c).isErr)
        assertEquals(0, c.absolutePos)
    }

    @Test
    fun `valueUntil consumes the stop literal even on fragment failure`() {
        val c = Cursor("xx|rest")
        assertTrue(Parse.valueUntil("|", Parse.int).parseFrom(c).isErr)
        assertEquals(3, c.absolutePos)
        assertEquals("rest", c.rest)
    }

    @Test
    fun `sepBy typed Exact and named specs`() {
        assertEquals(listOf(10, 20, 30), Parse.int.sepBy(Sep.Exact(",")).parse("10,20,30").getOrThrow())
        assertEquals(listOf(1, 2, 3), Parse.int.sepBy(Sep.Hws).parse("1  2  3").getOrThrow())
        assertEquals(listOf(1, 2), Parse.int.sepBy(Sep.line).parse("1\n2").getOrThrow())
        assertEquals(listOf(1, 2), Parse.int.sepBy(Sep.blocks).parse("1\n\n2").getOrThrow())
        assertEquals(listOf(1, 2), Parse.int.sepBy1(Sep.Exact(",")).parse("1,2").getOrThrow())
    }
}
