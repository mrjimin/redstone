package io.github.mrjimin.redstone.intellij

import com.intellij.codeInsight.daemon.GutterIconDescriptor
import com.intellij.codeInsight.daemon.RelatedItemLineMarkerInfo
import com.intellij.codeInsight.daemon.RelatedItemLineMarkerProvider
import com.intellij.codeInsight.navigation.NavigationGutterIconBuilder
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiMethod
import com.intellij.psi.PsiParameter
import com.intellij.psi.util.PsiTypesUtil
import org.jetbrains.uast.UAnnotation
import org.jetbrains.uast.UCallExpression
import org.jetbrains.uast.UClass
import org.jetbrains.uast.UMethod
import org.jetbrains.uast.UParameter
import org.jetbrains.uast.getUParentForIdentifier
import org.jetbrains.uast.toUElement
import javax.swing.Icon

private class Marker(val targets: List<PsiElement>, val tooltip: String)

/** One checkbox under Settings > Editor > General > Gutter Icons. */
private class MarkerOption(id: String, name: String, val image: Icon, private val onByDefault: Boolean) :
    GutterIconDescriptor.Option(id, name, image) {
    override fun isEnabledByDefault(): Boolean = onByDefault
}

private val BEANS = MarkerOption("redstone.beans", "Beans (classes and @Bean)", RedstoneIcons.BEAN, true)
private val PARAMETERS = MarkerOption("redstone.parameters", "Injected parameters", RedstoneIcons.INJECTED, false)
private val HANDLERS = MarkerOption("redstone.handlers", "Events, commands and scheduled functions", RedstoneIcons.HANDLER, false)

/** Works for Java and Kotlin through UAST. Markers are attached to name identifiers. */
class RedstoneLineMarkerProvider : RelatedItemLineMarkerProvider() {
    override fun getName(): String = "Redstone"

    override fun getIcon(): Icon = RedstoneIcons.BEAN

    override fun getOptions(): Array<GutterIconDescriptor.Option> = arrayOf(BEANS, PARAMETERS, HANDLERS)

    override fun collectNavigationMarkers(
        element: PsiElement,
        result: MutableCollection<in RelatedItemLineMarkerInfo<*>>,
    ) {
        if (element.firstChild != null) return
        val (icon, marker) = when (val declaration = getUParentForIdentifier(element)) {
            is UClass -> BEANS.ifEnabled { beanMarker(element.project, declaration.sourcePsi) }
            is UMethod -> BEANS.ifEnabled { beanMarker(element.project, declaration.sourcePsi) }
                ?: HANDLERS.ifEnabled { methodMarker(declaration) }
            is UParameter -> PARAMETERS.ifEnabled { parameterMarker(element.project, declaration) }
            else -> null
        } ?: return

        result.add(
            NavigationGutterIconBuilder.create(icon)
                .setTargets(marker.targets)
                .setTooltipText(marker.tooltip)
                .createLineMarkerInfo(element),
        )
    }

    private fun MarkerOption.ifEnabled(marker: () -> Marker?): Pair<Icon, Marker>? =
        if (isEnabled) marker()?.let { image to it } else null

    private fun beanMarker(project: Project, source: PsiElement?): Marker? {
        if (source == null) return null
        val bean = RedstoneBeans.all(project).find { it.element.toUElement()?.sourcePsi == source } ?: return null
        val injections = RedstoneBeans.injectionPoints(project, bean)
        return if (injections.isEmpty()) {
            Marker(listOf(bean.element), "Used by Redstone")
        } else {
            Marker(injections, "Used by Redstone: go to injection points")
        }
    }

    private fun methodMarker(declaration: UMethod): Marker? {
        val method: PsiMethod = declaration.javaPsi

        val suggestions = suggestUsages(method)
        if (suggestions.isNotEmpty()) return Marker(suggestions, "Redstone suggestions: go to arguments")

        val annotation = ENTRY_METHODS.firstOrNull { method.hasAnnotation(it) } ?: return null
        return when (annotation) {
            "$PAPER.Subscribe" -> {
                val event = method.parameterList.parameters.firstOrNull()?.let { PsiTypesUtil.getPsiClass(it.type) }
                Marker(listOf(event ?: method), "Redstone subscribes to ${event?.name ?: "an event"}")
            }

            "$PAPER.Execute" -> {
                val owner = declaration.uastParent as? UClass
                val label = names(owner?.uAnnotations?.find { it.qualifiedName == "$PAPER.Command" }).firstOrNull()
                val path = names(declaration.uAnnotations.find { it.qualifiedName == annotation }).firstOrNull()
                val command = listOfNotNull(label, path).joinToString(" ")
                Marker(listOf(method.containingClass ?: method), "Redstone runs this for /$command")
            }

            else -> Marker(listOf(method), "Called by Redstone (@${annotation.substringAfterLast('.')})")
        }
    }

    /** The values of a `vararg value: String` annotation. */
    private fun names(annotation: UAnnotation?): List<String> {
        val value = annotation?.findDeclaredAttributeValue("value") ?: return emptyList()
        val parts = (value as? UCallExpression)?.valueArguments ?: listOf(value)
        return parts.mapNotNull { it.evaluate() as? String }
    }

    private fun parameterMarker(project: Project, declaration: UParameter): Marker? {
        val parameter = declaration.javaPsi as? PsiParameter ?: return null

        val source = suggestSource(parameter)
        if (source != null) {
            val owner = (parameter.declarationScope as? PsiMethod)?.containingClass ?: return null
            val targets: List<PsiElement> =
                owner.findMethodsByName(source, false).toList() + listOfNotNull(owner.findFieldByName(source, false))
            return targets.takeIf { it.isNotEmpty() }?.let { Marker(it, "Go to suggestion source") }
        }

        val injected = RedstoneBeans.all(project)
            .flatMap { RedstoneBeans.parametersOf(it) }
            .any { it.toUElement()?.sourcePsi == declaration.sourcePsi }
        if (!injected) return null
        val beans = RedstoneBeans.candidates(project, parameter).map { it.element }
        return beans.takeIf { it.isNotEmpty() }?.let { Marker(it, "Go to injected bean") }
    }
}
