# Results: TOML config for tower waystones, 1.19.4-fabric

- Branch: `feat/waystone-toml-1.19.4-fabric` (from `origin/1.19.4-fabric` at `e1ad28c67478295fca19d25e7eace43e6c61931a`; head had not moved)
- Commit: `2b7f45964616db2005de1e8abcec3a84fe7c3c00`
- mod_version: `1.0.6` -> `1.0.7`
- Jar: `totw_modded-fabric-1.19.4-1.0.7.jar` (exact name produced by Gradle in build/libs, unrenamed), 299017 bytes
- sha256: `6d49c55e6e6680bcf08f65490b9cd015d15eb59c3a63d0e8ed0c93e6013fdb64`
- Datapack zip: `no-waystones-1.19.4.zip` (pack_format 12, read from the server jar's version.json: `"data": 12`)
- Server: real Fabric dedicated server, Minecraft 1.19.4, Fabric Loader 0.15.7, Java 21.0.13 (OpenJDK)
- Mods in the test server: totw_modded-fabric-1.19.4-1.0.7.jar (this build), Fabric API 0.87.2+1.19.4 (newest for 1.19.4 on Modrinth), Waystones 13.1.0+fabric-1.19.4, Balm 6.0.2+fabric-1.19.4 (newest), Cloth Config 10.1.135+fabric (newest; Waystones and Balm 1.19.4 both declare cloth-config >= 9.0.0 in "depends"). Real Waystones, no stand-in.

## Summary

| Case | Config | Lower spot | Upper spot | Chest | Result |
|---|---|---|---|---|---|
| A | defaults (file created by the mod) | waystone | waystone | yes | pass, all 3 towers, created file identical to Forge sample |
| B | waystones=false, minecraft:air | air | air | yes | pass, only the 2 waystone blocks changed per tower |
| C | waystones=false, minecraft:lodestone | lodestone | air | yes | pass, only the 2 waystone blocks changed per tower |
| D | waystones=false, minecraft:not_a_real_block | air | air | yes | pass, booted, exactly 1 warning (grep -c = 1), no crash |
| E | Forge sample, waystones=false, lodestone + trailing # comment | lodestone | air | yes | pass, same as C; file left unchanged |
| F | defaults + no-waystones datapack in world/datapacks | air | air | yes | pass, datapack wins over config |
| G | waystones=false, minecraft:oak_door | oak_door half=lower | oak_door half=upper | yes | pass, facing copied (east/south/north) |

## What was done

- New class `net.celsiusqc.totw_modded.config.TotwConfig` (hand-written reader, no library) with `load()`, `keepWaystones()`, `replacementState()`, `clearCache()`. It reads `FabricLoader.getInstance().getConfigDir().resolve("totw_modded-common.toml")` once in `onInitialize`; when the file is missing it creates it with the exact Forge default text (UTF-8, `\n` line endings); on any I/O error it logs one warning and uses the defaults; it never rewrites a file that exists. It handles blank lines, full-line `#` comments, trailing `#` comments outside quotes, `key = value` with any spacing, `true`/`false`, double- or single-quoted strings; ignores `[section]` headers and unknown keys; a value that does not parse uses the default and logs one warning naming the key.
- New class `net.celsiusqc.totw_modded.worldgen.WaystoneConfigProcessor`, ported from the Forge 1.19.4 reference with the same logic, registered as `totw_modded:waystone_config` with `Registry.register(Registries.STRUCTURE_PROCESSOR, new Identifier("totw_modded", "waystone_config"), () -> CODEC)`.
- The new classes live under `net.celsiusqc.totw_modded.config` and `net.celsiusqc.totw_modded.worldgen`, next to the main class `net.celsiusqc.totw_modded.TowersOfTheWildModded`, whose `onInitialize` only gained `TotwConfig.load()`, `WaystoneConfigProcessor.register()` and the `SERVER_STARTING` listener. fabric.mod.json still declares `"minecraft": "~1.19.3"`; left unchanged as asked (it accepts 1.19.4).
- replacementBlock is resolved lazily from the vanilla block registry the first time the processor needs it; unknown/invalid id -> minecraft:air with the reference warning text. Fabric API `ServerLifecycleEvents.SERVER_STARTING` clears the cache and resolves once, so the warning shows once per server start.
- Datapack hook: processor list `data/totw_modded/worldgen/processor_list/waystone_swap.json`, block tag `data/totw_modded/tags/blocks/tower_waystones.json` (same 6 ids as the Forge 1.19.4 reference, all `required: false`), every template pool element switched to `totw_modded:waystone_swap`.
- `optional-datapacks/README.md` and `optional-datapacks/no-waystones/` copied from the Forge 1.19.4 reference (pack_format 12). The rule uses `output_state` `{"Name": ...}`, the 1.19.x block-state style. The reference file also has `block_entity_modifier`, a field from later versions that 1.19.x ignores; without `output_nbt` the 1.19.x rule already drops the waystone data (case F: `data get block` -> not a block entity).
- No new entries in build.gradle or fabric.mod.json "depends"; no classes from dev-only dependencies; nothing from the Waystones mod copied or compiled against (matched by block tag only).

## Changed files

```
 CREDITS.md                                         |  31 +++++
 LICENSE                                            |  22 +---
 gradle.properties                                  |   2 +-
 optional-datapacks/README.md                       |  30 +++++
 .../worldgen/processor_list/waystone_swap.json     |  24 ++++
 optional-datapacks/no-waystones/pack.mcmeta        |   6 +
 .../totw_modded/TowersOfTheWildModded.java         |  11 ++
 .../celsiusqc/totw_modded/config/TotwConfig.java   | 144 +++++++++++++++++++++
 .../worldgen/WaystoneConfigProcessor.java          | 108 ++++++++++++++++
 .../totw_modded/tags/blocks/tower_waystones.json   |  29 +++++
 .../worldgen/processor_list/waystone_swap.json     |   7 +
 .../template_pool/aether/aether_skyroot_1.json     |   2 +-
 .../template_pool/aether/aether_skyroot_2.json     |   2 +-
 .../worldgen/template_pool/badlands/bottom.json    |   2 +-
 .../worldgen/template_pool/badlands/top.json       |   2 +-
 .../worldgen/template_pool/derelict/bottom.json    |   2 +-
 .../worldgen/template_pool/derelict/top.json       |   2 +-
 .../template_pool/derelict_grass/bottom.json       |   2 +-
 .../worldgen/template_pool/derelict_grass/top.json |   2 +-
 .../worldgen/template_pool/desert/bottom.json      |   2 +-
 .../worldgen/template_pool/desert/top.json         |   2 +-
 .../worldgen/template_pool/end/bottom.json         |   2 +-
 .../worldgen/template_pool/end/top.json            |   2 +-
 .../worldgen/template_pool/everbright/bottom.json  |   2 +-
 .../worldgen/template_pool/everbright/top.json     |   2 +-
 .../worldgen/template_pool/everdawn/bottom.json    |   2 +-
 .../worldgen/template_pool/everdawn/top.json       |   2 +-
 .../worldgen/template_pool/glacio/bottom.json      |   2 +-
 .../worldgen/template_pool/ice/bottom.json         |   2 +-
 .../worldgen/template_pool/ice/top.json            |   2 +-
 .../worldgen/template_pool/jungle/bottom.json      |   2 +-
 .../worldgen/template_pool/jungle/top.json         |   2 +-
 .../worldgen/template_pool/mars/bottom.json        |   2 +-
 .../worldgen/template_pool/mercury/bottom.json     |   2 +-
 .../worldgen/template_pool/moon/bottom.json        |   2 +-
 .../worldgen/template_pool/nether/bottom.json      |   2 +-
 .../worldgen/template_pool/ocean/bottom.json       |   2 +-
 .../worldgen/template_pool/ocean/top.json          |   2 +-
 .../worldgen/template_pool/ocean_warm/bottom.json  |   2 +-
 .../worldgen/template_pool/ocean_warm/top.json     |   2 +-
 .../worldgen/template_pool/ratlantis/bottom.json   |   2 +-
 .../worldgen/template_pool/ratlantis/top.json      |   2 +-
 .../worldgen/template_pool/regular/bottom.json     |   2 +-
 .../worldgen/template_pool/regular/top.json        |   2 +-
 .../worldgen/template_pool/tw_canopy/bottom.json   |   2 +-
 .../worldgen/template_pool/tw_canopy/top.json      |   2 +-
 .../worldgen/template_pool/tw_mangrove/bottom.json |   2 +-
 .../worldgen/template_pool/tw_mangrove/top.json    |   2 +-
 .../worldgen/template_pool/venus/bottom.json       |   2 +-
 src/main/resources/fabric.mod.json                 |   2 +-
 50 files changed, 434 insertions(+), 58 deletions(-)
```

## Template pools

Elements with `"processors": "minecraft:empty"` before: 38 (38 files, one element each). After: 0. Elements with `"processors": "totw_modded:waystone_swap"` after: 38. No element used any other processor list, so nothing was left out. The jar contains the 38 pool files, all 38 elements use totw_modded:waystone_swap.

## API differences handled

- Same code as the Fabric 1.19.2 port (yarn names: `StructureProcessor.process(...)`, `StructureTemplate.StructureBlockInfo` with public fields `state`/`pos`, `BlockState.isIn/contains/with/get`, `Properties.DOUBLE_BLOCK_HALF`), except the registries moved in 1.19.3+:
- `net.minecraft.registry.Registries.STRUCTURE_PROCESSOR` and `Registries.BLOCK.getOrEmpty` (instead of `net.minecraft.util.registry.Registry.STRUCTURE_PROCESSOR` / `Registry.BLOCK`), `net.minecraft.registry.Registry.register`, `TagKey.of(RegistryKeys.BLOCK, ...)` with `net.minecraft.registry.tag.TagKey`.
- Config: no ForgeConfigSpec on Fabric, replaced by the hand-written reader. Server start hook: Fabric API `ServerLifecycleEvents.SERVER_STARTING` instead of Forge `ServerAboutToStartEvent`.

## License change

- Before: LICENSE = MIT License (Copyright (c) 2023 celsiusqc); fabric.mod.json `"license": "MIT"`; no CREDITS.md.
- After: LICENSE = exact text of `git show origin/26.4-fabric:LICENSE` (All Rights Reserved); fabric.mod.json `"license": "All Rights Reserved"`; CREDITS.md = `git show origin/26.4-fabric:CREDITS.md` (keeps the Towers of the Wild: Reworked MIT notice). No LICENSE.txt/LICENSE.md existed, nothing removed. build.gradle copies LICENSE into the jar as LICENSE_totw_modded.

## Build

```
$ JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 sh ./gradlew clean build --no-daemon   # Gradle 7.6, Fabric Loom 1.0.18, OpenJDK 17.0.21 (gradlew has no exec bit in git, so it is run with sh)
BUILD SUCCESSFUL in 21s
6 actionable tasks: 6 executed
(first try hit a transient HTTP 429 from repo.maven.apache.org; the retry succeeded. The jar below is the one rebuilt from the pushed commit; Loom 1.0 writes file timestamps, so a rebuild gives a different sha256)
$ ls -l build/libs
-rw-r--r-- 1 root root 299017 Dec 17 09:22 totw_modded-fabric-1.19.4-1.0.7.jar
$ sha256sum
6d49c55e6e6680bcf08f65490b9cd015d15eb59c3a63d0e8ed0c93e6013fdb64  totw_modded-fabric-1.19.4-1.0.7.jar
$ unzip -l (config/processor classes, processor list, tag, license)
      319  2026-12-17 09:22   LICENSE_totw_modded
      636  2026-12-17 09:22   data/totw_modded/tags/blocks/tower_waystones.json
        0  2026-12-17 09:22   data/totw_modded/worldgen/processor_list/
      110  2026-12-17 09:22   data/totw_modded/worldgen/processor_list/waystone_swap.json
     7060  2026-12-17 09:22   net/celsiusqc/totw_modded/config/TotwConfig.class
     6923  2026-12-17 09:22   net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class
$ unzip -l | grep -c 'template_pool/.*json'   -> 38 pool files, 38 elements using totw_modded:waystone_swap
$ unzip -Z1 | grep -ciE 'toml|nightconfig|electronwill|tomlj|jackson|cloth'   -> 0
$ unzip -Z1 | grep -c '^META-INF/jars/'   -> 0
$ unzip -p fabric.mod.json
{
	"schemaVersion": 1,
	"id": "totw_modded",
	"version": "fabric-1.19.4-1.0.7",
	"name": "Towers Of The Wild: Modded",
	"description": "Towers of the Wild for modern Minecraft, with datapack-driven tower generation across many biomes.",
	"authors": [
		"celsiusqc"
	],
	"contact": {
		"homepage": "https://fabricmc.net/",
		"sources": "https://github.com/FabricMC/fabric-example-mod"
	},
	"license": "All Rights Reserved",
	"icon": "assets/totw_modded/icon.png",
	"environment": "*",
	"entrypoints": {
		"main": [
          "net.celsiusqc.totw_modded.TowersOfTheWildModded"
		],
		"client": [
			"net.celsiusqc.totw_modded.TowersOfTheWildModdedClient"
		]
	},
	"mixins": [
		"totw_modded.mixins.json"
	],
	"depends": {
		"fabricloader": ">=0.14.12",
		"minecraft": "~1.19.3",
		"java": ">=17",
		"fabric-api": "*"
	},
	"suggests": {
		"another-mod": "*"
	}
}
$ unzip -p data/totw_modded/worldgen/processor_list/waystone_swap.json
{
    "processors": [
        {
            "processor_type": "totw_modded:waystone_config"
        }
    ]
}
```

## Server test setup

- meta.fabricmc.net (and meta2/meta3.fabricmc.net) is blocked in this environment, so the fabric-installer `server -downloadMinecraft` could not run. The same server was assembled by hand from allowed official hosts: the vanilla server.jar from Mojang (piston-data.mojang.com), and fabric-loader 0.15.7, intermediary 1.19.4, sponge-mixin 0.12.5+mixin.0.8.5 and asm 9.6 (the libraries listed in fabric-loader-0.15.7.json) from maven.fabricmc.net. Started with `java -cp "libraries/*" -Dfabric.gameJarPath=server.jar net.fabricmc.loader.impl.launch.knot.KnotServer nogui`, the same entry point the installer launcher uses. This is a real dedicated server with the built release jar in mods/, not the Gradle dev classpath.
- Mods downloaded from the Modrinth API/CDN into the test folder only (sha1 checked), never committed.
- server.properties: eula=true, online-mode=false, level-seed=12345, a new level-name per case (fresh world each time), RCON on 127.0.0.1 to send commands. Stopped with the stop command every time (EXIT 0 in every case).
- config/totw_modded-common.toml was removed before A and F (so the mod creates it) and replaced by the case file for B, C, D, E, G.
- Every case log has one WARN that mentions totw_modded: Fabric Loader saying the version string "fabric-1.19.4-1.0.7" is not SemVer. That format comes from the existing build.gradle (`version = "fabric-1.19.4-$modVersion"`), was there before this change and is harmless; it is not from the config, the processor or replacementBlock.
- Build JDK: OpenJDK 17.0.21 (installed with apt; Gradle 7.6 on this branch cannot run on Java 21). Server ran on Java 21 (1.19.4 needs 17+).

## Finding the spots (case A world, default config, scanned with RCON)

Scanned 21x21 columns, y 60-199, around each placed tower with `execute if block X Y Z #totw_modded:tower_waystones` and `execute if block X Y Z minecraft:chest` (370440 checks):

```
regular minecraft:chest 154 112 158
regular #totw_modded:tower_waystones 158 112 158
regular #totw_modded:tower_waystones 158 113 158
desert #totw_modded:tower_waystones 476 138 164
desert minecraft:chest 476 138 168
desert #totw_modded:tower_waystones 476 139 164
jungle #totw_modded:tower_waystones 797 114 163
jungle minecraft:chest 797 114 167
jungle #totw_modded:tower_waystones 797 115 163
370440 checks in 37s
```

## Commands sent in every case (over RCON)

```
forceload add 96 96 223 223
forceload add 416 96 543 223
forceload add 736 96 863 223
place structure totw_modded:regular 160 100 160
place structure totw_modded:desert 480 100 160
place structure totw_modded:jungle 800 100 160
execute if block 158 112 158 waystones:waystone[half=lower]
execute if block 158 113 158 waystones:waystone[half=upper]
execute if block 158 112 158 #totw_modded:tower_waystones
execute if block 158 113 158 #totw_modded:tower_waystones
execute if block 158 112 158 waystones:waystone[facing=north]
execute if block 158 112 158 waystones:waystone[facing=south]
execute if block 158 112 158 waystones:waystone[facing=east]
execute if block 158 112 158 waystones:waystone[facing=west]
execute if block 158 112 158 minecraft:air
execute if block 158 113 158 minecraft:air
execute if block 158 112 158 minecraft:lodestone
execute if block 158 113 158 minecraft:lodestone
execute if block 158 112 158 minecraft:oak_door[half=lower,facing=north]
execute if block 158 112 158 minecraft:oak_door[half=lower,facing=south]
execute if block 158 112 158 minecraft:oak_door[half=lower,facing=east]
execute if block 158 112 158 minecraft:oak_door[half=lower,facing=west]
execute if block 158 113 158 minecraft:oak_door[half=upper,facing=north]
execute if block 158 113 158 minecraft:oak_door[half=upper,facing=south]
execute if block 158 113 158 minecraft:oak_door[half=upper,facing=east]
execute if block 158 113 158 minecraft:oak_door[half=upper,facing=west]
execute if block 154 112 158 minecraft:chest
data get block 158 112 158
execute if block 476 138 164 waystones:sandy_waystone[half=lower]
execute if block 476 139 164 waystones:sandy_waystone[half=upper]
execute if block 476 138 164 #totw_modded:tower_waystones
execute if block 476 139 164 #totw_modded:tower_waystones
execute if block 476 138 164 waystones:sandy_waystone[facing=north]
execute if block 476 138 164 waystones:sandy_waystone[facing=south]
execute if block 476 138 164 waystones:sandy_waystone[facing=east]
execute if block 476 138 164 waystones:sandy_waystone[facing=west]
execute if block 476 138 164 minecraft:air
execute if block 476 139 164 minecraft:air
execute if block 476 138 164 minecraft:lodestone
execute if block 476 139 164 minecraft:lodestone
execute if block 476 138 164 minecraft:oak_door[half=lower,facing=north]
execute if block 476 138 164 minecraft:oak_door[half=lower,facing=south]
execute if block 476 138 164 minecraft:oak_door[half=lower,facing=east]
execute if block 476 138 164 minecraft:oak_door[half=lower,facing=west]
execute if block 476 139 164 minecraft:oak_door[half=upper,facing=north]
execute if block 476 139 164 minecraft:oak_door[half=upper,facing=south]
execute if block 476 139 164 minecraft:oak_door[half=upper,facing=east]
execute if block 476 139 164 minecraft:oak_door[half=upper,facing=west]
execute if block 476 138 168 minecraft:chest
data get block 476 138 164
execute if block 797 114 163 waystones:mossy_waystone[half=lower]
execute if block 797 115 163 waystones:mossy_waystone[half=upper]
execute if block 797 114 163 #totw_modded:tower_waystones
execute if block 797 115 163 #totw_modded:tower_waystones
execute if block 797 114 163 waystones:mossy_waystone[facing=north]
execute if block 797 114 163 waystones:mossy_waystone[facing=south]
execute if block 797 114 163 waystones:mossy_waystone[facing=east]
execute if block 797 114 163 waystones:mossy_waystone[facing=west]
execute if block 797 114 163 minecraft:air
execute if block 797 115 163 minecraft:air
execute if block 797 114 163 minecraft:lodestone
execute if block 797 115 163 minecraft:lodestone
execute if block 797 114 163 minecraft:oak_door[half=lower,facing=north]
execute if block 797 114 163 minecraft:oak_door[half=lower,facing=south]
execute if block 797 114 163 minecraft:oak_door[half=lower,facing=east]
execute if block 797 114 163 minecraft:oak_door[half=lower,facing=west]
execute if block 797 115 163 minecraft:oak_door[half=upper,facing=north]
execute if block 797 115 163 minecraft:oak_door[half=upper,facing=south]
execute if block 797 115 163 minecraft:oak_door[half=upper,facing=east]
execute if block 797 115 163 minecraft:oak_door[half=upper,facing=west]
execute if block 797 114 167 minecraft:chest
data get block 797 114 163
datapack list
save-all flush
```

## Case A: defaults, no config file at start

Created `config/totw_modded-common.toml` (in full):

```toml
#Should towers keep their waystone at the top?
#true  = towers keep their waystone (default, same as before).
#false = the waystone is not placed. It is replaced by replacementBlock.
#Only affects towers generated after the change. Restart the game or server after editing.
waystones = true
#Block placed instead of the waystone when waystones = false.
#Use a block id such as "minecraft:air", "minecraft:lodestone" or a block from another mod
#(for example a bonfire or an obelisk).
#The waystone is two blocks tall:
#  - a normal one-block block goes in the lower spot and the upper spot becomes air;
#  - a two-block-tall block (doors, tall flowers, tall grass...) fills both spots,
#    facing the same way as the waystone did when it can.
#Waystone data is never copied to the new block.
#If the id is unknown or not a block, minecraft:air is used and one warning is logged.
replacementBlock = "minecraft:air"

```

```
$ diff reference-sample.toml created config/totw_modded-common.toml && echo IDENTICAL
IDENTICAL (sha256 4396af1cb0c095d52f0d60169f924e4d311c59a0d244fcd8eca5560dbf9338d1, same as the Forge sample)
```

```
=== case A: config before start ===
(no config file)
PID 4547
SERVER READY after 41s
> forceload add 96 96 223 223
  Marked 64 chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked 64 chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked 64 chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  Generated structure "totw_modded:regular" at 160, 100, 160
> place structure totw_modded:desert 480 100 160
  Generated structure "totw_modded:desert" at 480, 100, 160
> place structure totw_modded:jungle 800 100 160
  Generated structure "totw_modded:jungle" at 800, 100, 160
> execute if block 158 112 158 waystones:waystone[half=lower]
  Test passed
> execute if block 158 113 158 waystones:waystone[half=upper]
  Test passed
> execute if block 158 112 158 #totw_modded:tower_waystones
  Test passed
> execute if block 158 113 158 #totw_modded:tower_waystones
  Test passed
> execute if block 158 112 158 waystones:waystone[facing=north]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=south]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=east]
  Test passed
> execute if block 158 112 158 waystones:waystone[facing=west]
  Test failed
> execute if block 158 112 158 minecraft:air
  Test failed
> execute if block 158 113 158 minecraft:air
  Test failed
> execute if block 158 112 158 minecraft:lodestone
  Test failed
> execute if block 158 113 158 minecraft:lodestone
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 154 112 158 minecraft:chest
  Test passed
> data get block 158 112 158
  158, 112, 158 has the following block data: {x: 158, y: 112, z: 158, id: "waystones:waystone", UUID: [I; 845098576, 1879524642, -1816311702, -2105376226]}
> execute if block 476 138 164 waystones:sandy_waystone[half=lower]
  Test passed
> execute if block 476 139 164 waystones:sandy_waystone[half=upper]
  Test passed
> execute if block 476 138 164 #totw_modded:tower_waystones
  Test passed
> execute if block 476 139 164 #totw_modded:tower_waystones
  Test passed
> execute if block 476 138 164 waystones:sandy_waystone[facing=north]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=south]
  Test passed
> execute if block 476 138 164 waystones:sandy_waystone[facing=east]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=west]
  Test failed
> execute if block 476 138 164 minecraft:air
  Test failed
> execute if block 476 139 164 minecraft:air
  Test failed
> execute if block 476 138 164 minecraft:lodestone
  Test failed
> execute if block 476 139 164 minecraft:lodestone
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 476 138 168 minecraft:chest
  Test passed
> data get block 476 138 164
  476, 138, 164 has the following block data: {x: 476, y: 138, z: 164, id: "waystones:waystone", UUID: [I; 901889738, -1011988862, -1286834387, -1660525510]}
> execute if block 797 114 163 waystones:mossy_waystone[half=lower]
  Test passed
> execute if block 797 115 163 waystones:mossy_waystone[half=upper]
  Test passed
> execute if block 797 114 163 #totw_modded:tower_waystones
  Test passed
> execute if block 797 115 163 #totw_modded:tower_waystones
  Test passed
> execute if block 797 114 163 waystones:mossy_waystone[facing=north]
  Test passed
> execute if block 797 114 163 waystones:mossy_waystone[facing=south]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=east]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=west]
  Test failed
> execute if block 797 114 163 minecraft:air
  Test failed
> execute if block 797 115 163 minecraft:air
  Test failed
> execute if block 797 114 163 minecraft:lodestone
  Test failed
> execute if block 797 115 163 minecraft:lodestone
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 797 114 167 minecraft:chest
  Test passed
> data get block 797 114 163
  797, 114, 163 has the following block data: {x: 797, y: 114, z: 163, id: "waystones:waystone", UUID: [I; -1677069879, -594129357, -2000268685, 1682944403]}
> datapack list
  There are 2 data packs enabled: [vanilla (built-in)], [fabric (Fabric mod)]There are no more data packs available
> save-all flush
  Saving the game (this may take a moment!)Saved the game
regular minecraft:chest 154 112 158
regular #totw_modded:tower_waystones 158 112 158
regular #totw_modded:tower_waystones 158 113 158
desert #totw_modded:tower_waystones 476 138 164
desert minecraft:chest 476 138 168
desert #totw_modded:tower_waystones 476 139 164
jungle #totw_modded:tower_waystones 797 114 163
jungle minecraft:chest 797 114 167
jungle #totw_modded:tower_waystones 797 115 163
370440 checks in 37s
EXIT 0
```

WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:

```
[09:24:45] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-1.19.4-1.0.7 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
Total ERROR lines in the server log: 0

## Case B: waystones = false, replacementBlock = "minecraft:air"

```
=== case B: config before start ===
waystones = false
replacementBlock = "minecraft:air"
PID 4799
SERVER READY after 39s
> forceload add 96 96 223 223
  Marked 64 chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked 64 chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked 64 chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  Generated structure "totw_modded:regular" at 160, 100, 160
> place structure totw_modded:desert 480 100 160
  Generated structure "totw_modded:desert" at 480, 100, 160
> place structure totw_modded:jungle 800 100 160
  Generated structure "totw_modded:jungle" at 800, 100, 160
> execute if block 158 112 158 waystones:waystone[half=lower]
  Test failed
> execute if block 158 113 158 waystones:waystone[half=upper]
  Test failed
> execute if block 158 112 158 #totw_modded:tower_waystones
  Test failed
> execute if block 158 113 158 #totw_modded:tower_waystones
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=north]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=south]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=east]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=west]
  Test failed
> execute if block 158 112 158 minecraft:air
  Test passed
> execute if block 158 113 158 minecraft:air
  Test passed
> execute if block 158 112 158 minecraft:lodestone
  Test failed
> execute if block 158 113 158 minecraft:lodestone
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 154 112 158 minecraft:chest
  Test passed
> data get block 158 112 158
  The target block is not a block entity
> execute if block 476 138 164 waystones:sandy_waystone[half=lower]
  Test failed
> execute if block 476 139 164 waystones:sandy_waystone[half=upper]
  Test failed
> execute if block 476 138 164 #totw_modded:tower_waystones
  Test failed
> execute if block 476 139 164 #totw_modded:tower_waystones
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=north]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=south]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=east]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=west]
  Test failed
> execute if block 476 138 164 minecraft:air
  Test passed
> execute if block 476 139 164 minecraft:air
  Test passed
> execute if block 476 138 164 minecraft:lodestone
  Test failed
> execute if block 476 139 164 minecraft:lodestone
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 476 138 168 minecraft:chest
  Test passed
> data get block 476 138 164
  The target block is not a block entity
> execute if block 797 114 163 waystones:mossy_waystone[half=lower]
  Test failed
> execute if block 797 115 163 waystones:mossy_waystone[half=upper]
  Test failed
> execute if block 797 114 163 #totw_modded:tower_waystones
  Test failed
> execute if block 797 115 163 #totw_modded:tower_waystones
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=north]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=south]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=east]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=west]
  Test failed
> execute if block 797 114 163 minecraft:air
  Test passed
> execute if block 797 115 163 minecraft:air
  Test passed
> execute if block 797 114 163 minecraft:lodestone
  Test failed
> execute if block 797 115 163 minecraft:lodestone
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 797 114 167 minecraft:chest
  Test passed
> data get block 797 114 163
  The target block is not a block entity
> datapack list
  There are 2 data packs enabled: [vanilla (built-in)], [fabric (Fabric mod)]There are no more data packs available
> save-all flush
  Saving the game (this may take a moment!)Saved the game
EXIT 0
```

WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:

```
[09:26:41] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-1.19.4-1.0.7 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
Total ERROR lines in the server log: 0

Layer comparison with case A (non-air blocks per layer, 21x21 around each tower):

```
$ diff layers_A.txt layers_B.txt   # non-air blocks per layer, 21x21 around each tower, y 60-199
53,54c53,54
< regular y=112 nonair=36
< regular y=113 nonair=5
---
> regular y=112 nonair=35
> regular y=113 nonair=4
146c146
< desert y=65 nonair=434
---
> desert y=65 nonair=435
219,220c219,220
< desert y=138 nonair=39
< desert y=139 nonair=8
---
> desert y=138 nonair=38
> desert y=139 nonair=7
335,336c335,336
< jungle y=114 nonair=48
< jungle y=115 nonair=6
---
> jungle y=114 nonair=47
> jungle y=115 nonair=5
```

The waystone layers change by exactly one block each per spot pair (regular y 112/113, desert y 138/139, jungle y 114/115). The only other difference, desert y 65, is terrain noise: the control run A2 (defaults again) differs from A at desert y 65, 87, 88 and 92 the same way.

## Case C: waystones = false, replacementBlock = "minecraft:lodestone"

```
=== case C: config before start ===
waystones = false
replacementBlock = "minecraft:lodestone"
PID 4974
SERVER READY after 38s
> forceload add 96 96 223 223
  Marked 64 chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked 64 chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked 64 chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  Generated structure "totw_modded:regular" at 160, 100, 160
> place structure totw_modded:desert 480 100 160
  Generated structure "totw_modded:desert" at 480, 100, 160
> place structure totw_modded:jungle 800 100 160
  Generated structure "totw_modded:jungle" at 800, 100, 160
> execute if block 158 112 158 waystones:waystone[half=lower]
  Test failed
> execute if block 158 113 158 waystones:waystone[half=upper]
  Test failed
> execute if block 158 112 158 #totw_modded:tower_waystones
  Test failed
> execute if block 158 113 158 #totw_modded:tower_waystones
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=north]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=south]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=east]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=west]
  Test failed
> execute if block 158 112 158 minecraft:air
  Test failed
> execute if block 158 113 158 minecraft:air
  Test passed
> execute if block 158 112 158 minecraft:lodestone
  Test passed
> execute if block 158 113 158 minecraft:lodestone
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 154 112 158 minecraft:chest
  Test passed
> data get block 158 112 158
  The target block is not a block entity
> execute if block 476 138 164 waystones:sandy_waystone[half=lower]
  Test failed
> execute if block 476 139 164 waystones:sandy_waystone[half=upper]
  Test failed
> execute if block 476 138 164 #totw_modded:tower_waystones
  Test failed
> execute if block 476 139 164 #totw_modded:tower_waystones
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=north]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=south]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=east]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=west]
  Test failed
> execute if block 476 138 164 minecraft:air
  Test failed
> execute if block 476 139 164 minecraft:air
  Test passed
> execute if block 476 138 164 minecraft:lodestone
  Test passed
> execute if block 476 139 164 minecraft:lodestone
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 476 138 168 minecraft:chest
  Test passed
> data get block 476 138 164
  The target block is not a block entity
> execute if block 797 114 163 waystones:mossy_waystone[half=lower]
  Test failed
> execute if block 797 115 163 waystones:mossy_waystone[half=upper]
  Test failed
> execute if block 797 114 163 #totw_modded:tower_waystones
  Test failed
> execute if block 797 115 163 #totw_modded:tower_waystones
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=north]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=south]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=east]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=west]
  Test failed
> execute if block 797 114 163 minecraft:air
  Test failed
> execute if block 797 115 163 minecraft:air
  Test passed
> execute if block 797 114 163 minecraft:lodestone
  Test passed
> execute if block 797 115 163 minecraft:lodestone
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 797 114 167 minecraft:chest
  Test passed
> data get block 797 114 163
  The target block is not a block entity
> datapack list
  There are 2 data packs enabled: [vanilla (built-in)], [fabric (Fabric mod)]There are no more data packs available
> save-all flush
  Saving the game (this may take a moment!)Saved the game
EXIT 0
```

WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:

```
[09:28:01] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-1.19.4-1.0.7 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
Total ERROR lines in the server log: 0

Layer comparison with case A:

```
$ diff layers_A.txt layers_C.txt   # non-air blocks per layer, 21x21 around each tower, y 60-199
54c54
< regular y=113 nonair=5
---
> regular y=113 nonair=4
146c146
< desert y=65 nonair=434
---
> desert y=65 nonair=435
168,169c168,169
< desert y=87 nonair=387
< desert y=88 nonair=341
---
> desert y=87 nonair=390
> desert y=88 nonair=342
173c173
< desert y=92 nonair=245
---
> desert y=92 nonair=246
220c220
< desert y=139 nonair=8
---
> desert y=139 nonair=7
336c336
< jungle y=115 nonair=6
---
> jungle y=115 nonair=5
```

Lower spot: waystone -> lodestone (count unchanged); upper spot: waystone -> air (one fewer). Desert y 65/87/88/92 are the same terrain noise as in control A2.

## Case D: waystones = false, replacementBlock = "minecraft:not_a_real_block"

```
=== case D: config before start ===
waystones = false
replacementBlock = "minecraft:not_a_real_block"
PID 5143
SERVER READY after 42s
> forceload add 96 96 223 223
  Marked 64 chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked 64 chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked 64 chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  Generated structure "totw_modded:regular" at 160, 100, 160
> place structure totw_modded:desert 480 100 160
  Generated structure "totw_modded:desert" at 480, 100, 160
> place structure totw_modded:jungle 800 100 160
  Generated structure "totw_modded:jungle" at 800, 100, 160
> execute if block 158 112 158 waystones:waystone[half=lower]
  Test failed
> execute if block 158 113 158 waystones:waystone[half=upper]
  Test failed
> execute if block 158 112 158 #totw_modded:tower_waystones
  Test failed
> execute if block 158 113 158 #totw_modded:tower_waystones
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=north]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=south]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=east]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=west]
  Test failed
> execute if block 158 112 158 minecraft:air
  Test passed
> execute if block 158 113 158 minecraft:air
  Test passed
> execute if block 158 112 158 minecraft:lodestone
  Test failed
> execute if block 158 113 158 minecraft:lodestone
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 154 112 158 minecraft:chest
  Test passed
> data get block 158 112 158
  The target block is not a block entity
> execute if block 476 138 164 waystones:sandy_waystone[half=lower]
  Test failed
> execute if block 476 139 164 waystones:sandy_waystone[half=upper]
  Test failed
> execute if block 476 138 164 #totw_modded:tower_waystones
  Test failed
> execute if block 476 139 164 #totw_modded:tower_waystones
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=north]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=south]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=east]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=west]
  Test failed
> execute if block 476 138 164 minecraft:air
  Test passed
> execute if block 476 139 164 minecraft:air
  Test passed
> execute if block 476 138 164 minecraft:lodestone
  Test failed
> execute if block 476 139 164 minecraft:lodestone
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 476 138 168 minecraft:chest
  Test passed
> data get block 476 138 164
  The target block is not a block entity
> execute if block 797 114 163 waystones:mossy_waystone[half=lower]
  Test failed
> execute if block 797 115 163 waystones:mossy_waystone[half=upper]
  Test failed
> execute if block 797 114 163 #totw_modded:tower_waystones
  Test failed
> execute if block 797 115 163 #totw_modded:tower_waystones
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=north]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=south]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=east]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=west]
  Test failed
> execute if block 797 114 163 minecraft:air
  Test passed
> execute if block 797 115 163 minecraft:air
  Test passed
> execute if block 797 114 163 minecraft:lodestone
  Test failed
> execute if block 797 115 163 minecraft:lodestone
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 797 114 167 minecraft:chest
  Test passed
> data get block 797 114 163
  The target block is not a block entity
> datapack list
  There are 2 data packs enabled: [vanilla (built-in)], [fabric (Fabric mod)]There are no more data packs available
> save-all flush
  Saving the game (this may take a moment!)Saved the game
EXIT 0
```

WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:

```
[09:29:18] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-1.19.4-1.0.7 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
[09:29:26] [Server thread/WARN]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
```
Total ERROR lines in the server log: 0

```
$ grep -c 'replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.' logs/latest.log
1
```

## Case E: Forge sample with only waystones = false and replacementBlock = "minecraft:lodestone" # test

```
=== case E: config before start ===
#Should towers keep their waystone at the top?
#true  = towers keep their waystone (default, same as before).
#false = the waystone is not placed. It is replaced by replacementBlock.
#Only affects towers generated after the change. Restart the game or server after editing.
waystones = false
#Block placed instead of the waystone when waystones = false.
#Use a block id such as "minecraft:air", "minecraft:lodestone" or a block from another mod
#(for example a bonfire or an obelisk).
#The waystone is two blocks tall:
#  - a normal one-block block goes in the lower spot and the upper spot becomes air;
#  - a two-block-tall block (doors, tall flowers, tall grass...) fills both spots,
#    facing the same way as the waystone did when it can.
#Waystone data is never copied to the new block.
#If the id is unknown or not a block, minecraft:air is used and one warning is logged.
replacementBlock = "minecraft:lodestone" # test

PID 5323
SERVER READY after 46s
> forceload add 96 96 223 223
  Marked 64 chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked 64 chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked 64 chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  Generated structure "totw_modded:regular" at 160, 100, 160
> place structure totw_modded:desert 480 100 160
  Generated structure "totw_modded:desert" at 480, 100, 160
> place structure totw_modded:jungle 800 100 160
  Generated structure "totw_modded:jungle" at 800, 100, 160
> execute if block 158 112 158 waystones:waystone[half=lower]
  Test failed
> execute if block 158 113 158 waystones:waystone[half=upper]
  Test failed
> execute if block 158 112 158 #totw_modded:tower_waystones
  Test failed
> execute if block 158 113 158 #totw_modded:tower_waystones
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=north]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=south]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=east]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=west]
  Test failed
> execute if block 158 112 158 minecraft:air
  Test failed
> execute if block 158 113 158 minecraft:air
  Test passed
> execute if block 158 112 158 minecraft:lodestone
  Test passed
> execute if block 158 113 158 minecraft:lodestone
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 154 112 158 minecraft:chest
  Test passed
> data get block 158 112 158
  The target block is not a block entity
> execute if block 476 138 164 waystones:sandy_waystone[half=lower]
  Test failed
> execute if block 476 139 164 waystones:sandy_waystone[half=upper]
  Test failed
> execute if block 476 138 164 #totw_modded:tower_waystones
  Test failed
> execute if block 476 139 164 #totw_modded:tower_waystones
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=north]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=south]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=east]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=west]
  Test failed
> execute if block 476 138 164 minecraft:air
  Test failed
> execute if block 476 139 164 minecraft:air
  Test passed
> execute if block 476 138 164 minecraft:lodestone
  Test passed
> execute if block 476 139 164 minecraft:lodestone
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 476 138 168 minecraft:chest
  Test passed
> data get block 476 138 164
  The target block is not a block entity
> execute if block 797 114 163 waystones:mossy_waystone[half=lower]
  Test failed
> execute if block 797 115 163 waystones:mossy_waystone[half=upper]
  Test failed
> execute if block 797 114 163 #totw_modded:tower_waystones
  Test failed
> execute if block 797 115 163 #totw_modded:tower_waystones
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=north]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=south]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=east]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=west]
  Test failed
> execute if block 797 114 163 minecraft:air
  Test failed
> execute if block 797 115 163 minecraft:air
  Test passed
> execute if block 797 114 163 minecraft:lodestone
  Test passed
> execute if block 797 115 163 minecraft:lodestone
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 797 114 167 minecraft:chest
  Test passed
> data get block 797 114 163
  The target block is not a block entity
> datapack list
  There are 2 data packs enabled: [vanilla (built-in)], [fabric (Fabric mod)]There are no more data packs available
> save-all flush
  Saving the game (this may take a moment!)Saved the game
EXIT 0
```

WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:

```
[09:30:23] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-1.19.4-1.0.7 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
Total ERROR lines in the server log: 0

Config used (diff against the Forge sample):

```
5c5
< waystones = true
---
> waystones = false
15c15
< replacementBlock = "minecraft:air"
---
> replacementBlock = "minecraft:lodestone" # test
```

Layer comparison with case A:

```
$ diff layers_A.txt layers_E.txt   # non-air blocks per layer, 21x21 around each tower, y 60-199
54c54
< regular y=113 nonair=5
---
> regular y=113 nonair=4
146c146
< desert y=65 nonair=434
---
> desert y=65 nonair=435
220c220
< desert y=139 nonair=8
---
> desert y=139 nonair=7
336c336
< jungle y=115 nonair=6
---
> jungle y=115 nonair=5
```

The waystone spots change exactly as in C. Desert y 65 is the same terrain noise as in control A2.

File left untouched: a second run with this exact file (case E2, same commands, same results as C) followed by `cmp config/totw_modded-common.toml E.toml` printed `E2-FILE-UNCHANGED`.

## Case F: default config + no-waystones-1.19.4.zip in world/datapacks

```
=== case F: config before start ===
(no config file)
datapack in world_F/datapacks: no-waystones-1.19.4.zip
PID 5513
SERVER READY after 40s
> forceload add 96 96 223 223
  Marked 64 chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked 64 chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked 64 chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  Generated structure "totw_modded:regular" at 160, 100, 160
> place structure totw_modded:desert 480 100 160
  Generated structure "totw_modded:desert" at 480, 100, 160
> place structure totw_modded:jungle 800 100 160
  Generated structure "totw_modded:jungle" at 800, 100, 160
> execute if block 158 112 158 waystones:waystone[half=lower]
  Test failed
> execute if block 158 113 158 waystones:waystone[half=upper]
  Test failed
> execute if block 158 112 158 #totw_modded:tower_waystones
  Test failed
> execute if block 158 113 158 #totw_modded:tower_waystones
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=north]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=south]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=east]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=west]
  Test failed
> execute if block 158 112 158 minecraft:air
  Test passed
> execute if block 158 113 158 minecraft:air
  Test passed
> execute if block 158 112 158 minecraft:lodestone
  Test failed
> execute if block 158 113 158 minecraft:lodestone
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 154 112 158 minecraft:chest
  Test passed
> data get block 158 112 158
  The target block is not a block entity
> execute if block 476 138 164 waystones:sandy_waystone[half=lower]
  Test failed
> execute if block 476 139 164 waystones:sandy_waystone[half=upper]
  Test failed
> execute if block 476 138 164 #totw_modded:tower_waystones
  Test failed
> execute if block 476 139 164 #totw_modded:tower_waystones
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=north]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=south]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=east]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=west]
  Test failed
> execute if block 476 138 164 minecraft:air
  Test passed
> execute if block 476 139 164 minecraft:air
  Test passed
> execute if block 476 138 164 minecraft:lodestone
  Test failed
> execute if block 476 139 164 minecraft:lodestone
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 476 138 168 minecraft:chest
  Test passed
> data get block 476 138 164
  The target block is not a block entity
> execute if block 797 114 163 waystones:mossy_waystone[half=lower]
  Test failed
> execute if block 797 115 163 waystones:mossy_waystone[half=upper]
  Test failed
> execute if block 797 114 163 #totw_modded:tower_waystones
  Test failed
> execute if block 797 115 163 #totw_modded:tower_waystones
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=north]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=south]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=east]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=west]
  Test failed
> execute if block 797 114 163 minecraft:air
  Test passed
> execute if block 797 115 163 minecraft:air
  Test passed
> execute if block 797 114 163 minecraft:lodestone
  Test failed
> execute if block 797 115 163 minecraft:lodestone
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 797 114 167 minecraft:chest
  Test passed
> data get block 797 114 163
  The target block is not a block entity
> datapack list
  There are 3 data packs enabled: [vanilla (built-in)], [fabric (Fabric mod)], [file/no-waystones-1.19.4.zip (world)]There are no more data packs available
> save-all flush
  Saving the game (this may take a moment!)Saved the game
EXIT 0
```

WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:

```
[09:31:52] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-1.19.4-1.0.7 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
Total ERROR lines in the server log: 0

The datapack wins: both halves are air although the config says waystones = true.

## Case G: waystones = false, replacementBlock = "minecraft:oak_door"

```
=== case G: config before start ===
waystones = false
replacementBlock = "minecraft:oak_door"
PID 5679
SERVER READY after 38s
> forceload add 96 96 223 223
  Marked 64 chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked 64 chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked 64 chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  Generated structure "totw_modded:regular" at 160, 100, 160
> place structure totw_modded:desert 480 100 160
  Generated structure "totw_modded:desert" at 480, 100, 160
> place structure totw_modded:jungle 800 100 160
  Generated structure "totw_modded:jungle" at 800, 100, 160
> execute if block 158 112 158 waystones:waystone[half=lower]
  Test failed
> execute if block 158 113 158 waystones:waystone[half=upper]
  Test failed
> execute if block 158 112 158 #totw_modded:tower_waystones
  Test failed
> execute if block 158 113 158 #totw_modded:tower_waystones
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=north]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=south]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=east]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=west]
  Test failed
> execute if block 158 112 158 minecraft:air
  Test failed
> execute if block 158 113 158 minecraft:air
  Test failed
> execute if block 158 112 158 minecraft:lodestone
  Test failed
> execute if block 158 113 158 minecraft:lodestone
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=east]
  Test passed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=east]
  Test passed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 154 112 158 minecraft:chest
  Test passed
> data get block 158 112 158
  The target block is not a block entity
> execute if block 476 138 164 waystones:sandy_waystone[half=lower]
  Test failed
> execute if block 476 139 164 waystones:sandy_waystone[half=upper]
  Test failed
> execute if block 476 138 164 #totw_modded:tower_waystones
  Test failed
> execute if block 476 139 164 #totw_modded:tower_waystones
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=north]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=south]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=east]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=west]
  Test failed
> execute if block 476 138 164 minecraft:air
  Test failed
> execute if block 476 139 164 minecraft:air
  Test failed
> execute if block 476 138 164 minecraft:lodestone
  Test failed
> execute if block 476 139 164 minecraft:lodestone
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=south]
  Test passed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=south]
  Test passed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 476 138 168 minecraft:chest
  Test passed
> data get block 476 138 164
  The target block is not a block entity
> execute if block 797 114 163 waystones:mossy_waystone[half=lower]
  Test failed
> execute if block 797 115 163 waystones:mossy_waystone[half=upper]
  Test failed
> execute if block 797 114 163 #totw_modded:tower_waystones
  Test failed
> execute if block 797 115 163 #totw_modded:tower_waystones
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=north]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=south]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=east]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=west]
  Test failed
> execute if block 797 114 163 minecraft:air
  Test failed
> execute if block 797 115 163 minecraft:air
  Test failed
> execute if block 797 114 163 minecraft:lodestone
  Test failed
> execute if block 797 115 163 minecraft:lodestone
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=north]
  Test passed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=north]
  Test passed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 797 114 167 minecraft:chest
  Test passed
> data get block 797 114 163
  The target block is not a block entity
> datapack list
  There are 2 data packs enabled: [vanilla (built-in)], [fabric (Fabric mod)]There are no more data packs available
> save-all flush
  Saving the game (this may take a moment!)Saved the game
EXIT 0
```

WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:

```
[09:32:52] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-1.19.4-1.0.7 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
Total ERROR lines in the server log: 0

Result: regular 158 112/113 158 oak_door half=lower/upper facing=east (the waystone faced east); desert 476 138/139 164 facing=south (waystone faced south); jungle 797 114/115 163 facing=north (waystone faced north). No block entity left.

## Case A2: control: defaults again in a fresh world, to measure natural noise

```
=== case A2: config before start ===
(no config file)
PID 5845
SERVER READY after 44s
> forceload add 96 96 223 223
  Marked 64 chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked 64 chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked 64 chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  Generated structure "totw_modded:regular" at 160, 100, 160
> place structure totw_modded:desert 480 100 160
  Generated structure "totw_modded:desert" at 480, 100, 160
> place structure totw_modded:jungle 800 100 160
  Generated structure "totw_modded:jungle" at 800, 100, 160
> execute if block 158 112 158 waystones:waystone[half=lower]
  Test passed
> execute if block 158 113 158 waystones:waystone[half=upper]
  Test passed
> execute if block 158 112 158 #totw_modded:tower_waystones
  Test passed
> execute if block 158 113 158 #totw_modded:tower_waystones
  Test passed
> execute if block 158 112 158 waystones:waystone[facing=north]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=south]
  Test failed
> execute if block 158 112 158 waystones:waystone[facing=east]
  Test passed
> execute if block 158 112 158 waystones:waystone[facing=west]
  Test failed
> execute if block 158 112 158 minecraft:air
  Test failed
> execute if block 158 113 158 minecraft:air
  Test failed
> execute if block 158 112 158 minecraft:lodestone
  Test failed
> execute if block 158 113 158 minecraft:lodestone
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 154 112 158 minecraft:chest
  Test passed
> data get block 158 112 158
  158, 112, 158 has the following block data: {x: 158, y: 112, z: 158, id: "waystones:waystone", UUID: [I; -1457705835, 92619649, -1737662984, -193102649]}
> execute if block 476 138 164 waystones:sandy_waystone[half=lower]
  Test passed
> execute if block 476 139 164 waystones:sandy_waystone[half=upper]
  Test passed
> execute if block 476 138 164 #totw_modded:tower_waystones
  Test passed
> execute if block 476 139 164 #totw_modded:tower_waystones
  Test passed
> execute if block 476 138 164 waystones:sandy_waystone[facing=north]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=south]
  Test passed
> execute if block 476 138 164 waystones:sandy_waystone[facing=east]
  Test failed
> execute if block 476 138 164 waystones:sandy_waystone[facing=west]
  Test failed
> execute if block 476 138 164 minecraft:air
  Test failed
> execute if block 476 139 164 minecraft:air
  Test failed
> execute if block 476 138 164 minecraft:lodestone
  Test failed
> execute if block 476 139 164 minecraft:lodestone
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 476 138 168 minecraft:chest
  Test passed
> data get block 476 138 164
  476, 138, 164 has the following block data: {x: 476, y: 138, z: 164, id: "waystones:waystone", UUID: [I; -355479246, -1847048106, -2097507009, -177441485]}
> execute if block 797 114 163 waystones:mossy_waystone[half=lower]
  Test passed
> execute if block 797 115 163 waystones:mossy_waystone[half=upper]
  Test passed
> execute if block 797 114 163 #totw_modded:tower_waystones
  Test passed
> execute if block 797 115 163 #totw_modded:tower_waystones
  Test passed
> execute if block 797 114 163 waystones:mossy_waystone[facing=north]
  Test passed
> execute if block 797 114 163 waystones:mossy_waystone[facing=south]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=east]
  Test failed
> execute if block 797 114 163 waystones:mossy_waystone[facing=west]
  Test failed
> execute if block 797 114 163 minecraft:air
  Test failed
> execute if block 797 115 163 minecraft:air
  Test failed
> execute if block 797 114 163 minecraft:lodestone
  Test failed
> execute if block 797 115 163 minecraft:lodestone
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=north]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=south]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=east]
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=west]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=north]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=south]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=east]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=west]
  Test failed
> execute if block 797 114 167 minecraft:chest
  Test passed
> data get block 797 114 163
  797, 114, 163 has the following block data: {x: 797, y: 114, z: 163, id: "waystones:waystone", UUID: [I; 2145152722, 1392590956, -2137773741, -1045381944]}
> datapack list
  There are 2 data packs enabled: [vanilla (built-in)], [fabric (Fabric mod)]There are no more data packs available
> save-all flush
  Saving the game (this may take a moment!)Saved the game
EXIT 0
```

WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:

```
[09:33:50] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-1.19.4-1.0.7 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
Total ERROR lines in the server log: 0

```
$ diff layers_A.txt layers_A2.txt   # non-air blocks per layer, 21x21 around each tower, y 60-199
146c146
< desert y=65 nonair=434
---
> desert y=65 nonair=435
168,169c168,169
< desert y=87 nonair=387
< desert y=88 nonair=341
---
> desert y=87 nonair=390
> desert y=88 nonair=342
173c173
< desert y=92 nonair=245
---
> desert y=92 nonair=246
```

Two identical default runs differ at desert y 65, 87, 88, 92 (terrain/sand well below the tower top), so those differences in B, C and E are not caused by the processor.

## Not tested

- Read-only config folder: the container runs as root, which ignores file permissions, so a read-only folder could not be simulated. The code catches every exception around create/read, logs one warning and keeps the defaults.
