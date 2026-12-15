# 1.21-fabric

- Base branch: 1.21-fabric at c823186d211162988777301e9de54b7ea80f9c1c (matched the brief)
- Fix branch: fix/player-feedback-totw-1.21-fabric at 1dcabd99963522016af98ffffcf642fc36a9de5a
- mod_version: 1.0.10 -> 1.0.11
- Jar: totw_modded-fabric-1.21-1.0.11.jar (see SHA256SUMS; the -sources jar is not included)
- Build: `./gradlew clean build` BUILD SUCCESSFUL (Java 21, Loom 1.7, Fabric API 0.100.6+1.21)

## What changed

**B. Loot books** - same as 1.21-forge: `"treasure": true` -> `"options": "#minecraft:on_random_loot"` in the
three `enchant_with_levels` functions of `tower_chest.json` and `ocean_tower_chest.json`. Levels unchanged.

**C. Ice towers in oceans** - `tags/worldgen/biome/has_structure/ice_tower.json`.
`fabric:remove` does **not** work on Fabric 1.21 (proof below), so instead of `#c:is_cold/overworld` the tag is
now a land-only list: the 5 original vanilla biomes, plus the land and river biomes Fabric's
`#c:is_cold/overworld` gave before (taiga, old_growth_pine_taiga, grove, jagged_peaks, snowy_beach, frozen_river),
plus `{"id": "#c:is_snowy", "required": false}` so modded snowy biomes still count.
`#c:is_snowy` in Fabric API 0.100.6 has no ocean (checked in the jar and at runtime).
Trade-off: a modded biome that is only in `c:is_cold/overworld` (through `c:climate_cold`) and not in
`c:is_snowy` no longer gets ice towers. Vanilla result is the same as before minus the 4 cold/frozen oceans.

**D. Advancements without Waystones** - same as 1.21-forge (root icon lodestone, icon key `item` -> `id`,
root criterion `item` -> `items`).

**F.** No change, same reason as 1.21-forge (MC 1.21 `dimension_padding` does not skip the start piece).

## Tests run

Dev server: `./gradlew runServer` (headless, EULA accepted, seed 12345, no optional mods: only Fabric API).
A temporary dev-only check (NOT committed: temporary entrypoint in fabric.mod.json + class, both reverted
before the final build) printed tags, rolled loot 5000 times per table, listed advancements and ran /locate.
A temporary test datapack (NOT committed) added `totw_devtest:fabric_remove_probe`, a tag written exactly in
the shipped 26.3/26.4 Fabric form (`values: #c:is_cold/overworld`, `fabric:remove: #c:is_ocean`).

Result log excerpt:
```
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_modded:has_structure/ice_tower = [minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:taiga]
[Server thread/INFO] (TOTW-DEVCHECK) TAG #totw_devtest:fabric_remove_probe = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:taiga]
[Server thread/INFO] (TOTW-DEVCHECK) TAG #c:is_cold = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:taiga]
[Server thread/INFO] (TOTW-DEVCHECK) TAG #c:is_cold/overworld = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:frozen_ocean, minecraft:frozen_peaks, minecraft:frozen_river, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:old_growth_pine_taiga, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga, minecraft:taiga]
[Server thread/INFO] (TOTW-DEVCHECK) TAG #c:is_ocean = [minecraft:cold_ocean, minecraft:deep_cold_ocean, minecraft:deep_frozen_ocean, minecraft:deep_lukewarm_ocean, minecraft:deep_ocean, minecraft:frozen_ocean, minecraft:lukewarm_ocean, minecraft:ocean, minecraft:warm_ocean]
[Server thread/INFO] (TOTW-DEVCHECK) TAG #c:is_snowy = [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_beach, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
[Server thread/INFO] (TOTW-DEVCHECK) ICE_TOWER ocean/end entries: []
[Server thread/INFO] (TOTW-DEVCHECK) LOOT totw_modded:tower_chest rolls=5000 enchantedItems=1394 enchantCounts={minecraft:aqua_affinity=42, minecraft:bane_of_arthropods=85, minecraft:binding_curse=27, minecraft:blast_protection=25, minecraft:breach=20, minecraft:channeling=32, minecraft:density=85, minecraft:depth_strider=42, minecraft:efficiency=191, minecraft:feather_falling=19, minecraft:fire_aspect=33, minecraft:fire_protection=101, minecraft:flame=45, minecraft:fortune=49, minecraft:frost_walker=45, minecraft:impaling=31, minecraft:infinity=32, minecraft:knockback=101, minecraft:looting=43, minecraft:loyalty=91, minecraft:luck_of_the_sea=42, minecraft:lure=41, minecraft:mending=41, minecraft:multishot=44, minecraft:piercing=198, minecraft:power=221, minecraft:projectile_protection=3, minecraft:protection=213, minecraft:punch=35, minecraft:quick_charge=99, minecraft:respiration=47, minecraft:riptide=43, minecraft:sharpness=183, minecraft:silk_touch=18, minecraft:smite=84, minecraft:sweeping_edge=56, minecraft:thorns=14, minecraft:unbreaking=103, minecraft:vanishing_curse=26}
[Server thread/INFO] (TOTW-DEVCHECK) LOOT totw_modded:tower_chest enchantments NOT in #minecraft:on_random_loot: []
[Server thread/INFO] (TOTW-DEVCHECK) LOOT totw_modded:ocean_tower_chest rolls=5000 enchantedItems=1339 enchantCounts={minecraft:aqua_affinity=37, minecraft:bane_of_arthropods=93, minecraft:binding_curse=17, minecraft:blast_protection=44, minecraft:breach=29, minecraft:channeling=21, minecraft:density=80, minecraft:depth_strider=57, minecraft:efficiency=169, minecraft:feather_falling=22, minecraft:fire_aspect=37, minecraft:fire_protection=103, minecraft:flame=43, minecraft:fortune=39, minecraft:frost_walker=49, minecraft:impaling=34, minecraft:infinity=23, minecraft:knockback=101, minecraft:looting=39, minecraft:loyalty=96, minecraft:luck_of_the_sea=47, minecraft:lure=39, minecraft:mending=59, minecraft:multishot=45, minecraft:piercing=196, minecraft:power=188, minecraft:projectile_protection=1, minecraft:protection=164, minecraft:punch=42, minecraft:quick_charge=96, minecraft:respiration=40, minecraft:riptide=40, minecraft:sharpness=172, minecraft:silk_touch=21, minecraft:smite=92, minecraft:sweeping_edge=51, minecraft:thorns=21, minecraft:unbreaking=95, minecraft:vanishing_curse=18}
[Server thread/INFO] (TOTW-DEVCHECK) LOOT totw_modded:ocean_tower_chest enchantments NOT in #minecraft:on_random_loot: []
[Server thread/INFO] (TOTW-DEVCHECK) ADVANCEMENTS loaded for totw_modded (6): [totw_modded:derelict_grass_tower, totw_modded:derelict_tower, totw_modded:ice_tower, totw_modded:jungle_tower, totw_modded:regular_tower, totw_modded:root]
[Server thread/INFO] (TOTW-DEVCHECK) CMD /locate structure totw_modded:regular
[Server thread/INFO] (Minecraft) The nearest totw_modded:regular is at [256, ~, -672] (659 blocks away)
[Server thread/INFO] (TOTW-DEVCHECK) CMD /locate structure totw_modded:ice
[Server thread/INFO] (Minecraft) The nearest totw_modded:ice is at [1024, ~, -1264] (1542 blocks away)
[Server thread/INFO] (TOTW-DEVCHECK) CMD /locate structure totw_modded:derelict_grass
[Server thread/INFO] (Minecraft) The nearest totw_modded:derelict_grass is at [-432, ~, -1344] (1414 blocks away)
[Server thread/INFO] (TOTW-DEVCHECK) CMD /locate structure totw_modded:jungle
[Server thread/INFO] (Minecraft) The nearest totw_modded:jungle is at [-640, ~, -704] (996 blocks away)
[Server thread/INFO] (TOTW-DEVCHECK) CMD /locate biome #totw_modded:has_structure/ice_tower
[Server thread/INFO] (Minecraft) The nearest #totw_modded:has_structure/ice_tower (minecraft:frozen_peaks) is at [160, 144, -64] (71 blocks away)
[Server thread/INFO] (TOTW-DEVCHECK) DEVCHECK DONE
```

- C: ice_tower tag = 11 biomes, no ocean, no End biome; contains snowy_plains, ice_spikes, snowy_taiga,
  snowy_slopes, frozen_peaks.
- `fabric:remove` probe still contains cold_ocean, deep_cold_ocean, deep_frozen_ocean, frozen_ocean, so the
  key is silently ignored on Fabric 1.21. The string `fabric:remove` does not appear in any Fabric API 0.100.6
  module jar either. (Newer Fabric API for 26.x does have it, in its Tag API v1 module, so the shipped
  26.3/26.4 Fabric fix uses a real key there; it just cannot be used on 1.21.)
- B: 10000 rolls, every enchantment is in `#minecraft:on_random_loot`; no soul_speed, swift_sneak, wind_burst.
- D: all 6 advancements load. /locate works for regular, ice, derelict_grass, jungle.

Warnings/errors mentioning totw_modded, tags, advancements, loot or structures:
```
[ForkJoinPool-1-worker-1/WARN] (FabricLoader/Metadata) Mod totw_modded uses the version fabric-1.21-1.0.11 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
That one is old and not from these fixes: Loom builds the version string as `fabric-1.21-1.0.11`, which Fabric
Loader cannot parse as SemVer. Harmless; left alone (outside this brief).
The other dev-only warning is Fabric API's "Untranslated Item Tags" notice (about tag translations, not ours).

## Not done
- No in-game visual check (Zach does that).
