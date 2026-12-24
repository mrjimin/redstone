package io.github.mrjimin.redstone.intellij

import com.intellij.codeInsight.daemon.RelatedItemLineMarkerInfo
import com.intellij.codeInsight.daemon.RelatedItemLineMarkerProvider
import com.intellij.codeInsight.navigation.NavigationGutterIconBuilder
import com.intellij.icons.AllIcons
import com.intellij.psi.PsiElement
import org.jetbrains.uast.UClass
import org.jetbrains.uast.UMethod
import org.jetbrains.uast.UParameter
import org.jetbrains.uast.getUParentForIdentifier
import org.jetbrains.uast.toUElement

/** Works for Java and Kotlin through UAST. Markers are attached to name identifiers. */
class RedstoneLineMarkerProvider : RelatedItemLineMarkerProvider() {
    override fun collectNavigationMarkers(
        element: PsiElement,
        result: MutableCollection<in RelatedItemLineMarkerInfo<*>>,
    ) {
        if (element.firstChild != null) return
        val project = element.project
        val declaration = getUParentForIdentifier(element) ?: return

        when (declaration) {
            is UClass, is UMethod -> {
                val psi = declaration.sourcePsi ?: return
                val bean = RedstoneBeans.all(project).find { it.element.toUElement()?.sourcePsi == psi } ?: return
                val targets = RedstoneBeans.injectionPoints(project, bean)
                if (targets.isEmpty()) return
                result.add(
                    NavigationGutterIconBuilder.create(AllIcons.Gutter.ImplementedMethod)
                        .setTargets(targets)
                        .setTooltipText("Go to injection points")
                        .createLineMarkerInfo(element),
                )
            }

            is UParameter -> {
                val parameter = declaration.javaPsi as? com.intellij.psi.PsiParameter ?: return
                val psi = declaration.sourcePsi ?: return
                val injected = RedstoneBeans.all(project).asSequence()
                    .mapNotNull { it.element as? com.intellij.psi.PsiModifierListOwner }
                    .flatMap { owner ->
                        when (owner) {
                            is com.intellij.psi.PsiClass -> owner.constructors.flatMap { it.parameterList.parameters.toList() }
                            is com.intellij.psi.PsiMethod -> owner.parameterList.parameters.toList()
                            else -> emptyList()
                        }.asSequence()
                    }
                    .any { it.toUElement()?.sourcePsi == psi }
                if (!injected) return
                val targets = RedstoneBeans.candidates(project, parameter).map { it.element }
                if (targets.isEmpty()) return
                result.add(
                    NavigationGutterIconBuilder.create(AllIcons.Gutter.ImplementingMethod)
                        .setTargets(targets)
                        .setTooltipText("Go to injected bean")
                        .createLineMarkerInfo(element),
                )
            }
        }
    }
}
