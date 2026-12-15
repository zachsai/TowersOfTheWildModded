# 26.1.1-fabric

- Fix branch: `fix/ice-snowy-26.1.1-fabric`
- Base sha (origin/26.1.1-fabric): `92a0d10a806c5491e23353620a2addfe017c5ebc`
- New head sha: `ffded363b4bdd626b8707710ce30042b49de0e13`
- mod_version: 1.1.2
- Java: openjdk version "25.0.5.1" 2026-11-17 LTS (/opt/jdk-25.0.5.1+2)
- Build: build exit 0
- Jar: `totw_modded-fabric-26.1.1-1.1.2.jar`  sha256 `85c78d7d3dfbac2a1b677ecb77d04a3855e041a360623e3382eb88327f736b00`
- Dev check: PASS
- Notes: Tag resolves to exactly the 7 snowy land biomes; 8/8 locates in allowed biomes; regular tower locates; only totw_modded log line is the existing Fabric Loader note that version fabric-26.1.1-1.1.2 is not SemVer (harmless, pre-existing)

## Other files mentioning ice_tower / #c:is_cold (unchanged)
```
HEAD:runs/client/saves/New World/advancements/380df991-f603-344c-a090-369bad2a924a.json:20:  "totw_modded:ice_tower": {
HEAD:src/main/resources/data/totw_modded/worldgen/structure/ice.json:3:    "biomes": "#totw_modded:has_structure/ice_tower",
HEAD:src/main/resources/data/totw_modded/worldgen/template_pool/ice/bottom.json:9:                "location": "totw_modded:ice/ice_tower_bottom",
HEAD:src/main/resources/data/totw_modded/worldgen/template_pool/ice/top.json:9:                "location": "totw_modded:ice/waystone_ice_tower_top",
```

## Diff vs base
```
 gradle.properties                                                   | 2 +-
 .../totw_modded/tags/worldgen/biome/has_structure/ice_tower.json    | 6 ++++--
 2 files changed, 5 insertions(+), 3 deletions(-)
```

## Dev check (headless dev server, seed 12345, no optional mods)
```
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK TAG #totw_modded:has_structure/ice_tower size=7
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK TAG entry minecraft:frozen_peaks
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK TAG entry minecraft:grove
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK TAG entry minecraft:ice_spikes
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK TAG entry minecraft:jagged_peaks
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK TAG entry minecraft:snowy_plains
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK TAG entry minecraft:snowy_slopes
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK TAG entry minecraft:snowy_taiga
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK TAG equals expected 7: PASS
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK TAG forbidden entries (ocean/river/beach/shore/taiga/windswept/end): none PASS
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK STRUCTURE totw_modded:ice biomes() resolves to 7: [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga] PASS
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK SEED 12345
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK RUN /execute positioned 0 64 0 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [208, ~, 1024] (1044 blocks away)
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK LOCATE ice from 0,0 -> 208,1024 surfaceY=65 biome=minecraft:snowy_taiga PASS
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK RUN /execute positioned 20000 64 0 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [18976, ~, 928] (1381 blocks away)
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK LOCATE ice from 20000,0 -> 18976,928 surfaceY=66 biome=minecraft:snowy_plains PASS
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK RUN /execute positioned -20000 64 0 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [-22928, ~, 3024] (4209 blocks away)
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK LOCATE ice from -20000,0 -> -22928,3024 surfaceY=71 biome=minecraft:ice_spikes PASS
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK RUN /execute positioned 0 64 20000 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [1456, ~, 20960] (1744 blocks away)
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK LOCATE ice from 0,20000 -> 1456,20960 surfaceY=73 biome=minecraft:snowy_plains PASS
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK RUN /execute positioned 0 64 -20000 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [2320, ~, -22784] (3623 blocks away)
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK LOCATE ice from 0,-20000 -> 2320,-22784 surfaceY=70 biome=minecraft:snowy_plains PASS
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK RUN /execute positioned 15000 64 15000 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [12272, ~, 12448] (3735 blocks away)
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK LOCATE ice from 15000,15000 -> 12272,12448 surfaceY=111 biome=minecraft:snowy_plains PASS
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK RUN /execute positioned -15000 64 -15000 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [-16256, ~, -16272] (1787 blocks away)
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK LOCATE ice from -15000,-15000 -> -16256,-16272 surfaceY=94 biome=minecraft:grove PASS
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK RUN /execute positioned 20000 64 -20000 run locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [22464, ~, -20656] (2549 blocks away)
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK LOCATE ice from 20000,-20000 -> 22464,-20656 surfaceY=139 biome=minecraft:grove PASS
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK RUN /execute positioned 0 64 0 run locate structure totw_modded:regular
[Server thread/INFO] (Minecraft) The nearest totw_modded:regular is at [-528, ~, 304] (609 blocks away)
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK LOCATE regular from 0,0 -> -528,304 PASS
[Server thread/INFO] (Minecraft) [STDOUT]: DEVCHECK OVERALL PASS
```

## Log lines mentioning totw_modded with ERROR/WARN/exception
```
[09:01:43] [ForkJoinPool-1-worker-1/WARN] (FabricLoader/Metadata) Mod totw_modded uses the version fabric-26.1.1-1.1.2 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
