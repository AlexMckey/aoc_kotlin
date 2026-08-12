package pos

import kotlin.math.abs
import math.gcd

/**
 * Polygon / lattice helpers (not core point arithmetic).
 * Use from days that need area, rays, or trench-style geometry.
 */
object Geometry {

    /**
     * Integer lattice points on the segment [from]→[to] (Bresenham-style via gcd step).
     * If [from] == [to], returns only [from] when [includeEnd], else empty.
     */
    fun latticeLine(
        from: PosXY,
        to: PosXY,
        includeEnd: Boolean = true,
    ): Sequence<PosXY> {
        val delta = to - from
        if (delta == PosXY.Zero) {
            return if (includeEnd) sequenceOf(from) else emptySequence()
        }
        val steps = gcd(abs(delta.x), abs(delta.y))
        val step = delta / steps
        return generateSequence(from) { it + step }
            .take(if (includeEnd) steps + 1 else steps)
    }

    /** Twice signed area via shoelace (absolute); always even for integer lattice polygons. */
    fun shoelace2(points: List<PosXY>): Long {
        if (points.size < 3) return 0L
        var sum = 0L
        for (i in points.indices) {
            val cur = points[i]
            val next = points[(i + 1) % points.size]
            sum = Math.addExact(sum, cur.cross(next))
        }
        return abs(sum)
    }

    /** Integer polygon area (shoelace / 2). Requires even [shoelace2]. */
    fun shoelace(points: List<PosXY>): Long {
        val d = shoelace2(points)
        require(d % 2L == 0L) { "Polygon area is not an integer: $d/2" }
        return d / 2L
    }

    /** Twice Pick's theorem result: 2A = 2i + b - 2 → picks2 = 2i + b - 2. */
    fun picks2(interior: Long, boundary: Long): Long =
        Math.subtractExact(Math.addExact(interior * 2, boundary), 2)

    /** Pick's theorem area A = i + b/2 - 1. */
    fun picks(interior: Long, boundary: Long): Long {
        val d = picks2(interior, boundary)
        require(d % 2L == 0L) { "Pick's theorem gives non-integer area: $d/2" }
        return d / 2L
    }
}

// ---------------------------------------------------------------------------
// Future (not implemented)
// ---------------------------------------------------------------------------
//
// - PosXY.pack() / Long.unpackPos() — packed Long keys for huge HashSet/Map floods
// - @JvmInline value class PosKey — type-safe packed coordinates
// - angle(from, to) degrees — asteroid-style angular sweeps
// - PosXYZ when a 3D day appears
//
