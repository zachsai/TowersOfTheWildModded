# Ice towers: snowy land biomes only (1.21 Fabric, version 1.0.11)

## Result
Ice towers now spawn only in 7 snowy land biomes: snowy plains, snowy slopes, snowy taiga, frozen peaks, ice spikes, grove, jagged peaks.
Checked on a headless dev server, seed 12345: 11 of 11 located ice towers were in one of these 7 biomes. Regular towers still locate. No mod loading errors.

## Jar in this branch
- `totw_modded-fabric-1.21-1.0.11.jar` was built from the INTEGRATION branch `test/bulk-2026-12-14-1.21-fabric` at merge 5c17c862c3eac0a7d8d1750cda5337b6a6386325. This is the jar to test.
- sha256 ffdc72bbdac4ec8f47c5c50c362d1cad8cb0e74229f0d2c2b88e30661c1ef9d9 (replaces the old deliverable ae8d4507877a7282c029c04ed8be60f9b41b85dfc25ec4869adb4aefb0536502)
- For comparison only (not delivered): fix-branch jar at e5b69e3 had sha256 2560b2111f5d98d131c38538606d6621d104c24ef30e291acc3f95579c277db7. It differs because the integration branch also includes fix/1.21-fabric-description.
- Built with Java 21, `./gradlew clean build`. Version unchanged (1.0.11).

## Commits
- Fix commit on fix/player-feedback-totw-1.21-fabric: e5b69e3b2d9e3a99c9892a2be5e816149745f235 "Limit ice towers to snowy land biomes" (parent 1dcabd99, fast-forward push)
- Integration merge on test/bulk-2026-12-14-1.21-fabric: 5c17c862c3eac0a7d8d1750cda5337b6a6386325 (parents ccb27a5 + e5b69e3, clean merge, no conflicts)
- Tree sha: fix branch 6d64b8e0e5c4658b8190385d9316f705327cb09c, integration b34327ab4b42deeab1d589980d41d5732f5aded4. They differ only in src/main/resources/fabric.mod.json (the description change from fix/1.21-fabric-description), as expected.

## What changed
`data/totw_modded/tags/worldgen/biome/has_structure/ice_tower.json` is now just the 7 biomes, `"replace": false`, no `#c:is_snowy`, no remove key.
Removed from the old list: minecraft:taiga, minecraft:old_growth_pine_taiga, minecraft:snowy_beach, minecraft:frozen_river, and `#c:is_snowy` (which pulled in snowy_beach).

## Removal mechanisms tried (none work on Fabric API 0.100.6+1.21)
A temporary world datapack defined three test tags, each `#c:is_snowy` plus snowy_beach removed a different way. All three still contained snowy_beach, so none of them do anything here. That is why the plain 7-biome list is used.
- `"remove": ["minecraft:snowy_beach"]` -> 8 biomes, snowy_beach still present
- `"fabric:remove": ["minecraft:snowy_beach"]` -> 8 biomes, snowy_beach still present
- `"exclude": ["minecraft:snowy_beach"]` -> 8 biomes, snowy_beach still present

## Other places checked (grep of src/)
- `worldgen/structure/ice.json` uses `#totw_modded:has_structure/ice_tower` only. No change needed.
- `worldgen/structure_set/overworld.json` lists totw_modded:ice with weight 1. It does not choose biomes. No change needed.
- No other totw_modded biome tag includes ice_tower or cold tags. glacio_tower.json mentions ad_astra ice/snowy biomes but is for the separate Glacio tower.
- No `data/c` or `data/minecraft` tag overrides in the mod.
- Java: only TowersOfTheWildModded.java (logs a startup line). No biome modifiers or worldgen code.

## Dev check output (integration branch, seed 12345, no optional mods)
The check class and datapack were temporary and are not in any commit or in the jar.
```
seed=12345
#totw_modded:has_structure/ice_tower (7) = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
ice_tower EXACT 7 ASSERT: PASS
#c:is_snowy (8) = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
#c:is_ocean (9) = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:deep_lukewarm_ocean, minecraft:deep_ocean, minecraft:frozen_ocean, minecraft:lukewarm_ocean, minecraft:ocean, minecraft:warm_ocean]
#c:is_beach (2) = [minecraft:beach, minecraft:snowy_beach]
#c:is_river (2) = [minecraft:frozen_river, minecraft:river]
#c:is_cold/overworld (15) = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:taiga]
#totwcheck:remove_test (8) snowy_beach_present=true = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
#totwcheck:fabric_remove_test (8) snowy_beach_present=true = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
#totwcheck:exclude_test (8) snowy_beach_present=true = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
LOCATE from 0,0 -> The nearest totw_modded:ice is at [208, ~, 1024] (1044 blocks away) || biome@surface(y=70)=minecraft:snowy_taiga biome@y64=minecraft:snowy_taiga OK
LOCATE from 20000,0 -> The nearest totw_modded:ice is at [18976, ~, 928] (1381 blocks away) || biome@surface(y=66)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from -20000,0 -> The nearest totw_modded:ice is at [-22928, ~, 3024] (4209 blocks away) || biome@surface(y=73)=minecraft:ice_spikes biome@y64=minecraft:ice_spikes OK
LOCATE from 0,20000 -> The nearest totw_modded:ice is at [1456, ~, 20960] (1744 blocks away) || biome@surface(y=75)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from 0,-20000 -> The nearest totw_modded:ice is at [2320, ~, -22784] (3623 blocks away) || biome@surface(y=72)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from 20000,20000 -> The nearest totw_modded:ice is at [18832, ~, 19552] (1250 blocks away) || biome@surface(y=65)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from -20000,-20000 -> The nearest totw_modded:ice is at [-22912, ~, -20640] (2981 blocks away) || biome@surface(y=64)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from 20000,-20000 -> The nearest totw_modded:ice is at [22464, ~, -20656] (2549 blocks away) || biome@surface(y=147)=minecraft:grove biome@y64=minecraft:forest OK
LOCATE from -20000,20000 -> The nearest totw_modded:ice is at [-20848, ~, 18960] (1341 blocks away) || biome@surface(y=64)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from 6784,2384 -> The nearest totw_modded:ice is at [3840, ~, 0] (3788 blocks away) || biome@surface(y=104)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from 10000,-10000 -> The nearest totw_modded:ice is at [5040, ~, -14192] (6494 blocks away) || biome@surface(y=67)=minecraft:snowy_plains biome@y64=minecraft:frozen_river OK
LOCATE regular -> The nearest totw_modded:regular is at [256, ~, -672] (659 blocks away) OK
OVERALL PASS
```
Notes on the locate lines:
- "surface" = biome at the top block (WORLD_SURFACE heightmap) at the located x,z. All 11 are in the 7-biome list.
- y=64 is also printed as asked. Two differ from surface and that is expected: 22464,-20656 is a mountain (surface y=147, grove); y=64 is underground and reads forest. 5040,-14192 surface is snowy_plains (y=67); y=64 reads frozen_river because a river runs just below/next to it. The game checks the biome at the tower's surface position, not y=64.

## Things that failed or were unexpected
- First runServer attempt failed: repo.maven.apache.org returned 429 Too Many Requests (jline-terminal-3.20.0.jar). Retried after a short wait, worked.
- First check run read surface height as y=-64 because chunks were not loaded yet, so it looked up underground biomes (deep_dark, frozen_river) and failed. Fixed the check to load the chunk first; rerun on a fresh world passed 11/11. Tag results were identical in both runs.
- Log noise not related to the mod: offline-mode warnings, "Failed to request yggdrasil public key" (no internet to Mojang), Fabric untranslated-item-tags dev warning, and the existing loader warning that version "fabric-1.21-1.0.11" is not SemVer. No totw_modded tag, structure or loading errors.
