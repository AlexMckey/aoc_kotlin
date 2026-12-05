package grid

import pos.Box
import pos.PosXY

/** Flat row-major index: `y * width + x`. */
internal fun denseIndex(x: Int, y: Int, width: Int): Int = y * width + x

internal fun denseInBounds(x: Int, y: Int, width: Int, height: Int): Boolean =
    x in 0 until width && y in 0 until height

internal fun denseBox(width: Int, height: Int): Box =
    if (width <= 0 || height <= 0) Box(PosXY.Zero, PosXY(-1, -1))
    else Box(PosXY.Zero, PosXY(width - 1, height - 1))

internal fun denseAllPos(width: Int, height: Int): List<PosXY> = buildList {
    for (y in 0 until height)
        for (x in 0 until width)
            add(PosXY(x, y))
}

@Suppress("UNCHECKED_CAST")
internal fun <A> allocFlat(size: Int): Array<A> =
    arrayOfNulls<Any>(size) as Array<A>

internal fun renderGrid(
    box: Box,
    firstRow: String = "",
    rowSep: String = "\n",
    lastRow: String = "",
    firstPos: String = "",
    posSep: String = "",
    lastPos: String = "",
    cell: (Int, Int) -> String,
): String {
    if (box.width <= 0 || box.height <= 0) return ""
    return buildString {
        append(firstRow)
        for (y in box.lb.y..box.ru.y) {
            if (y > box.lb.y) append(rowSep)
            append(firstPos)
            for (x in box.lb.x..box.ru.x) {
                if (x > box.lb.x) append(posSep)
                append(cell(x, y))
            }
            append(lastPos)
        }
        append(lastRow)
    }
}
