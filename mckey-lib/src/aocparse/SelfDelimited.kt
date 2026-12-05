package aocparse

import java.math.BigInteger
import java.util.concurrent.ConcurrentHashMap
import kotlin.reflect.KClass
import kotlin.reflect.KType

/**
 * Marker: [Parse] for `A` stops on its own, without a following template literal.
 *
 * `@Fmt` uses this to decide whether `{a}{b}` is legal. A `Parse<A>` instance
 * is not enough — `Boolean`, `Word`, `Line`, `Rest`, grids, collections, and
 * derived word-matching enums need a boundary.
 *
 * Self-delimited does **not** mean adjacent fields are unambiguous when their
 * lexical languages overlap. `{a}{b}` for two `Int`s compiles, but `"12"` is
 * consumed entirely by the first field. Derivation warns for known adjacent
 * numeric pairs (`Int` / `Long` / `BigInteger` / `Double` / `Digits` / `Bits`).
 * `{dir}{count}` is not warned. There is no general ambiguity check for
 * custom leaves. Use a literal boundary (`{a},{b}`) when the split is not
 * determined by the first maximal token.
 *
 * Built-in numeric leaves, `Char`, `Digits`, `Bits`, and `Dir` (one-char) are
 * registered. Custom leaves that truly self-delimit can opt in:
 *
 * ```
 * Parse.register<HexId>(Parse.regex("[0-9a-fA-F]+".toRegex(), "hex id").map(::HexId))
 * SelfDelimited.register<HexId>()
 * ```
 */
object SelfDelimited {
    private val types = ConcurrentHashMap.newKeySet<KClass<*>>()

    init {
        register(Int::class)
        register(Long::class)
        register(Double::class)
        register(BigInteger::class)
        register(Char::class)
        register(Digits::class)
        register(Bits::class)
    }

    fun <T : Any> register(klass: KClass<T>) {
        types.add(klass)
    }

    inline fun <reified T : Any> register() = register(T::class)

    fun isSelfDelimited(type: KType): Boolean {
        val cls = type.classifier as? KClass<*> ?: return false
        return cls in types
    }

    fun isSelfDelimited(cls: KClass<*>): Boolean = cls in types
}
