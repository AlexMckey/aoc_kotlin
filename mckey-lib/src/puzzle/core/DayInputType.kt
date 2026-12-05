package puzzle.core

import kotlin.reflect.KClass
import kotlin.reflect.KType
import kotlin.reflect.KTypeParameter
import kotlin.reflect.KTypeProjection
import kotlin.reflect.full.createType

/** Resolve `I` from `object Foo : DayOf2024<I>(…)` / `Day<I>(…)`. */
internal fun dayInputType(day: Any): KType =
    day::class.supertypes.firstNotNullOfOrNull { walkDayI(it, emptyMap()) }
        ?: error("${day::class.simpleName} does not extend Day<I>")

private fun walkDayI(type: KType, subst: Map<KTypeParameter, KType>): KType? {
    val cls = type.classifier as? KClass<*> ?: return null
    val mapped = type.substitute(subst)
    if (cls == Day::class) {
        return mapped.arguments.firstOrNull()?.type
            ?: error("Day type argument is missing")
    }
    val params = cls.typeParameters
    val args = mapped.arguments.mapNotNull { it.type }
    val next = if (params.size == args.size) subst + params.zip(args).toMap() else subst
    return cls.supertypes.firstNotNullOfOrNull { walkDayI(it, next) }
}

private fun KType.substitute(subst: Map<KTypeParameter, KType>): KType {
    when (val c = classifier) {
        is KTypeParameter -> return subst[c] ?: this
        is KClass<*> -> {
            if (arguments.isEmpty()) return this
            val newArgs = arguments.map { proj ->
                KTypeProjection(proj.variance, proj.type?.substitute(subst))
            }
            return c.createType(newArgs, nullable = isMarkedNullable)
        }
        else -> return this
    }
}
