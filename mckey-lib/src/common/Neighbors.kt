package common

//interface Neighbors<A: WithPosXY> { fun invoke(a: A): List<A> }
typealias Neighbors<A> = (A) -> List<A>
typealias NeighborsWithWeight<A> = (A) -> List<Pair<A, Int>>

/** Weighted neighbors whose costs may exceed [Int.MAX_VALUE]. See [traverse.dijkstraLong]. */
typealias NeighborsWithLongWeight<A> = (A) -> List<Pair<A, Long>>
