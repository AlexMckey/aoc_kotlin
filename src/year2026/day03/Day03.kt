package year2026.day03

import grid.MapGrid
import pos.PosXY
import puzzle.core.ExpectedResult
import puzzle.core.Test
import puzzle.runner.DayRunner
import year2026.DayOf2026

object Day03 : DayOf2026<MapGrid<Char>>(3, "Foggy Forest") {

    override val expected = ExpectedResult(400, 2228)

    override val tests = listOf(
        Test("Sample1", ".#..#\n.....\n.....\n.#..#\n.....", 1),
        Test("Sample2", "#.###\n.##.#\n##.##\n.#.#.\n.##.#", 1, 5),
        Test("Sample3", "#...#\n.....\n..#.#\n.....\n#.#.#", 2),
        Test("Sample4", ".##..\n.##.#\n.....\n#.##.\n..##.", 2),
        Test("Sample5", "#.#.#\n.....\n#.#.#\n.....\n#.#.#", 5),
        Test("Sample6", "#####\n#####\n#####\n#####\n#####", 30),
        Test("Sample7", ".#...\n....#\n.....\n#....\n...#.", expectedPart2 = 1),
        Test("Sample8", "#..#..#\n.......\n.......\n#..#..#\n.......\n.......\n#..#..#", expectedPart2 = 6),
        Test("Sample9", "#######\n#######\n#######\n#######\n#######\n#######\n#######", expectedPart2 = 196),
    )

    private fun isSquare(grid: MapGrid<Char>, p1: PosXY, p2: PosXY): Boolean {
        val d = p2 - p1
        val rightDownCorner = p2 + d.rotR
        val leftDownCorner = p1 + d.rotR
        return grid.contains(rightDownCorner) && grid.contains(leftDownCorner)
    }

    private fun part(grid: MapGrid<Char>, takeRotated: Boolean = false): Int {
        val allPs = grid.allPos
        return allPs.filterNot { it.y == (grid.height - 1) || it.x == (grid.width - 1) }
            .sumOf { p ->
                allPs.count {
                    (if (takeRotated) it.y >= p.y else it.y == p.y) &&
                    it.x > p.x &&
                    isSquare(grid, p, it) }
            }
    }

    override fun part1(input: MapGrid<Char>): Any? =
        part(input, false)

    override fun part2(input: MapGrid<Char>): Any? =
        part(input, true)
}

fun main() { DayRunner.runAndPrint(Day03) }

//Year 2026 Day 03 : Foggy Forest
//=== TEST: Sample1 ===
// [V] Part 1: 1
// [V] Part 2: 1
//=== TEST: Sample2 ===
// [V] Part 1: 1
// [V] Part 2: 5
//=== TEST: Sample3 ===
// [V] Part 1: 2
// [V] Part 2: 2
//=== TEST: Sample4 ===
// [V] Part 1: 2
// [V] Part 2: 3
//=== TEST: Sample5 ===
// [V] Part 1: 5
// [V] Part 2: 6
//=== TEST: Sample6 ===
// [V] Part 1: 30
// [V] Part 2: 50
//=== TEST: Sample7 ===
// [V] Part 1: 0
// [V] Part 2: 1
//=== TEST: Sample8 ===
// [V] Part 1: 5
// [V] Part 2: 6
//=== TEST: Sample9 ===
// [V] Part 1: 91
// [V] Part 2: 196
//=== Running on Real Data ===
//Year 2026 Day 03 : Foggy Forest
//     Load  : [    8ms |     901KB ]
//     Parse : [    2ms |     161KB ]
// [V] Part 1: [   33ms |    1.33MB ] -> 400
// [V] Part 2: [   44ms |   34.41MB ] -> 2228
