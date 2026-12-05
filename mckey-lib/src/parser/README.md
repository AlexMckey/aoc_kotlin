# Parser packages

> **Deprecated (soft).** For new code use [`aocparse`](../aocparse/README.md) — the
> recommended structural parsing framework (type-driven `input.parse<T>()`, `@Fmt`
> templates). The `parser.*` packages stay for the archived
> `old_year2024` solutions and simple one-off helpers; no new development.

Declarative and ergonomic string parsing for Advent of Code.

| Package | Role |
|---------|------|
| `parser.core` | `Parser`, `Parsed`, `ParserError`, combinators, primitives (`P`) |
| `parser.structure` | `P.lines` / `blocks` / `splitSeq` / `matchedSeq` / `ints` |
| `parser.product` | Explicit `splitAs` / `matchedAs` / `linesAs` / `blocksAs` (variant B) |
| `parser.reflect` | Reified `P.splitAs<T>()` / `matchedAs<T>()` (layer C) |
| `parser.strings` | `String` helpers (variant A+) + bridges `parse` / `parseOrError` |

## Quick start

### A+ — short helpers

```kotlin
import parser.strings.*

input.allInts()
input.ints()                 // alias
input.intPairs()
input.asInts(" ")
input.nonEmptyLines()
input.parseMatches("""(\w+)(\d+)""".toRegex()) { m -> m.groupValues[1] to m.groupValues[2].toInt() }
input.parseBlocks({ it.asInts() }, { it.asLines() }, { it })
```

### B — declarative `Parser`

```kotlin
import parser.core.*
import parser.structure.*
import parser.product.*
import parser.strings.parse

data class Point(val x: Int, val y: Int)

val pointP = P.splitAs(",", P.int, P.int, listOf("x", "y"), ::Point)
val pointsP = P.lines(pointP)

val points = input.parse(pointsP)
// or: pointsP.parse(input).getOrThrow()
```

Errors include paths:

```text
Error at Line[2].y: 'oops' is not Int
```

### C — reflection sugar

```kotlin
import parser.core.P
import parser.reflect.splitAs
import parser.strings.parse

data class Point(val x: Int, val y: Int)

val points = input.parse(P.lines(P.splitAs<Point>(",")))
```

Supported field types for C: `Int`, `Long`, `Double`, `Float`, `String`, `Char`, `Boolean` (and nullable variants with empty token → null).

## Choosing an API

- Noisy numbers → `ints()` / `P.ints`
- One-off maps → `parser.strings`
- Composable typed schema → `parser.product` (B)
- Short data-class split with scalars only → `parser.reflect` (C)
