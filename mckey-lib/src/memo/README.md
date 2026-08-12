# memo — function memoization

Single-threaded `HashMap` cache for pure / recursive DP (typical AoC).

## API

| API | Role |
|-----|------|
| `memoize { recur, key -> … }` | recursive memoized `(K) -> V` |
| `memoize { key -> … }` | non-recursive wrap |
| `Memo { recur, key -> … }` | same as recursive + `size` / `clear` / `containsKey` |

No LRU / stats / concurrent maps (add later if needed).

## Examples

```kotlin
import memo.*

// Fibonacci
val fib = memoize<Int, Long> { fib, n ->
    if (n <= 1) n.toLong() else fib(n - 1) + fib(n - 2)
}
fib(40)

// Multi-arg: pack into a key type
data class S(val i: Int, val left: Int)
val dp = memoize<S, Long> { dp, s ->
    // ...
    dp(S(s.i + 1, s.left - 1))
}

// Inspectable cache
val ways = Memo<PosXY, Long> { ways, p ->
    if (p == end) 1L else neighbors(p).sumOf { ways(it) }
}
ways(start)
ways.size
ways.clear()

// Non-recursive
val costly = memoize<String, Int> { it.length }
```

## Keys

`K` must implement proper `equals` / `hashCode` (`data class`, `PosXY`, `Pair`, …).  
Avoid mutable arrays as keys.

## Files

```
memo/
  Memoize.kt
  README.md
```
