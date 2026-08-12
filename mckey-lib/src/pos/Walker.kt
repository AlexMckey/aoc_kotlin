package pos

import common.WithPosXY

/**
 * Immutable agent state: position + facing.
 * For guard/robot-style sims — not word-search rays (`p + d * i`) or BFS ([traverse]).
 */
data class Walker(
    override val p: PosXY,
    val d: Dir,
) : WithPosXY {

    /** One cell forward along [d]. */
    val step: Walker get() = copy(p = p + d)

    val turnR: Walker get() = copy(d = d.rotR)
    val turnL: Walker get() = copy(d = d.rotL)
    val turnAround: Walker get() = copy(d = d.flip)

    /** Jump [n] cells forward (same facing). [n] >= 0. */
    fun fwd(n: Int): Walker {
        require(n >= 0) { "fwd count must be non-negative, got $n" }
        return copy(p = p + d * n)
    }

    /**
     * Successful forward steps while [pred] holds.
     * Does **not** include [this]; first candidate is [step].
     */
    fun walkWhile(pred: (Walker) -> Boolean): Sequence<Walker> =
        generateSequence(step) { it.step }.takeWhile(pred)
}
