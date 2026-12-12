# traverse — graph search for Advent of Code

Generic over node type `A` (usually `PosXY`, sometimes `Pair<PosXY, Dir>`, custom state).

Uses `common.Neighbors` / `NeighborsWithWeight`.

## Implemented

| API | File | Role |
|-----|------|------|
| `PathResult` | PathResult.kt | dist / prev / `pathTo` / `pathWithCosts` / `found` |
| `bfs` / `bfsMulti` | Bfs.kt | unweighted shortest / flood; goal `(A)` or `(A, dist)` |
| `countShortestPaths` | Bfs.kt | number of distinct shortest unweighted paths |
| `allShortestPaths` | Bfs.kt | list of all shortest paths (can explode) |
| `dijkstra` / `astar` | Dijkstra.kt | non-negative weighted; goal with optional cost |
| `dijkstraLong` | Dijkstra.kt | same search with `Long` costs (`NeighborsWithLongWeight`) |
| `components` | Components.kt | connected components |
| `dfs` | Dfs.kt | discovery order (not shortest) |
| `findAllSimplePaths` / `To` | Dfs.kt | all simple paths (optional `maxDepth`) |
| `topologicalSort` / `FromEdges` | TopoSort.kt | DAG order; `null` on cycle |

### Usage with `grid`

```kotlin
import grid.*
import traverse.*

val board = input.asBoard()
val walk = board.near { g, _, to -> g[to] != '#' }

val r = bfs(start, walk, isGoal = { it == end })
val steps = r.distanceTo(end)
val path = r.pathTo(end)
val withCost = r.pathWithCosts()

// stop by distance
bfs(start, walk) { _, d -> d >= 10 }

// flood size
val area = bfs(start, walk).dist.size

// multi-source
val fromWalls = bfsMulti(board.allPosOf('#'), walk)

// count shortest paths
val n = countShortestPaths(start, end, walk)

// weighted
val costN: NeighborsWithWeight<PosXY> = { p -> walk(p).map { it to 1 } }
val d = dijkstra(start, costN, isGoal = { it == end })

// A* with manhattan
val a = astar(start, costN, h = { it.manhattanDistance(end) }, isGoal = { it == end })

// regions
val regions = components(board.allPos) { p ->
    board.near { g, from, to -> g[to] == g[from] }(p)
}

// topo: edge A→B means A before B
topologicalSort(nodes) { successors(it) }
topologicalSortFromEdges(listOf("A" to "B", "B" to "C"))
```

## Planned (stubs)

| Stub | Intent |
|------|--------|
| `Bfs01` | 0-1 BFS (deque) |
| `BfsBidirectional` | meet-in-the-middle BFS |
| `BellmanFord` / `FloydWarshall` | other SP algorithms |
| `UnionFind` | incremental components |

## Files

```
traverse/
  PathResult.kt
  Bfs.kt
  Dijkstra.kt
  Dfs.kt
  TopoSort.kt
  Components.kt
  README.md
```
