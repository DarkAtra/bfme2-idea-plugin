package de.darkatra.bfme2.ini.validation

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import de.darkatra.bfme2.ini.declarations.SageEngineIniMacros
import de.darkatra.bfme2.ini.declarations.SageEngineIniModelResolver
import de.darkatra.bfme2.ini.psi.SageEngineIniPropertyAssignment

/**
 * Reports durations that the engine rounds up to whole logic frames of 200 ms, e.g. `PreAttackDelay = 585`, which behaves like 600.
 */
class SageEngineIniRoundedDurationInspection : LocalInspectionTool() {

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {

            override fun visitElement(element: PsiElement) {
                if (element !is SageEngineIniPropertyAssignment || element.hasExpressionValue()) {
                    return
                }
                val propertyName = element.propertyName ?: return
                val owner = SageEngineIniModelResolver.enclosingDescriptor(element)?.name ?: return
                if (!SageEngineIniRoundedDurations.isRounded(owner, propertyName)) {
                    return
                }

                // `DelayBetweenShots` and `ClipReloadTime` of a `Weapon` can be a range, e.g. `Min:500 Max:1000`
                val words = element.valueWords()
                listOfNotNull(words.getOrNull(0), words.getOrNull(1)?.takeIf { it.text.startsWith("Max:", ignoreCase = true) })
                    .forEach { check(element, it, holder) }
            }
        }
    }

    private fun check(assignment: SageEngineIniPropertyAssignment, word: SageEngineIniValueWord, holder: ProblemsHolder) {

        val prefix = RANGE_PREFIX.find(word.text)?.value.orEmpty()
        val value = word.text.substring(prefix.length)
        val range = TextRange(word.range.startOffset + prefix.length, word.range.endOffset)

        val literal = MILLISECONDS.matchEntire(value)
        val resolved = literal ?: macroValue(assignment, value)?.let { MILLISECONDS.matchEntire(it) } ?: return
        val milliseconds = resolved.groupValues[1].toLongOrNull()?.takeIf { it <= MAX_EXACT_MILLISECONDS } ?: return
        if (milliseconds % FRAME_MILLISECONDS == 0L) {
            return
        }

        val frames = (milliseconds + FRAME_MILLISECONDS - 1) / FRAME_MILLISECONDS
        val effective = frames * FRAME_MILLISECONDS
        val frameCount = if (frames == 1L) "1 logic frame" else "$frames logic frames"
        val subject = if (literal != null) "$milliseconds ms" else "$value ($milliseconds ms)"
        holder.registerProblem(
            assignment,
            range,
            "$subject is rounded up to $frameCount, the game uses $effective ms",
            // the fix of a macro belongs to its #define, which other properties can use as well
            *if (literal != null) fixes(effective) else LocalQuickFix.EMPTY_ARRAY
        )
    }

    private fun macroValue(assignment: SageEngineIniPropertyAssignment, value: String): String? {
        if (!MACRO_NAME.matches(value)) {
            return null
        }
        return SageEngineIniMacros.findValues(assignment.project, value).distinct().singleOrNull()
    }

    private fun fixes(effective: Long): Array<LocalQuickFix> {
        val roundedDown = effective - FRAME_MILLISECONDS
        return listOfNotNull(
            SageEngineIniRoundDurationQuickFix("up", effective),
            roundedDown.takeIf { it > 0 }?.let { SageEngineIniRoundDurationQuickFix("down", it) }
        ).toTypedArray()
    }

    private companion object {
        const val FRAME_MILLISECONDS = 200L

        // the engine multiplies with the float 0.005f, which only matches ceil(ms / 200) up to here
        const val MAX_EXACT_MILLISECONDS = 1L shl 23

        val RANGE_PREFIX = Regex("^(Min|Max):", RegexOption.IGNORE_CASE)

        // the engine reads an unsigned integer with sscanf, which stops at the decimal point
        val MILLISECONDS = Regex("(\\d+)(\\.\\d*)?")

        val MACRO_NAME = Regex("[A-Za-z_][A-Za-z0-9_]*")
    }
}
