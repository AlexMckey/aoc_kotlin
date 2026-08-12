package parser.strings

import kotlin.test.*
import org.junit.jupiter.api.Test

class StringParsersTest {

    @Test
    fun `numsReg matches positive integers`() {
        val matches = numsReg.findAll("123 abc 456").map { it.value }.toList()
        assertEquals(listOf("123", "456"), matches)
    }

    @Test
    fun `numsReg matches negative integers`() {
        val matches = numsReg.findAll("-5 -10 20").map { it.value }.toList()
        assertEquals(listOf("-5", "-10", "20"), matches)
    }

    @Test
    fun `asInts default separator newline`() {
        assertEquals(listOf(1, 2, 3), "1\n2\n3".asInts())
    }

    @Test
    fun `asInts custom separator comma`() {
        assertEquals(listOf(10, 20, 30), "10,20,30".asInts(","))
    }

    @Test
    fun `asInts custom separator space`() {
        assertEquals(listOf(5, 15, 25), "5 15 25".asInts(" "))
    }

    @Test
    fun `asLongs custom separator`() {
        assertEquals(listOf(100L, 200L, 300L), "100,200,300".asLongs(","))
    }

    @Test
    fun `asLines splits multiline string`() {
        assertEquals(listOf("line1", "line2", "line3"), "line1\nline2\nline3".asLines())
    }

    @Test
    fun `nonEmptyLines drops blanks`() {
        assertEquals(listOf("a", "b"), "a\n\nb\n".nonEmptyLines())
    }

    @Test
    fun `asPair custom separator colon`() {
        assertEquals("key" to "value", "key:value".asPair(":"))
    }

    @Test
    fun `asIntPair`() {
        assertEquals(3 to 7, "3 7".asIntPair())
        assertEquals(-1 to 2, " -1 , 2 ".asIntPair(","))
    }

    @Test
    fun `allInts extracts integers from mixed text`() {
        val input = "Button A: X+37, Y+83\nButton B: X+15, Y=6"
        assertEquals(listOf(37, 83, 15, 6), input.allInts())
        assertEquals(input.allInts(), input.ints())
    }

    @Test
    fun `intPairs`() {
        assertEquals(listOf(1 to 2, 3 to 4), "1 2 3 4".intPairs())
        assertEquals(listOf(1 to 2), "1 2 3".intPairs())
    }

    @Test
    fun `allLongs extracts longs`() {
        assertEquals(listOf(1000000000L, 2000000000L),
            "Register A: 1000000000\nRegister B: 2000000000".allLongs())
    }

    @Test
    fun `allRegs extracts capture groups`() {
        val input = "p=3,7 v=-1,2"
        assertEquals(listOf("3", "7", "-1", "2"), input.allRegs("""(-?\d+),(-?\d+)"""))
    }

    @Test
    fun `parseMatches one match to one value`() {
        data class Coord(val x: Int, val y: Int)
        val coords = "p=3,7 v=-1,2".parseMatches("""(-?\d+),(-?\d+)""") { m ->
            Coord(m.groupValues[1].toInt(), m.groupValues[2].toInt())
        }
        assertEquals(listOf(Coord(3, 7), Coord(-1, 2)), coords)
    }

    @Test
    fun `parseGroupLists`() {
        val r = "3,7;-1,2".parseGroupLists("""(-?\d+),(-?\d+)""") { g ->
            g[0].toInt() to g[1].toInt()
        }
        assertEquals(listOf(3 to 7, -1 to 2), r)
    }

    @Test
    fun `replaceAll`() {
        assertEquals("1A2B3C", "aAbBcC".replaceAll('a' to '1', 'b' to '2', 'c' to '3'))
    }

    @Test
    fun `parseSplit`() {
        assertEquals(listOf(2, 4, 6), "1,2,3".parseSplit(",") { it.toInt() * 2 })
    }

    @Test
    fun `parseRegex legacy flat groups`() {
        assertEquals(listOf(10, 20, 30), "1,2,3".parseRegex("""(\d+)""") { it.toInt() * 10 })
    }

    @Test
    fun `parsePair`() {
        assertEquals("key=value", "key:value".parsePair(":") { (k, v) -> "$k=$v" })
    }

    @Test
    fun `asBlocks and parseBlocks two`() {
        val input = "1,2,3\n\napple\nbanana"
        val (nums, fruits) = input.parseBlocks({ it.asInts(",") }, { it.asLines() })
        assertEquals(listOf(1, 2, 3), nums)
        assertEquals(listOf("apple", "banana"), fruits)
    }

    @Test
    fun `parseBlocks three`() {
        val input = "a\n\nb\n\nc"
        val (x, y, z) = input.parseBlocks({ it }, { it }, { it })
        assertEquals("a", x)
        assertEquals("b", y)
        assertEquals("c", z)
    }

    @Test
    fun `splitMultiple`() {
        assertEquals(
            listOf("a", "b", "c", "d", "e", "f", "g"),
            "a,b;c|d,e;f|g".splitMultiple(",", ";", "|")
        )
    }
}
