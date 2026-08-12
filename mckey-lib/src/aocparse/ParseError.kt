package aocparse

/** Error produced by [Parse] with optional 1-based line/column and field path. */
data class ParseError(
    val message: String,
    val line: Int = 1,
    val col: Int = 1,
    val path: String = ""
) {
    fun inField(field: String): ParseError =
        copy(path = if (path.isEmpty()) field else "$field.$path")

    fun withPath(newPath: String): ParseError = copy(path = newPath)

    override fun toString(): String {
        val loc = "$line:$col"
        val where = if (path.isEmpty()) loc else "$loc ($path)"
        return "parse error at $where: $message"
    }

    companion object {
        fun at(line: Int, col: Int, message: String): ParseError =
            ParseError(message, line, col)
    }
}
