package aocparse

import kotlin.reflect.KClass
import kotlin.reflect.KParameter
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.primaryConstructor

/**
 * Sealed class / interface derivation: try each subclass from the same mark
 * with a full rewind (a product case may consume a shared prefix and fail).
 */
internal object SumParse {

    fun tryOf(cls: KClass<*>): Parse<Any>? {
        if (!cls.isSealed) return null
        val children = orderedSubclasses(cls)
        if (children.isEmpty()) return null
        val parsers = children.map { childParse(cls, it) }
        val expected = children.joinToString(" | ") { it.simpleName ?: "?" }
        return EnumParse.rewindChoice(parsers, expected)
    }

    /**
     * Declaration order. [KClass.sealedSubclasses] is sorted by name, and
     * `Class.declaredClasses` follows the InnerClasses attribute — neither is source
     * order. A shorter case would then be tried first and accept a shared prefix
     * (`acc = {op}` before `acc = {op} if …`). The line-number table is source order.
     */
    private fun orderedSubclasses(cls: KClass<*>): List<KClass<*>> {
        val sealed = cls.sealedSubclasses
        if (sealed.size < 2) return sealed
        return sealed.sortedBy { sourceLine(it.java) }
    }

    private fun sourceLine(javaClass: Class<*>): Int {
        val path = javaClass.name.replace('.', '/') + ".class"
        val bytes = javaClass.classLoader?.getResourceAsStream(path)?.use { it.readBytes() }
            ?: return Int.MAX_VALUE
        return minLineNumber(bytes) ?: Int.MAX_VALUE
    }

    /** Smallest line number in the class file, or null when the file has no line table. */
    private fun minLineNumber(bytes: ByteArray): Int? {
        if (bytes.size < 10) return null
        var i = 8
        val cpCount = bytes.u2(i)
        i += 2
        val utf8 = arrayOfNulls<String>(cpCount)
        var cp = 1
        while (cp < cpCount) {
            if (i >= bytes.size) return null
            when (val tag = bytes[i].toInt() and 0xFF) {
                1 -> {
                    val len = bytes.u2(i + 1)
                    val start = i + 3
                    utf8[cp] = String(bytes, start, len, Charsets.UTF_8)
                    i = start + len
                }
                7, 8, 16, 19, 20 -> i += 3
                15 -> i += 4
                3, 4, 9, 10, 11, 12, 17, 18 -> i += 5
                5, 6 -> {
                    i += 9
                    cp++
                }
                else -> return null
            }
            cp++
        }
        if (i + 6 > bytes.size) return null
        i += 6
        val ifaceCount = bytes.u2(i)
        i += 2 + ifaceCount * 2
        val fieldCount = bytes.u2(i)
        i += 2
        repeat(fieldCount) { i = skipMember(bytes, i) ?: return null }
        val methodCount = bytes.u2(i)
        i += 2
        var min = Int.MAX_VALUE
        repeat(methodCount) {
            if (i + 8 > bytes.size) return null
            i += 6
            val attrCount = bytes.u2(i)
            i += 2
            repeat(attrCount) {
                val name = utf8.getOrNull(bytes.u2(i))
                val len = bytes.u4(i + 2)
                val body = i + 6
                if (len < 0 || body + len > bytes.size) return null
                if (name == "Code") min = minOf(min, minLineInCode(bytes, utf8, body, body + len))
                i = body + len
            }
        }
        return min.takeIf { it != Int.MAX_VALUE }
    }

    private fun minLineInCode(bytes: ByteArray, utf8: Array<String?>, start: Int, end: Int): Int {
        if (start + 8 > end) return Int.MAX_VALUE
        var i = start + 4
        val codeLen = bytes.u4(i)
        i += 4 + codeLen
        if (codeLen < 0 || i + 2 > end) return Int.MAX_VALUE
        val exc = bytes.u2(i)
        i += 2 + exc * 8
        if (i + 2 > end) return Int.MAX_VALUE
        val attrCount = bytes.u2(i)
        i += 2
        var min = Int.MAX_VALUE
        repeat(attrCount) {
            if (i + 6 > end) return min
            val name = utf8.getOrNull(bytes.u2(i))
            val len = bytes.u4(i + 2)
            val body = i + 6
            if (name == "LineNumberTable" && len >= 2 && body + len <= end) {
                val rows = bytes.u2(body)
                var p = body + 2
                repeat(rows) {
                    if (p + 4 <= body + len) min = minOf(min, bytes.u2(p + 2))
                    p += 4
                }
            }
            if (len < 0) return min
            i = body + len
        }
        return min
    }

    private fun skipMember(bytes: ByteArray, from: Int): Int? {
        if (from + 8 > bytes.size) return null
        var i = from + 6
        val attrCount = bytes.u2(i)
        i += 2
        repeat(attrCount) {
            if (i + 6 > bytes.size) return null
            val len = bytes.u4(i + 2)
            if (len < 0) return null
            i += 6 + len
        }
        return i
    }

    private fun ByteArray.u2(at: Int): Int =
        ((this[at].toInt() and 0xFF) shl 8) or (this[at + 1].toInt() and 0xFF)

    private fun ByteArray.u4(at: Int): Int =
        ((this[at].toInt() and 0xFF) shl 24) or
            ((this[at + 1].toInt() and 0xFF) shl 16) or
            ((this[at + 2].toInt() and 0xFF) shl 8) or
            (this[at + 3].toInt() and 0xFF)

    private fun childParse(root: KClass<*>, child: KClass<*>): Parse<Any> {
        val instance = child.objectInstance
        val ctor = child.primaryConstructor
        val params = ctor?.parameters?.filter { it.kind == KParameter.Kind.VALUE }.orEmpty()
        val fmtAnn = child.findAnnotation<Fmt>()
        val template = fmtAnn?.template
        val margin = fmtAnn?.margin ?: false
        val label = child.simpleName ?: child.toString()

        if (instance != null && (ctor == null || params.isEmpty())) {
            return if (template != null) {
                EnumParse.singletonFmtParse(label, template, instance, margin)
            } else {
                Parse.from { c ->
                    val mark = c.absolutePos
                    when (val w = c.takeWordHere()) {
                        is Parsed.Err -> w
                        is Parsed.Ok ->
                            if (w.value.equals(label, ignoreCase = true)) Parsed.ok(instance)
                            else {
                                c.restore(mark)
                                Parsed.err(c.error("expected $label"))
                            }
                    }
                }
            }
        }

        if (ctor != null && params.isNotEmpty()) {
            val fmt = template
                ?: error(
                    "Cannot derive Parse for sealed case '$label': ${child.qualifiedName}. Add @Fmt."
                )
            @Suppress("UNCHECKED_CAST")
            return FmtDerive.build(child as KClass<Any>, fmt, margin)
        }

        error(
            "Cannot derive Parse for sealed case '$label' of ${root.simpleName}. " +
                "Use a data class with @Fmt or a data object."
        )
    }
}
