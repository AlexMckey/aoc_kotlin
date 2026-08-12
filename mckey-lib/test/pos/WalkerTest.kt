package pos

import kotlin.test.*
import org.junit.jupiter.api.Test

class WalkerTest {

    @Test
    fun `step moves forward`() {
        val w = Walker(PosXY(1, 1), Dirs.E)
        assertEquals(Walker(PosXY(2, 1), Dirs.E), w.step)
    }

    @Test
    fun `turns keep position`() {
        val w = Walker(PosXY(0, 0), Dirs.N)
        assertEquals(Dirs.E, w.turnR.d)
        assertEquals(Dirs.W, w.turnL.d)
        assertEquals(Dirs.S, w.turnAround.d)
        assertEquals(PosXY(0, 0), w.turnR.p)
    }

    @Test
    fun `fwd jumps without changing facing`() {
        val w = Walker(PosXY(0, 0), Dirs.S)
        assertEquals(Walker(PosXY(0, 3), Dirs.S), w.fwd(3))
        assertEquals(w, w.fwd(0))
    }

    @Test
    fun `walkWhile excludes start and stops before fail`() {
        val start = Walker(PosXY(0, 0), Dirs.E)
        val box = Box(PosXY(0, 0), PosXY(2, 0))
        val path = start.walkWhile { it.p.inArea(box) }.toList()
        assertEquals(
            listOf(
                Walker(PosXY(1, 0), Dirs.E),
                Walker(PosXY(2, 0), Dirs.E),
            ),
            path
        )
    }

    @Test
    fun `equals uses both p and d for loop detection`() {
        val a = Walker(PosXY(1, 1), Dirs.N)
        val b = Walker(PosXY(1, 1), Dirs.E)
        assertNotEquals(a, b)
        assertEquals(a, Walker(PosXY(1, 1), Dirs.N))
    }
}
