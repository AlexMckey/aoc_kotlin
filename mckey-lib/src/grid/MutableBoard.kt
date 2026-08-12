package grid

import common.Neighbors
import pos.Dirs
import pos.PosXY

/**
 * Thin mutable char grid for hot in-place updates.
 * Does **not** implement [Grid] (that API is immutable). Convert with [toBoard] / [Board.toMutable].
 */
class MutableBoard private constructor(
    private val rows: Array<CharArray>,
    val width: Int,
    val height: Int,
) {
    operator fun get(p: PosXY): Char? =
        if (p in this) rows[p.y][p.x] else null

    operator fun get(x: Int, y: Int): Char? =
        if (contains(x, y)) rows[y][x] else null

    /** In-place write; no-op outside bounds. */
    operator fun set(p: PosXY, value: Char) {
        if (p in this) rows[p.y][p.x] = value
    }

    operator fun set(x: Int, y: Int, value: Char) {
        if (contains(x, y)) rows[y][x] = value
    }

    operator fun contains(p: PosXY): Boolean =
        contains(p.x, p.y)

    fun contains(x: Int, y: Int): Boolean =
        x in 0 until width && y in 0 until height

    fun getOrElse(p: PosXY, default: Char): Char =
        get(p) ?: default

    fun isEqAt(p: PosXY, value: Char): Boolean =
        p in this && rows[p.y][p.x] == value

    fun near(
        dirs: List<PosXY> = Dirs.Axis,
        f: (MutableBoard, PosXY, PosXY) -> Boolean = { _, _, _ -> true }
    ): Neighbors<PosXY> = { p ->
        dirs.map { p + it }
            .filter { it in this }
            .filter { f(this, p, it) }
    }

    fun neighbors(
        p: PosXY,
        dirs: List<PosXY> = Dirs.Axis,
        f: (MutableBoard, PosXY, PosXY) -> Boolean = { _, _, _ -> true }
    ): List<PosXY> = near(dirs, f)(p)

    fun posOf(ch: Char): PosXY? {
        for (y in 0 until height)
            for (x in 0 until width)
                if (rows[y][x] == ch) return PosXY(x, y)
        return null
    }

    fun posOf(pred: (Char) -> Boolean): PosXY? {
        for (y in 0 until height)
            for (x in 0 until width)
                if (pred(rows[y][x])) return PosXY(x, y)
        return null
    }

    fun allPosOf(ch: Char): List<PosXY> = buildList {
        for (y in 0 until height)
            for (x in 0 until width)
                if (rows[y][x] == ch) add(PosXY(x, y))
    }

    fun countChar(ch: Char): Int {
        var n = 0
        for (y in 0 until height)
            for (x in 0 until width)
                if (rows[y][x] == ch) n++
        return n
    }

    /** Deep copy (independent rows). */
    fun copy(): MutableBoard =
        MutableBoard(Array(height) { y -> rows[y].copyOf() }, width, height)

    /** Freeze into immutable [Board] (copies rows). */
    fun toBoard(): Board =
        Board(Array(height) { y -> rows[y].copyOf() }, width, height)

    override fun toString(): String = buildString {
        for (y in 0 until height) {
            if (y > 0) append('\n')
            append(rows[y].concatToString())
        }
    }

    companion object {
        fun of(text: String): MutableBoard = of(text.lines())

        fun of(lines: List<String>): MutableBoard {
            val h = lines.size
            val w = lines.firstOrNull()?.length ?: 0
            val rows = Array(h) { y ->
                CharArray(w) { x -> if (x < lines[y].length) lines[y][x] else ' ' }
            }
            return MutableBoard(rows, w, h)
        }

        fun of(width: Int, height: Int, fill: Char = '.'): MutableBoard =
            MutableBoard(Array(height) { CharArray(width) { fill } }, width, height)

        fun from(board: Board): MutableBoard {
            val w = board.width
            val h = board.height
            val rows = Array(h) { y ->
                CharArray(w) { x -> board.rawGet(x, y) ?: ' ' }
            }
            return MutableBoard(rows, w, h)
        }
    }
}

fun Board.toMutable(): MutableBoard = MutableBoard.from(this)

fun String.asMutableBoard(): MutableBoard = MutableBoard.of(this)
