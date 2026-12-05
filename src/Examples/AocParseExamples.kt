package examples

import aocparse.*
import grid.Board
import grid.MapGrid
import pos.Dir
import pos.Dirs
import pos.PosXY

/**
 * AocParse (package `aocparse`) — RFC cases in the Scala-aligned syntax.
 * Layer 1: `input.parse<T>()`. Layer 2: `@Fmt("{field}")` / `{field:spec}`.
 */
fun aocParseExamples() {
    // 2019/01 lines of ints
    "12\n14\n1969".parse<List<Int>>()

    // 2019/02 comma tape
    "1,9,10,3,2,3,11,0".parse<List<Int>>()
    "1,2,3".parse<IntArray>()

    // 2019/03 wires (`Dir` is one character, so `{dir}{len}` reads `R8`)
    "R8,U5,L5,D3".parse(Parse.of<Move>().sepBy(","))

    // range
    "10-25".parse<IdRange>()

    // orbits; `)` is a literal, not a regex
    "COM)B".parse<Orbit>()

    // 2023/02 Cube Conundrum
    "Game 1: 3 blue, 4 red; 1 red, 2 green, 6 blue".parse<Game>()

    // 2023/04 scratchcards (`~` eats padding)
    "Card  1: 41 48 83 86 17 | 83 86  6 31 17  9 48 53".parse<Card>()

    // 2023/05 almanac header + maps
    """
        |seeds: 79 14 55 13
        |
        |seed-to-soil map:
        |50 98 2
        |52 50 48
    """.trimMargin().parse<Almanac>()

    // 2024/01 two columns
    "3   4\n4   3\n2   5".parse<List<Pair<Int, Int>>>()

    // 2024/05 print queue (also year2024.day05)
    """
        |47|53
        |97|13
        |
        |75,47,61,53,29
        |97,61,53,29,13
    """.trimMargin().parse<PrintQueue>()

    // 2024/13 — `+` / `=` are literals in the template
    "X+123, Y=456".parse<ClawPos>()

    // 2025/03a digit banks
    "987\n654".parse<List<Digits>>()

    // ranges then ids
    "10-25\n1-3\n\n100\n200".parse<RangesAndIds>()

    // bits + nested collections
    "[.#.] 1,2 3,4 {9,8}".parse<Machine>()

    // Grid — whole fragment → Board / MapGrid<Char>
    "##.\n.#.".parse<Board>()
    "##.\n.#.".parse<MapGrid<Char>>()
    """
        |##.
        |.#.
        |
        |<v>>
    """.trimMargin().parse<Maze>()

    // PosXY is not in of<> (Dir is the same type). Explicit combinator:
    Parse.pos.parse("3,4")
    Parse.pos.parse("3 4")
    Parse.pos.parse("3;4")
    Parse.pos.parse("(3,4)")

    Parse.int.csv().parse("1, 2, 3")
    Parse.regex("[0-9a-fA-F]+".toRegex(), "hex").parse("dead")
    Parse.int.sepBy(",").attempt().opt().parseFrom(Cursor("1,x"))
}

// --- types for the examples ------------------------------------------------

@Fmt("{dir}{len}")
data class Move(val dir: Dir, val len: Int)

@Fmt("{from}-{to}")
data class IdRange(val from: Int, val to: Int)

@Fmt("{center}){sat}")
data class Orbit(val center: Word, val sat: Word)

@Fmt("{cnt} {color}")
data class Cube(val cnt: Int, val color: Word)

@Fmt("{cubes:, }")
data class Round(val cubes: List<Cube>)

@Fmt("Game {id}: {rounds:; }")
data class Game(val id: Int, val rounds: List<Round>)

@Fmt("Card ~{id}: {win:hws} | {you:hws}")
data class Card(val id: Int, val win: List<Int>, val you: List<Int>)

@Fmt("{dst} {src} {len}")
data class MapRecord(val dst: Long, val src: Long, val len: Long)

@Fmt("{from}-to-{to} map:\n{maps:line}")
data class DecodeMap(val from: Word, val to: Word, val maps: List<MapRecord>)

@Fmt("seeds: {seeds:hws}\n\n{maps:blocks}")
data class Almanac(val seeds: List<Long>, val maps: List<DecodeMap>)

@Fmt("{before}|{after}")
data class Rule(val before: Int, val after: Int)

@Fmt("{rules:line}\n\n{prints:line}")
data class PrintQueue(val rules: Set<Rule>, val prints: List<List<Int>>)

@Fmt("X+{x}, Y={y}")
data class ClawPos(val x: Long, val y: Long)

@Fmt("{ranges:line}\n\n{ids:line}")
data class RangesAndIds(val ranges: List<IdRange>, val ids: List<Long>)

@Fmt("[{lights}] {buttons:hws} {{{jolt:,}}}")
data class Machine(val lights: Bits, val buttons: List<List<Int>>, val jolt: List<Int>)

@Fmt("{board}\n\n{path:glued}")
data class Maze(val board: Board, val path: List<Dir>)

@Suppress("unused")
private val gridDirExample: Dir = Dirs.E
