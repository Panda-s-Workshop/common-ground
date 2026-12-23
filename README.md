# Common Ground

[![Build](https://github.com/Panda-s-Workshop/common-ground/actions/workflows/build.yml/badge.svg)](https://github.com/Panda-s-Workshop/common-ground/actions/workflows/build.yml)

A Minecraft 26.4.1 mod for NeoForge (26.4.1.5-beta) and Fabric (Fabric API 0.170.1), Java 25. It does its work on the server.

Biome mods' biomes count as the vanilla biomes they resemble, so every mob mod's mobs spawn there. Mob mods give
their mobs vanilla biomes, by id or by tag; a biome mod's forest is neither, so those mobs thin out or vanish there.
Common Ground maps each modded biome onto its vanilla twin for spawning, with a built-in preset for Terralith and
one config line for anything else. Terrain, features and structures stay as the biome mod made them.

In beta: more presets are on the way.

Minecraft 26.3 lives on the [`26.3`](https://github.com/Panda-s-Workshop/common-ground/tree/26.3) branch, 26.4.1 on `main`.

## Build and run

JDK 25 is pinned in `gradle.properties` (`org.gradle.java.home`). CI overrides it.

```bash
./gradlew build
```

```bash
./gradlew :neoforge:runGameTestServer
```

- `build` writes `neoforge/build/libs/commonground-<version>-neoforge.jar` and
  `fabric/build/libs/commonground-<version>-fabric.jar`. The Fabric jar needs Fabric API.
- `./gradlew :neoforge:runGameTestServer -PgroundTests=mod_loaded,lang_*` runs only the GameTests named.
- The dev servers listen on port 25617.

License: All Rights Reserved.
