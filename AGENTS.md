# AGENTS.md

Advent of Code solutions in Kotlin. Shared framework and helpers live in `mckey-lib`; puzzle days live under `src/year{YYYY}/`.

## Build & Run

Uses **Kotlin CLI** (JetBrains toolchain, formerly Amper) — **not Gradle**.

```
kotlin.bat run          # run root main (src/Main.kt)
kotlin.bat test         # JUnit Jupiter tests in mckey-lib
kotlin.bat build        # compile
```

On Linux/macOS use `./kotlin` instead of `kotlin.bat`.

To run a single day or a full year, execute that file’s `main` from the IDE, or point the run config at the day/year entrypoint (e.g. `year2024.day01.Day01Kt`, `year2024.Year2024Kt`).

## Stack

- **Kotlin 2.4.0**, JVM, **Java 21**
- **kotlinx-coroutines** 1.11.0
- **JUnit Jupiter** 5.14.0 (library tests only)
- Modules: root app (`module.yaml`, `jvm/app`) → depends on `mckey-lib` (`jvm/lib`)

## Project Layout

```
module.yaml / project.yaml   # Kotlin CLI modules
kotlin / kotlin.bat          # CLI wrappers
mckey-lib/                   # shared lib: puzzle framework + utilities
src/
  Main.kt                    # default app entry (placeholder)
  Examples/                  # parser usage examples
  year{YYYY}/
    Year{YYYY}.kt            # year runner + DayOf{YYYY} alias
    day{NN}/Day{NN}.kt       # primary solution
    day{NN}_alt/Day{NN}.kt   # alternative solution (alt param)
```

## Adding a New Day

1. Create `src/year{YYYY}/day{NN}/Day{NN}.kt`
2. Package: `year{YYYY}.day{NN}`
3. `object DayNN : DayOf{YYYY}(NN, "Title")` (or `Day(year, day, title)`)
4. Override `expected`, `tests`, `part1` / `part2`; `parse` only if not `raw.parse<I>()`
5. Standalone: `fun main() = DayRunner.runAndPrint(DayNN)` (or `{ DayRunner.runAndPrint(DayNN) }`)
6. Register in `Year{YYYY}.kt` → `allDays` list

### Day template

```kotlin
package year2024.dayNN

import puzzle.core.*
import puzzle.runner.DayRunner
import year2024.DayOf2024

object DayNN : DayOf2024<String>(NN, "Title") {

    override val expected = ExpectedResult(part1 = null, part2 = null)

    override val tests = listOf(
        Test(
            "Sample",
            """
            sample input
            """.trimIndent(),
            expectedPart1 = 0,
            expectedPart2 = 0
        )
    )

    override fun parse(raw: String) = raw   // only if I is not parse<I>()
    override fun part1(input: String): Any? = TODO()
    override fun part2(input: String): Any? = TODO()
}

fun main() { DayRunner.runAndPrint(DayNN) }
```

### Alternative solutions

- Path: `src/year{YYYY}/day{NN}_alt/`
- Pass `alt = "alt"` (or another label) to `DayOf{YYYY}` / `Day`
- Object name often `DayNNalt`; register both primary and alt in `allDays`

### Year entrypoint

```kotlin
abstract class DayOf2024<I>(day: Int, title: String = "", alt: String? = null) :
    Day<I>(2024, day, title, alt)

private val allDays = listOf<Day<*>>(Day01, Day02, /* ... */)

fun main() = runBlocking {
    YearRunner.run(2024, allDays)
}
```

## Framework API (`mckey-lib` / `puzzle`)

| Type | Role |
|------|------|
| `puzzle.core.Day<I>` | Base: `year`, `day`, `title`, `alt?`; default `parse` = `raw.parse<I>()`; `part1` / `part2` on `I` |
| `ExpectedResult(part1, part2)` | Known answers for real input |
| `Test(name, input, expectedPart1, expectedPart2)` | Sample cases — **two separate expected args**, not a `Pair` |
| `DayRunner.runAndPrint(day)` | Load input, run tests + real parts, print colored report |
| `DayRunner.runTestOnly(day)` | Run sample tests only (no real input), print report |
| `YearRunner.run(year, days)` | Run all registered days (concurrent), summary table |
| `FileLoader` / `AoCConfig` | Input paths (see below) |

Default part timeout: **30s**. Statuses: `[V]` verified, `[X]` failed, `[?]` unsolved (`null`), `[!]` error/timeout.

Return `null` from a part when not yet solved.

## Input Files

Loaded by `FileLoader` from:

| OS | Root |
|----|------|
| Windows | `d:/YandexDisk/Devs/AoC/AoCInput/{year}/day{NN}.txt` |
| Linux | `~/Devs/AoC/AoCInput/{year}/day{NN}.txt` |

Day number is zero-padded (`day01.txt`, …). File contents are trimmed on load. Override with `FileLoader(customRoot)` if needed.

## Library Map (`mckey-lib/src`)

Use these packages in day solutions instead of reimplementing common AoC helpers.

### `aocparse` — input parsing (recommended)

The recommended structural parsing framework. Type-driven `input.parse<T>()`
and `@Fmt` templates. See `mckey-lib/src/aocparse/README.md`
and `src/Examples/AocParseExamples.kt`.

```kotlin
import aocparse.*

input.parse<List<Int>>()                 // Layer 1: type-driven + separator ladder
input.parse<Day05Input>()                // via @Fmt on a data class

@Fmt("{before}|{after}")
data class Rule(val before: Int, val after: Int)

@Fmt("{rules:line}\n\n{prints:line}")
data class Day05Input(val rules: Set<Rule>, val prints: List<List<Int>>)

Parse.ints.parse(noisyText).getOrThrow()  // extract all ints
```

There is no `Parse<String>` (use `Word` / `Line` / `Rest`, or override `Day.parse`).
There is no `Parse<Unit>` in `of<>` (`~` is `Parse.softWs`). `Boolean` is `true`/`false` only (use `Bits` for `1`/`0`/`#`/`.`).
Collection fields in mixed `@Fmt` need an explicit `:spec` (`:hws`, `:line`, `:blocks`, `:glued`, `:comma`, or a literal).

### `parser.*` — input parsing (deprecated)

Soft-deprecated in favour of `aocparse`. Kept for the archived `old_year2024`
solutions and simple one-off helpers; no new development.

| Package | Role |
|---------|------|
| `parser.strings` | A+ helpers: `allInts`/`ints`, `intPairs`, `asLines`, `parseMatches`, … |
| `parser.core` | `Parser`, `Parsed`, `ParserError`, primitives `P` |
| `parser.structure` | `P.lines` / `blocks` / `splitSeq` / `matchedSeq` / `ints` |
| `parser.product` | Explicit `P.splitAs` / `matchedAs` / `linesAs` (variant B) |
| `parser.reflect` | Reified `P.splitAs<T>()` (layer C) |

```kotlin
import parser.strings.*
import parser.core.*
import parser.structure.*
import parser.product.*

input.ints()
val pointP = P.splitAs(",", P.int, P.int, listOf("x", "y"), ::Point)
input.parse(P.lines(pointP))
```

See `mckey-lib/src/parser/README.md` and `src/Examples/ParserExamples.kt`.

### `exts`

- Split by file: `Aggregation`, `Elements`, `Sequences`, `Arrays`, `Maps`, `Combinatorics` (same package `exts`)
- `groupCount` / `rangeOf` / `sumToMap` / `head`/`pair`/`pairs` / `slidingPairs`/`chunkedPairs`/`zipWithPrev` / `groupWhen` / `cycle` / `transpose`
- Maps: `invert`, `toMultimap`, `appendTo`, `addTo`/`removeFrom`, `plusAt`
- Combinatorics: `combinations`, `combinationsWithRep`, `unorderedPairs`, `permutations`, `cartesian` / `cartesianProduct`, `powerset`
- `Pair.swap()`, MD5; details: `mckey-lib/src/exts/README.md`

### `pos`

- `PosXY(x, y)` — core 2D point/vector: arithmetic, rot, manhattan, cross/dot, wrap
- `Dir` = `PosXY`; `Dirs` / `GridDir`; `orderIndex` via map (unit dirs only)
- `Walker(p, d)` — thin agent: `step`, `turnR/L/Around`, `fwd`, `walkWhile`
- `Box` — bounding box; `Geometry` — lattice, shoelace, Pick’s
- Neighbors on maps → `grid.near` (not methods on `PosXY`)
- No natural `Comparable` — use `compareBy` when sorting
- Future (see `pos/README.md` / `Geometry.kt`): packed Long keys, angle, PosXYZ

### `grid`

- Dense `Board` (flat `CharArray`) / `ArrayGrid<A>` (flat `Array<A>`); sparse `MapGrid` (over `PosXY` + `Box`). No shared `Grid` interface.
- `MutableBoard` — thin in-place char grid (flat `CharArray`): `toMutable()` / `toBoard()` / `asMutableBoard()`
- Parse: `input.asBoard()`, `input.asMapGrid(skip)`, `ArrayGrid.of(text, parse)`, `board.toMapGrid(skip)`
- Access: `grid[p]`, `p in grid`, immutable `set`; `MapGrid.withDefault` / free growth via `Box`
- Neighbors: `near(dirs) { g, from, to -> … }` → `Neighbors<PosXY>`; `neighbors(p)`
- Find: `posOf` / `allPosOf` / `countOf` (no separate `findall`)
- Details: `mckey-lib/src/grid/README.md`

### `match`

- `MatchResult.int(name)` / `.long(name)` / `.string(name)` — named regex groups

### `math`

- `gcd` / `lcm`, `binomial`, `wrap`, `ceilDiv`, `absDiff`, `digitCount`, `approxEq`, `repeatApply`, `pow` / `pow2`
- Modular: `extendedGcd`, `modInverse`, `chineseRemainder`
- `binSearchFirst` / `binSearchLast` (monotonic predicate); `binSearchMin` / `Max`
- Details: `mckey-lib/src/math/README.md`

### `memo`

- `memoize { recur, key -> … }` / `memoize { key -> … }`; class `Memo` with `size`/`clear`
- Details: `mckey-lib/src/memo/README.md`

### `cycle`

- Sequence cycle: `detectCycle`; functional: `floyd` / `brent`; huge targets: `cycledEquivalentIterations` / `Value`
- Details: `mckey-lib/src/cycle/README.md`

### `intervals`

- `Interval` — inclusive `[start, end]` on `Long`; empty = `start > end`
- `Intervals` — normalized set: merge/add/remove/union/intersect/minus, `complement`, `gaps`, `shift`
- Details: `mckey-lib/src/intervals/README.md`

### `traverse`

- Graph search: `bfs` / `bfsMulti`, `dijkstra`, `astar`, `components`, `PathResult`
- Also: `countShortestPaths`, `allShortestPaths`, `dfs`, `findAllSimplePaths`, `topologicalSort`
- Generic over node type `A` (works with `PosXY` + `grid.near`)
- Stubs: `Bfs01`, `UnionFind`, `BellmanFord`, …
- Details: `mckey-lib/src/traverse/README.md`

### `common` / `console`

- `Neighbors`, `NeighborsWithWeight`, `WithPosXY`, colored console output

## Conventions

- Prefer `aocparse` for structural input parsing; use `exts` helpers over ad-hoc split/regex when they fit.
- Keep parse logic in private helpers (`parseInput`, nested data classes) when non-trivial.
- Put sample inputs in `tests` with official sample answers; set `expected` after solving real input.
- One primary object per day file; optional `_alt` package for second approaches.
- Do not add Gradle; stay on Kotlin CLI (`module.yaml`).
- Library tests live under `mckey-lib/test/` (JUnit); day “tests” are the framework `Test` list, not JUnit.

## Notes

- Root `src/Main.kt` is still the default IDE template hello-world; real work is year/day mains.
- Deeper docs: `mckey-lib/src/puzzle/README.md`, `mckey-lib/src/grid/README.md`, `mckey-lib/src/aocparse/README.md`, `mckey-lib/src/parser/README.md` (prefer sources if docs lag).
