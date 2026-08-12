# cycle — sequence / functional cycle detection

Port of useful parts of Scala `mckey_lib.search.CycleOps` for AoC
(rock falls, dances, blinks, “after 10¹² steps”).

## API

| Function | Role |
|----------|------|
| `detectCycle(iterator/sequence, numReps, startPredicate)` | general stream cycle → `CycleInfo?` |
| `floyd(start, f)` | tortoise/hare on `A => A` → `(mu, lambda)` |
| `brent(start, f)` | usually fewer `f` evals than Floyd |
| `cycledEquivalentIterations(mu, λ, target)` | map huge step into one cycle window |
| `cycledEquivalentValue(...)` | when score grows by a constant per period |

`CycleInfo(mu, lambda)` — cycle starts at index `mu`, period `lambda`.

## `detectCycle`

- Walks a stream, remembering prior occurrences of each value.
- Accepts a candidate when `numReps` full periods match from that start.
- `numReps = 0`: first repeated element (with predicate) is enough.
- `startPredicate`: cycle must start on a matching element (e.g. only when rock lands).

```kotlin
import cycle.*

val stream = generateSequence(0) { (it + 1) % 3 } // 0,1,2,0,1,2,...
detectCycle(stream, numReps = 2) // CycleInfo(0, 3)

detectCycle(stream, numReps = 2) { it == 1 } // CycleInfo(1, 3)
```

## Functional cycles (`f: A -> A`)

```kotlin
// 0 → 1 → 2 → 3 → 4 → 2 → 3 → 4 → …
val f: (Int) -> Int = { n -> if (n < 4) n + 1 else 2 }
floyd(0, f) // mu=2, lambda=3
brent(0, f) // same
```

Does not terminate if there is no cycle.

## Huge targets

```kotlin
val (mu, lambda) = floyd(state0, step)
// exact repeat of state:
val equiv = cycledEquivalentIterations(mu.toLong(), lambda.toLong(), 1_000_000_000_000L)
val answerState = run(equiv)

// value grows by constant each period:
cycledEquivalentValue(mu.toLong(), lambda.toLong(), target, f = { n -> valueAfter(n) })
```

## Not included

- Graph cycle detection → `traverse.topologicalSort` returns null
- LRU / concurrent caches

## Files

```
cycle/
  CycleOps.kt
  README.md
```
