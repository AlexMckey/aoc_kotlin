package pos

import kotlin.math.absoluteValue

typealias Dir = PosXY

object Dirs {
    val N = PosXY(0, -1)
    val E = PosXY(1, 0)
    val S = PosXY(0, 1)
    val W = PosXY(-1, 0)
    val NE = PosXY(1, -1)
    val SE = PosXY(1, 1)
    val NW = PosXY(-1, -1)
    val SW = PosXY(-1, 1)
    val Nop = PosXY.Zero

    val Axis: List<Dir> = listOf(N, E, S, W)
    val Diag: List<Dir> = listOf(NE, SE, SW, NW)
    val All = listOf(N, E, S, W, NE, SE, SW, NW)
}

private val arrows = listOf('^', '>', 'v', '<')
private val letters = listOf('U', 'R', 'D', 'L')
private val cardinals = listOf('N', 'E', 'S', 'W')

private val charGridDirs =
    (arrows + letters + cardinals).zip(Dirs.Axis + Dirs.Axis + Dirs.Axis).associate { it }
private val gridDirArrowChars = Dirs.Axis.zip(arrows).toMap()
private val gridDirLetterChars = Dirs.Axis.zip(letters).toMap()
private val gridDirCardinalChars = Dirs.Axis.zip(cardinals).toMap()
private val dirStrs =
    Dirs.All.zip(listOf("N", "E", "S", "W", "NE", "SE", "SW", "NW")).toMap()

/** Compass order: Nop=0, then N, NE, E, SE, S, SW, W, NW. */
private val dirOrderIndex: Map<Dir, Int> = buildMap {
    put(Dirs.Nop, 0)
    listOf(Dirs.N, Dirs.NE, Dirs.E, Dirs.SE, Dirs.S, Dirs.SW, Dirs.W, Dirs.NW)
        .forEachIndexed { i, d -> put(d, i + 1) }
}

object GridDir {
    val L = Dirs.W
    val R = Dirs.E
    val U = Dirs.N
    val D = Dirs.S
    fun of(ch: Char): Dir = charGridDirs.getValue(ch)
}

fun Dir.toArrowChar(): Char = gridDirArrowChars.getValue(this)
fun Dir.toLetterChar(): Char = gridDirLetterChars.getValue(this)
fun Dir.toCardinalChar(): Char = gridDirCardinalChars.getValue(this)
fun Dir.toStr(): String = dirStrs.getValue(this)

val Dir.rotL45: PosXY get() = (this + rotL).sign
val Dir.rotR45: PosXY get() = (this + rotR).sign

fun Dir.simplify(): List<Dir> =
    if (x.absoluteValue == 1 && y.absoluteValue == 1)
        listOf(this.copy(x = 0), this.copy(y = 0))
    else listOf(this)

fun PosXY.toDir(d: Dir, cnt: Int = 1): PosXY = this + d * cnt

fun PosXY.goToDir(d: Dir): Sequence<PosXY> =
    generateSequence(this) { it + d }

val Dir.opposite: Dir get() = flip
val Dir.isAxis: Boolean get() = x.absoluteValue + y.absoluteValue == 1
val Dir.isDiag: Boolean get() = x.absoluteValue == 1 && y.absoluteValue == 1
val Dir.isStand: Boolean get() = this == Dirs.Nop

fun PosXY.directionTo(to: PosXY): Dir = (to - this).sign

val Dir.gridToMath: Dir get() = PosXY(x, -y)
val Dir.mathToGrid: Dir get() = gridToMath

/** Index in compass order (Nop + 8 unit dirs). Errors for non-unit vectors. */
val Dir.orderIndex: Int
    get() = dirOrderIndex[this]
        ?: error("orderIndex only defined for unit dirs / Nop, got $this")
