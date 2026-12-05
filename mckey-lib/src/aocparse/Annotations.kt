package aocparse

/**
 * Format template for product derivation (AocParse Layer 2).
 *
 * Syntax matches Scala `@fmt`: `{field}` and `{field:spec}`.
 *
 * ```
 * @Fmt("{cnt} {color}")
 * data class Cube(val cnt: Int, val color: Word)
 *
 * @Fmt("Game {id}: {rounds:; }")
 * data class Game(val id: Int, val rounds: List<Round>)
 * ```
 *
 * Also used as a **literal** on enum entries / sealed objects (no fields in the template).
 *
 * Multiline templates: one leading and one trailing newline of the template
 * are stripped. CRLF in the template is normalized to LF (same as input).
 * Remaining whitespace is significant. `stripMargin` runs only when
 * `margin = true` (2024/13-style `|` lines). A leading `|` is otherwise a
 * literal character of the template.
 */
@Target(AnnotationTarget.CLASS, AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
annotation class Fmt(val template: String, val margin: Boolean = false)
