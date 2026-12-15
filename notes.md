# Towers of the Wild Modded 26.4 Fabric: ice towers limited to snowy land biomes

## Result
- Branch redesign/nether-end-towers-26.4-fabric (PR #48): commit c78f391f6f195e10da59cb58b18a779ed1217912 (parent 157f802e), "Limit ice towers to snowy land biomes". Only file changed: src/main/resources/data/totw_modded/tags/worldgen/biome/has_structure/ice_tower.json
- Integration branch test/bulk-2026-12-14-26.4-fabric: merge commit ff8571cec282e7f2631477929f192815174b8ef1 (clean, no-ff).
- Tree check: before both branches were 9f0631cd; after both are 626f54c98b39d8223097f2442fc2b2cf356bf3df (identical).
- Jar: totw_modded-fabric-26.4-1.2.2.jar (name exactly as Gradle produced it), mod version stays 1.2.2. sha256 in SHA256SUMS:
  9a238f53eb1b360d4f2b18df006c98bcba9b6a01cea635cc4879c3b2af2b9e0a
  Old deliverable jar sha256 was 5d1eecdb3f90c008eb81d878df60baa83f8886cf2e80dd4b06bfc0555d1aaab9.
- Built with Java 25 (Temurin 25.0.5), Gradle 9.9.4, Loom 1.20.1, Fabric API 0.169.3+26.4, ./gradlew clean build. The -sources jar is not delivered.

## New ice_tower.json
Plain list of 7 biomes, no #c:is_snowy, no #c:is_cold/overworld, no remove key:
snowy_plains, snowy_slopes, snowy_taiga, frozen_peaks, ice_spikes, grove, jagged_peaks

## Old ice_tower.json (before this change)
5 snowy biomes + #c:is_cold/overworld, with "fabric:remove": [#c:is_ocean]. In the dev server it resolved to 17 biomes:
snowy_plains, snowy_slopes, snowy_taiga, frozen_peaks, ice_spikes, taiga, old_growth_pine_taiga, old_growth_spruce_taiga, windswept_hills, windswept_gravelly_hills, windswept_forest, grove, jagged_peaks, stony_shore, snowy_beach, frozen_river, ice_caves
This is why an ice tower could appear on a rocky shore (stony_shore).

## Remove key test (unexpected result)
The belief was that a remove key does nothing on Fabric. On this exact Fabric API (0.169.3+26.4, fabric-tag-api-v1 2.1.20) the test showed:
- "fabric:remove" DOES work: a test tag {#c:is_snowy, "fabric:remove": [snowy_beach]} resolved to 7 biomes (snowy_beach gone). The old file's "fabric:remove" #c:is_ocean also worked: cold/frozen oceans from #c:is_cold/overworld were removed (see old list above, no oceans).
- "remove" (no prefix) does NOT work: same test tag with "remove" still resolved to all 8 #c:is_snowy biomes.
So the old ocean fix did remove oceans; the shore/beach/river/taiga leak came from #c:is_cold/overworld, which the remove did not cover.
Decision: still ship the plain 7 list (the default). It gives exactly the 7 biomes no matter what other mods add to #c:is_snowy, and matches the 1.21 Forge fix (PR #88).

## Dev check (headless runServer --nogui, seed 12345, no optional mods, temporary check class + temporary datapack, both removed before the final build and not committed)
Resolved tags:
- TAG #totw_modded:has_structure/ice_tower (7): [minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:frozen_peaks, minecraft:ice_spikes, minecraft:grove, minecraft:jagged_peaks]
- TAG #c:is_snowy (8): [minecraft:snowy_beach, minecraft:snowy_plains, minecraft:ice_spikes, minecraft:snowy_taiga, minecraft:grove, minecraft:snowy_slopes, minecraft:jagged_peaks, minecraft:frozen_peaks]
- TAG #c:is_ocean (9): [minecraft:deep_frozen_ocean, minecraft:deep_cold_ocean, minecraft:deep_ocean, minecraft:deep_lukewarm_ocean, minecraft:frozen_ocean, minecraft:ocean, minecraft:cold_ocean, minecraft:lukewarm_ocean, minecraft:warm_ocean]
- TAG #c:is_beach (2): [minecraft:beach, minecraft:snowy_beach]
- TAG #c:is_river (2): [minecraft:river, minecraft:frozen_river]
- TAG #c:is_cold/overworld (21): [minecraft:taiga, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_taiga, minecraft:windswept_hills, minecraft:windswept_gravelly_hills, minecraft:windswept_forest, minecraft:snowy_plains, minecraft:ice_spikes, minecraft:grove, minecraft:snowy_slopes, minecraft:jagged_peaks, minecraft:frozen_peaks, minecraft:stony_shore, minecraft:snowy_beach, minecraft:snowy_taiga, minecraft:frozen_river, minecraft:cold_ocean, minecraft:frozen_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:ice_caves]
- TAG #totwcheck:old_ice_tower (17): [minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:frozen_peaks, minecraft:ice_spikes, minecraft:taiga, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_taiga, minecraft:windswept_hills, minecraft:windswept_gravelly_hills, minecraft:windswept_forest, minecraft:grove, minecraft:jagged_peaks, minecraft:stony_shore, minecraft:snowy_beach, minecraft:frozen_river, minecraft:ice_caves]
- TAG #totwcheck:snowy_with_remove (8): [minecraft:snowy_beach, minecraft:snowy_plains, minecraft:ice_spikes, minecraft:snowy_taiga, minecraft:grove, minecraft:snowy_slopes, minecraft:jagged_peaks, minecraft:frozen_peaks]
- TAG #totwcheck:snowy_with_fabric_remove (7): [minecraft:snowy_plains, minecraft:ice_spikes, minecraft:snowy_taiga, minecraft:grove, minecraft:snowy_slopes, minecraft:jagged_peaks, minecraft:frozen_peaks]

Assert ice_tower is exactly the 7 biomes (as is): PASS

## /locate lines (execute positioned X 64 Z run locate structure ...). Biome read at the located x,z at world surface height (WORLD_SURFACE_WG, which the structure uses), plus y=64 and chunk centre
- LOCATE from (0,0) totw_modded:ice -> x=208 z=1024 surfaceY(WG)=72 surfaceY(final)=72 biome@surface=minecraft:snowy_taiga biome@y64=minecraft:snowy_taiga biome@chunkCenterSurface=minecraft:snowy_taiga IN-LIST :: The nearest totw_modded:ice is at [208, ~, 1024] (1044 blocks away)
- LOCATE from (20000,0) totw_modded:ice -> x=18976 z=928 surfaceY(WG)=66 surfaceY(final)=66 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains biome@chunkCenterSurface=minecraft:snowy_plains IN-LIST :: The nearest totw_modded:ice is at [18976, ~, 928] (1381 blocks away)
- LOCATE from (-20000,0) totw_modded:ice -> x=-22928 z=3024 surfaceY(WG)=73 surfaceY(final)=73 biome@surface=minecraft:ice_spikes biome@y64=minecraft:ice_spikes biome@chunkCenterSurface=minecraft:ice_spikes IN-LIST :: The nearest totw_modded:ice is at [-22928, ~, 3024] (4209 blocks away)
- LOCATE from (0,20000) totw_modded:ice -> x=1456 z=20960 surfaceY(WG)=75 surfaceY(final)=75 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains biome@chunkCenterSurface=minecraft:snowy_plains IN-LIST :: The nearest totw_modded:ice is at [1456, ~, 20960] (1744 blocks away)
- LOCATE from (0,-20000) totw_modded:ice -> x=2320 z=-22784 surfaceY(WG)=72 surfaceY(final)=72 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains biome@chunkCenterSurface=minecraft:snowy_plains IN-LIST :: The nearest totw_modded:ice is at [2320, ~, -22784] (3623 blocks away)
- LOCATE from (20000,20000) totw_modded:ice -> x=18832 z=19552 surfaceY(WG)=65 surfaceY(final)=65 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains biome@chunkCenterSurface=minecraft:snowy_plains IN-LIST :: The nearest totw_modded:ice is at [18832, ~, 19552] (1250 blocks away)
- LOCATE from (-20000,-20000) totw_modded:ice -> x=-22912 z=-20640 surfaceY(WG)=64 surfaceY(final)=64 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains biome@chunkCenterSurface=minecraft:snowy_plains IN-LIST :: The nearest totw_modded:ice is at [-22912, ~, -20640] (2981 blocks away)
- LOCATE from (20000,-20000) totw_modded:ice -> x=22464 z=-20656 surfaceY(WG)=143 surfaceY(final)=143 biome@surface=minecraft:grove biome@y64=minecraft:forest biome@chunkCenterSurface=minecraft:grove IN-LIST :: The nearest totw_modded:ice is at [22464, ~, -20656] (2549 blocks away)
- LOCATE from (-20000,20000) totw_modded:ice -> x=-20848 z=18960 surfaceY(WG)=64 surfaceY(final)=64 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains biome@chunkCenterSurface=minecraft:snowy_plains IN-LIST :: The nearest totw_modded:ice is at [-20848, ~, 18960] (1341 blocks away)
- LOCATE from (6784,2384) totw_modded:ice -> x=3840 z=0 surfaceY(WG)=104 surfaceY(final)=104 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains biome@chunkCenterSurface=minecraft:snowy_plains IN-LIST :: The nearest totw_modded:ice is at [3840, ~, 0] (3788 blocks away)
- LOCATE from (10000,-10000) totw_modded:ice -> x=5040 z=-14192 surfaceY(WG)=67 surfaceY(final)=67 biome@surface=minecraft:snowy_plains biome@y64=minecraft:frozen_river biome@chunkCenterSurface=minecraft:snowy_plains IN-LIST :: The nearest totw_modded:ice is at [5040, ~, -14192] (6494 blocks away)
- LOCATE from (-10000,10000) totw_modded:ice -> x=-11456 z=14640 surfaceY(WG)=78 surfaceY(final)=78 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains biome@chunkCenterSurface=minecraft:snowy_plains IN-LIST :: The nearest totw_modded:ice is at [-11456, ~, 14640] (4863 blocks away)
- LOCATE from (0,0) totw_modded:regular -> x=-528 z=304 surfaceY(WG)=172 surfaceY(final)=172 biome@surface=minecraft:plains biome@y64=minecraft:plains biome@chunkCenterSurface=minecraft:plains :: The nearest totw_modded:regular is at [-528, ~, 304] (609 blocks away)
- LOCATE from (6784,2384) totw_modded:regular -> x=7456 z=3088 surfaceY(WG)=121 surfaceY(final)=121 biome@surface=minecraft:plains biome@y64=minecraft:plains biome@chunkCenterSurface=minecraft:plains :: The nearest totw_modded:regular is at [7456, ~, 3088] (973 blocks away)

All 12 ice tower locates are in one of the 7 biomes at surface height. /locate structure totw_modded:regular works.
Notes on y=64 readings: at (22464,-20656) the surface is y=143 grove, y=64 underground reads forest; at (5040,-14192) the surface is y=67 snowy_plains, y=64 reads frozen_river (3D biome just below the surface). The tower is placed by the surface biome, so both are fine.
First dev run read surface height before the chunks were loaded (gave y=-64 and wrong biomes); fixed by loading the chunk first, second run above is the valid one.

Log: no totw_modded tag, structure or loading error. Only warnings: Fabric Loader says version "fabric-26.4-1.2.2" is not SemVer (pre-existing, harmless), Minecraft services unreachable (offline sandbox), offline mode, untranslated item tags dev warning.

## grep of src/ for anything else pulling cold biomes into ice towers
- worldgen/structure/ice.json: "biomes": "#totw_modded:has_structure/ice_tower" (the only biome source for the ice tower; unchanged)
- worldgen/structure_set/overworld.json: totw_modded:ice weight 1 in the shared overworld set (no biome filter; unchanged)
- advancement/ice_tower.json: references the structure only (unchanged)
- tags/worldgen/biome/has_structure/glacio_tower.json: Ad Astra glacio biomes, separate structure (unchanged)
- Java: only the mod initializer (log line), no biome code. No biome modifiers.
Nothing else needed changing.
