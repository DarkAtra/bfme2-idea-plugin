package de.darkatra.bfme2.ini.validation

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import de.darkatra.bfme2.ini.psi.SageEngineIniBlock
import de.darkatra.bfme2.ini.psi.SageEngineIniPropertyAssignment

/**
 * Reports condition and animation states of a draw module whose conditions equal those of an earlier state of the same kind, e.g. two
 * `AnimationState = MOVING ACCELERATE`, and weapon or armor sets of an object with the same `Conditions` as an earlier set. The order of
 * the conditions doesn't matter.
 */
class SageEngineIniDuplicateConditionStateInspection : LocalInspectionTool() {

    private val stateKinds = setOf("ConditionState", "ModelConditionState", "AnimationState")
    private val setKinds = setOf("WeaponSet", "ArmorSet")

    private class Conditions(val element: PsiElement, val range: TextRange, val words: Set<String>)

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {

            override fun visitElement(element: PsiElement) {
                if (element !is SageEngineIniBlock) {
                    return
                }

                val document = PsiDocumentManager.getInstance(element.project).getDocument(element.containingFile)
                val earlierStates = mutableMapOf<Pair<String, Set<String>>, SageEngineIniBlock>()
                element.children.filterIsInstance<SageEngineIniBlock>().forEach { state ->
                    val kind = state.declarationKind ?: return@forEach
                    val conditions = when (kind) {
                        in stateKinds -> state.headerConditions()
                        in setKinds -> state.setConditions()
                        else -> null
                    } ?: return@forEach

                    val earlierState = earlierStates.putIfAbsent(kind to conditions.words, state) ?: return@forEach
                    val line = document?.let { it.getLineNumber(earlierState.textRange.startOffset) + 1 }
                    holder.registerProblem(
                        conditions.element,
                        conditions.range,
                        "The conditions of this $kind are the same as those of the $kind in line $line"
                    )
                }
            }
        }
    }

    private fun SageEngineIniBlock.headerConditions(): Conditions? {
        val words = headerWords().takeIf { it.isNotEmpty() } ?: return null
        val range = TextRange(words.first().startOffsetInParent, words.last().let { it.startOffsetInParent + it.textLength })
        return Conditions(this, range, words.map { it.text.uppercase() }.toSet())
    }

    // a set without Conditions is the default set, which is compared like the conditions `None`
    private fun SageEngineIniBlock.setConditions(): Conditions {
        val assignment = children.filterIsInstance<SageEngineIniPropertyAssignment>().lastOrNull { it.propertyName == "Conditions" }
        val words = assignment?.valueWords().orEmpty()
        if (assignment == null || words.isEmpty()) {
            return Conditions(this, TextRange(0, firstChild.textLength), setOf("NONE"))
        }
        return Conditions(assignment, TextRange(words.first().range.startOffset, words.last().range.endOffset), words.map { it.text.uppercase() }.toSet())
    }
}
