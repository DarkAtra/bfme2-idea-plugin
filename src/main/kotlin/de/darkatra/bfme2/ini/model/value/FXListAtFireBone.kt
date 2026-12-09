package de.darkatra.bfme2.ini.model.value

import de.darkatra.bfme2.ini.model.common.SageIniValueType
import de.darkatra.bfme2.ini.model.common.SageIniValueType.ReferenceValue
import de.darkatra.bfme2.ini.model.common.SageIniValueType.StringValue
import de.darkatra.bfme2.ini.model.common.SageIniValueType.StructValue
import de.darkatra.bfme2.ini.model.`object`.FXList

/**
 * The `FXList` of a burning object, optionally at a bone, e.g. `FX:FX_ForgeChimneySmoke BONE:FireSmall01`.
 */
data class FXListAtFireBone(
    val fx: SageReference<FXList>? = null,
    val bone: String = "",
) {

    companion object {

        val type: SageIniValueType<FXListAtFireBone> = StructValue("FXListAtFireBone") {
            component("FX", ReferenceValue<FXList> { listOf(FXList) }) { it.fx }
            component("Bone", StringValue) { it.bone }
        }
    }
}
