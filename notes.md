# Waystone TOML config: 1.21-fabric verification

## Summary

| Case | Config | Lower spot | Upper spot | Chest | Result |
|---|---|---|---|---|---|
| A | no file (created, identical to reference) | waystone | waystone | yes | PASS |
| B | waystones=false, minecraft:air | air | air | yes | PASS (only the 2 waystone blocks changed) |
| C | waystones=false, minecraft:lodestone | lodestone | air | yes | PASS |
| D | waystones=false, minecraft:not_a_real_block | air | air | yes | PASS (1 warning, no crash) |
| E | Forge file, lodestone + `# test` comment | lodestone | air | yes | PASS (same as C) |
| F | defaults + no-waystones datapack | air | air | yes | PASS (datapack wins) |
| G | waystones=false, minecraft:oak_door | oak_door lower, facing copied | oak_door upper | yes | PASS |
| extra | case G on a Minecraft **1.21.11** server | oak_door lower, facing copied | oak_door upper | yes | PASS (same jar) |

All cases on the regular, desert and jungle towers. Real Waystones mod used (no stand-in).

## Build
- Feature branch: `feat/waystone-toml-1.21-fabric`
- Commit: `0768430a77d1521c01fcba392d905a7184c819c3`
- Base: `origin/1.21-fabric` at `a6768a70aa49aed2eb4abaf0603800b897f25908` (head had not moved)
- mod_version: 1.0.11 -> 1.0.12
- Toolchain: Java 21 (OpenJDK 21), Gradle 8.8, fabric-loom 1.7-SNAPSHOT, Minecraft 1.21, yarn 1.21+build.9, Fabric Loader 0.15.11, Fabric API 0.100.6+1.21 (build).
- `./gradlew clean build --no-daemon`: BUILD SUCCESSFUL. Rebuilt again after committing: same sha256 as the tested jar.
- Jar (exactly as Gradle produced it, not renamed): `totw_modded-fabric-1.21-1.0.12.jar`
- Size: 300960 bytes
- sha256: `34f4e99828aba7866cd37e61acf3af2ef7fb80e8b1ce8bf95b77e9ec4f586c79`

```
$ unzip -l totw_modded-fabric-1.21-1.0.12.jar | grep -E "config/|worldgen/Waystone|processor_list|tower_waystones|META-INF/jars"
      636  1980-01-01 00:00   data/totw_modded/tags/block/tower_waystones.json
        0  1980-01-01 00:00   data/totw_modded/worldgen/processor_list/
      110  1980-01-01 00:00   data/totw_modded/worldgen/processor_list/waystone_swap.json
        0  1980-01-01 00:00   net/celsiusqc/totw_modded/config/
     7940  1980-01-01 00:00   net/celsiusqc/totw_modded/config/TotwConfig.class
     6775  1980-01-01 00:00   net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class
$ unzip -l ... | grep -c "worldgen/template_pool/.*json"
38
$ unzip -l ... | grep -ciE "toml|nightconfig|electronwill|cloth|fuzs|jackson"
0
$ unzip -l ... | grep -c META-INF/jars/
0
$ unzip -p totw_modded-fabric-1.21-1.0.12.jar fabric.mod.json | grep -E '"version"|"license"'
	"version": "fabric-1.21-1.0.12",
	"license": "All Rights Reserved",
```
No new dependency: build.gradle and fabric.mod.json "depends" unchanged. The reader only uses the JDK, Fabric Loader (config dir) and Minecraft classes.

## Changed files
```
M	gradle.properties
A	optional-datapacks/README.md
A	optional-datapacks/no-waystones/data/totw_modded/worldgen/processor_list/waystone_swap.json
A	optional-datapacks/no-waystones/pack.mcmeta
M	src/main/java/net/celsiusqc/totw_modded/TowersOfTheWildModded.java
A	src/main/java/net/celsiusqc/totw_modded/config/TotwConfig.java
A	src/main/java/net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.java
A	src/main/resources/data/totw_modded/tags/block/tower_waystones.json
A	src/main/resources/data/totw_modded/worldgen/processor_list/waystone_swap.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/... (38 files, one line each)
```

## Template pools
- Before: 38 elements in 38 files, all `"processors": "minecraft:empty"`.
- After: 38 elements `"processors": "totw_modded:waystone_swap"`, 0 `minecraft:empty`.
- No element used any other processor list.

## Tag and datapack
- Tag `data/totw_modded/tags/block/tower_waystones.json` (singular folder, 1.21+), same 6 entries as the 1.21-neoforge reference (waystone, mossy_, sandy_, blackstone_, deepslate_, end_stone_waystone), all `required: false`.
- `optional-datapacks/` copied from origin/1.21-neoforge. pack_format **48** = data pack version read from the 1.21 server jar's version.json (`"pack_version": {"resource": 34, "data": 48}`). Rule processor output_state style `{"Name": ...}` is valid for 1.21. Zipped as `no-waystones-1.21.zip`.

## License
- Before: LICENSE identical to `origin/26.4-fabric:LICENSE` (All Rights Reserved), fabric.mod.json `"license": "All Rights Reserved"`, CREDITS.md present and identical to 26.4-fabric's.
- After: unchanged (confirmed only). No other license file on the branch.

## Port notes / API differences handled
- Config: no ForgeConfigSpec on Fabric. `TotwConfig.load()` (called from onInitialize) reads `FabricLoader.getInstance().getConfigDir().resolve("totw_modded-common.toml")` once. Missing file -> written with the default text (UTF-8, \n), byte-identical to the reference sample (case A diff/cmp). Write or read failure -> one warning, defaults. An existing file is never rewritten.
- Reader handles blank lines, `#` comments, trailing `#` comments outside quotes, `key = value` with any spacing, true/false, double- and single-quoted strings; ignores `[section]` headers and unknown keys; missing key -> default; bad value -> default + one warning naming the key.
- Same public methods as the reference: keepWaystones(), replacementState(), clearCache(). replacementBlock is resolved lazily on first use via the vanilla block registry; the cache is cleared on Fabric API `ServerLifecycleEvents.SERVER_STARTING`, so a bad id warns once per server start (case D: exactly 1 line).
- Processor `totw_modded:waystone_config` registered with `Registry.register(Registries.STRUCTURE_PROCESSOR, ...)` with a `MapCodec.unit` codec (1.21 API). Same logic as the reference, in Yarn names (`process`, `isIn`, `contains`, `with`).
- Facing copy: instead of `getPossibleValues().contains(...)` (whose return type changes in later 1.21.x versions) the code tries `with(facing, dir)` and keeps the block unchanged if that value is not allowed. Same behaviour; keeps the jar working across 1.21-1.21.11 (extra 1.21.11 check below).
- Registry lookups use `containsId` / `getOrEmpty` (not `get`, which was renamed in later 1.21.x).
- Waystones code/assets not used or compiled against: matched only by block id/tag.

## Test setup (nothing of this is committed)
- Real Fabric dedicated server, release jar from build/libs (not the dev classpath).
- meta.fabricmc.net (and meta2/meta3) is blocked in this environment (HTTP 403 from the network proxy), so neither the meta server-launcher URL nor `fabric-installer server -downloadMinecraft` worked. The server was assembled the same way the installer does it: fabric-loader 0.15.11 + its libraries (asm 9.6, sponge-mixin 0.13.3+mixin.0.8.5) + intermediary 1.21 from maven.fabricmc.net, vanilla 1.21 server.jar from Mojang, started with `java -Dfabric.gameJarPath=server.jar -cp <libs> net.fabricmc.loader.impl.launch.knot.KnotServer nogui`. Not `runServer`.
- server.properties: eula=true, online-mode=false, level-seed=12345, RCON on 127.0.0.1 for the commands. Fresh world every case, stopped with `stop`.
- mods/: totw_modded-fabric-1.21-1.0.12.jar, fabric-api-0.102.0+1.21.jar (newest Fabric API for 1.21 on Modrinth), waystones-fabric-1.21.1-21.1.19.jar (Modrinth game_versions: 1.21, 1.21.1), balm-fabric-1.21.1-21.0.41.jar (its required library; game_versions 1.21, 1.21.1). Downloaded from Modrinth API/CDN to the test folder only.
- Towers: forceload the area, then `place structure totw_modded:regular 160 100 160`, `desert 480 100 160`, `jungle 800 100 160`.
- Waystone spots found by scanning the saved region files (discovery run, same seed, identical to case A):
  - regular: lower 158 112 158, upper 158 113 158 (waystones:waystone, facing east), chest 154 112 158
  - desert: lower 476 138 164, upper 476 139 164 (waystones:sandy_waystone, facing south), chest 476 138 168
  - jungle: lower 797 114 163, upper 797 115 163 (waystones:mossy_waystone, facing north), chest 797 114 167
- Only pre-existing log line mentioning totw_modded at WARN: Fabric Loader's note that the version string `fabric-1.21-1.0.12` is not SemVer. It comes from the existing build.gradle version scheme (unchanged, present before this change) and is not about the config or processor.
- The only ERROR lines in the logs are the offline Yggdrasil key fetch (no internet auth in the test box), unrelated.

## Generated config (case A)
```
$ cat config/totw_modded-common.toml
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
$ diff config/totw_modded-common.toml <(git show origin/verify/waystone-toml-1.21-neoforge-results:sample-totw_modded-common.toml)
(no output: identical)
$ cmp config/totw_modded-common.toml reference-sample.toml
(no output: identical)
```

## Case E file
The reference sample with only two lines changed:
```
$ diff reference-sample.toml case-E.toml
5c5
< waystones = true
---
> waystones = false
15c15
< replacementBlock = "minecraft:air"
---
> replacementBlock = "minecraft:lodestone" # test
```

## Case G result
oak_door lower half in the lower spot, upper half in the upper spot, facing copied from the waystone: regular facing=east, desert facing=south, jungle facing=north (hinge=left, open=false). Chest untouched.

## Extra: same jar on Minecraft 1.21.11
The jar is listed for 1.21 through 1.21.11, so case G was also run on a 1.21.11 server (fabric-loader 0.18.6, fabric-api-0.141.7+1.21.11, waystones-fabric-1.21.11-21.11.9, balm-fabric-1.21.11-21.11.9.1; same seed/commands): booted, towers placed, oak_door lower/upper at 158 112/113 158 (east), 476 138/139 164 (south), 797 114/115 163 (north), chests present, no WARN/ERROR from the mod apart from the SemVer note. Only this one case was run on 1.21.11.

## Case A: missing file, defaults

Expected: file created identical to the reference sample; both halves waystone; chest present; no WARN/ERROR from the mod  
Result: **PASS**

Config: no file before start (created by the mod).

Commands and outputs (server console via RCON, fresh world, seed 12345):
```
> /forceload add 104 104 216 216
Marked 64 chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded

> /forceload add 424 104 536 216
Marked 64 chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded

> /forceload add 744 104 856 216
Marked 64 chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /execute if block 158 112 158 waystones:waystone
Test passed

> /execute if block 158 112 158 minecraft:air
Test failed

> /execute if block 158 112 158 minecraft:lodestone
Test failed

> /execute if block 158 112 158 minecraft:oak_door[half=lower]
Test failed

> /execute if block 158 113 158 waystones:waystone
Test passed

> /execute if block 158 113 158 minecraft:air
Test failed

> /execute if block 158 113 158 minecraft:oak_door[half=upper]
Test failed

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 476 138 164 waystones:sandy_waystone
Test passed

> /execute if block 476 138 164 minecraft:air
Test failed

> /execute if block 476 138 164 minecraft:lodestone
Test failed

> /execute if block 476 138 164 minecraft:oak_door[half=lower]
Test failed

> /execute if block 476 139 164 waystones:sandy_waystone
Test passed

> /execute if block 476 139 164 minecraft:air
Test failed

> /execute if block 476 139 164 minecraft:oak_door[half=upper]
Test failed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 797 114 163 waystones:mossy_waystone
Test passed

> /execute if block 797 114 163 minecraft:air
Test failed

> /execute if block 797 114 163 minecraft:lodestone
Test failed

> /execute if block 797 114 163 minecraft:oak_door[half=lower]
Test failed

> /execute if block 797 115 163 waystones:mossy_waystone
Test passed

> /execute if block 797 115 163 minecraft:air
Test failed

> /execute if block 797 115 163 minecraft:oak_door[half=upper]
Test failed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /datapack list enabled
There are 6 data pack(s) enabled: [vanilla (built-in)], [fabric (Fabric mod)], [balm (Fabric mod)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]

> /stop
Stopping the server
```
Region-file scan, spots found (all blocks within 40 of each tower start):
```
regular blocks scanned: 2519424
   154 112 158 minecraft:chest[facing=east,type=single,waterlogged=false]
   158 112 158 waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]
   158 113 158 waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]
   180 47 169 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 170 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 173 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 48 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 49 169 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   180 49 170 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   181 47 168 minecraft:chest[facing=south,type=single,waterlogged=true]
desert blocks scanned: 2519424
   476 138 164 waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]
   476 138 168 minecraft:chest[facing=north,type=single,waterlogged=false]
   476 139 164 waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]
jungle blocks scanned: 2519424
   797 114 163 waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]
   797 114 167 minecraft:chest[facing=north,type=single,waterlogged=false]
   797 115 163 waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]
   823 -29 160 minecraft:chest[facing=east,type=single,waterlogged=false]
   828 -29 157 minecraft:chest[facing=south,type=single,waterlogged=false]
```
Log check, WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:
```
[07:57:30] [ForkJoinPool-1-worker-3/WARN]: Mod totw_modded uses the version fabric-1.21-1.0.12 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
`grep -c 'replacementBlock "' logs/latest.log` = 0. Crash reports: none. Server stopped with /stop, exit code 0.

## Case B: waystones = false, replacementBlock = "minecraft:air"

Expected: both halves air, chest there, nothing else changed  
Result: **PASS**

Config file used (`config/totw_modded-common.toml`, only non-comment lines shown):
```toml
waystones = false
replacementBlock = "minecraft:air"
```

Commands and outputs (server console via RCON, fresh world, seed 12345):
```
> /forceload add 104 104 216 216
Marked 64 chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded

> /forceload add 424 104 536 216
Marked 64 chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded

> /forceload add 744 104 856 216
Marked 64 chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /execute if block 158 112 158 waystones:waystone
Test failed

> /execute if block 158 112 158 minecraft:air
Test passed

> /execute if block 158 112 158 minecraft:lodestone
Test failed

> /execute if block 158 112 158 minecraft:oak_door[half=lower]
Test failed

> /execute if block 158 113 158 waystones:waystone
Test failed

> /execute if block 158 113 158 minecraft:air
Test passed

> /execute if block 158 113 158 minecraft:oak_door[half=upper]
Test failed

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 476 138 164 waystones:sandy_waystone
Test failed

> /execute if block 476 138 164 minecraft:air
Test passed

> /execute if block 476 138 164 minecraft:lodestone
Test failed

> /execute if block 476 138 164 minecraft:oak_door[half=lower]
Test failed

> /execute if block 476 139 164 waystones:sandy_waystone
Test failed

> /execute if block 476 139 164 minecraft:air
Test passed

> /execute if block 476 139 164 minecraft:oak_door[half=upper]
Test failed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 797 114 163 waystones:mossy_waystone
Test failed

> /execute if block 797 114 163 minecraft:air
Test passed

> /execute if block 797 114 163 minecraft:lodestone
Test failed

> /execute if block 797 114 163 minecraft:oak_door[half=lower]
Test failed

> /execute if block 797 115 163 waystones:mossy_waystone
Test failed

> /execute if block 797 115 163 minecraft:air
Test passed

> /execute if block 797 115 163 minecraft:oak_door[half=upper]
Test failed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /datapack list enabled
There are 6 data pack(s) enabled: [vanilla (built-in)], [fabric (Fabric mod)], [balm (Fabric mod)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]

> /stop
Stopping the server
```
Region-file scan, spots found (all blocks within 40 of each tower start):
```
regular blocks scanned: 2519424
   154 112 158 minecraft:chest[facing=east,type=single,waterlogged=false]
   180 47 169 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 170 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 173 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 48 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 49 169 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   180 49 170 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   181 47 168 minecraft:chest[facing=south,type=single,waterlogged=true]
desert blocks scanned: 2519424
   476 138 168 minecraft:chest[facing=north,type=single,waterlogged=false]
jungle blocks scanned: 2519424
   797 114 167 minecraft:chest[facing=north,type=single,waterlogged=false]
   823 -29 160 minecraft:chest[facing=east,type=single,waterlogged=false]
   828 -29 157 minecraft:chest[facing=south,type=single,waterlogged=false]
```
Comparison with case A (x/z +-12 around the waystone, y from -60 to +20; non-air count per layer):
```
regular: 2 differing positions (50625 blocks compared)
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  B=minecraft:air
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  B=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=112 A=36 B=35, y=113 A=5 B=4
desert: 2 differing positions (50625 blocks compared)
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  B=minecraft:air
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  B=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=138 A=39 B=38, y=139 A=8 B=7
jungle: 2 differing positions (50625 blocks compared)
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  B=minecraft:air
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  B=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=114 A=48 B=47, y=115 A=6 B=5
```
Log check, WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:
```
[07:58:48] [ForkJoinPool-1-worker-3/WARN]: Mod totw_modded uses the version fabric-1.21-1.0.12 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
`grep -c 'replacementBlock "' logs/latest.log` = 0. Crash reports: none. Server stopped with /stop, exit code 0.

## Case C: waystones = false, replacementBlock = "minecraft:lodestone"

Expected: lower lodestone, upper air, chest there  
Result: **PASS**

Config file used (`config/totw_modded-common.toml`, only non-comment lines shown):
```toml
waystones = false
replacementBlock = "minecraft:lodestone"
```

Commands and outputs (server console via RCON, fresh world, seed 12345):
```
> /forceload add 104 104 216 216
Marked 64 chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded

> /forceload add 424 104 536 216
Marked 64 chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded

> /forceload add 744 104 856 216
Marked 64 chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /execute if block 158 112 158 waystones:waystone
Test failed

> /execute if block 158 112 158 minecraft:air
Test failed

> /execute if block 158 112 158 minecraft:lodestone
Test passed

> /execute if block 158 112 158 minecraft:oak_door[half=lower]
Test failed

> /execute if block 158 113 158 waystones:waystone
Test failed

> /execute if block 158 113 158 minecraft:air
Test passed

> /execute if block 158 113 158 minecraft:oak_door[half=upper]
Test failed

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 476 138 164 waystones:sandy_waystone
Test failed

> /execute if block 476 138 164 minecraft:air
Test failed

> /execute if block 476 138 164 minecraft:lodestone
Test passed

> /execute if block 476 138 164 minecraft:oak_door[half=lower]
Test failed

> /execute if block 476 139 164 waystones:sandy_waystone
Test failed

> /execute if block 476 139 164 minecraft:air
Test passed

> /execute if block 476 139 164 minecraft:oak_door[half=upper]
Test failed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 797 114 163 waystones:mossy_waystone
Test failed

> /execute if block 797 114 163 minecraft:air
Test failed

> /execute if block 797 114 163 minecraft:lodestone
Test passed

> /execute if block 797 114 163 minecraft:oak_door[half=lower]
Test failed

> /execute if block 797 115 163 waystones:mossy_waystone
Test failed

> /execute if block 797 115 163 minecraft:air
Test passed

> /execute if block 797 115 163 minecraft:oak_door[half=upper]
Test failed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /datapack list enabled
There are 6 data pack(s) enabled: [vanilla (built-in)], [fabric (Fabric mod)], [balm (Fabric mod)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]

> /stop
Stopping the server
```
Region-file scan, spots found (all blocks within 40 of each tower start):
```
regular blocks scanned: 2519424
   154 112 158 minecraft:chest[facing=east,type=single,waterlogged=false]
   158 112 158 minecraft:lodestone
   180 47 169 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 170 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 173 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 48 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 49 169 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   180 49 170 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   181 47 168 minecraft:chest[facing=south,type=single,waterlogged=true]
desert blocks scanned: 2519424
   476 138 164 minecraft:lodestone
   476 138 168 minecraft:chest[facing=north,type=single,waterlogged=false]
jungle blocks scanned: 2519424
   797 114 163 minecraft:lodestone
   797 114 167 minecraft:chest[facing=north,type=single,waterlogged=false]
   823 -29 160 minecraft:chest[facing=east,type=single,waterlogged=false]
   828 -29 157 minecraft:chest[facing=south,type=single,waterlogged=false]
```
Comparison with case A (x/z +-12 around the waystone, y from -60 to +20; non-air count per layer):
```
regular: 2 differing positions (50625 blocks compared)
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  C=minecraft:lodestone
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  C=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=113 A=5 C=4
desert: 2 differing positions (50625 blocks compared)
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  C=minecraft:lodestone
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  C=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=139 A=8 C=7
jungle: 2 differing positions (50625 blocks compared)
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  C=minecraft:lodestone
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  C=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=115 A=6 C=5
```
Log check, WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:
```
[08:00:05] [ForkJoinPool-1-worker-3/WARN]: Mod totw_modded uses the version fabric-1.21-1.0.12 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
`grep -c 'replacementBlock "' logs/latest.log` = 0. Crash reports: none. Server stopped with /stop, exit code 0.

## Case D: waystones = false, replacementBlock = "minecraft:not_a_real_block"

Expected: boots, towers place, spots air, exactly one warning, no crash  
Result: **PASS**

Config file used (`config/totw_modded-common.toml`, only non-comment lines shown):
```toml
waystones = false
replacementBlock = "minecraft:not_a_real_block"
```

Commands and outputs (server console via RCON, fresh world, seed 12345):
```
> /forceload add 104 104 216 216
Marked 64 chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded

> /forceload add 424 104 536 216
Marked 64 chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded

> /forceload add 744 104 856 216
Marked 64 chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /execute if block 158 112 158 waystones:waystone
Test failed

> /execute if block 158 112 158 minecraft:air
Test passed

> /execute if block 158 112 158 minecraft:lodestone
Test failed

> /execute if block 158 112 158 minecraft:oak_door[half=lower]
Test failed

> /execute if block 158 113 158 waystones:waystone
Test failed

> /execute if block 158 113 158 minecraft:air
Test passed

> /execute if block 158 113 158 minecraft:oak_door[half=upper]
Test failed

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 476 138 164 waystones:sandy_waystone
Test failed

> /execute if block 476 138 164 minecraft:air
Test passed

> /execute if block 476 138 164 minecraft:lodestone
Test failed

> /execute if block 476 138 164 minecraft:oak_door[half=lower]
Test failed

> /execute if block 476 139 164 waystones:sandy_waystone
Test failed

> /execute if block 476 139 164 minecraft:air
Test passed

> /execute if block 476 139 164 minecraft:oak_door[half=upper]
Test failed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 797 114 163 waystones:mossy_waystone
Test failed

> /execute if block 797 114 163 minecraft:air
Test passed

> /execute if block 797 114 163 minecraft:lodestone
Test failed

> /execute if block 797 114 163 minecraft:oak_door[half=lower]
Test failed

> /execute if block 797 115 163 waystones:mossy_waystone
Test failed

> /execute if block 797 115 163 minecraft:air
Test passed

> /execute if block 797 115 163 minecraft:oak_door[half=upper]
Test failed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /datapack list enabled
There are 6 data pack(s) enabled: [vanilla (built-in)], [fabric (Fabric mod)], [balm (Fabric mod)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]

> /stop
Stopping the server
```
Region-file scan, spots found (all blocks within 40 of each tower start):
```
regular blocks scanned: 2519424
   154 112 158 minecraft:chest[facing=east,type=single,waterlogged=false]
   180 47 169 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 170 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 173 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 48 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 49 169 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   180 49 170 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   181 47 168 minecraft:chest[facing=south,type=single,waterlogged=true]
desert blocks scanned: 2519424
   476 138 168 minecraft:chest[facing=north,type=single,waterlogged=false]
jungle blocks scanned: 2519424
   797 114 167 minecraft:chest[facing=north,type=single,waterlogged=false]
   823 -29 160 minecraft:chest[facing=east,type=single,waterlogged=false]
   828 -29 157 minecraft:chest[facing=south,type=single,waterlogged=false]
```
Comparison with case A (x/z +-12 around the waystone, y from -60 to +20; non-air count per layer):
```
regular: 2 differing positions (50625 blocks compared)
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  D=minecraft:air
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  D=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=112 A=36 D=35, y=113 A=5 D=4
desert: 2 differing positions (50625 blocks compared)
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  D=minecraft:air
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  D=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=138 A=39 D=38, y=139 A=8 D=7
jungle: 2 differing positions (50625 blocks compared)
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  D=minecraft:air
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  D=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=114 A=48 D=47, y=115 A=6 D=5
```
Log check, WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:
```
[08:01:22] [ForkJoinPool-1-worker-3/WARN]: Mod totw_modded uses the version fabric-1.21-1.0.12 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
[08:02:09] [Server thread/WARN]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
```
`grep -c 'replacementBlock "' logs/latest.log` = 1. Crash reports: none. Server stopped with /stop, exit code 0.

## Case E: Forge-written file with trailing comment

Expected: same as C  
Result: **PASS**

Config file used (`config/totw_modded-common.toml`, only non-comment lines shown):
```toml
waystones = false
replacementBlock = "minecraft:lodestone" # test
```

Commands and outputs (server console via RCON, fresh world, seed 12345):
```
> /forceload add 104 104 216 216
Marked 64 chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded

> /forceload add 424 104 536 216
Marked 64 chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded

> /forceload add 744 104 856 216
Marked 64 chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /execute if block 158 112 158 waystones:waystone
Test failed

> /execute if block 158 112 158 minecraft:air
Test failed

> /execute if block 158 112 158 minecraft:lodestone
Test passed

> /execute if block 158 112 158 minecraft:oak_door[half=lower]
Test failed

> /execute if block 158 113 158 waystones:waystone
Test failed

> /execute if block 158 113 158 minecraft:air
Test passed

> /execute if block 158 113 158 minecraft:oak_door[half=upper]
Test failed

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 476 138 164 waystones:sandy_waystone
Test failed

> /execute if block 476 138 164 minecraft:air
Test failed

> /execute if block 476 138 164 minecraft:lodestone
Test passed

> /execute if block 476 138 164 minecraft:oak_door[half=lower]
Test failed

> /execute if block 476 139 164 waystones:sandy_waystone
Test failed

> /execute if block 476 139 164 minecraft:air
Test passed

> /execute if block 476 139 164 minecraft:oak_door[half=upper]
Test failed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 797 114 163 waystones:mossy_waystone
Test failed

> /execute if block 797 114 163 minecraft:air
Test failed

> /execute if block 797 114 163 minecraft:lodestone
Test passed

> /execute if block 797 114 163 minecraft:oak_door[half=lower]
Test failed

> /execute if block 797 115 163 waystones:mossy_waystone
Test failed

> /execute if block 797 115 163 minecraft:air
Test passed

> /execute if block 797 115 163 minecraft:oak_door[half=upper]
Test failed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /datapack list enabled
There are 6 data pack(s) enabled: [vanilla (built-in)], [fabric (Fabric mod)], [balm (Fabric mod)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]

> /stop
Stopping the server
```
Region-file scan, spots found (all blocks within 40 of each tower start):
```
regular blocks scanned: 2519424
   154 112 158 minecraft:chest[facing=east,type=single,waterlogged=false]
   158 112 158 minecraft:lodestone
   180 47 169 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 170 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 173 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 48 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 49 169 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   180 49 170 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   181 47 168 minecraft:chest[facing=south,type=single,waterlogged=true]
desert blocks scanned: 2519424
   476 138 164 minecraft:lodestone
   476 138 168 minecraft:chest[facing=north,type=single,waterlogged=false]
jungle blocks scanned: 2519424
   797 114 163 minecraft:lodestone
   797 114 167 minecraft:chest[facing=north,type=single,waterlogged=false]
   823 -29 160 minecraft:chest[facing=east,type=single,waterlogged=false]
   828 -29 157 minecraft:chest[facing=south,type=single,waterlogged=false]
```
Comparison with case A (x/z +-12 around the waystone, y from -60 to +20; non-air count per layer):
```
regular: 2 differing positions (50625 blocks compared)
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  E=minecraft:lodestone
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  E=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=113 A=5 E=4
desert: 2 differing positions (50625 blocks compared)
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  E=minecraft:lodestone
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  E=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=139 A=8 E=7
jungle: 2 differing positions (50625 blocks compared)
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  E=minecraft:lodestone
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  E=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=115 A=6 E=5
```
Log check, WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:
```
[08:02:35] [ForkJoinPool-1-worker-3/WARN]: Mod totw_modded uses the version fabric-1.21-1.0.12 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
`grep -c 'replacementBlock "' logs/latest.log` = 0. Crash reports: none. Server stopped with /stop, exit code 0.

## Case F: default config + no-waystones datapack

Expected: waystone spots air (datapack wins)  
Result: **PASS**

Config file used (`config/totw_modded-common.toml`, only non-comment lines shown):
```toml
waystones = true
replacementBlock = "minecraft:air"
```
Datapack in world/datapacks: `no-waystones-1.21.zip`

Commands and outputs (server console via RCON, fresh world, seed 12345):
```
> /forceload add 104 104 216 216
Marked 64 chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded

> /forceload add 424 104 536 216
Marked 64 chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded

> /forceload add 744 104 856 216
Marked 64 chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /execute if block 158 112 158 waystones:waystone
Test failed

> /execute if block 158 112 158 minecraft:air
Test passed

> /execute if block 158 112 158 minecraft:lodestone
Test failed

> /execute if block 158 112 158 minecraft:oak_door[half=lower]
Test failed

> /execute if block 158 113 158 waystones:waystone
Test failed

> /execute if block 158 113 158 minecraft:air
Test passed

> /execute if block 158 113 158 minecraft:oak_door[half=upper]
Test failed

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 476 138 164 waystones:sandy_waystone
Test failed

> /execute if block 476 138 164 minecraft:air
Test passed

> /execute if block 476 138 164 minecraft:lodestone
Test failed

> /execute if block 476 138 164 minecraft:oak_door[half=lower]
Test failed

> /execute if block 476 139 164 waystones:sandy_waystone
Test failed

> /execute if block 476 139 164 minecraft:air
Test passed

> /execute if block 476 139 164 minecraft:oak_door[half=upper]
Test failed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 797 114 163 waystones:mossy_waystone
Test failed

> /execute if block 797 114 163 minecraft:air
Test passed

> /execute if block 797 114 163 minecraft:lodestone
Test failed

> /execute if block 797 114 163 minecraft:oak_door[half=lower]
Test failed

> /execute if block 797 115 163 waystones:mossy_waystone
Test failed

> /execute if block 797 115 163 minecraft:air
Test passed

> /execute if block 797 115 163 minecraft:oak_door[half=upper]
Test failed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /datapack list enabled
There are 7 data pack(s) enabled: [vanilla (built-in)], [fabric (Fabric mod)], [balm (Fabric mod)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)], [file/no-waystones-1.21.zip (world)]

> /stop
Stopping the server
```
Region-file scan, spots found (all blocks within 40 of each tower start):
```
regular blocks scanned: 2519424
   154 112 158 minecraft:chest[facing=east,type=single,waterlogged=false]
   180 47 169 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 170 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 173 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 48 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 49 169 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   180 49 170 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   181 47 168 minecraft:chest[facing=south,type=single,waterlogged=true]
desert blocks scanned: 2519424
   476 138 168 minecraft:chest[facing=north,type=single,waterlogged=false]
jungle blocks scanned: 2519424
   797 114 167 minecraft:chest[facing=north,type=single,waterlogged=false]
   823 -29 160 minecraft:chest[facing=east,type=single,waterlogged=false]
   828 -29 157 minecraft:chest[facing=south,type=single,waterlogged=false]
```
Comparison with case A (x/z +-12 around the waystone, y from -60 to +20; non-air count per layer):
```
regular: 2 differing positions (50625 blocks compared)
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  F=minecraft:air
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  F=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=112 A=36 F=35, y=113 A=5 F=4
desert: 2 differing positions (50625 blocks compared)
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  F=minecraft:air
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  F=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=138 A=39 F=38, y=139 A=8 F=7
jungle: 2 differing positions (50625 blocks compared)
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  F=minecraft:air
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  F=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=114 A=48 F=47, y=115 A=6 F=5
```
Log check, WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:
```
[08:03:49] [ForkJoinPool-1-worker-3/WARN]: Mod totw_modded uses the version fabric-1.21-1.0.12 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
`grep -c 'replacementBlock "' logs/latest.log` = 0. Crash reports: none. Server stopped with /stop, exit code 0.

## Case G: waystones = false, replacementBlock = "minecraft:oak_door"

Expected: report lower/upper and facing  
Result: **PASS**

Config file used (`config/totw_modded-common.toml`, only non-comment lines shown):
```toml
waystones = false
replacementBlock = "minecraft:oak_door"
```

Commands and outputs (server console via RCON, fresh world, seed 12345):
```
> /forceload add 104 104 216 216
Marked 64 chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded

> /forceload add 424 104 536 216
Marked 64 chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded

> /forceload add 744 104 856 216
Marked 64 chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /execute if block 158 112 158 waystones:waystone
Test failed

> /execute if block 158 112 158 minecraft:air
Test failed

> /execute if block 158 112 158 minecraft:lodestone
Test failed

> /execute if block 158 112 158 minecraft:oak_door[half=lower]
Test passed

> /execute if block 158 113 158 waystones:waystone
Test failed

> /execute if block 158 113 158 minecraft:air
Test failed

> /execute if block 158 113 158 minecraft:oak_door[half=upper]
Test passed

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 476 138 164 waystones:sandy_waystone
Test failed

> /execute if block 476 138 164 minecraft:air
Test failed

> /execute if block 476 138 164 minecraft:lodestone
Test failed

> /execute if block 476 138 164 minecraft:oak_door[half=lower]
Test passed

> /execute if block 476 139 164 waystones:sandy_waystone
Test failed

> /execute if block 476 139 164 minecraft:air
Test failed

> /execute if block 476 139 164 minecraft:oak_door[half=upper]
Test passed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 797 114 163 waystones:mossy_waystone
Test failed

> /execute if block 797 114 163 minecraft:air
Test failed

> /execute if block 797 114 163 minecraft:lodestone
Test failed

> /execute if block 797 114 163 minecraft:oak_door[half=lower]
Test passed

> /execute if block 797 115 163 waystones:mossy_waystone
Test failed

> /execute if block 797 115 163 minecraft:air
Test failed

> /execute if block 797 115 163 minecraft:oak_door[half=upper]
Test passed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /datapack list enabled
There are 6 data pack(s) enabled: [vanilla (built-in)], [fabric (Fabric mod)], [balm (Fabric mod)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]

> /stop
Stopping the server
```
Region-file scan, spots found (all blocks within 40 of each tower start):
```
regular blocks scanned: 2519424
   154 112 158 minecraft:chest[facing=east,type=single,waterlogged=false]
   158 112 158 minecraft:oak_door[facing=east,half=lower,hinge=left,open=false,powered=false]
   158 113 158 minecraft:oak_door[facing=east,half=upper,hinge=left,open=false,powered=false]
   180 47 169 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 170 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 173 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 48 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 49 169 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   180 49 170 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   181 47 168 minecraft:chest[facing=south,type=single,waterlogged=true]
desert blocks scanned: 2519424
   476 138 164 minecraft:oak_door[facing=south,half=lower,hinge=left,open=false,powered=false]
   476 138 168 minecraft:chest[facing=north,type=single,waterlogged=false]
   476 139 164 minecraft:oak_door[facing=south,half=upper,hinge=left,open=false,powered=false]
jungle blocks scanned: 2519424
   797 114 163 minecraft:oak_door[facing=north,half=lower,hinge=left,open=false,powered=false]
   797 114 167 minecraft:chest[facing=north,type=single,waterlogged=false]
   797 115 163 minecraft:oak_door[facing=north,half=upper,hinge=left,open=false,powered=false]
   823 -29 160 minecraft:chest[facing=east,type=single,waterlogged=false]
   828 -29 157 minecraft:chest[facing=south,type=single,waterlogged=false]
```
Comparison with case A (x/z +-12 around the waystone, y from -60 to +20; non-air count per layer):
```
regular: 2 differing positions (50625 blocks compared)
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=east,half=lower,hinge=left,open=false,powered=false]
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=east,half=upper,hinge=left,open=false,powered=false]
   non-air per layer: 68 layers compared, layers that differ: none
desert: 2 differing positions (50625 blocks compared)
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=south,half=lower,hinge=left,open=false,powered=false]
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=south,half=upper,hinge=left,open=false,powered=false]
   non-air per layer: 68 layers compared, layers that differ: none
jungle: 2 differing positions (50625 blocks compared)
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=north,half=lower,hinge=left,open=false,powered=false]
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=north,half=upper,hinge=left,open=false,powered=false]
   non-air per layer: 68 layers compared, layers that differ: none
```
Log check, WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:
```
[08:05:04] [ForkJoinPool-1-worker-3/WARN]: Mod totw_modded uses the version fabric-1.21-1.0.12 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
`grep -c 'replacementBlock "' logs/latest.log` = 0. Crash reports: none. Server stopped with /stop, exit code 0.

