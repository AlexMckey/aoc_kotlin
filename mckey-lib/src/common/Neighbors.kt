package common

//interface Neighbors<A: WithPosXY> { fun invoke(a: A): List<A> }
typealias Neighbors<A> = (A) -> List<A>
typealias NeighborsWithWeight<A> = (A) -> List<Pair<A,Int>>
