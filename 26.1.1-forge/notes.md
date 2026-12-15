# 26.1.1-forge

- Fix branch: `fix/ice-snowy-26.1.1-forge`
- Base sha (origin/26.1.1-forge): `c11b73673117ab4f2756685672beb066ea388ba8`
- New head sha: `596d427f2810cc112c761d227962975ea8d66baa`
- mod_version: 1.1.3
- Java: openjdk version "25.0.5.1" 2026-11-17 LTS (/opt/jdk-25.0.5.1+2)
- Build: build exit 0
- Jar: `totw_modded-forge-26.1.1-1.1.3.jar`  sha256 `c55a52301d39dae364f080331b79265ab6f4f155f03d9bef9614de5eece3ab02`
- Dev check: PASS
- Notes: Tag resolves to exactly the 7 snowy land biomes (Forge remove list applied); 8/8 locates in allowed biomes; regular tower locates; no totw_modded errors

## Other files mentioning ice_tower / #c:is_cold (unchanged)
```
HEAD:runs/client/saves/New World (1)/advancements/380df991-f603-344c-a090-369bad2a924a.json:20:  "totw_modded:ice_tower": {
HEAD:src/main/resources/data/totw_modded/worldgen/structure/ice.json:3:    "biomes": "#totw_modded:has_structure/ice_tower",
HEAD:src/main/resources/data/totw_modded/worldgen/template_pool/ice/bottom.json:9:                "location": "totw_modded:ice/ice_tower_bottom",
HEAD:src/main/resources/data/totw_modded/worldgen/template_pool/ice/top.json:9:                "location": "totw_modded:ice/waystone_ice_tower_top",
```

## Diff vs base
```
 gradle.properties                                  |  2 +-
 .../worldgen/biome/has_structure/ice_tower.json    | 37 ++++++++++++++++++++--
 2 files changed, 36 insertions(+), 3 deletions(-)
```

## Dev check (headless dev server, seed 12345, no optional mods)
```
DEVCHECK TAG #totw_modded:has_structure/ice_tower size=7
DEVCHECK TAG entry minecraft:frozen_peaks
DEVCHECK TAG entry minecraft:grove
DEVCHECK TAG entry minecraft:ice_spikes
DEVCHECK TAG entry minecraft:jagged_peaks
DEVCHECK TAG entry minecraft:snowy_plains
DEVCHECK TAG entry minecraft:snowy_slopes
DEVCHECK TAG entry minecraft:snowy_taiga
DEVCHECK TAG equals expected 7: PASS
DEVCHECK TAG forbidden entries (ocean/river/beach/shore/taiga/windswept/end): none PASS
DEVCHECK STRUCTURE totw_modded:ice biomes() resolves to 7: [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga] PASS
DEVCHECK SEED 12345
DEVCHECK RUN /execute positioned 0 64 0 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:ice is at [208, ~, 1024] (1044 blocks away)
DEVCHECK LOCATE ice from 0,0 -> 208,1024 surfaceY=65 biome=minecraft:snowy_taiga PASS
DEVCHECK RUN /execute positioned 20000 64 0 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:ice is at [18976, ~, 928] (1381 blocks away)
DEVCHECK LOCATE ice from 20000,0 -> 18976,928 surfaceY=66 biome=minecraft:snowy_plains PASS
DEVCHECK RUN /execute positioned -20000 64 0 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:ice is at [-22928, ~, 3024] (4209 blocks away)
DEVCHECK LOCATE ice from -20000,0 -> -22928,3024 surfaceY=71 biome=minecraft:ice_spikes PASS
DEVCHECK RUN /execute positioned 0 64 20000 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:ice is at [1456, ~, 20960] (1744 blocks away)
DEVCHECK LOCATE ice from 0,20000 -> 1456,20960 surfaceY=73 biome=minecraft:snowy_plains PASS
DEVCHECK RUN /execute positioned 0 64 -20000 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:ice is at [2320, ~, -22784] (3623 blocks away)
DEVCHECK LOCATE ice from 0,-20000 -> 2320,-22784 surfaceY=70 biome=minecraft:snowy_plains PASS
DEVCHECK RUN /execute positioned 15000 64 15000 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:ice is at [12272, ~, 12448] (3735 blocks away)
DEVCHECK LOCATE ice from 15000,15000 -> 12272,12448 surfaceY=111 biome=minecraft:snowy_plains PASS
DEVCHECK RUN /execute positioned -15000 64 -15000 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:ice is at [-16256, ~, -16272] (1787 blocks away)
DEVCHECK LOCATE ice from -15000,-15000 -> -16256,-16272 surfaceY=94 biome=minecraft:grove PASS
DEVCHECK RUN /execute positioned 20000 64 -20000 run locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:ice is at [22464, ~, -20656] (2549 blocks away)
DEVCHECK LOCATE ice from 20000,-20000 -> 22464,-20656 surfaceY=139 biome=minecraft:grove PASS
DEVCHECK RUN /execute positioned 0 64 0 run locate structure totw_modded:regular
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:regular is at [-528, ~, 304] (609 blocks away)
DEVCHECK LOCATE regular from 0,0 -> -528,304 PASS
DEVCHECK OVERALL PASS
```

## Log lines mentioning totw_modded with ERROR/WARN/exception
```
(none)
```
