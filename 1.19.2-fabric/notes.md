# 1.19.2-fabric

- Fix branch: `fix/tag-spam-1.19.2-fabric`
- Base branch: `1.19.2-fabric` at `701e69411d07aab1f1f1539f2296f07585d84c7c`
- New head: `86eb00089a6795c32dbc39914e343fcedeaf6be1`
- mod_version: 1.0.6 -> 1.0.7
- Java used: openjdk version "17.0.21.1" 2026-11-17 OpenJDK Runtime Environment (build 17.0.21.1+2-1-24.04.1-Ubuntu) 
- Jar (unrenamed, as Gradle produced it): `totw_modded-fabric-1.19.2-1.0.7.jar`
- sha256: `2e6f4e7a556b1cd6b581150f73d2332a19e28fb99d9f276123482eed04b17b92`
- Commit: Stop tag errors without the supported mods, fix advancements without Waystones, remove unused datagen entry

## Diff vs base (git diff --stat)
```
 gradle.properties                                  |  2 +-
 .../TowersOfTheWildModdedDataGenerator.java        | 11 ------
 .../data/totw_modded/advancements/root.json        |  2 +-
 .../worldgen/biome/has_structure/aether_tower.json |  5 ++-
 .../biome/has_structure/everbright_tower.json      | 40 +++++++++++++++----
 .../biome/has_structure/everdawn_tower.json        | 45 +++++++++++++++++-----
 .../worldgen/biome/has_structure/glacio_tower.json | 10 ++++-
 .../worldgen/biome/has_structure/mars_tower.json   | 10 ++++-
 .../biome/has_structure/mercury_tower.json         |  5 ++-
 .../worldgen/biome/has_structure/moon_tower.json   |  5 ++-
 .../biome/has_structure/ratlantis_tower.json       |  5 ++-
 .../biome/has_structure/tw_canopy_tower.json       | 15 ++++++--
 .../biome/has_structure/tw_mangrove_tower.json     | 10 ++++-
 .../worldgen/biome/has_structure/venus_tower.json  |  5 ++-
 src/main/resources/fabric.mod.json                 |  5 +--
 15 files changed, 127 insertions(+), 48 deletions(-)
```

## Dev check before (unfixed base) and after (fix branch)
Headless dev server (./gradlew runServer, nogui), Java 17, EULA accepted, seed 12345, fresh world, no optional mods. /locate run through RCON (no player needed).

### Dev check: BEFORE (base 1.19.2-fabric)
- Server started: 1 'Done (' line(s): Done (43.811s)
- Count of lines with "Couldn't load tag totw_modded": 11
- Count of ALL "Couldn't load tag" lines (any wording): 11
- Advancement parse/load errors for totw_modded: 6
- Loaded 1179 advancements
- /locate results:
    RCON> /locate structure totw_modded:regular -> The nearest totw_modded:regular is at [256, ~, -672] (659 blocks away)
    RCON> /locate structure totw_modded:ice -> The nearest totw_modded:ice is at [1024, ~, -1264] (1542 blocks away)
    RCON> /stop -> Stopping the server
- Lines mentioning totw_modded (or any Couldn't load tag line) with ERROR or WARN:
```
[08:58:15] [ForkJoinPool-1-worker-1/WARN] (FabricLoader/Metadata) Mod totw_modded uses the version fabric-1.19.2-1.0.6 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
[08:58:24] [Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/ratlantis_tower as it is missing following references: rats:ratlantis (from Towers Of The Wild: Modded)
[08:58:24] [Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/tw_canopy_tower as it is missing following references: twilightforest:forest (from Towers Of The Wild: Modded), twilightforest:spooky_forest (from Towers Of The Wild: Modded), twilightforest:mushroom_forest (from Towers Of The Wild: Modded)
[08:58:24] [Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/aether_tower as it is missing following references: #aether:is_aether (from Towers Of The Wild: Modded)
[08:58:24] [Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/everbright_tower as it is missing following references: blue_skies:calming_skies (from Towers Of The Wild: Modded), blue_skies:brightlands (from Towers Of The Wild: Modded), blue_skies:slushlands (from Towers Of The Wild: Modded), blue_skies:frostbitten_forest (from Towers Of The Wild: Modded), blue_skies:fros
[08:58:24] [Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/moon_tower as it is missing following references: ad_astra:lunar_wastelands (from Towers Of The Wild: Modded)
[08:58:24] [Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/mars_tower as it is missing following references: ad_astra:martian_canyon_creek (from Towers Of The Wild: Modded), ad_astra:martian_wastelands (from Towers Of The Wild: Modded)
[08:58:24] [Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/tw_mangrove_tower as it is missing following references: twilightforest:swamp (from Towers Of The Wild: Modded), twilightforest:fire_swamp (from Towers Of The Wild: Modded)
[08:58:24] [Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/venus_tower as it is missing following references: ad_astra:infernal_venus_barrens (from Towers Of The Wild: Modded)
[08:58:24] [Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/everdawn_tower as it is missing following references: blue_skies:unorthodox_valley (from Towers Of The Wild: Modded), blue_skies:shaded_woodlands (from Towers Of The Wild: Modded), blue_skies:crystal_dunes (from Towers Of The Wild: Modded), blue_skies:crystal_dunes_spikes (from Towers Of The Wild: Modded), blu
[08:58:24] [Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/glacio_tower as it is missing following references: ad_astra:glacio_snowy_barrens (from Towers Of The Wild: Modded), ad_astra:glacio_ice_peaks (from Towers Of The Wild: Modded)
[08:58:24] [Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/mercury_tower as it is missing following references: ad_astra:mercury_deltas (from Towers Of The Wild: Modded)
[08:58:25] [main/ERROR] (Minecraft) Parsing error loading custom advancement totw_modded:root: Expected item to be an item, was unknown string 'waystones:mossy_waystone'
[08:58:25] [main/ERROR] (Minecraft) Couldn't load advancement totw_modded:regular_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancement.AdvancementDisplay@4ca1874, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.minecraft.server.function.CommandFunction$LazyContainer@885620d}, criteria={regular=net.minecraft.advancement.AdvancementCriterion
[08:58:25] [main/ERROR] (Minecraft) Couldn't load advancement totw_modded:jungle_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancement.AdvancementDisplay@70841eba, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.minecraft.server.function.CommandFunction$LazyContainer@885620d}, criteria={jungle=net.minecraft.advancement.AdvancementCriterion@
[08:58:25] [main/ERROR] (Minecraft) Couldn't load advancement totw_modded:derelict_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancement.AdvancementDisplay@358bf5fe, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.minecraft.server.function.CommandFunction$LazyContainer@885620d}, criteria={derelict=net.minecraft.advancement.AdvancementCriter
[08:58:25] [main/ERROR] (Minecraft) Couldn't load advancement totw_modded:ice_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancement.AdvancementDisplay@90967b3, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.minecraft.server.function.CommandFunction$LazyContainer@885620d}, criteria={ice=net.minecraft.advancement.AdvancementCriterion@32975a2
[08:58:25] [main/ERROR] (Minecraft) Couldn't load advancement totw_modded:derelict_grass_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancement.AdvancementDisplay@266713d4, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.minecraft.server.function.CommandFunction$LazyContainer@885620d}, criteria={derelict_grass=net.minecraft.advancement.Advan
[08:58:25] [main/WARN] (Minecraft) Not all defined tags for registry ResourceKey[minecraft:root / minecraft:worldgen/biome] are present in data pack: totw_modded:has_structure/aether_tower, totw_modded:has_structure/everbright_tower, totw_modded:has_structure/everdawn_tower, totw_modded:has_structure/glacio_tower, totw_modded:has_structure/mars_tower, totw_modded:has_structure/mercury_tower, totw_
```

### Dev check: AFTER (fix/tag-spam-1.19.2-fabric)
- Server started: 1 'Done (' line(s): Done (61.799s)
- Count of lines with "Couldn't load tag totw_modded": 0
- Count of ALL "Couldn't load tag" lines (any wording): 0
- Advancement parse/load errors for totw_modded: 0
- Loaded 1185 advancements
- /locate results:
    RCON> /locate structure totw_modded:regular -> The nearest totw_modded:regular is at [256, ~, -672] (659 blocks away)
    RCON> /locate structure totw_modded:ice -> The nearest totw_modded:ice is at [1024, ~, -1264] (1542 blocks away)
    RCON> /stop -> Stopping the server
- Lines mentioning totw_modded (or any Couldn't load tag line) with ERROR or WARN:
```
[09:02:18] [ForkJoinPool-1-worker-1/WARN] (FabricLoader/Metadata) Mod totw_modded uses the version fabric-1.19.2-1.0.7 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```

## Other notes
- Jar check: fabric.mod.json inside the jar has no `fabric-datagen` entrypoint (count 0), description = "Towers of the Wild for modern Minecraft, with datapack-driven tower generation across many biomes."; TowersOfTheWildModdedDataGenerator class not in jar; advancement root icon in jar = minecraft:lodestone.
- runDatagen task: exists (Starts the Data Generation run).
    - BEFORE (base): BUILD SUCCESSFUL in 1m 11s — Running data generator for totw_modded. Note: on 1.19.x the old class was a valid but empty DataGeneratorEntrypoint, so the #20 crash (class was a ClientModInitializer on 1.20.1) does not reproduce here; the entry was unused, not broken.
    - AFTER (fix): BUILD SUCCESSFUL in 16s — log: `[09:04:00] [main/WARN] (FabricDataGenHelper) No data generator entrypoints are defined. Implement net.fabricmc.fabric.api.datagen.v1.DataGen...`
- Other tag files: data/totw_modded/tags/items/gliders.json already had every non-vanilla entry as {"id", "required": false}; unchanged. All edited has_structure files are byte-identical to the 1.20.1 versions.
- Advancements: only advancements/root.json referenced waystones (icon); changed to minecraft:lodestone, same as 1.20.1. No other advancement file references waystones. Loaded advancements went 1179 -> 1185 (root + 5 child totw_modded advancements now load).
- *.disabled files present (ignored, not edited): data/totw_modded/worldgen/structure/bumblezone.json.disabled, data/totw_modded/worldgen/structure_set/bumblezone.json.disabled, data/totw_modded/tags/worldgen/biome/has_structure/bumblezone_tower.json.disabled
- The only remaining totw_modded WARN is Fabric Loader's notice that the version string (fabric-<mc>-<ver>) is not SemVer; pre-existing, harmless, unchanged.
- Maven: repo.maven.apache.org returned HTTP 429 (rate limit) once during the first setup run; retried and it worked. No blocked host affected this branch.
- Temporary helpers (run/ dir, eula.txt, server.properties, RCON client) were outside git or gitignored and removed; final clean build ran on a clean tree.
