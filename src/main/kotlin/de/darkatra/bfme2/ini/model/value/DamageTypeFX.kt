package de.darkatra.bfme2.ini.model.value

import de.darkatra.bfme2.ini.model.common.SageIniValueType
import de.darkatra.bfme2.ini.model.common.SageIniValueType.ReferenceValue
import de.darkatra.bfme2.ini.model.common.SageIniValueType.StructValue
import de.darkatra.bfme2.ini.model.`object`.FXList

/**
 * The `FXList` of a damage type in a `DamageFX`, e.g. `MajorFX = ARMOR_PIERCING FX_DamageMajorArmorPiercing`.
 */
data class DamageTypeFX(
    val damageType: Untyped? = null,
    val fx: SageReference<FXList>? = null,
) {

    companion object {

        val type: SageIniValueType<DamageTypeFX> = StructValue("DamageTypeFX") {
            component("DamageType", Untyped.type) { it.damageType }
            component("FX", ReferenceValue<FXList> { listOf(FXList) }) { it.fx }
        }
    }
}
