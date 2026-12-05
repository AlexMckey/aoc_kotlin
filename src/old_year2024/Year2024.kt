package old_year2024

import kotlinx.coroutines.runBlocking
import puzzle.core.Day
import puzzle.runner.YearRunner
import old_year2024.day01.Day01
import old_year2024.day01_alt.Day01alt
import old_year2024.day03.Day03
import old_year2024.day03_alt.Day03alt
import old_year2024.day04.Day04
import old_year2024.day05.Day05
import old_year2024.day05_alt.Day05alt
import old_year2024.day05_alt2.Day05alt2

private val allDays = listOf<Day<*>>(
    Day01, Day01alt,
    Day03, Day03alt,
    Day04,
    Day05, Day05alt, Day05alt2,
)

fun main() = runBlocking {
    YearRunner.run(2024, allDays)
}
