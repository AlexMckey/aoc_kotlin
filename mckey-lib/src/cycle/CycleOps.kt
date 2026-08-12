package cycle

/**
 * Cycle start index [mu] and period [lambda].
 * Sequence: `x_0, …, x_{mu-1}, (x_mu … x_{mu+lambda-1})*`.
 */
data class CycleInfo(val mu: Int, val lambda: Int) {
    val start: Int get() = mu
    val period: Int get() = lambda
}

/**
 * Detect a repeating cycle in a (possibly infinite) stream.
 *
 * @param numReps how many periods must match to accept a cycle
 *   (`0` = first repeated element is enough, without matching the whole period content)
 * @param startPredicate cycle must begin on an element satisfying this
 * @return `(mu, lambda)` or null if the stream ends without a cycle
 */
fun <A> detectCycle(
    iterator: Iterator<A>,
    numReps: Int = 4,
    startPredicate: (A) -> Boolean = { true },
): CycleInfo? {
    require(numReps >= 0) { "Cycle repetition count must be non-negative, got $numReps" }

    val buf = ArrayList<A>()
    // element -> indices where it occurred
    val seen = HashMap<A, MutableList<Int>>()

    fun ensure(n: Int): Boolean {
        while (buf.size < n && iterator.hasNext()) buf.add(iterator.next())
        return buf.size >= n
    }

    fun equalWindows(from1: Int, from2: Int, len: Int): Boolean {
        if (len == 0) return true
        if (!ensure(maxOf(from1, from2) + len)) return false
        for (i in 0 until len) {
            if (buf[from1 + i] != buf[from2 + i]) return false
        }
        return true
    }

    var index = 0
    while (ensure(index + 1)) {
        val element = buf[index]
        if (startPredicate(element)) {
            val starts = seen[element]
            if (starts != null) {
                for (startIndex in starts) {
                    val period = index - startIndex
                    val need = period * numReps
                    if (equalWindows(index, startIndex, need)) {
                        return CycleInfo(startIndex, period)
                    }
                }
            }
        }
        seen.getOrPut(element) { ArrayList() }.add(index)
        index++
    }
    return null
}

fun <A> detectCycle(
    sequence: Sequence<A>,
    numReps: Int = 4,
    startPredicate: (A) -> Boolean = { true },
): CycleInfo? = detectCycle(sequence.iterator(), numReps, startPredicate)

fun <A> detectCycle(
    iterable: Iterable<A>,
    numReps: Int = 4,
    startPredicate: (A) -> Boolean = { true },
): CycleInfo? = detectCycle(iterable.iterator(), numReps, startPredicate)

/**
 * Map a huge iteration count into the pre-cycle + one cycle window
 * using [mu]/[start] and [lambda]/[cycle] from [detectCycle] / [floyd] / [brent].
 */
fun cycledEquivalentIterations(start: Long, cycle: Long, target: Long): Long {
    require(cycle > 0) { "cycle must be positive, got $cycle" }
    return (target - start) % cycle + start
}

/**
 * Value after [target] iterations when the sequence of values grows by a constant
 * each period (e.g. score += const per cycle).
 *
 * If the cycle repeats values exactly, use [cycledEquivalentIterations] and [f] alone.
 */
fun cycledEquivalentValue(
    start: Long,
    cycle: Long,
    target: Long,
    f: (Long) -> Long,
): Long {
    require(cycle > 0) { "cycle must be positive, got $cycle" }
    val valueAtStart = f(start)
    val valueAtEquivalent = f(cycledEquivalentIterations(start, cycle, target))
    val increaseAtEquivalent = valueAtEquivalent - valueAtStart
    val valueAtEnd = f(start + cycle)
    val numberOfPeriods = (target - start) / cycle
    val increasePerPeriod = valueAtEnd - valueAtStart
    return valueAtStart + numberOfPeriods * increasePerPeriod + increaseAtEquivalent
}

/**
 * Floyd tortoise-and-hare on `x, f(x), f(f(x)), …`.
 * Does **not** terminate if there is no cycle.
 *
 * @return (mu, lambda)
 */
fun <A> floyd(start: A, f: (A) -> A): CycleInfo {
    var tortoise = f(start)
    var hare = f(f(start))
    while (tortoise != hare) {
        tortoise = f(tortoise)
        hare = f(f(hare))
    }

    var mu = 0
    tortoise = start
    while (tortoise != hare) {
        tortoise = f(tortoise)
        hare = f(hare)
        mu++
    }

    var lambda = 1
    hare = f(tortoise)
    while (tortoise != hare) {
        hare = f(hare)
        lambda++
    }
    return CycleInfo(mu, lambda)
}

/**
 * Brent's cycle detection — often fewer [f] calls than [floyd].
 * Does **not** terminate if there is no cycle.
 */
fun <A> brent(start: A, f: (A) -> A): CycleInfo {
    var power = 1
    var lambda = 1
    var tortoise = start
    var hare = f(start)

    while (tortoise != hare) {
        if (power == lambda) {
            tortoise = hare
            power *= 2
            lambda = 0
        }
        hare = f(hare)
        lambda++
    }

    tortoise = start
    hare = start
    repeat(lambda) { hare = f(hare) }

    var mu = 0
    while (tortoise != hare) {
        tortoise = f(tortoise)
        hare = f(hare)
        mu++
    }
    return CycleInfo(mu, lambda)
}
