package de.darkatra.bfme2.ini.validation

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import de.darkatra.bfme2.ini.declarations.SageEngineIniDeclarationLookup
import de.darkatra.bfme2.ini.psi.SageEngineIniBlock

/**
 * Reports a `ChildObject` or `ObjectReskin` whose parent is only declared further down in the same file. The engine looks the parent up
 * while it reads the child, so it doesn't know it yet. Parents in other files aren't checked, their order depends on the load order.
 */
class SageEngineIniParentDeclaredLaterInspection : LocalInspectionTool() {

    private val childKinds = setOf("ChildObject", "ObjectReskin")
    private val parentKinds = setOf("Object", "ChildObject", "ObjectReskin")

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {

            override fun visitElement(element: PsiElement) {
                if (element !is SageEngineIniBlock || element.declarationKind !in childKinds) {
                    return
                }

                val parent = element.headerWords().getOrNull(1) ?: return
                val declarations = SageEngineIniDeclarationLookup.findDeclarations(element.project, parent.text, parentKinds)
                val declaredLaterInThisFile = declarations.isNotEmpty() && declarations.all {
                    it.containingFile.originalFile == element.containingFile.originalFile && it.textRange.startOffset > element.textRange.startOffset
                }
                if (declaredLaterInThisFile) {
                    holder.registerProblem(
                        element,
                        TextRange.from(parent.startOffsetInParent, parent.textLength),
                        "'${parent.text}' is declared further down, the engine doesn't know it yet when it reads '${element.name}'"
                    )
                }
            }
        }
    }
}
