# 1.21-forge

- Base branch: 1.21-forge at 02faa62f4c6f656c33ebb78d947273efc180502a (matched the brief)
- Fix branch: fix/player-feedback-totw-1.21-forge at 06ff5dc8b706872422d0e7fa96afec0954a20315
- mod_version: 1.0.9 -> 1.0.10
- Jar: totw_modded-forge-1.21-1.0.10.jar (see SHA256SUMS)
- Build: `./gradlew clean build` BUILD SUCCESSFUL (Java 21, Forge 1.21-51.0.18)

## What changed

**B. Loot books** - `loot_table/tower_chest.json` and `loot_table/ocean_tower_chest.json`: the three
`minecraft:enchant_with_levels` functions had `"treasure": true`, which 1.21 ignores (so any enchantment in
the registry could roll). Replaced with `"options": "#minecraft:on_random_loot"`, the same as 1.21.11-forge.
Levels unchanged. Both loot tables are now byte-identical in content to 1.21.11-forge.

**C. Ice towers in the End / oceans** - `tags/worldgen/biome/has_structure/ice_tower.json`: `#c:is_cold` ->
`#c:is_cold/overworld` (no End biomes) plus `"remove": [{"id": "#c:is_ocean", "required": false}]`.
Forge 1.21 supports `remove` in tag files (Forge patch to `TagFile`/`TagLoader`; checked in
forge-1.21-51.0.18 sources and proven at runtime below).

**D. Advancements without Waystones** - `advancement/*.json`: root icon `waystones:mossy_waystone` ->
`minecraft:lodestone`; every icon key `"item"` -> `"id"` (1.20.5+ item stack format, the old key made every
advancement fail to parse). Root criterion `{"item": "minecraft:crafting_table"}` -> `{"items": "minecraft:crafting_table"}`
(1.21 item predicate format, same as 1.21.11-forge; the old key was silently ignored so the root unlocked on any item).
No other optional-mod items in any advancement.

**F. Towers above 320** - no change. See "F" below.

## Tests run

Dev server: `./gradlew runServer` (headless, `--nogui`, EULA accepted in run/, seed 12345, no optional mods).
A temporary dev-only check class (NOT committed, removed before the final build) ran on server start: printed
resolved tags, rolled both chest loot tables 5000 times each, listed loaded advancements, ran /locate, then stopped.

Forge 51.0.18 (the version this branch builds against) ships only `forge:` biome tags, no `c:` tags. Players on
newer Forge 1.21.x get `c:` tags from Forge itself (Forge 1.21.1-52.1.0 ships `c:is_cold` = overworld + End).
To test the real situation, a temporary test datapack in run/world/datapacks (not committed) added the `c:`
biome tags exactly as Forge 1.21.1-52.1.0 ships them (`is_cold`, `is_cold/overworld`, `is_cold/end`,
`is_ocean`, `is_shallow_ocean`, `is_deep_ocean`). The log shows `#c:is_cold` then contains the End biomes,
which reproduces the player report.

Result log excerpt:
```
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/ice_tower = [minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:stony_shore, minecraft:taiga, minecraft:windswept_forest, minecraft:windswept_gravelly_hills, minecraft:windswept_hills]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #c:is_cold = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:end_barrens, minecraft:end_highlands, minecraft:end_midlands, minecraft:frozen_ocean, minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_taiga, minecraft:small_end_islands, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:stony_shore, minecraft:taiga, minecraft:the_end, minecraft:windswept_forest, minecraft:windswept_gravelly_hills, minecraft:windswept_hills]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #c:is_cold/overworld = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:old_growth_spruce_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:stony_shore, minecraft:taiga, minecraft:windswept_forest, minecraft:windswept_gravelly_hills, minecraft:windswept_hills]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #c:is_ocean = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:deep_lukewarm_ocean, minecraft:deep_ocean, minecraft:frozen_ocean, minecraft:lukewarm_ocean, minecraft:ocean, minecraft:warm_ocean]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #c:is_snowy = null
[Server thread/INFO] [TOTW-DEVCHECK/]: ICE_TOWER ocean/end entries: []
[Server thread/INFO] [TOTW-DEVCHECK/]: LOOT totw_modded:tower_chest rolls=5000 enchantedItems=1402 enchantCounts={minecraft:aqua_affinity=63, minecraft:bane_of_arthropods=90, minecraft:binding_curse=23, minecraft:blast_protection=27, minecraft:breach=47, minecraft:channeling=20, minecraft:density=107, minecraft:depth_strider=40, minecraft:efficiency=198, minecraft:feather_falling=15, minecraft:fire_aspect=30, minecraft:fire_protection=112, minecraft:flame=50, minecraft:fortune=34, minecraft:frost_walker=36, minecraft:impaling=34, minecraft:infinity=27, minecraft:knockback=105, minecraft:looting=36, minecraft:loyalty=109, minecraft:luck_of_the_sea=43, minecraft:lure=45, minecraft:mending=41, minecraft:multishot=43, minecraft:piercing=206, minecraft:power=208, minecraft:projectile_protection=4, minecraft:protection=202, minecraft:punch=43, minecraft:quick_charge=113, minecraft:respiration=37, minecraft:riptide=55, minecraft:sharpness=171, minecraft:silk_touch=21, minecraft:smite=83, minecraft:sweeping_edge=40, minecraft:thorns=19, minecraft:unbreaking=109, minecraft:vanishing_curse=27}
[Server thread/INFO] [TOTW-DEVCHECK/]: LOOT totw_modded:tower_chest enchantments NOT in #minecraft:on_random_loot: []
[Server thread/INFO] [TOTW-DEVCHECK/]: LOOT totw_modded:ocean_tower_chest rolls=5000 enchantedItems=1324 enchantCounts={minecraft:aqua_affinity=31, minecraft:bane_of_arthropods=74, minecraft:binding_curse=9, minecraft:blast_protection=46, minecraft:breach=43, minecraft:channeling=17, minecraft:density=88, minecraft:depth_strider=46, minecraft:efficiency=189, minecraft:feather_falling=21, minecraft:fire_aspect=40, minecraft:fire_protection=78, minecraft:flame=40, minecraft:fortune=30, minecraft:frost_walker=33, minecraft:impaling=36, minecraft:infinity=18, minecraft:knockback=113, minecraft:looting=27, minecraft:loyalty=101, minecraft:luck_of_the_sea=36, minecraft:lure=46, minecraft:mending=31, minecraft:multishot=35, minecraft:piercing=189, minecraft:power=206, minecraft:projectile_protection=1, minecraft:protection=183, minecraft:punch=51, minecraft:quick_charge=105, minecraft:respiration=34, minecraft:riptide=39, minecraft:sharpness=166, minecraft:silk_touch=15, minecraft:smite=83, minecraft:sweeping_edge=39, minecraft:thorns=11, minecraft:unbreaking=91, minecraft:vanishing_curse=21}
[Server thread/INFO] [TOTW-DEVCHECK/]: LOOT totw_modded:ocean_tower_chest enchantments NOT in #minecraft:on_random_loot: []
[Server thread/INFO] [TOTW-DEVCHECK/]: ADVANCEMENTS loaded for totw_modded (6): [totw_modded:derelict_grass_tower, totw_modded:derelict_tower, totw_modded:ice_tower, totw_modded:jungle_tower, totw_modded:regular_tower, totw_modded:root]
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:regular
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:regular is at [256, ~, -672] (659 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:ice is at [1024, ~, -1264] (1542 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:derelict_grass
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:derelict_grass is at [-432, ~, -1344] (1414 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:jungle
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:jungle is at [-640, ~, -704] (996 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate biome #totw_modded:has_structure/ice_tower
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest #totw_modded:has_structure/ice_tower (minecraft:frozen_peaks) is at [160, 144, -64] (71 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: DEVCHECK DONE
```
(`#c:is_snowy = null` is expected: that tag does not exist on Forge.)

- C: ice_tower tag = 16 biomes, no ocean and no End biome; contains snowy_plains, ice_spikes, snowy_taiga,
  snowy_slopes, frozen_peaks. `remove` works on Forge 1.21.
- B: 10000 rolls, every enchantment found is in `#minecraft:on_random_loot`; no soul_speed, swift_sneak, wind_burst.
- D: all 6 totw_modded advancements load.
- /locate structure works for regular, ice, derelict_grass, jungle.

Warnings/errors in the dev server log that mention totw_modded, tags, advancements, loot or structures: **none**.
Only generic dev-environment lines remain (offline mode, Forge config auto-correct, yggdrasil key fetch).

## F. Towers poking above 320 - not changed, why

MC 1.21 does have `dimension_padding` on `minecraft:jigsaw` (`JigsawStructure.CODEC`, `DimensionPadding`).
But in 1.21 it only shrinks the space the *child* pieces may use (`JigsawPlacement.addPieces` builds the
allowed box as `min(y + max_distance, maxBuildHeight - padding.top)`). There is no check on the start piece:
the start piece (tower bottom, 31 tall) is always placed. Checked with javap on the mapped 1.21 jar: no
start-height check between moving the start piece and creating the GenerationStub.

So in 1.21 a top padding would not skip a tower that cannot fit. It would only drop the tower top more often
and leave more towers without their top. Per the brief, nothing was changed for F.

Also good to know: even without padding, 1.21 already refuses a tower top that would cross 320. The only way
blocks get cut at 320 on 1.21 is when the surface is above about y 289 and the 31 block bottom itself crosses the limit.

Note for Zach: this jar declares `minecraft [1.21,)`, and issue #36 was on MC 1.21.10. Later MC versions add
a start piece check (see the 1.21.11-forge notes), so a padding *would* work for players running this jar on a
newer MC. That is a decision for the team; it was not done here because the brief says to judge by this version.

## Not done
- No in-game visual check (Zach does that).
