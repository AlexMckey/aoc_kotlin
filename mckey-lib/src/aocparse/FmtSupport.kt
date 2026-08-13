package aocparse

import pos.Dir
import pos.Dirs

/**
 * Small helpers used by KSP-generated `@Fmt` parsers (and [FmtDerive] for `#chars` / `#dirs`).
 */
object FmtSupport {

    fun takeStripped(c: Cursor, stop: String?): Parsed<String> {
        val raw = if (stop != null) c.takeUntilLiteral(stop) else Parsed.ok(c.takeRest())
        return raw.map { it.filterNot(Char::isWhitespace) }
    }

    fun parseDirs(c: Cursor, stop: String?): Parsed<List<Dir>> =
        takeStripped(c, stop).flatMap { s ->
            val dirs = ArrayList<Dir>(s.length)
            for (ch in s) {
                val d = dirFromChar[ch]
                    ?: return@flatMap Parsed.err(c.error("expected direction, got '$ch'"))
                dirs.add(d)
            }
            Parsed.ok(dirs)
        }

    /**
     * Read a property that generated code cannot name (private `val` on the parsed type).
     * Public fields are accessed directly in generated `render`.
     */
    fun readField(a: Any, name: String): Any? {
        val getterName = "get" + name.replaceFirstChar { it.uppercaseChar() }
        val getter = a.javaClass.declaredMethods.firstOrNull { it.name == getterName && it.parameterCount == 0 }
        if (getter != null) {
            getter.isAccessible = true
            return getter.invoke(a)
        }
        val field = generateSequence(a.javaClass as Class<*>?) { it.superclass }
            .flatMap { it.declaredFields.asSequence() }
            .firstOrNull { it.name == name }
            ?: error("cannot render field '$name' of ${a::class.simpleName}")
        field.isAccessible = true
        return field.get(a)
    }

    fun dirChar(d: Dir): Char = when (d) {
        Dirs.N -> '^'
        Dirs.E -> '>'
        Dirs.S -> 'v'
        Dirs.W -> '<'
        else -> '?'
    }

    private val dirFromChar: Map<Char, Dir> = buildMap {
        "NU^".forEach { put(it, Dirs.N) }
        "SDv".forEach { put(it, Dirs.S) }
        "ER>".forEach { put(it, Dirs.E) }
        "WL<".forEach { put(it, Dirs.W) }
    }
}
