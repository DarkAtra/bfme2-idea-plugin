package de.darkatra.bfme2.ini.validation

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import de.darkatra.bfme2.ini.psi.SageEngineIniBlock
import de.darkatra.bfme2.ini.psi.SageEngineIniPropertyAssignment

/**
 * Reports command buttons that lack what their command needs, e.g. a `Command = SPECIAL_POWER` without a `SpecialPower`. The type of
 * the upgrade of an upgrade button isn't checked: Age of the Ring, which runs on the stock engine, uses player upgrades for `OBJECT_UPGRADE`.
 */
class SageEngineIniIncompleteCommandButtonInspection : LocalInspectionTool() {

    // only commands that every button of the base game and AotR declares the property for
    private val requiredProperties = mapOf(
        "SPECIAL_POWER" to "SpecialPower",
        "SPECIAL_POWER_TOGGLE" to "SpecialPower",
        "SPELL_BOOK" to "SpecialPower",
        "OBJECT_UPGRADE" to "Upgrade",
        "PLAYER_UPGRADE" to "Upgrade",
        "CASTLE_UPGRADE" to "Upgrade",
        "UNIT_BUILD" to "Object",
        "DOZER_CONSTRUCT" to "Object",
        "FOUNDATION_CONSTRUCT" to "Object",
        "CASTLE_UNPACK_EXPLICIT_OBJECT" to "Object",
    )

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {

            override fun visitElement(element: PsiElement) {
                if (element !is SageEngineIniBlock || element.declarationKind != "CommandButton") {
                    return
                }

                val assignments = element.children.filterIsInstance<SageEngineIniPropertyAssignment>().associateBy { it.propertyName }
                val commandAssignment = assignments["Command"] ?: return
                val command = commandAssignment.valueWords().firstOrNull() ?: return
                val requiredProperty = requiredProperties[command.text.uppercase()] ?: return

                if (assignments[requiredProperty] == null) {
                    holder.registerProblem(commandAssignment, command.range, "'${command.text}' needs the property '$requiredProperty'")
                }
            }
        }
    }
}
