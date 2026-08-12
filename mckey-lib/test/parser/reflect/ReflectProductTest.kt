package parser.reflect

import kotlin.test.*
import org.junit.jupiter.api.Test
import parser.core.P
import parser.core.Parsed
import parser.structure.lines

class ReflectProductTest {

    data class Point(val x: Int, val y: Int)

    @Test
    fun `splitAs reified`() {
        val p = P.splitAs<Point>(",")
        assertEquals(Point(3, 7), p.parse("3, 7").getOrThrow())
    }

    @Test
    fun `matchedAs reified`() {
        data class Move(val dir: String, val n: Int)
        val p = P.matchedAs<Move>("""(\w+)(\d+)""".toRegex())
        assertEquals(Move("R", 8), p.parse("R8").getOrThrow())
    }

    @Test
    fun `lines of reflected points`() {
        val p = P.lines(P.splitAs<Point>(","))
        assertEquals(
            listOf(Point(1, 2), Point(3, 4)),
            p.parse("1,2\n3,4").getOrThrow()
        )
    }

    @Test
    fun `error uses field name`() {
        val err = P.splitAs<Point>(",").parse("1, x").errorOrNull()
        assertNotNull(err)
        assertTrue(err.toString().contains("y"), err.toString())
    }
}
