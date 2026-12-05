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

    private fun orderedSubclasses(cls: KClass<*>): List<KClass<*>> {
        val sealed = cls.sealedSubclasses
        if (sealed.isEmpty()) return emptyList()
        val nested = cls.java.declaredClasses.mapNotNull { runCatching { it.kotlin }.getOrNull() }
        val nestedSubs = nested.filter { n -> sealed.any { it == n } }
        val rest = sealed.filter { s -> nestedSubs.none { it == s } }
        return nestedSubs + rest
    }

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
