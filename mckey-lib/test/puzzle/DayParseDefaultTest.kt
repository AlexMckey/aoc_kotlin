package puzzle

import org.junit.jupiter.api.Test
import puzzle.core.Day
import kotlin.test.assertEquals

class DayParseDefaultTest {

    abstract class Mid<A>(year: Int, day: Int, title: String) : Day<A>(year, day, title)

    private object ViaMid : Mid<List<Int>>(2024, 1, "t") {
        override fun part1(input: List<Int>) = input.sum()
        override fun part2(input: List<Int>) = input.size
    }

    private object Direct : Day<List<Pair<Int, Int>>>(2024, 1, "t") {
        override fun part1(input: List<Pair<Int, Int>>) = input.size
        override fun part2(input: List<Pair<Int, Int>>) = input.size
    }

    @Test
    fun `default parse uses I from DayOf-style superclass`() {
        assertEquals(listOf(1, 2, 3), ViaMid.parse("1\n2\n3"))
    }

    @Test
    fun `default parse uses nested type arguments`() {
        assertEquals(listOf(3 to 4, 4 to 3), Direct.parse("3   4\n4   3"))
    }
}
