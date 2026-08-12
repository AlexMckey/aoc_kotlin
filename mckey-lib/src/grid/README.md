# Grid — 2D maps for Advent of Code

Package `grid` over `pos.PosXY` / `Box` / `Dirs`.

## Types

| Type | Storage | When to use |
|------|---------|-------------|
| `Board` | `Array<CharArray>` | Char maps (majority of days), immutable |
| `MutableBoard` | `Array<CharArray>` | In-place char updates (hot loops); **not** a `Grid` |
| `ArrayGrid<A>` | `Array<Array<A>>` | Dense typed cells |
| `MapGrid<A>` | `Map<PosXY, A>` + `Box` | Sparse / infinite / growing maps |

`Board` / `ArrayGrid` / `MapGrid` implement sealed `Grid<A>` (immutable update API).
`MutableBoard` is a thin separate type: `board.toMutable()`, `mut.toBoard()`, `input.asMutableBoard()`.

## Parse

```kotlin
import grid.*

val board = input.asBoard()                 // Board
val ints  = ArrayGrid.of(input) { it.digitToInt() }
val sparse = input.asMapGrid()              // skip '.' by default
val walls = MapGrid.ofChars(input, skip = setOf('.', ' '))
val fromBoard = board.toMapGrid(skip = setOf('.'))
```

## Access

```kotlin
board[PosXY(1, 2)]           // operator get → Char?
PosXY(1, 2) in board         // operator contains → bounds (Board) / key (MapGrid)
board.set(p, '#')            // returns new Grid (immutable)
mapGrid.withDefault('.')     // get returns '.' for missing keys; contains still false
```

**Contains semantics**

- **Dense** (`Board` / `ArrayGrid`): position inside `0..width-1 × 0..height-1`
- **MapGrid**: key present in the map (empty cell ≠ in-box)

## Neighbors

```kotlin
val n4 = board.near()                              // Neighbors<PosXY>, Dirs.Axis
val open = board.near { g, _, to -> g[to] != '#' } // passable filter
val n8 = board.neighbors(start, Dirs.All)

// pathfinding package (later) takes Neighbors<PosXY>:
// bfs(start, open)
```

Clips with `containsPos` and can read cell values. Prefer this over raw `Dirs.Axis.map { p + it }` when on a map.

## MapGrid bounds

- Stored `gridBox: Box` — origin may be negative
- `set` / `rawSet` expand the box in **any** direction
- Factories: `of(w, h, …)`, `of(box, …)`, `of(entries…)` (auto bbox), `empty(w, h)`

```kotlin
var g = MapGrid.empty<Char>()
g = g.set(PosXY(-3, 2), '#') as MapGrid
// gridBox.lb = (-3, 2)
```

## Find cells

```kotlin
board.posOf('S')
board.posOf { it == 'E' }
board.allPosOf('#')
board.allPosOf { it.isDigit() }
board.countOf { it == 'O' }
```

(`findall` is not separate — use `posOf` / `allPosOf`.)

## Design notes

| Topic | Choice |
|-------|--------|
| Immutable `set` | Copy-on-write: Map clones map; Array/Board copy one row + outer array |
| MutableBoard | Thin type (`grid/MutableBoard.kt`): `mut[p] = '#'`, `near`, convert via `toBoard`/`toMutable` |
| Flat 1D storage | Not used for immutable grids: row COW is cheaper than copying `w*h` cells |
| `cellDefault` | Mainly `MapGrid` (infinite “empty” cells); dense use `getOrElse` |
| Skip on parse | Only helps sparse (`MapGrid.ofChars` / `toMapGrid`) |
| Pathfinding | Separate package; consume `near()` / `Neighbors` |

## Files

```
grid/
  Grid.kt       # sealed interface + near / operators / mkString
  Board.kt      # char dense + toMapGrid
  ArrayGrid.kt  # generic dense
  MapGrid.kt    # sparse + Box + default + ofChars
```
