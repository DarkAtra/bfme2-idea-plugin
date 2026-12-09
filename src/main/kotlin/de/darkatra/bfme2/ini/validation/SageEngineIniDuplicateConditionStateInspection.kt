package de.darkatra.bfme2.ini.validation

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import com.intellij.psi.PsiWhiteSpace
import com.intellij.psi.util.elementType
import de.darkatra.bfme2.ini.psi.SageEngineIniBlock
import de.darkatra.bfme2.ini.psi.SageEngineIniTokenTypes

/**
 * Reports condition and animation states of a draw module whose conditions equal those of an earlier state of the same kind, e.g. two
 * `AnimationState = MOVING ACCELERATE`. The order of the conditions doesn't matter.
 */
class SageEngineIniDuplicateConditionStateInspection : LocalInspectionTool() {

    private val stateKinds = setOf("ConditionState", "ModelConditionState", "AnimationState")

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {

            override fun visitElement(element: PsiElement) {
                if (element !is SageEngineIniBlock) {
                    return
                }

                val document = PsiDocumentManager.getInstance(element.project).getDocument(element.containingFile)
                val earlierStates = mutableMapOf<Pair<String, Set<String>>, SageEngineIniBlock>()
                element.children.filterIsInstance<SageEngineIniBlock>().forEach { state ->
                    val kind = state.declarationKind?.takeIf { it in stateKinds } ?: return@forEach
                    val conditions = state.headerWords()
                    if (conditions.isEmpty()) {
                        return@forEach
                    }

                    val key = kind to conditions.map { it.text.uppercase() }.toSet()
                    val earlierState = earlierStates.putIfAbsent(key, state) ?: return@forEach
                    val line = document?.let { it.getLineNumber(earlierState.textRange.startOffset) + 1 }
                    holder.registerProblem(
                        state,
                        TextRange(conditions.first().startOffsetInParent, conditions.last().let { it.startOffsetInParent + it.textLength }),
                        "The conditions of this $kind are the same as those of the $kind in line $line"
                    )
                }
            }
        }
    }

    private fun SageEngineIniBlock.headerWords(): List<PsiElement> {
        return generateSequence(firstChild?.nextSibling) { it.nextSibling }
            .takeWhile { !(it is PsiWhiteSpace && it.textContains('\n')) && it.elementType != SageEngineIniTokenTypes.COMMENT_START }
            .filter { it.elementType == SageEngineIniTokenTypes.VALUE || it.elementType == SageEngineIniTokenTypes.NUMBER }
            .toList()
    }
}
