package de.darkatra.bfme2.ini.validation

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import de.darkatra.bfme2.ini.declarations.SageEngineIniAssets
import de.darkatra.bfme2.ini.declarations.SageEngineIniMacros
import de.darkatra.bfme2.ini.declarations.SageEngineIniModelResolver
import de.darkatra.bfme2.ini.model.common.SageIniValueType
import de.darkatra.bfme2.ini.psi.SageEngineIniPropertyAssignment

/**
 * Reports models and sound files that neither the project nor the additional directories contain, loose or in their `.big` archives.
 * Nothing is reported without an archive, because the game's assets are packed. Textures aren't checked: the textures of a model can be
 * named differently from their files, and particle systems of the game name textures that no archive contains.
 */
class SageEngineIniUnresolvedAssetInspection : LocalInspectionTool() {

    // e.g. `AmbientStream` in `default/ambientstream.ini`
    private val placeholders = setOf("none", "nofilename")

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {

            override fun visitElement(element: PsiElement) {
                if (element !is SageEngineIniPropertyAssignment || element.hasExpressionValue()) {
                    return
                }

                val type = SageEngineIniModelResolver.property(element)?.type ?: return
                val (assetType, words) = when (type) {
                    is SageIniValueType.AssetValue<*> -> type to element.valueWords().take(1)
                    is SageIniValueType.ListValue<*> -> (type.element as? SageIniValueType.AssetValue<*> ?: return) to element.valueWords()
                    else -> return
                }
                val isModel = ".w3d" in assetType.extensions
                if (!isModel && ".wav" !in assetType.extensions) {
                    return
                }

                val assets = SageEngineIniAssets.of(element.project)
                if (!assets.hasArchives) {
                    return
                }

                words.forEach { word ->
                    val value = word.text.removeSurrounding("\"")
                    // Create-a-Hero fills in templates like `#(MODEL)_M_IDLA` at runtime
                    if (value.lowercase() in placeholders || value.any { it in ":#(" } || SageEngineIniMacros.isDefined(element.project, value)) {
                        return@forEach
                    }
                    val name = if (isModel) modelName(value) else soundName(value)
                    if (name !in (if (isModel) assets.models else assets.sounds)) {
                        val kind = if (isModel) "Model" else "Sound file"
                        holder.registerProblem(element, word.range, "$kind '$value' doesn't exist in the project, the additional directories or their archives")
                    }
                }
            }
        }
    }

    // `HUElvnWar_SKN`, or the animation `HUElvnWar_ATKA` of `HUElvnWar_SKL.HUElvnWar_ATKA`
    private fun modelName(value: String): String {
        val name = value.lowercase().removeSuffix(".w3d")
        return name.substringAfterLast('.')
    }

    private fun soundName(value: String): String {
        return value.substringAfterLast('\\').substringAfterLast('/').lowercase().removeSuffix(".wav").removeSuffix(".mp3")
    }
}
