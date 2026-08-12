package puzzle.util

import console.Ansi
import console.AnsiStyle
import console.brightBlack
import console.green
import console.red
import console.yellow
import console.white
import console.bold
import console.brightWhite
import console.styled
import puzzle.core.Status
import java.util.Locale

fun formatTime(ms: Long): String = when {
    ms < 1 -> "<1ms"
    ms < 1000 -> "${ms}ms"
    ms < 60000 -> String.format(Locale.US, "%.2fs", ms / 1000.0)
    else -> String.format(Locale.US, "%.2fm", ms / 60000.0)
}

fun formatMemory(mb: Double): String = when {
    mb < 1 -> "<1MB"
    mb < 1024 -> String.format(Locale.US, "%.2fMB", mb)
    else -> String.format(Locale.US, "%.2fGB", mb / 1024.0)
}

fun timeColor(ms: Long): AnsiStyle = when {
    ms < 100 -> { s -> s.green }
    ms < 1000 -> { s -> s.brightBlack }
    ms < 10000 -> { s -> s.yellow }
    else -> { s -> s.red }
}

fun memoryColor(mb: Double): AnsiStyle = when {
    mb < 10 -> { s -> s.green }
    mb < 100 -> { s -> s.brightBlack }
    mb < 500 -> { s -> s.yellow }
    else -> { s -> s.red }
}

fun padLeft(value: String, width: Int): String {
    val visibleLen = Ansi.visibleLength(value)
    return if (visibleLen < width) " ".repeat(width - visibleLen) + value else value
}

fun padCenterAnsi(s: String, width: Int): String {
    val vLen = Ansi.visibleLength(s)
    if (vLen >= width) return s
    val totalPad = width - vLen
    val leftPad = totalPad / 2
    val rightPad = totalPad - leftPad
    return " ".repeat(leftPad) + s + " ".repeat(rightPad)
}

fun formatTimeColored(ms: Long, timeWidth: Int = 6): String {
    val (value, unit) = when {
        ms >= 1000 -> String.format(Locale.US, "%.2f", ms / 1000.0) to "s"
        else -> ms.toString() to "ms"
    }
    val colored = value.styled(timeColor(ms)).bold
    return padLeft(colored, timeWidth - unit.length) + unit.styled(timeColor(ms)).bold
}

fun formatMemoryColored(mb: Double, memoryWidth: Int = 9): String {
    val (value, unit) = when {
        mb >= 1 -> String.format(Locale.US, "%.2f", mb) to "MB"
        else -> String.format(Locale.US, "%.0f", mb * 1024) to "KB"
    }
    val colored = value.styled(memoryColor(mb)).bold
    return padLeft(colored, memoryWidth - unit.length) + unit.styled(memoryColor(mb)).bold
}

fun formatPerformance(timeMs: Long, memoryMB: Double): String {
    val time = formatTimeColored(timeMs)
    val memory = formatMemoryColored(memoryMB)
    return "[".white + " $time " + "|".white + " $memory " + "]".white
}

fun statusMark(status: Status): String = when (status) {
    Status.VERIFIED -> "[V]".green.bold
    Status.FAILED -> "[X]".red.bold
    Status.UNSOLVED -> "[?]".brightWhite.bold
    Status.ERROR -> "[!]".red.bold
}