package aocparse

import org.junit.jupiter.api.Test
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals

@Fmt("{a},{b}")
data class TsSampleA(val a: Int, val b: Int)

@Fmt("G{id}: {vals:; }")
data class TsSampleB(val id: Int, val vals: List<Int>)

@Fmt("{x} {y} {z}")
data class TsSampleC(val x: Long, val y: Long, val z: Long)

class AocParseThreadSafetyTest {

    private val threads = 8

    @Test
    fun `concurrent first build and parse of fresh types`() {
        val pool = Executors.newFixedThreadPool(threads)
        try {
            val start = CountDownLatch(1)
            val futures = (1..threads).map {
                Callable {
                    start.await()
                    val a = "1,2".parse<TsSampleA>()
                    val b = "G7: 1; 2; 3".parse<TsSampleB>()
                    val c = "10 20 30".parse<TsSampleC>()
                    Triple(a, b, c)
                }.let(pool::submit)
            }
            start.countDown()
            for (f in futures) {
                val (a, b, c) = f.get(30, TimeUnit.SECONDS)
                assertEquals(TsSampleA(1, 2), a)
                assertEquals(TsSampleB(7, listOf(1, 2, 3)), b)
                assertEquals(TsSampleC(10L, 20L, 30L), c)
            }
        } finally {
            pool.shutdown()
        }
    }

    @Test
    fun `concurrent parse with re-registration stress`() {
        val pool = Executors.newFixedThreadPool(threads)
        try {
            val start = CountDownLatch(1)
            val futures = (1..threads).map {
                Callable {
                    start.await()
                    repeat(200) {
                        assertEquals(listOf(1, 2, 3), "1,2,3".parse<List<Int>>())
                        assertEquals(TsSampleA(4, 5), "4,5".parse<TsSampleA>())
                        assertEquals(TsSampleC(1L, 2L, 3L), "1 2 3".parse<TsSampleC>())
                        Parse.fmt<TsSampleC>("{x} {y} {z}")
                    }
                    true
                }.let(pool::submit)
            }
            start.countDown()
            for (f in futures) assertEquals(true, f.get(60, TimeUnit.SECONDS))
        } finally {
            pool.shutdown()
        }
    }
}
