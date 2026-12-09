package de.darkatra.bfme2.ini.validation

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import de.darkatra.bfme2.ini.declarations.SageEngineIniModelResolver
import de.darkatra.bfme2.ini.model.common.SageIniValueType
import de.darkatra.bfme2.ini.psi.SageEngineIniBlock
import de.darkatra.bfme2.ini.psi.SageEngineIniPropertyAssignment

/**
 * Reports ranges whose low value is greater than their high value, e.g. `BurstDelay = 20 15`, and pairs of properties whose minimum is
 * greater than their maximum, e.g. `MinWeaponSpeed = 121` and `MaxWeaponSpeed = 100`.
 */
class SageEngineIniInvertedRangeInspection : LocalInspectionTool() {

    private val rangeTypes = setOf("RandomVariable", "SageFloatRange", "SageIntRange")

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {

            override fun visitElement(element: PsiElement) {
                if (element is SageEngineIniBlock) {
                    checkMinMaxPairs(element, holder)
                }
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

    // the last assignment wins in the engine, so only the last one of each property is compared
    private fun checkMinMaxPairs(block: SageEngineIniBlock, holder: ProblemsHolder) {
        val descriptor = SageEngineIniModelResolver.descriptor(block) ?: return
        val assignments = block.children.filterIsInstance<SageEngineIniPropertyAssignment>()
            .filter { it.propertyName != null && descriptor.property(it.propertyName!!) != null && !it.hasExpressionValue() }
            .associateBy { it.propertyName!! }

        assignments.forEach { (name, minAssignment) ->
            val maxName = maxPropertyName(name) ?: return@forEach
            val maxAssignment = assignments[maxName] ?: return@forEach
            val min = minAssignment.valueWords().firstOrNull() ?: return@forEach
            val max = maxAssignment.valueWords().firstOrNull() ?: return@forEach
            if ((min.number() ?: return@forEach) > (max.number() ?: return@forEach)) {
                holder.registerProblem(minAssignment, min.range, "'$name' (${min.text}) is greater than '$maxName' (${max.text})")
            }
        }
    }

    private fun maxPropertyName(name: String): String? {
        return when {
            name == "MinimumAttackRange" -> "AttackRange"
            name.startsWith("Minimum") -> "Maximum" + name.removePrefix("Minimum")
            name.startsWith("Min") -> "Max" + name.removePrefix("Min")
            else -> null
        }
    }

    // macros are not resolved
    private fun SageEngineIniValueWord.number(): Double? {
        return text.removeSuffix("%").removeSuffix("f").removeSuffix("F").toDoubleOrNull()
    }
}
