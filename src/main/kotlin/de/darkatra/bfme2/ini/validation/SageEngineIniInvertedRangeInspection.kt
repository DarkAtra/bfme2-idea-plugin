package de.darkatra.bfme2.ini.validation

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import de.darkatra.bfme2.ini.declarations.SageEngineIniModelResolver
import de.darkatra.bfme2.ini.model.common.SageIniValueType
import de.darkatra.bfme2.ini.psi.SageEngineIniPropertyAssignment

/**
 * Reports ranges whose low value is greater than their high value, e.g. `BurstDelay = 20 15`.
 */
class SageEngineIniInvertedRangeInspection : LocalInspectionTool() {

    private val rangeTypes = setOf("RandomVariable", "SageFloatRange", "SageIntRange")

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {

            override fun visitElement(element: PsiElement) {
                if (element !is SageEngineIniPropertyAssignment || element.hasExpressionValue()) {
                    return
                }

                val type = SageEngineIniModelResolver.property(element)?.type
                if (type !is SageIniValueType.StructValue<*> || type.name !in rangeTypes) {
                    return
                }

                val words = element.valueWords()
                val low = words.getOrNull(0)?.number() ?: return
                val high = words.getOrNull(1)?.number() ?: return
                if (low > high) {
                    val range = TextRange(words[0].range.startOffset, words[1].range.endOffset)
                    val separator = element.text.substring(words[0].range.endOffset, words[1].range.startOffset)
                    holder.registerProblem(
                        element,
                        range,
                        "The low value ${words[0].text} is greater than the high value ${words[1].text}",
                        SageEngineIniSwapRangeQuickFix(words[1].text + separator + words[0].text)
                    )
                }
            }
        }
    }

    // macros are not resolved
    private fun SageEngineIniValueWord.number(): Double? {
        return text.removeSuffix("%").removeSuffix("f").removeSuffix("F").toDoubleOrNull()
    }
}
