package de.darkatra.bfme2.ini.model.`object`

import de.darkatra.bfme2.ini.model.common.SageBlockHeader
import de.darkatra.bfme2.ini.model.common.SageIniBlockDescriptor
import de.darkatra.bfme2.ini.model.common.SageIniName
import de.darkatra.bfme2.ini.model.common.SageIniObject
import de.darkatra.bfme2.ini.model.value.Opaque

data class FontSubstitution(
    val header: SageBlockHeader = SageBlockHeader(),
    @SageIniName("Size") val size: Opaque? = null,
) : SageIniObject {

    companion object : SageIniBlockDescriptor<FontSubstitution>(
        name = "FontSubstitution",
        tableKey = "fontsubstitutions",
        properties = {
            // e.g. `Size 8 = 12 "Omnia LT Std"`, a font size and its substitute
            property("Size", Opaque.type) { it.size }
        },
    )
}
