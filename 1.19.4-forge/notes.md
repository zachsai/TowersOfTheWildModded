# 1.19.4-forge

- Fix branch: `fix/tag-spam-1.19.4-forge`
- Base branch: `1.19.4-forge` at `76ac36ec98c07d91a3a597d77fa1bb20c9b5c474`
- New head: `8863c5895b39f3213eb664ba677d2cfda8754a08`
- mod_version: 1.0.5 -> 1.0.6
- Java used: openjdk version "17.0.21.1" 2026-11-17 OpenJDK Runtime Environment (build 17.0.21.1+2-1-24.04.1-Ubuntu) 
- Jar (unrenamed, as Gradle produced it): `totw_modded-forge-1.19.4-1.0.6.jar`
- sha256: `d5f0dc45b5084f74e8328f61588653f9807d2378b697628663ad483e3e177db5`
- Commit: Stop tag errors without the supported mods and fix advancements without Waystones

## Diff vs base (git diff --stat)
```
 gradle.properties                                  |  2 +-
 .../data/totw_modded/advancements/root.json        |  2 +-
 .../worldgen/biome/has_structure/aether_tower.json |  5 ++-
 .../biome/has_structure/everbright_tower.json      | 40 +++++++++++++++----
 .../biome/has_structure/everdawn_tower.json        | 45 +++++++++++++++++-----
 .../worldgen/biome/has_structure/glacio_tower.json | 10 ++++-
 .../worldgen/biome/has_structure/mars_tower.json   | 10 ++++-
 .../biome/has_structure/mercury_tower.json         |  5 ++-
 .../worldgen/biome/has_structure/moon_tower.json   |  5 ++-
 .../biome/has_structure/ratlantis_tower.json       |  5 ++-
 .../biome/has_structure/tw_canopy_tower.json       | 15 ++++++--
 .../biome/has_structure/tw_mangrove_tower.json     | 10 ++++-
 .../worldgen/biome/has_structure/venus_tower.json  |  5 ++-
 13 files changed, 126 insertions(+), 33 deletions(-)
```

## Dev check before (unfixed base) and after (fix branch)
Headless dev server (./gradlew runServer, nogui), Java 17, EULA accepted, seed 12345, fresh world, no optional mods. /locate run through RCON (no player needed).

### Dev check: BEFORE (base 1.19.4-forge)
- Server started: 1 'Done (' line(s): Done (34.046s)
- Count of lines with "Couldn't load tag totw_modded": 0
- Count of ALL "Couldn't load tag" lines (any wording): 11
- Advancement parse/load errors for totw_modded: 6
- Loaded 1179 advancements
- /locate results:
    RCON> /locate structure totw_modded:regular -> The nearest totw_modded:regular is at [256, ~, -672] (659 blocks away)
    RCON> /locate structure totw_modded:ice -> The nearest totw_modded:ice is at [1024, ~, -1264] (1542 blocks away)
    RCON> /stop -> Stopping the server
- Lines mentioning totw_modded (or any Couldn't load tag line) with ERROR or WARN:
```
[15Dec2026 09:16:35.737] [Worker-Main-2/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [rats:ratlantis (from main)] as it is missing following references: rats:ratlantis (from main)
[15Dec2026 09:16:35.738] [Worker-Main-2/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [twilightforest:forest (from main), twilightforest:spooky_forest (from main), twilightforest:mushroom_forest (from main)] as it is missing following references: twilightforest:forest (from main), 
[15Dec2026 09:16:35.743] [Worker-Main-2/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [#aether:is_aether (from main)] as it is missing following references: #aether:is_aether (from main)
[15Dec2026 09:16:35.743] [Worker-Main-2/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [blue_skies:calming_skies (from main), blue_skies:brightlands (from main), blue_skies:slushlands (from main), blue_skies:frostbitten_forest (from main), blue_skies:frostbitten_forest_clearing (from main), blue_skies:snow_covered_pines (from main), blue_skies:brisk_meadow (from main), blue_skies:polar_
[15Dec2026 09:16:35.773] [Worker-Main-2/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [ad_astra:lunar_wastelands (from main)] as it is missing following references: ad_astra:lunar_wastelands (from main)
[15Dec2026 09:16:35.774] [Worker-Main-2/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [ad_astra:martian_canyon_creek (from main), ad_astra:martian_wastelands (from main)] as it is missing following references: ad_astra:martian_canyon_creek (from main), 
[15Dec2026 09:16:35.775] [Worker-Main-2/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [twilightforest:swamp (from main), twilightforest:fire_swamp (from main)] as it is missing following references: twilightforest:swamp (from main), 
[15Dec2026 09:16:35.776] [Worker-Main-2/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [ad_astra:infernal_venus_barrens (from main)] as it is missing following references: ad_astra:infernal_venus_barrens (from main)
[15Dec2026 09:16:35.776] [Worker-Main-2/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [blue_skies:unorthodox_valley (from main), blue_skies:shaded_woodlands (from main), blue_skies:crystal_dunes (from main), blue_skies:crystal_dunes_spikes (from main), blue_skies:sunset_maple_forest (from main), blue_skies:rising_creek (from main), blue_skies:crystal_roughs (from main), blue_skies:sear
[15Dec2026 09:16:35.776] [Worker-Main-2/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [ad_astra:glacio_snowy_barrens (from main), ad_astra:glacio_ice_peaks (from main)] as it is missing following references: ad_astra:glacio_snowy_barrens (from main), 
[15Dec2026 09:16:35.777] [Worker-Main-2/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [ad_astra:mercury_deltas (from main)] as it is missing following references: ad_astra:mercury_deltas (from main)
[15Dec2026 09:16:36.185] [main/ERROR] [net.minecraft.server.ServerAdvancementManager/]: Parsing error loading custom advancement totw_modded:root: Expected item to be an item, was unknown string 'waystones:mossy_waystone'
[15Dec2026 09:16:36.242] [main/ERROR] [net.minecraft.advancements.AdvancementList/]: Couldn't load advancement totw_modded:regular_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancements.DisplayInfo@658b33ae, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.minecraft.commands.CommandFunction$CacheableFunction@208350a7}, criteria={regular=net.
[15Dec2026 09:16:36.242] [main/ERROR] [net.minecraft.advancements.AdvancementList/]: Couldn't load advancement totw_modded:jungle_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancements.DisplayInfo@19931489, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.minecraft.commands.CommandFunction$CacheableFunction@208350a7}, criteria={jungle=net.mi
[15Dec2026 09:16:36.242] [main/ERROR] [net.minecraft.advancements.AdvancementList/]: Couldn't load advancement totw_modded:derelict_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancements.DisplayInfo@57a80a9e, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.minecraft.commands.CommandFunction$CacheableFunction@208350a7}, criteria={derelict=ne
[15Dec2026 09:16:36.242] [main/ERROR] [net.minecraft.advancements.AdvancementList/]: Couldn't load advancement totw_modded:ice_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancements.DisplayInfo@67f346f2, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.minecraft.commands.CommandFunction$CacheableFunction@208350a7}, criteria={ice=net.minecraf
[15Dec2026 09:16:36.242] [main/ERROR] [net.minecraft.advancements.AdvancementList/]: Couldn't load advancement totw_modded:derelict_grass_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancements.DisplayInfo@45f5ad3f, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.minecraft.commands.CommandFunction$CacheableFunction@208350a7}, criteria={derel
[15Dec2026 09:16:36.255] [main/WARN] [net.minecraft.core.MappedRegistry/]: Not all defined tags for registry ResourceKey[minecraft:root / minecraft:worldgen/biome] are present in data pack: totw_modded:has_structure/aether_tower, totw_modded:has_structure/everbright_tower, totw_modded:has_structure/everdawn_tower, totw_modded:has_structure/glacio_tower, totw_modded:has_structure/mars_tower, totw_m
```

### Dev check: AFTER (fix/tag-spam-1.19.4-forge)
- Server started: 1 'Done (' line(s): Done (32.236s)
- Count of lines with "Couldn't load tag totw_modded": 0
- Count of ALL "Couldn't load tag" lines (any wording): 0
- Advancement parse/load errors for totw_modded: 0
- Loaded 1185 advancements
- /locate results:
    RCON> /locate structure totw_modded:regular -> The nearest totw_modded:regular is at [256, ~, -672] (659 blocks away)
    RCON> /locate structure totw_modded:ice -> The nearest totw_modded:ice is at [1024, ~, -1264] (1542 blocks away)
    RCON> /stop -> Stopping the server
- Lines mentioning totw_modded (or any Couldn't load tag line) with ERROR or WARN:
```
```

## Other notes
- No optional mods: this branch's build.gradle puts Waystones, Ad Astra, Blue Skies, Bumblezone, Aether, Twilight Forest and others on the dev runtime as `implementation fg.deobf(...)`. For both dev-check runs (base and fix) those lines were switched to `compileOnly` as a temporary, uncommitted helper. It was reverted with `git checkout -- build.gradle` before the final `clean build`, and the committed build.gradle is unchanged.
- Forge logs the tag error as "Couldn't load tag [rats:ratlantis (from main)] ..." and never prints the tag id. The exact string "Couldn't load tag totw_modded" therefore shows 0 even on the unfixed base. Use the count of ALL "Couldn't load tag" lines for before vs after.
- Fabric-only checks (fabric.mod.json, runDatagen): not applicable (Forge).
- Other tag files: data/totw_modded/tags/items/gliders.json already had every non-vanilla entry as {"id", "required": false}; unchanged.
- Advancements: only advancements/root.json referenced waystones (icon); changed to minecraft:lodestone, same as 1.20.1. No other advancement file references waystones. Loaded advancements went 1179 -> 1185. META-INF/mods.toml lists waystones as an optional dependency (mandatory=false); left as is.
- Maven: maven.moddinglegacy.com (a repository in this branch's build.gradle) is blocked by this environment's network policy (HTTP 403 via proxy). The dev runs and the final build still succeeded because everything needed came from other repositories. repo.maven.apache.org returned a one-time HTTP 429 (rate limit) on the first setup run; a retry worked.
- Temporary helpers (run/ dir, eula.txt, server.properties, RCON client, compileOnly swap) were removed or reverted; the final clean build ran on a clean tree.
- Waystones, Twilight Forest, Aether, Hang Glider, JEI and others are on this branch's dev runtime, so the same temporary compileOnly swap was used for both dev runs.
- *.disabled files present (ignored, not edited): data/totw_modded/worldgen/structure/bumblezone.json.disabled
- Problem already on the branch (dev environment only): with gradle.properties as committed (mapping_channel=parchment, mapping_version=2023.06.25-1.19.3, i.e. 1.19.3 Parchment on 1.19.4), the dev server crashes before it starts. The error is `java.lang.ClassFormatError: Duplicate method name "lambda$fillSystemReport$16" ... in class file net/minecraft/server/MinecraftServer`. The crash happens with and without the compileOnly swap, so the helper didn't cause it. For the dev check only, gradle.properties was temporarily set to mapping_channel=official, mapping_version=1.19.4 (uncommitted). Both base and fix runs then started cleanly. Both changes were reverted before the final clean build, and the committed gradle.properties keeps Parchment 1.19.3 with only mod_version bumped. The shipped jar is reobfuscated, so the dev mappings do not affect it. Suggested follow-up, not done here: switch this branch to Parchment mappings for 1.19.4 or to official mappings.
