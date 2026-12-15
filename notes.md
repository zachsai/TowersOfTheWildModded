# Ice towers limited to snowy land biomes (26.4-forge)

- Branch: redesign/nether-end-towers-26.4-forge (PR #50), previous head 3fbaf38fd984bf93439cb91dad9aa096e6c03e59
- Commit: 12ff722e4e32e6f05d06bf18ed7aa6aec4c1f26a "Limit ice towers to snowy land biomes"
- Integration merge on test/bulk-2026-12-14-26.4-forge: 23e8f7f26f3f4d1b715f5ec400c2d8d2402308ea (clean, previous head 9ec91c01b08aa999bc2dfa29e3e9500475a82b87)
- Tree before: both bfb5921d34d8f39d7547a5867dcae01f1449be9f. Tree after: both 061455f79e3c14fd32be427b663fc882f9cd2ea3 (identical)
- Only file changed: src/main/resources/data/totw_modded/tags/worldgen/biome/has_structure/ice_tower.json
- mod_version stays 1.2.3. Built with Java 25, Gradle 9.5, ForgeGradle 7, Forge 26.4-67.0.4 (./gradlew clean build)
- Jar: totw_modded-forge-26.4-1.2.3.jar sha256 7270465a347d7d5d8a336f00a61579ddac536e6a5d818052a63f41822c1c5060 (old deliverable was 77853677a0bc12d9bb8aa9af2c348bec9e960235662990c66b2c331921ef86ae)

## Grep findings (src/)
- Only data/totw_modded/tags/worldgen/biome/has_structure/ice_tower.json selects biomes for ice towers. worldgen/structure/ice.json uses "#totw_modded:has_structure/ice_tower"; structure_set/overworld.json just lists totw_modded:ice (weight 1) in the shared overworld spread. No biome modifiers. Java (TowersOfTheWildModded.java) has no worldgen code. No other tag references #c:is_cold or the ice tag.
- Old file: snowy_plains, snowy_slopes, snowy_taiga, frozen_peaks, ice_spikes + #c:is_cold/overworld, remove #c:is_ocean. That let in stony_shore, snowy_beach, frozen_river, taiga, old growth taiga and windswept biomes.

## c: tags in the dev environment (Forge 26.4-67.0.4 jar) vs reference
Identical to the reference. #c:is_cold/overworld in the jar = taiga, old_growth_pine_taiga, old_growth_spruce_taiga, windswept_hills, windswept_gravelly_hills, windswept_forest, snowy_plains, ice_spikes, grove, snowy_slopes, jagged_peaks, frozen_peaks, stony_shore, snowy_beach, snowy_taiga, frozen_river, cold_ocean, frozen_ocean, deep_cold_ocean, deep_frozen_ocean.

Dev server: ./gradlew runServer (--nogui, seed 12345, no other mods), temporary check class and datapack, both removed before the final build (not in the jar or any commit).

## Mode: as is (dev c: tags)
```
[TOTWCHECK] world=world_asis seed=12345
[TOTWCHECK] #c:is_snowy = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
[TOTWCHECK] #c:is_ocean = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:deep_lukewarm_ocean, minecraft:deep_ocean, minecraft:frozen_ocean, minecraft:lukewarm_ocean, minecraft:ocean, minecraft:warm_ocean]
[TOTWCHECK] #c:is_beach = [minecraft:beach, minecraft:snowy_beach]
[TOTWCHECK] #c:is_river = [minecraft:frozen_river, minecraft:river]
[TOTWCHECK] #c:is_aquatic_icy = [minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_river]
[TOTWCHECK] #c:is_stony_shores = [minecraft:stony_shore]
[TOTWCHECK] #totw_modded:has_structure/ice_tower (7) = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
[TOTWCHECK] ASSERT ice_tower == expected 7: PASS
[TOTWCHECK] locate ice from -20000,-20000 -> -22912,~,-20640 surfaceY=64 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
[TOTWCHECK] locate ice from -20000,0 -> -22928,~,3024 surfaceY=73 biome@surface=minecraft:ice_spikes biome@y64=minecraft:ice_spikes OK
[TOTWCHECK] locate ice from -20000,20000 -> -20848,~,18960 surfaceY=64 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
[TOTWCHECK] locate ice from 0,-20000 -> 2320,~,-22784 surfaceY=72 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
[TOTWCHECK] locate ice from 0,0 -> 208,~,1024 surfaceY=72 biome@surface=minecraft:snowy_taiga biome@y64=minecraft:snowy_taiga OK
[TOTWCHECK] locate ice from 0,20000 -> 1456,~,20960 surfaceY=75 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
[TOTWCHECK] locate ice from 20000,-20000 -> 22464,~,-20656 surfaceY=143 biome@surface=minecraft:grove biome@y64=minecraft:forest OK
[TOTWCHECK] locate ice from 20000,0 -> 18976,~,928 surfaceY=66 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
[TOTWCHECK] locate ice from 20000,20000 -> 18832,~,19552 surfaceY=65 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
[TOTWCHECK] locate ice from 6784,2384 -> 3840,~,0 surfaceY=104 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
[TOTWCHECK] ASSERT all located ice biomes in list: PASS
[TOTWCHECK] locate regular from 0,0 -> -528, 0, 304 biome@surface=minecraft:plains
System chat: The nearest totw_modded:regular is at [256, ~, -672] (659 blocks away)
System chat: The nearest totw_modded:ice is at [-22912, ~, -20640] (2981 blocks away)
System chat: The nearest totw_modded:ice is at [-22928, ~, 3024] (4209 blocks away)
System chat: The nearest totw_modded:ice is at [-20848, ~, 18960] (1341 blocks away)
System chat: The nearest totw_modded:ice is at [2320, ~, -22784] (3623 blocks away)
System chat: The nearest totw_modded:ice is at [208, ~, 1024] (1044 blocks away)
System chat: The nearest totw_modded:ice is at [1456, ~, 20960] (1744 blocks away)
System chat: The nearest totw_modded:ice is at [22464, ~, -20656] (2549 blocks away)
System chat: The nearest totw_modded:ice is at [18976, ~, 928] (1381 blocks away)
System chat: The nearest totw_modded:ice is at [18832, ~, 19552] (1250 blocks away)
System chat: The nearest totw_modded:ice is at [3840, ~, 0] (3788 blocks away)
[TOTWCHECK] DONE
System chat: Stopping the server
```

## Mode: temporary datapack setting c: tags to reference values (replace: true)
```
[TOTWCHECK] world=world_ref seed=12345
[TOTWCHECK] #c:is_snowy = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
[TOTWCHECK] #c:is_ocean = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:deep_lukewarm_ocean, minecraft:deep_ocean, minecraft:frozen_ocean, minecraft:lukewarm_ocean, minecraft:ocean, minecraft:warm_ocean]
[TOTWCHECK] #c:is_beach = [minecraft:beach, minecraft:snowy_beach]
[TOTWCHECK] #c:is_river = [minecraft:frozen_river, minecraft:river]
[TOTWCHECK] #c:is_aquatic_icy = [minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_river]
[TOTWCHECK] #c:is_stony_shores = [minecraft:stony_shore]
[TOTWCHECK] #totw_modded:has_structure/ice_tower (7) = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
[TOTWCHECK] ASSERT ice_tower == expected 7: PASS
[TOTWCHECK] locate ice from -20000,-20000 -> -22912,~,-20640 surfaceY=64 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
[TOTWCHECK] locate ice from -20000,0 -> -22928,~,3024 surfaceY=73 biome@surface=minecraft:ice_spikes biome@y64=minecraft:ice_spikes OK
[TOTWCHECK] locate ice from -20000,20000 -> -20848,~,18960 surfaceY=64 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
[TOTWCHECK] locate ice from 0,-20000 -> 2320,~,-22784 surfaceY=72 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
[TOTWCHECK] locate ice from 0,0 -> 208,~,1024 surfaceY=72 biome@surface=minecraft:snowy_taiga biome@y64=minecraft:snowy_taiga OK
[TOTWCHECK] locate ice from 0,20000 -> 1456,~,20960 surfaceY=75 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
[TOTWCHECK] locate ice from 20000,-20000 -> 22464,~,-20656 surfaceY=143 biome@surface=minecraft:grove biome@y64=minecraft:forest OK
[TOTWCHECK] locate ice from 20000,0 -> 18976,~,928 surfaceY=66 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
[TOTWCHECK] locate ice from 20000,20000 -> 18832,~,19552 surfaceY=65 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
[TOTWCHECK] locate ice from 6784,2384 -> 3840,~,0 surfaceY=104 biome@surface=minecraft:snowy_plains biome@y64=minecraft:snowy_plains OK
[TOTWCHECK] ASSERT all located ice biomes in list: PASS
[TOTWCHECK] locate regular from 0,0 -> -528, 0, 304 biome@surface=minecraft:plains
System chat: The nearest totw_modded:regular is at [256, ~, -672] (659 blocks away)
System chat: The nearest totw_modded:ice is at [-22912, ~, -20640] (2981 blocks away)
System chat: The nearest totw_modded:ice is at [-22928, ~, 3024] (4209 blocks away)
System chat: The nearest totw_modded:ice is at [-20848, ~, 18960] (1341 blocks away)
System chat: The nearest totw_modded:ice is at [2320, ~, -22784] (3623 blocks away)
System chat: The nearest totw_modded:ice is at [208, ~, 1024] (1044 blocks away)
System chat: The nearest totw_modded:ice is at [1456, ~, 20960] (1744 blocks away)
System chat: The nearest totw_modded:ice is at [22464, ~, -20656] (2549 blocks away)
System chat: The nearest totw_modded:ice is at [18976, ~, 928] (1381 blocks away)
System chat: The nearest totw_modded:ice is at [18832, ~, 19552] (1250 blocks away)
System chat: The nearest totw_modded:ice is at [3840, ~, 0] (3788 blocks away)
[TOTWCHECK] DONE
System chat: Stopping the server
```

## Notes / unexpected
- All 10 located ice towers are in the 7-biome list in both modes. The one at 22464,-20656 sits on a mountain: grove at the surface (y=143) but forest at y=64. The game checks the biome at the surface, so this is expected.
- "locate regular from 0,0" (check class) and the /locate command (run from world spawn) report different towers because they start from different places. Both find a regular tower.
- No totw_modded tag, structure or loading errors in either log. Only ERROR line: a log appender error about netty kqueue (macOS-only native) in the dev server, unrelated to the mod. Other noise: Mojang auth services unreachable (no network), oshi system info missing.
- First build attempt got HTTP 429 from repo.maven.apache.org; succeeded on retry after waiting.
