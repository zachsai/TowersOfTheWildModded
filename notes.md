# Ice towers: snowy land biomes only (1.21-neoforge)

## Result
PASS. Ice towers now resolve to exactly 7 biomes and every /locate hit landed in one of them, in both test modes.

## Commits
- Fix branch `fix/player-feedback-totw-1.21-neoforge` (PR #90): c827f0dec32dfd0bbcf6b0ca2ecad4bda8c859ea "Limit ice towers to snowy land biomes" (parent c8d9edce)
- Integration `test/bulk-2026-12-14-1.21-neoforge`: merge a0b24c9032192876d33c419d0d8940450e6f140d (parents 81f85ed8 + c827f0de)
- Trees after merge: integration 9c5f0f9f1be9c56b471577e16e36e5f9f778b287 = fix 9c5f0f9f1be9c56b471577e16e36e5f9f778b287; `git diff --stat` empty. Merge was clean.

## Jar
- `totw_modded-neoforge-1.21-1.1.3.jar` (Java 21, `./gradlew clean build`), mod_version 1.1.3 unchanged
- sha256 c45f098d62441aa8ec4fa703ba5b1c95b502fd8317b9d6cb5f12fd1550fad8dd
- Old deliverable sha256 was 64b22926eef5cd33f2310991a12bd16b8ea719e0d08d0a7e2789208c7d3ff957
- The temporary check class is not in the jar (removed before the clean build).

## What changed
`data/totw_modded/tags/worldgen/biome/has_structure/ice_tower.json`: was snowy_plains, snowy_slopes, snowy_taiga, frozen_peaks, ice_spikes + `#c:is_cold/overworld`, minus `#c:is_ocean`.
Now: snowy_plains, snowy_slopes, snowy_taiga, frozen_peaks, ice_spikes, grove, jagged_peaks + `#c:is_snowy` (optional);
removes (same `remove` key as before) `#c:is_ocean`, `#c:is_river`, `#c:is_beach`, `#c:is_aquatic_icy`, `#c:is_stony_shores` (all optional) and snowy_beach, frozen_river, frozen_ocean, deep_frozen_ocean, stony_shore. `#c:is_cold/overworld` is no longer used.

## Grep findings (src/)
- Only `worldgen/structure/ice.json` uses the ice tag (`"biomes": "#totw_modded:has_structure/ice_tower"`).
- `worldgen/structure_set/overworld.json` lists `totw_modded:ice` (weight 1) with the other overworld towers; no biome filter there. Unchanged.
- `has_structure/glacio_tower.json` lists only Ad Astra Glacio biomes (other dimension). Unchanged.
- No biome modifiers in the mod; Java (`TowersOfTheWildModded.java`) has no biome code.
- Nothing else pulls cold biomes into ice towers.

## Dev check setup
Headless `./gradlew runServer` (--nogui), EULA accepted, seed 12345, max-tick-time -1, no optional mods, temporary check class (not committed).
Dev environment: NeoForge 21.0.83-beta, Minecraft 1.21.
- Mode "as is": world `world_asis`, packs [vanilla, mod_data].
- Mode "reference": world `world_ref` with a temporary datapack `totw_ref_ctags` (enabled: [vanilla, mod_data, file/totw_ref_ctags]) setting with replace:true
  c:is_snowy, c:is_aquatic_icy, c:is_ocean, c:is_beach, c:is_river, c:is_stony_shores to the NeoForge 21.1.234 reference values.
  Note: in c:is_ocean the nested `#c:is_shallow_ocean` / `#c:is_deep_ocean` were marked optional in the datapack.

## Mode "as is" (full output)
```
neoforge version = 21.0.83-beta
minecraft version = 1.21
level name = world_asis seed = 12345
enabled packs = [vanilla, mod_data]
tag #c:is_snowy = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
tag #c:is_ocean = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:deep_lukewarm_ocean, minecraft:deep_ocean, minecraft:frozen_ocean, minecraft:lukewarm_ocean, minecraft:ocean, minecraft:warm_ocean]
tag #c:is_beach = [minecraft:beach, minecraft:snowy_beach]
tag #c:is_river = [minecraft:frozen_river, minecraft:river]
tag #c:is_aquatic_icy = [minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_river]
tag #c:is_stony_shores = [minecraft:stony_shore]
tag #c:is_cold/overworld = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:taiga]
tag #totw_modded:has_structure/ice_tower (7) = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
ASSERT ice_tower == 7 expected biomes: PASS
LOCATE from 0,0 -> The nearest totw_modded:ice is at [208, ~, 1024] (1044 blocks away) ; surfaceY=70 biome@surface=minecraft:snowy_taiga biome@y64=minecraft:snowy_taiga OK
LOCATE from 20000,0 -> The nearest totw_modded:ice is at [18976, ~, 928] (1381 blocks away) ; surfaceY=66 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from -20000,0 -> The nearest totw_modded:ice is at [-22928, ~, 3024] (4209 blocks away) ; surfaceY=73 biome@surface=minecraft:ice_spikes biome@y64=minecraft:ice_spikes OK
LOCATE from 0,20000 -> The nearest totw_modded:ice is at [1456, ~, 20960] (1744 blocks away) ; surfaceY=75 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from 0,-20000 -> The nearest totw_modded:ice is at [2320, ~, -22784] (3623 blocks away) ; surfaceY=72 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from 20000,20000 -> The nearest totw_modded:ice is at [18832, ~, 19552] (1250 blocks away) ; surfaceY=65 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from -20000,-20000 -> The nearest totw_modded:ice is at [-22912, ~, -20640] (2981 blocks away) ; surfaceY=64 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from 20000,-20000 -> The nearest totw_modded:ice is at [22464, ~, -20656] (2549 blocks away) ; surfaceY=147 biome@surface=minecraft:grove biome@y64=minecraft:forest OK
LOCATE from -20000,20000 -> The nearest totw_modded:ice is at [-20848, ~, 18960] (1341 blocks away) ; surfaceY=64 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from 10000,-10000 -> The nearest totw_modded:ice is at [5040, ~, -14192] (6494 blocks away) ; surfaceY=67 biome@surface=minecraft:snowy_plains biome@y64=minecraft:frozen_river OK
LOCATE from 6784,2384 -> The nearest totw_modded:ice is at [3840, ~, 0] (3788 blocks away) ; surfaceY=104 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
located 11/11
LOCATE regular from 0,0 -> The nearest totw_modded:regular is at [-528, ~, 304] (609 blocks away)
LOCATE regular from 6784,2384 -> The nearest totw_modded:regular is at [7456, ~, 3088] (973 blocks away)
RESULT PASS
```

## Mode "reference c: tags datapack" (full output)
```
neoforge version = 21.0.83-beta
minecraft version = 1.21
level name = world_ref seed = 12345
enabled packs = [vanilla, mod_data, file/totw_ref_ctags]
tag #c:is_snowy = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
tag #c:is_ocean = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:deep_lukewarm_ocean, minecraft:deep_ocean, minecraft:frozen_ocean, minecraft:lukewarm_ocean, minecraft:ocean, minecraft:warm_ocean]
tag #c:is_beach = [minecraft:beach, minecraft:snowy_beach]
tag #c:is_river = [minecraft:frozen_river, minecraft:river]
tag #c:is_aquatic_icy = [minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_river]
tag #c:is_stony_shores = [minecraft:stony_shore]
tag #c:is_cold/overworld = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:taiga]
tag #totw_modded:has_structure/ice_tower (7) = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
ASSERT ice_tower == 7 expected biomes: PASS
LOCATE from 0,0 -> The nearest totw_modded:ice is at [208, ~, 1024] (1044 blocks away) ; surfaceY=70 biome@surface=minecraft:snowy_taiga biome@y64=minecraft:snowy_taiga OK
LOCATE from 20000,0 -> The nearest totw_modded:ice is at [18976, ~, 928] (1381 blocks away) ; surfaceY=66 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from -20000,0 -> The nearest totw_modded:ice is at [-22928, ~, 3024] (4209 blocks away) ; surfaceY=73 biome@surface=minecraft:ice_spikes biome@y64=minecraft:ice_spikes OK
LOCATE from 0,20000 -> The nearest totw_modded:ice is at [1456, ~, 20960] (1744 blocks away) ; surfaceY=75 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from 0,-20000 -> The nearest totw_modded:ice is at [2320, ~, -22784] (3623 blocks away) ; surfaceY=72 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from 20000,20000 -> The nearest totw_modded:ice is at [18832, ~, 19552] (1250 blocks away) ; surfaceY=65 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from -20000,-20000 -> The nearest totw_modded:ice is at [-22912, ~, -20640] (2981 blocks away) ; surfaceY=64 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from 20000,-20000 -> The nearest totw_modded:ice is at [22464, ~, -20656] (2549 blocks away) ; surfaceY=147 biome@surface=minecraft:grove biome@y64=minecraft:forest OK
LOCATE from -20000,20000 -> The nearest totw_modded:ice is at [-20848, ~, 18960] (1341 blocks away) ; surfaceY=64 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
LOCATE from 10000,-10000 -> The nearest totw_modded:ice is at [5040, ~, -14192] (6494 blocks away) ; surfaceY=67 biome@surface=minecraft:snowy_plains biome@y64=minecraft:frozen_river OK
LOCATE from 6784,2384 -> The nearest totw_modded:ice is at [3840, ~, 0] (3788 blocks away) ; surfaceY=104 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
located 11/11
LOCATE regular from 0,0 -> The nearest totw_modded:regular is at [-528, ~, 304] (609 blocks away)
LOCATE regular from 6784,2384 -> The nearest totw_modded:regular is at [7456, ~, 3088] (973 blocks away)
RESULT PASS
```

## Notes / unexpected
- Both modes gave identical resolved lists and identical /locate results: the dev environment's c: tags for snowy/ocean/beach/river/aquatic_icy/stony_shores already match the reference.
- The dev environment's `#c:is_cold/overworld` (NeoForge 21.0.83-beta) has taiga, old_growth_pine_taiga, snowy_beach, frozen_river and cold/frozen oceans, but not stony_shore or the windswept biomes, unlike the 21.1.234 reference. Either way it is no longer used.
- `#c:is_beach` includes snowy_beach (through vanilla `#minecraft:is_beach`); snowy_beach is also removed by id.
- A few "biome@y64" readings are not in the list (lush_caves, forest, frozen_river). These are underground (y=64 below a hill) or under the snow surface; the biome at the surface, where the tower sits, is in the list every time.
- No totw_modded tag, structure or loading errors in either log. Only unrelated offline errors (Mojang key fetch: no internet in the test box).
- First run attempt: repo.maven.apache.org returned 429 Too Many Requests while downloading Gradle dependencies; the retry 1 minute later worked.
- A first server run used a random seed because server.properties was written to the wrong folder (`run/` instead of `runs/server/`); it also passed (11/11 in list) but was redone with seed 12345, shown above.
