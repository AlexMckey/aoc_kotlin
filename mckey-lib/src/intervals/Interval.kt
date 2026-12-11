package intervals

/**
 * Inclusive integer interval `[start, end]`.
 *
 * **Empty** is represented by `start > end` (canonical [Empty] = `[1, 0]`).
 * No separate flag — one less invariant to keep in sync.
 */
data class Interval(
    val start: Long,
    val end: Long,
) : Comparable<Interval> {

    val isEmpty: Boolean get() = start > end
    val isPoint: Boolean get() = !isEmpty && start == end

    /** Number of integer points; 0 if empty. Overflow → ArithmeticException. */
    val size: Long
        get() = if (isEmpty) 0L
        else Math.addExact(Math.subtractExact(end, start), 1L)

    val range: LongRange
        get() = if (isEmpty) LongRange.EMPTY else start..end

    operator fun contains(value: Long): Boolean =
        !isEmpty && value in start..end

    /** True if every point of [other] is in this (empty [other] is contained). */
    operator fun contains(other: Interval): Boolean = when {
        other.isEmpty -> true
        isEmpty -> false
        else -> start <= other.start && end >= other.end
    }

    fun overlaps(other: Interval): Boolean =
        !isEmpty && !other.isEmpty && start <= other.end && other.start <= end

    fun intersect(other: Interval): Interval =
        if (!overlaps(other)) Empty
        else of(maxOf(start, other.start), minOf(end, other.end))

    /**
     * Bounding span (may fill a gap between disjoint intervals).
     * Not set-union — use [Intervals] for disjoint unions.
     */
    fun span(other: Interval): Interval = when {
        isEmpty -> other
        other.isEmpty -> this
        else -> of(minOf(start, other.start), maxOf(end, other.end))
    }

    /** Touching endpoints without overlap: `[1,2]` adjacent to `[3,4]`. */
    fun isAdjacent(other: Interval): Boolean {
        if (isEmpty || other.isEmpty) return false
        return end != Long.MAX_VALUE && end + 1L == other.start ||
            other.end != Long.MAX_VALUE && other.end + 1L == start
    }

    fun isBefore(other: Interval): Boolean =
        !isEmpty && !other.isEmpty && end < other.start

    fun isAfter(other: Interval): Boolean = other.isBefore(this)

    /**
     * Set difference: this \ [other] as 0–2 closed intervals.
     */
    fun difference(other: Interval): List<Interval> {
        if (isEmpty) return emptyList()
        if (other.isEmpty || !overlaps(other)) return listOf(this)
        val out = ArrayList<Interval>(2)
        if (start < other.start) {
            out += of(start, other.start - 1L)
        }
        if (end > other.end && other.end != Long.MAX_VALUE) {
            out += of(other.end + 1L, end)
        } else if (end > other.end && other.end == Long.MAX_VALUE) {
            // nothing to the right of MaxValue
        }
        return out.filter { !it.isEmpty }
    }

    fun shift(offset: Long): Interval =
        if (isEmpty || offset == 0L) this
        else of(Math.addExact(start, offset), Math.addExact(end, offset))

    /** Maps each bound `p` to `origin - p`. The ends swap, so the result stays ascending. */
    fun reflect(origin: Long): Interval =
        if (isEmpty) Empty
        else of(Math.subtractExact(origin, end), Math.subtractExact(origin, start))

    /** Largest sub-interval whose points are `< point`. */
    fun below(point: Long): Interval {
        if (isEmpty || start >= point) return Empty
        return of(start, minOf(end, point - 1L))
    }

    /** Largest sub-interval whose points are `<= point`. */
    fun atMost(point: Long): Interval {
        if (isEmpty || start > point) return Empty
        return of(start, minOf(end, point))
    }

    /** Largest sub-interval whose points are `>= point`. */
    fun atLeast(point: Long): Interval {
        if (isEmpty || end < point) return Empty
        return of(maxOf(start, point), end)
    }

    /** Largest sub-interval whose points are `> point`. */
    fun above(point: Long): Interval {
        if (isEmpty || end <= point) return Empty
        return of(maxOf(start, point + 1L), end)
    }

    fun expand(amount: Long): Interval =
        if (isEmpty) Empty
        else of(Math.subtractExact(start, amount), Math.addExact(end, amount))

    fun shrink(amount: Long): Interval =
        if (isEmpty) Empty
        else of(Math.addExact(start, amount), Math.subtractExact(end, amount))

    fun clamp(bounds: Interval): Interval = intersect(bounds)

    override fun compareTo(other: Interval): Int {
        if (isEmpty && other.isEmpty) return 0
        if (isEmpty) return -1
        if (other.isEmpty) return 1
        val c = start.compareTo(other.start)
        return if (c != 0) c else end.compareTo(other.end)
    }

    override fun toString(): String =
        if (isEmpty) "∅" else "[$start..$end]"

    companion object {
        /** Canonical empty: `start > end`. */
        val Empty: Interval = Interval(1L, 0L)

        fun of(start: Long, end: Long): Interval =
            if (start <= end) Interval(start, end) else Empty

        fun of(range: IntRange): Interval =
            if (range.isEmpty()) Empty else of(range.first.toLong(), range.last.toLong())

        fun of(range: LongRange): Interval =
            if (range.isEmpty()) Empty else of(range.first, range.last)

        fun point(value: Long): Interval = Interval(value, value)

        /**
         * Parse two integers from a string (supports negatives).
         * Examples: `"1-5"`, `"1..5"`, `"[1, 5]"`, `"-3..10"`.
         */
        fun of(string: String): Interval {
            val r = """(-?\d+).*?(-?\d+)""".toRegex()
            val m = r.find(string) ?: return Empty
            val (a, b) = m.destructured
            return of(a.toLong(), b.toLong())
        }
    }
}
