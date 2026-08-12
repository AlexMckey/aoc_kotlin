# intervals — 1D integer ranges

Inclusive closed intervals on `Long` and normalized multi-interval sets.

## Empty representation

**`start > end`** (canonical `Interval.Empty = Interval(1, 0)`).

| Approach | Pros | Cons |
|----------|------|------|
| **`lo > hi` (chosen)** | one rule; no flag; `data class` equals free; matches many FP libs | “weird” coordinates if printed raw |
| `0,0` + `isEmpty` flag | explicit | two fields can disagree; special-case everywhere |

Open/half-open bounds are **not** supported — for AoC convert to closed (`(a,b]` → `[a+1,b]`).

## Types

### `Interval`

```kotlin
val a = Interval.of(1, 5)       // [1..5], size 5
val p = Interval.point(3)
val e = Interval.Empty          // ∅

a.contains(3)
a.overlaps(Interval.of(5, 8))
a.intersect(Interval.of(4, 10)) // [4..5]
a.span(Interval.of(10, 12))     // [1..12] — bounding box, may fill gaps
a.difference(Interval.of(3, 3)) // [[1..2], [4..5]]
a.shift(10)
a.expand(1)                     // [0..6]
a.shrink(1)                     // [2..4]
a.clamp(Interval.of(0, 3))
Interval.of("1..5")
Interval.of(-3..10)
```

### `Intervals` (set)

Normalized: sorted, disjoint, **adjacent merged** (`[1,2]∪[3,4] → [1,4]`).

```kotlin
val s = Intervals.fromPairs(1L to 3L, 4L to 6L, 10L to 12L)
// {[1..6], [10..12]}

s.add(Interval.of(7, 8))
s.remove(Interval.of(2, 2))
s.union(other)
s.intersect(other)
s.minus(other)
s.complement(Interval.of(0, 20))
s.gaps()
s.span()
s.shift(100)
s.contains(5L)
s.size   // total points
s.count  // number of components
```

## AoC use

| Pattern | API |
|---------|-----|
| Coverage on a row | `Intervals.of(...).size` |
| Seed maps | `shift`, `intersect`, `minus` |
| Free cells in universe | `complement(universe)` |
| Holes between segments | `gaps()` |

## Design notes

- Pair `union` is **`span`** (bounding); set union is **`Intervals.union` / `merge`**.
- `difference` on a single interval returns 0–2 pieces (Scala-style).
- `size` / `shift` use `Math.*Exact` where overflow matters.
- Not for 2D segments — use `pos.Geometry.latticeLine` / `Box`.

## Files

```
intervals/
  Interval.kt
  Intervals.kt
  README.md
```
