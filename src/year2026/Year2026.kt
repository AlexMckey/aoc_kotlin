package year2026

import kotlinx.coroutines.runBlocking
import puzzle.core.Day
import puzzle.runner.YearRunner
import year2026.day03.Day03
import year2026.day03_alt.Day03alt

abstract class DayOf2026<I>(day: Int, title: String = "", alt: String? = null) :
    Day<I>(2026, day, title, alt)

private val allDays = listOf<Day<*>>(
    Day03, Day03alt,
)

fun main() = runBlocking {
    YearRunner.run(2026, allDays)
}
