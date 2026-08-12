package grid

import common.Neighbors
import pos.Box
import pos.Dirs
import pos.PosXY

sealed interface Grid<A> {
    val width: Int
    val height: Int

    /**
     * Optional fill value for missing cells (primarily [MapGrid]).
     * Dense grids keep this null — out-of-bounds / empty is just null.
     */
    val cellDefault: A? get() = null

    fun rawGet(x: Int, y: Int): A?
    fun rawSet(x: Int, y: Int, value: A): Grid<A>
    fun rawContains(x: Int, y: Int): Boolean

    /** `grid[p]` — value at [p], or [cellDefault] if the cell is absent. */
    operator fun get(p: PosXY): A? =
        if (rawContains(p.x, p.y)) rawGet(p.x, p.y) else cellDefault

    /**
     * Immutable update. Dense grids ignore positions outside bounds.
     * [MapGrid] inserts and expands [gridBox] in any direction.
     */
    fun set(p: PosXY, value: A): Grid<A> =
        if (rawContains(p.x, p.y)) rawSet(p.x, p.y, value) else this

    fun containsPos(p: PosXY): Boolean = rawContains(p.x, p.y)

    /** `p in grid` — same as [containsPos] (key/bounds, not default). */
    operator fun contains(p: PosXY): Boolean = containsPos(p)

    fun getOrElse(p: PosXY, default: A): A =
        get(p) ?: default

    fun isEqAt(p: PosXY, value: A): Boolean =
        rawContains(p.x, p.y) && rawGet(p.x, p.y) == value

    val allPos: List<PosXY>
        get() = buildList {
            val box = gridBox
            for (y in box.lb.y..box.ru.y)
                for (x in box.lb.x..box.ru.x)
                    if (rawContains(x, y)) add(PosXY(x, y))
        }

    fun sequence(): Sequence<Pair<PosXY, A>> = sequence {
        val box = gridBox
        for (y in box.lb.y..box.ru.y)
            for (x in box.lb.x..box.ru.x)
                if (rawContains(x, y)) {
                    val v = rawGet(x, y)
                    if (v != null) yield(PosXY(x, y) to v)
                }
    }

    /**
     * Inclusive bounding box of the grid.
     * Dense implementations: `(0,0) .. (width-1, height-1)`.
     * [MapGrid]: stored box (may have negative origin).
     */
    val gridBox: Box
        get() = if (width <= 0 || height <= 0) Box(PosXY.Zero, PosXY(-1, -1))
        else Box(PosXY(0, 0), PosXY(width - 1, height - 1))

    fun <B> map(f: (A) -> B): Grid<B>
    fun <B> mapWithPos(f: (PosXY, A) -> B): Grid<B>

    fun countOf(pred: (A) -> Boolean): Int {
        var count = 0
        val box = gridBox
        for (y in box.lb.y..box.ru.y)
            for (x in box.lb.x..box.ru.x) {
                val v = rawGet(x, y)
                if (v != null && pred(v)) count++
            }
        return count
    }

    fun posOf(pred: (A) -> Boolean): PosXY? {
        val box = gridBox
        for (y in box.lb.y..box.ru.y)
            for (x in box.lb.x..box.ru.x) {
                val v = rawGet(x, y)
                if (v != null && pred(v)) return PosXY(x, y)
            }
        return null
    }

    fun posOf(value: A): PosXY? = posOf { it == value }

    fun allPosOf(pred: (A) -> Boolean): List<PosXY> = buildList {
        val box = gridBox
        for (y in box.lb.y..box.ru.y)
            for (x in box.lb.x..box.ru.x) {
                val v = rawGet(x, y)
                if (v != null && pred(v)) add(PosXY(x, y))
            }
    }

    fun allPosOf(value: A): List<PosXY> = allPosOf { it == value }

    fun filter(pred: (A) -> Boolean): Grid<A> {
        val map = LinkedHashMap<PosXY, A>()
        for ((pos, v) in sequence()) if (pred(v)) map[pos] = v
        return MapGrid(map, gridBox)
    }

    fun filterWithPos(pred: (PosXY, A) -> Boolean): Grid<A> {
        val map = LinkedHashMap<PosXY, A>()
        for ((pos, v) in sequence()) if (pred(pos, v)) map[pos] = v
        return MapGrid(map, gridBox)
    }

    fun transpose(): Grid<A>

    /**
     * Neighbor function for pathfinding: from [p], step along [dirs],
     * keep positions that [containsPos] accepts, then optional [f].
     *
     * ```kotlin
     * val n4 = board.near()                                    // 4-way, in bounds
     * val open = board.near { g, _, to -> g[to] != '#' }       // not walls
     * val n8 = board.near(Dirs.All)
     * bfs(start, open)
     * ```
     */
    fun near(
        dirs: List<PosXY> = Dirs.Axis,
        f: (Grid<A>, PosXY, PosXY) -> Boolean = { _, _, _ -> true }
    ): Neighbors<PosXY> = { p ->
        dirs.map { p + it }
            .filter { containsPos(it) }
            .filter { f(this, p, it) }
    }

    /** One-shot neighbors of [p] (same rules as [near]). */
    fun neighbors(
        p: PosXY,
        dirs: List<PosXY> = Dirs.Axis,
        f: (Grid<A>, PosXY, PosXY) -> Boolean = { _, _, _ -> true }
    ): List<PosXY> = near(dirs, f)(p)

    fun mkString(
        firstRow: String = "",
        rowSep: String = "\n",
        lastRow: String = "",
        firstPos: String = "",
        posSep: String = "",
        lastPos: String = "",
        mapf: (A) -> String = { it.toString() }
    ): String {
        if (width <= 0 || height <= 0) return ""
        val box = gridBox
        return buildString {
            append(firstRow)
            for (y in box.lb.y..box.ru.y) {
                if (y > box.lb.y) append(rowSep)
                append(firstPos)
                for (x in box.lb.x..box.ru.x) {
                    if (x > box.lb.x) append(posSep)
                    val v = get(PosXY(x, y))
                    append(if (v != null) mapf(v) else " ")
                }
                append(lastPos)
            }
            append(lastRow)
        }
    }

    fun asString(): String = mkString()
}
