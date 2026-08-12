package examples

import aocparse.*
import grid.Board
import grid.Grid
import pos.Dir
import pos.Dirs
import pos.PosXY

/**
 * AocParse (package `aocparse`) — RFC §8 cases in the Scala-aligned syntax.
 * Layer 0: `input.parse<T>()`. Layer 1: `@Fmt("{field}")` / `{field:sep}`.
 */
fun aocParseExamples() {
    // 8.1 — 2019/01 lines of ints
    "12\n14\n1969".parse<List<Int>>()

    // 8.2 — 2019/02 comma tape
    "1,9,10,3,2,3,11,0".parse<List<Int>>()
    "1,2,3".parse<IntArray>()

    // 8.3 — 2019/03 wires (enum by name + glued {dir}{len})
    "R8,U5,L5,D3".parse(Parse.of<Move>().sepBy(","))

    // 8.4 — range
    "10-25".parse<IdRange>()

    // 8.5 — orbits; `)` is a literal, not a regex
    "COM)B".parse<Orbit>()

    // 8.7 — 2023/02 Cube Conundrum
    "Game 1: 3 blue, 4 red; 1 red, 2 green, 6 blue".parse<Game>()

    // 8.8 — 2023/04 scratchcards (`~` eats padding)
    "Card  1: 41 48 83 86 17 | 83 86  6 31 17  9 48 53".parse<Card>()

    // 8.9 — 2023/05 almanac header + maps
    """
        |seeds: 79 14 55 13
        |
        |seed-to-soil map:
        |50 98 2
        |52 50 48
    """.trimMargin().parse<Almanac>()

    // 8.10 — 2024/01 two columns
    "3   4\n4   3\n2   5".parse<List<Pair<Int, Int>>>()

    // 8.11 — 2024/05 print queue (also year2024.day05)
    """
        |47|53
        |97|13
        |
        |75,47,61,53,29
        |97,61,53,29,13
    """.trimMargin().parse<PrintQueue>()

    // 8.12 — 2024/13 `{_}` eats `+` / `=`
    "X+123, Y=456".parse<ClawPos>()

    // 8.13 — 2025/03a digit banks
    "987\n654".parse<List<Digits>>()

    // 8.14 — ranges then ids
    "10-25\n1-3\n\n100\n200".parse<RangesAndIds>()

    // 8.15 — bits + nested collections
    "[.#.] 1,2 3,4 {9,8}".parse<Machine>()

    // Grid — whole fragment → Board (also parse<Grid<Char>>())
    "##.\n.#.".parse<Board>()
    "##.\n.#.".parse<Grid<Char>>()
    """
        |##.
        |.#.
        |
        |<v>>
    """.trimMargin().parse<Maze>()

    // PosXY is not in of<> (Dir is the same type). Explicit combinator:
    Parse.pos.parse("3,4")
}

// --- types for the examples ------------------------------------------------

enum class StepDir { U, D, L, R }

@Fmt("{dir}{len}")
data class Move(val dir: StepDir, val len: Int)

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

@Fmt("Card ~{id}: {win: } | {you: }")
data class Card(val id: Int, val win: List<Int>, val you: List<Int>)

@Fmt("{dst} {src} {len}")
data class MapRecord(val dst: Long, val src: Long, val len: Long)

@Fmt("{from}-to-{to} map:\n{maps:\n}")
data class DecodeMap(val from: Word, val to: Word, val maps: List<MapRecord>)

@Fmt("seeds: {seeds: }\n\n{maps:\n\n}")
data class Almanac(val seeds: List<Long>, val maps: List<DecodeMap>)

@Fmt("{before}|{after}")
data class Rule(val before: Int, val after: Int)

@Fmt("{rules:\n}\n\n{prints:\n}")
data class PrintQueue(val rules: Set<Rule>, val prints: List<List<Int>>)

@Fmt("X{_}{x}, Y{_}{y}")
data class ClawPos(val x: Long, val y: Long)

@Fmt("{ranges:\n}\n\n{ids:\n}")
data class RangesAndIds(val ranges: List<IdRange>, val ids: List<Long>)

@Fmt("[{lights}] {buttons: } {{{jolt:,}}}")
data class Machine(val lights: Bits, val buttons: List<List<Int>>, val jolt: List<Int>)

@Fmt("{board}\n\n{path#dirs}")
data class Maze(val board: Board, val path: List<Dir>)

// unused in parse, kept so the file documents Dir vs enum StepDir
@Suppress("unused")
private val gridDirExample: Dir = Dirs.E
