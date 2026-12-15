# Waystone swap hook prototype: results (1.20.1 Forge)

Prototype for discussion only. Not a release.

- Branch: `proto/waystone-swap-1.20.1-forge`
- Commit: `e0d54342214bbd1a738f4d29ccf10e004e2e34cb` (parent `a9bded295dd23a88c84ed050e4d4ec7f7cdd5ee7`, 1.20.1-forge)
- Jar: `totw_modded-forge-1.20.1-1.0.8-proto1.jar` (name exactly as Gradle produced it, not renamed)
- Datapack: `no-waystones-1.20.1.zip` (pack.mcmeta at the zip root)

## Summary

| Check | Result |
|---|---|
| A. Build (Java 17, `./gradlew clean build`) | Pass. `1.0.8-proto1` accepted by Gradle and Forge, no fallback needed |
| B. Default boot, place regular/desert/ice/jungle, locate | Pass. 0 ERROR/WARN lines mention totw_modded, processor_list, template_pool or tower_waystones |
| C. Swap mechanics (chest stand-in via tag override) | Pass. Tower chest becomes air, everything else in the 97x97x110 box unchanged |
| C. Real no-waystones pack alone boots clean | Pass |
| D. Real Waystones block | Pass, using Waystones 14.0.0 + Balm 7.0.4 already in the dev runtime (see D) |

## Item 3: template pool count

Before the edit: 38 occurrences of `"processors": "minecraft:empty"` in 38 files (one per file), 38 pool files in total. No pool element used any other processor. After the edit: 38 x `"processors": "totw_modded:waystone_swap"`.

Files (under `src/main/resources/data/totw_modded/worldgen/template_pool/`):

- aether/aether_skyroot_1.json
- aether/aether_skyroot_2.json
- badlands/bottom.json
- badlands/top.json
- derelict/bottom.json
- derelict/top.json
- derelict_grass/bottom.json
- derelict_grass/top.json
- desert/bottom.json
- desert/top.json
- end/bottom.json
- end/top.json
- everbright/bottom.json
- everbright/top.json
- everdawn/bottom.json
- everdawn/top.json
- glacio/bottom.json
- ice/bottom.json
- ice/top.json
- jungle/bottom.json
- jungle/top.json
- mars/bottom.json
- mercury/bottom.json
- moon/bottom.json
- nether/bottom.json
- ocean/bottom.json
- ocean/top.json
- ocean_warm/bottom.json
- ocean_warm/top.json
- ratlantis/bottom.json
- ratlantis/top.json
- regular/bottom.json
- regular/top.json
- tw_canopy/bottom.json
- tw_canopy/top.json
- tw_mangrove/bottom.json
- tw_mangrove/top.json
- venus/bottom.json

## A. Build

```
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 sh ./gradlew clean build
> Task :jar
> Task :reobfJar
> Task :build
BUILD SUCCESSFUL in 8m 16s
build/libs/totw_modded-forge-1.20.1-1.0.8-proto1.jar
```

Jar `META-INF/mods.toml`: `version="1.0.8-proto1"`. Jar contains `data/totw_modded/tags/blocks/tower_waystones.json` and `data/totw_modded/worldgen/processor_list/waystone_swap.json`; it does not contain `optional-datapacks/`.

Note: `gradlew` is not executable in git (mode 100644), so it was run with `sh ./gradlew`. Not changed in the repo.

```
8836b16a49f038bff5077a93b220cc4f26615933f892bcceef33537c2a2cb411  totw_modded-forge-1.20.1-1.0.8-proto1.jar
08c98c6153d76c083fe36a0a95f5928ada38d3bd26eca3cf0cf792d44005cbbf  no-waystones-1.20.1.zip
```

## Dev server setup (not committed)

`./gradlew runServer --args=--nogui` (Gradle does not pass stdin to the server, so commands were sent over RCON on localhost). `run/eula.txt` eula=true, `online-mode=false`, `level-seed=12345`. Three fresh worlds from the same seed so terrain is identical:

- `world_base`: no extra datapacks (default behaviour)
- `world`: `run/world/datapacks/tmp_chest_tag/` (temporary tag override `{"replace": true, "values":["minecraft:chest"]}`) + a copy of `optional-datapacks/no-waystones/`
- `world_nows`: only `no-waystones-1.20.1.zip` in `run/world_nows/datapacks/`

In each world the regular tower was placed at the same spot (`forceload add 112 112 224 224`, `place structure totw_modded:regular 160 100 160`). Then the box x 120..216, z 120..216, y 40..149 was scanned layer by layer with `clone ... masked` (count of non-air blocks per layer) and `clone ... filtered minecraft:chest` / `filtered waystones:waystone` (counts per layer, copied to y=310 and cleared again), and exact positions found with `execute if block`.

## B. Default boot (world_base)

Log check (ERROR/WARN lines mentioning totw_modded, processor_list, template_pool, tower_waystones):

```
matching lines: 0
[09:10:03] [Server thread/INFO] [minecraft/DedicatedServer]: Done (6.233s)! For help, type "help"
[09:10:07] [Server thread/INFO] [minecraft/LocateCommand]: Locating element totw_modded:regular took 4 ms
```

All ERROR/WARN lines in that boot, for reference (none related to this mod):

```
      6 [Forge Version Check/WARN] [ne.mi.fm.VersionChecker/]: Failed to process update information
      3 [Thread-2/ERROR] [ne.bl.mo.ba.fo.co.ForgeBalmConfig/]: Invalid config value for exampleCategory.exampleFloat, expected float but got class java.lang.Double
      2 [main/WARN] [minecraft/VanillaPackResourcesBuilder]: Assets URL 'union:/root/.gradle/caches/forge_gradle/minecraft_user_repo/net/minecraftforge/forge/1.20.1-47.1.0_mapped_parchment_2023.06.26-1.20.1/f
      2 [Thread-2/WARN] [ne.mi.fm.co.ConfigFileTypeHandler/CONFIG]: Configuration file /home/user/TowersOfTheWildModded/run/config/balm-common.toml is not correct. Correcting
      1 [main/WARN] [ne.mi.fm.lo.mo.ModFileParser/LOADING]: Mod file /root/.gradle/caches/modules-2/files-2.1/net.minecraftforge/mclanguage/1.20.1-47.1.0/ff1b8eeb1bd00dfb130263b8952b931f5369252e/mclanguage-1.
      1 [main/WARN] [ne.mi.fm.lo.mo.ModFileParser/LOADING]: Mod file /root/.gradle/caches/modules-2/files-2.1/net.minecraftforge/lowcodelanguage/1.20.1-47.1.0/f1f11b7217b8320f1b3eb81c746b7b8a70a9ba06/lowcodel
      1 [main/WARN] [ne.mi.fm.lo.mo.ModFileParser/LOADING]: Mod file /root/.gradle/caches/modules-2/files-2.1/net.minecraftforge/javafmllanguage/1.20.1-47.1.0/a2cd58d15791eaac9983e30be0995e66bd48633e/javafmll
      1 [main/WARN] [ne.mi.fm.lo.mo.ModFileParser/LOADING]: Mod file /root/.gradle/caches/modules-2/files-2.1/net.minecraftforge/fmlcore/1.20.1-47.1.0/69ca36ae5b8d45c377a5485dc38a7343e5ebf33c/fmlcore-1.20.1-4
      1 [main/WARN] [ne.mi.co.ForgeConfigSpec/CORE]: Incorrect key exampleEnumList was corrected from [Hello, World] to its default, [Hello, World]. 
      1 [main/WARN] [ne.mi.co.ForgeConfigSpec/CORE]: Configuration file /home/user/TowersOfTheWildModded/run/config/balm-common.toml is not correct. Correcting
      1 [main/WARN] [mixin/]: Reference map 'nitrogen_internals.refmap.json' for nitrogen_internals.mixins.json could not be read. If this is a development environment you can ignore this message
      1 [main/ERROR] [ne.bl.mo.ba.fo.co.ForgeBalmConfig/]: Invalid config value for exampleCategory.exampleFloat, expected float but got class java.lang.Double
      1 [Yggdrasil Key Fetcher/ERROR] [mojang/YggdrasilServicesKeyInfo]: Failed to request yggdrasil public key
      1 [Server thread/WARN] [minecraft/MinecraftServer]: Can't keep up! Is the server overloaded? Running 2074ms or 41 ticks behind
      1 [Server thread/WARN] [minecraft/DedicatedServer]: While this makes the game possible to play without internet access, it also opens up the ability for hackers to connect with any username they choose.
      1 [Server thread/WARN] [minecraft/DedicatedServer]: To change this, set "online-mode" to "true" in the server.properties file.
      1 [Server thread/WARN] [minecraft/DedicatedServer]: The server will make no attempt to authenticate usernames. Beware.
      1 [Server thread/WARN] [minecraft/DedicatedServer]: **** SERVER IS RUNNING IN OFFLINE/INSECURE MODE!
```

Commands and outputs:

```
> datapack list
  There are 28 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:crashutilities], [mod:botarium], [mod:aether], [mod:jei], [mod:suggestionproviderfix], [mod:resourcefulconfig], [mod:hangglider], [mod:flywheel], [mod:curios], [mod:create], [mod:waystones], [mod:citadel], [mod:rats], [mod:mixinextras], [mod:resourcefullib], [mod:worldedit], [mod:cumulus_menus], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:crafttweaker], [mod:paraglider], [mod:forge], [mod:twilightforest], [mod:ad_astra], [builtin/aether_accessories (built-in)]
There are 3 data pack(s) available: [builtin/aether_ruined_portal (built-in)], [builtin/aether_temporary_freezing (built-in)], [ratlantis (feature)]

> locate structure totw_modded:regular
  The nearest totw_modded:regular is at [256, ~, -672] (659 blocks away)

> place structure totw_modded:regular ~ ~ ~
  Generated structure "totw_modded:regular" at 96, 144, -32

> place structure totw_modded:desert ~ ~ ~
  Generated structure "totw_modded:desert" at 96, 144, -32

> place structure totw_modded:ice ~ ~ ~
  Generated structure "totw_modded:ice" at 96, 144, -32

> place structure totw_modded:jungle ~ ~ ~
  Generated structure "totw_modded:jungle" at 96, 144, -32

> forceload add 112 112 224 224
  No chunks were marked for force loading

> place structure totw_modded:regular 160 100 160
  Generated structure "totw_modded:regular" at 160, 100, 160

non-air per layer y=40..149 in box x 120..216 z 120..216:
{"40": 9409, "41": 9409, "42": 9409, "43": 9409, "44": 9409, "45": 9409, "46": 9409, "47": 9409, "48": 9409, "49": 9409, "50": 9409, "51": 9409, "52": 9409, "53": 9409, "54": 9409, "55": 9409, "56": 9409, "57": 9409, "58": 9409, "59": 9409, "60": 9409, "61": 9409, "62": 9409, "63": 119, "64": 103, "65": 58, "66": 40, "67": 19, "68": 13, "69": 11, "70": 13, "71": 11, "72": 11, "73": 13, "74": 13, "75": 11, "76": 13, "77": 11, "78": 11, "79": 13, "80": 13, "81": 11, "82": 13, "83": 11, "84": 11, "85": 13, "86": 13, "87": 11, "88": 13, "89": 11, "90": 11, "91": 13, "92": 13, "93": 11, "94": 13, "95": 11, "96": 11, "97": 13, "98": 13, "99": 11, "100": 13, "101": 11, "102": 10, "103": 11, "104": 12, "105": 13, "106": 13, "107": 17, "108": 17, "109": 17, "110": 45, "111": 97, "112": 36, "113": 5, "114": 5, "115": 25, "116": 9, "117": 1, "118": 1, "119": 1, "120": 0, "121": 0, "122": 0, "123": 0, "124": 0, "125": 0, "126": 0, "127": 0, "128": 0, "129": 0, "130": 0, "131": 0, "132": 0, "133": 0, "134": 0, "135": 0, "136": 0, "137": 0, "138": 0, "139": 0, "140": 0, "141": 0, "142": 0, "143": 0, "144": 0, "145": 0, "146": 0, "147": 0, "148": 0, "149": 0}
chest count per layer (nonzero only): {"47": 1, "112": 1}
waystone positions: [(158, 112, 158), (158, 113, 158)]
waystones:waystone count per layer (nonzero only): {"112": 1, "113": 1}
chest positions: [(181, 47, 168), (154, 112, 158), (158, 112, 158), (158, 113, 158)]
> execute if block 181 47 168 waystones:waystone
  Test failed

> execute if block 181 47 168 minecraft:chest
  Test passed

> execute if block 181 47 168 minecraft:air
  Test failed

> data get block 181 47 168
  181, 47, 168 has the following block data: {LootTable: "minecraft:chests/shipwreck_supply", x: 181, y: 47, z: 168, id: "minecraft:chest", LootTableSeed: -6172384128614692663L}

> execute if block 154 112 158 waystones:waystone
  Test failed

> execute if block 154 112 158 minecraft:chest
  Test passed

> execute if block 154 112 158 minecraft:air
  Test failed

> data get block 154 112 158
  154, 112, 158 has the following block data: {LootTable: "totw_modded:tower_chest", x: 154, y: 112, z: 158, id: "minecraft:chest", LootTableSeed: -1907719451298486406L}

> execute if block 158 112 158 waystones:waystone
  Test passed

> execute if block 158 112 158 minecraft:chest
  Test failed

> execute if block 158 112 158 minecraft:air
  Test failed

> data get block 158 112 158
  158, 112, 158 has the following block data: {x: 158, y: 112, z: 158, id: "waystones:waystone", UUID: [I; -140474989, 1414349173, -1277191050, 465350463]}

> execute if block 158 113 158 waystones:waystone
  Test passed

> execute if block 158 113 158 minecraft:chest
  Test failed

> execute if block 158 113 158 minecraft:air
  Test failed

> data get block 158 113 158
  158, 113, 158 has the following block data: {x: 158, y: 113, z: 158, id: "waystones:waystone", UUID: [I; 845098576, 1879524642, -1816311702, -2105376226]}

> stop
  Stopping the server
```

Note: the first `place structure` calls ran from the console position (world spawn), so `~ ~ ~` is 96, 144, -32. A chest at 181, 47, 168 is a natural shipwreck chest (loot table `chests/shipwreck_supply`), not part of the tower; it is a useful control because only tower pieces use the new processor list.

Default tower top: tower chest at **154, 112, 158** (`totw_modded:tower_chest`), waystone at **158, 112, 158** and **158, 113, 158** (`waystones:waystone`, both halves).

## C. Swap with the chest stand-in (world, tmp_chest_tag + no-waystones)

Log check:

```
matching lines: 0
[09:11:31] [Server thread/INFO] [minecraft/DedicatedServer]: Done (26.563s)! For help, type "help"
```

```
> datapack list
  There are 30 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:crashutilities], [mod:botarium], [mod:aether], [mod:jei], [mod:suggestionproviderfix], [mod:resourcefulconfig], [mod:hangglider], [mod:flywheel], [mod:curios], [mod:create], [mod:waystones], [mod:citadel], [mod:rats], [mod:mixinextras], [mod:resourcefullib], [mod:worldedit], [mod:cumulus_menus], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:crafttweaker], [mod:paraglider], [mod:forge], [mod:twilightforest], [mod:ad_astra], [builtin/aether_accessories (built-in)], [file/no-waystones (world)], [file/tmp_chest_tag (world)]
There are 3 data pack(s) available: [builtin/aether_ruined_portal (built-in)], [builtin/aether_temporary_freezing (built-in)], [ratlantis (feature)]

> forceload add 112 112 224 224
  Marked [7, 7] chunks in minecraft:overworld from [7, 7] to [14, 14] to be force loaded

> place structure totw_modded:regular 160 100 160
  Generated structure "totw_modded:regular" at 160, 100, 160

non-air per layer y=40..149 in box x 120..216 z 120..216:
{"40": 9409, "41": 9409, "42": 9409, "43": 9409, "44": 9409, "45": 9409, "46": 9409, "47": 9409, "48": 9409, "49": 9409, "50": 9409, "51": 9409, "52": 9409, "53": 9409, "54": 9409, "55": 9409, "56": 9409, "57": 9409, "58": 9409, "59": 9409, "60": 9409, "61": 9409, "62": 9409, "63": 119, "64": 103, "65": 58, "66": 40, "67": 19, "68": 13, "69": 11, "70": 13, "71": 11, "72": 11, "73": 13, "74": 13, "75": 11, "76": 13, "77": 11, "78": 11, "79": 13, "80": 13, "81": 11, "82": 13, "83": 11, "84": 11, "85": 13, "86": 13, "87": 11, "88": 13, "89": 11, "90": 11, "91": 13, "92": 13, "93": 11, "94": 13, "95": 11, "96": 11, "97": 13, "98": 13, "99": 11, "100": 13, "101": 11, "102": 10, "103": 11, "104": 12, "105": 13, "106": 13, "107": 17, "108": 17, "109": 17, "110": 45, "111": 97, "112": 35, "113": 5, "114": 5, "115": 25, "116": 9, "117": 1, "118": 1, "119": 1, "120": 0, "121": 0, "122": 0, "123": 0, "124": 0, "125": 0, "126": 0, "127": 0, "128": 0, "129": 0, "130": 0, "131": 0, "132": 0, "133": 0, "134": 0, "135": 0, "136": 0, "137": 0, "138": 0, "139": 0, "140": 0, "141": 0, "142": 0, "143": 0, "144": 0, "145": 0, "146": 0, "147": 0, "148": 0, "149": 0}
chest count per layer (nonzero only): {"47": 1}
waystone positions: [(158, 112, 158), (158, 113, 158)]
waystones:waystone count per layer (nonzero only): {"112": 1, "113": 1}
chest positions: [(181, 47, 168), (158, 112, 158), (158, 113, 158)]
> execute if block 181 47 168 waystones:waystone
  Test failed

> execute if block 181 47 168 minecraft:chest
  Test passed

> execute if block 181 47 168 minecraft:air
  Test failed

> data get block 181 47 168
  181, 47, 168 has the following block data: {LootTable: "minecraft:chests/shipwreck_supply", x: 181, y: 47, z: 168, id: "minecraft:chest", LootTableSeed: -6172384128614692663L}

> execute if block 158 112 158 waystones:waystone
  Test passed

> execute if block 158 112 158 minecraft:chest
  Test failed

> execute if block 158 112 158 minecraft:air
  Test failed

> data get block 158 112 158
  158, 112, 158 has the following block data: {x: 158, y: 112, z: 158, id: "waystones:waystone", UUID: [I; 845098576, 1879524642, -1816311702, -2105376226]}

> execute if block 158 113 158 waystones:waystone
  Test passed

> execute if block 158 113 158 minecraft:chest
  Test failed

> execute if block 158 113 158 minecraft:air
  Test failed

> data get block 158 113 158
  158, 113, 158 has the following block data: {x: 158, y: 113, z: 158, id: "waystones:waystone", UUID: [I; 845098576, 1879524642, -1816311702, -2105376226]}

> execute if block 154 112 158 waystones:waystone
  Test failed

> execute if block 154 112 158 minecraft:chest
  Test failed

> execute if block 154 112 158 minecraft:air
  Test passed

> data get block 154 112 158
  The target block is not a block entity

> stop
  Stopping the server
```

Result: the tower chest at 154, 112, 158 is now **air**. The waystone stays, because the temporary tag only lists `minecraft:chest`. The shipwreck chest (not a tower piece) is unchanged.

Non-air block count per layer compared with world_base (only layers that differ): `{"112": {"default": 36, "this run": 35}}`. Exactly one block fewer, on the chest layer. All other 109 layers match.

Same placement without the temporary datapack (world_base above): chest present at 154, 112, 158.

## C. Real no-waystones pack alone + D. real Waystones block (world_nows)

Waystones was not downloaded from Modrinth: the repo's own build.gradle already pulls `curse.maven:waystones-245755:4584510` (Waystones **14.0.0**) and `curse.maven:balm-531761:4597440` (Balm **7.0.4**) into the dev runtime, so `run/mods` was not used and nothing from Waystones was copied anywhere. Not tested: 14.1.21.

Log check:

```
matching lines: 0
[09:13:05] [Server thread/INFO] [minecraft/DedicatedServer]: Done (26.675s)! For help, type "help"
```

```
> datapack list
  There are 29 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:crashutilities], [mod:botarium], [mod:aether], [mod:jei], [mod:suggestionproviderfix], [mod:resourcefulconfig], [mod:hangglider], [mod:flywheel], [mod:curios], [mod:create], [mod:waystones], [mod:citadel], [mod:rats], [mod:mixinextras], [mod:resourcefullib], [mod:worldedit], [mod:cumulus_menus], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:crafttweaker], [mod:paraglider], [mod:forge], [mod:twilightforest], [mod:ad_astra], [builtin/aether_accessories (built-in)], [file/no-waystones-1.20.1.zip (world)]
There are 3 data pack(s) available: [builtin/aether_ruined_portal (built-in)], [builtin/aether_temporary_freezing (built-in)], [ratlantis (feature)]

> forceload add 112 112 224 224
  Marked [7, 7] chunks in minecraft:overworld from [7, 7] to [14, 14] to be force loaded

> place structure totw_modded:regular 160 100 160
  Generated structure "totw_modded:regular" at 160, 100, 160

non-air per layer y=40..149 in box x 120..216 z 120..216:
{"40": 9409, "41": 9409, "42": 9409, "43": 9409, "44": 9409, "45": 9409, "46": 9409, "47": 9409, "48": 9409, "49": 9409, "50": 9409, "51": 9409, "52": 9409, "53": 9409, "54": 9409, "55": 9409, "56": 9409, "57": 9409, "58": 9409, "59": 9409, "60": 9409, "61": 9409, "62": 9409, "63": 119, "64": 103, "65": 58, "66": 40, "67": 19, "68": 13, "69": 11, "70": 13, "71": 11, "72": 11, "73": 13, "74": 13, "75": 11, "76": 13, "77": 11, "78": 11, "79": 13, "80": 13, "81": 11, "82": 13, "83": 11, "84": 11, "85": 13, "86": 13, "87": 11, "88": 13, "89": 11, "90": 11, "91": 13, "92": 13, "93": 11, "94": 13, "95": 11, "96": 11, "97": 13, "98": 13, "99": 11, "100": 13, "101": 11, "102": 10, "103": 11, "104": 12, "105": 13, "106": 13, "107": 17, "108": 17, "109": 17, "110": 45, "111": 97, "112": 35, "113": 4, "114": 5, "115": 25, "116": 9, "117": 1, "118": 1, "119": 1, "120": 0, "121": 0, "122": 0, "123": 0, "124": 0, "125": 0, "126": 0, "127": 0, "128": 0, "129": 0, "130": 0, "131": 0, "132": 0, "133": 0, "134": 0, "135": 0, "136": 0, "137": 0, "138": 0, "139": 0, "140": 0, "141": 0, "142": 0, "143": 0, "144": 0, "145": 0, "146": 0, "147": 0, "148": 0, "149": 0}
chest count per layer (nonzero only): {"47": 1, "112": 1}
waystone positions: []
waystones:waystone count per layer (nonzero only): {}
chest positions: [(181, 47, 168), (154, 112, 158)]
> execute if block 181 47 168 waystones:waystone
  Test failed

> execute if block 181 47 168 minecraft:chest
  Test passed

> execute if block 181 47 168 minecraft:air
  Test failed

> data get block 181 47 168
  181, 47, 168 has the following block data: {LootTable: "minecraft:chests/shipwreck_supply", x: 181, y: 47, z: 168, id: "minecraft:chest", LootTableSeed: -6172384128614692663L}

> execute if block 154 112 158 waystones:waystone
  Test failed

> execute if block 154 112 158 minecraft:chest
  Test passed

> execute if block 154 112 158 minecraft:air
  Test failed

> data get block 154 112 158
  154, 112, 158 has the following block data: {LootTable: "totw_modded:tower_chest", x: 154, y: 112, z: 158, id: "minecraft:chest", LootTableSeed: 3596782022141838764L}

> execute if block 158 112 158 waystones:waystone
  Test failed

> execute if block 158 112 158 minecraft:chest
  Test failed

> execute if block 158 112 158 minecraft:air
  Test passed

> data get block 158 112 158
  The target block is not a block entity

> execute if block 158 113 158 waystones:waystone
  Test failed

> execute if block 158 113 158 minecraft:chest
  Test failed

> execute if block 158 113 158 minecraft:air
  Test passed

> data get block 158 113 158
  The target block is not a block entity

> stop
  Stopping the server
```

Result: with the real pack (zip), the waystone spot 158, 112..113, 158 is **air** (both halves), no `waystones:waystone` left anywhere in the box, and the tower chest is still there.

Non-air block count per layer compared with world_base (only layers that differ): `{"112": {"default": 36, "this run": 35}, "113": {"default": 5, "this run": 4}}`. Exactly the two waystone blocks removed; all other layers match.

Without the pack (world_base): `waystones:waystone` at 158, 112, 158 and 158, 113, 158.

Not tested (needs a client): waystone naming after right-click activation.

## Error lines

No ERROR or WARN line in any of the three boots mentions totw_modded, processor_list, template_pool, tower_waystones or the datapacks. Unrelated noise seen in every boot: Forge update check and Yggdrasil key fetch fail (sandbox blocks those hosts; update checks from other dev mods to gh.tamaized.com, updates.blamejared.com and blamejared.com were also blocked), Balm example config float warning, dev-env mixin refmap warning.
