# 1.20.1-forge

- Base branch: 1.20.1-forge at 04fe9930ca1ae30ab9af72ad43364ac9d29ecb2f (matched the brief)
- Fix branch: fix/player-feedback-totw-1.20.1-forge at 62c22322cadff89a92f43c11d6df3c0725adfa57
- mod_version: 1.0.6 -> 1.0.7
- Jar: totw_modded-forge-1.20.1-1.0.7.jar (see SHA256SUMS)
- Build: `./gradlew clean build` BUILD SUCCESSFUL (Gradle 8.1.1 on JDK 17, Forge 1.20.1-47.1.0).
  This Gradle version cannot run on Java 21, so OpenJDK 17 was installed in the sandbox (apt) and used as JAVA_HOME.

## What changed

**A. Tag spam** - identical to 1.20.1-fabric: every non-vanilla entry in `tags/worldgen/biome/has_structure/*.json`
is now `{"id": "...", "required": false}` (aether, ad_astra, blue_skies, rats, twilightforest). Vanilla entries
unchanged. `tags/items/gliders.json` already used optional entries; there are no other tag files.

**D. Advancements without Waystones** - `advancements/root.json` icon `waystones:mossy_waystone` ->
`minecraft:lodestone` (`"item"` key is correct for 1.20.1). No other advancement uses an optional-mod item.

## Tests run

Dev server `./gradlew runServer` (headless, EULA accepted, seed 12345). A temporary dev-only check class (NOT
committed, removed before the final build) printed all 22 `totw_modded:has_structure/*` tags, the loaded
advancements, and ran /locate.

### Run 1: no optional mods
All 20 `curse.maven` dev dependencies (Waystones, Aether, Twilight Forest, Rats, Ad Astra, Create, JEI, ...)
commented out of build.gradle for this run only (NOT committed). Fresh world.
```
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/aether_tower loaded=true size=0 = []
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/badlands_tower loaded=true size=3 = [minecraft:badlands, minecraft:eroded_badlands, minecraft:wooded_badlands]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/derelict_grass_tower loaded=true size=18 = [minecraft:cherry_grove, minecraft:forest, minecraft:frozen_peaks, minecraft:jagged_peaks, minecraft:meadow, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_taiga, minecraft:plains, minecraft:savanna, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:stony_peaks, min
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/derelict_tower loaded=true size=9 = [minecraft:cherry_grove, minecraft:frozen_peaks, minecraft:jagged_peaks, minecraft:meadow, minecraft:snowy_slopes, minecraft:stony_peaks, minecraft:windswept_forest, minecraft:windswept_gravelly_hills, minecraft:windswept_hills]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/desert_tower loaded=true size=1 = [minecraft:desert]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/end_tower loaded=true size=2 = [minecraft:end_highlands, minecraft:end_midlands]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/everbright_tower loaded=true size=0 = []
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/everdawn_tower loaded=true size=0 = []
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/glacio_tower loaded=true size=0 = []
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/ice_tower loaded=true size=5 = [minecraft:frozen_peaks, minecraft:ice_spikes, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/jungle_tower loaded=true size=3 = [minecraft:bamboo_jungle, minecraft:jungle, minecraft:sparse_jungle]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/mars_tower loaded=true size=0 = []
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/mercury_tower loaded=true size=0 = []
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/moon_tower loaded=true size=0 = []
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/nether_tower loaded=true size=5 = [minecraft:basalt_deltas, minecraft:crimson_forest, minecraft:nether_wastes, minecraft:soul_sand_valley, minecraft:warped_forest]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/ocean_tower loaded=true size=1 = [minecraft:deep_ocean]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/ocean_warm_tower loaded=true size=1 = [minecraft:deep_lukewarm_ocean]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/ratlantis_tower loaded=true size=0 = []
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/regular_tower loaded=true size=23 = [minecraft:birch_forest, minecraft:cherry_grove, minecraft:dark_forest, minecraft:flower_forest, minecraft:forest, minecraft:frozen_peaks, minecraft:grove, minecraft:jagged_peaks, minecraft:meadow, minecraft:old_growth_birch_forest, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/tw_canopy_tower loaded=true size=0 = []
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/tw_mangrove_tower loaded=true size=0 = []
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/venus_tower loaded=true size=0 = []
[Server thread/INFO] [TOTW-DEVCHECK/]: ADVANCEMENTS loaded for totw_modded (6): [totw_modded:derelict_grass_tower, totw_modded:derelict_tower, totw_modded:ice_tower, totw_modded:jungle_tower, totw_modded:regular_tower, totw_modded:root]
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:regular
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:regular is at [256, ~, -672] (659 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:ice is at [1024, ~, -1264] (1542 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:derelict_grass
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:derelict_grass is at [-432, ~, -1344] (1414 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:jungle
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:jungle is at [-640, ~, -704] (996 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: DEVCHECK DONE
```
`grep "Couldn't load"` and `grep "Parsing error"`: no lines. All 22 tags load, all 6 advancements load.
Warnings/errors mentioning totw_modded, tags, advancements, loot or structures: **none** (only generic dev lines:
offline mode, Forge config auto-correct, yggdrasil key, mod file parser notes for Forge's own jars).

### Run 2: with the supported mods present (the branch's normal dev setup)
Shows that towers still get those mods' biomes:
```
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/aether_tower loaded=true size=4 = [aether:skyroot_forest, aether:skyroot_grove, aether:skyroot_meadow, aether:skyroot_woodland]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/badlands_tower loaded=true size=3 = [minecraft:badlands, minecraft:eroded_badlands, minecraft:wooded_badlands]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/derelict_grass_tower loaded=true size=18 = [minecraft:cherry_grove, minecraft:forest, minecraft:frozen_peaks, minecraft:jagged_peaks, minecraft:meadow, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_taiga, minecraft:
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/derelict_tower loaded=true size=9 = [minecraft:cherry_grove, minecraft:frozen_peaks, minecraft:jagged_peaks, minecraft:meadow, minecraft:snowy_slopes, minecraft:stony_peaks, minecraft:windswept_forest, minecraft:windswept_gravelly
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/desert_tower loaded=true size=1 = [minecraft:desert]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/end_tower loaded=true size=2 = [minecraft:end_highlands, minecraft:end_midlands]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/everbright_tower loaded=true size=0 = []
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/everdawn_tower loaded=true size=0 = []
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/glacio_tower loaded=true size=2 = [ad_astra:glacio_ice_peaks, ad_astra:glacio_snowy_barrens]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/ice_tower loaded=true size=5 = [minecraft:frozen_peaks, minecraft:ice_spikes, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/jungle_tower loaded=true size=3 = [minecraft:bamboo_jungle, minecraft:jungle, minecraft:sparse_jungle]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/mars_tower loaded=true size=2 = [ad_astra:martian_canyon_creek, ad_astra:martian_wastelands]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/mercury_tower loaded=true size=1 = [ad_astra:mercury_deltas]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/moon_tower loaded=true size=1 = [ad_astra:lunar_wastelands]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/nether_tower loaded=true size=5 = [minecraft:basalt_deltas, minecraft:crimson_forest, minecraft:nether_wastes, minecraft:soul_sand_valley, minecraft:warped_forest]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/ocean_tower loaded=true size=1 = [minecraft:deep_ocean]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/ocean_warm_tower loaded=true size=1 = [minecraft:deep_lukewarm_ocean]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/ratlantis_tower loaded=true size=0 = []
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/regular_tower loaded=true size=23 = [minecraft:birch_forest, minecraft:cherry_grove, minecraft:dark_forest, minecraft:flower_forest, minecraft:forest, minecraft:frozen_peaks, minecraft:grove, minecraft:jagged_peaks, minecraft:mead
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/tw_canopy_tower loaded=true size=3 = [twilightforest:forest, twilightforest:mushroom_forest, twilightforest:spooky_forest]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/tw_mangrove_tower loaded=true size=2 = [twilightforest:fire_swamp, twilightforest:swamp]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/venus_tower loaded=true size=1 = [ad_astra:infernal_venus_barrens]
[Server thread/INFO] [TOTW-DEVCHECK/]: ADVANCEMENTS loaded for totw_modded (6): [totw_modded:derelict_grass_tower, totw_modded:derelict_tower, totw_modded:ice_tower, totw_modded:jungle_tower, totw_modded:regular_tower, totw_modded:root]
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:regular
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:ice
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:derelict_grass
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:jungle
```
- Aether, Ad Astra and Twilight Forest biomes are in the tags as before.
- ratlantis_tower is empty because Rats logs "Ratlantis datapack is disabled for this world" (Ratlantis is off by
  default in that Rats version), so `rats:ratlantis` does not exist in this world. Same as before the fix.
- everbright/everdawn are empty because Blue Skies is not in the dev setup.
- No "Couldn't load tag" for totw_modded in this run either.
- During this run, update checks by other mods (Twilight Forest, CraftTweaker) to gh.tamaized.com,
  updates.blamejared.com and blamejared.com were blocked by the sandbox network. Not needed for the build or test.

The "before" state (base tag files) was reproduced on 1.20.1-fabric: 11 "Couldn't load tag" errors plus the
root advancement parse error and 0 totw_modded advancements loaded. Same vanilla tag and advancement loader as here.

## Not done
- No separate "before" dev run on Forge (shown on 1.20.1-fabric with the same files).
- No in-game visual check (Zach does that).
