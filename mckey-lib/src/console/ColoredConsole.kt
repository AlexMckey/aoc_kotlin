package console

object Ansi {
    var enabled: Boolean = true
    
    private const val ESC = "\u001B"
    private const val RESET = "${ESC}[0m"
    
    internal fun wrap(code: Int, text: String): String =
        if (!enabled) text else "$ESC[${code}m$text$RESET"
    
    private val ansiRegex = Regex("${ESC}\\[[0-9;]*m")
    
    fun visibleLength(text: String): Int = ansiRegex.replace(text, "").length
}

typealias AnsiStyle = (String) -> String

fun String.styled(style: AnsiStyle): String = style(this)

private val colorCodeRegex = Regex("\u001B\\[(3[0-7])m")

val String.bright: String
    get() {
        if (!Ansi.enabled) return this
        val match = colorCodeRegex.find(this) ?: return this
        val code = match.groupValues[1].toInt() + 60
        return replaceFirst(colorCodeRegex, "\u001B[${code}m")
    }

val String.bg: String
    get() {
        if (!Ansi.enabled) return this
        val match = colorCodeRegex.find(this) ?: return this
        val code = match.groupValues[1].toInt() + 10
        return replaceFirst(colorCodeRegex, "\u001B[${code}m")
    }

val String.black: String get() = Ansi.wrap(30, this)
val String.red: String get() = Ansi.wrap(31, this)
val String.green: String get() = Ansi.wrap(32, this)
val String.yellow: String get() = Ansi.wrap(33, this)
val String.blue: String get() = Ansi.wrap(34, this)
val String.purple: String get() = Ansi.wrap(35, this)
val String.cyan: String get() = Ansi.wrap(36, this)
val String.white: String get() = Ansi.wrap(37, this)

val String.brightBlack: String get() = Ansi.wrap(90, this)
val String.brightRed: String get() = Ansi.wrap(91, this)
val String.brightGreen: String get() = Ansi.wrap(92, this)
val String.brightYellow: String get() = Ansi.wrap(93, this)
val String.brightBlue: String get() = Ansi.wrap(94, this)
val String.brightPurple: String get() = Ansi.wrap(95, this)
val String.brightCyan: String get() = Ansi.wrap(96, this)
val String.brightWhite: String get() = Ansi.wrap(97, this)

val String.bold: String get() = Ansi.wrap(1, this)
val String.faint: String get() = Ansi.wrap(2, this)
val String.italic: String get() = Ansi.wrap(3, this)
val String.underline: String get() = Ansi.wrap(4, this)
val String.blink: String get() = Ansi.wrap(5, this)
val String.reverse: String get() = Ansi.wrap(7, this)
val String.hidden: String get() = Ansi.wrap(8, this)
val String.strike: String get() = Ansi.wrap(9, this)
