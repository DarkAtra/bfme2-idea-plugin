package de.darkatra.bfme2.ini.declarations

import com.intellij.testFramework.IndexingTestUtil
import com.intellij.testFramework.fixtures.LightPlatformCodeInsightFixture4TestCase
import de.darkatra.bfme2.ini.settings.SageEngineIniSettings
import de.darkatra.bfme2.ini.validation.SageEngineIniUnresolvedAssetInspection
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/**
 * Reads the `.big` archives of the installed game, which aren't part of the repository: set `BFME2_GAME_DIRECTORIES` to the game folders
 * of BFME 2 and RotWK, separated by `File.pathSeparator`.
 */
class SageEngineIniGameAssetsTest : LightPlatformCodeInsightFixture4TestCase() {

    @After
    fun resetAdditionalSourceDirectories() {
        SageEngineIniSettings.getInstance(project).updateAdditionalSourceDirectories(emptyList())
    }

    @Test
    fun `should know the models and sounds of the game archives`() {

        val directories = System.getenv(GAME_DIRECTORIES_VARIABLE)?.split(File.pathSeparator)?.filter { it.isNotBlank() }.orEmpty()
        assumeTrue("$GAME_DIRECTORIES_VARIABLE isn't set", directories.isNotEmpty())

        SageEngineIniSettings.getInstance(project).updateAdditionalSourceDirectories(directories)
        IndexingTestUtil.waitUntilIndexesAreReady(project)

        val assets = SageEngineIniAssets.of(project)
        assertThat(assets.hasArchives).isTrue()
        assertThat(assets.models).hasSizeGreaterThan(10_000).contains("aicamp_skn")
        assertThat(assets.sounds).hasSizeGreaterThan(10_000)

        myFixture.enableInspections(SageEngineIniUnresolvedAssetInspection())
        myFixture.configureByText(
            "object.ini",
            """
            Object AICamp
                Draw = W3DScriptedModelDraw ModuleTag_01
                    DefaultModelConditionState
                        Model = AICamp_SKN
                    End
                    ModelConditionState = DAMAGED
                        Model = <warning descr="Model 'AICamp_SKM' doesn't exist in the project, the additional directories or their archives">AICamp_SKM</warning>
                    End
                End
            End
            """.trimIndent()
        )
        myFixture.checkHighlighting(true, false, false)
    }

    private companion object {
        const val GAME_DIRECTORIES_VARIABLE = "BFME2_GAME_DIRECTORIES"
    }
}
