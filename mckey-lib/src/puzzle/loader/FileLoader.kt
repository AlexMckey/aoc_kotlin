package puzzle.loader

import java.io.File
import java.io.IOException
import java.util.Locale

object AoCConfig {
    val defaultRoot: String = when {
        System.getProperty("os.name")
            .takeWhile { it != ' ' }
            .lowercase(Locale.getDefault()) == "linux" ->
            "${System.getProperty("user.home")}/Devs/AoC"
        else -> "d:/YandexDisk/Devs/AoC"
    }
}

class FileLoader(private val root: String = AoCConfig.defaultRoot) {

    fun loadInput(year: Int, day: Int): String {
        val file = File(root, "AoCInput/$year/day${day.toString().padStart(2, '0')}.txt")
        return if (file.exists()) file.readText().trim()
        else throw IOException("Input file not found: ${file.absolutePath}")
    }
}
