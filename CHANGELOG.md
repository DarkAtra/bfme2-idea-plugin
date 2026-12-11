<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# Bfme2-idea-plugin Changelog

## Unreleased

### Added

- Durations that the engine rounds up to whole logic frames of 200 ms are reported, e.g. `PreAttackDelay = 585`, which behaves like
  `600`, also when the value is a macro, with quick fixes that round the value up or down

## `1.0.5`

### Added

- Values the engine ignores are reported, e.g. `IsGrantable = Yes SCIENCE_EyeofSauron` or a comment without `;` after a single value
- Ranges whose low value is greater than their high value are reported, e.g. `BurstDelay = 20 15`, as are minimum properties that are
  greater than their maximum, e.g. `MinWeaponSpeed = 121` and `MaxWeaponSpeed = 100`
- Quick fixes that turn ignored values into a comment and swap the values of inverted ranges
- Condition and animation states of a draw module with the same conditions as an earlier state are reported, as are weapon and armor
  sets of an object with the same `Conditions` as an earlier set
- Damage types of an `Armor` that a later line overrides are reported, with a quick fix that removes them
- Weapons, armors, FX lists, object creation lists, locomotors, command buttons, command sets and modifier lists that nothing references are
  reported as unused
- Models and sound files that neither the project nor the additional directories contain are reported, including the files of their `.big`
  archives, e.g. of the game folders
- Draw scripts that start a transition or compare the previous state with a name that the draw module doesn't declare are reported
- String labels, e.g. `DisplayName = OBJECT:ElvenMallornTree`, that none of the `.str` and `.csf` string tables of the project and the
  additional directories contain are reported
- Flags that are listed more than once in the same value or both added and removed are reported, with a quick fix for repeated flags
- Command buttons that lack what their command needs are reported, e.g. a `Command = SPECIAL_POWER` without a `SpecialPower` or with a
  special power that no module uses as its `SpecialPowerTemplate`
- A `ChildObject` or `ObjectReskin` whose parent is only declared further down in the same file is reported

### Fixed

- `PlayerPositions` of an `AIBase` and `ModelCondition` of a `ModifierList` accept several values, like the engine
- The delays, counts, lifetimes and sizes of the `System` in an `FXParticleSystem` are read as ranges, and the `Size` substitutions of a
  `FontSubstitution` are accepted
- `CommandSet` slots outside of 1 to 33, which the engine doesn't know, are reported as unknown properties
- The `FXList`s of `FXEvent`s, of `MajorFX` and `MinorFX` in a `DamageFX` and of a `FireFXList` are references, also when the name
  follows its key as a separate word, e.g. `Name: FX_TrollRightFootStep`, and quoted references are found
- `Model` of draw states, `AnimationName` of animations and `Sounds`, `Attack` and `Decay` of audio events are read as model and sound files

## `1.0.4`

### Changed

- update plugin org.jetbrains.kotlin.jvm to v2.5.0

## `1.0.3`

### Fixed

- Selecting a result of the inspections for references, declarations, module tags, macros or `#include` statements in the inspection results
  no longer fails, every inspection has a description

## `1.0.2`

### Added

- Support for more properties the engine reads, e.g. `Weather` and `StopIfNuggetPlayed` in every `FXList` nugget, `FlankedScalar` in a
  `DamageNugget`, `InheritsVeterancy` in a `CreateObject`, `RecoilDamping` in model draws, the pitch settings of a `Turret` and the
  `ImagePart` and `LinePart` blocks of a `ShellMenuScheme`
- Values the engine reads as unsigned integers, e.g. `ShadowOpacityPeak` or `MaxQueueEntries`, are reported if they are negative or fractional
- The properties of a `BuildingNugget` or `MeleeBehavior` are checked against its type, e.g. `TreasureAmount` is reported in a `StrengthenArmy`
  nugget, and unknown types like `BuildingNugget GiveTreasure` are reported
- Inspections for references to declarations that don't exist, e.g. a misspelled `Weapon`, and for references whose casing differs from
  their declaration
- Inspection for names that are declared more than once with the same kind, except for intended overrides like the files in `default`
  directories or a map's `map.ini`
- Inspection for module tags that are used more than once in an object, for tags of a `RemoveModule` or `ReplaceModule` that a `ChildObject`
  doesn't have at that point, including the modules of included files, and for modules of a `ReplaceModule` whose type differs from the
  replaced module or that keep its tag. Like in the engine, module tags are case-sensitive
- Inspections for `#include` files and macros that don't exist, and for `#include` statements that include the including file again
- Completion for the types of modules and other blocks named in their header, e.g. `Behavior = AutoHealBehavior` or `MeleeBehavior = Swarm`
- Quick fixes that change unresolved references, macros, module tags and `#include` files to similar names that exist, remove `RemoveModule`
  lines of module tags that don't exist and remove `#include` statements that include the including file again

### Fixed

- `OpenContain`, `TransportContain`, `SiegeEngineContain` and the horde contain modules know every property the engine reads, e.g.
  `DeathTypes` in a `TransportContain` or `GrabWeapon` in a `HordeTransportContain`, and `HordeGarrisonContain` inherits the properties
  of a `GarrisonContain` instead of those of a transport
- `DecalTemplate`, `GridDecalTemplate`, `RadiusCursorTemplate` and `SelectionDecal` accept all properties of a decal
- `SpawnObject` of a `CritterEmitterUpdate` references an object creation list instead of an object
- Completion shows 2D positions such as `GrabOffset` or the `HotSpot` of a `MouseCursor` as `Coord2D` or `Coord2DInt` instead of `Coords`
- The object of a `QuantityModifier` is recognized as a reference to an object
- Modules know the properties of their engine base, e.g. special ability modules like `ToggleDeploySpecialAbilityUpdate` those of a
  `SpecialAbilityUpdate` and `W3DSupplyDraw` those of a `W3DScriptedModelDraw`, and every body accepts `RemoveUpgradesOnDeath`
- The `Attack` nugget of an `ObjectCreationList` accepts the properties the engine reads, e.g. `NumberOfShots` and `DeliveryDecal`, and
  reports `AnimationName` and the other animation settings it doesn't read as unknown
- `Banner` and the other properties of an `ArmyToSpawn` the engine reads, e.g. `SpawnAtActStart`, are known, and `Banner` references a `BannerType`
- `MeleeBehavior` blocks know the properties of `WaitForLeader` and `Amoeba`, e.g. `FollowLeader` and `DelayUntilIdle`
- Blocks named after a module, e.g. `AutoHealBehavior` in an `Object`, are reported as unknown instead of being accepted as that module
- Pressing `Enter` or pasting in large files like `weapon.ini` no longer blocks the IDE for seconds
- Completing a reference, e.g. to an object, no longer reads the names of all declarations again every time
- `#include` paths are resolved case-insensitively, like in the game, and files the project doesn't contain are looked up at the same path
  below `data/ini` in the additional directories, e.g. the base game files a mod includes
- `LevelUpFx` of an `ExperienceLevel` and the effects of a `TransitionDamageFX` or `BoneFXUpdate` are read like the engine reads them,
  e.g. `FX:GoodLevelUpFX`, `Loc: X:0 Y:0 Z:0 FXList:FX_BasicSevereScreenShake` or `Bone:None RandomBone:No PSys:FireBuildingLarge`
- Sounds complete and navigate to every kind of audio declaration, e.g. a `Multisound` where an `AudioEvent` is usual, because the engine
  looks them up in the same table
- Container properties that the engine doesn't read are reported as unknown: `AllowInsideKindOf` (except in a `ParachuteContain`),
  `ForbidInsideKindOf`, `ShouldDrawPips`, `IsEnclosingContainer`, `TransferSelection` of a `HordeSiegeEngineContain` and transport settings
  like `PassengersAllowedToFire`

## `1.0.1`

### Added

- Support for `Options.ini`: the game settings it contains are completed and validated
- Support for the `MissionObjectiveList` block of `map.ini` and the `MapCache` block of `mapcache.ini`, both are reported in any other file
- Support for the hardware fog and snow drift settings of the `Weather` block, e.g. `HardwareFogColor` and `SnowXYSpeed`

### Changed

- The "Property with empty value list" inspection is disabled by default: the engine doesn't always treat an empty value like a missing
  property, e.g. `ObjectStatusOfContained =` in a `HordeContain`

### Fixed

- A `Description` without `=` inside a `CommandMap` is reported as missing its `=` instead of as an unknown block
- `ClearNuggets` inside a `Weapon` is no longer reported as an unknown property
- Declarations with numeric or quoted names, such as `Rank 1` or `FontSubstitution "Albertus MT"`, are recognized as declarations
- "Find Usages" only highlights the declaration name of values like `EVA:GenericBuildingComplete-Builder-Elf`
- Clearing the content of a `BeginScript` block no longer fails
- Reformatting a selection no longer removes empty comments right next to it

## `1.0.0`

### Added

- Formatting for `#define` statements: their values are aligned and expressions like `#ADD( A 25 )` are spaced consistently
- Comments like `; @formatter:align=all` and `; @formatter:align-column=65` that change how the values of the `defines` below them are aligned
- Lua highlighting and inspections inside `BeginScript` blocks when a Lua plugin is installed

### Fixed

- Formatting only aligns the values of consecutive properties of the same block

## `0.5.0`

### Added

- Inspections for missing values, empty value lists, properties outside of blocks, missing or forbidden `=` in object properties and special
  characters in declaration names
- Support for more blocks, modules and properties that the base game and mods like Age of the Ring use
- Notification when files are too large for the IDE to parse and index, with a hint on how to raise the limit

### Changed

- Block keywords and property names are case-sensitive, like in the game
- Standard `.ini` files with `[section]` headers are ignored by this plugin

### Fixed

- Navigation, completion and "Find Usages" only treat the words of a value that reference a declaration as references
- Declaration lookups are much faster in large files
- Script blocks end at the first `EndScript`

## `0.4.0`

### Added

- Allow specifying directories that contain files from the base game or any other files that should be indexed for linting and autocompletion

## `0.3.0`

### Added

- Models for all known Sage Engine INI blocks, modules and their properties
- Completion for block, module and property names based on the INI models
- Contextual syntax highlighting based on the INI models
- Inspections and quick fixes for unknown blocks or modules, unknown properties, invalid property values, repeated properties and ignored `=` in block
  headers
- Indexing, completion and "Goto Declaration" for macros

### Fixed

- Threading issue when accessing documents

## `0.2.6`

- Improve indexing of CommandSet, MappedImage, ObjectCreationList and Science

## `0.2.5`

### Fixed

- Add indexing for MappedImage declarations
- Improve indexing of AudioEvent declarations
- Improve indexing of CommandButton declarations

## `0.2.4`

### Fixed

- Improve indexing for FXList, ModifierList, Object, Upgrade and Weapon

## `0.2.3`

### Fixed

- Improve indexing of declarations and their usages

## `0.2.2`

### Fixed

- File icon size is now correct

## `0.2.1`

### Fixed

- "Find Usages" now finds every use-site of a declaration
- "Goto Declaration" and "Find Usages" now match declaration reference names case-insensitively

## `0.2.0`

### Added

- Some declarations are now indexed to support navigating to use-sites or from use-sites to the declaration. This also enables very basic autocomplete for
  use-sites

## `0.1.5`

### Fixed

- Pressing `Enter` now keeps the cursor at the indentation level of the current Sage Engine INI block
- `#include` completion now suggests files correctly

## `0.1.4`

### Added

- Target IDEA `2026.1.3`

## `0.1.3`

### Added

- Support for folding blocks

## `0.1.2`

### Added

- Registered `.inc` files as Sage Engine INI files
- Support for additional block starts used by Sage Engine INI files

### Fixed

- Property keys ending with numbers are now lexed as properties

## `0.1.1`

### Added

- Dependency on `com.intellij.modules.platform` was added

## `0.1.0`

### Added

- Initial IntelliJ Platform plugin support for Sage Engine `.ini` files used by games such as The Lord of the Rings: The Battle for Middle-earth II.
- File type registration and lightweight PSI structure for Sage Engine INI blocks, property assignments, macro statements, comments, and script blocks.
- Syntax highlighting for blocks, properties, values, numbers, strings, comments, macros, operators, and script bodies.
- Formatter support for nested blocks, aligned property assignments, comments, and script sections.
- Include-file navigation and path completion for `#include "path/to/file.inc"` macros.
