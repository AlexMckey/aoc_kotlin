package parser.core

/** Parser failure with a short message and an optional nested path (e.g. `Line[2].y`). */
data class ParserError(val msg: String, val path: String = "") {
    override fun toString(): String =
        if (path.isEmpty()) "Error: $msg" else "Error at $path: $msg"

    fun prepend(section: String): ParserError =
        copy(path = if (path.isEmpty()) section else "$section.$path")
}
