package de.darkatra.bfme2.ini.validation

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import com.intellij.psi.util.PsiTreeUtil
import de.darkatra.bfme2.ini.psi.SageEngineIniBlock
import de.darkatra.bfme2.ini.psi.SageEngineIniMacroStatement
import de.darkatra.bfme2.ini.psi.SageEngineIniPropertyAssignment
import de.darkatra.bfme2.ini.psi.SageEngineIniScriptContent

/**
 * Reports names in the scripts of a draw module that none of its states declare: transitions started with
 * `CurDrawableSetTransitionAnimState("TRANS_X")` and the state or transition names that the result of `CurDrawablePrevAnimationState()` is
 * compared with.
 * Draws that include parts of themselves are skipped, because the names can be declared in the included file.
 */
class SageEngineIniUnknownDrawStateInspection : LocalInspectionTool() {

    private val transitionCall = Regex("""CurDrawableSetTransitionAnimState\(\s*"([^"]*)"""")
    private val prevStateVariable = Regex("""(\w+)\s*=\s*CurDrawablePrevAnimationState\(\s*\)""")

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {

            override fun visitElement(element: PsiElement) {
                if (element !is SageEngineIniBlock || element.declarationKind != "Draw") {
                    return
                }

                val scripts = PsiTreeUtil.findChildrenOfType(element, SageEngineIniScriptContent::class.java)
                if (scripts.isEmpty() || PsiTreeUtil.findChildrenOfType(element, SageEngineIniMacroStatement::class.java).any { it.isInclude() }) {
                    return
                }

                val blocks = PsiTreeUtil.findChildrenOfType(element, SageEngineIniBlock::class.java)
                val transitions = blocks.filter { it.declarationKind == "TransitionState" }
                    .flatMap { it.headerWords() }
                    .map { it.text.uppercase() }
                    .toSet()
                val stateNames = PsiTreeUtil.findChildrenOfType(element, SageEngineIniPropertyAssignment::class.java)
                    .filter { it.propertyName == "StateName" }
                    .mapNotNull { it.valueWords().firstOrNull()?.text?.uppercase() }
                    .toSet()

                scripts.forEach { script ->
                    val text = script.text
                    transitionCall.findAll(text).forEach { match ->
                        val name = match.groups[1]!!
                        if (name.value.uppercase() !in transitions) {
                            holder.registerProblem(script, TextRange(name.range.first, name.range.last + 1), "No TransitionState '${name.value}' in this Draw")
                        }
                    }
                    prevStateComparisons(text).forEach { name ->
                        // the previous state can also be a transition
                        if (name.value.uppercase() !in stateNames && name.value.uppercase() !in transitions) {
                            holder.registerProblem(script, TextRange(name.range.first, name.range.last + 1), "No state with StateName '${name.value}' and no TransitionState '${name.value}' in this Draw")
                        }
                    }
                }
            }
        }
    }

    private fun prevStateComparisons(text: String): List<MatchGroup> {
        val subjects = prevStateVariable.findAll(text).map { Regex.escape(it.groupValues[1]) }.toSet() + "CurDrawablePrevAnimationState\\(\\s*\\)"
        val comparison = Regex("""\b(?:${subjects.joinToString("|")})\s*[=~]=\s*"([^"]*)"""")
        return comparison.findAll(text).map { it.groups[1]!! }.toList()
    }

    private fun SageEngineIniMacroStatement.isInclude(): Boolean {
        return text.trimStart().startsWith("#include", ignoreCase = true)
    }
}
