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
 * Reports words after the value of properties that take a single token. The engine reads the first token and ignores the rest of the line,
 * e.g. a comment that is missing its `;`.
 */
class SageEngineIniIgnoredValueInspection : LocalInspectionTool() {

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {

            override fun visitElement(element: PsiElement) {
                if (element !is SageEngineIniPropertyAssignment || element.hasExpressionValue()) {
                    return
                }

                val property = SageEngineIniModelResolver.property(element) ?: return
                if (!property.type.isSingleToken()) {
                    return
                }

                // a lone `%` belongs to the preceding value, e.g. `MACRO %`
                val words = element.valueWords().filter { it.text != "%" }
                if (words.size < 2) {
                    return
                }

                holder.registerProblem(
                    element,
                    TextRange(words[1].range.startOffset, words.last().range.endOffset),
                    "The engine only reads the first value of '${element.propertyName}' and ignores the rest of the line",
                    SageEngineIniCommentOutQuickFix()
                )
            }
        }
    }

    private fun SageIniValueType<*>.isSingleToken(): Boolean {
        return when (this) {
            is SageIniValueType.BooleanValue,
            is SageIniValueType.IntValue,
            is SageIniValueType.UnsignedIntValue,
            is SageIniValueType.FloatValue,
            is SageIniValueType.EnumValue<*>,
            is SageIniValueType.ReferenceValue<*> -> true

            else -> false
        }
    }
}
