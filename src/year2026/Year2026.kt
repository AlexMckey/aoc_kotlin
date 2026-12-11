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
        )

fun main() = runBlocking { YearRunner.run(2026, allDays) }
