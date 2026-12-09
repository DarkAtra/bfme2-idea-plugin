package de.darkatra.bfme2.ini.validation

import com.intellij.testFramework.fixtures.LightPlatformCodeInsightFixture4TestCase
import de.darkatra.bfme2.ini.declarations.SageEngineIniStringTable
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

class SageEngineIniUnresolvedStringLabelInspectionTest : LightPlatformCodeInsightFixture4TestCase() {

    @Test
    fun `should report labels that no string table contains`() {

        myFixture.addFileToProject(
            "data/lotr.str",
            """
            // String file for Lord of the Rings
            OBJECT:ElvenMallornTree
            "Mallorn Tree"
            END

            CONTROLBAR:ConstructElvenWarrior
            "Recruit &Warriors"
            END
            """.trimIndent()
        )
        myFixture.addFileToProject("lang/lotr.csf", String(csf("Upgrade:ElvenArrows"), Charsets.ISO_8859_1))
        myFixture.enableInspections(SageEngineIniUnresolvedStringLabelInspection())
        myFixture.configureByText(
            "object.ini",
            """
            Object ElvenMallornTree
                DisplayName = object:elvenmallorntree
                Description = <warning descr="String label 'OBJECT:ElvenMallornTre' doesn't exist in any string table">OBJECT:ElvenMallornTre</warning>
            End
            CommandButton Command_ConstructElvenWarrior
                TextLabel = CONTROLBAR:ConstructElvenWarrior
                DescriptLabel = <warning descr="String label 'CONTROLBAR:Missing' doesn't exist in any string table">CONTROLBAR:Missing</warning>
            End
            Upgrade Upgrade_ElvenArrows
                DisplayName = UPGRADE:ElvenArrows
            End
            """.trimIndent()
        )

        myFixture.checkHighlighting(true, false, false)
    }

    @Test
    fun `should read the labels of binary string tables`() {

        assertThat(SageEngineIniStringTable.csfLabels(csf("OBJECT:ElvenMallornTree", "CONTROLBAR:Missing"))).containsExactly(
            "OBJECT:ElvenMallornTree",
            "CONTROLBAR:Missing"
        )
    }

    // every label gets a plain and a wide string with an extra value, to check that both are skipped
    private fun csf(vararg labels: String): ByteArray {
        val output = ByteArrayOutputStream()
        fun int(value: Int) = output.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(value).array())
        fun ascii(value: String) = output.write(value.toByteArray(Charsets.ISO_8859_1))

        ascii(" FSC")
        int(3)
        int(labels.size)
        int(labels.size * 2)
        int(0)
        int(0)
        labels.forEach { label ->
            ascii(" LBL")
            int(2)
            int(label.length)
            ascii(label)
            ascii(" RTS")
            int(2)
            output.write(ByteArray(4))
            ascii("WRTS")
            int(1)
            output.write(ByteArray(2))
            int(3)
            ascii("abc")
        }
        return output.toByteArray()
    }
}
