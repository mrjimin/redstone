package io.github.mrjimin.redstone.intellij

import com.intellij.codeInsight.AnnotationUtil
import com.intellij.psi.PsiMember
import com.intellij.psi.PsiParameter

internal const val CORE = "io.github.mrjimin.redstone.annotation"
internal const val PAPER = "io.github.mrjimin.redstone.paper.annotation"

/** Functions that Redstone calls by itself. */
internal val ENTRY_METHODS = listOf(
    "$CORE.Bean",
    "$CORE.PostConstruct",
    "$CORE.PreDestroy",
    "$PAPER.Subscribe",
    "$PAPER.Execute",
    "$PAPER.ExceptionHandler",
    "$PAPER.Scheduled",
    "$PAPER.Item",
    "$PAPER.OnUse",
    "$PAPER.Daily",
    "$PAPER.Placeholder",
)

/** The function or property name in `@Suggest(from = "...")`, or null. */
internal fun suggestSource(parameter: PsiParameter): String? =
    parameter.getAnnotation("$PAPER.Suggest")
        ?.let { AnnotationUtil.getStringAttributeValue(it, "from") }
        ?.takeIf { it.isNotEmpty() }

/** Parameters in the same class that take their suggestions from [member]. */
internal fun suggestUsages(member: PsiMember): List<PsiParameter> {
    val name = member.name ?: return emptyList()
    return member.containingClass?.methods.orEmpty()
        .flatMap { it.parameterList.parameters.toList() }
        .filter { suggestSource(it) == name }
}
