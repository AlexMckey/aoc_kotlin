package aocparse.ksp

import aocparse.FmtCheck
import aocparse.TItem
import aocparse.Template
import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.getVisibility
import com.google.devtools.ksp.symbol.KSValueParameter
import com.google.devtools.ksp.symbol.Visibility
import com.google.devtools.ksp.validate

internal const val FMT_ANNOTATION = "aocparse.Fmt"
internal const val SEP_BY_ANNOTATION = "aocparse.sepBy"
internal const val CHARS_ANNOTATION = "aocparse.chars"
internal const val DIRS_ANNOTATION = "aocparse.dirs"

class FmtProcessor(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
) : SymbolProcessor {

    override fun process(resolver: Resolver): List<KSAnnotated> {
        val symbols = resolver.getSymbolsWithAnnotation(FMT_ANNOTATION)
        val deferred = ArrayList<KSAnnotated>()
        for (symbol in symbols) {
            if (!symbol.validate()) {
                deferred.add(symbol)
                continue
            }
            val decl = symbol as? KSClassDeclaration
            if (decl == null) {
                logger.error("@Fmt can only be applied to a class", symbol)
                continue
            }
            processClass(decl)
        }
        return deferred
    }

    private fun processClass(decl: KSClassDeclaration) {
        val typeName = decl.simpleName.asString()
        val fmt = decl.annotations.firstOrNull { it.isFqName(FMT_ANNOTATION) }
        if (fmt == null) {
            logger.error("@Fmt annotation not found on $typeName", decl)
            return
        }
        val template = fmt.argumentString("template")
        if (template == null) {
            logger.error("@Fmt on $typeName is missing template", fmt)
            return
        }

        val ctor = decl.primaryConstructor
        if (ctor == null) {
            logger.error("@Fmt requires a primary constructor on $typeName", decl)
            return
        }
        val params = ctor.parameters
        if (params.isEmpty()) {
            logger.error("@Fmt on $typeName: primary constructor has no value parameters", decl)
            return
        }

        val fields = ArrayList<FmtField>()
        val labels = LinkedHashSet<String>()
        for (param in params) {
            val name = param.name?.asString()
            if (name == null) {
                logger.error("@Fmt on $typeName: unnamed constructor parameter", param)
                return
            }
            labels.add(name)
            fields.add(
                FmtField(
                    name = name,
                    type = param.type.resolve(),
                    sepBy = annotationOnParam(param, decl, SEP_BY_ANNOTATION)?.argumentString("separator"),
                    chars = annotationOnParam(param, decl, CHARS_ANNOTATION) != null,
                    dirs = annotationOnParam(param, decl, DIRS_ANNOTATION) != null,
                    publiclyReadable = isPubliclyReadable(param, decl),
                )
            )
        }

        val items = try {
            Template.parse(template)
        } catch (e: IllegalStateException) {
            logger.error("@Fmt template error for $typeName: ${e.message}", fmt)
            return
        }

        try {
            FmtCheck.validateFieldNames(items, labels, typeName)
        } catch (e: IllegalStateException) {
            logger.error(e.message ?: "invalid @Fmt", fmt)
            return
        }

        val byName = fields.associateBy { it.name }
        val typeError = firstTypeError(items, byName, typeName)
        if (typeError != null) {
            logger.error(typeError, fmt)
            return
        }

        val file = decl.containingFile
        if (file == null) {
            logger.error("@Fmt on $typeName: containing file is missing", decl)
            return
        }

        val pkg = decl.packageName.asString()
        val objectName = generatedObjectName(decl)
        val source = FmtCodeGen.generate(
            pkg = pkg,
            objectName = objectName,
            classFqName = decl.qualifiedName?.asString() ?: typeName,
            fields = fields,
            items = items,
        )

        codeGenerator.createNewFile(
            dependencies = Dependencies(aggregating = false, file),
            packageName = pkg,
            fileName = objectName,
        ).use { out ->
            out.write(source.toByteArray(Charsets.UTF_8))
        }
    }
}

internal data class FmtField(
    val name: String,
    val type: KSType,
    val sepBy: String?,
    val chars: Boolean,
    val dirs: Boolean,
    val publiclyReadable: Boolean,
)

private fun isPubliclyReadable(param: KSValueParameter, decl: KSClassDeclaration): Boolean {
    val name = param.name?.asString() ?: return false
    val prop = decl.getAllProperties().firstOrNull { it.simpleName.asString() == name } ?: return false
    return when (prop.getVisibility()) {
        Visibility.PUBLIC, Visibility.INTERNAL -> true
        else -> false
    }
}

internal fun generatedObjectName(decl: KSClassDeclaration): String {
    val qn = decl.qualifiedName?.asString() ?: decl.simpleName.asString()
    val pkg = decl.packageName.asString()
    val relative = if (pkg.isEmpty()) qn else qn.removePrefix("$pkg.")
    return relative.replace('.', '_') + "_FmtParse"
}

private fun firstTypeError(items: List<TItem>, byName: Map<String, FmtField>, typeName: String): String? {
    for (item in items) {
        if (item !is TItem.Field || item.name == "_") continue
        val field = byName[item.name] ?: continue
        val sep = item.sep ?: field.sepBy
        val mode = item.mode
            ?: if (field.chars) "chars"
            else if (field.dirs) "dirs"
            else null
        if (mode != null && sep != null) {
            return "field '${field.name}' cannot combine #$mode with :separator"
        }
        when (mode) {
            "chars" -> if (!isCharsType(field.type)) {
                return "#chars field '${field.name}' must be Array<Char>, List<Char>, CharArray, or String"
            }
            "dirs" -> if (!isDirsType(field.type)) {
                return "#dirs field '${field.name}' must be Array<Dir> or List<Dir>"
            }
            else -> if (sep != null && !isCollectionType(field.type)) {
                return "Field '${field.name}' on $typeName uses :separator but is not List/Set/Array"
            }
        }
    }
    return null
}

private fun annotationOnParam(
    param: KSValueParameter,
    decl: KSClassDeclaration,
    fqName: String,
): KSAnnotation? {
    param.annotations.firstOrNull { it.isFqName(fqName) }?.let { return it }
    val name = param.name?.asString() ?: return null
    val prop = decl.getAllProperties().firstOrNull { it.simpleName.asString() == name }
    return prop?.annotations?.firstOrNull { it.isFqName(fqName) }
}

internal fun KSAnnotation.isFqName(fqName: String): Boolean {
    if (shortName.asString() != fqName.substringAfterLast('.')) return false
    val resolved = annotationType.resolve().declaration.qualifiedName?.asString()
    return resolved == fqName || resolved == null
}

internal fun KSAnnotation.argumentString(name: String): String? {
    val arg = arguments.firstOrNull { it.name?.asString() == name } ?: return null
    return arg.value as? String
}

internal fun typeQName(type: KSType): String? =
    type.declaration.qualifiedName?.asString()

internal fun elemType(type: KSType): KSType? =
    type.arguments.firstOrNull()?.type?.resolve()

internal fun isListType(type: KSType): Boolean =
    typeQName(type) in setOf(
        "kotlin.collections.List",
        "kotlin.collections.MutableList",
        "java.util.List",
        "java.util.ArrayList",
    )

internal fun isSetType(type: KSType): Boolean =
    typeQName(type) in setOf(
        "kotlin.collections.Set",
        "kotlin.collections.MutableSet",
        "java.util.Set",
        "java.util.HashSet",
        "java.util.LinkedHashSet",
    )

internal fun isKotlinArray(type: KSType): Boolean =
    typeQName(type) == "kotlin.Array"

internal fun isIntArray(type: KSType): Boolean =
    typeQName(type) == "kotlin.IntArray"

internal fun isLongArray(type: KSType): Boolean =
    typeQName(type) == "kotlin.LongArray"

internal fun isCharArray(type: KSType): Boolean =
    typeQName(type) == "kotlin.CharArray"

internal fun isCollectionType(type: KSType): Boolean =
    isListType(type) || isSetType(type) || isKotlinArray(type) ||
        isIntArray(type) || isLongArray(type)

internal fun isCharsType(type: KSType): Boolean {
    val qn = typeQName(type)
    if (qn == "kotlin.String" || qn == "kotlin.CharArray") return true
    if (isListType(type) && typeQName(elemType(type) ?: return false) == "kotlin.Char") return true
    if (isKotlinArray(type) && typeQName(elemType(type) ?: return false) == "kotlin.Char") return true
    return false
}

internal fun isDirsType(type: KSType): Boolean {
    val elem = elemType(type) ?: return false
    val eq = typeQName(elem)
    if (eq != "pos.PosXY" && eq != "pos.Dir") return false
    return isListType(type) || isKotlinArray(type)
}
