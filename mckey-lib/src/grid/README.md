# Grid — 2D maps for Advent of Code

Package `grid` over `pos.PosXY` / `Box` / `Dirs`.

## Types

No shared `Grid<A>` interface — each type has its own `set` / `map` return type.

| Type | Storage | When to use |
|------|---------|-------------|
| `Board` | flat `CharArray`, index `y * w + x` | Char maps (majority of days), immutable |
| `MutableBoard` | flat `CharArray` | In-place char updates (hot loops) |
| `ArrayGrid<A>` | flat `Array<A>`, index `y * w + x` | Dense typed cells |
| `MapGrid<A>` | `Map<PosXY, A>` + `Box` | Sparse / infinite / growing maps |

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
board[1, 2]                  // same
PosXY(1, 2) in board         // operator contains → bounds (Board) / key (MapGrid)
board.set(p, '#')            // returns Board (immutable copy)
mapGrid.withDefault('.')     // get returns '.' for missing keys; contains still false
```

**Contains semantics**

- **Dense** (`Board` / `ArrayGrid`): position inside `0..width-1 × 0..height-1`
- **MapGrid**: key present in the map (empty cell ≠ in-box)

**`set`**

- Immutable types: ordinary method, returns `Self`. Out of bounds: `Board` / `ArrayGrid` ignore; `MapGrid` inserts and expands `gridBox`.
- `operator set` only on `MutableBoard` (`mut[p] = '#'`).

## Neighbors

```kotlin
val n4 = board.near()                              // Neighbors<PosXY>, Dirs.Axis
val open = board.near { g, _, to -> g[to] != '#' } // passable filter
val n8 = board.neighbors(start, Dirs.All)

// pathfinding package takes Neighbors<PosXY>:
// bfs(start, open)
```

Clips with `containsPos` and can read cell values. Prefer this over raw `Dirs.Axis.map { p + it }` when on a map.

## MapGrid bounds

- Stored `gridBox: Box` — origin may be negative
- `set` / `rawSet` expand the box in **any** direction
- Factories: `of(w, h, …)`, `of(box, …)`, `of(entries…)` (auto bbox), `empty(w, h)`

```kotlin
var g = MapGrid.empty<Char>()
g = g.set(PosXY(-3, 2), '#')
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
| Immutable `set` | Copy-on-write of the flat buffer (`copyOf`) |
| MutableBoard | Thin type: `mut[p] = '#'`, `near`, convert via `toBoard`/`toMutable` |
| Flat 1D storage | `Board` / `ArrayGrid` / `MutableBoard`: one allocation, index `y * w + x` |
| `cellDefault` | Mainly `MapGrid` (infinite “empty” cells); dense use `getOrElse` |
| Skip on parse | Only helps sparse (`MapGrid.ofChars` / `toMapGrid`) |
| Pathfinding | Separate package; consume `near()` / `Neighbors` |

## Files

```
grid/
  Dense.kt        # flat index / render helpers
  Board.kt        # char dense + toMapGrid
  ArrayGrid.kt    # generic dense
  MapGrid.kt      # sparse + Box + default + ofChars
  MutableBoard.kt
```
