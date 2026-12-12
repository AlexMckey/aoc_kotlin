package year2026

import kotlinx.coroutines.runBlocking
import puzzle.core.Day
import puzzle.runner.YearRunner
import year2026.day00.Day00
import year2026.day01.Day01
import year2026.day02.Day02
import year2026.day03.Day03
import year2026.day03_alt.Day03alt
import year2026.day05.Day05
import year2026.day05_alt.Day05alt
import year2026.day06.Day06
import year2026.day07.Day07
import year2026.day08.Day08
import year2026.day09.Day09
import year2026.day10.Day10
import year2026.day11.Day11
import year2026.day12.Day12

abstract class DayOf2026<I>(day: Int, title: String = "", alt: String? = null) :
        Day<I>(2026, day, title, alt)

private val allDays =
        listOf<Day<*>>(
                Day00,
                Day01,
                Day02,
                Day03,
                Day03alt,
                Day05,
                Day05alt,
                Day06,
                Day07,
                Day08,
                Day09,
                Day10,
                Day11,
                Day12,
        )

fun main() = runBlocking { YearRunner.run(2026, allDays) }

//*** Advent of Code 2026 - Tests summary ***
//Solutions : 14
//Tests     : 74/76 passed
//Status    : [V] All tests passed
//
//================================================================================
//
//*** Advent of Code 2026 - Real data runs ***
//
//| Day | Alt |         Title         | Correct | Total Time | Memory Used |   Part1 Result   |   Part2 Result   |
//|-----|-----|-----------------------|---------|------------|-------------|------------------|------------------|
//| 00  |     |     Simple Sample     |   [V]   |    8ms     |   1.13MB    |       120        |   20118067200    |
//| 01  |     |      Dusty Shed       |   [V]   |    59ms    |   3.18MB    |    145344468     |     11290448     |
//| 02  |     | Fulminating Farmland  |   [V]   |    10ms    |   12.20MB   |       3937       |       6397       |
//| 03  |     |     Foggy Forest      |   [V]   |   458ms    |  133.54MB   |       400        |       2228       |
//| 03  | alt |     Foggy Forest      |   [V]   |    39ms    |   16.91MB   |       400        |       2228       |
//| 05  |     |   Rhythmic Factory    |   [V]   |    38ms    |   3.68MB    |      21813       |     41811222     |
//| 05  | alt |   Rhythmic Factory    |   [V]   |    11ms    |   7.17MB    |      21813       |     41811222     |
//| 06  |     |   Obscured Airfield   |   [V]   |   1.05s    |   10.11MB   |       1079       |      31,40       |
//| 07  |     |      Lava Flows       |   [V]   |   2.62s    |  265.98MB   |   10364,15127    |   17387,11625    |
//| 08  |     |       Word Pass       |   [V]   |    <1ms    |    <1MB     | vvbgdvckbqrdkvcq | cqrkdgbvdgbvcqqb |
//| 09  |     |    Peaceful Parlor    |   [V]   |   3.05s    |  199.70MB   |    7968858132    |    8735546897    |
//| 10  |     |      Icy Expanse      |   [V]   |   2.87s    |  112.36MB   |   48467607552    |    1118870972    |
//| 11  |     |  Sprawling Warehouse  |   [V]   |   2.03s    |   53.41MB   |   114416610143   | 192157933204408  |
//| 12  |     | Unfathomable Workshop |   [X]   |   2.70s    |  187.88MB   | 999931864271214  |                  |
