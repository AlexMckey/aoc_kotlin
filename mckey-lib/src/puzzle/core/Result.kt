package puzzle.core

import puzzle.util.Measurement

data class ExpectedResult(
    val part1: Any? = null,
    val part2: Any? = null
)

data class Test(
    val name: String,
    val input: String,
    val expectedPart1: Any? = null,
    val expectedPart2: Any? = null
)

data class PartResult(
    val part: Int,
    val result: Any?,
    val expected: Any?,
    val status: Status,
    val error: SolError? = null,
    val timeMs: Long,
    val memoryMB: Double
)

data class TestRunResult(
    val test: Test,
    val part1: PartResult,
    val part2: PartResult
)

data class RunResult(
    val day: Day<*>,
    val testResults: List<TestRunResult>,
    val realResults: List<PartResult>,
    val loadMeasurement: Measurement = Measurement(0, 0.0),
    val parseMeasurement: Measurement = Measurement(0, 0.0),
)

/** Compare part results; boxed Int/Long count as the same number. */
fun answersEqual(result: Any?, expected: Any?): Boolean {
    if (result == expected) return true
    val a = result.asAnswerLong() ?: return false
    val b = expected.asAnswerLong() ?: return false
    return a == b
}

private fun Any?.asAnswerLong(): Long? = when (this) {
    is Long -> this
    is Int -> toLong()
    is Short -> toLong()
    is Byte -> toLong()
    else -> null
}
