package de.darkatra.bfme2.ini.model.value

import de.darkatra.bfme2.ini.model.common.SageIniValueType
import de.darkatra.bfme2.ini.model.common.SageIniValueType.IntValue
import de.darkatra.bfme2.ini.model.common.SageIniValueType.ReferenceValue
import de.darkatra.bfme2.ini.model.common.SageIniValueType.StructValue
import de.darkatra.bfme2.ini.model.`object`.FXList

/**
 * An `FXList` played at a frame of an animation, e.g. `Frame:50 FireWhenSkipped Name: FX_TrollRightFootStep`.
 */
data class FXEvent(
    val frame: Int = 0,
    val fx: SageReference<FXList>? = null,
) {

    companion object {

        val type: SageIniValueType<FXEvent> = StructValue("FXEvent") {
            component("Frame", IntValue) { it.frame }
            component("Name", ReferenceValue<FXList> { listOf(FXList) }) { it.fx }
        }
    }
}
