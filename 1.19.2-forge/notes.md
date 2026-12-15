# 1.19.2-forge

- Fix branch: `fix/tag-spam-1.19.2-forge`
- Base branch: `1.19.2-forge` at `fb43ce873597c6c211064115d2f243a64eb47c23`
- New head: `f25b2400134904bedc9c9821b6028da18dda613d`
- mod_version: 1.0.5 -> 1.0.6
- Java used: openjdk version "17.0.21.1" 2026-11-17 OpenJDK Runtime Environment (build 17.0.21.1+2-1-24.04.1-Ubuntu) 
- Jar (unrenamed, as Gradle produced it): `totw_modded-1.19.2-1.0.6.jar`
- sha256: `74e4641184686001138511151ec368d18a70f6987182cda94bb667a6f6cfcd59`
- Commit: Stop tag errors without the supported mods and fix advancements without Waystones

## Diff vs base (git diff --stat)
```
 gradle.properties                                  |  2 +-
 .../data/totw_modded/advancements/root.json        |  2 +-
 .../worldgen/biome/has_structure/aether_tower.json |  5 ++-
 .../biome/has_structure/bumblezone_tower.json      | 10 ++++-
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
 14 files changed, 134 insertions(+), 35 deletions(-)
```

## Dev check before (unfixed base) and after (fix branch)
Headless dev server (./gradlew runServer, nogui), Java 17, EULA accepted, seed 12345, fresh world, no optional mods. /locate run through RCON (no player needed).

### Dev check: BEFORE (base 1.19.2-forge)
- Server started: 1 'Done (' line(s): Done (88.955s)
- Count of lines with "Couldn't load tag totw_modded": 0
- Count of ALL "Couldn't load tag" lines (any wording): 12
- Advancement parse/load errors for totw_modded: 6
- Loaded 1179 advancements
- /locate results:
    RCON> /locate structure totw_modded:regular -> The nearest totw_modded:regular is at [256, ~, -672] (659 blocks away)
    RCON> /locate structure totw_modded:ice -> The nearest totw_modded:ice is at [1024, ~, -1264] (1542 blocks away)
    RCON> /stop -> Stopping the server
- Lines mentioning totw_modded (or any Couldn't load tag line) with ERROR or WARN:
```
[15Dec2026 09:05:27.825] [Worker-Main-1/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [rats:ratlantis (from main)] as it is missing following references: rats:ratlantis (from main)
[15Dec2026 09:05:27.828] [Worker-Main-1/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [twilightforest:forest (from main), twilightforest:spooky_forest (from main), twilightforest:mushroom_forest (from main)] as it is missing following references: twilightforest:forest (from main), 
[15Dec2026 09:05:27.879] [Worker-Main-1/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [#aether:is_aether (from main)] as it is missing following references: #aether:is_aether (from main)
[15Dec2026 09:05:27.879] [Worker-Main-1/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [blue_skies:calming_skies (from main), blue_skies:brightlands (from main), blue_skies:slushlands (from main), blue_skies:frostbitten_forest (from main), blue_skies:frostbitten_forest_clearing (from main), blue_skies:snow_covered_pines (from main), blue_skies:brisk_meadow (from main), blue_skies:polar_
[15Dec2026 09:05:27.880] [Worker-Main-1/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [ad_astra:lunar_wastelands (from main)] as it is missing following references: ad_astra:lunar_wastelands (from main)
[15Dec2026 09:05:27.880] [Worker-Main-1/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [ad_astra:martian_canyon_creek (from main), ad_astra:martian_wastelands (from main)] as it is missing following references: ad_astra:martian_canyon_creek (from main), 
[15Dec2026 09:05:27.880] [Worker-Main-1/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [the_bumblezone:crystal_canyon (from main), the_bumblezone:pollinated_fields (from main)] as it is missing following references: the_bumblezone:crystal_canyon (from main), 
[15Dec2026 09:05:27.880] [Worker-Main-1/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [twilightforest:swamp (from main), twilightforest:fire_swamp (from main)] as it is missing following references: twilightforest:swamp (from main), 
[15Dec2026 09:05:27.880] [Worker-Main-1/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [ad_astra:infernal_venus_barrens (from main)] as it is missing following references: ad_astra:infernal_venus_barrens (from main)
[15Dec2026 09:05:27.895] [Worker-Main-1/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [blue_skies:unorthodox_valley (from main), blue_skies:shaded_woodlands (from main), blue_skies:crystal_dunes (from main), blue_skies:crystal_dunes_spikes (from main), blue_skies:sunset_maple_forest (from main), blue_skies:rising_creek (from main), blue_skies:crystal_roughs (from main), blue_skies:sear
[15Dec2026 09:05:27.895] [Worker-Main-1/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [ad_astra:glacio_snowy_barrens (from main), ad_astra:glacio_ice_peaks (from main)] as it is missing following references: ad_astra:glacio_snowy_barrens (from main), 
[15Dec2026 09:05:27.896] [Worker-Main-1/ERROR] [net.minecraft.tags.TagLoader/]: Couldn't load tag [ad_astra:mercury_deltas (from main)] as it is missing following references: ad_astra:mercury_deltas (from main)
[15Dec2026 09:05:29.799] [main/ERROR] [net.minecraft.server.ServerAdvancementManager/]: Parsing error loading custom advancement totw_modded:root: Expected item to be an item, was unknown string 'waystones:mossy_waystone'
[15Dec2026 09:05:30.095] [main/ERROR] [net.minecraft.advancements.AdvancementList/]: Couldn't load advancement totw_modded:regular_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancements.DisplayInfo@610ad623, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.minecraft.commands.CommandFunction$CacheableFunction@1eb36e81}, criteria={regular=net.
[15Dec2026 09:05:30.097] [main/ERROR] [net.minecraft.advancements.AdvancementList/]: Couldn't load advancement totw_modded:jungle_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancements.DisplayInfo@195fe8b5, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.minecraft.commands.CommandFunction$CacheableFunction@1eb36e81}, criteria={jungle=net.mi
[15Dec2026 09:05:30.100] [main/ERROR] [net.minecraft.advancements.AdvancementList/]: Couldn't load advancement totw_modded:derelict_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancements.DisplayInfo@1421e0d4, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.minecraft.commands.CommandFunction$CacheableFunction@1eb36e81}, criteria={derelict=ne
[15Dec2026 09:05:30.101] [main/ERROR] [net.minecraft.advancements.AdvancementList/]: Couldn't load advancement totw_modded:ice_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancements.DisplayInfo@203ef2f3, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.minecraft.commands.CommandFunction$CacheableFunction@1eb36e81}, criteria={ice=net.minecraf
[15Dec2026 09:05:30.103] [main/ERROR] [net.minecraft.advancements.AdvancementList/]: Couldn't load advancement totw_modded:derelict_grass_tower: Task Advancement{parentId=totw_modded:root, display=net.minecraft.advancements.DisplayInfo@2950bb2d, rewards=AdvancementRewards{experience=0, loot=[], recipes=[], function=net.minecraft.commands.CommandFunction$CacheableFunction@1eb36e81}, criteria={derel
[15Dec2026 09:05:30.251] [main/WARN] [net.minecraft.core.MappedRegistry/]: Not all defined tags for registry ResourceKey[minecraft:root / minecraft:worldgen/biome] are present in data pack: totw_modded:has_structure/aether_tower, totw_modded:has_structure/everbright_tower, totw_modded:has_structure/everdawn_tower, totw_modded:has_structure/glacio_tower, totw_modded:has_structure/mars_tower, totw_m
```

### Dev check: AFTER (fix/tag-spam-1.19.2-forge)
- Server started: 1 'Done (' line(s): Done (49.610s)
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
- This branch also has an active bumblezone_tower.json (not .disabled), so its two the_bumblezone entries were made optional too. No *.disabled files on this branch.
- A first base run with the optional mods still on the runtime (build.gradle as committed) gave 3 'Couldn't load tag' lines, for the rats and twilightforest entries (those two mods aren't in that dev set). The reported BEFORE numbers come from the no-optional-mods run.
- Maven: maven.moddinglegacy.com (a repository in this branch's build.gradle) is blocked by this environment's network policy (HTTP 403 via proxy). The dev runs and the final build still succeeded because everything needed came from other repositories. repo.maven.apache.org returned a one-time HTTP 429 (rate limit) on the first setup run; a retry worked.
- Temporary helpers (run/ dir, eula.txt, server.properties, RCON client, compileOnly swap) were removed or reverted; the final clean build ran on a clean tree.
