package grid

import common.Neighbors
import pos.Box
import pos.Dirs
import pos.PosXY
import pos.boundingBox

class MapGrid<A>(
    private val data: Map<PosXY, A>,
    val gridBox: Box,
    val cellDefault: A? = null,
) {
    val width: Int get() = gridBox.width.coerceAtLeast(0)
    val height: Int get() = gridBox.height.coerceAtLeast(0)

    fun rawGet(x: Int, y: Int): A? = data[PosXY(x, y)]

    fun rawSet(x: Int, y: Int, value: A): MapGrid<A> =
        set(PosXY(x, y), value)

    fun rawContains(x: Int, y: Int): Boolean =
        data.containsKey(PosXY(x, y))

    operator fun get(p: PosXY): A? =
        if (rawContains(p.x, p.y)) data[p] else cellDefault

    operator fun get(x: Int, y: Int): A? = get(PosXY(x, y))

    /** Insert / update at [p]; expands [gridBox] in any direction (including negative). */
    fun set(p: PosXY, value: A): MapGrid<A> {
        val newMap = LinkedHashMap(data)
        newMap[p] = value
        val newBox = if (data.isEmpty() && (gridBox.width <= 0 || gridBox.height <= 0)) Box(p, p)
        else gridBox.expandToInclude(p)
        return MapGrid(newMap, newBox, cellDefault)
    }

    fun containsPos(p: PosXY): Boolean = data.containsKey(p)

    operator fun contains(p: PosXY): Boolean = containsPos(p)

    fun getOrElse(p: PosXY, default: A): A = get(p) ?: default

    fun isEqAt(p: PosXY, value: A): Boolean =
        rawContains(p.x, p.y) && data[p] == value

    val allPos: List<PosXY> get() = data.keys.toList()

    fun sequence(): Sequence<Pair<PosXY, A>> =
        data.asSequence().map { it.key to it.value }

    fun <B> map(f: (A) -> B): MapGrid<B> {
        val newMap = LinkedHashMap<PosXY, B>()
        for ((pos, value) in data) newMap[pos] = f(value)
        return MapGrid(newMap, gridBox, cellDefault?.let(f))
    }

    fun <B> mapWithPos(f: (PosXY, A) -> B): MapGrid<B> {
        val newMap = LinkedHashMap<PosXY, B>()
        for ((pos, value) in data) newMap[pos] = f(pos, value)
        return MapGrid(newMap, gridBox)
    }

    fun transpose(): MapGrid<A> {
        val newData = data.entries.associate { (pos, value) -> PosXY(pos.y, pos.x) to value }
        val newBox = Box(
            PosXY(gridBox.lb.y, gridBox.lb.x),
            PosXY(gridBox.ru.y, gridBox.ru.x)
        )
        return MapGrid(newData, newBox, cellDefault)
    }

    fun countOf(pred: (A) -> Boolean): Int =
        data.values.count(pred)

    fun posOf(pred: (A) -> Boolean): PosXY? {
        for ((pos, value) in data) if (pred(value)) return pos
        return null
    }

    fun posOf(value: A): PosXY? = posOf { it == value }

    fun allPosOf(pred: (A) -> Boolean): List<PosXY> =
        data.filterValues(pred).keys.toList()

    fun allPosOf(value: A): List<PosXY> = allPosOf { it == value }

    fun filter(pred: (A) -> Boolean): MapGrid<A> =
        MapGrid(data.filterValues(pred), gridBox, cellDefault)

    fun filterWithPos(pred: (PosXY, A) -> Boolean): MapGrid<A> =
        MapGrid(data.filter { pred(it.key, it.value) }, gridBox, cellDefault)

    val size: Int get() = data.size

    fun isEmpty(): Boolean = data.isEmpty()

    fun withDefault(default: A?): MapGrid<A> =
        MapGrid(data, gridBox, default)

    fun near(
        dirs: List<PosXY> = Dirs.Axis,
        f: (MapGrid<A>, PosXY, PosXY) -> Boolean = { _, _, _ -> true },
    ): Neighbors<PosXY> = { p ->
        dirs.map { p + it }.filter { containsPos(it) }.filter { f(this, p, it) }
    }

    fun neighbors(
        p: PosXY,
        dirs: List<PosXY> = Dirs.Axis,
        f: (MapGrid<A>, PosXY, PosXY) -> Boolean = { _, _, _ -> true },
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
        val v = get(PosXY(x, y))
        if (v != null) mapf(v) else " "
    }

    fun asString(): String = mkString()

    override fun toString(): String = mkString()

    companion object {
        /** Explicit rectangular box with origin at (0,0). */
        fun boxOf(width: Int, height: Int): Box =
            if (width <= 0 || height <= 0) Box(PosXY.Zero, PosXY(-1, -1))
            else Box(PosXY.Zero, PosXY(width - 1, height - 1))

        fun <A> of(width: Int, height: Int, vararg entries: Pair<PosXY, A>): MapGrid<A> {
            val map = LinkedHashMap<PosXY, A>()
            for ((pos, value) in entries) map[pos] = value
            return MapGrid(map, boxOf(width, height))
        }

        fun <A> of(box: Box, vararg entries: Pair<PosXY, A>): MapGrid<A> {
            val map = LinkedHashMap<PosXY, A>()
            for ((pos, value) in entries) map[pos] = value
            return MapGrid(map, box)
        }

        fun <A> of(vararg entries: Pair<PosXY, A>): MapGrid<A> {
            val map = LinkedHashMap<PosXY, A>()
            for ((pos, value) in entries) map[pos] = value
            val box = if (entries.isEmpty()) boxOf(0, 0)
            else entries.map { it.first }.boundingBox()
            return MapGrid(map, box)
        }

        fun <A> of(positions: List<PosXY>, value: A): MapGrid<A> {
            val map = LinkedHashMap<PosXY, A>()
            for (pos in positions) map[pos] = value
            val box = if (positions.isEmpty()) boxOf(0, 0) else positions.boundingBox()
            return MapGrid(map, box)
        }

        fun <A> empty(width: Int, height: Int): MapGrid<A> =
            MapGrid(emptyMap(), boxOf(width, height))

        fun <A> empty(box: Box = boxOf(0, 0)): MapGrid<A> =
            MapGrid(emptyMap(), box)

        fun ofChars(
            text: String,
            skip: Set<Char> = setOf('.'),
            default: Char? = null
        ): MapGrid<Char> = ofChars(text.lines(), skip, default)

        fun ofChars(
            lines: List<String>,
            skip: Set<Char> = setOf('.'),
            default: Char? = null
        ): MapGrid<Char> {
            val map = LinkedHashMap<PosXY, Char>()
            val h = lines.size
            val w = lines.maxOfOrNull { it.length } ?: 0
            for (y in 0 until h) {
                val row = lines[y]
                for (x in row.indices) {
                    val c = row[x]
                    if (c !in skip) map[PosXY(x, y)] = c
                }
            }
            return MapGrid(map, boxOf(w, h), default)
        }

        fun <A> of(
            text: String,
            skip: Set<Char> = emptySet(),
            default: A? = null,
            parse: (Char) -> A
        ): MapGrid<A> = of(text.lines(), skip, default, parse)

        fun <A> of(
            lines: List<String>,
            skip: Set<Char> = emptySet(),
            default: A? = null,
            parse: (Char) -> A
        ): MapGrid<A> {
            val map = LinkedHashMap<PosXY, A>()
            val h = lines.size
            val w = lines.maxOfOrNull { it.length } ?: 0
            for (y in 0 until h) {
                val row = lines[y]
                for (x in row.indices) {
                    val c = row[x]
                    if (c !in skip) map[PosXY(x, y)] = parse(c)
                }
            }
            return MapGrid(map, boxOf(w, h), default)
        }
    }
}

fun String.asMapGrid(
    skip: Set<Char> = setOf('.'),
    default: Char? = null
): MapGrid<Char> = MapGrid.ofChars(this, skip, default)
