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

@Fmt("Card ~{id}: {win: } | {you: }")
data class Card(val id: Int, val win: List<Int>, val you: List<Int>)

@Fmt("X{_}{x}, Y{_}{y}")
data class Pos(val x: Long, val y: Long)

@Fmt("{vals}")
data class Csv(@sepBy(",") val vals: List<Int>)

@Fmt("{from}-to-{to} map:")
data class MapHeader(val from: Word, val to: Word)

@Fmt("{{{inner}}}")
data class Braced(val inner: Int)

@Fmt("A: {a}\nB: {b}")
data class Rec(val a: Int, val b: Int)

@Fmt("{items:\n\n}")
data class Recs(val items: List<Rec>)

@Fmt("{label} {path#chars}")
data class CharsPath(val label: Word, val path: Array<Char>) {
    override fun equals(other: Any?) =
        other is CharsPath && label == other.label && path.contentEquals(other.path)
    override fun hashCode() = label.hashCode() * 31 + path.contentHashCode()
}

@Fmt("{maze}\n\n{path#dirs}")
data class DirPath(val maze: Word, val path: Array<pos.Dir>) {
    override fun equals(other: Any?) =
        other is DirPath && maze == other.maze && path.contentEquals(other.path)
    override fun hashCode() = maze.hashCode() * 31 + path.contentHashCode()
}

@Fmt("{path}")
data class Moves(@dirs val path: List<pos.Dir>)

@Fmt("{rows:\n}")
data class Sheet(val rows: List<Line>)

@Fmt("{dir}{count}")
data class Seg(val dir: pos.Dir, val count: Int)

data class Wrap(val n: Int)

data class PairInt(val a: Int, val b: Int)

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
    fun `Game render roundtrip`() {
        val p = Parse.of<Game>()
        val raw = "Game 2: 1 green, 3 red; 2 blue"
        val parsed = p.parse(raw).getOrThrow()
        assertEquals(Parsed.ok(parsed), p.parse(p.render(parsed)))
    }

    @Test
    fun `Orbit without regex escaping`() {
        assertEquals(Orbit(Word("COM"), Word("B")), "COM)B".parse<Orbit>())
        assertEquals("COM)B", Parse.of<Orbit>().render(Orbit(Word("COM"), Word("B"))))
    }

    @Test
    fun `Range`() {
        assertEquals(Range(10, 25), "10-25".parse<Range>())
        assertEquals("10-25", Parse.of<Range>().render(Range(10, 25)))
    }

    @Test
    fun `Card with tilde and two List Int fields`() {
        val c = "Card  1: 41 48 83 86 17 | 83 86  6 31 17  9 48 53".parse<Card>()
        assertEquals(1, c.id)
        assertEquals(listOf(41, 48, 83, 86, 17), c.win)
        assertEquals(listOf(83, 86, 6, 31, 17, 9, 48, 53), c.you)
    }

    @Test
    fun `Pos with discard markers`() {
        assertEquals(Pos(123L, 456L), "X+123, Y=456".parse<Pos>())
        assertEquals(Pos(7L, 8L), "X=7, Y+8".parse<Pos>())
    }

    @Test
    fun `sep annotation on field`() {
        assertEquals(Csv(listOf(1, 2, 3)), "1,2,3".parse<Csv>())
        assertEquals("1,2,3", Parse.of<Csv>().render(Csv(listOf(1, 2, 3))))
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
        assertEquals("{42}", Parse.of<Braced>().render(Braced(42)))
    }

    @Test
    fun `List Game via Layer 0 over Layer 1`() {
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
    fun `blank-line collection via items sep`() {
        assertEquals(
            Recs(listOf(Rec(1, 2), Rec(3, 4))),
            "A: 1\nB: 2\n\nA: 3\nB: 4".parse<Recs>()
        )
        assertEquals(Recs(listOf(Rec(1, 2))), "A: 1\nB: 2".parse<Recs>())
    }

    @Test
    fun `chars and dirs field modes`() {
        val chars = "go <v\n>>".parse<CharsPath>()
        assertEquals("go", chars.label.value)
        assertEquals(listOf('<', 'v', '>', '>'), chars.path.toList())

        val dirs = "ab\n\n<v\n>>".parse<DirPath>()
        assertEquals(listOf(Dirs.W, Dirs.S, Dirs.E, Dirs.E), dirs.path.toList())
    }

    @Test
    fun `Dirs annotation on a field`() {
        assertEquals(
            Moves(listOf(Dirs.N, Dirs.E, Dirs.S, Dirs.W)),
            "^>v<".parse<Moves>()
        )
    }

    @Test
    fun `rows newline keeps Line trailing spaces`() {
        assertEquals(
            listOf("12 3", " 4 5", "+  *  "),
            "12 3\n 4 5\n+  *  ".parse<Sheet>().rows.map { it.value }
        )
    }

    @Test
    fun `dir count glued segment`() {
        assertEquals(Seg(Dirs.E, 8), "R8".parse<Seg>())
        assertEquals(Seg(Dirs.N, 12), "U12".parse<Seg>())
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
    fun `KSP generated parser is used for annotated Range`() {
        val p: Parse<Range> = Range_FmtParse
        assertEquals(Range(10, 25), p.parse("10-25").getOrThrow())
        assertEquals("10-25", p.render(Range(10, 25)))
        assertTrue(GeneratedParses.lookup(Range::class) === Range_FmtParse)
    }

    @Test
    fun `FmtCheck unknown field lists available names`() {
        val err = assertFailsWith<IllegalStateException> {
            FmtCheck.validateFieldNames(
                Template.parse("{from}-{too}"),
                setOf("from", "to"),
                "Range",
            )
        }
        assertTrue(err.message!!.contains("too"), err.message)
        assertTrue(err.message!!.contains("Available"), err.message)
        assertTrue(err.message!!.contains("to"), err.message)
    }
}
