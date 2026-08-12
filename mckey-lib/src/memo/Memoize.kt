package memo

/**
 * Memoize a recursive function.
 *
 * [f] receives the memoized function as [recur] so recursion goes through the cache:
 *
 * ```
 * val fib = memoize<Int, Long> { fib, n ->
 *     if (n <= 1) n.toLong() else fib(n - 1) + fib(n - 2)
 * }
 * ```
 */
fun <K, V> memoize(f: (recur: (K) -> V, key: K) -> V): (K) -> V {
    val cache = HashMap<K, V>()
    lateinit var memoized: (K) -> V
    memoized = { key ->
        cache.getOrPut(key) { f(memoized, key) }
    }
    return memoized
}

/** Memoize a non-recursive pure function. */
fun <K, V> memoize(f: (K) -> V): (K) -> V {
    val cache = HashMap<K, V>()
    return { key -> cache.getOrPut(key) { f(key) } }
}

/**
 * Memoized function with inspectable cache ([size], [clear], [containsKey]).
 * Same recursive contract as [memoize].
 */
class Memo<K, V>(
    private val f: (recur: (K) -> V, key: K) -> V,
) : (K) -> V {

    private val cache = HashMap<K, V>()

    val size: Int get() = cache.size

    fun clear() {
        cache.clear()
    }

    fun containsKey(key: K): Boolean = key in cache

    override fun invoke(key: K): V =
        cache.getOrPut(key) { f(this, key) }
}
