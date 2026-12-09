package de.darkatra.bfme2.ini.validation

import com.intellij.testFramework.fixtures.LightPlatformCodeInsightFixture4TestCase
import de.darkatra.bfme2.ini.declarations.SageEngineIniAssets
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream

class SageEngineIniUnresolvedAssetInspectionTest : LightPlatformCodeInsightFixture4TestCase() {

    @Test
    fun `should report models and sound files that neither the project nor its archives contain`() {

        myFixture.addFileToProject("game/W3D.big", String(archive("art\\w3d\\hu\\huelvnwar_skn.w3d", "art\\w3d\\hu\\huelvnwar_atka.w3d"), Charsets.ISO_8859_1))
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
    fun `should read the file names of archives`() {

        val names = SageEngineIniAssets.archivedNames(DataInputStream(ByteArrayInputStream(archive("data\\ini\\object.ini", "art\\w3d\\a.w3d"))))

        assertThat(names).containsExactly("data\\ini\\object.ini", "art\\w3d\\a.w3d")
    }

    private fun archive(vararg names: String): ByteArray {
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { output ->
            output.writeBytes("BIGF")
            output.writeInt(0)
            output.writeInt(names.size)
            output.writeInt(0)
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
