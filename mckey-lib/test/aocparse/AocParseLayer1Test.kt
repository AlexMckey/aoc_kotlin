package aocparse

import org.junit.jupiter.api.Test
import pos.Dirs
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

@Fmt("{cnt} {color}")
data class Cube(val cnt: Int, val color: Word)

@Fmt("{cubes:, }")
data class Round(val cubes: List<Cube>)

@Fmt("Game {id}: {rounds:; }")
data class Game(val id: Int, val rounds: List<Round>)

@Fmt("{center}){sat}")
data class Orbit(val center: Word, val sat: Word)

@Fmt("{from}-{to}")
data class Range(val from: Int, val to: Int)

@Fmt("Card ~{id}: {win:hws} | {you:hws}")
data class Card(val id: Int, val win: List<Int>, val you: List<Int>)

@Fmt("{vals:,}")
data class Csv(val vals: List<Int>)

@Fmt("{from}-to-{to} map:")
data class MapHeader(val from: Word, val to: Word)

@Fmt("{{{inner}}}")
data class Braced(val inner: Int)

@Fmt("A: {a}\nB: {b}")
data class Rec(val a: Int, val b: Int)

@Fmt("{items:blocks}")
data class Recs(val items: List<Rec>)

@Fmt("{label} {path:glued}")
data class CharsPath(val label: Word, val path: List<Char>)

@Fmt("{maze}\n\n{path:glued}")
data class DirPath(val maze: Word, val path: Array<pos.Dir>) {
    override fun equals(other: Any?) =
        other is DirPath && maze == other.maze && path.contentEquals(other.path)
    override fun hashCode() = maze.hashCode() * 31 + path.contentHashCode()
}

@Fmt("{path:glued}")
data class Moves(val path: List<pos.Dir>)

@Fmt("{rows:\n}")
data class Sheet(val rows: List<Line>)

@Fmt("{dir}{count}")
data class Seg(val dir: pos.Dir, val count: Int)

@Fmt("x~~{n}")
data class Tilde(val n: Int)

data class Wrap(val n: Int)

data class PairInt(val a: Int, val b: Int)

@Fmt("{xs:hws}")
data class Xs(val xs: List<Int>)

@Fmt("{a:,}\n{b:,}")
data class PairWires(val a: List<Int>, val b: List<Int>)

data class TwoLists(val a: List<Int>, val b: List<Int>)

@Fmt("{vals:comma}")
data class PaddedCsv(val vals: List<Int>)

@Fmt("{flag},{n}")
data class BoolEntry(val flag: Boolean, val n: Int)

@Fmt("{color},{n}")
data class Colored(val color: Color, val n: Int)

data class Id(val value: String)

@Fmt("{id}:{n}")
data class IdEntry(val id: Id, val n: Int)

@Fmt("{xs:'}'}")
data class Closed(val xs: List<Int>)

@Fmt("{xs:'{'}")
data class Opened(val xs: List<Int>)

@Fmt("{a}{b}")
data class AdjInt(val a: Int, val b: Int)

@Fmt("{digits}{n}")
data class Dig(val digits: Digits, val n: Int)

@Fmt("{bits}{n}")
data class PackedBits(val bits: Bits, val n: Int)

data class PairWord(val left: Word, val right: Word)

@Fmt("{xs:\",\"}")
data class Dq(val xs: List<Int>)

sealed interface Payload {
    @Fmt("{xs:,}")
    data class Nums(val xs: List<Int>) : Payload
    @Fmt("none")
    data object None : Payload
}

sealed interface BoxN {
    @Fmt("{n}")
    data class N(val n: Int) : BoxN
}

sealed interface TurnLR {
    @Fmt("{n}L")
    data class Left(val n: Int) : TurnLR
    @Fmt("{n}R")
    data class Right(val n: Int) : TurnLR
}

class AocParseLayer1Test {

    @Test
    fun `Cube Round Game 2023-02`() {
        assertEquals(Cube(3, Word("blue")), "3 blue".parse<Cube>())

        assertEquals(
            Round(listOf(Cube(1, Word("red")), Cube(2, Word("green")), Cube(3, Word("blue")))),
            "1 red, 2 green, 3 blue".parse<Round>()
        )

        val g = "Game 1: 3 blue, 4 red; 1 red, 2 green, 6 blue".parse<Game>()
        assertEquals(1, g.id)
        assertEquals(2, g.rounds.size)
        assertEquals(listOf("blue", "red"), g.rounds.first().cubes.map { it.color.value })
    }

    @Test
    fun `Orbit without regex escaping`() {
        assertEquals(Orbit(Word("COM"), Word("B")), "COM)B".parse<Orbit>())
    }

    @Test
    fun `Range`() {
        assertEquals(Range(10, 25), "10-25".parse<Range>())
    }

    @Test
    fun `Card with tilde and two List Int fields`() {
        val c = "Card  1: 41 48 83 86 17 | 83 86  6 31 17  9 48 53".parse<Card>()
        assertEquals(1, c.id)
        assertEquals(listOf(41, 48, 83, 86, 17), c.win)
        assertEquals(listOf(83, 86, 6, 31, 17, 9, 48, 53), c.you)
    }

    @Test
    fun `csv collection field`() {
        assertEquals(Csv(listOf(1, 2, 3)), "1,2,3".parse<Csv>())
        assertTrue("1,,3".parseOrError<Csv>().isErr)
    }

    @Test
    fun `MapHeader with embedded literals`() {
        assertEquals(
            MapHeader(Word("seed"), Word("soil")),
            "seed-to-soil map:".parse<MapHeader>()
        )
    }

    @Test
    fun `literal braces via doubled braces`() {
        assertEquals(Braced(42), "{42}".parse<Braced>())
    }

    @Test
    fun `List Game via Layer 1 over Layer 2`() {
        val input = """
            Game 1: 3 blue, 4 red; 1 red, 2 green
            Game 2: 1 blue, 2 green
        """.trimIndent()
        assertEquals(listOf(1, 2), input.parse<List<Game>>().map { it.id })
    }

    @Test
    fun `field error path includes name`() {
        val err = Parse.of<Cube>().parse("xx blue").errorOrNull()
        assertTrue(err != null && (err.path.contains("cnt") || err.toString().contains("cnt")), err.toString())
    }

    @Test
    fun `single-field data class without Fmt`() {
        assertEquals(Wrap(42), "42".parse<Wrap>())
    }

    @Test
    fun `blank-line collection via items blocks`() {
        assertEquals(
            Recs(listOf(Rec(1, 2), Rec(3, 4))),
            "A: 1\nB: 2\n\nA: 3\nB: 4".parse<Recs>()
        )
        assertEquals(Recs(listOf(Rec(1, 2))), "A: 1\nB: 2".parse<Recs>())
    }

    @Test
    fun `glued chars and dirs field specs`() {
        val chars = "go <v\n>>".parse<CharsPath>()
        assertEquals("go", chars.label.value)
        assertEquals(listOf('<', 'v', '>', '>'), chars.path)

        val dirs = "ab\n\n<v\n>>".parse<DirPath>()
        assertEquals(listOf(Dirs.W, Dirs.S, Dirs.E, Dirs.E), dirs.path.toList())
    }

    @Test
    fun `glued path of dirs`() {
        assertEquals(
            Moves(listOf(Dirs.N, Dirs.E, Dirs.S, Dirs.W)),
            "^>v<".parse<Moves>()
        )
        val err = "^X>".parseOrError<Moves>()
        assertTrue(err.isErr, err.toString())
        assertTrue(err.errorOrNull()!!.message.contains("direction"), err.toString())
    }

    @Test
    fun `rows newline keeps Line trailing spaces`() {
        assertEquals(
            listOf("12 3", " 4 5", "+  *  "),
            "12 3\n 4 5\n+  *  ".parse<Sheet>().rows.map { it.value }
        )
        assertEquals(
            listOf("12 3", "", " 4 5"),
            "12 3\n\n 4 5".parse<Sheet>().rows.map { it.value }
        )
    }

    @Test
    fun `dir count glued segment`() {
        assertEquals(Seg(Dirs.E, 8), "R8".parse<Seg>())
        assertEquals(Seg(Dirs.N, 12), "U12".parse<Seg>())
    }

    @Test
    fun `literal tilde is written as double tilde`() {
        assertEquals(Tilde(7), "x~7".parse<Tilde>())
    }

    @Test
    fun `named hws spec splits on horizontal whitespace`() {
        assertEquals(Xs(listOf(1, 2, 3)), "1  2  3".parse<Xs>())
    }

    @Test
    fun `optional fields and discard markers are rejected`() {
        val opt = assertFailsWith<IllegalStateException> {
            Parse.fmt<Range>("{from?}-{to}")
        }
        assertTrue(opt.message!!.contains("optional"), opt.message)

        val disc = assertFailsWith<IllegalStateException> {
            Parse.fmt<Range>("{_}{from}-{to}")
        }
        assertTrue(disc.message!!.contains("{_}"), disc.message)
    }

    @Test
    fun `unknown field lists available names`() {
        val err = assertFailsWith<IllegalStateException> {
            Parse.fmt<Range>("{from}-{too}")
        }
        assertTrue(err.message!!.contains("too"), err.message)
        assertTrue(err.message!!.contains("Available"), err.message)
        assertTrue(err.message!!.contains("to"), err.message)
    }

    @Test
    fun `Parse fmt explicit without annotation`() {
        val p = Parse.fmt<PairInt>("{a}|{b}")
        assertEquals(PairInt(3, 7), p.parse("3|7").getOrThrow())
    }

    @Test
    fun `collection field in mixed template needs spec`() {
        val err = assertFailsWith<IllegalStateException> {
            Parse.fmt<TwoLists>("{a}\n{b}")
        }
        assertTrue(err.message!!.contains(":spec") || err.message!!.contains("collection"), err.message)
    }

    @Test
    fun `two comma-lists split by a newline`() {
        assertEquals(
            PairWires(listOf(1, 2, 3), listOf(4, 5)),
            "1,2,3\n4,5".parse<PairWires>()
        )
    }

    @Test
    fun `items blocks on CRLF input`() {
        assertEquals(
            Recs(listOf(Rec(1, 2), Rec(3, 4))),
            "A: 1\r\nB: 2\r\n\r\nA: 3\r\nB: 4".parse<Recs>()
        )
    }

    @Test
    fun `csv collection field is strict about spaces`() {
        assertTrue("1, 2, 3".parseOrError<Csv>().isErr)
    }

    @Test
    fun `vals comma pads optional spaces around commas`() {
        assertEquals(PaddedCsv(listOf(1, 2, 3)), "1,2,3".parse<PaddedCsv>())
        assertEquals(PaddedCsv(listOf(1, 2, 3)), "1, 2, 3".parse<PaddedCsv>())
        assertTrue("1,,3".parseOrError<PaddedCsv>().isErr)
    }

    @Test
    fun `nested collection path is rounds i cubes j cnt`() {
        val err = Parse.of<Game>().parse("Game 1: 3 blue, 4 red; 1 red, xx green").errorOrNull()!!
        assertEquals("rounds[1].cubes[1].cnt", err.path)
    }

    @Test
    fun `Boolean before punctuation isolates to the literal`() {
        assertEquals(BoolEntry(true, 1), "true,1".parse<BoolEntry>())
        assertEquals(BoolEntry(false, 0), "false,0".parse<BoolEntry>())
    }

    @Test
    fun `derived enum before punctuation isolates to the literal`() {
        assertEquals(Colored(Color.Red, 1), "Red,1".parse<Colored>())
    }

    @Test
    fun `Word wrapper is not treated as SelfDelimited`() {
        Parse.register(Parse.word.map { Id(it.value) })
        assertEquals(IdEntry(Id("abc"), 42), "abc:42".parse<IdEntry>())
        assertEquals("abc", "abc:42".parse<IdEntry>().id.value)
    }

    @Test
    fun `quoted brace separator is a field closer not a template closer`() {
        assertEquals(Closed(listOf(1, 2, 3)), "1}2}3".parse<Closed>())
        assertEquals(Opened(listOf(1, 2, 3)), "1{2{3".parse<Opened>())
    }

    @Test
    fun `double-quoted separator spec is accepted`() {
        assertEquals(Dq(listOf(1, 2, 3)), "1,2,3".parse<Dq>())
    }

    @Test
    fun `adjacent Int fields are greedy not split`() {
        val err = "12".parseOrError<AdjInt>()
        assertTrue(err.isErr, err.toString())
        assertTrue(err.errorOrNull()!!.message.contains("Int"), err.toString())
        assertTrue("1 2".parseOrError<AdjInt>().isErr)
        assertTrue("12".parseOrError<Dig>().isErr)
        assertTrue("10".parseOrError<PackedBits>().isErr)
        assertEquals(PackedBits(Bits(listOf(true, false)), 4), "#.4".parse<PackedBits>())
    }

    @Test
    fun `unbounded field without a literal boundary is a derive error`() {
        val err = assertFailsWith<IllegalStateException> {
            Parse.fmt<PairWord>("{left}{right}")
        }
        assertTrue(err.message!!.contains("literal boundary"), err.message)
        val tilde = assertFailsWith<IllegalStateException> {
            Parse.fmt<PairWord>("{left}~:{right}")
        }
        assertTrue(
            tilde.message!!.contains("not ~") || tilde.message!!.contains("literal"),
            tilde.message
        )
    }

    @Test
    fun `multiline Fmt stripMargin is opt-in`() {
        @Fmt(
            """
            |X+{x}
            """,
            margin = true,
        )
        data class Ax(val x: Int)
        assertEquals(Ax(3), "X+3".parse<Ax>())

        val missing = assertFailsWith<IllegalStateException> {
            Parse.fmt<Wrap>("X+{n}", margin = true)
        }
        assertTrue(missing.message!!.contains("margin"), missing.message)
    }

    @Test
    fun `enum keeps the furthest inner error`() {
        val inner = "toggle x=12, y=oops".parseOrError<Cmd>()
        assertTrue(inner.isErr, inner.toString())
        val err = inner.errorOrNull()!!
        assertTrue(err.message.contains("Int"), err.toString())
        assertTrue(!err.message.contains("Toggle |"), err.toString())
        assertTrue(err.path.contains("y"), err.path)
        assertTrue(err.col > 1, err.toString())
        val miss = "xyz".parseOrError<Cmd>()
        assertTrue(miss.errorOrNull()!!.message.contains("Toggle"), miss.toString())
        assertEquals(1, miss.errorOrNull()!!.col)
    }

    @Test
    fun `enum merges same-offset errors and keeps overflow committed`() {
        val miss = "12X".parseOrError<TurnLR>().errorOrNull()!!
        assertTrue(miss.message.contains("one of"), miss.message)
        assertEquals(3, miss.col)

        val overflow = "2147483648"
        val c = Cursor(overflow)
        assertTrue(Parse.of<BoxN>().parseFrom(c).isErr)
        assertEquals(overflow.length, c.absolutePos)
        val err = overflow.parseOrError<BoxN>().errorOrNull()!!
        assertEquals(1, err.col)
        assertTrue(err.message.contains("Int"), err.message)
    }

    @Test
    fun `malformed collection inside an enum case is committed for public or`() {
        val inner = "1,2,x".parseOrError<Payload>().errorOrNull()!!
        assertTrue(inner.message.contains("Int"), inner.message)
        assertEquals(5, inner.col)
        assertTrue(inner.committed)
        val c = Cursor("1,2,x")
        val recovered = Parse.of<Payload>() or Parse.pure(Payload.None)
        assertTrue(recovered.parseFrom(c).isErr)
        assertEquals(0, c.absolutePos)
        val viaAttempt = Parse.of<Payload>().attempt() or Parse.pure(Payload.None)
        assertEquals(Payload.None, viaAttempt.parseFrom(Cursor("1,2,x")).getOrThrow())
    }

    @Test
    fun `nested error path skips the dot before an index`() {
        val err = ParseError("bad")
            .inField("value")
            .inField("[2]")
            .inField("rows")
            .inField("[1]")
            .inField("blocks")
        assertEquals("blocks[1].rows[2].value", err.path)
    }

    @Test
    fun `space in template is exact not a tab`() {
        @Fmt("{a} {b}")
        data class PairSp(val a: Int, val b: Int)
        assertEquals(PairSp(1, 2), "1 2".parse<PairSp>())
        assertTrue("1\t2".parseOrError<PairSp>().isErr)
    }
}
