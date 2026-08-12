package memo

import kotlin.test.*
import org.junit.jupiter.api.Test

class MemoizeTest {

    @Test
    fun `recursive fib`() {
        var calls = 0
        val fib = memoize<Int, Long> { fib, n ->
            calls++
            if (n <= 1) n.toLong() else fib(n - 1) + fib(n - 2)
        }
        assertEquals(55L, fib(10))
        // without memo: exponential; with memo: O(n) entries, each computed once
        assertTrue(calls <= 11) // n=0..10 roughly
        assertEquals(55L, fib(10))
        assertTrue(calls <= 11) // second call fully cached
    }

    @Test
    fun `non-recursive memoize`() {
        var calls = 0
        val f = memoize<Int, Int> { x ->
            calls++
            x * x
        }
        assertEquals(25, f(5))
        assertEquals(25, f(5))
        assertEquals(1, calls)
        assertEquals(36, f(6))
        assertEquals(2, calls)
    }

    @Test
    fun `Memo size clear containsKey`() {
        val fib = Memo<Int, Long> { fib, n ->
            if (n <= 1) n.toLong() else fib(n - 1) + fib(n - 2)
        }
        assertEquals(8L, fib(6))
        assertTrue(fib.size >= 7)
        assertTrue(fib.containsKey(6))
        assertTrue(fib.containsKey(0))
        fib.clear()
        assertEquals(0, fib.size)
        assertFalse(fib.containsKey(6))
        assertEquals(8L, fib(6))
    }

    @Test
    fun `multi-arg key via data class`() {
        data class S(val a: Int, val b: Int)
        var calls = 0
        val add = memoize<S, Int> { _, s ->
            calls++
            s.a + s.b
        }
        assertEquals(5, add(S(2, 3)))
        assertEquals(5, add(S(2, 3)))
        assertEquals(1, calls)
        assertEquals(7, add(S(3, 4)))
        assertEquals(2, calls)
    }

    @Test
    fun `independent caches`() {
        var c1 = 0
        var c2 = 0
        val f1 = memoize<Int, Int> { x -> c1++; x }
        val f2 = memoize<Int, Int> { x -> c2++; x }
        f1(1)
        f1(1)
        f2(1)
        assertEquals(1, c1)
        assertEquals(1, c2)
    }
}
