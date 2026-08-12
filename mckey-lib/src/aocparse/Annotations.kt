package aocparse

/**
 * Format template for product derivation (AocParse Layer 1).
 *
 * Syntax matches Scala `@fmt` / Rust: `{field}` and `{field:sep}`.
 *
 * ```
 * @Fmt("{cnt} {color}")
 * data class Cube(val cnt: Int, val color: Word)
 *
 * @Fmt("Game {id}: {rounds:; }")
 * data class Game(val id: Int, val rounds: List<Round>)
 * ```
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class Fmt(val template: String)

/**
 * Explicit separator for a collection field when the template has no `:sep`.
 *
 * ```
 * @Fmt("{vals}")
 * data class Csv(@sepBy(",") val vals: List<Int>)
 * ```
 */
@Target(AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.FIELD, AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.RUNTIME)
annotation class sepBy(val separator: String)

/**
 * Literal token for an enum entry (RFC `case Wall is '#'`).
 *
 * ```
 * enum class Cell {
 *     @lit("#") Wall,
 *     @lit(".") Open,
 * }
 * ```
 * Without `@lit`, the entry name is the token (`U`, `D`, …).
 */
@Target(AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
annotation class lit(val value: String)

/**
 * Remaining fragment with whitespace dropped, as characters.
 * Equivalent to `{name#chars}`. Types: `Array<Char>`, `List<Char>`, `String`.
 */
@Target(AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.FIELD, AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.RUNTIME)
annotation class chars

/**
 * Remaining fragment with whitespace dropped, as grid directions.
 * Equivalent to `{name#dirs}`. Types: `Array<Dir>`, `List<Dir>`.
 */
@Target(AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.FIELD, AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.RUNTIME)
annotation class dirs
