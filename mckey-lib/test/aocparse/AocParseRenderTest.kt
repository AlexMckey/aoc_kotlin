package aocparse

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

/** M6: parse ∘ render == id on layer 0 / 1 / enum fixtures. */
class AocParseRenderTest {

    private fun <A> roundTrip(p: Parse<A>, value: A) {
        val again = p.parse(p.render(value))
        assertEquals(Parsed.ok(value), again, "render was: ${p.render(value)}")
    }

    @Test
    fun `layer 0 lists and products`() {
        roundTrip(Parse.of<List<Int>>(), listOf(12, 14, 1969))
        roundTrip(Parse.of<List<Pair<Int, Int>>>(), listOf(3 to 4, 1 to 2))
        roundTrip(Parse.of<List<List<Int>>>(), listOf(listOf(1, 2, 3), listOf(4, 5, 6)))
        roundTrip(Parse.of<Triple<Int, Int, Int>>(), Triple(1, 2, 3))
        roundTrip(Parse.int.sepBy(","), listOf(1, 2, 3))
        roundTrip(Parse.lines(Parse.int), listOf(1, 2, 3))
        roundTrip(Parse.pair(Parse.int.sepBy(","), sep = "\n"), listOf(1, 2) to listOf(3, 4))
    }

    @Test
    fun `layer 0 tokens and wrappers`() {
        roundTrip(Parse.word, Word("COM"))
        roundTrip(Parse.digits, Digits(listOf(9, 8, 7)))
        roundTrip(Parse.bits, Bits(listOf(false, true, true, false)))
        roundTrip(Parse.of<Lines<Int>>(), Lines(listOf(1, 2, 3)))
        roundTrip(Parse.of<Sep<Int>>(), Sep(listOf(1, 2, 3)))
        roundTrip(Parse.of<List<Digits>>(), listOf(Digits(listOf(9, 8, 7)), Digits(listOf(6, 5, 4))))
    }

    @Test
    fun `layer 1 fmt products`() {
        roundTrip(Parse.of<Cube>(), Cube(3, Word("blue")))
        roundTrip(
            Parse.of<Round>(),
            Round(listOf(Cube(1, Word("red")), Cube(2, Word("green"))))
        )
        roundTrip(
            Parse.of<Game>(),
            Game(
                2,
                listOf(
                    Round(listOf(Cube(1, Word("green")), Cube(3, Word("red")))),
                    Round(listOf(Cube(2, Word("blue"))))
                )
            )
        )
        roundTrip(Parse.of<Orbit>(), Orbit(Word("COM"), Word("B")))
        roundTrip(Parse.of<Range>(), Range(10, 25))
        roundTrip(
            Parse.of<Card>(),
            Card(1, listOf(41, 48, 83), listOf(83, 86, 6))
        )
        roundTrip(Parse.of<Pos>(), Pos(123L, 456L))
        roundTrip(Parse.of<Csv>(), Csv(listOf(1, 2, 3)))
        roundTrip(Parse.of<Braced>(), Braced(42))
        roundTrip(Parse.of<MapHeader>(), MapHeader(Word("seed"), Word("soil")))
        roundTrip(Parse.of<Seg>(), Seg(pos.Dirs.E, 8))
        roundTrip(Parse.of<Recs>(), Recs(listOf(Rec(1, 2), Rec(3, 4))))
    }

    @Test
    fun `enums`() {
        roundTrip(Parse.of<Turn>(), Turn.R)
        roundTrip(Parse.of<Cell>(), Cell.Wall)
        roundTrip(Parse.of<Step>(), Step(Turn.U, 12))
        roundTrip(Parse.many(Parse.of<Cell>()), listOf(Cell.Open, Cell.Wall, Cell.Open))
    }
}
