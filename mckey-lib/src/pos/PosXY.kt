package pos

import common.WithPosXY
import exts.pair
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sign

import math.wrap

/**
 * 2D point / vector for AoC grids (x right, y down unless noted).
 *
 * Core arithmetic only. Lattice / polygon helpers → [Geometry].
 * Neighbors on a map → [grid.Grid.near] / [Dirs], not methods here.
 */
data class PosXY(val x: Int = 0, val y: Int = 0) : WithPosXY {
    override val p: PosXY = this
    override fun toString(): String = "($x;$y)"

    // === Arithmetic ===
    operator fun plus(p: PosXY) = PosXY(x + p.x, y + p.y)
    operator fun plus(k: Int) = PosXY(x + k, y + k)
    operator fun minus(p: PosXY) = PosXY(x - p.x, y - p.y)
    operator fun unaryMinus() = PosXY(-x, -y)
    operator fun times(k: Int) = PosXY(x * k, y * k)
    operator fun div(k: Int) = PosXY(x / k, y / k)

    // === Products ===
    fun cross(p: PosXY): Long = x.toLong() * p.y - p.x.toLong() * y
    fun dot(p: PosXY): Long = x.toLong() * p.x + y.toLong() * p.y

    // === Component-wise ===
    infix fun max(p: PosXY): PosXY = PosXY(x.coerceAtLeast(p.x), y.coerceAtLeast(p.y))
    infix fun min(p: PosXY): PosXY = PosXY(x.coerceAtMost(p.x), y.coerceAtMost(p.y))
    val abs: PosXY get() = PosXY(abs(x), abs(y))
    val sign: PosXY get() = PosXY(x.sign, y.sign)
    val swap: PosXY get() = PosXY(y, x)

    /** Positive modulo per axis (torus / wrap maps). Prefer over `%` for negative coords. */
    infix fun wrap(p: PosXY): PosXY = PosXY(x.wrap(p.x), y.wrap(p.y))

    // === Distances ===
    fun distance(p: PosXY): Double =
        hypot((p.x - x).toDouble(), (p.y - y).toDouble())

    fun manhattanDistance(p: PosXY = Zero): Int =
        abs(this.x - p.x) + abs(this.y - p.y)

    // === Rotations (grid: y increases downward) ===
    val rotL: PosXY get() = PosXY(y, -x)
    val rotR: PosXY get() = PosXY(-y, x)
    val flip: PosXY get() = PosXY(-x, -y)
    val flipX: PosXY get() = PosXY(-x, y)
    val flipY: PosXY get() = PosXY(x, -y)

    fun rotL(cnt: Int): PosXY = when (cnt.wrap(4)) {
        0 -> this
        1 -> rotL
        2 -> flip
        3 -> rotR
        else -> error("unreachable")
    }

    fun rotR(cnt: Int): PosXY = when (cnt.wrap(4)) {
        0 -> this
        1 -> rotR
        2 -> flip
        3 -> rotL
        else -> error("unreachable")
    }

    /** 90° CCW if y increases upward (math plane). */
    val rotLMath: PosXY get() = PosXY(-y, x)
    /** 90° CW if y increases upward (math plane). */
    val rotRMath: PosXY get() = PosXY(y, -x)

    companion object {
        private val SPLIT_RE = Regex("[,;]")

        val Zero = PosXY(0, 0)

        fun of(s: String): PosXY = s
            .split(SPLIT_RE)
            .map(String::toInt)
            .pair
            .let { PosXY(it.first, it.second) }

        val allTransformations: List<(PosXY) -> PosXY>
            get() {
                val rots = (0..3).map{ i -> { p: PosXY -> p.rotL(i) }}
                return rots + rots.map { f -> { p: PosXY -> f(p.flipX) } }
            }
    }
}

val Pair<Int, Int>.of: PosXY get() = PosXY(first, second)

fun PosXY.inArea(box: Box): Boolean = box.contains(this)

fun Iterable<PosXY>.boundingBox(): Box {
    val it = this.iterator()
    require(it.hasNext()) { "Empty collection has no bounding box" }
    val first = it.next()
    var minX = first.x; var maxX = first.x
    var minY = first.y; var maxY = first.y
    while (it.hasNext()) {
        val p = it.next()
        if (p.x < minX) minX = p.x
        if (p.x > maxX) maxX = p.x
        if (p.y < minY) minY = p.y
        if (p.y > maxY) maxY = p.y
    }
    return Box(PosXY(minX, minY), PosXY(maxX, maxY))
}

val String.asPosXY: PosXY get() = PosXY.of(this)
