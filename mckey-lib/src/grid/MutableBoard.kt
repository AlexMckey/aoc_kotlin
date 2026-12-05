package grid

import common.Neighbors
import pos.Dirs
import pos.PosXY

/**
 * Thin mutable char grid for hot in-place updates.
 * Flat `CharArray` (`y * width + x`). Convert with [toBoard] / [Board.toMutable].
 */
class MutableBoard private constructor(
    private val cells: CharArray,
    val width: Int,
    val height: Int,
) {
    private fun idx(x: Int, y: Int): Int = denseIndex(x, y, width)

    operator fun get(p: PosXY): Char? =
        if (p in this) cells[idx(p.x, p.y)] else null

    operator fun get(x: Int, y: Int): Char? =
        if (contains(x, y)) cells[idx(x, y)] else null

    /** In-place write; no-op outside bounds. */
    operator fun set(p: PosXY, value: Char) {
        if (p in this) cells[idx(p.x, p.y)] = value
    }

    operator fun set(x: Int, y: Int, value: Char) {
        if (contains(x, y)) cells[idx(x, y)] = value
    }

    operator fun contains(p: PosXY): Boolean =
        contains(p.x, p.y)

    fun contains(x: Int, y: Int): Boolean =
        denseInBounds(x, y, width, height)

    fun getOrElse(p: PosXY, default: Char): Char =
        get(p) ?: default

    fun isEqAt(p: PosXY, value: Char): Boolean =
        p in this && cells[idx(p.x, p.y)] == value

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
                if (cells[idx(x, y)] == ch) return PosXY(x, y)
        return null
    }

    fun posOf(pred: (Char) -> Boolean): PosXY? {
        for (y in 0 until height)
            for (x in 0 until width)
                if (pred(cells[idx(x, y)])) return PosXY(x, y)
        return null
    }

    fun allPosOf(ch: Char): List<PosXY> = buildList {
        for (y in 0 until height)
            for (x in 0 until width)
                if (cells[idx(x, y)] == ch) add(PosXY(x, y))
    }

    fun countChar(ch: Char): Int {
        var n = 0
        for (c in cells) if (c == ch) n++
        return n
    }

    fun copy(): MutableBoard =
        MutableBoard(cells.copyOf(), width, height)

    fun toBoard(): Board =
        Board(cells.copyOf(), width, height)

    override fun toString(): String = buildString {
        for (y in 0 until height) {
            if (y > 0) append('\n')
            val start = y * width
            append(cells.concatToString(start, start + width))
        }
    }

    companion object {
        fun of(text: String): MutableBoard = of(text.lines())

        fun of(lines: List<String>): MutableBoard {
            val h = lines.size
            val w = lines.firstOrNull()?.length ?: 0
            val cells = CharArray(w * h)
            for (y in 0 until h) {
                val row = lines[y]
                for (x in 0 until w)
                    cells[denseIndex(x, y, w)] = if (x < row.length) row[x] else ' '
            }
            return MutableBoard(cells, w, h)
        }

        fun of(width: Int, height: Int, fill: Char = '.'): MutableBoard =
            MutableBoard(CharArray(width * height) { fill }, width, height)

        fun from(board: Board): MutableBoard =
            MutableBoard(board.copyCells(), board.width, board.height)
    }
}

fun Board.toMutable(): MutableBoard = MutableBoard.from(this)

fun String.asMutableBoard(): MutableBoard = MutableBoard.of(this)
