<p align="center">
  <img src="src/main/resources/assets/magnatour/icon.svg" width="128" height="128" alt="Magnatour icon">
</p>

<h1 align="center">Magnatour</h1>

<p align="center">
  <b>Magnatour is an adventure content mod for Minecraft: Java Edition built on Fabric.</b><br>
  Explore custom dimensions, conquer themed structures, and battle escalating bosses through three tiers of progression.<br>
  Scale from early-game enhancements to rule-breaking late-game equipment, remote management, and extreme mechanics.
</p>

<p align="center">
  <img alt="Java 25" src="https://img.shields.io/badge/Java-25-ed8b00?style=flat-square&logo=openjdk&logoColor=white">
  <img alt="Minecraft 26.3" src="https://img.shields.io/badge/Minecraft-26.3-62b47a?style=flat-square">
  <img alt="Fabric Loader 0.19.5" src="https://img.shields.io/badge/Fabric-0.19.5-dbd0b4?style=flat-square">
  <img alt="Fabric API 0.161.0" src="https://img.shields.io/badge/Fabric%20API-0.161.0-0078d0?style=flat-square"><br>
  <img alt="5 Languages" src="https://img.shields.io/badge/Lang-5%20Languages-2ea44f?style=flat-square">
  <img alt="License GPL-3.0" src="https://img.shields.io/badge/License-GPL--3.0-cc1111?style=flat-square">
  <img alt="Version 26.3-beta" src="https://img.shields.io/badge/Version-26.3--beta-6366f1?style=flat-square">
</p>

## Features

- **Progression tiers:** advance across three stages — `Enhance` (early journey), `Supreme` (escalating stats and custom mechanics), and `Universe` (late-game rule-breaking power).
- **Blocks and items:** organized across `Supreme Blocks`, `Supreme Items`, `Universe Blocks`, and `Universe Items`, covering extreme equipment, remote management, cross-dimensional travel, and specialized utilities.
- **Dimensions and world generation:** explore `Harvest Continent` (Wheat Plains, Watermelon Jungle, Pumpkin Canyon, Great Lake, Lake Isle), `Ore Continent` (dense mineral generation), and `Universe Meta` (void-based Universe dimension).
- **Structures and exploration:** discover custom worldgen landmarks including `Golden Clock Tower`, `Diamond City`, and `Wealth Town`.
- **Creatures and combat:** fight and encounter bosses, hostile mobs, and friendly units such as `Sculk Behemoth`, `Pale Lord`, `Bell Keeper`, `Obsidian Golem`, `Netherite Golem`, and `Universe Guardian`.
- **Localization:** ships with in-game translations for English (`en_us`), Simplified Chinese (`zh_cn`), Japanese (`ja_jp`), Spanish (`es_es`), and French (`fr_fr`).

> Magnatour is under rapid development and relies heavily on Mixins and custom logic. Back up existing saves before installing, and avoid using beta builds on primary worlds.

## Documentation

| Resource | Description |
| --- | --- |
| [GitHub Wiki](https://github.com/roeyqian/Magnatour/wiki) | Detailed documentation for blocks, items, dimensions, creatures, recipes, controls, and version notes |
| [GitHub Releases](https://github.com/roeyqian/Magnatour/releases) | Published JAR artifacts and release changelogs |
| [Modrinth](https://modrinth.com/mod/xu8wy0oC) | Modrinth distribution page for Fabric builds |
| [CurseForge](https://www.curseforge.com/minecraft/mc-mods/magnatour) | CurseForge project page and downloads |
| [Development repository](https://github.com/roeyqian/MagnatourDev) | Active upstream development repository |
| [Build workflow](.github/workflows/build.yml) | CI build validation on push and pull request |
| [Release workflow](.github/workflows/publish-release.yml) | Automated Modrinth and CurseForge publishing on GitHub release |

## Project Structure

| Path | Function |
| --- | --- |
| `src/main/java/roeyqian/magnatour/` | Common entrypoint (`Magnatour`), blocks, block entities, entities, inventories, items, dimensions, worldgen, mixins, and registries |
| `src/client/java/roeyqian/magnatour/` | Client entrypoint (`MagnatourClient`), entity/block models, particles, renderers, screens, client mixins, and client registries |
| `src/main/resources/assets/magnatour/` | Textures, models, blockstates, item definitions, equipment, particles, and language JSON files |
| `src/main/resources/data/magnatour/` | Advancements, damage types, dimensions, enchantments, loot tables, recipes, structures, tags, and worldgen definitions |
| `src/main/resources/fabric.mod.json` | Fabric mod metadata, entrypoints, mixin configs, and dependency constraints |
| `gradle/format/` | Custom Gradle formatting scripts for Java headers/imports, declaration layout/order, and language JSON grouping |
| `.github/workflows/` | Automated CI build and release publishing workflows |
| `build.gradle` | Fabric Loom setup, Java 25 compiler options, and formatting script hooks |
| `gradle.properties` | Minecraft, Fabric Loader, Fabric API, Loom, and mod version properties |

The project uses Fabric Loom's split environment source sets (`loom.splitEnvironmentSourceSets()`): `src/main` holds common and server-side gameplay logic plus shared assets and data, while `src/client` holds client-only rendering, screens, keybindings, and client mixins (`magnatour.client.mixins.json`).

`Magnatour.onInitialize()` registers items, blocks, block entities, entities, menus, events, networking, recipes, particles, components, worldgen, and the four creative tabs. `MagnatourClient.onInitializeClient()` initializes client-side networking, virtual lighting hooks, screens, particle factories, render layers, tooltips, and keybindings.

## Getting Started

#### Requirements

- Java 25 JDK (compilation targets Java 25 with `-Xlint:deprecation` and `-Xlint:unchecked`).
- Gradle Wrapper (`./gradlew` / `.\gradlew.bat`, bundled with Gradle 9.6.0).
- Network access on first run to resolve Minecraft `26.3`, Fabric Loader `0.19.5`, Fabric API `0.161.0+26.3`, and Fabric Loom dependencies.

#### Build and Run

```sh
./gradlew build
./gradlew runClient
./gradlew runServer
```

On Windows PowerShell or Command Prompt, use `.\gradlew.bat` in place of `./gradlew`. Built mod JARs and sources JARs are written to `build/libs/`.

#### Checks

```sh
./gradlew checkJavaImportGroups
./gradlew formatJavaHead orderJavaBody structJavaBody formatJSONLang
./gradlew build
```

`JavaCompile` automatically runs `formatJavaHead`, `orderJavaBody`, `structJavaBody`, and `formatJSONLang` before compiling to keep SPDX license headers, grouped imports, declaration order/layout, and categorized language JSON entries consistent. Run `checkJavaImportGroups` to verify headers and imports without modifying files.

## License

Magnatour is licensed under the GNU General Public License v3.0 (`GPL-3.0-only`). See [LICENSE](LICENSE) for full licensing terms.
