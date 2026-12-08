# math — small numeric helpers

## Contents

| API | File | Role |
|-----|------|------|
| `gcd` / `lcm` | Math.kt | integers / list lcm |
| `binomial(n,k)` | Math.kt | C(n,k) |
| `triangle` / `triangleRoot` | Math.kt | k-th triangular number and its inverse |
| `wrap` | Math.kt | positive modulo |
| `ceilDiv` | Math.kt | ceiling division (positive divisor) |
| `absDiff` / `digitCount` | Math.kt | |x−y|, decimal digits |
| `approxEq` | Math.kt | Double equality with ε |
| `repeatApply` | Math.kt | apply `f` n times |
| `pow` / `pow2` | Math.kt | integer power |
| `extendedGcd` / `modInverse` / `chineseRemainder` | Modular.kt | modular arithmetic / CRT |
| `Rational` | Rational.kt | exact fraction in lowest terms |
| `SparseGaussian.solve` | SparseGaussian.kt | sparse exact linear system; `fixed` is a uniquely determined variable |
| `binSearchFirst` / `Last` / `Min` / `Max` | BinarySearch.kt | monotonic predicate search |

## Modular / CRT

```kotlin
import math.*

val (x, y, g) = extendedGcd(30, 18)  // 30x+18y = g
3L.modInverse(11)                     // 4
chineseRemainder(2L to 3L, 3L to 5L, 2L to 7L) // 23
```

## Binary search (answer / predicate)

Inclusive range `[lo, hi]`. Mid uses `lo + (hi - lo) / 2`.

| Function | Finds | Predicate |
|----------|--------|-----------|
| `binSearchFirst` | min `x` with `pred` | `F…F T…T` |
| `binSearchLast` | max `x` with `pred` | `T…T F…F` |
| `binSearchMin` / `Max` | same | throw if none |

```kotlin
val cap = binSearchFirst(0L, total) { canShip(it) }!!
```

## Other

```kotlin
gcd(12, 18)
(-1).wrap(5)          // 4
5.ceilDiv(2)          // 3
(-5).ceilDiv(2)       // -2
10.absDiff(3)         // 7
(-100).digitCount()   // 3
1.0.approxEq(1.0 + 1e-10)
0.repeatApply(5) { it + 1 }  // 5
2.pow(10)
```

## Files

```
math/
  Math.kt
  Modular.kt
  Rational.kt
  SparseGaussian.kt
  BinarySearch.kt
  README.md
```
