package de.darkatra.bfme2.ini.validation

import com.intellij.openapi.util.io.FileUtil
import com.intellij.testFramework.IndexingTestUtil
import com.intellij.testFramework.fixtures.LightPlatformCodeInsightFixture4TestCase
import de.darkatra.bfme2.ini.declarations.SageEngineIniAssets
import de.darkatra.bfme2.ini.settings.SageEngineIniSettings
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File

class SageEngineIniUnresolvedAssetInspectionTest : LightPlatformCodeInsightFixture4TestCase() {

    private var gameDirectory: File? = null

    @After
    fun resetAdditionalSourceDirectories() {
        SageEngineIniSettings.getInstance(project).updateAdditionalSourceDirectories(emptyList())
        gameDirectory?.let { FileUtil.delete(it) }
    }

    @Test
    fun `should report models and sound files that neither the project nor the archives of additional directories contain`() {

        val directory = FileUtil.createTempDirectory("sage-engine-ini-game", null).also { gameDirectory = it }
        File(directory, "W3D.big").writeBytes(archive("art\\w3d\\hu\\huelvnwar_skn.w3d", "art\\w3d\\hu\\huelvnwar_atka.w3d"))
        SageEngineIniSettings.getInstance(project).updateAdditionalSourceDirectories(listOf(directory.path))
        IndexingTestUtil.waitUntilIndexesAreReady(project)
        myFixture.addFileToProject("data/audio/sounds/guelvenwarriorselect.wav", "")
        myFixture.enableInspections(SageEngineIniUnresolvedAssetInspection())
        myFixture.configureByText(
            "object.ini",
            """
            Object ElvenWarrior
                Draw = W3DScriptedModelDraw ModuleTag_01
                    DefaultModelConditionState
                        Model = HUElvnWar_SKN
                    End
                    ModelConditionState = DAMAGED
                        Model = <warning descr="Model 'HUElvnWar_SKM' doesn't exist in the project, the additional directories or their archives">HUElvnWar_SKM</warning>
                    End
                    ModelConditionState = REALLYDAMAGED
                        Model = None
                    End
                    AnimationState = ATTACKING
                        Animation = ATKA
                            AnimationName = HUElvnWar_SKL.HUElvnWar_ATKA
                        End
                        Animation = IDLA
                            AnimationName = #(MODEL)_M_IDLA
                        End
                        Animation = ATKX
                            AnimationName = <warning descr="Model 'HUElvnWar_SKL.HUElvnWar_ATKX' doesn't exist in the project, the additional directories or their archives">HUElvnWar_SKL.HUElvnWar_ATKX</warning>
                        End
                    End
                End
            End
            AudioEvent ElvenWarriorSelect
                Sounds = GUElvenWarriorSelect <warning descr="Sound file 'GUElvenWarriorSelecz' doesn't exist in the project, the additional directories or their archives">GUElvenWarriorSelecz</warning>
            End
            """.trimIndent()
        )

        myFixture.checkHighlighting(true, false, false)
    }

    @Test
    fun `should read the file names of the archives that aren't cut off`() {

        val directory = FileUtil.createTempDirectory("sage-engine-ini-game", null).also { gameDirectory = it }
        File(directory, "W3D.big").writeBytes(archive("art\\w3d\\hu\\huelvnwar_skn.w3d", "data\\audio\\sounds\\guelvenwarriorselect.wav"))
        File(directory, "Cut.big").writeBytes(archive("art\\w3d\\hu\\huelvnwar_atka.w3d").let { it.copyOf(it.size - 3) })
        SageEngineIniSettings.getInstance(project).updateAdditionalSourceDirectories(listOf(directory.path))
        IndexingTestUtil.waitUntilIndexesAreReady(project)

        val assets = SageEngineIniAssets.of(project)

        assertThat(assets.hasArchives).isTrue()
        assertThat(assets.models).containsExactly("huelvnwar_skn")
        assertThat(assets.sounds).containsExactly("guelvenwarriorselect")
    }

    private fun archive(vararg names: String): ByteArray {
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { output ->
            output.writeBytes("BIGF")
            output.writeInt(0)
            output.writeInt(names.size)
            output.writeInt(16 + names.sumOf { 9 + it.length })
            names.forEach { name ->
                output.writeInt(0)
                output.writeInt(0)
                output.writeBytes(name)
                output.writeByte(0)
            }
        }
        return bytes.toByteArray()
    }
}
