package cycle

import kotlin.test.*
import org.junit.jupiter.api.Test

class CycleOpsTest {

    @Test
    fun `detectCycle finds repeating cycle`() {
        val it = iterator {
            while (true) {
                yield(1)
                yield(2)
                yield(3)
            }
        }
        assertEquals(CycleInfo(0, 3), detectCycle(it, numReps = 2))
    }

    @Test
    fun `detectCycle respects start predicate`() {
        val it = iterator {
            while (true) {
                yield(1)
                yield(2)
                yield(3)
            }
        }
        assertEquals(CycleInfo(1, 3), detectCycle(it, numReps = 2) { it == 2 })
    }

    @Test
    fun `detectCycle returns null when no cycle`() {
        assertNull(detectCycle(listOf(1, 2, 3).iterator(), numReps = 2))
    }

    @Test
    fun `detectCycle zero and one reps`() {
        assertEquals(CycleInfo(0, 2), detectCycle(listOf(1, 2, 1).iterator(), numReps = 0))
        assertEquals(CycleInfo(1, 2), detectCycle(listOf(0, 1, 2, 1, 2).iterator(), numReps = 1))
    }

    @Test
    fun `detectCycle prefers real cycle with enough reps`() {
        // With numReps=2 a short false period-1 window can match; require 3 reps
        val values = listOf(1, 1, 1, 2, 1, 2, 1, 2, 1, 2)
        assertEquals(CycleInfo(2, 2), detectCycle(values.iterator(), numReps = 3))
    }

    @Test
    fun `detectCycle rejects negative numReps`() {
        assertFailsWith<IllegalArgumentException> {
            detectCycle(listOf(1, 1).iterator(), numReps = -1)
        }
    }

    @Test
    fun `floyd and brent detect functional cycles`() {
        // 0,1,2,3,4,2,3,4,...  mu=2, lambda=3
        val f: (Int) -> Int = { n -> if (n < 4) n + 1 else 2 }
        assertEquals(CycleInfo(2, 3), floyd(0, f))
        assertEquals(CycleInfo(2, 3), brent(0, f))
    }

    @Test
    fun `cycledEquivalentIterations`() {
        assertEquals(9L, cycledEquivalentIterations(start = 5, cycle = 7, target = 100))
    }

    @Test
    fun `cycledEquivalentValue with growth`() {
        val result = cycledEquivalentValue(start = 2, cycle = 3, target = 14) { n -> n * 10 }
        assertEquals(140L, result)
    }

    @Test
    fun `cycledEquivalentValue large Long iterations`() {
        val start = Int.MAX_VALUE.toLong() + 10L
        assertEquals(
            start + 9,
            cycledEquivalentValue(start, cycle = 3, target = start + 9) { it }
        )
    }

    @Test
    fun `detectCycle on Sequence`() {
        val seq = generateSequence(0) { (it + 1) % 5 }
        assertEquals(CycleInfo(0, 5), detectCycle(seq, numReps = 2))
    }
}
