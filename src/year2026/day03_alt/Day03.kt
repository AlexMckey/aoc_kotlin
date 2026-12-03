package year2026.day03_alt

import grid.MapGrid
import puzzle.core.ExpectedResult
import puzzle.core.Test
import puzzle.runner.DayRunner
import year2026.DayOf2026

object Day03alt : DayOf2026<MapGrid<Char>>(3, "Foggy Forest", alt = "alt") {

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

    /**
     * Each square is counted once, by the edge that goes right and not up
     * (`dx > 0`, `dy >= 0`). The other two corners are that edge turned 90° clockwise:
     * `(dx, dy)` -> `(-dy, dx)`. Part 1 keeps only horizontal edges.
     */
    private fun squares(grid: MapGrid<Char>, tilted: Boolean): Int {
        val w = grid.width
        val h = grid.height
        val tree = Array(h) { BooleanArray(w) }
        val buckets = Array(h) { mutableListOf<Int>() }
        for (p in grid.allPos) {
            tree[p.y][p.x] = true
            buckets[p.y].add(p.x)
        }
        val rows = Array(h) { buckets[it].toIntArray().apply { sort() } }

        var count = 0
        for (y in 0 until h) {
            val row = rows[y]
            for (i in row.indices) for (j in i + 1 until row.size) {
                val y2 = y + row[j] - row[i]
                if (y2 < h && tree[y2][row[i]] && tree[y2][row[j]]) count++
            }
        }
        if (!tilted) return count

        for (y1 in 0 until h) {
            val top = rows[y1]
            for (y2 in y1 + 1 until h) {
                val bot = rows[y2]
                val dy = y2 - y1
                for (i in top.indices) {
                    val x1 = top[i]
                    for (j in bot.indices) {
                        val dx = bot[j] - x1
                        if (dx <= 0) continue
                        val x3 = x1 - dy
                        val y3 = y1 + dx
                        val x4 = bot[j] - dy
                        val y4 = y2 + dx
                        if (y3 < h && x3 in 0 until w && tree[y3][x3] &&
                            y4 < h && x4 in 0 until w && tree[y4][x4]
                        ) count++
                    }
                }
            }
        }
        return count
    }

    override fun part1(input: MapGrid<Char>): Any = squares(input, tilted = false)

    override fun part2(input: MapGrid<Char>): Any = squares(input, tilted = true)
}

fun main() { DayRunner.runAndPrint(Day03alt) }

//Year 2026 Day 03 alt : Foggy Forest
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
//Year 2026 Day 03 alt : Foggy Forest
//     Load  : [    8ms |     901KB ]
//     Parse : [    2ms |     161KB ]
// [V] Part 1: [    0ms |     146KB ] -> 400
// [V] Part 2: [   11ms |     146KB ] -> 2228
