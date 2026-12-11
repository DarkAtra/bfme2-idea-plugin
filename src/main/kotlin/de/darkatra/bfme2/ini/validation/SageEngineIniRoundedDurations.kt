package de.darkatra.bfme2.ini.validation

/**
 * The properties of each block and module whose milliseconds the engine converts to whole logic frames of 200 ms while parsing, rounding
 * up (`INI::parseDurationUnsignedInt` and its variants compute `ceil(ms * 0.005f)`). Taken from the field tables of the RotWK 2.01 engine.
 * Properties read with `INI::parseDurationReal` keep fractions of a frame and are left out, e.g. the `TimeForFullHeal` of a
 * `GarrisonContain`.
 */
internal object SageEngineIniRoundedDurations {

    private val propertiesByOwner: Map<String, Set<String>> = listOf(
        setOf("AIData") to
            setOf("ForceIdleMSEC", "GuardChaseUnitsDuration", "GuardEnemyReturnScanRate", "GuardEnemyScanRate"),
        setOf(
            "AIUpdateInterface", "AnimalAIUpdate", "AssaultTransportAIUpdate", "DozerAIUpdate", "GiantBirdAIUpdate", "HordeAIUpdate",
            "HordeWorkerAIUpdate", "SiegeAIUpdate", "TransportAIUpdate", "WanderAIUpdate"
        ) to
            setOf(
                "BurningDeathTime", "MaxCowerTime", "MinCowerTime", "MoodAttackCheckRate", "RampageTime", "TimeToEjectPassengersOnRampage"
            ),
        setOf("AODHordeContain") to
            setOf(
                "BackUpMaxDelayTime", "BackUpMinDelayTime", "DoorOpenTime", "ExitDelay", "FlankedDelay", "FlankedDuration",
                "LargeUnitTimeout", "ModifierRequiredTime", "ThrowOutPassengersDelay"
            ),
        setOf(
            "ActivateModuleSpecialPower", "ArrowStormUpdate", "CurseSpecialPower", "DominateEnemySpecialPower",
            "EvacuateGarrisonSpecialPower", "FellBeastSwoopPower", "FlingPassengerSpecialAbilityUpdate", "GiveOrRestoreUpgradeSpecialPower",
            "GiveUpgradeUpdate", "LevelGrantSpecialPower", "ModelConditionSpecialAbilityUpdate", "ReplaceObjectUpdate",
            "SpecialAbilityUpdate", "SpecialDisguiseUpdate", "StoreObjectsSpecialPower", "SummonReplacementSpecialAbilityUpdate",
            "TeleportToCasterSpecialPower", "ToggleDeploySpecialAbilityUpdate", "ToggleHiddenSpecialAbilityUpdate",
            "ToggleMountedSpecialAbilityUpdate", "UnleashSpecialPower", "WoundArrowUpdate"
        ) to
            setOf(
                "AttributeModifierDuration", "EffectDuration", "FreezeAfterTriggerDuration", "PackTime", "ParalyzeDurationWhenAborted",
                "ParalyzeDurationWhenCompleted", "PersistentPrepTime", "PreTriggerUnstealthTime", "PreparationTime", "UnpackTime"
            ),
        setOf(
            "ActiveBody", "DetachableRiderBody", "HighlanderBody", "ImmortalBody", "OathbreakerBody", "PorcupineFormationBodyModule",
            "RespawnBody", "StructureBody", "SymbioticStructuresBody"
        ) to
            setOf("EnteringDamagedTransitionTime", "EnteringReallyDamagedTransitionTime", "RecoveryTime"),
        setOf("AddEmotion", "EmotionNugget") to
            setOf(
                "AILockDuration", "AttributeDuration", "AttributeStartDelay", "Duration", "InactiveDuration", "InactiveDurationSameObject",
                "InactiveDurationSameType"
            ),
        setOf("AddModule", "ChildObject", "InheritableModule", "Object", "ObjectReskin", "ReplaceModule") to
            setOf("EngagedStateTimeout", "EvaEventSecondDamageFarFromFirstTimeoutMS", "OcclusionDelay", "VoiceAttackChargeTimeout"),
        setOf("AnimatingPart", "DamageFieldNugget", "ModifierList", "ParalyzeNugget", "WeaponModeSpecialPowerUpdate") to
            setOf("Duration"),
        setOf("Animation2D") to
            setOf("AnimationDelay"),
        setOf("AttributeModifierAuraUpdate") to
            setOf("RefreshDelay"),
        setOf("AudioLoopUpgrade") to
            setOf("KillAfterMS"),
        setOf("AudioSettings") to
            setOf("MinDelayBetweenEnterStateVoiceMS"),
        setOf("AutoDepositUpdate") to
            setOf("DepositTiming"),
        setOf("AutoFindHealingUpdate", "CommandButtonHuntUpdate", "DemoTrapUpdate") to
            setOf("ScanRate"),
        setOf("AutoHealBehavior") to
            setOf("HealingDelay", "StartHealingDelay"),
        setOf("AutoPickUpUpdate", "BoredUpdate", "EatObjectEntry") to
            setOf("ScanDelayTime"),
        setOf("BannerCarrierUpdate") to
            setOf("DiedRespawnTime", "IdleSpawnRate", "MeleeFreeBannerReSpawnTime", "MeleeFreeUnitSpawnTime"),
        setOf("BattlePlanUpdate") to
            setOf(
                "BattlePlanChangeParalyzeTime", "BombardmentPlanAnimationTime", "HoldTheLinePlanAnimationTime",
                "SearchAndDestroyPlanAnimationTime", "TransitionIdleTime"
            ),
        setOf("BeaconClientUpdate") to
            setOf("RadarPulseDuration", "RadarPulseFrequency"),
        setOf("BezierProjectileBehavior") to
            setOf("FinalStuckTime", "PostLandingStateTime", "PreLandingStateTime"),
        setOf("BuffNugget") to
            setOf("BuffLifeTime"),
        setOf("CallHelpOnDamage") to
            setOf("CallDelay"),
        setOf(
            "CashHackSpecialPower", "CloudBreakSpecialPower", "CombineHordeSpecialPower", "DarknessSpecialPower", "DefectorSpecialPower",
            "DevastateSpecialPower", "ElvenWoodSpecialPower", "FreezingRainSpecialPower", "GrabPassengerSpecialPower",
            "HordeDispatchSpecialPower", "ManTheWallsSpecialPower", "OCLSpecialPower", "PlayerHealSpecialPower",
            "PlayerUpgradeSpecialPower", "ProductionSpeedBonus", "RepairSpecialPower", "ScavengerSpecialPower", "SpecialPowerModule",
            "SpecialPowerTimerRefreshSpecialPower", "SplitHordeSpecialPower", "StopSpecialPower", "TaintSpecialPower",
            "UntamedAllegianceSpecialPower", "WeaponChangeSpecialPowerModule"
        ) to
            setOf("WeatherDuration"),
        setOf("CastleBehavior") to
            setOf("CrewPrepareInterval", "CrewPrepareTime"),
        setOf("CaveContain", "GarrisonContain", "OpenContain") to
            setOf("DoorOpenTime", "ModifierRequiredTime"),
        setOf(
            "CitadelSlaughterHordeContain", "HordeGarrisonContain", "ProductionQueueHordeContain", "SlaughterHordeContain", "TunnelContain"
        ) to
            setOf("DoorOpenTime", "ExitDelay", "ModifierRequiredTime"),
        setOf("CivilianSpawnUpdate") to
            setOf("SpawnDelayTime"),
        setOf("ClearanceTestingSlowDeathBehavior", "GiantBirdSlowDeathBehavior", "ShipSlowDeathBehavior", "SlowDeathBehavior") to
            setOf(
                "DecayBeginTime", "DestructionDelay", "DestructionDelayVariance", "FadeDelay", "FadeTime", "SinkDelay", "SinkDelayVariance"
            ),
        setOf("CreateDebris") to
            setOf("FadeTime", "MaxLifetime", "MinLifetime"),
        setOf("CreateObject") to
            setOf("FadeTime", "InvulnerableTime", "JustBuiltDuration", "MaxLifetime", "MinLifetime", "StartingBusyTime"),
        setOf("CritterEmitterUpdate") to
            setOf("ReloadTime"),
        setOf("DOTNugget") to
            setOf("DamageDuration", "DamageInterval", "DelayTime"),
        setOf("DamageFilteredCreateObjectDie") to
            setOf("PostFilterTriggeredDuration"),
        setOf("DamageNugget", "DelayedUpgrade", "FireLogicNugget", "FireWeaponWhenDeadBehavior", "MetaImpactNugget") to
            setOf("DelayTime"),
        setOf("DelayedDeathBody") to
            setOf("DelayedDeathTime", "EnteringDamagedTransitionTime", "EnteringReallyDamagedTransitionTime", "RecoveryTime"),
        setOf("DeletionUpdate", "LifetimeUpdate") to
            setOf("MaxLifetime", "MinLifetime"),
        setOf("DeployStyleAIUpdate") to
            setOf(
                "BurningDeathTime", "MaxCowerTime", "MinCowerTime", "MoodAttackCheckRate", "PackTime", "RampageTime",
                "TimeToEjectPassengersOnRampage", "UnpackTime"
            ),
        setOf("DestroyEnvironmentUpdate") to
            setOf("DestructionTime", "StartTime"),
        setOf("DualWeaponBehavior") to
            setOf("MinimumSwitchTime"),
        setOf("DynamicShroudClearingRangeUpdate") to
            setOf("ChangeInterval", "GrowDelay", "GrowInterval", "GrowTime", "ShrinkDelay", "ShrinkTime"),
        setOf("EmotionTrackerUpdate") to
            setOf("TauntAndPointUpdateDelay"),
        setOf("EntEnragedUpdate") to
            setOf("EnragedTime", "EnragedTransitionTime", "ScanDelayTime", "TimeUntilCanRageAgain"),
        setOf("EvaAnnounceClientCreate") to
            setOf("DelayBeforeAnnouncementMS"),
        setOf("EvacuateDamage") to
            setOf("TrackingTimeSpan"),
        setOf("FireSpreadUpdate") to
            setOf("MaxSpreadDelay", "MinSpreadDelay"),
        setOf("FireWeaponNugget") to
            setOf("FireDelay"),
        setOf("FlammableUpdate") to
            setOf("AflameDamageDelay", "AflameDuration", "BurnedDelay", "FlameDamageExpiration"),
        setOf("FreeLifeBody") to
            setOf("EnteringDamagedTransitionTime", "EnteringReallyDamagedTransitionTime", "FreeLifeTime", "RecoveryTime"),
        setOf("GameData") to
            setOf(
                "AdvancedTutorialMillisecondsAfterStartToStartFadeUp", "BaseRegenDelay", "BasicTutorialMillisecondsAfterStartToStartFadeUp",
                "BuilderFadeInTime", "BuilderFadeOutTime", "DefaultEngagedStateTimeout", "DefaultOcclusionDelay",
                "DefaultVoiceAttackChargeTimeout", "ReinvisibityDelay", "UnlookPersistDuration"
            ),
        setOf("GateOpenAndCloseBehavior", "GateProxyBehavior") to
            setOf("ResetTimeInMilliseconds", "TimeBeforePlayingClosedSound", "TimeBeforePlayingOpenSound"),
        setOf("GloriousChargeUpdate", "RousingSpeechUpdate") to
            setOf(
                "AttributeModifierDuration", "EffectDuration", "FreezeAfterTriggerDuration", "PackTime", "ParalyzeDurationWhenAborted",
                "ParalyzeDurationWhenCompleted", "PersistentPrepTime", "PreTriggerUnstealthTime", "PreparationTime", "SpeechDuration",
                "UnpackTime", "UpdateInterval"
            ),
        setOf("HealContain") to
            setOf("DoorOpenTime", "ModifierRequiredTime", "TimeForFullHeal"),
        setOf("HeightDieUpdate") to
            setOf("InitialDelay"),
        setOf("HeroModeSpecialAbilityUpdate") to
            setOf(
                "AttributeModifierDuration", "EffectDuration", "FreezeAfterTriggerDuration", "HeroEffectDuration", "PackTime",
                "ParalyzeDurationWhenAborted", "ParalyzeDurationWhenCompleted", "PersistentPrepTime", "PreTriggerUnstealthTime",
                "PreparationTime", "UnpackTime"
            ),
        setOf("HitReactionBehavior") to
            setOf("HitReactionLifeTimer1", "HitReactionLifeTimer2", "HitReactionLifeTimer3"),
        setOf("HordeContain", "HorseHordeContain") to
            setOf(
                "BackUpMaxDelayTime", "BackUpMinDelayTime", "DoorOpenTime", "ExitDelay", "FlankedDelay", "FlankedDuration",
                "ModifierRequiredTime", "ThrowOutPassengersDelay"
            ),
        setOf("HordeNotifyTargetsOfImminentProbableCrushingUpdate", "NotifyTargetsOfImminentProbableCrushingUpdate") to
            setOf("ScanAheadTimeMS", "TimeBetweenUpdatesMS"),
        setOf("HordeSiegeEngineContain", "HordeTransportContain", "SiegeEngineContain", "TransportContain") to
            setOf("DoorOpenTime", "ExitDelay", "ModifierRequiredTime", "ThrowOutPassengersDelay"),
        setOf("InvisibilitySpecialPower") to
            setOf("Duration", "WeatherDuration"),
        setOf("InvisibilityUpdate") to
            setOf("UpdatePeriod"),
        setOf("KeepObjectDie") to
            setOf("CollapsingTime"),
        setOf("LargeGroupAudioMap") to
            setOf("HandOffModeDuration"),
        setOf("LargeGroupAudioUpdate") to
            setOf("TimeBetweenUpdatesMin", "TimeBetweenUpdatesVariation"),
        setOf("LargeGroupBonusUpdate") to
            setOf("UpdateRate"),
        setOf("LightPulse") to
            setOf("DecreaseTime", "IncreaseTime"),
        setOf("Locomotor") to
            setOf("Acceleration", "Braking", "TurnTime", "TurnTimeDamaged"),
        setOf("MeleeBehavior") to
            setOf("DelayRandomActivateMax", "DelayRandomActivateMin", "DelayUntilIdle"),
        setOf("MiscEvaData") to
            setOf("EnemyCampDestroyedDamageTimeoutMS", "FriendlyCampDestroyedDamageTimeoutMS", "MaxMillisecondsToKeepJumpToEvents"),
        setOf("MissileUpdate") to
            setOf("FinalStuckTime", "FuelLifetime", "IgnitionDelay", "PostLandingStateTime", "PreLandingStateTime"),
        setOf("Mission") to
            setOf("MillisecondsAfterStartToStartFadeUp"),
        setOf("MonsterDockUpdate") to
            setOf("DockedAnimationTime"),
        setOf("NewEvaEvent", "PredefinedEvaEvent") to
            setOf("MillisecondsToWaitBeforePlaying"),
        setOf("OCLUpdate") to
            setOf("MaxDelay", "MinDelay"),
        setOf("OathbreakersFadeAwayBehavior") to
            setOf("FadeOutTime"),
        setOf("ObjectCreationUpgrade") to
            setOf("Delay"),
        setOf("OneRingPenaltyUpdate") to
            setOf("RingTimeBeforeSpawning", "TimeFrozenFromPenalty", "TimeRingPowerSuppressed", "TimeSpentRoamingAround"),
        setOf("PassiveAreaEffectBehavior") to
            setOf("PingDelay"),
        setOf("PhysicsBehavior") to
            setOf("ShockStandingTime", "ShockStunnedTimeHigh", "ShockStunnedTimeLow"),
        setOf("PoisonedBehavior") to
            setOf("PoisonDamageInterval", "PoisonDuration"),
        setOf("ProductionUpdate") to
            setOf(
                "ConstructionCompleteDuration", "DoorCloseTime", "DoorOpeningTime", "DoorWaitOpenTime", "SpecialPrepModelconditionTime",
                "UnitInvulnerableTime"
            ),
        setOf("PropagandaTowerBehavior") to
            setOf("DelayBetweenUpdates"),
        setOf("QueueProductionExitUpdate") to
            setOf("ExitDelay"),
        setOf("RadiateFearUpdate") to
            setOf("EmotionPulseInterval"),
        setOf("RainOfFireUpdate") to
            setOf("DarknessFadeTime", "StartRainTime"),
        setOf("ReplenishUnitsBehavior") to
            setOf("ReplenishDelay"),
        setOf("RespawnUpdate") to
            setOf("DeathAnimationTime", "InitialSpawnAnimationTime", "RespawnAnimationTime"),
        setOf("RiderChangeContain") to
            setOf("DoorOpenTime", "ExitDelay", "ModifierRequiredTime", "ScuttleDelay", "ThrowOutPassengersDelay"),
        setOf("RubbleRiseUpdate") to
            setOf("MaxBurstDelay", "MaxRubbleRiseDelay", "MinBurstDelay", "MinRubbleRiseDelay"),
        setOf("ScaleWallSpecialAbilityUpdate") to
            setOf(
                "AttributeModifierDuration", "DelayAtFootOfWall", "EffectDuration", "FreezeAfterTriggerDuration", "PackTime",
                "ParalyzeDurationWhenAborted", "ParalyzeDurationWhenCompleted", "PersistentPrepTime", "PreTriggerUnstealthTime",
                "PreparationTime", "UnpackTime"
            ),
        setOf("ScoredKillEvaAnnouncer") to
            setOf("MaximumTimeForAnnouncementMS"),
        setOf("SiegeDeploySpecialPower") to
            setOf("LowerDelay", "RaiseDelay"),
        setOf("SlavedUpdate") to
            setOf("FadeTime", "RepairMaxReadyTime", "RepairMaxWeldTime", "RepairMinReadyTime", "RepairMinWeldTime"),
        setOf("SpawnBehavior") to
            setOf("SpawnReplaceDelay"),
        setOf("SpecialEnemySenseUpdate") to
            setOf("ScanInterval"),
        setOf("SpecialModelConditionNugget") to
            setOf("ModelConditionDuration"),
        setOf("SpecialPower") to
            setOf("DetectionTime", "ReloadTime", "ViewObjectDuration"),
        setOf("StealthDetectorUpdate") to
            setOf("DetectionRate"),
        setOf("StealthUpdate") to
            setOf(
                "DisguiseRevealTransitionTime", "DisguiseTransitionTime", "OneRingDelayOff", "OneRingDelayOn", "PulseFrequency",
                "RingAnimTimeOff", "RingAnimTimeOn", "RingDelayAfterRemoving", "StealthDelay"
            ),
        setOf("StructureCollapseUpdate") to
            setOf("MaxBurstDelay", "MaxCollapseDelay", "MinBurstDelay", "MinCollapseDelay"),
        setOf("StructureToppleUpdate") to
            setOf("MaxToppleBurstDelay", "MaxToppleDelay", "MinToppleBurstDelay", "MinToppleDelay"),
        setOf("SupplyTruckAIUpdate", "WorkerAIUpdate") to
            setOf(
                "BurningDeathTime", "HarvestActionTime", "HarvestPreparationTime", "MaxCowerTime", "MinCowerTime", "MoodAttackCheckRate",
                "RampageTime", "SupplyCenterActionDelay", "SupplyWarehouseActionDelay", "TimeToEjectPassengersOnRampage"
            ),
        setOf("SupplyWarehouseCripplingBehavior") to
            setOf("SelfHealDelay", "SelfHealSupression"),
        setOf("TeleportSpecialAbilityUpdate", "WeaponFireSpecialAbilityUpdate") to
            setOf(
                "AttributeModifierDuration", "BusyForDuration", "EffectDuration", "FreezeAfterTriggerDuration", "PackTime",
                "ParalyzeDurationWhenAborted", "ParalyzeDurationWhenCompleted", "PersistentPrepTime", "PreTriggerUnstealthTime",
                "PreparationTime", "UnpackTime"
            ),
        setOf("TemporarilyDefectUpdate") to
            setOf("DefectDuration"),
        setOf("TerrainResourceBehavior") to
            setOf("IncomeInterval"),
        setOf("Turret", "TurretAIData") to
            setOf("MaxIdleScanInterval", "MinIdleScanInterval", "RecenterTime"),
        setOf(
            "W3DHordeModelDraw", "W3DQuadrupedDraw", "W3DSailModelDraw", "W3DScriptedModelDraw", "W3DSupplyDraw", "W3DTankDraw",
            "W3DTruckDraw"
        ) to
            setOf("BirthFadeTime"),
        setOf("W3DLaserDraw") to
            setOf("FadeLifetime", "MaxIntensityLifetime"),
        setOf("W3DTreeDraw") to
            setOf("MorphTime", "MoveInwardTime", "MoveOutwardTime", "SinkTime"),
        setOf("Weapon") to
            setOf(
                "AutoReloadWhenIdle", "ClipReloadTime", "ContinuousFireCoast", "DelayBetweenShots", "FireSoundLoopTime", "FiringDuration",
                "HoldAfterFiringDelay", "IdleAfterFiringDelay", "PreAttackDelay", "PreAttackRandomAmount", "SuspendFXDelay"
            ),
        setOf("WeaponSetSpecialAbilityUpdate") to
            setOf(
                "AttributeModifierDuration", "EffectDuration", "FreezeAfterTriggerDuration", "PackTime", "ParalyzeDurationWhenAborted",
                "ParalyzeDurationWhenCompleted", "PersistentPrepTime", "PreTriggerUnstealthTime", "PreparationTime", "UnpackTime",
                "WeaponsetEffectDuration"
            ),
    ).flatMap { (owners, properties) -> owners.map { it to properties } }.toMap()

    fun isRounded(owner: String, property: String): Boolean {
        return propertiesByOwner[owner]?.contains(property) == true
    }
}
