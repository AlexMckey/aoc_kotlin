package intervals

/**
 * Normalized set of disjoint, sorted, non-adjacent [Interval]s (inclusive closed).
 * All mutating-style ops return a new instance.
 */
class Intervals private constructor(
    private val intervals: List<Interval>,
) : Iterable<Interval> {

    val count: Int get() = intervals.size
    /** Total number of covered points (sum of sizes). */
    val size: Long
        get() = intervals.fold(0L) { acc, i -> Math.addExact(acc, i.size) }
    val isEmpty: Boolean get() = intervals.isEmpty()

    fun toList(): List<Interval> = intervals

    fun add(interval: Interval): Intervals =
        if (interval.isEmpty) this else normalize(intervals + interval)

    fun merge(more: Collection<Interval>): Intervals =
        normalize(intervals + more)

    fun remove(interval: Interval): Intervals {
        if (interval.isEmpty || isEmpty) return this
        return normalize(intervals.flatMap { it.difference(interval) })
    }

    fun union(other: Intervals): Intervals =
        normalize(intervals + other.intervals)

    fun intersect(other: Intervals): Intervals {
        if (isEmpty || other.isEmpty) return Empty
        val result = ArrayList<Interval>()
        var i = 0
        var j = 0
        while (i < intervals.size && j < other.intervals.size) {
            val a = intervals[i]
            val b = other.intervals[j]
            val inter = a.intersect(b)
            if (!inter.isEmpty) result += inter
            if (a.end < b.end) i++ else j++
        }
        return if (result.isEmpty()) Empty else Intervals(result)
    }

    fun minus(other: Intervals): Intervals =
        other.intervals.fold(this) { acc, iv -> acc.remove(iv) }

    operator fun plus(interval: Interval): Intervals = add(interval)
    operator fun minus(interval: Interval): Intervals = remove(interval)
    operator fun plus(other: Intervals): Intervals = union(other)

    fun contains(value: Long): Boolean =
        intervals.any { it.contains(value) }

    fun contains(interval: Interval): Boolean =
        interval.isEmpty || intervals.any { it.contains(interval) }

    fun overlaps(other: Intervals): Boolean =
        intervals.any { a -> other.intervals.any { b -> a.overlaps(b) } }

    /** Points of [universe] not covered by this set. */
    fun complement(universe: Interval): Intervals =
        if (universe.isEmpty) Empty
        else of(universe).minus(this)

    fun span(): Interval =
        if (intervals.isEmpty()) Interval.Empty
        else Interval.of(intervals.first().start, intervals.last().end)

    /** Gaps strictly between consecutive intervals (no outer universe). */
    fun gaps(): Intervals {
        if (intervals.size <= 1) return Empty
        val result = ArrayList<Interval>()
        for (i in 0 until intervals.lastIndex) {
            val cur = intervals[i]
            val next = intervals[i + 1]
            if (cur.end != Long.MAX_VALUE && cur.end + 1L < next.start) {
                result += Interval.of(cur.end + 1L, next.start - 1L)
            }
        }
        return if (result.isEmpty()) Empty else Intervals(result)
    }

    fun shift(delta: Long): Intervals =
        if (delta == 0L || isEmpty) this
        else normalize(intervals.map { it.shift(delta) })

    /** Maps every bound `p` to `origin - p`. Components come back in ascending order. */
    fun reflect(origin: Long): Intervals =
        if (isEmpty) this else normalize(intervals.map { it.reflect(origin) })

    /** Components restricted to points `< point`. */
    fun below(point: Long): Intervals = cut { it.below(point) }

    /** Components restricted to points `<= point`. */
    fun atMost(point: Long): Intervals = cut { it.atMost(point) }

    /** Components restricted to points `>= point`. */
    fun atLeast(point: Long): Intervals = cut { it.atLeast(point) }

    /** Components restricted to points `> point`. */
    fun above(point: Long): Intervals = cut { it.above(point) }

    private fun cut(slice: (Interval) -> Interval): Intervals {
        if (isEmpty) return this
        val parts = intervals.map(slice).filter { !it.isEmpty }
        return if (parts.isEmpty()) Empty else Intervals(parts)
    }

    override fun iterator(): Iterator<Interval> = intervals.iterator()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Intervals) return false
        return intervals == other.intervals
    }

    override fun hashCode(): Int = intervals.hashCode()

    override fun toString(): String =
        if (isEmpty) "∅" else intervals.joinToString(", ", "{", "}")

    companion object {
        val Empty: Intervals = Intervals(emptyList())

        fun of(interval: Interval): Intervals =
            if (interval.isEmpty) Empty else Intervals(listOf(interval))

        fun of(vararg intervals: Interval): Intervals =
            normalize(intervals.asList())

        fun of(intervals: Collection<Interval>): Intervals =
            normalize(intervals)

        fun fromPairs(vararg ranges: Pair<Long, Long>): Intervals =
            normalize(ranges.map { Interval.of(it.first, it.second) })

        /**
         * Sort + linear scan: merge overlapping and adjacent intervals.
         */
        fun normalize(items: Collection<Interval>): Intervals {
            val sorted = items.asSequence()
                .filter { !it.isEmpty }
                .sorted()
                .toList()
            if (sorted.isEmpty()) return Empty

            val out = ArrayList<Interval>(sorted.size)
            var cur = sorted[0]
            for (i in 1 until sorted.size) {
                val next = sorted[i]
                cur = if (cur.overlaps(next) || cur.isAdjacent(next)) {
                    cur.span(next)
                } else {
                    out += cur
                    next
                }
            }
            out += cur
            return Intervals(out)
        }

        /** Alias for [normalize]. */
        fun merge(items: Collection<Interval>): Intervals = normalize(items)
    }
}
