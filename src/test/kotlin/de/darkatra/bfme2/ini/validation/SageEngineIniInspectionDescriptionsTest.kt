package de.darkatra.bfme2.ini.validation

import com.intellij.codeInspection.LocalInspectionEP
import com.intellij.testFramework.fixtures.LightPlatformCodeInsightFixture4TestCase
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class SageEngineIniInspectionDescriptionsTest : LightPlatformCodeInsightFixture4TestCase() {

    @Test
    fun `should have a description for every inspection`() {

        val shortNames = LocalInspectionEP.LOCAL_INSPECTION.extensionList
            .filter { it.implementationClass.startsWith("de.darkatra.bfme2.") }
            .map { it.getShortName() }

        assertThat(shortNames).isNotEmpty
        assertThat(shortNames.filter { javaClass.classLoader.getResource("inspectionDescriptions/$it.html") == null }).isEmpty()
    }
}
