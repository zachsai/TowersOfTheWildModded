# Ice tower snowy-biome check (totw_modded 1.0.10, Forge 1.21)

- Fix commit: a10aee6c2ab88782f950fe01345c72f4967c7e0c on fix/player-feedback-totw-1.21-forge ("Limit ice towers to snowy land biomes")
- Integration: test/bulk-2026-12-14-1.21-forge merge commit 3c10f4ea7940a2e317534f50437e7755d24e0654; tree identical to fix branch (3890c4239d970520323c95a833e9d24dbe4a7811, git diff --stat empty)
- Jar: totw_modded-forge-1.21-1.0.10.jar (./gradlew clean build, Java 21)
- sha256: 02d7ae2d77346fca345de016916fc5847d968da1fe155d1d59fa04e105693078
- mod_version kept at 1.0.10 (unreleased). No version bump needed: 1.0.10 has not been released yet.

## New biome list (ice_tower.json)
values: snowy_plains, snowy_slopes, snowy_taiga, frozen_peaks, ice_spikes, grove, jagged_peaks, #c:is_snowy (optional)
remove: #c:is_ocean, #c:is_river, #c:is_beach, #c:is_aquatic_icy (all optional), snowy_beach, frozen_river, frozen_ocean, deep_frozen_ocean, stony_shore
#c:is_cold/overworld is no longer used.

## Dev check setup
Headless ./gradlew runServer (--nogui), Forge 1.21-51.0.18 dev env, seed 12345, fresh world each mode, no optional mods.
Mode 2 datapack (temporary, not committed) set the c: tags to the Forge 1.21.1-52.1.0 values given in the task;
#c:is_river used = [river, frozen_river]; #c:is_beach = [#minecraft:is_beach]; #c:is_cold = [#c:is_cold/overworld] (value assumed, not given).
Biome per locate read with level.getBiome at the located x,z at terrain surface height (WORLD_SURFACE_WG); y=64 also shown.
Temporary check class and datapack removed before the final build (jar contains no check class).

## Mode 1: dev environment as is (no c: tags)
```
enabled datapacks: [vanilla, mod:totw_modded, mod:forge]
tag #c:is_snowy = []
tag #c:is_aquatic_icy = []
tag #c:is_ocean = []
tag #c:is_beach = []
tag #c:is_river = []
tag #c:is_cold = []
tag #c:is_cold/overworld = []
RESOLVED #totw_modded:has_structure/ice_tower (7) = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
ASSERT no ocean/river/beach/shore/non-snowy taiga/windswept/End: PASS
ASSERT equals expected 7: PASS
locate: The nearest totw_modded:ice is at [208, ~, 1024] (1044 blocks away)
LOCATE totw_modded:ice from 0,64,0 -> 208,~,1024 biome(surface_wg y=66)=minecraft:snowy_taiga biome(y=64)=minecraft:snowy_taiga IN-LIST
locate: The nearest totw_modded:ice is at [18976, ~, 928] (1381 blocks away)
LOCATE totw_modded:ice from 20000,64,0 -> 18976,~,928 biome(surface_wg y=67)=minecraft:snowy_plains biome(y=64)=minecraft:snowy_plains IN-LIST
locate: The nearest totw_modded:ice is at [-22928, ~, 3024] (4209 blocks away)
LOCATE totw_modded:ice from -20000,64,0 -> -22928,~,3024 biome(surface_wg y=72)=minecraft:ice_spikes biome(y=64)=minecraft:ice_spikes IN-LIST
locate: The nearest totw_modded:ice is at [1456, ~, 20960] (1744 blocks away)
LOCATE totw_modded:ice from 0,64,20000 -> 1456,~,20960 biome(surface_wg y=74)=minecraft:snowy_plains biome(y=64)=minecraft:snowy_plains IN-LIST
locate: The nearest totw_modded:ice is at [2320, ~, -22784] (3623 blocks away)
LOCATE totw_modded:ice from 0,64,-20000 -> 2320,~,-22784 biome(surface_wg y=71)=minecraft:snowy_plains biome(y=64)=minecraft:snowy_plains IN-LIST
locate: The nearest totw_modded:ice is at [12272, ~, 12448] (3735 blocks away)
LOCATE totw_modded:ice from 15000,64,15000 -> 12272,~,12448 biome(surface_wg y=112)=minecraft:snowy_plains biome(y=64)=minecraft:snowy_plains IN-LIST
locate: The nearest totw_modded:ice is at [-16256, ~, -16272] (1787 blocks away)
LOCATE totw_modded:ice from -15000,64,-15000 -> -16256,~,-16272 biome(surface_wg y=95)=minecraft:grove biome(y=64)=minecraft:grove IN-LIST
locate: The nearest totw_modded:ice is at [14592, ~, -15024] (408 blocks away)
LOCATE totw_modded:ice from 15000,64,-15000 -> 14592,~,-15024 biome(surface_wg y=81)=minecraft:snowy_plains biome(y=64)=minecraft:dripstone_caves IN-LIST
locate: The nearest totw_modded:ice is at [-11456, ~, 14640] (3562 blocks away)
LOCATE totw_modded:ice from -15000,64,15000 -> -11456,~,14640 biome(surface_wg y=77)=minecraft:snowy_plains biome(y=64)=minecraft:snowy_plains IN-LIST
locate: The nearest totw_modded:ice is at [6624, ~, 3904] (1528 blocks away)
LOCATE totw_modded:ice from 6784,64,2384 -> 6624,~,3904 biome(surface_wg y=132)=minecraft:grove biome(y=64)=minecraft:lush_caves IN-LIST
locate: The nearest totw_modded:regular is at [-528, ~, 304] (609 blocks away)
LOCATE totw_modded:regular from 0,64,0 -> -528,~,304 biome(surface_wg y=119)=minecraft:plains biome(y=64)=minecraft:plains
locate: The nearest totw_modded:regular is at [18944, ~, 112] (1061 blocks away)
LOCATE totw_modded:regular from 20000,64,0 -> 18944,~,112 biome(surface_wg y=67)=minecraft:taiga biome(y=64)=minecraft:taiga
locate: The nearest totw_modded:regular is at [-19888, ~, 112] (158 blocks away)
LOCATE totw_modded:regular from -20000,64,0 -> -19888,~,112 biome(surface_wg y=63)=minecraft:taiga biome(y=64)=minecraft:taiga
DONE
```

## Mode 2: with Forge 52.1.0 c: tags datapack
```
enabled datapacks: [vanilla, mod:totw_modded, mod:forge, file/ctags_pack]
tag #c:is_snowy = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
tag #c:is_aquatic_icy = [minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_river]
tag #c:is_ocean = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:deep_lukewarm_ocean, minecraft:deep_ocean, minecraft:frozen_ocean, minecraft:lukewarm_ocean, minecraft:ocean, minecraft:warm_ocean]
tag #c:is_beach = [minecraft:beach, minecraft:snowy_beach]
tag #c:is_river = [minecraft:frozen_river, minecraft:river]
tag #c:is_cold = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:stony_shore, minecraft:taiga, minecraft:windswept_forest, minecraft:windswept_gravelly_hills, minecraft:windswept_hills]
tag #c:is_cold/overworld = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:stony_shore, minecraft:taiga, minecraft:windswept_forest, minecraft:windswept_gravelly_hills, minecraft:windswept_hills]
RESOLVED #totw_modded:has_structure/ice_tower (7) = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
ASSERT no ocean/river/beach/shore/non-snowy taiga/windswept/End: PASS
ASSERT equals expected 7: PASS
locate: The nearest totw_modded:ice is at [208, ~, 1024] (1044 blocks away)
LOCATE totw_modded:ice from 0,64,0 -> 208,~,1024 biome(surface_wg y=66)=minecraft:snowy_taiga biome(y=64)=minecraft:snowy_taiga IN-LIST
locate: The nearest totw_modded:ice is at [18976, ~, 928] (1381 blocks away)
LOCATE totw_modded:ice from 20000,64,0 -> 18976,~,928 biome(surface_wg y=67)=minecraft:snowy_plains biome(y=64)=minecraft:snowy_plains IN-LIST
locate: The nearest totw_modded:ice is at [-22928, ~, 3024] (4209 blocks away)
LOCATE totw_modded:ice from -20000,64,0 -> -22928,~,3024 biome(surface_wg y=72)=minecraft:ice_spikes biome(y=64)=minecraft:ice_spikes IN-LIST
locate: The nearest totw_modded:ice is at [1456, ~, 20960] (1744 blocks away)
LOCATE totw_modded:ice from 0,64,20000 -> 1456,~,20960 biome(surface_wg y=74)=minecraft:snowy_plains biome(y=64)=minecraft:snowy_plains IN-LIST
locate: The nearest totw_modded:ice is at [2320, ~, -22784] (3623 blocks away)
LOCATE totw_modded:ice from 0,64,-20000 -> 2320,~,-22784 biome(surface_wg y=71)=minecraft:snowy_plains biome(y=64)=minecraft:snowy_plains IN-LIST
locate: The nearest totw_modded:ice is at [12272, ~, 12448] (3735 blocks away)
LOCATE totw_modded:ice from 15000,64,15000 -> 12272,~,12448 biome(surface_wg y=112)=minecraft:snowy_plains biome(y=64)=minecraft:snowy_plains IN-LIST
locate: The nearest totw_modded:ice is at [-16256, ~, -16272] (1787 blocks away)
LOCATE totw_modded:ice from -15000,64,-15000 -> -16256,~,-16272 biome(surface_wg y=95)=minecraft:grove biome(y=64)=minecraft:grove IN-LIST
locate: The nearest totw_modded:ice is at [14592, ~, -15024] (408 blocks away)
LOCATE totw_modded:ice from 15000,64,-15000 -> 14592,~,-15024 biome(surface_wg y=81)=minecraft:snowy_plains biome(y=64)=minecraft:dripstone_caves IN-LIST
locate: The nearest totw_modded:ice is at [-11456, ~, 14640] (3562 blocks away)
LOCATE totw_modded:ice from -15000,64,15000 -> -11456,~,14640 biome(surface_wg y=77)=minecraft:snowy_plains biome(y=64)=minecraft:snowy_plains IN-LIST
locate: The nearest totw_modded:ice is at [6624, ~, 3904] (1528 blocks away)
LOCATE totw_modded:ice from 6784,64,2384 -> 6624,~,3904 biome(surface_wg y=132)=minecraft:grove biome(y=64)=minecraft:lush_caves IN-LIST
locate: The nearest totw_modded:regular is at [-528, ~, 304] (609 blocks away)
LOCATE totw_modded:regular from 0,64,0 -> -528,~,304 biome(surface_wg y=119)=minecraft:plains biome(y=64)=minecraft:plains
locate: The nearest totw_modded:regular is at [18944, ~, 112] (1061 blocks away)
LOCATE totw_modded:regular from 20000,64,0 -> 18944,~,112 biome(surface_wg y=67)=minecraft:taiga biome(y=64)=minecraft:taiga
locate: The nearest totw_modded:regular is at [-19888, ~, 112] (158 blocks away)
LOCATE totw_modded:regular from -20000,64,0 -> -19888,~,112 biome(surface_wg y=63)=minecraft:taiga biome(y=64)=minecraft:taiga
DONE
```
Mode 2 resolves to the same 7 biomes as mode 1. #c:is_snowy adds snowy_beach, which is removed again by #c:is_beach and by the explicit minecraft:snowy_beach entry.

Note on y=64 column: some located spots read dripstone_caves / lush_caves at y=64 because the terrain there is high (y=81 / y=132); the surface biome is snowy_plains / grove, which is what structure placement uses.

## Other files that mention ice towers or c: cold tags (grep)
- worldgen/structure/ice.json: biomes = #totw_modded:has_structure/ice_tower only. Unchanged.
- worldgen/structure_set/overworld.json: lists totw_modded:ice with weight 1 (placement only, no biomes). Unchanged.
- worldgen/template_pool/ice/top.json, bottom.json: tower pieces only. Unchanged.
- advancement/ice_tower.json: triggers on structure totw_modded:ice. Unchanged.
- No other file references #c:is_cold. Nothing else pulls cold biomes into the ice tower.
- For info: regular_tower.json and derelict_grass_tower.json include #minecraft:is_taiga / #c:is_taiga / mountain / hill tags, and derelict_tower.json includes mountain / hill, so those towers (not ice towers) can still appear in taiga, snowy taiga and peaks. Unchanged (out of scope).

## Errors
- No totw_modded, tag or structure errors in either log.
- Only environment noise: "Failed to request yggdrasil public key" (api.minecraftservices.com not reachable from the sandbox, offline mode) and Netty Unsafe reflection debug traces.
- The dev server hung on shutdown after saving (Yggdrasil key thread); it was stopped after "All dimensions are saved", so Gradle reported a failed run for that step. Not mod-related.
