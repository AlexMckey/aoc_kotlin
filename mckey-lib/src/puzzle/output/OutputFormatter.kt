package puzzle.output

import console.*
import puzzle.core.PartResult
import puzzle.core.RunResult
import puzzle.core.SolError
import puzzle.core.Status
import puzzle.util.*

object OutputFormatter {

    fun printYearSummary(year: Int, results: List<RunResult>) {
        val totalSolutions = results.size
        val totalTests = results.sumOf { it.testResults.size * 2 }
        val passedTests = results.sumOf { run ->
            run.testResults.sumOf { test ->
                listOf(test.part1, test.part2).count { it.status == Status.VERIFIED }
            }
        }
        val allTestsPassed = results.all { run ->
            run.testResults.all { test ->
                test.part1.status != Status.FAILED && test.part2.status != Status.FAILED
            }
        }

        println("\n*** Advent of Code $year - Tests summary ***".cyan.bold)
        println("Solutions : ".white + totalSolutions.toString().blue.bold)
        println("Tests     : ".white + "$passedTests/$totalTests passed".blue.bold)
        println("Status    : ".white + (if (allTestsPassed) "[V] All tests passed".green.bold else "[X] Some tests failed".red.bold))

        println("\n" + "=".repeat(80).white)
        println("\n*** Advent of Code $year - Real data runs ***".cyan.bold)
        println()

        val headers = listOf("Day", "Alt", "Title", "Correct", "Total Time", "Memory Used", "Part1 Result", "Part2 Result")

        val rows = results.map { result ->
            val day = result.day
            val dayStr = day.day.toString().padStart(2, '0')
            val altStr = day.alt ?: ""
            val title = day.title

            val allCorrect = result.realResults.all { it.status == Status.VERIFIED }
            val totalTime = result.loadMeasurement.timeMs +
                result.parseMeasurement.timeMs +
                result.realResults.sumOf { it.timeMs }
            val totalMemory = result.loadMeasurement.memoryMB +
                result.parseMeasurement.memoryMB +
                result.realResults.sumOf { it.memoryMB }

            val part1 = result.realResults.getOrNull(0)
            val part2 = result.realResults.getOrNull(1)

            val correctStr = if (allCorrect) "[V]".green.bold else "[X]".red.bold
            val timeStr = formatTime(totalTime).styled(timeColor(totalTime)).bold
            val memStr = formatMemory(totalMemory).styled(memoryColor(totalMemory)).bold
            val part1Str = if (part1?.result != null) part1.result.toString().green.bold else ""
            val part2Str = if (part2?.result != null) part2.result.toString().green.bold else ""

            listOf(dayStr, altStr, title, correctStr, timeStr, memStr, part1Str, part2Str)
        }

        val allRows = listOf(headers) + rows
        val widths = headers.indices.map { col ->
            allRows.maxOf { Ansi.visibleLength(it[col]) }
        }

        val headerLine = headers.mapIndexed { i, h -> padCenterAnsi(h, widths[i]) }.joinToString(" | ", "| ", " |")
        val separator = widths.map { "-".repeat(it + 2) }.joinToString("|", "|", "|")

        println(headerLine.white.bold)
        println(separator.white)

        for (row in rows) {
            val line = row.mapIndexed { i, cell -> padCenterAnsi(cell, widths[i]) }.joinToString(" | ", "| ", " |")
            println(line.white)
        }
    }

    fun printDayResult(result: RunResult) {
        val day = result.day
        val altStr = if (day.alt != null) " ${day.alt}" else ""

        println(
            "Year ".cyan + day.year.toString().blue.bold +
                " Day ".cyan + day.day.toString().padStart(2, '0').blue.bold +
                altStr.green +
                " : ".cyan + day.title.blue.bright.bold
        )

        if (result.testResults.isNotEmpty()) {
            for (testResult in result.testResults) {
                println("=== TEST: ".white + testResult.test.name.yellow.bold + " ===".white)
                printTestPart(testResult.part1)
                printTestPart(testResult.part2)
            }
        }

        if (result.realResults.isNotEmpty()) {
            println("=== Running on Real Data ===".white)
            println(
                "Year ".cyan + day.year.toString().blue.bold +
                    " Day ".cyan + day.day.toString().padStart(2, '0').blue.bold +
                    altStr.green +
                    " : ".cyan + day.title.blue.bright.bold
            )

            println("     " + "Load  :".purple + " " + formatPerformance(result.loadMeasurement.timeMs, result.loadMeasurement.memoryMB))
            println("     " + "Parse :".purple + " " + formatPerformance(result.parseMeasurement.timeMs, result.parseMeasurement.memoryMB))

            for (partResult in result.realResults) {
                printRealPart(partResult)
            }
        }
    }

    private fun printTestPart(part: PartResult) {
        val mark = statusMark(part.status)
        val resultStr = if (part.result != null) part.result.toString().blue.bold else "unsolved".brightWhite.bold
        println(" $mark " + "Part ${part.part}:".purple + " $resultStr")
    }

    private fun printRealPart(part: PartResult) {
        val mark = statusMark(part.status)
        val performance = formatPerformance(part.timeMs, part.memoryMB)
        val resultStr = if (part.result != null) part.result.toString().green.bright.bold else "unsolved".brightWhite.bold
        println(" $mark " + "Part ${part.part}:".purple + " $performance -> $resultStr")

        if (part.status == Status.FAILED && part.expected != null) {
            println("        " + "expected: ${part.expected}".yellow.bold)
        }

        if (part.status == Status.ERROR && part.error != null) {
            val errorMsg = when (val e = part.error) {
                is SolError.Timeout -> "Timeout after ${e.ms}ms"
                is SolError.RuntimeError -> e.exception.message ?: e.exception::class.simpleName ?: "Unknown error"
            }
            println("        " + "error: $errorMsg".red.bold)
        }
    }
}
