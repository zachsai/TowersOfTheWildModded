# Ice tower snowy-land fix, 1.21.11-forge (mod_version 1.1.2, not bumped)

- Fix commit on fix/player-feedback-totw-1.21.11-forge: bb701318dc2c560ac0de5a83e206d06151822f78 (parent b7afaeae, fast-forward push)
- Integration merge on test/bulk-2026-12-14-1.21.11-forge: 25e4073f694dba60021781f975a0de07f21cbf10 (no-ff, clean, parents 4c198747 + bb701318)
- Tree of fix branch: a66f108c21738db71e02be4f310c8c7502a2dead
- Tree of integration branch: a66f108c21738db71e02be4f310c8c7502a2dead (identical)
- Jar: totw_modded-forge-1.21.11-1.1.2.jar (built with Java 21, ./gradlew clean build, temporary check code removed first)
- sha256: d8f4ba2c2257170f71001d2a079ffbc86145aa694b57f0629a4fea27f6c0b3a8 (old: 90cbee72b16d6f03e811deebb79fd5c3ea94f3f7e6ea589849539ce8f6513fd2)

## Change
ice_tower.json: values = snowy_plains, snowy_slopes, snowy_taiga, frozen_peaks, ice_spikes, grove, jagged_peaks, #c:is_snowy (optional).
remove = #c:is_ocean, #c:is_river, #c:is_beach, #c:is_aquatic_icy, #c:is_stony_shores (all optional), snowy_beach, frozen_river, frozen_ocean, deep_frozen_ocean, stony_shore.
#c:is_cold/overworld no longer referenced. Build-limit change untouched.

## Dev environment
Forge 1.21.11-61.2.1 (reference was 61.0.3). Its shipped c: tags for is_snowy, is_ocean, is_beach, is_river, is_aquatic_icy, is_stony_shores, is_shallow_ocean, is_deep_ocean match the reference values exactly.
Headless dev server (runServer --nogui), seed 12345, no optional mods. Mode 1 = as is. Mode 2 = plus temporary datapack overriding those c: tags with the reference values (replace:true). Both modes gave identical output.

## Grep findings (src/)
- Only worldgen/structure/ice.json uses the ice tower tag ("biomes": "#totw_modded:has_structure/ice_tower"); structure_set/overworld.json just lists totw_modded:ice with weight 1.
- No biome modifiers, no other tags, no Java pulling biomes into ice towers (the only Java class is the empty @Mod class).
- Other cold-related tags are separate structures, not changed: glacio_tower (Ad Astra glacio biomes), everbright_tower. regular_tower includes #minecraft:is_taiga (contains snowy_taiga) - that is the regular tower, not the ice tower.

## Mode 1 (as is) - full output
```
TOTWCHECK packs=[vanilla, mod:totw_modded, mod:forge]
TOTWCHECK seed=12345
TOTWCHECK TAG #c:is_snowy = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
TOTWCHECK TAG #c:is_ocean = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:deep_lukewarm_ocean, minecraft:deep_ocean, minecraft:frozen_ocean, minecraft:lukewarm_ocean, minecraft:ocean, minecraft:warm_ocean]
TOTWCHECK TAG #c:is_beach = [minecraft:beach, minecraft:snowy_beach]
TOTWCHECK TAG #c:is_river = [minecraft:frozen_river, minecraft:river]
TOTWCHECK TAG #c:is_aquatic_icy = [minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_river]
TOTWCHECK TAG #c:is_stony_shores = [minecraft:stony_shore]
TOTWCHECK TAG #c:is_cold/overworld = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:stony_shore, minecraft:taiga, minecraft:windswept_forest, minecraft:windswept_gravelly_hills, minecraft:windswept_hills]
TOTWCHECK TAG #totw_modded:has_structure/ice_tower = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
TOTWCHECK ASSERT ice_tower exactly 7 expected biomes: PASS
TOTWCHECK LOCATE from 0,0 -> The nearest totw_modded:ice is at [208, ~, 1024] (1044 blocks away) || biome@surface(y=70)=minecraft:snowy_taiga biome@y64=minecraft:snowy_taiga OK
TOTWCHECK LOCATE from 20000,0 -> The nearest totw_modded:ice is at [18976, ~, 928] (1381 blocks away) || biome@surface(y=66)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
TOTWCHECK LOCATE from -20000,0 -> The nearest totw_modded:ice is at [-22928, ~, 3024] (4209 blocks away) || biome@surface(y=73)=minecraft:ice_spikes biome@y64=minecraft:ice_spikes OK
TOTWCHECK LOCATE from 0,20000 -> The nearest totw_modded:ice is at [1456, ~, 20960] (1744 blocks away) || biome@surface(y=75)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
TOTWCHECK LOCATE from 0,-20000 -> The nearest totw_modded:ice is at [2320, ~, -22784] (3623 blocks away) || biome@surface(y=72)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
TOTWCHECK LOCATE from 20000,20000 -> The nearest totw_modded:ice is at [18832, ~, 19552] (1250 blocks away) || biome@surface(y=65)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
TOTWCHECK LOCATE from -20000,-20000 -> The nearest totw_modded:ice is at [-22912, ~, -20640] (2981 blocks away) || biome@surface(y=64)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
TOTWCHECK LOCATE from 20000,-20000 -> The nearest totw_modded:ice is at [22464, ~, -20656] (2549 blocks away) || biome@surface(y=149)=minecraft:grove biome@y64=minecraft:forest OK
TOTWCHECK LOCATE from -20000,20000 -> The nearest totw_modded:ice is at [-20848, ~, 18960] (1341 blocks away) || biome@surface(y=64)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
TOTWCHECK LOCATE from 10000,-10000 -> The nearest totw_modded:ice is at [5040, ~, -14192] (6494 blocks away) || biome@surface(y=67)=minecraft:snowy_plains biome@y64=minecraft:frozen_river OK
TOTWCHECK LOCATE from 6784,2384 -> The nearest totw_modded:ice is at [3840, ~, 0] (3788 blocks away) || biome@surface(y=104)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
TOTWCHECK LOCATE regular: The nearest totw_modded:regular is at [-528, ~, 304] (609 blocks away)
TOTWCHECK RESULT ALL PASS
```

## Mode 2 (reference c: tags datapack) - full output
```
TOTWCHECK packs=[vanilla, mod:totw_modded, mod:forge, file/ref_ctags]
TOTWCHECK seed=12345
TOTWCHECK TAG #c:is_snowy = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
TOTWCHECK TAG #c:is_ocean = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:deep_lukewarm_ocean, minecraft:deep_ocean, minecraft:frozen_ocean, minecraft:lukewarm_ocean, minecraft:ocean, minecraft:warm_ocean]
TOTWCHECK TAG #c:is_beach = [minecraft:beach, minecraft:snowy_beach]
TOTWCHECK TAG #c:is_river = [minecraft:frozen_river, minecraft:river]
TOTWCHECK TAG #c:is_aquatic_icy = [minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_river]
TOTWCHECK TAG #c:is_stony_shores = [minecraft:stony_shore]
TOTWCHECK TAG #c:is_cold/overworld = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:stony_shore, minecraft:taiga, minecraft:windswept_forest, minecraft:windswept_gravelly_hills, minecraft:windswept_hills]
TOTWCHECK TAG #totw_modded:has_structure/ice_tower = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
TOTWCHECK ASSERT ice_tower exactly 7 expected biomes: PASS
TOTWCHECK LOCATE from 0,0 -> The nearest totw_modded:ice is at [208, ~, 1024] (1044 blocks away) || biome@surface(y=70)=minecraft:snowy_taiga biome@y64=minecraft:snowy_taiga OK
TOTWCHECK LOCATE from 20000,0 -> The nearest totw_modded:ice is at [18976, ~, 928] (1381 blocks away) || biome@surface(y=66)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
TOTWCHECK LOCATE from -20000,0 -> The nearest totw_modded:ice is at [-22928, ~, 3024] (4209 blocks away) || biome@surface(y=73)=minecraft:ice_spikes biome@y64=minecraft:ice_spikes OK
TOTWCHECK LOCATE from 0,20000 -> The nearest totw_modded:ice is at [1456, ~, 20960] (1744 blocks away) || biome@surface(y=75)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
TOTWCHECK LOCATE from 0,-20000 -> The nearest totw_modded:ice is at [2320, ~, -22784] (3623 blocks away) || biome@surface(y=72)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
TOTWCHECK LOCATE from 20000,20000 -> The nearest totw_modded:ice is at [18832, ~, 19552] (1250 blocks away) || biome@surface(y=65)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
TOTWCHECK LOCATE from -20000,-20000 -> The nearest totw_modded:ice is at [-22912, ~, -20640] (2981 blocks away) || biome@surface(y=64)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
TOTWCHECK LOCATE from 20000,-20000 -> The nearest totw_modded:ice is at [22464, ~, -20656] (2549 blocks away) || biome@surface(y=149)=minecraft:grove biome@y64=minecraft:forest OK
TOTWCHECK LOCATE from -20000,20000 -> The nearest totw_modded:ice is at [-20848, ~, 18960] (1341 blocks away) || biome@surface(y=64)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
TOTWCHECK LOCATE from 10000,-10000 -> The nearest totw_modded:ice is at [5040, ~, -14192] (6494 blocks away) || biome@surface(y=67)=minecraft:snowy_plains biome@y64=minecraft:frozen_river OK
TOTWCHECK LOCATE from 6784,2384 -> The nearest totw_modded:ice is at [3840, ~, 0] (3788 blocks away) || biome@surface(y=104)=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
TOTWCHECK LOCATE regular: The nearest totw_modded:regular is at [-528, ~, 304] (609 blocks away)
TOTWCHECK RESULT ALL PASS
```

## Unexpected / notes
- All 11 located ice towers are in the 7-biome list at surface height in both modes. Result: ALL PASS. /locate structure totw_modded:regular works.
- 20000,-20000 -> located at 22464,-20656: grove at surface (y=149) but y=64 reads minecraft:forest (underground biome layer below the mountain; the game checks the biome at the tower's start height, which is the surface).
- 10000,-10000 -> located at 5040,-14192: snowy_plains at surface (y=67) but y=64 reads minecraft:frozen_river, so this tower is probably right next to a frozen river. Not a failure (surface biome is snowy_plains) but worth a look in game.
- No totw_modded tag, structure or loading errors in either log. Only unrelated noise: offline Mojang public key fetch (api.minecraftservices.com unreachable) and a netty kqueue "Only supported on OSX/BSD" probe.
- No test with c: tags completely absent was run (Forge always ships them); the explicit vanilla ids in values/remove cover that case.
