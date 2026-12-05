package puzzle.runner

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import puzzle.core.*
import puzzle.output.OutputFormatter

object YearRunner {
    suspend fun run(year: Int, days: List<Day<*>>) {
        val results = coroutineScope {
            days.map { async { DayRunner.run(it) } }.awaitAll()
        }
        OutputFormatter.printYearSummary(year, results)
    }
}
