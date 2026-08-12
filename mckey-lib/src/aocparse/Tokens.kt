package aocparse

/** Non-whitespace token (`\S+`). */
@JvmInline
value class Word(val value: String) {
    override fun toString(): String = value
}

/** One physical line, including interior spaces. The terminator is consumed, not kept. */
@JvmInline
value class Line(val value: String) {
    override fun toString(): String = value
}

/** Entire remaining fragment (does not trim). */
@JvmInline
value class Rest(val value: String) {
    override fun toString(): String = value
}

/** Digit characters → `List<Int>` (0–9). */
@JvmInline
value class Digits(val value: List<Int>) {
    fun toList(): List<Int> = value
    override fun toString(): String = value.joinToString("")
}

/** `#` / `.` (and `1` / `0`) → `List<Boolean>` (`true` = `#` / `1`). */
@JvmInline
value class Bits(val value: List<Boolean>) {
    fun toList(): List<Boolean> = value
    override fun toString(): String = value.joinToString("") { if (it) "#" else "." }
}

/** `List<T>` split on `\n`. Use when the separator ladder would pick the wrong break. */
@JvmInline
value class Lines<T>(val value: List<T>) {
    fun toList(): List<T> = value
}

/** `List<T>` split on blank lines (`\n\n`). */
@JvmInline
value class Blocks<T>(val value: List<T>) {
    fun toList(): List<T> = value
}

/** `List<T>` split on `,`. Custom separators: [Parse.sepBy]. */
@JvmInline
value class Sep<T>(val value: List<T>) {
    fun toList(): List<T> = value
}
