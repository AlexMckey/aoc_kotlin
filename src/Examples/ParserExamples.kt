package examples

import parser.core.P
import parser.product.splitAs
import parser.reflect.splitAs as splitAsReflected
import parser.strings.*
import parser.structure.ints
import parser.structure.lines

/**
 * Examples for parser packages (A+ / B / C).
 * See also mckey-lib/src/parser/README.md
 */
fun parserExamples() {
    aocParseExamples()
    // ========== A+ (parser.strings) ==========
    "1,2,3".asInts(",")
    "10 20 30".asInts(" ")
    "a\nb\nc".asLines()
    "a\n\nb".nonEmptyLines()
    "key:value".asPair(":")
    "3 7".asIntPair()
    "Button A: X+37, Y+83".allInts()
    "x=-5 y=10".ints()
    "1 2 3 4".intPairs()
    "p=3,7 v=-1,2".parseMatches("""(-?\d+),(-?\d+)""") { m ->
        m.groupValues[1].toInt() to m.groupValues[2].toInt()
    }
    "1\n\na\n\nx".parseBlocks({ it.asInts() }, { it.asLines() }, { it })

    // ========== B (parser.core + structure + product) ==========
    data class Point(val x: Int, val y: Int)
    val pointP = P.splitAs(",", P.int, P.int, listOf("x", "y"), ::Point)
    val pointsP = P.lines(pointP)
    "1,2\n3,4".parse(pointsP)

    P.ints.parse("x=-3 y=10").getOrThrow()

    // ========== C (parser.reflect) ==========
    "3, 7".parse(P.splitAsReflected<Point>(","))
}
