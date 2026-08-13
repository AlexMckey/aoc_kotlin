package aocparse

/**
 * Field-name checks for `@Fmt` / [Parse.fmt].
 * Shared by [FmtDerive] and the KSP processor so error text stays identical.
 */
object FmtCheck {

    fun validateFieldNames(items: List<TItem>, known: Set<String>, typeName: String) {
        val used = items.mapNotNull { (it as? TItem.Field)?.name?.takeIf { n -> n != "_" } }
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
}
