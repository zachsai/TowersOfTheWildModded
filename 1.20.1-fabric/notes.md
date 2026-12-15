# 1.20.1-fabric

- Base branch: 1.20.1-fabric at f16938d576756c410816cffc9b4d7a0c2000b8e8 (matched the brief)
- Fix branch: fix/player-feedback-totw-1.20.1-fabric at 8be58964cd5a86dc754f00d7bd3d7475eda2ef7a
- mod_version: 1.0.6 -> 1.0.7
- Jar: totw_modded-fabric-1.20.1-1.0.7.jar (see SHA256SUMS)
- Build: `./gradlew clean build` BUILD SUCCESSFUL (Gradle 8.6, Loom 1.5.8, Java 21 compiling with release 17)

## What changed

**A. Tag spam** - in `tags/worldgen/biome/has_structure/`, every non-vanilla entry is now
`{"id": "...", "required": false}`: aether_tower (`#aether:is_aether`), everbright_tower and everdawn_tower
(blue_skies), glacio/mars/mercury/moon/venus_tower (ad_astra), ratlantis_tower (rats), tw_canopy_tower and
tw_mangrove_tower (twilightforest). Vanilla entries unchanged. The other tag file (`tags/items/gliders.json`)
already used optional entries. No other tag files in the mod.
Note: the existing top-level `"required": false` in these files does nothing in vanilla tag files; it was left as is.

**D. Advancements without Waystones** - `advancements/root.json` icon `waystones:mossy_waystone` ->
`minecraft:lodestone` (1.20.1 uses the `"item"` key, so the format stays). No other advancement uses an
optional-mod item (icons: mossy_cobblestone, cracked_deepslate_bricks, blue_ice, vine, diamond_sword; criteria
are vanilla location/structure checks).

**E. Broken datagen entrypoint** - removed the `fabric-datagen` entrypoint from `fabric.mod.json` and deleted
`TowersOfTheWildModdedDataGenerator.java`. That class implemented `ClientModInitializer` (not
`DataGeneratorEntrypoint`), had an empty body and nothing else referenced it. The mod has no data generation.

## Tests run

Dev server `./gradlew runServer` (headless, EULA accepted, seed 12345). For "no optional mods" the
`curse.maven` dev dependencies (Waystones, Balm, JEI, Paragliders, Forge Config API Port, a duplicate Fabric API)
were commented out of build.gradle for the run only (NOT committed). Only Fabric API was loaded. A temporary
dev-only check (NOT committed) printed all 22 `totw_modded:has_structure/*` tags, the loaded advancements, and
ran /locate.

### After (fix branch)
```
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/aether_tower loaded=true size=0 = []
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/badlands_tower loaded=true size=3 = [minecraft:badlands, minecraft:eroded_badlands, minecraft:wooded_badlands]
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/derelict_grass_tower loaded=true size=18 = [minecraft:cherry_grove, minecraft:forest, minecraft:frozen_peaks, minecraft:jagged_peaks, minecraft:meadow, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_taiga, minecraft:plains, minecraft:savanna, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:stony_peaks, minec
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/derelict_tower loaded=true size=9 = [minecraft:cherry_grove, minecraft:frozen_peaks, minecraft:jagged_peaks, minecraft:meadow, minecraft:snowy_slopes, minecraft:stony_peaks, minecraft:windswept_forest, minecraft:windswept_gravelly_hills, minecraft:windswept_hills]
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/desert_tower loaded=true size=1 = [minecraft:desert]
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/end_tower loaded=true size=2 = [minecraft:end_highlands, minecraft:end_midlands]
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/everbright_tower loaded=true size=0 = []
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/everdawn_tower loaded=true size=0 = []
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/glacio_tower loaded=true size=0 = []
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/ice_tower loaded=true size=5 = [minecraft:frozen_peaks, minecraft:ice_spikes, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/jungle_tower loaded=true size=3 = [minecraft:bamboo_jungle, minecraft:jungle, minecraft:sparse_jungle]
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/mars_tower loaded=true size=0 = []
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/mercury_tower loaded=true size=0 = []
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/moon_tower loaded=true size=0 = []
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/nether_tower loaded=true size=5 = [minecraft:basalt_deltas, minecraft:crimson_forest, minecraft:nether_wastes, minecraft:soul_sand_valley, minecraft:warped_forest]
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/ocean_tower loaded=true size=1 = [minecraft:deep_ocean]
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/ocean_warm_tower loaded=true size=1 = [minecraft:deep_lukewarm_ocean]
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/ratlantis_tower loaded=true size=0 = []
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/regular_tower loaded=true size=23 = [minecraft:birch_forest, minecraft:cherry_grove, minecraft:dark_forest, minecraft:flower_forest, minecraft:forest, minecraft:frozen_peaks, minecraft:grove, minecraft:jagged_peaks, minecraft:meadow, minecraft:old_growth_birch_forest, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_ta
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/tw_canopy_tower loaded=true size=0 = []
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/tw_mangrove_tower loaded=true size=0 = []
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/venus_tower loaded=true size=0 = []
[Server thread/INFO] (TOTW-DEVCHECK) ADVANCEMENTS loaded for totw_modded (6): [totw_modded:derelict_grass_tower, totw_modded:derelict_tower, totw_modded:ice_tower, totw_modded:jungle_tower, totw_modded:regular_tower, totw_modded:root]
[Server thread/INFO] (TOTW-DEVCHECK) CMD /locate structure totw_modded:regular
[Server thread/INFO] (Minecraft) The nearest totw_modded:regular is at [256, ~, -672] (659 blocks away)
[Server thread/INFO] (TOTW-DEVCHECK) CMD /locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [1024, ~, -1264] (1542 blocks away)
[Server thread/INFO] (TOTW-DEVCHECK) CMD /locate structure totw_modded:derelict_grass
[Server thread/INFO] (Minecraft) The nearest totw_modded:derelict_grass is at [-432, ~, -1344] (1414 blocks away)
[Server thread/INFO] (TOTW-DEVCHECK) CMD /locate structure totw_modded:jungle
[Server thread/INFO] (Minecraft) The nearest totw_modded:jungle is at [-640, ~, -704] (996 blocks away)
[Server thread/INFO] (TOTW-DEVCHECK) DEVCHECK DONE
```
`grep "Couldn't load"` on that log: no lines. No advancement errors. All 22 tags load (mod-only tags are empty
because the mods are not installed). All 6 advancements load.

Warnings/errors in the log mentioning totw_modded, tags, advancements, loot or structures:
```
[ForkJoinPool-1-worker-1/WARN] (FabricLoader/Metadata) Mod totw_modded uses the version fabric-1.20.1-1.0.7 which isn't compatible with Loader's extended semantic version format
```
(Old and harmless: the build names the version `fabric-1.20.1-1.0.7`. Not part of this brief.)

### Before (same run, base branch tag files and root.json put back temporarily)
```
[Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/ratlantis_tower as it is missing following references: rats:ratlantis (from fabric)
[Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/tw_canopy_tower as it is missing following references: twilightforest:forest (from fabric), twilightforest:spooky_forest (from fabric), twilightforest:mushroom_forest (from fabric)
[Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/aether_tower as it is missing following references: #aether:is_aether (from fabric)
[Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/everbright_tower as it is missing following references: blue_skies:calming_skies (from fabric), blue_skies:brightlands (from fabric), blue_skies:slushlands (from fabric), blue_skies:
[Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/moon_tower as it is missing following references: ad_astra:lunar_wastelands (from fabric)
[Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/mars_tower as it is missing following references: ad_astra:martian_canyon_creek (from fabric), ad_astra:martian_wastelands (from fabric)
[Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/tw_mangrove_tower as it is missing following references: twilightforest:swamp (from fabric), twilightforest:fire_swamp (from fabric)
[Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/venus_tower as it is missing following references: ad_astra:infernal_venus_barrens (from fabric)
[Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/everdawn_tower as it is missing following references: blue_skies:unorthodox_valley (from fabric), blue_skies:shaded_woodlands (from fabric), blue_skies:crystal_dunes (from fabric), b
[Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/glacio_tower as it is missing following references: ad_astra:glacio_snowy_barrens (from fabric), ad_astra:glacio_ice_peaks (from fabric)
[Worker-Main-3/ERROR] (Minecraft) Couldn't load tag totw_modded:has_structure/mercury_tower as it is missing following references: ad_astra:mercury_deltas (from fabric)
[main/ERROR] (Minecraft) Parsing error loading custom advancement totw_modded:root: Expected item to be an item, was unknown string 'waystones:mossy_waystone'
[main/ERROR] (Minecraft) Couldn't load advancement totw_modded:regular_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancement.AdvancementDisplay@ca5a9b8, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.m
[main/ERROR] (Minecraft) Couldn't load advancement totw_modded:jungle_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancement.AdvancementDisplay@26ce10f1, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.m
[main/ERROR] (Minecraft) Couldn't load advancement totw_modded:derelict_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancement.AdvancementDisplay@9e32322, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.
[main/ERROR] (Minecraft) Couldn't load advancement totw_modded:ice_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancement.AdvancementDisplay@7f6edc58, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.mine
[main/ERROR] (Minecraft) Couldn't load advancement totw_modded:derelict_grass_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancement.AdvancementDisplay@58a45af7, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], functi
[Server thread/INFO] (TOTW-DEVCHECK) ADVANCEMENTS loaded for totw_modded (0): []
```
This is exactly what issues #8, #11, #21 and #23 report, and it is gone after the fix.

### E: data generation launch
Started the dev launch with `-Dfabric-api.datagen` (Fabric API's data generation mode).
- After: `(FabricDataGenHelper) No data generator entrypoints are defined.` then BUILD SUCCESSFUL (clean exit).
- Before (base fabric.mod.json and class put back temporarily):
```
[main/ERROR] (FabricDataGenHelper) Failed to run data generation
Caused by: net.fabricmc.loader.api.LanguageAdapterException: Class net.celsiusqc.totw_modded.TowersOfTheWildModdedDataGenerator cannot be cast to net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint!
```
Same crash as issue #20.

### "Towers still spawn in those mods' biomes when the mods are present"
Not run on Fabric: none of those biome mods are in this branch's dev setup (Aether, Ad Astra, Blue Skies, Rats and
Twilight Forest are Forge mods here). `{"id": ..., "required": false}` is the vanilla optional entry: when the
biome or tag exists it is added exactly like a plain string. This was shown with the real mods on 1.20.1-forge
(see ../1.20.1-forge/notes.md).

## Not done
- No in-game visual check (Zach does that).
