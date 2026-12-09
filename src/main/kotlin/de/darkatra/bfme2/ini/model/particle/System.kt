package de.darkatra.bfme2.ini.model.particle

import de.darkatra.bfme2.ini.model.common.SageBlockHeader
import de.darkatra.bfme2.ini.model.common.SageIniBlockDescriptor
import de.darkatra.bfme2.ini.model.common.SageIniName
import de.darkatra.bfme2.ini.model.common.SageIniValueType.BooleanValue
import de.darkatra.bfme2.ini.model.common.SageIniValueType.FloatValue
import de.darkatra.bfme2.ini.model.common.SageIniValueType.ReferenceValue
import de.darkatra.bfme2.ini.model.common.SageIniValueType.UnsignedIntValue
import de.darkatra.bfme2.ini.model.common.SageNestedAttribute
import de.darkatra.bfme2.ini.model.common.SageParticleSystem
import de.darkatra.bfme2.ini.model.`object`.FXParticleSystem
import de.darkatra.bfme2.ini.model.`object`.ParticleSystemDefinition
import de.darkatra.bfme2.ini.model.value.Coords
import de.darkatra.bfme2.ini.model.value.ParticleSystemType
import de.darkatra.bfme2.ini.model.value.RandomVariable
import de.darkatra.bfme2.ini.model.value.SageReference
import de.darkatra.bfme2.ini.model.value.TextureFile
import de.darkatra.bfme2.ini.model.value.Untyped

data class System(
    val header: SageBlockHeader = SageBlockHeader(),
    @SageIniName("Priority") val priority: Untyped? = null,
    @SageIniName("Shader") val shader: Untyped? = null,
    @SageIniName("Type") val type: ParticleSystemType? = null,
    @SageIniName("ParticleName") val particleName: TextureFile? = null,
    @SageIniName("SystemLifetime") val systemLifetime: UInt = 0u,
    @SageIniName("SortLevel") val sortLevel: UInt = 0u,
    @SageIniName("IsOneShot") val isOneShot: Boolean = false,
    @SageIniName("IsGroundAligned") val isGroundAligned: Boolean = false,
    @SageIniName("Lifetime") val lifetime: RandomVariable? = null,
    @SageIniName("Size") val size: RandomVariable? = null,
    @SageIniName("StartSizeRate") val startSizeRate: RandomVariable? = null,
    @SageIniName("BurstDelay") val burstDelay: RandomVariable? = null,
    @SageIniName("BurstCount") val burstCount: RandomVariable? = null,
    @SageIniName("InitialDelay") val initialDelay: RandomVariable? = null,
    @SageIniName("Gravity") val gravity: Double = 0.0,
    @SageIniName("IsEmitAboveGroundOnly") val isEmitAboveGroundOnly: Boolean = false,
    @SageIniName("IsParticleUpTowardsEmitter") val isParticleUpTowardsEmitter: Boolean = false,
    @SageIniName("UseMaximumHeight") val useMaximumHeight: Boolean = false,
    @SageIniName("ShroudEmitter") val shroudEmitter: Boolean = false,
    @SageIniName("PerParticleAttachedSystem") val perParticleAttachedSystem: SageReference<SageParticleSystem>? = null,
    @SageIniName("SlaveSystem") val slaveSystem: SageReference<SageParticleSystem>? = null,
    @SageIniName("SlavePosOffset") val slavePosOffset: Coords? = null,
) : SageNestedAttribute {

    companion object : SageIniBlockDescriptor<System>(
        name = "System",
        keyedByLabel = true,
        properties = {
            property("Priority", Untyped.type) { it.priority }
            property("Shader", Untyped.type) { it.shader }
            property("Type", ParticleSystemType.type) { it.type }
            property("ParticleName", TextureFile.type) { it.particleName }
            property("SystemLifetime", UnsignedIntValue) { it.systemLifetime }
            property("SortLevel", UnsignedIntValue) { it.sortLevel }
            property("IsOneShot", BooleanValue) { it.isOneShot }
            property("IsGroundAligned", BooleanValue) { it.isGroundAligned }
            property("Lifetime", RandomVariable.type) { it.lifetime }
            property("Size", RandomVariable.type) { it.size }
            property("StartSizeRate", RandomVariable.type) { it.startSizeRate }
            property("BurstDelay", RandomVariable.type) { it.burstDelay }
            property("BurstCount", RandomVariable.type) { it.burstCount }
            property("InitialDelay", RandomVariable.type) { it.initialDelay }
            property("Gravity", FloatValue) { it.gravity }
            property("IsEmitAboveGroundOnly", BooleanValue) { it.isEmitAboveGroundOnly }
            property("IsParticleUpTowardsEmitter", BooleanValue) { it.isParticleUpTowardsEmitter }
            property("UseMaximumHeight", BooleanValue) { it.useMaximumHeight }
            property("ShroudEmitter", BooleanValue) { it.shroudEmitter }
            property("PerParticleAttachedSystem", ReferenceValue<SageParticleSystem> { listOf(FXParticleSystem, ParticleSystemDefinition) }) { it.perParticleAttachedSystem }
            property("SlaveSystem", ReferenceValue<SageParticleSystem> { listOf(FXParticleSystem, ParticleSystemDefinition) }) { it.slaveSystem }
            property("SlavePosOffset", Coords.type) { it.slavePosOffset }
        },
    )
}
