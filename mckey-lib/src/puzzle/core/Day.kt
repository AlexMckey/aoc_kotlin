package puzzle.core

abstract class Day(
    val year: Int,
    val day: Int,
    val title: String,
    val alt: String? = null
) {
    open val expected: ExpectedResult? = null
    open val tests: List<Test> = emptyList()

    abstract fun part1(input: String): Any?
    abstract fun part2(input: String): Any?
}
