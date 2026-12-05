package grid

import common.Neighbors
import pos.Box
import pos.Dirs
import pos.PosXY

/** Dense char map on a flat `CharArray` (`y * width + x`). */
class Board internal constructor(
    private val cells: CharArray,
    val width: Int,
    val height: Int,
) {
    val gridBox: Box get() = denseBox(width, height)

    internal fun copyCells(): CharArray = cells.copyOf()

    private fun idx(x: Int, y: Int): Int = denseIndex(x, y, width)

    fun rawGet(x: Int, y: Int): Char? =
        if (rawContains(x, y)) cells[idx(x, y)] else null

    fun rawSet(x: Int, y: Int, value: Char): Board =
        set(PosXY(x, y), value)

    fun rawContains(x: Int, y: Int): Boolean =
        denseInBounds(x, y, width, height)

    operator fun get(p: PosXY): Char? = rawGet(p.x, p.y)

    operator fun get(x: Int, y: Int): Char? = rawGet(x, y)

    /** Copy-on-write update. Positions outside bounds are ignored. */
    fun set(p: PosXY, value: Char): Board {
        if (!rawContains(p.x, p.y)) return this
        val next = cells.copyOf()
        next[idx(p.x, p.y)] = value
        return Board(next, width, height)
    }

    fun containsPos(p: PosXY): Boolean = rawContains(p.x, p.y)

    operator fun contains(p: PosXY): Boolean = containsPos(p)

    fun getOrElse(p: PosXY, default: Char): Char = get(p) ?: default

    fun isEqAt(p: PosXY, value: Char): Boolean =
        rawContains(p.x, p.y) && cells[idx(p.x, p.y)] == value

    val allPos: List<PosXY> get() = denseAllPos(width, height)

    fun sequence(): Sequence<Pair<PosXY, Char>> = sequence {
        for (y in 0 until height)
            for (x in 0 until width)
                yield(PosXY(x, y) to cells[idx(x, y)])
    }

    fun <B> map(f: (Char) -> B): ArrayGrid<B> {
        val out = allocFlat<B>(cells.size)
        for (i in cells.indices) out[i] = f(cells[i])
        return ArrayGrid(out, width, height)
    }

    fun <B> mapWithPos(f: (PosXY, Char) -> B): ArrayGrid<B> {
        val out = allocFlat<B>(cells.size)
        for (y in 0 until height)
            for (x in 0 until width)
                out[idx(x, y)] = f(PosXY(x, y), cells[idx(x, y)])
        return ArrayGrid(out, width, height)
    }

    fun mapChar(f: (Char) -> Char): Board {
        val out = CharArray(cells.size)
        for (i in cells.indices) out[i] = f(cells[i])
        return Board(out, width, height)
    }

    fun transpose(): Board {
        val out = CharArray(cells.size)
        for (y in 0 until height)
            for (x in 0 until width)
                out[denseIndex(y, x, height)] = cells[idx(x, y)]
        return Board(out, height, width)
    }

    fun countOf(pred: (Char) -> Boolean): Int {
        var n = 0
        for (ch in cells) if (pred(ch)) n++
        return n
    }

    fun countChar(ch: Char): Int = countOf { it == ch }

    fun posOf(pred: (Char) -> Boolean): PosXY? {
        for (y in 0 until height)
            for (x in 0 until width)
                if (pred(cells[idx(x, y)])) return PosXY(x, y)
        return null
    }

    fun posOf(value: Char): PosXY? = posOf { it == value }

    fun posOfChar(ch: Char): PosXY? = posOf(ch)

    fun allPosOf(pred: (Char) -> Boolean): List<PosXY> = buildList {
        for (y in 0 until height)
            for (x in 0 until width)
                if (pred(cells[idx(x, y)])) add(PosXY(x, y))
    }

    fun allPosOf(value: Char): List<PosXY> = allPosOf { it == value }

    fun allPosOfChar(ch: Char): List<PosXY> = allPosOf(ch)

    fun filter(pred: (Char) -> Boolean): MapGrid<Char> {
        val map = LinkedHashMap<PosXY, Char>()
        for ((p, v) in sequence()) if (pred(v)) map[p] = v
        return MapGrid(map, gridBox)
    }

    fun filterWithPos(pred: (PosXY, Char) -> Boolean): MapGrid<Char> {
        val map = LinkedHashMap<PosXY, Char>()
        for ((p, v) in sequence()) if (pred(p, v)) map[p] = v
        return MapGrid(map, gridBox)
    }

    fun near(
        dirs: List<PosXY> = Dirs.Axis,
        f: (Board, PosXY, PosXY) -> Boolean = { _, _, _ -> true },
    ): Neighbors<PosXY> = { p ->
        dirs.map { p + it }.filter { containsPos(it) }.filter { f(this, p, it) }
    }

    fun neighbors(
        p: PosXY,
        dirs: List<PosXY> = Dirs.Axis,
        f: (Board, PosXY, PosXY) -> Boolean = { _, _, _ -> true },
    ): List<PosXY> = near(dirs, f)(p)

    fun mkString(
        firstRow: String = "",
        rowSep: String = "\n",
        lastRow: String = "",
        firstPos: String = "",
        posSep: String = "",
        lastPos: String = "",
        mapf: (Char) -> String = { it.toString() },
    ): String = renderGrid(gridBox, firstRow, rowSep, lastRow, firstPos, posSep, lastPos) { x, y ->
        mapf(cells[idx(x, y)])
    }

    fun asString(): String = mkString()

    fun toMapGrid(skip: Set<Char> = setOf('.'), default: Char? = null): MapGrid<Char> {
        val map = LinkedHashMap<PosXY, Char>()
        for (y in 0 until height)
            for (x in 0 until width) {
                val c = cells[idx(x, y)]
                if (c !in skip) map[PosXY(x, y)] = c
            }
        return MapGrid(map, gridBox, default)
    }

    override fun toString(): String = mkString()

    companion object {
        fun of(text: String): Board = of(text.lines())

        fun of(lines: List<String>): Board {
            val h = lines.size
            val w = lines.firstOrNull()?.length ?: 0
            val cells = CharArray(w * h)
            for (y in 0 until h) {
                val row = lines[y]
                for (x in 0 until w)
                    cells[denseIndex(x, y, w)] = if (x < row.length) row[x] else ' '
            }
            return Board(cells, w, h)
        }
    }
}

fun String.asBoard(): Board = Board.of(this)
