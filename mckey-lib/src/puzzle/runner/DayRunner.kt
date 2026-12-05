package puzzle.runner

import kotlinx.coroutines.*
import puzzle.core.*
import puzzle.loader.FileLoader
import puzzle.output.OutputFormatter
import puzzle.util.Measurement
import puzzle.util.measure
import kotlin.time.Duration.Companion.milliseconds

object DayRunner {
    private val fileLoader = FileLoader()

    suspend fun <I> run(day: Day<I>, timeout: Long = 30_000): RunResult {
        val (rawAny, loadMeasurement) = measure {
            fileLoader.loadInput(day.year, day.day)
        }
        val raw = rawAny as String

        val testResults = day.tests.map { test ->
            runTest(day, test, timeout)
        }

        val parsed = parseRaw(day, raw, timeout)
        val realResults = when (parsed) {
            is ParseOutcome.Ok -> listOf(
                runPart(day, 1, parsed.value, day.expected?.part1, timeout),
                runPart(day, 2, parsed.value, day.expected?.part2, timeout),
            )
            is ParseOutcome.Err -> listOf(
                parsed.toPart(1, day.expected?.part1),
                parsed.toPart(2, day.expected?.part2),
            )
        }

        return RunResult(day, testResults, realResults, loadMeasurement, parsed.measurement)
    }

    fun <I> runAndPrint(day: Day<I>, timeout: Long = 30_000): RunResult = runBlocking {
        val result = run(day, timeout)
        OutputFormatter.printDayResult(result)
        result
    }

    /** Runs only sample tests (no real input load / parts). */
    suspend fun <I> runTests(day: Day<I>, timeout: Long = 30_000): RunResult {
        val testResults = day.tests.map { test ->
            runTest(day, test, timeout)
        }
        return RunResult(day, testResults, realResults = emptyList())
    }

    /** Runs only sample tests and prints the report. */
    fun <I> runTestOnly(day: Day<I>, timeout: Long = 30_000): RunResult = runBlocking {
        val result = runTests(day, timeout)
        OutputFormatter.printDayResult(result)
        result
    }

    private suspend fun <I> runTest(day: Day<I>, test: Test, timeout: Long): TestRunResult {
        val parsed = parseRaw(day, test.input, timeout)
        return when (parsed) {
            is ParseOutcome.Ok -> TestRunResult(
                test,
                runPart(day, 1, parsed.value, test.expectedPart1, timeout),
                runPart(day, 2, parsed.value, test.expectedPart2, timeout),
            )
            is ParseOutcome.Err -> TestRunResult(
                test,
                parsed.toPart(1, test.expectedPart1),
                parsed.toPart(2, test.expectedPart2),
            )
        }
    }

    private suspend fun <I> parseRaw(day: Day<I>, raw: String, timeout: Long): ParseOutcome<I> =
        withContext(Dispatchers.Default) {
            try {
                val (valueAny, measurement) = withTimeout(timeout.milliseconds) {
                    measure { day.parse(raw) }
                }
                @Suppress("UNCHECKED_CAST")
                ParseOutcome.Ok(valueAny as I, measurement)
            } catch (e: TimeoutCancellationException) {
                ParseOutcome.Err<I>(SolError.Timeout(timeout), Measurement(timeout, 0.0))
            } catch (e: Exception) {
                ParseOutcome.Err<I>(SolError.RuntimeError(e), Measurement(0, 0.0))
            }
        }

    private suspend fun <I> runPart(
        day: Day<I>,
        part: Int,
        input: I,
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
                answersEqual(result, expected) -> Status.VERIFIED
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

    private sealed class ParseOutcome<out I> {
        abstract val measurement: Measurement

        class Ok<I>(val value: I, override val measurement: Measurement) : ParseOutcome<I>()

        class Err<I>(val error: SolError, override val measurement: Measurement) : ParseOutcome<I>() {
            fun toPart(part: Int, expected: Any?) = PartResult(
                part = part,
                result = null,
                expected = expected,
                status = Status.ERROR,
                error = error,
                timeMs = measurement.timeMs,
                memoryMB = measurement.memoryMB,
            )
        }
    }
}
