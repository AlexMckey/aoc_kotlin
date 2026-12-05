package year2024

import kotlinx.coroutines.runBlocking
import puzzle.core.Day
import puzzle.runner.YearRunner
import year2024.day01.Day01
import year2024.day01_alt.Day01alt
import year2024.day03.Day03
import year2024.day03_alt.Day03alt
import year2024.day04.Day04
import year2024.day05.Day05
import year2024.day05_alt.Day05alt

abstract class DayOf2024<I>(day: Int, title: String = "", alt: String? = null) :
    Day<I>(2024, day, title, alt)

private val allDays = listOf<Day<*>>(
    Day01, Day01alt,
    Day03, Day03alt,
    Day04,
    Day05, Day05alt,
)

fun main() = runBlocking {
    YearRunner.run(2024, allDays)
}