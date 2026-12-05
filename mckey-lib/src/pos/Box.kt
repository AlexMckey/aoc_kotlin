package pos

class Box(p1: PosXY, p2: PosXY) {
    val lb = p1 min p2
    val ru = p1 max p2
    val first = lb
    val second = ru
    //TODO Добавить свойства rb и lu

    val width: Int get() = ru.x - lb.x + 1
    val height: Int get() = ru.y - lb.y + 1
    val area: Long get() = width.toLong() * height.toLong()
    val size: Int get() {
        require(area <= Int.MAX_VALUE) { "Box area is too large for Int: $area" }
        return area.toInt()
    }

    companion object {
        fun of(p1: Pair<PosXY, PosXY>): Box = Box(p1.first, p1.second)
        fun of(p1: PosXY): Box = Box(PosXY.Zero, p1)
    }

    override fun toString(): String = "[$lb:$ru]"

    fun sequence(): Sequence<PosXY> = sequence {
        for (y in lb.y..ru.y) {
            for (x in lb.x..ru.x) {
                yield(PosXY(x, y))
            }
        }
    }

    fun contains(p: PosXY): Boolean = p.x in lb.x..ru.x && p.y in lb.y..ru.y

    fun contains(b: Box): Boolean =
        b.lb.x >= lb.x && b.ru.x <= ru.x && b.lb.y >= lb.y && b.ru.y <= ru.y

    fun union(b: Box): Box = Box(lb min b.lb, ru max b.ru)

    fun intersect(b: Box): Box? {
        val interMin = lb max b.lb
        val interMax = ru min b.ru
        return if (interMin.x <= interMax.x && interMin.y <= interMax.y)
            Box(interMin, interMax)
        else null
    }

    fun expandToInclude(p: PosXY): Box =
        if (contains(p)) this else Box(lb min p, ru max p)

    fun inflate(by: Int): Box {
        require(by >= 0) { "Inflate amount must be non-negative, got $by" }
        return Box(PosXY(lb.x - by, lb.y - by), PosXY(ru.x + by, ru.y + by))
    }

    fun deflate(by: Int): Box? {
        require(by >= 0) { "Deflate amount must be non-negative, got $by" }
        val newLb = PosXY(lb.x + by, lb.y + by)
        val newRu = PosXY(ru.x - by, ru.y - by)
        return if (newLb.x <= newRu.x && newLb.y <= newRu.y) Box(newLb, newRu) else null
    }
}
