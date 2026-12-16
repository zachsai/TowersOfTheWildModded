# 26.3-forge

- Fix branch: `fix/ice-snowy-26.3-forge`
- Base: `origin/26.3-forge` @ `db147c3e72184e61fa74fd7c52db957d9c0df9eb`
- New head: `c631d18adfeecda695e34d178fb7ccc5ee7cab7a`
- mod_version: 1.2.2 -> 1.2.3
- Java used: openjdk version "25.0.5.1" 2026-11-17 LTS (toolchain JavaLanguageVersion 25 per build.gradle)
- Jar (unrenamed, from build/libs): `totw_modded-forge-26.3-1.2.3.jar`
- sha256: `9981ee5ed36c14450be7bf4e1851cf82ba48f896369e6cd3b32eb8ace6a55e61`
- ice_tower.json source: byte-identical to `origin/26.4-forge`
- Dev check result: PASS

## Diff vs base (git diff --stat)
```
 gradle.properties                                  |  2 +-
 .../worldgen/biome/has_structure/ice_tower.json    | 33 ++++++++++++++++++++--
 2 files changed, 31 insertions(+), 4 deletions(-)
```

## Jar contents check (ice_tower.json inside jar)
```
{"replace":false,"values":[{"id":"minecraft:snowy_plains"},{"id":"minecraft:snowy_slopes"},{"id":"minecraft:snowy_taiga"},{"id":"minecraft:frozen_peaks"},{"id":"minecraft:ice_spikes"},{"id":"minecraft:grove"},{"id":"minecraft:jagged_peaks"},{"id":"#c:is_snowy","required":false}],"remove":[{"id":"#c:is_ocean","required":false},{"id":"#c:is_river","required":false},{"id":"#c:is_beach","required":false},{"id":"#c:is_aquatic_icy","required":false},{"id":"#c:is_stony_shores","required":false},"minecraft:snowy_beach","minecraft:frozen_river","minecraft:frozen_ocean","minecraft:deep_frozen_ocean","minecraft:stony_shore"]}
```

## grep ice_tower / #c:is_cold (base branch, tracked files)
```
runs/client/saves/New World (1)/advancements/380df991-f603-344c-a090-369bad2a924a.json:20:  "totw_modded:ice_tower": {
src/main/resources/data/totw_modded/tags/worldgen/biome/has_structure/ice_tower.json:20:      "id": "#c:is_cold/overworld",
src/main/resources/data/totw_modded/worldgen/structure/ice.json:3:    "biomes": "#totw_modded:has_structure/ice_tower",
src/main/resources/data/totw_modded/worldgen/template_pool/ice/bottom.json:9:                "location": "totw_modded:ice/ice_tower_bottom",
src/main/resources/data/totw_modded/worldgen/template_pool/ice/top.json:9:                "location": "totw_modded:ice/waystone_ice_tower_top",
-- tracked files with ice_tower in the name:
src/main/resources/data/totw_modded/advancement/ice_tower.json
src/main/resources/data/totw_modded/structure/ice/ice_tower_bottom.nbt
src/main/resources/data/totw_modded/structure/ice/waystone_ice_tower_top.nbt
src/main/resources/data/totw_modded/tags/worldgen/biome/has_structure/ice_tower.json
```
Only has_structure/ice_tower.json needed changing; worldgen/structure/ice.json just points at the tag (`#totw_modded:has_structure/ice_tower`); other hits are names/save files only. No biome modifiers or other #c:is_cold users.

## Dev check (headless dev server, runServer --nogui, seed 12345, no optional mods, temp check class removed before build)
Note: the regular-tower /locate command runs from world spawn; the DEVCHECK line next to it re-locates from 0,0, so the coordinates differ.
```
DEVCHECK seed=12345
DEVCHECK tag #totw_modded:has_structure/ice_tower size=7
DEVCHECK tag entry: minecraft:frozen_peaks
DEVCHECK tag entry: minecraft:grove
DEVCHECK tag entry: minecraft:ice_spikes
DEVCHECK tag entry: minecraft:jagged_peaks
DEVCHECK tag entry: minecraft:snowy_plains
DEVCHECK tag entry: minecraft:snowy_slopes
DEVCHECK tag entry: minecraft:snowy_taiga
DEVCHECK reference #c:is_snowy (8): [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
DEVCHECK   in #c:is_snowy but NOT in ice_tower tag (removed/excluded): [minecraft:snowy_beach]
DEVCHECK reference #c:is_cold/overworld (20): [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:stony_shore, minecraft:taiga, minecraft:windswept_forest, minecraft:windswept_gravelly_hills, minecraft:windswept_hills]
DEVCHECK   in #c:is_cold/overworld but NOT in ice_tower tag (removed/excluded): [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_river, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_taiga, minecraft:snowy_beach, minecraft:stony_shore, minecraft:taiga, minecraft:windswept_forest, minecraft:windswept_gravelly_hills, minecraft:windswept_hills]
DEVCHECK tag exact match expected 7: PASS
DEVCHECK tag forbidden entries: none PASS
DEVCHECK cmd: /execute positioned 0 64 0 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: System chat: The nearest totw_modded:ice is at [208, ~, 1024] (1044 blocks away)
DEVCHECK locate ice from 0,0 -> 208,1024 surfaceY=66 biome=minecraft:snowy_taiga PASS
DEVCHECK cmd: /execute positioned 20000 64 0 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: System chat: The nearest totw_modded:ice is at [18976, ~, 928] (1381 blocks away)
DEVCHECK locate ice from 20000,0 -> 18976,928 surfaceY=67 biome=minecraft:snowy_plains PASS
DEVCHECK cmd: /execute positioned -20000 64 0 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: System chat: The nearest totw_modded:ice is at [-22928, ~, 3024] (4209 blocks away)
DEVCHECK locate ice from -20000,0 -> -22928,3024 surfaceY=72 biome=minecraft:ice_spikes PASS
DEVCHECK cmd: /execute positioned 0 64 20000 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: System chat: The nearest totw_modded:ice is at [1456, ~, 20960] (1744 blocks away)
DEVCHECK locate ice from 0,20000 -> 1456,20960 surfaceY=74 biome=minecraft:snowy_plains PASS
DEVCHECK cmd: /execute positioned 0 64 -20000 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: System chat: The nearest totw_modded:ice is at [2320, ~, -22784] (3623 blocks away)
DEVCHECK locate ice from 0,-20000 -> 2320,-22784 surfaceY=71 biome=minecraft:snowy_plains PASS
DEVCHECK cmd: /execute positioned 15000 64 15000 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: System chat: The nearest totw_modded:ice is at [12272, ~, 12448] (3735 blocks away)
DEVCHECK locate ice from 15000,15000 -> 12272,12448 surfaceY=112 biome=minecraft:snowy_plains PASS
DEVCHECK cmd: /execute positioned -15000 64 -15000 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: System chat: The nearest totw_modded:ice is at [-16256, ~, -16272] (1787 blocks away)
DEVCHECK locate ice from -15000,-15000 -> -16256,-16272 surfaceY=95 biome=minecraft:grove PASS
DEVCHECK cmd: /execute positioned 15000 64 -15000 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: System chat: The nearest totw_modded:ice is at [14592, ~, -15024] (408 blocks away)
DEVCHECK locate ice from 15000,-15000 -> 14592,-15024 surfaceY=81 biome=minecraft:snowy_plains PASS
DEVCHECK cmd: /execute positioned -15000 64 15000 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: System chat: The nearest totw_modded:ice is at [-11456, ~, 14640] (3562 blocks away)
DEVCHECK locate ice from -15000,15000 -> -11456,14640 surfaceY=77 biome=minecraft:snowy_plains PASS
DEVCHECK cmd: /execute positioned 8000 64 -12000 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: System chat: The nearest totw_modded:ice is at [5840, ~, -14384] (3216 blocks away)
DEVCHECK locate ice from 8000,-12000 -> 5840,-14384 surfaceY=104 biome=minecraft:snowy_plains PASS
DEVCHECK ice locates found=10/10 biome-in-7=10/10 PASS
[Server thread/INFO] [minecraft/MinecraftServer]: System chat: The nearest totw_modded:regular is at [256, ~, -672] (659 blocks away)
DEVCHECK locate regular from 0,0 -> -528,304 PASS
DEVCHECK DONE
```

## Log lines mentioning totw_modded with WARN/ERROR/exception
```
(end)
```

## Build (clean build)
```
BUILD SUCCESSFUL in 16s
4 actionable tasks: 4 executed
```
