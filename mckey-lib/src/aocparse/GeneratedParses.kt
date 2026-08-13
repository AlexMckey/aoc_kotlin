package aocparse

import kotlin.reflect.KClass

/**
 * Looks up a KSP-generated `Parse` for an `@Fmt` class.
 *
 * Generated object name: `<JvmName with $ → _>_FmtParse` in the same package
 * (e.g. `year2024.day05.Day05Input_FmtParse`).
 */
internal object GeneratedParses {

    private val cache = HashMap<Class<*>, Parse<*>?>()

    fun lookup(cls: KClass<*>): Parse<*>? {
        val j = cls.java
        if (cache.containsKey(j)) return cache[j]
        val found = load(j)
        cache[j] = found
        return found
    }

    private fun load(j: Class<*>): Parse<*>? {
        val name = j.name.replace('$', '_') + "_FmtParse"
        return try {
            val loader = j.classLoader
            val c = if (loader != null) Class.forName(name, true, loader) else Class.forName(name)
            c.getField("INSTANCE").get(null) as? Parse<*>
        } catch (_: ClassNotFoundException) {
            null
        } catch (_: NoSuchFieldException) {
            null
        } catch (_: Exception) {
            null
        }
    }
}
