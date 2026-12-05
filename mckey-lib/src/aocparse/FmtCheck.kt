package aocparse

import java.math.BigInteger
import kotlin.reflect.KClass
import kotlin.reflect.KType

/**
 * Field-name and collection-spec checks for `@Fmt` / [Parse.fmt], used by [FmtDerive].
 */
object FmtCheck {

    fun validateFieldNames(items: List<TItem>, known: Set<String>, typeName: String) {
        val used = items.mapNotNull { (it as? TItem.Field)?.name }
        val unknown = used.filter { it !in known }.distinct()
        if (unknown.isNotEmpty()) {
            error(
                "@Fmt for $typeName references unknown field(s): ${unknown.joinToString(", ")}. " +
                    "Available: ${known.sorted().joinToString(", ")}"
            )
        }
        val missing = known - used.toSet()
        if (missing.isNotEmpty()) {
            error(
                "@Fmt for $typeName must bind all fields; missing: ${missing.sorted().joinToString(", ")}"
            )
        }
        val dup = used.groupingBy { it }.eachCount().filter { it.value > 1 }.keys
        if (dup.isNotEmpty()) {
            error("@Fmt for $typeName binds field(s) more than once: ${dup.joinToString(", ")}")
        }
    }

    /** Layer-1 separator ladder is not used inside a mixed @Fmt template. */
    fun validateCollectionSpecs(
        items: List<TItem>,
        nameToType: Map<String, KType>,
        typeName: String,
    ) {
        val solo = isSoloCollectionTemplate(items, nameToType)
        for (item in items) {
            if (item is TItem.Field && item.spec == null &&
                isCollectionType(nameToType.getValue(item.name)) && !solo
            ) {
                error(
                    "@Fmt for $typeName: collection field '${item.name}' needs an explicit :spec " +
                        "(:line, :blocks, :hws, :glued, :comma, or a literal); " +
                        "the Layer 1 separator ladder is not used inside @Fmt"
                )
            }
        }
    }

    /**
     * Unbounded fields (Word/Line/Rest/Boolean/grid/collections, or any type
     * without [SelfDelimited]) isolate to the next template literal.
     * `~` or another field is not a boundary.
     */
    fun validateUnboundedBoundaries(
        items: List<TItem>,
        nameToType: Map<String, KType>,
        typeName: String,
    ) {
        items.forEachIndexed { i, item ->
            if (item is TItem.Field && (item.spec != null || !isBoundedLeaf(nameToType.getValue(item.name)))) {
                when (val next = items.getOrNull(i + 1)) {
                    null -> Unit
                    is TItem.Lit ->
                        if (next.text.isEmpty()) {
                            error(
                                "@Fmt for $typeName: unbounded field '${item.name}' must be followed by a non-empty literal boundary"
                            )
                        }
                    is TItem.SoftWs -> {
                        val extra =
                            if (isCollectionType(nameToType.getValue(item.name))) ", or use :glued"
                            else ", or use a Layer-3 parser"
                        error(
                            "@Fmt for $typeName: unbounded field '${item.name}' must be followed by a non-empty literal, not ~ (move optional whitespace after a mandatory literal$extra)"
                        )
                    }
                    is TItem.Field ->
                        error(
                            "@Fmt for $typeName: unbounded field '${item.name}' must be followed by a non-empty literal boundary (next is {${next.name}})"
                        )
                }
            }
        }
    }

    /**
     * Warn when two known numeric self-delimited fields sit next to each other
     * with no non-empty literal between them. Not a general ambiguity check.
     */
    fun warnAdjacentNumericFields(
        items: List<TItem>,
        nameToType: Map<String, KType>,
        typeName: String,
    ) {
        var pending: Pair<String, KType>? = null
        for (item in items) {
            when (item) {
                is TItem.SoftWs -> Unit
                is TItem.Lit -> if (item.text.isNotEmpty()) pending = null
                is TItem.Field -> {
                    val tpe = nameToType.getValue(item.name)
                    val prev = pending
                    if (prev != null && isNumericSelfDelimited(prev.second) && isNumericSelfDelimited(tpe)) {
                        System.err.println(
                            "@Fmt for $typeName: field '${prev.first}' (${typeNameOf(prev.second)}) is adjacent to " +
                                "'${item.name}' (${typeNameOf(tpe)}); \"12\" is consumed by '${prev.first}'. " +
                                "Put a literal between them ({${prev.first}},{${item.name}})"
                        )
                    }
                    pending = item.name to tpe
                }
            }
        }
    }

    fun isCollectionType(type: KType): Boolean {
        val cls = type.classifier as? KClass<*> ?: return false
        return cls == List::class || cls == MutableList::class || cls == ArrayList::class ||
            cls == Set::class || cls == MutableSet::class ||
            cls == HashSet::class || cls == LinkedHashSet::class ||
            cls == Array::class || cls.simpleName == "Array" ||
            cls == IntArray::class || cls == LongArray::class
    }

    /**
     * Bounded leaves stop on their own; they are not sliced to the next literal.
     *
     * Boundedness is [SelfDelimited], not the mere existence of `Parse`.
     * [pos.PosXY] in a template is the one-character [Parse.dir] (self-delimited).
     */
    fun isBoundedLeaf(type: KType): Boolean {
        val cls = type.classifier as? KClass<*> ?: return false
        if (cls == pos.PosXY::class) return true
        return SelfDelimited.isSelfDelimited(type)
    }

    fun isNumericSelfDelimited(type: KType): Boolean {
        val cls = type.classifier as? KClass<*> ?: return false
        return cls == Int::class || cls == Long::class || cls == Double::class ||
            cls == BigInteger::class || cls == Digits::class || cls == Bits::class
    }

    private fun typeNameOf(type: KType): String =
        (type.classifier as? KClass<*>)?.simpleName ?: type.toString()

    private fun isSoloCollectionTemplate(
        items: List<TItem>,
        nameToType: Map<String, KType>,
    ): Boolean {
        val only = items.singleOrNull() as? TItem.Field ?: return false
        return only.spec == null && isCollectionType(nameToType.getValue(only.name))
    }
}
