# 26.1.2-fabric

- Fix branch: `fix/ice-snowy-26.1.2-fabric`
- Base: `origin/26.1.2-fabric` @ `9ae3e253546c0f551ebe71dbc5931ddac10ff873`
- New head: `8400cd9e76e5447a758a5aaf72b67dbb7e3f2313`
- mod_version: 1.1.1 -> 1.1.2
- Java used: openjdk version "25.0.5.1" 2026-11-17 (toolchain JavaLanguageVersion 25 per build.gradle)
- Jar (unrenamed, from build/libs): `totw_modded-fabric-26.1.2-1.1.2.jar`
- sha256: `07e55d0bb036c8d7bb60248999f63ec6ea3309765a0d17ab3fb0da19c7b8fb05`
- ice_tower.json source: byte-identical to `origin/26.4-fabric`

## Diff vs base (git diff --stat)
```
 gradle.properties                                                   | 2 +-
 .../totw_modded/tags/worldgen/biome/has_structure/ice_tower.json    | 6 ++++--
 2 files changed, 5 insertions(+), 3 deletions(-)
```

## Jar contents check (ice_tower.json inside jar)
```
{"replace":false,"values":[{"id":"minecraft:snowy_plains"},{"id":"minecraft:snowy_slopes"},{"id":"minecraft:snowy_taiga"},{"id":"minecraft:frozen_peaks"},{"id":"minecraft:ice_spikes"},{"id":"minecraft:grove"},{"id":"minecraft:jagged_peaks"}]}
```

## grep ice_tower / #c:is_cold (base branch, tracked files)
```
runs/client/saves/New World/advancements/380df991-f603-344c-a090-369bad2a924a.json:20:  "totw_modded:ice_tower": {
src/main/resources/data/totw_modded/advancement/ice_tower.json:28:                                "structures": "totw_modded:ice"
src/main/resources/data/totw_modded/tags/worldgen/biome/has_structure/ice_tower.json:20:      "id": "#c:is_cold/overworld",
src/main/resources/data/totw_modded/worldgen/structure/ice.json:3:    "biomes": "#totw_modded:has_structure/ice_tower",
src/main/resources/data/totw_modded/worldgen/structure/ice.json:5:    "start_pool": "totw_modded:ice/bottom",
src/main/resources/data/totw_modded/worldgen/structure_set/overworld.json:12:            "structure": "totw_modded:ice",
src/main/resources/data/totw_modded/worldgen/template_pool/ice/bottom.json:2:    "name": "totw_modded:ice/bottom",
src/main/resources/data/totw_modded/worldgen/template_pool/ice/bottom.json:9:                "location": "totw_modded:ice/ice_tower_bottom",
src/main/resources/data/totw_modded/worldgen/template_pool/ice/top.json:2:    "name": "totw_modded:ice/top",
src/main/resources/data/totw_modded/worldgen/template_pool/ice/top.json:9:                "location": "totw_modded:ice/waystone_ice_tower_top",
```
Only has_structure/ice_tower.json changed; worldgen/structure/ice.json just points at the tag; advancement/template_pool/save-file hits are names only. No biome modifiers or other #c:is_cold users.

## Dev check (headless dev server, runServer --nogui, seed 12345, no optional mods, temp check class removed before build)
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
DEVCHECK tag exact match expected 7: PASS
DEVCHECK tag forbidden entries: none PASS
DEVCHECK cmd: /execute positioned 0 64 0 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [208, ~, 1024] (1044 blocks away)
DEVCHECK locate ice from 0,0 -> 208,1024 surfaceY=66 biome=minecraft:snowy_taiga PASS
DEVCHECK cmd: /execute positioned 20000 64 0 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [18976, ~, 928] (1381 blocks away)
DEVCHECK locate ice from 20000,0 -> 18976,928 surfaceY=67 biome=minecraft:snowy_plains PASS
DEVCHECK cmd: /execute positioned -20000 64 0 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [-22928, ~, 3024] (4209 blocks away)
DEVCHECK locate ice from -20000,0 -> -22928,3024 surfaceY=72 biome=minecraft:ice_spikes PASS
DEVCHECK cmd: /execute positioned 0 64 20000 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [1456, ~, 20960] (1744 blocks away)
DEVCHECK locate ice from 0,20000 -> 1456,20960 surfaceY=74 biome=minecraft:snowy_plains PASS
DEVCHECK cmd: /execute positioned 0 64 -20000 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [2320, ~, -22784] (3623 blocks away)
DEVCHECK locate ice from 0,-20000 -> 2320,-22784 surfaceY=71 biome=minecraft:snowy_plains PASS
DEVCHECK cmd: /execute positioned 15000 64 15000 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [12272, ~, 12448] (3735 blocks away)
DEVCHECK locate ice from 15000,15000 -> 12272,12448 surfaceY=112 biome=minecraft:snowy_plains PASS
DEVCHECK cmd: /execute positioned -15000 64 -15000 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [-16256, ~, -16272] (1787 blocks away)
DEVCHECK locate ice from -15000,-15000 -> -16256,-16272 surfaceY=95 biome=minecraft:grove PASS
DEVCHECK cmd: /execute positioned 15000 64 -15000 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [14592, ~, -15024] (408 blocks away)
DEVCHECK locate ice from 15000,-15000 -> 14592,-15024 surfaceY=81 biome=minecraft:snowy_plains PASS
DEVCHECK cmd: /execute positioned -15000 64 15000 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [-11456, ~, 14640] (3562 blocks away)
DEVCHECK locate ice from -15000,15000 -> -11456,14640 surfaceY=77 biome=minecraft:snowy_plains PASS
DEVCHECK cmd: /execute positioned 8000 64 -12000 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [5840, ~, -14384] (3216 blocks away)
DEVCHECK locate ice from 8000,-12000 -> 5840,-14384 surfaceY=104 biome=minecraft:snowy_plains PASS
DEVCHECK ice locates found=10/10 biome-in-7=10/10 PASS
[Server thread/INFO] (Minecraft) The nearest totw_modded:regular is at [256, ~, -672] (659 blocks away)
DEVCHECK locate regular from 0,0 -> -528,304 PASS
DEVCHECK DONE
```

## Log lines mentioning totw_modded with WARN/ERROR/exception
```
[08:52:22] [ForkJoinPool-1-worker-1/WARN] (FabricLoader/Metadata) Mod totw_modded uses the version fabric-26.1.2-1.1.2 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
(end)
```

## Build
```
BUILD SUCCESSFUL in 10s
6 actionable tasks: 6 executed
```
