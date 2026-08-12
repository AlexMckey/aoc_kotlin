package puzzle.runner

import kotlinx.coroutines.*
import puzzle.core.*
import puzzle.loader.FileLoader
import puzzle.output.OutputFormatter
import puzzle.util.measure
import kotlin.time.Duration.Companion.milliseconds

object DayRunner {
    private val fileLoader = FileLoader()

    suspend fun run(day: Day, timeout: Long = 30_000): RunResult {
        val (inputAny, loadMeasurement) = measure {
            fileLoader.loadInput(day.year, day.day)
        }
        val input = inputAny as String

        val testResults = day.tests.map { test ->
            runTest(day, test, timeout)
        }

        val realResults = listOf(
            runPart(day, 1, input, day.expected?.part1, timeout),
            runPart(day, 2, input, day.expected?.part2, timeout)
        )

        return RunResult(day, testResults, realResults, loadMeasurement)
    }

    fun runAndPrint(day: Day, timeout: Long = 30_000): RunResult = runBlocking {
        val result = run(day, timeout)
        OutputFormatter.printDayResult(result)
        result
    }

    /** Runs only sample tests (no real input load / parts). */
    suspend fun runTests(day: Day, timeout: Long = 30_000): RunResult {
        val testResults = day.tests.map { test ->
            runTest(day, test, timeout)
        }
        return RunResult(day, testResults, realResults = emptyList())
    }

    /** Runs only sample tests and prints the report. */
    fun runTestOnly(day: Day, timeout: Long = 30_000): RunResult = runBlocking {
        val result = runTests(day, timeout)
        OutputFormatter.printDayResult(result)
        result
    }

    private suspend fun runTest(day: Day, test: Test, timeout: Long): TestRunResult {
        val part1 = runPart(day, 1, test.input, test.expectedPart1, timeout)
        val part2 = runPart(day, 2, test.input, test.expectedPart2, timeout)
        return TestRunResult(test, part1, part2)
    }

    private suspend fun runPart(
        day: Day,
        part: Int,
        input: String,
        expected: Any?,
		timeout: Long
    ): PartResult = withContext(Dispatchers.Default) {
        try {
            val (result, measurement) = withTimeout(timeout.milliseconds) {
                measure {
                    when (part) {
                        1 -> day.part1(input)
                        2 -> day.part2(input)
                        else -> throw IllegalArgumentException("Invalid part: $part")
                    }
                }
            }

            val status = when {
                result == null -> Status.UNSOLVED
                expected == null -> Status.VERIFIED
                result == expected -> Status.VERIFIED
                else -> Status.FAILED
            }

            PartResult(
                part = part,
                result = result,
                expected = expected,
                status = status,
                timeMs = measurement.timeMs,
                memoryMB = measurement.memoryMB
            )
        } catch (e: TimeoutCancellationException) {
            PartResult(
                part = part,
                result = null,
                expected = expected,
                status = Status.ERROR,
                error = SolError.Timeout(timeout),
                timeMs = timeout,
                memoryMB = 0.0
            )
        } catch (e: Exception) {
            PartResult(
                part = part,
                result = null,
                expected = expected,
                status = Status.ERROR,
                error = SolError.RuntimeError(e),
                timeMs = 0,
                memoryMB = 0.0
            )
        }
    }
}
