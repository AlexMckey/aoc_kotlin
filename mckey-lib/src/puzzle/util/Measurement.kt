package puzzle.util

data class Measurement(
    val timeMs: Long,
    val memoryMB: Double
)

fun measure(block: () -> Any?): Pair<Any?, Measurement> {
    val rt = Runtime.getRuntime()
    
    System.gc()
    
    val startMemory = rt.totalMemory() - rt.freeMemory()
    val startTime = System.currentTimeMillis()
    
    val result = block()
    
    val endTime = System.currentTimeMillis()
    val endMemory = rt.totalMemory() - rt.freeMemory()
    
    val timeMs = endTime - startTime
    val memoryMB = maxOf(0.0, (endMemory - startMemory) / (1024.0 * 1024.0))
    
    return result to Measurement(timeMs, memoryMB)
}
