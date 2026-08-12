package grid

import pos.PosXY

class Board(
    private val rows: Array<CharArray>,
    override val width: Int,
    override val height: Int
) : Grid<Char> {

    /** Sparse view: cells in [skip] are dropped; box stays the full board. */
    fun toMapGrid(skip: Set<Char> = setOf('.'), default: Char? = null): MapGrid<Char> {
        val map = LinkedHashMap<PosXY, Char>()
        for (y in 0 until height)
            for (x in 0 until width) {
                val c = rows[y][x]
                if (c !in skip) map[PosXY(x, y)] = c
            }
        return MapGrid(map, gridBox, default)
    }


    override fun rawGet(x: Int, y: Int): Char? =
        if (x in 0 until width && y in 0 until height) rows[y][x] else null

    override fun rawSet(x: Int, y: Int, value: Char): Grid<Char> {
        val newRows = rows.copyOf()
        val newRow = rows[y].copyOf()
        newRow[x] = value
        newRows[y] = newRow
        return Board(newRows, width, height)
    }

    override fun rawContains(x: Int, y: Int): Boolean =
        x in 0 until width && y in 0 until height

    override fun <B> map(f: (Char) -> B): Grid<B> {
        @Suppress("UNCHECKED_CAST")
        val newRows = arrayOfNulls<Array<Any>>(height) as Array<Array<B>>
        for (y in 0 until height) {
            val row = arrayOfNulls<Any>(width) as Array<B>
            for (x in 0 until width) row[x] = f(rows[y][x])
            newRows[y] = row
        }
        return ArrayGrid(newRows, width, height)
    }

    override fun <B> mapWithPos(f: (PosXY, Char) -> B): Grid<B> {
        @Suppress("UNCHECKED_CAST")
        val newRows = arrayOfNulls<Array<Any>>(height) as Array<Array<B>>
        for (y in 0 until height) {
            val row = arrayOfNulls<Any>(width) as Array<B>
            for (x in 0 until width) row[x] = f(PosXY(x, y), rows[y][x])
            newRows[y] = row
        }
        return ArrayGrid(newRows, width, height)
    }

    override fun transpose(): Board {
        val newRows = Array(width) { x ->
            CharArray(height) { y -> rows[y][x] }
        }
        return Board(newRows, height, width)
    }

    fun mapChar(f: (Char) -> Char): Board =
        Board(Array(height) { y -> CharArray(width) { x -> f(rows[y][x]) } }, width, height)

    fun countChar(ch: Char): Int {
        var count = 0
        for (y in 0 until height)
            for (x in 0 until width)
                if (rows[y][x] == ch) count++
        return count
    }

    fun allPosOfChar(ch: Char): List<PosXY> = buildList {
        for (y in 0 until height)
            for (x in 0 until width)
                if (rows[y][x] == ch) add(PosXY(x, y))
    }

    fun posOfChar(ch: Char): PosXY? {
        for (y in 0 until height)
            for (x in 0 until width)
                if (rows[y][x] == ch) return PosXY(x, y)
        return null
    }

    override fun countOf(pred: (Char) -> Boolean): Int {
        var count = 0
        for (y in 0 until height)
            for (x in 0 until width)
                if (pred(rows[y][x])) count++
        return count
    }

    override fun posOf(pred: (Char) -> Boolean): PosXY? {
        for (y in 0 until height)
            for (x in 0 until width)
                if (pred(rows[y][x])) return PosXY(x, y)
        return null
    }

    override fun allPosOf(pred: (Char) -> Boolean): List<PosXY> = buildList {
        for (y in 0 until height)
            for (x in 0 until width)
                if (pred(rows[y][x])) add(PosXY(x, y))
    }

    override fun toString(): String = mkString()

    companion object {
        fun of(text: String): Board = of(text.lines())

        fun of(lines: List<String>): Board {
            val h = lines.size
            val w = lines.firstOrNull()?.length ?: 0
            val rows = Array(h) { y ->
                CharArray(w) { x -> if (x < lines[y].length) lines[y][x] else ' ' }
            }
            return Board(rows, w, h)
        }
    }
}

fun String.asBoard(): Board = Board.of(this)
