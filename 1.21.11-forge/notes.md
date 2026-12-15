# 1.21.11-forge

- Base branch: 1.21.11-forge at 529ac30eb8d62e8e9255215dd26cf02ed16d188c (matched the brief)
- Fix branch: fix/player-feedback-totw-1.21.11-forge at b7afaeae1cb15ffade78ca101fc407672afd3af1
- mod_version: 1.1.1 -> 1.1.2
- Jar: totw_modded-forge-1.21.11-1.1.2.jar (see SHA256SUMS)
- Build: `./gradlew clean build` BUILD SUCCESSFUL (Java 21, Forge 1.21.11-61.2.1, ForgeGradle 7)

## What changed

**C. Ice towers in oceans** - `tags/worldgen/biome/has_structure/ice_tower.json`: added
`"remove": [{"id": "#c:is_ocean", "required": false}]` (same form as 1.21-neoforge / 26.x Forge).
Forge 1.21.11 still supports `remove` (checked in the Forge 61.2.1 `TagFile`/`TagLoader` sources and at runtime).
Forge 61.2.1 ships its own `c:` biome tags, so no test datapack was needed.

**D. Advancements** - verify only. Already correct on this branch (root icon `minecraft:mossy_cobblestone`,
`"id"` icon format). All 6 load with zero errors. Not changed.

**F. Towers above 320** - added `"dimension_padding": {"top": 1}` to the tower structures that sit on the
terrain (`project_start_to_heightmap` set): aether, badlands, derelict, derelict_grass, desert, everbright,
everdawn, glacio, ice, jungle, mars, mercury, moon, ocean, ocean_warm, ratlantis, regular, tw_mangrove, venus.
Not changed: end and nether (as asked; nether uses a fixed y 33, no heightmap) and tw_canopy (fixed y 5, no
heightmap, cannot reach the top).

Why padding 1 and not more: in 1.21.11 `JigsawPlacement.addPieces` skips the whole structure when the start piece
(the tower bottom) would end above `maxY - padding.top`, but only when the padding is not zero. The same
padding also lowers the space allowed for the tower top. So padding 1 is the smallest value that turns the check
on: a tower whose bottom would be cut off is skipped, and tower tops get the same room as before (1 block less).
A bigger padding would not help: it would skip towers earlier but also drop the top more often.

Known limit (same as before this change, not made worse): if the surface is between about y 263 and y 289, the
bottom fits but the 27 block top does not, so the tower spawns without its top (bottom only, nothing cut).
A data-only change cannot make "whole tower or nothing" with two jigsaw pieces.

## Tests run

Dev server `./gradlew runServer` (headless, EULA accepted, seed 12345, fresh world, no optional mods). Temporary
dev-only check (NOT committed: one line in the main mod class + a check class, both reverted before the final
build). A temporary test datapack (NOT committed) added `totw_devtest:regular_nopad` and `totw_devtest:ice_nopad`,
copies of the base branch regular/ice structures without padding, for a before/after comparison.

For F the check generated each tower start with the real jigsaw code on a test generator that reports a fixed
surface height (a flat world cannot go above y 256, so the height is forced in the test generator). Build limit is y 319.

```
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/ice_tower = [minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:stony_shore, minecraft:taiga, minecraft:windswept_forest, minecraft:windswept_gravelly_hills, minecraft:windswept_hills]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #c:is_cold = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:end_barrens, minecraft:end_highlands, minecraft:end_midlands, minecraft:frozen_ocean, minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_taiga, minecraft:small_end_islands, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:stony_shore, minecraft:taiga, minecraft:the_end, minecraft:windswept_forest, minecraft:windswept_gravelly_hills, minecraft:windswept_hills]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #c:is_cold/overworld = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:stony_shore, minecraft:taiga, minecraft:windswept_forest, minecraft:windswept_gravelly_hills, minecraft:windswept_hills]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #c:is_ocean = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:deep_lukewarm_ocean, minecraft:deep_ocean, minecraft:frozen_ocean, minecraft:lukewarm_ocean, minecraft:ocean, minecraft:warm_ocean]
[Server thread/INFO] [TOTW-DEVCHECK/]: ICE_TOWER ocean/end entries: []
[Server thread/INFO] [TOTW-DEVCHECK/]: LOOT totw_modded:tower_chest rolls=5000 enchantCounts={minecraft:aqua_affinity=52, minecraft:bane_of_arthropods=87, minecraft:binding_curse=19, minecraft:blast_protection=35, minecraft:breach=37, minecraft:channeling=21, minecraft:density=97, minecraft:depth_strider=44, minecraft:efficiency=217, minecraft:feather_falling=15, minecraft:fire_aspect=31, minecraft:fire_protection=90, minecraft:flame=41, minecraft:fortune=33, minecraft:frost_walker=37, minecraft:impaling=38, minecraft:infinity=19, minecraft:knockback=99, minecraft:looting=33, minecraft:loyalty=110, minecraft:luck_of_the_sea=34, minecraft:lunge=99, minecraft:lure=51, minecraft:mending=53, minecraft:multishot=31, minecraft:piercing=168, minecraft:power=192, minecraft:projectile_protection=3, minecraft:protection=154, minecraft:punch=44, minecraft:quick_charge=90, minecraft:respiration=42, minecraft:riptide=38, minecraft:sharpness=195, minecraft:silk_touch=16, minecraft:smite=97, minecraft:sweeping_edge=35, minecraft:thorns=33, minecraft:unbreaking=106, minecraft:vanishing_curse=22}
[Server thread/INFO] [TOTW-DEVCHECK/]: LOOT totw_modded:tower_chest enchantments NOT in #minecraft:on_random_loot: []
[Server thread/INFO] [TOTW-DEVCHECK/]: LOOT totw_modded:ocean_tower_chest rolls=5000 enchantCounts={minecraft:aqua_affinity=33, minecraft:bane_of_arthropods=93, minecraft:binding_curse=19, minecraft:blast_protection=28, minecraft:breach=41, minecraft:channeling=15, minecraft:density=81, minecraft:depth_strider=36, minecraft:efficiency=188, minecraft:feather_falling=18, minecraft:fire_aspect=40, minecraft:fire_protection=95, minecraft:flame=38, minecraft:fortune=51, minecraft:frost_walker=46, minecraft:impaling=24, minecraft:infinity=22, minecraft:knockback=94, minecraft:looting=39, minecraft:loyalty=86, minecraft:luck_of_the_sea=49, minecraft:lunge=92, minecraft:lure=32, minecraft:mending=31, minecraft:multishot=38, minecraft:piercing=187, minecraft:power=192, minecraft:projectile_protection=3, minecraft:protection=167, minecraft:punch=35, minecraft:quick_charge=106, minecraft:respiration=33, minecraft:riptide=38, minecraft:sharpness=151, minecraft:silk_touch=21, minecraft:smite=85, minecraft:sweeping_edge=39, minecraft:thorns=17, minecraft:unbreaking=88, minecraft:vanishing_curse=27}
[Server thread/INFO] [TOTW-DEVCHECK/]: LOOT totw_modded:ocean_tower_chest enchantments NOT in #minecraft:on_random_loot: []
[Server thread/INFO] [TOTW-DEVCHECK/]: ADVANCEMENTS loaded for totw_modded (6): [totw_modded:derelict_grass_tower, totw_modded:derelict_tower, totw_modded:ice_tower, totw_modded:jungle_tower, totw_modded:regular_tower, totw_modded:root]
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=100 structure=totw_modded:regular valid=true pieces=2 [y 99..129][y 130..156] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=100 structure=totw_devtest:regular_nopad valid=true pieces=2 [y 99..129][y 130..156] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=100 structure=totw_modded:ice valid=true pieces=2 [y 99..129][y 130..156] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=100 structure=totw_devtest:ice_nopad valid=true pieces=2 [y 99..129][y 130..156] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=100 structure=totw_modded:badlands valid=true pieces=2 [y 99..129][y 130..156] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=230 structure=totw_modded:regular valid=true pieces=2 [y 229..259][y 260..286] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=230 structure=totw_devtest:regular_nopad valid=true pieces=2 [y 229..259][y 260..286] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=230 structure=totw_modded:ice valid=true pieces=2 [y 229..259][y 260..286] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=230 structure=totw_devtest:ice_nopad valid=true pieces=2 [y 229..259][y 260..286] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=230 structure=totw_modded:badlands valid=true pieces=2 [y 229..259][y 260..286] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=261 structure=totw_modded:regular valid=true pieces=2 [y 260..290][y 291..317] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=261 structure=totw_devtest:regular_nopad valid=true pieces=2 [y 260..290][y 291..317] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=261 structure=totw_modded:ice valid=true pieces=2 [y 260..290][y 291..317] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=261 structure=totw_devtest:ice_nopad valid=true pieces=2 [y 260..290][y 291..317] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=261 structure=totw_modded:badlands valid=true pieces=2 [y 260..290][y 291..317] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=262 structure=totw_modded:regular valid=true pieces=2 [y 261..291][y 292..318] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=262 structure=totw_devtest:regular_nopad valid=true pieces=2 [y 261..291][y 292..318] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=262 structure=totw_modded:ice valid=true pieces=2 [y 261..291][y 292..318] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=262 structure=totw_devtest:ice_nopad valid=true pieces=2 [y 261..291][y 292..318] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=262 structure=totw_modded:badlands valid=true pieces=2 [y 261..291][y 292..318] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=263 structure=totw_modded:regular valid=true pieces=1 [y 262..292] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=263 structure=totw_devtest:regular_nopad valid=true pieces=2 [y 262..292][y 293..319] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=263 structure=totw_modded:ice valid=true pieces=1 [y 262..292] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=263 structure=totw_devtest:ice_nopad valid=true pieces=2 [y 262..292][y 293..319] -> complete
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=263 structure=totw_modded:badlands valid=true pieces=1 [y 262..292] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=275 structure=totw_modded:regular valid=true pieces=1 [y 274..304] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=275 structure=totw_devtest:regular_nopad valid=true pieces=1 [y 274..304] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=275 structure=totw_modded:ice valid=true pieces=1 [y 274..304] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=275 structure=totw_devtest:ice_nopad valid=true pieces=1 [y 274..304] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=275 structure=totw_modded:badlands valid=true pieces=1 [y 274..304] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=287 structure=totw_modded:regular valid=true pieces=1 [y 286..316] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=287 structure=totw_devtest:regular_nopad valid=true pieces=1 [y 286..316] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=287 structure=totw_modded:ice valid=true pieces=1 [y 286..316] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=287 structure=totw_devtest:ice_nopad valid=true pieces=1 [y 286..316] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=287 structure=totw_modded:badlands valid=true pieces=1 [y 286..316] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=288 structure=totw_modded:regular valid=true pieces=1 [y 287..317] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=288 structure=totw_devtest:regular_nopad valid=true pieces=1 [y 287..317] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=288 structure=totw_modded:ice valid=true pieces=1 [y 287..317] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=288 structure=totw_devtest:ice_nopad valid=true pieces=1 [y 287..317] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=288 structure=totw_modded:badlands valid=true pieces=1 [y 287..317] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=289 structure=totw_modded:regular valid=true pieces=1 [y 288..318] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=289 structure=totw_devtest:regular_nopad valid=true pieces=1 [y 288..318] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=289 structure=totw_modded:ice valid=true pieces=1 [y 288..318] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=289 structure=totw_devtest:ice_nopad valid=true pieces=1 [y 288..318] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=289 structure=totw_modded:badlands valid=true pieces=1 [y 288..318] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=290 structure=totw_modded:regular valid=false pieces=0  -> SKIPPED (no tower)
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=290 structure=totw_devtest:regular_nopad valid=true pieces=1 [y 289..319] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=290 structure=totw_modded:ice valid=false pieces=0  -> SKIPPED (no tower)
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=290 structure=totw_devtest:ice_nopad valid=true pieces=1 [y 289..319] -> bottom only
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=290 structure=totw_modded:badlands valid=false pieces=0  -> SKIPPED (no tower)
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=295 structure=totw_modded:regular valid=false pieces=0  -> SKIPPED (no tower)
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=295 structure=totw_devtest:regular_nopad valid=true pieces=1 [y 294..324] -> CUT OFF at build limit
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=295 structure=totw_modded:ice valid=false pieces=0  -> SKIPPED (no tower)
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=295 structure=totw_devtest:ice_nopad valid=true pieces=1 [y 294..324] -> CUT OFF at build limit
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=295 structure=totw_modded:badlands valid=false pieces=0  -> SKIPPED (no tower)
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=310 structure=totw_modded:regular valid=false pieces=0  -> SKIPPED (no tower)
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=310 structure=totw_devtest:regular_nopad valid=true pieces=1 [y 309..339] -> CUT OFF at build limit
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=310 structure=totw_modded:ice valid=false pieces=0  -> SKIPPED (no tower)
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=310 structure=totw_devtest:ice_nopad valid=true pieces=1 [y 309..339] -> CUT OFF at build limit
[Server thread/INFO] [TOTW-DEVCHECK/]: F surface=310 structure=totw_modded:badlands valid=false pieces=0  -> SKIPPED (no tower)
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:regular
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:regular is at [256, ~, -672] (659 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:ice is at [1024, ~, -1264] (1542 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:derelict_grass
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:derelict_grass is at [-432, ~, -1344] (1414 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:jungle
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:jungle is at [-640, ~, -704] (996 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate biome #totw_modded:has_structure/ice_tower
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest #totw_modded:has_structure/ice_tower (minecraft:frozen_peaks) is at [160, 136, -64] (71 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: DEVCHECK DONE
```

- F: without padding (`_nopad`), at surface 295 and 310 the tower bottom reaches y 324 / 339: cut off at the
  build limit. With the fix, at surface 290 and above the tower is skipped (no tower). Below that nothing
  changes except that a top is dropped 1 block earlier (surface 263 instead of 264).
- Towers still generate normally: /locate structure finds regular, ice, derelict_grass and jungle.
- C: ice tower tag has 17 biomes, no ocean and no End biome; contains snowy_plains, ice_spikes, snowy_taiga,
  snowy_slopes, frozen_peaks.
- D: all 6 advancements load; no advancement errors in the log.
- Loot (already correct here): 10000 rolls, every enchantment in `#minecraft:on_random_loot`.

Warnings/errors in the log mentioning totw_modded, tags, advancements, loot or structures: **none**. Only
generic lines remain (offline mode, yggdrasil key, Forge assets URL schema, and "Failed to load world data from
./world/level.dat" because the world was deleted before this run to start fresh).

## Not done
- No in-game visual check (Zach does that).
