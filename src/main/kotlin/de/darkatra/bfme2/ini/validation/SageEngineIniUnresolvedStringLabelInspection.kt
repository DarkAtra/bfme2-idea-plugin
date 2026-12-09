package de.darkatra.bfme2.ini.validation

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import de.darkatra.bfme2.ini.declarations.SageEngineIniMacros
import de.darkatra.bfme2.ini.declarations.SageEngineIniModelResolver
import de.darkatra.bfme2.ini.declarations.SageEngineIniStringTable
import de.darkatra.bfme2.ini.model.common.SageIniValueType
import de.darkatra.bfme2.ini.psi.SageEngineIniPropertyAssignment

/**
 * Reports string labels, e.g. `DisplayName = OBJECT:ElvenMallornTree`, that none of the string tables of the project and the additional
 * directories contain. Nothing is reported if there is no string table at all.
 */
class SageEngineIniUnresolvedStringLabelInspection : LocalInspectionTool() {

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {

            override fun visitElement(element: PsiElement) {
                if (element !is SageEngineIniPropertyAssignment) {
                    return
                }

                val type = SageEngineIniModelResolver.property(element)?.type ?: return
                val words = when {
                    type == SageIniValueType.StringLabelValue -> element.valueWords().take(1)
                    type is SageIniValueType.ListValue<*> && type.element == SageIniValueType.StringLabelValue -> element.valueWords()
                    else -> return
                }

                val labels = SageEngineIniStringTable.labels(element.project)
                if (labels.isEmpty()) {
                    return
                }

                words.forEach { word ->
                    if (word.text.uppercase() in labels || word.text.startsWith('"') || SageEngineIniMacros.isDefined(element.project, word.text)) {
                        return@forEach
                    }
                    // labels of the same category, e.g. `OBJECT:`, are the likely candidates and keep the search small
                    val category = word.text.substringBefore(':', missingDelimiterValue = "").uppercase() + ":"
                    val candidates = labels.filterKeys { it.startsWith(category) }.values
                    holder.registerProblem(
                        element,
                        word.range,
                        "String label '${word.text}' doesn't exist in any string table",
                        *replaceWithSimilarNameFixes(word.text, candidates)
                    )
                }
            }
        }
    }
}
