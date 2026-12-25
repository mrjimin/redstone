package io.github.mrjimin.redstone.intellij

import com.intellij.codeInsight.daemon.ImplicitUsageProvider
import com.intellij.psi.JavaPsiFacade
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiField
import com.intellij.psi.PsiMethod

/** Stops the IDE from greying out code that only Redstone calls. */
class RedstoneImplicitUsageProvider : ImplicitUsageProvider {
    override fun isImplicitUsage(element: PsiElement): Boolean = when (element) {
        is PsiClass -> isManaged(element)
        is PsiMethod -> ENTRY_METHODS.any { element.hasAnnotation(it) } || suggestUsages(element).isNotEmpty() ||
            (element.isConstructor && element.containingClass?.let(::isManaged) == true)
        is PsiField -> suggestUsages(element).isNotEmpty()
        else -> false
    }

    override fun isImplicitRead(element: PsiElement): Boolean = false

    override fun isImplicitWrite(element: PsiElement): Boolean = false

    /** The application class or any class carrying a component stereotype. */
    private fun isManaged(type: PsiClass): Boolean =
        type.hasAnnotation("$CORE.RedstoneApplication") || type.hasAnnotation("$PAPER.Lang") ||
            isComponent(type, mutableSetOf())

    private fun isComponent(type: PsiClass, seen: MutableSet<String>): Boolean =
        type.modifierList?.annotations.orEmpty().any { annotation ->
            val name = annotation.qualifiedName ?: return@any false
            if (name == "$CORE.Component") return@any true
            if (!seen.add(name)) return@any false
            val meta = JavaPsiFacade.getInstance(type.project).findClass(name, type.resolveScope)
            meta != null && isComponent(meta, seen)
        }
}
