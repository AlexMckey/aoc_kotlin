package grid

import common.Neighbors
import pos.Box
import pos.Dirs
import pos.PosXY

/** Dense typed map on a flat `Array<A>` (`y * width + x`). */
class ArrayGrid<A> internal constructor(
    private val cells: Array<A>,
    val width: Int,
    val height: Int,
) {
    val gridBox: Box get() = denseBox(width, height)

    private fun idx(x: Int, y: Int): Int = denseIndex(x, y, width)

    fun rawGet(x: Int, y: Int): A? =
        if (rawContains(x, y)) cells[idx(x, y)] else null

    fun rawSet(x: Int, y: Int, value: A): ArrayGrid<A> =
        set(PosXY(x, y), value)

    fun rawContains(x: Int, y: Int): Boolean =
        denseInBounds(x, y, width, height)

    operator fun get(p: PosXY): A? = rawGet(p.x, p.y)

    operator fun get(x: Int, y: Int): A? = rawGet(x, y)

    /** Copy-on-write update. Positions outside bounds are ignored. */
    fun set(p: PosXY, value: A): ArrayGrid<A> {
        if (!rawContains(p.x, p.y)) return this
        val next = cells.copyOf()
        next[idx(p.x, p.y)] = value
        return ArrayGrid(next, width, height)
    }

    fun containsPos(p: PosXY): Boolean = rawContains(p.x, p.y)

    operator fun contains(p: PosXY): Boolean = containsPos(p)

    fun getOrElse(p: PosXY, default: A): A = get(p) ?: default

    fun isEqAt(p: PosXY, value: A): Boolean =
        rawContains(p.x, p.y) && cells[idx(p.x, p.y)] == value

    val allPos: List<PosXY> get() = denseAllPos(width, height)

    fun sequence(): Sequence<Pair<PosXY, A>> = sequence {
        for (y in 0 until height)
            for (x in 0 until width)
                yield(PosXY(x, y) to cells[idx(x, y)])
    }

    fun <B> map(f: (A) -> B): ArrayGrid<B> {
        val out = allocFlat<B>(cells.size)
        for (i in cells.indices) out[i] = f(cells[i])
        return ArrayGrid(out, width, height)
    }

    fun <B> mapWithPos(f: (PosXY, A) -> B): ArrayGrid<B> {
        val out = allocFlat<B>(cells.size)
        for (y in 0 until height)
            for (x in 0 until width)
                out[idx(x, y)] = f(PosXY(x, y), cells[idx(x, y)])
        return ArrayGrid(out, width, height)
    }

    fun transpose(): ArrayGrid<A> {
        val out = allocFlat<A>(cells.size)
        for (y in 0 until height)
            for (x in 0 until width)
                out[denseIndex(y, x, height)] = cells[idx(x, y)]
        return ArrayGrid(out, height, width)
    }

    fun countOf(pred: (A) -> Boolean): Int {
        var n = 0
        for (v in cells) if (pred(v)) n++
        return n
    }

    fun posOf(pred: (A) -> Boolean): PosXY? {
        for (y in 0 until height)
            for (x in 0 until width)
                if (pred(cells[idx(x, y)])) return PosXY(x, y)
        return null
    }

    fun posOf(value: A): PosXY? = posOf { it == value }

    fun allPosOf(pred: (A) -> Boolean): List<PosXY> = buildList {
        for (y in 0 until height)
            for (x in 0 until width)
                if (pred(cells[idx(x, y)])) add(PosXY(x, y))
    }

    fun allPosOf(value: A): List<PosXY> = allPosOf { it == value }

    fun filter(pred: (A) -> Boolean): MapGrid<A> {
        val map = LinkedHashMap<PosXY, A>()
        for ((p, v) in sequence()) if (pred(v)) map[p] = v
        return MapGrid(map, gridBox)
    }

    fun filterWithPos(pred: (PosXY, A) -> Boolean): MapGrid<A> {
        val map = LinkedHashMap<PosXY, A>()
        for ((p, v) in sequence()) if (pred(p, v)) map[p] = v
        return MapGrid(map, gridBox)
    }

    fun near(
        dirs: List<PosXY> = Dirs.Axis,
        f: (ArrayGrid<A>, PosXY, PosXY) -> Boolean = { _, _, _ -> true },
    ): Neighbors<PosXY> = { p ->
        dirs.map { p + it }.filter { containsPos(it) }.filter { f(this, p, it) }
    }

    fun neighbors(
        p: PosXY,
        dirs: List<PosXY> = Dirs.Axis,
        f: (ArrayGrid<A>, PosXY, PosXY) -> Boolean = { _, _, _ -> true },
    ): List<PosXY> = near(dirs, f)(p)

    fun mkString(
        firstRow: String = "",
        rowSep: String = "\n",
        lastRow: String = "",
        firstPos: String = "",
        posSep: String = "",
        lastPos: String = "",
        mapf: (A) -> String = { it.toString() },
    ): String = renderGrid(gridBox, firstRow, rowSep, lastRow, firstPos, posSep, lastPos) { x, y ->
        mapf(cells[idx(x, y)])
    }

    fun asString(): String = mkString()

    override fun toString(): String = mkString()

    companion object {
        fun <A> of(width: Int, height: Int, init: (Int, Int) -> A): ArrayGrid<A> {
            val cells = allocFlat<A>(width * height)
            for (y in 0 until height)
                for (x in 0 until width)
                    cells[denseIndex(x, y, width)] = init(x, y)
            return ArrayGrid(cells, width, height)
        }

        fun <A> of(width: Int, height: Int, default: A): ArrayGrid<A> {
            val cells = allocFlat<A>(width * height)
            cells.fill(default)
            return ArrayGrid(cells, width, height)
        }

        fun <A> of(text: String, parse: (Char) -> A): ArrayGrid<A> =
            of(text.lines(), parse)

        fun <A> of(rows: List<String>, parse: (Char) -> A): ArrayGrid<A> {
            val h = rows.size
            val w = rows.firstOrNull()?.length ?: 0
            val cells = allocFlat<A>(w * h)
            for (y in 0 until h) {
                val row = rows[y]
                for (x in 0 until w)
                    cells[denseIndex(x, y, w)] = parse(if (x < row.length) row[x] else ' ')
            }
            return ArrayGrid(cells, w, h)
        }
    }
}
