# Sage Engine INI IntelliJ Plugin

IntelliJ Platform language support for Sage Engine `.ini` files used by games such as The Lord of the Rings: The Battle for Middle-earth II.

## Installation

* Open Settings and select Plugins
* Go to the Marketplace tab and search for `Sage Engine INI`
* Click Install

Alternatively, download it directly from the [JetBrains Marketplace](https://plugins.jetbrains.com/plugin/32514-sage-engine-ini/versions) and install it via
`Install plugin from disk` under `Settings > Plugins`.

## Features

### Editing

- File type for Sage Engine `.ini` and `.inc` files. Standard `.ini` files that start with a `[section]` header are left as plain text
- Syntax highlighting for blocks, properties, values, numbers, strings, comments, macros, operators and script bodies, plus contextual
  highlighting of the blocks, modules and properties that the engine knows
- Formatting of nested blocks, aligned property values, comments and script sections. `#define` values are aligned and expressions like
  `#ADD( A 25 )` are spaced consistently, see [Formatting Comments](#formatting-comments)
- Indentation on `Enter`, folding of blocks and commenting lines with `;`
- Lua highlighting and inspections inside `BeginScript` blocks, provided by any installed Lua plugin that registers the `Lua` language

### Completion

- Block, module and property names, based on models of all known blocks, modules and their properties
- Module and block types named in their header, e.g. `Behavior = AutoHealBehavior` or `MeleeBehavior = Swarm`
- Enum and boolean values, references to declarations such as objects, weapons, FX lists or sounds, and macros
- `#include` paths relative to the current file
- Game settings in `Options.ini`, the `MissionObjectiveList` of a `map.ini` and the `MapCache` of a `mapcache.ini`

### Navigation

- "Goto Declaration" for references to declarations, macros and `#include` files, matched case-insensitively like in the game
- "Find Usages" and highlighting of usages of declarations across the project and the additional directories

### Inspections

Inspections report what the engine would reject, ignore or treat differently than expected. Many of them come with quick fixes, e.g.
changing a misspelled name to a similar one that exists, rounding durations, swapping inverted ranges or removing values the engine ignores.

- **Structure:** unknown blocks, modules and properties, properties outside of a block, properties without value, missing or forbidden
  `=` in properties, ignored `=` in block headers and empty value lists (disabled by default)
- **Values:** invalid and ignored values, repeated properties and flags, inverted ranges like `BurstDelay = 20 15` and durations the
  engine rounds up to whole logic frames, e.g. `PreAttackDelay = 585`
- **References:** unresolved references, macros and `#include` files, references with a different casing than their declaration,
  `#include` cycles, duplicate and unused declarations and a `ChildObject` or `ObjectReskin` whose parent is declared further down
- **Assets and strings:** models and sound files that neither the project nor the additional directories contain, including the files of
  their `.big` archives, and string labels missing from the `.str` and `.csf` string tables
- **Engine specifics:** repeated or unknown module tags of `RemoveModule` and `ReplaceModule`, condition states and weapon or armor sets
  with the same conditions as an earlier one, unknown states in draw scripts, armor values that a later line overrides, command buttons
  that lack what their command needs and special characters in declaration names

Every inspection can be configured under `Settings > Editor > Inspections > Sage Engine INI`.

### Additional Directories

Mods usually only contain the files they change. To resolve references, `#include` files, assets and string labels of the base game, add
its files, e.g. the extracted INI files and the game folders with their `.big` archives, under
`Settings > Languages & Frameworks > Sage Engine INI`. Declarations of the project always win over those of the additional directories,
and earlier directories win over later ones.

## Formatting Comments

Comments can change how the formatter aligns the values of `#define` statements below them, until another comment changes it again:

- `; @formatter:align=all` aligns the values of all following defines, not just the ones of consecutive defines
- `; @formatter:align=group` aligns only the values of consecutive defines again (default)
- `; @formatter:align-column=65` lets the values start at column 65 at the earliest, `; @formatter:align-column=1` removes that limit

## Large Files

The IDE doesn't parse or index files above its code insight size limit (2.5 MB by default), so declarations in them can't be resolved. Some mods
exceed it, e.g. a 4.8 MB `voice.ini`. The plugin shows a notification when this happens. To raise the limit, open
`Help > Edit Custom Properties`, add a line like `idea.max.intellisense.filesize=10000` (in KB) and restart the IDE.

## Project Structure

- `src/main/kotlin/de/darkatra/bfme2/ini` contains the language implementation
- `src/main/kotlin/de/darkatra/bfme2/ini/formatting` contains formatter and pre-format processing code
- `src/main/kotlin/de/darkatra/bfme2/ini/navigation` contains include references, goto declaration, and completion
- `src/main/kotlin/de/darkatra/bfme2/ini/psi` contains token, element, and PSI wrapper types
- `src/main/resources/META-INF/plugin.xml` registers IntelliJ Platform extension points
- `src/test/kotlin/de/darkatra/bfme2/ini` contains tests

## Development

Use the Gradle wrapper from the project root:

```shell
./gradlew test
./gradlew check
./gradlew runIde
```

Run `./gradlew check` before submitting changes. Formatter, parser, lexer, and include behavior are covered by automated tests and should remain compatible
unless behavior is intentionally changed.

## AI-Assisted Development

This project was built mostly with AI assistance. The code is not perfect, but it has been a useful starting point for implementing Sage Engine INI support and
learning how to work with AI coding tools more effectively.

So far, AI assistance has been useful for:

- exploring unfamiliar APIs
- drafting implementation plans
- generating tests
- refactoring repetitive code
- documenting project behavior

However, it is still important to review every change carefully, keep the scope small, and verify behavior with automated tests. AI can easily miss edge cases,
misunderstand existing conventions, or introduce subtle regressions.

When contributing, treat AI output as a starting point rather than a final authority:

- Prefer small, reviewable changes with clear intent
- Add or update tests for behavior that AI-generated code touches
- Run `./gradlew check` before submitting changes
- Update `CLAUDE.md` when you learn useful workflow lessons or discover AI limitations

## Useful Links

- [Blog Post](https://darkatra.dev/2026/06/27/jetbrains-idea-plugin-for-sage-ini-files.html)
- [IntelliJ Platform SDK Documentation](https://plugins.jetbrains.com/docs/intellij/)
- [IntelliJ Platform Gradle Plugin](https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin.html)
- [Plugin Configuration File](https://plugins.jetbrains.com/docs/intellij/plugin-configuration-file.html)
