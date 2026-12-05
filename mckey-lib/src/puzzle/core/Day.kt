package puzzle.core

import aocparse.Parse

/**
 * One puzzle day. [I] is the parsed input (what the file becomes after [parse]).
 *
 * The runner calls [parse] once per raw string (sample / real), then [part1] and [part2]
 * on that value. Do not cache input on the `object`.
 *
 * Default [parse] is `raw.parse<I>()` (`Parse.of<I>()`). Override only for a custom
 * parser. There is no `Parse<String>` — override [parse] (`{ it }`) when the
 * raw file is the input (`Day<String>`).
 */
abstract class Day<I>(
    val year: Int,
    val day: Int,
    val title: String,
    val alt: String? = null
) {
    open val expected: ExpectedResult? = null
    open val tests: List<Test> = emptyList()

    private val inputType by lazy { dayInputType(this) }

    @Suppress("UNCHECKED_CAST")
    open fun parse(raw: String): I {
        val p = Parse.of(inputType) as Parse<I>
        return p.parse(raw).getOrThrow()
    }

    abstract fun part1(input: I): Any?
    abstract fun part2(input: I): Any?
}
