package de.darkatra.bfme2.ini.validation

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import de.darkatra.bfme2.ini.declarations.SageEngineIniModelResolver
import de.darkatra.bfme2.ini.model.common.SageIniValueType
import de.darkatra.bfme2.ini.psi.SageEngineIniPropertyAssignment

/**
 * Reports flags that are listed more than once in the same value, e.g. `KindOf = STRUCTURE IMMOBILE STRUCTURE`, and flags that are both
 * added and removed, e.g. `+HERO -HERO`. Only lists of enum tokens are checked: repeated sounds or objects can be intended, e.g. to make a
 * sound more likely.
 */
class SageEngineIniRepeatedFlagInspection : LocalInspectionTool() {

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {

            override fun visitElement(element: PsiElement) {
                if (element !is SageEngineIniPropertyAssignment || element.hasExpressionValue()) {
                    return
                }

                val type = SageEngineIniModelResolver.property(element)?.type
                if (type !is SageIniValueType.ListValue<*> || type.element !is SageIniValueType.EnumValue<*>) {
                    return
                }

                val seen = mutableMapOf<String, String>()
                element.valueWords().forEach { word ->
                    val flag = word.text.removePrefix("+").removePrefix("-").uppercase()
                    val earlier = seen.putIfAbsent(flag, word.text) ?: return@forEach
                    if (earlier.startsWith('-') == word.text.startsWith('-')) {
                        holder.registerProblem(element, word.range, "'${word.text}' is listed more than once", SageEngineIniRemoveWordQuickFix())
                    } else {
                        holder.registerProblem(element, word.range, "'$flag' is both added and removed")
                    }
                }
            }
        }
    }
}
