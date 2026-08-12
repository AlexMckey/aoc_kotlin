# exts — collection / array helpers

Package is split by topic (not one fat `Collections.kt`):

| File | Contents |
|------|----------|
| `Aggregation.kt` | `groupCount`, `groupMapCount`, `rangeOf`, `sumToMap` |
| `Elements.kt` | `head`/`tail`/`pair`/`pairs`/`middle`, sliding/chunk pairs, `groupWhen` |
| `Sequences.kt` | `cycle` |
| `Arrays.kt` | `Array.transpose` |
| `Maps.kt` | invert, `toMultimap`, multimap append/add, counters |
| `Combinatorics.kt` | combinations, permutations, cartesian, powerset |
| `MD5.kt` / `Pair.kt` | other helpers |

Imports stay `import exts.*` or `import exts.combinations` — **file name ≠ package**.

## Why not one Collections.kt?

- Combinatorics alone is ~150 lines; access + group + transpose also grow.
- Split by **role** keeps navigation easy without changing package.

### Alternative layouts (if you prefer rename later)

| Layout | Pros | Cons |
|--------|------|------|
| **A. Current (by role)** | clear; small files | more files |
| B. `Collections.kt` + `Combinatorics.kt` only | fewer files | Collections grows again |
| C. package `exts.comb` | isolation | longer imports |
| D. single `Collections.kt` | simple | hard to scan |

## Combinatorics — chosen names vs alternatives

All generators are **lazy `Sequence`**. Input duplicates = distinct by index.

| Chosen API | Alternatives | Notes |
|------------|--------------|--------|
| `list.combinations(k)` | `choose(k)`, `combos(k)` | C(n,k), unordered |
| `list.combinationsWithRep(k)` | `combinationsWithReplacement`, `multichoose` | stars-and-bars style |
| `list.unorderedPairs()` | `choose2()`, `combinationPairs()` | **not** `pairs()` |
| `list.permutations()` / `permutations(k)` | `perms` | P(n) / P(n,k) |
| `a.cartesian(b)` | `product`, `cross` | A×B → `Pair` |
| `lists.cartesianProduct()` | `product()` | n-way |
| `cartesian(l1, l2, …)` | — | vararg sugar |
| `list.powerset()` | `subsets()`, `allSubsets()` | n≤20 |
| `math.binomial(n,k)` | `choose(n,k)` | count only |

### Name clashes to avoid

| Existing | Meaning |
|----------|---------|
| `iterable.pairs()` | each **row** of length 2 → `Pair` (parse helper) |
| `iterable.pair` | exactly 2 elements → `Pair` |
| `unorderedPairs()` | C(n,2) combinations |

### Examples

```kotlin
import exts.*

listOf(1, 2, 3).combinations(2).toList()
// [[1,2], [1,3], [2,3]]

listOf(1, 2, 3).unorderedPairs().toList()
// [(1,2), (1,3), (2,3)]

listOf(1, 2, 3).permutations().toList() // 6 orders
listOf(1, 2, 3).permutations(2).toList() // P(3,2)=6

listOf("a", "b").cartesian(listOf(1, 2)).toList()
// [(a,1),(a,2),(b,1),(b,2)]

listOf(listOf(1, 2), listOf(3), listOf(4, 5)).cartesianProduct().toList()

listOf(1, 2, 3).powerset().toList() // 8 subsets
listOf(1, 2).combinationsWithRep(2).toList()
// [[1,1],[1,2],[2,2]]

math.binomial(10, 3) // 120
```

## Not included

- set partitions, rank/unrank, Gray codes  
- heavy combinatorics beyond AoC n-limits  

## Maps

Immutable helpers for invert / multimap / counters. Prefer `mutableMapOf` + `getOrPut` in hot loops.

```kotlin
mapOf("a" to 1, "b" to 1, "c" to 2).invert()
// {1=[a, b], 2=[c]}

emptyMap<String, List<Int>>()
    .appendTo("a", 1)
    .appendTo("a", 2)
// {a=[1, 2]}

emptyMap<Char, Set<Int>>()
    .addTo('x', 1)
    .removeFrom('x', 1)   // key dropped if empty

emptyMap<String, Long>()
    .plusAt("a")
    .plusAt("a", 2L)      // {a=3}
```

| API | Role |
|-----|------|
| `invert()` | value → list of keys |
| `toMultimap()` | `Iterable<Pair<K,V>>` → `Map<K, List<V>>` |
| `appendTo` | `Map<K, List<V>>` append |
| `addTo` / `removeFrom` | `Map<K, Set<V>>` |
| `plusAt` | Int/Long counters |

No plain `swap` (collisions); use `invert` or build multimap.

## Elements / aggregation / sequences

```kotlin
list.groupCount()
list.head / .tail / .middle
listOf(1, 2).pair
listOf(listOf(1, 2), listOf(3, 4)).pairs()   // rows → Pair
listOf(1, 2, 3, 4).chunkedPairs()             // (1,2),(3,4) — not pairs()
listOf(1, 2, 3).slidingPairs()                // (1,2),(2,3)
listOf(1, 2, 3).zipWithPrev()                 // (null,1),(1,2),(2,3)

listOf(1, 2, 3, 10, 11).groupWhen { a, b -> b == a + 1 }
// [[1,2,3],[10,11]]

listOf(5, 2, 9).rangeOf { it }                // 2 to 9
listOf("a", "b", "a").sumToMap { it to 1L }   // {a=2, b=1}
listOf(1 to "x", 1 to "y").toMultimap()       // {1=[x,y]}

listOf(1, 2, 3).cycle().take(5).toList()      // [1,2,3,1,2]
array2d.transpose()
```

### Pair helpers — name map

| API | Meaning |
|-----|---------|
| `pair` | exactly 2 elements → one `Pair` |
| `pairs()` | each **inner** 2-seq → `Pair` (parse rows) |
| `chunkedPairs()` | flat list, non-overlapping chunks of 2 |
| `slidingPairs()` | adjacent overlapping pairs |
| `unorderedPairs()` | combinatorics C(n,2) |
