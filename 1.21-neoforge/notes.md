# 1.21-neoforge

- Base branch: 1.21-neoforge at 8e934989168652ae34b7f4491e754db077452961 (matched the brief)
- Fix branch: fix/player-feedback-totw-1.21-neoforge at c8d9edcefac1f85de103174d88114ae33b570c3f
- mod_version: 1.1.2 -> 1.1.3
- Jar: totw_modded-neoforge-1.21-1.1.3.jar (see SHA256SUMS)
- Build: `./gradlew clean build` BUILD SUCCESSFUL (Java 21, NeoForge 21.0.83-beta)

## What changed

**B. Loot books** - `"treasure": true` -> `"options": "#minecraft:on_random_loot"` in the three
`enchant_with_levels` functions of `tower_chest.json` and `ocean_tower_chest.json` (same as 1.21.11-forge).

**D. Advancements without Waystones** - root icon `waystones:mossy_waystone` -> `minecraft:lodestone`; every icon
key `"item"` -> `"id"`; root criterion `item` -> `items` (1.21 item predicate, as on 1.21.11-forge).

**C** was already shipped on this branch (`#c:is_cold/overworld` + `remove #c:is_ocean`). Not changed; the run
below confirms `remove` works on NeoForge 1.21.

**F.** No change: MC 1.21 `dimension_padding` does not skip the start piece (details in ../1.21-forge/notes.md).

## Tests run

Dev server `./gradlew runServer` (headless, EULA accepted, seed 12345, no optional mods). Temporary dev-only
check class (NOT committed, removed before the final build) printed tags, rolled each chest loot table 5000
times, listed advancements and ran /locate.

```
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #totw_modded:has_structure/ice_tower = [minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:taiga]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #c:is_cold = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:end_barrens, minecraft:end_highlands, minecraft:end_midlands, minecraft:frozen_ocean, minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:small_end_islands, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:taiga, minecraft:the_end]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #c:is_cold/overworld = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:taiga]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #c:is_ocean = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:deep_lukewarm_ocean, minecraft:deep_ocean, minecraft:frozen_ocean, minecraft:lukewarm_ocean, minecraft:ocean, minecraft:warm_ocean]
[Server thread/INFO] [TOTW-DEVCHECK/]: TAG #c:is_snowy = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
[Server thread/INFO] [TOTW-DEVCHECK/]: ICE_TOWER ocean/end entries: []
[Server thread/INFO] [TOTW-DEVCHECK/]: LOOT totw_modded:tower_chest rolls=5000 enchantedItems=1311 enchantCounts={minecraft:aqua_affinity=41, minecraft:bane_of_arthropods=83, minecraft:binding_curse=16, minecraft:blast_protection=33, minecraft:breach=39, minecraft:channeling=19, minecraft:density=71, minecraft:depth_strider=43, minecraft:efficiency=174, minecraft:feather_falling=20, minecraft:fire_aspect=30, minecraft:fire_protection=112, minecraft:flame=31, minecraft:fortune=35, minecraft:frost_walker=42, minecraft:impaling=31, minecraft:infinity=20, minecraft:knockback=94, minecraft:looting=48, minecraft:loyalty=109, minecraft:luck_of_the_sea=43, minecraft:lure=37, minecraft:mending=43, minecraft:multishot=52, minecraft:piercing=197, minecraft:power=175, minecraft:projectile_protection=2, minecraft:protection=205, minecraft:punch=45, minecraft:quick_charge=89, minecraft:respiration=31, minecraft:riptide=36, minecraft:sharpness=170, minecraft:silk_touch=20, minecraft:smite=78, minecraft:sweeping_edge=37, minecraft:thorns=19, minecraft:unbreaking=92, minecraft:vanishing_curse=21}
[Server thread/INFO] [TOTW-DEVCHECK/]: LOOT totw_modded:tower_chest enchantments NOT in #minecraft:on_random_loot: []
[Server thread/INFO] [TOTW-DEVCHECK/]: LOOT totw_modded:ocean_tower_chest rolls=5000 enchantedItems=1376 enchantCounts={minecraft:aqua_affinity=40, minecraft:bane_of_arthropods=86, minecraft:binding_curse=23, minecraft:blast_protection=35, minecraft:breach=33, minecraft:channeling=23, minecraft:density=98, minecraft:depth_strider=51, minecraft:efficiency=193, minecraft:feather_falling=25, minecraft:fire_aspect=44, minecraft:fire_protection=98, minecraft:flame=50, minecraft:fortune=37, minecraft:frost_walker=39, minecraft:impaling=35, minecraft:infinity=25, minecraft:knockback=92, minecraft:looting=42, minecraft:loyalty=79, minecraft:luck_of_the_sea=37, minecraft:lure=36, minecraft:mending=31, minecraft:multishot=40, minecraft:piercing=205, minecraft:power=184, minecraft:projectile_protection=3, minecraft:protection=198, minecraft:punch=35, minecraft:quick_charge=112, minecraft:respiration=34, minecraft:riptide=45, minecraft:sharpness=168, minecraft:silk_touch=21, minecraft:smite=99, minecraft:sweeping_edge=43, minecraft:thorns=22, minecraft:unbreaking=123, minecraft:vanishing_curse=24}
[Server thread/INFO] [TOTW-DEVCHECK/]: LOOT totw_modded:ocean_tower_chest enchantments NOT in #minecraft:on_random_loot: []
[Server thread/INFO] [TOTW-DEVCHECK/]: ADVANCEMENTS loaded for totw_modded (6): [totw_modded:derelict_grass_tower, totw_modded:derelict_tower, totw_modded:ice_tower, totw_modded:jungle_tower, totw_modded:regular_tower, totw_modded:root]
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:regular
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:regular is at [-656, ~, -672] (860 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:ice
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:ice is at [-416, ~, -2576] (2525 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:derelict_grass
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:derelict_grass is at [16, ~, -1376] (1296 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate structure totw_modded:jungle
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:jungle is at [-608, ~, 2400] (2546 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: CMD /locate biome #totw_modded:has_structure/ice_tower
[Server thread/INFO] [minecraft/MinecraftServer]: The nearest #totw_modded:has_structure/ice_tower (minecraft:taiga) is at [-64, 108, -112] (45 blocks away)
[Server thread/INFO] [TOTW-DEVCHECK/]: DEVCHECK DONE
```

- B: 10000 rolls, every enchantment is in `#minecraft:on_random_loot`; no soul_speed, swift_sneak, wind_burst.
- C (already shipped): ice tower tag has no ocean and no End biome; `remove` works on NeoForge 1.21.
- D: all 6 advancements load.
- Warnings/errors mentioning totw_modded, tags, advancements, loot or structures: **none**.

## Not done
- No in-game visual check (Zach does that).
