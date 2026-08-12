package grid

import pos.PosXY

class ArrayGrid<A>(
    private val rows: Array<Array<A>>,
    override val width: Int,
    override val height: Int
) : Grid<A> {

    override fun rawGet(x: Int, y: Int): A? =
        if (x in 0 until width && y in 0 until height) rows[y][x] else null

    override fun rawSet(x: Int, y: Int, value: A): Grid<A> {
        val newRows = rows.copyOf()
        val newRow = rows[y].copyOf()
        newRow[x] = value
        newRows[y] = newRow
        return ArrayGrid(newRows, width, height)
    }

    override fun rawContains(x: Int, y: Int): Boolean =
        x in 0 until width && y in 0 until height

    override fun <B> map(f: (A) -> B): Grid<B> {
        @Suppress("UNCHECKED_CAST")
        val newRows = arrayOfNulls<Array<Any>>(height) as Array<Array<B>>
        for (y in 0 until height) {
            val row = arrayOfNulls<Any>(width) as Array<B>
            for (x in 0 until width) row[x] = f(rows[y][x])
            newRows[y] = row
        }
        return ArrayGrid(newRows, width, height)
    }

    override fun <B> mapWithPos(f: (PosXY, A) -> B): Grid<B> {
        @Suppress("UNCHECKED_CAST")
        val newRows = arrayOfNulls<Array<Any>>(height) as Array<Array<B>>
        for (y in 0 until height) {
            val row = arrayOfNulls<Any>(width) as Array<B>
            for (x in 0 until width) row[x] = f(PosXY(x, y), rows[y][x])
            newRows[y] = row
        }
        return ArrayGrid(newRows, width, height)
    }

    override fun transpose(): ArrayGrid<A> {
        @Suppress("UNCHECKED_CAST")
        val newRows = arrayOfNulls<Array<Any>>(width) as Array<Array<A>>
        for (x in 0 until width) {
            val row = arrayOfNulls<Any>(height) as Array<A>
            for (y in 0 until height) row[y] = rows[y][x]
            newRows[x] = row
        }
        return ArrayGrid(newRows, height, width)
    }

    override fun countOf(pred: (A) -> Boolean): Int {
        var count = 0
        for (y in 0 until height)
            for (x in 0 until width)
                if (pred(rows[y][x])) count++
        return count
    }

    override fun posOf(pred: (A) -> Boolean): PosXY? {
        for (y in 0 until height)
            for (x in 0 until width)
                if (pred(rows[y][x])) return PosXY(x, y)
        return null
    }

    override fun allPosOf(pred: (A) -> Boolean): List<PosXY> = buildList {
        for (y in 0 until height)
            for (x in 0 until width)
                if (pred(rows[y][x])) add(PosXY(x, y))
    }

    override fun toString(): String = mkString()

    companion object {
        fun <A> of(width: Int, height: Int, init: (Int, Int) -> A): ArrayGrid<A> {
            @Suppress("UNCHECKED_CAST")
            val rows = arrayOfNulls<Array<Any>>(height) as Array<Array<A>>
            for (y in 0 until height) {
                val row = arrayOfNulls<Any>(width) as Array<A>
                for (x in 0 until width) row[x] = init(x, y)
                rows[y] = row
            }
            return ArrayGrid(rows, width, height)
        }

        fun <A> of(width: Int, height: Int, default: A): ArrayGrid<A> {
            @Suppress("UNCHECKED_CAST")
            val rows = arrayOfNulls<Array<Any>>(height) as Array<Array<A>>
            for (y in 0 until height) {
                val row = arrayOfNulls<Any>(width) as Array<A>
                for (x in 0 until width) row[x] = default
                rows[y] = row
            }
            return ArrayGrid(rows, width, height)
        }

        fun <A> of(text: String, parse: (Char) -> A): ArrayGrid<A> =
            of(text.lines(), parse)

        fun <A> of(rows: List<String>, parse: (Char) -> A): ArrayGrid<A> {
            val h = rows.size
            val w = rows.firstOrNull()?.length ?: 0
            @Suppress("UNCHECKED_CAST")
            val data = arrayOfNulls<Array<Any>>(h) as Array<Array<A>>
            for (y in 0 until h) {
                val row = arrayOfNulls<Any>(w) as Array<A>
                for (x in 0 until w) row[x] = parse(rows[y][x])
                data[y] = row
            }
            return ArrayGrid(data, w, h)
        }
    }
}
