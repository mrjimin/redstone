package io.github.mrjimin.redstone.intellij

import com.intellij.openapi.project.Project
import com.intellij.psi.JavaPsiFacade
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiClassType
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiMethod
import com.intellij.psi.PsiParameter
import com.intellij.psi.PsiType
import com.intellij.psi.PsiWildcardType
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.search.searches.AnnotatedElementsSearch
import com.intellij.psi.util.CachedValueProvider
import com.intellij.psi.util.CachedValuesManager
import com.intellij.psi.util.InheritanceUtil
import com.intellij.psi.util.PsiModificationTracker
import com.intellij.psi.util.PsiTypesUtil

private const val COMPONENT = "io.github.mrjimin.redstone.annotation.Component"
private const val BEAN = "io.github.mrjimin.redstone.annotation.Bean"
private const val LANG = "io.github.mrjimin.redstone.paper.annotation.Lang"
private const val APPLICATION = "io.github.mrjimin.redstone.annotation.RedstoneApplication"

/** A bean is a component class or a @Bean method. */
data class RedstoneBean(val element: PsiElement, val type: PsiType)

object RedstoneBeans {
    fun all(project: Project): List<RedstoneBean> =
        CachedValuesManager.getManager(project).getCachedValue(project) {
            CachedValueProvider.Result.create(find(project), PsiModificationTracker.MODIFICATION_COUNT)
        }

    /** Constructor and @Bean parameters that receive [bean]. */
    fun injectionPoints(project: Project, bean: RedstoneBean): List<PsiParameter> =
        all(project).flatMap { parametersOf(it) }.filter { accepts(it.type, bean.type) }

    fun candidates(project: Project, parameter: PsiParameter): List<RedstoneBean> =
        all(project).filter { accepts(parameter.type, it.type) }

    fun parametersOf(bean: RedstoneBean): List<PsiParameter> = when (val element = bean.element) {
        is PsiClass -> element.constructors.flatMap { it.parameterList.parameters.toList() }
        is PsiMethod -> element.parameterList.parameters.toList()
        else -> emptyList()
    }

    private fun accepts(wanted: PsiType, actual: PsiType): Boolean {
        val wantedClass = PsiTypesUtil.getPsiClass(wanted) ?: return false
        if (wantedClass.qualifiedName == "java.util.List") {
            val element = (wanted as? PsiClassType)?.parameters?.singleOrNull() ?: return false
            return accepts((element as? PsiWildcardType)?.bound ?: element, actual)
        }
        if (wantedClass.qualifiedName == "java.lang.Object") return false
        val actualClass = PsiTypesUtil.getPsiClass(actual) ?: return false
        return InheritanceUtil.isInheritorOrSelf(actualClass, wantedClass, true)
    }

    private fun find(project: Project): List<RedstoneBean> {
        val everything = GlobalSearchScope.allScope(project)
        val sources = GlobalSearchScope.projectScope(project)
        val component = JavaPsiFacade.getInstance(project).findClass(COMPONENT, everything) ?: return emptyList()

        val stereotypes = mutableSetOf(component)
        val queue = ArrayDeque(listOf(component))
        while (queue.isNotEmpty()) {
            AnnotatedElementsSearch.searchPsiClasses(queue.removeFirst(), everything)
                .findAll()
                .filter { it.isAnnotationType && stereotypes.add(it) }
                .forEach(queue::add)
        }

        JavaPsiFacade.getInstance(project).findClass(APPLICATION, everything)?.let(stereotypes::add)

        val classes = stereotypes
            .flatMap { AnnotatedElementsSearch.searchPsiClasses(it, sources).findAll() }
            .filter { !it.isAnnotationType }
            .distinct()
            .map { RedstoneBean(it, PsiTypesUtil.getClassType(it)) }

        val bean = JavaPsiFacade.getInstance(project).findClass(BEAN, everything)
        val methods = bean?.let { AnnotatedElementsSearch.searchPsiMethods(it, sources).findAll() }.orEmpty()
            .mapNotNull { method -> method.returnType?.let { RedstoneBean(method, it) } }

        // Redstone implements these interfaces itself.
        val lang = JavaPsiFacade.getInstance(project).findClass(LANG, everything)
        val languages = lang?.let { AnnotatedElementsSearch.searchPsiClasses(it, sources).findAll() }.orEmpty()
            .map { RedstoneBean(it, PsiTypesUtil.getClassType(it)) }

        return classes + methods + languages
    }
}
