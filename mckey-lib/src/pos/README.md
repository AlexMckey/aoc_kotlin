# pos — 2D points, directions, boxes

## Types

| Type | Role |
|------|------|
| `PosXY` | point / vector (`x`, `y`; grid y-down) |
| `Dir` | typealias `PosXY`; use with `Dirs` / `GridDir` |
| `Walker` | agent `(p, d)`: `step`, `turn*`, `fwd`, `walkWhile` |
| `Box` | inclusive axis-aligned bounds |
| `Geometry` | lattice lines, shoelace, Pick’s theorem |

## Core `PosXY`

```kotlin
val p = PosXY(3, 5)
p + Dirs.E
p.rotR
p.manhattanDistance(q)
p.cross(q); p.dot(q)
p wrap PosXY(w, h)   // positive modulo (torus)
```

Neighbors **on a map** → `grid.near` / `board.neighbors`, not methods on `PosXY`:

```kotlin
Dirs.Axis.map { p + it }              // no clip
board.near { g, _, t -> g[t] != '#' }
```

No natural `Comparable` — sort explicitly:

```kotlin
points.sortedWith(compareBy({ it.y }, { it.x }))  // reading order
```

## Geometry

```kotlin
Geometry.latticeLine(from, to)
Geometry.shoelace(polygon)
Geometry.picks(interior, boundary)
```

## Walker

Immutable `(position, facing)` for guard/robot sims. Not for fixed word-search rays.

```kotlin
var w = Walker(start, Dirs.N)
w = if (board[w.step.p] == '#') w.turnR else w.step
val seen = mutableSetOf<Walker>()  // loop = same p and d

w.walkWhile { it.p in board }      // steps after start, while pred
```

## Future (not implemented)

- Packed `Long` keys / `@JvmInline value class` for huge BFS sets
- `angle` helpers for radial sweeps
- `PosXYZ` when a 3D day needs it

See comments at bottom of `Geometry.kt`.
