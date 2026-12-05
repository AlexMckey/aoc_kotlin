package examples

import aocparse.Fmt
import aocparse.parse
import java.util.Locale

@Fmt("{a} {b}")
data class BenchPair(val a: Int, val b: Int)

fun main() {
    val n = 100_000
    val numbers = (1..n).joinToString("\n")
    val pairs = (1..n).joinToString("\n") { "$it ${it * 2}" }

    repeat(3) {
        numbers.parse<List<Int>>()
        pairs.parse<List<BenchPair>>()
        manualParse(numbers)
    }

    bench("layer0 List<Int> x$n", n) { numbers.parse<List<Int>>() }
    bench("@Fmt List<BenchPair> x$n", n) { pairs.parse<List<BenchPair>>() }
    bench("manual baseline x$n", n) { manualParse(numbers) }
}

private fun manualParse(s: String): List<Int> = s.lineSequence().map { it.toInt() }.toList()

private inline fun bench(name: String, count: Int, rounds: Int = 5, block: () -> Any?) {
    var best = Long.MAX_VALUE
    var checksum = 0
    for (r in 1..rounds) {
        val t0 = System.nanoTime()
        val res = block()
        val dt = System.nanoTime() - t0
        checksum += System.identityHashCode(res)
        if (dt < best) best = dt
    }
    require(checksum != Int.MIN_VALUE)
    val nsPerOp = best.toDouble() / count
    println(String.format(Locale.ROOT, "%-30s %10.3f ms total, %8.1f ns/op", name, best / 1e6, nsPerOp))
}
