package de.darkatra.bfme2.ini.validation

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import de.darkatra.bfme2.ini.psi.SageEngineIniBlock
import de.darkatra.bfme2.ini.psi.SageEngineIniPropertyAssignment

/**
 * Reports damage types of an `Armor` that a later line overrides: the same damage type again, or `DEFAULT`, which sets every damage type.
 */
class SageEngineIniOverriddenArmorInspection : LocalInspectionTool() {

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {

            override fun visitElement(element: PsiElement) {
                if (element !is SageEngineIniBlock || element.declarationKind != "Armor") {
                    return
                }

                val document = PsiDocumentManager.getInstance(element.project).getDocument(element.containingFile)
                fun line(assignment: SageEngineIniPropertyAssignment) = document?.let { it.getLineNumber(assignment.textRange.startOffset) + 1 }

                val earlierAssignments = linkedMapOf<String, SageEngineIniPropertyAssignment>()
                element.children.filterIsInstance<SageEngineIniPropertyAssignment>().filter { it.propertyName == "Armor" }.forEach { assignment ->
                    val damageType = assignment.valueWords().firstOrNull()?.text?.uppercase() ?: return@forEach
                    if (damageType == "DEFAULT") {
                        earlierAssignments.values.forEach { earlier ->
                            holder.registerProblem(
                                earlier,
                                earlier.valueWords().first().range,
                                "The DEFAULT in line ${line(assignment)} sets every damage type, so this value has no effect",
                                SageEngineIniRemoveAssignmentQuickFix("Remove overridden armor value")
                            )
                        }
                        earlierAssignments.clear()
                    }
                    earlierAssignments.put(damageType, assignment)?.let { earlier ->
                        holder.registerProblem(
                            earlier,
                            earlier.valueWords().first().range,
                            "'${earlier.valueWords().first().text}' is set again in line ${line(assignment)}, so this value has no effect",
                            SageEngineIniRemoveAssignmentQuickFix("Remove overridden armor value")
                        )
                    }
                }
            }
        }
    }
}
