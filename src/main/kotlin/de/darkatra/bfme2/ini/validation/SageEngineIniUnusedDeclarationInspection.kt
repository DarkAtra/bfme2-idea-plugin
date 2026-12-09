package de.darkatra.bfme2.ini.validation

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import de.darkatra.bfme2.ini.declarations.SageEngineIniDeclarationLookup
import de.darkatra.bfme2.ini.psi.SageEngineIniBlock

/**
 * Reports declarations that no INI file of the project or the additional directories references. Only kinds that maps, scripts and the
 * engine itself don't reference by name are checked, e.g. weapons, but not objects or upgrades. The few names that the engine uses, e.g. the
 * `NonCommand_Options` button, are never reported.
 */
class SageEngineIniUnusedDeclarationInspection : LocalInspectionTool() {

    private val kinds = setOf("Weapon", "Armor", "FXList", "ObjectCreationList", "Locomotor", "CommandButton", "CommandSet", "ModifierList")

    // the names that occur as strings in the vanilla lotrbfme2ep1.exe, e.g. the buttons of the control bar
    private val engineReferencedNames = setOf(
        "Command_CancelConstruction",
        "Command_Evacuate_Contested",
        "Command_PlaceBeacon",
        "Command_SpecialAbilityNoPowerDummy",
        "Command_StructureExit",
        "GloriousCharge",
        "NonCommand_Beacon",
        "NonCommand_BriefingHistory",
        "NonCommand_CommandPoints",
        "NonCommand_CommandPointsLivingWorld",
        "NonCommand_Communicator",
        "NonCommand_EvilPlayerExperience",
        "NonCommand_GoodPlayerExperience",
        "NonCommand_IdleWorker",
        "NonCommand_MaxEvenstarPower",
        "NonCommand_MaxRingPower",
        "NonCommand_Messenger",
        "NonCommand_MultiplayerOptions",
        "NonCommand_Objectives",
        "NonCommand_ObserveNextPlayer",
        "NonCommand_ObservePriorPlayer",
        "NonCommand_Options",
        "NonCommand_PlayerStatus",
        "NonCommand_ResourceMultiplier",
        "NonCommand_Resources",
        "NonCommand_SelectAllHeroes",
        "NonCommand_SelectNearestBuilder",
        "NonCommand_UpDown",
        "SpellBookAnduril",
    ).map { it.lowercase() }.toSet()

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {

            override fun visitElement(element: PsiElement) {
                if (element !is SageEngineIniBlock || element.declarationKind !in kinds) {
                    return
                }

                val kind = element.declarationKind ?: return
                val name = element.name ?: return
                val nameIdentifier = element.nameIdentifier ?: return
                if (name.lowercase() !in engineReferencedNames && !SageEngineIniDeclarationLookup.hasUseSites(element.project, kind, name)) {
                    holder.registerProblem(nameIdentifier, "$kind '$name' is never used", ProblemHighlightType.LIKE_UNUSED_SYMBOL)
                }
            }
        }
    }
}
