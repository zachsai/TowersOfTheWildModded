# Waystone TOML config: 26.1.2-fabric verification

- Feature branch: feat/waystone-toml-26.1.2-fabric
- Commit: b2195313a0e50a08f6fceafa0fdcf63be5097dca (on top of origin/26.1.2-fabric 4d640f39b6275cb7b47a6253a54971d73d476c39)
- mod_version: 1.1.2 -> 1.1.3 (gradle.properties)
- Jar (unrenamed, as Gradle produced it in build/libs): totw_modded-fabric-26.1.2-1.1.3.jar
- Size: 300137 bytes
- sha256: bd7f062a4a05ea81cd2498dbcb54295a6592d2bd78a6a5194538a95206d1263e
- Build: `./gradlew clean build --no-daemon` with JDK 25 (/opt/jdk-25.0.5.1+2, OpenJDK 25.0.5.1), Gradle wrapper of the branch, Fabric Loom 1.17.21, Fabric Loader 0.19.3, Fabric API (compile) 0.155.2+26.1.2 (unchanged). BUILD SUCCESSFUL.
- Minecraft 26.x is unobfuscated, so Loom has no remapJar step here: the `jar` task output in build/libs is the release jar (the other file there is -sources).

## Jar contents check
```
$ unzip -l totw_modded-fabric-26.1.2-1.1.3.jar | grep -E 'config/|worldgen/Waystone|processor_list|tags/block|LICENSE'
        0  1980-02-01 00:00   net/celsiusqc/totw_modded/config/
     7232  1980-02-01 00:00   net/celsiusqc/totw_modded/config/TotwConfig.class
     8938  1980-02-01 00:00   net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class
        0  1980-02-01 00:00   data/totw_modded/tags/block/
     1354  1980-02-01 00:00   data/totw_modded/tags/block/tower_waystones.json
        0  1980-02-01 00:00   data/totw_modded/worldgen/processor_list/
      110  1980-02-01 00:00   data/totw_modded/worldgen/processor_list/waystone_swap.json
      319  1980-02-01 00:00   LICENSE_totw_modded
$ unzip -l totw_modded-fabric-26.1.2-1.1.3.jar | grep -c 'template_pool/.*json'
38
$ unzip -l totw_modded-fabric-26.1.2-1.1.3.jar | grep -ciE 'toml|nightconfig|tomlj|jackson|cloth|META-INF/jars'
0
$ unzip -p totw_modded-fabric-26.1.2-1.1.3.jar fabric.mod.json | grep -E '"version"|"license"|depends' -A0
	"version": "fabric-26.1.2-1.1.3",
	"license": "All Rights Reserved",
$ unzip -p totw_modded-fabric-26.1.2-1.1.3.jar fabric.mod.json  (depends block)
	"depends": {
		"fabricloader": ">=0.19.3",
		"minecraft": "~26.1.2",
		"java": ">=25",
		"fabric-api": "*"
	}
```

## How the config works on Fabric
- No new dependency: build.gradle and fabric.mod.json "depends" are unchanged. No TOML library, nothing shaded, no META-INF/jars/ (jar-in-jar).
- net.celsiusqc.totw_modded.config.TotwConfig: small hand-written reader (blank lines, # comments incl. trailing ones outside quotes, key = value with any spacing, true/false, "double" or 'single' quoted strings; [section] headers and unknown keys ignored; a bad value uses the default with one warning naming the key; an existing file is never rewritten). Same public methods as the reference: keepWaystones(), replacementState(), clearCache(); plus load().
- File: FabricLoader.getConfigDir()/totw_modded-common.toml, read once in onInitialize. Missing file -> created with the exact default text (UTF-8, \n), then defaults. If it cannot be created or read -> one warning, defaults, no crash.
- replacementBlock is resolved lazily through BuiltInRegistries.BLOCK the first time the processor needs it, cached, and the cache is cleared on Fabric API ServerLifecycleEvents.SERVER_STARTING, so a bad id warns once per server start (never per tower).
- Processor totw_modded:waystone_config (net.celsiusqc.totw_modded.worldgen.WaystoneConfigProcessor), same logic as the NeoForge reference, registered with Registry.register on BuiltInRegistries.STRUCTURE_PROCESSOR in onInitialize.

## API differences handled
- Compared with the NeoForge 26.1.2 reference: ModConfigSpec replaced by the hand-written reader (same file name, keys, defaults and comment text; the default text is written byte for byte).
- NeoForge DeferredRegister replaced by Registry.register(BuiltInRegistries.STRUCTURE_PROCESSOR, totw_modded:waystone_config, () -> CODEC) in onInitialize. On 26.1.2 StructureProcessor is still an abstract class and StructureProcessorType is a functional interface returning a MapCodec.
- NeoForge ServerAboutToStartEvent replaced by Fabric API ServerLifecycleEvents.SERVER_STARTING (clears the cached block; it is resolved lazily on first use).
- Processor ported from the 26.1.2 reference (its facing copy uses EnumProperty<Direction>). The reference's NeoForge-only BlockTags.create(...) is replaced by vanilla TagKey.create(Registries.BLOCK, ...) (same tag). javax.annotation.Nullable dropped; the mod's slf4j LOGGER is used for warnings.
- Tag path data/totw_modded/tags/block/. Tag entries copied from origin/26.1.2-neoforge: 13 ids, including the Waystones 26.x renamed ids (andesite_waystone, mossy_andesite_waystone, sandstone_waystone, ...), all required: false. The templates still say waystones:waystone / sandy_waystone / mossy_waystone; Waystones 26.1.2 places them as andesite_waystone / sandstone_waystone / mossy_andesite_waystone, which the tag covers (case A shows execute if block ... #totw_modded:tower_waystones passing on both halves).

## Template pools
```
Before (origin/26.1.2-fabric):
     38 "processors": "minecraft:empty"
files: 38
After (HEAD):
     38 "processors": "totw_modded:waystone_swap"
pool files changed: 38
```
No element used a processor list other than minecraft:empty.

## License
- Before: LICENSE = CC0 1.0 Universal text; fabric.mod.json "license": "All Rights Reserved" (already; only LICENSE disagreed); no CREDITS.md.
- After: LICENSE = exact text of origin/26.4-fabric:LICENSE (All Rights Reserved, points to CREDITS.md); fabric.mod.json "license": "All Rights Reserved"; CREDITS.md added from origin/26.4-fabric:CREDITS.md (Towers of the Wild: Reworked MIT notice). No other license file existed, so nothing was removed. The jar ships LICENSE as LICENSE_totw_modded (existing build.gradle rule).

## Changed files
```
A	CREDITS.md
M	LICENSE
M	gradle.properties
A	optional-datapacks/README.md
A	optional-datapacks/no-waystones/data/totw_modded/worldgen/processor_list/waystone_swap.json
A	optional-datapacks/no-waystones/pack.mcmeta
M	src/main/java/net/celsiusqc/totw_modded/TowersOfTheWildModded.java
A	src/main/java/net/celsiusqc/totw_modded/config/TotwConfig.java
A	src/main/java/net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.java
A	src/main/resources/data/totw_modded/tags/block/tower_waystones.json
A	src/main/resources/data/totw_modded/worldgen/processor_list/waystone_swap.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/aether/aether_skyroot_1.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/aether/aether_skyroot_2.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/badlands/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/badlands/top.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/derelict/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/derelict/top.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/derelict_grass/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/derelict_grass/top.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/desert/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/desert/top.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/end/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/end/top.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/everbright/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/everbright/top.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/everdawn/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/everdawn/top.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/glacio/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/ice/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/ice/top.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/jungle/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/jungle/top.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/mars/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/mercury/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/moon/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/nether/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/ocean/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/ocean/top.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/ocean_warm/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/ocean_warm/top.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/ratlantis/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/ratlantis/top.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/regular/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/regular/top.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/tw_canopy/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/tw_canopy/top.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/tw_mangrove/bottom.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/tw_mangrove/top.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/venus/bottom.json
```

## no-waystones datapack
- Minecraft 26.1.2 server jar version.json: data_major 101, data_minor 1 -> pack.mcmeta "min_format": [101, 1], "max_format": [101, 1] (same as the NeoForge 26.1.2 reference). Zipped as no-waystones-26.1.2.zip (pack.mcmeta + data/ at the zip root). Block-state JSON style: {"Name": "minecraft:air"} output_state, same as the NeoForge reference for this version.

## Server used (real Fabric dedicated server, built release jar)
- meta.fabricmc.net is blocked by this environment's network policy (HTTP 403 from the proxy), so the fabric-server-launch jar / installer could not be fetched. Instead the server was started exactly the way that launcher does it: Fabric Loader 0.19.3 and its server libraries (asm 9.10.1 x5, sponge-mixin 0.17.3+mixin.0.8.7, list from fabric-installer.json inside the loader jar) downloaded from maven.fabricmc.net, plus the official Mojang server.jar (sha1 97ccd4c0ed3f81bbb7bfacddd1090b0c56f9bc51, matches piston-meta for 26.1.2), launched with `java -Dfabric.gameJarPath=server.jar -cp <libraries> net.fabricmc.loader.impl.launch.knot.KnotServer nogui`. This is a production server (not the Loom dev classpath, not runServer) loading the built release jar from mods/.
- mods/: the built jar, Fabric API 0.155.5+26.1.2 (Modrinth, newest for 26.1.2) and the Waystones jars listed below.
- server.properties: online-mode=false, level-seed=12345, enable-rcon=true (127.0.0.1:25575), eula=true, nogui. Fresh world (world/ removed inside the temp server dir) and a fresh JVM for every case; stopped with the stop command over RCON.
- Commands per case: forceload add 112 112 208 208 / 432 112 528 208 / 752 112 848 208, place structure totw_modded:regular 160 100 160, totw_modded:desert 480 100 160, totw_modded:jungle 800 100 160, then execute if block checks, save-all flush, stop.

## Waystones
Real Waystones used (downloaded only into the temp server folder from Modrinth's CDN, never committed): waystones-fabric-26.1.2-26.1.2.19.jar (Waystones 26.1.2.19+fabric-26.1.2) plus its required dependencies read from its Modrinth version entry: Balm balm-fabric-26.1.2-26.1.2.16.jar (newest Balm for 26.1.2 fabric), Shogi shogi-fabric-26.1.2-26.1.2.12.jar (newest for 26.1.2 fabric), and Fabric API. Nothing from Waystones is compiled against or copied; matching is only by block id in the tag.

## Positions (found by scanning the saved region files after case A)
```
regular_chest 154 112 158
regular_ws_lower 158 112 158
regular_ws_upper 158 113 158
desert_chest 476 138 168
desert_ws_lower 476 138 164
desert_ws_upper 476 139 164
jungle_chest 797 114 167
jungle_ws_lower 797 114 163
jungle_ws_upper 797 115 163
```
Real Waystones blocks were found at the waystone spots in case A (see case A). The waystone spot is the template centre, 4 blocks from the tower chest (read from the tower top templates: waystone at [5,19,5]/[6,19,6], chest at +4 x facing west; rotated with the placed chest's facing).

## Generated config (case A, freshly created file)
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
`cmp` against the reference sample (origin/verify/waystone-toml-26.1.2-neoforge-results:sample-totw_modded-common.toml): identical (no output)

## Case A: missing config file, defaults
Expected: file created identical to the reference sample; towers place; both waystone halves are Waystones blocks (in #totw_modded:tower_waystones); tower chest present; no new WARN/ERROR from the mod

Config used (config/totw_modded-common.toml):
```toml
(no file before start)
```
Server start: `java -Xmx4G -Dfabric.gameJarPath=server.jar -cp libraries/asm-9.10.1.jar:libraries/asm-analysis-9.10.1.jar:libraries/asm-commons-9.10.1.jar:libraries/asm-tree-9.10.1.jar:libraries/asm-util-9.10.1.jar:libraries/fabric-loader-0.19.3.jar:libraries/sponge-mixin-0.17.3+mixin.0.8.7.jar: net.fabricmc.loader.impl.launch.knot.KnotServer nogui`

RCON commands and outputs:
```
> /datapack list
There are 5 data pack(s) enabled: [vanilla (built-in)], [balm (Fabric mod)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]There are no more data packs available

> /forceload add 112 112 208 208
Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded

> /forceload add 432 112 528 208
Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded

> /forceload add 752 112 848 208
Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 158 112 158 #totw_modded:tower_waystones
Test passed

> /execute if block 158 113 158 #totw_modded:tower_waystones
Test passed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 476 138 164 #totw_modded:tower_waystones
Test passed

> /execute if block 476 139 164 #totw_modded:tower_waystones
Test passed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /execute if block 797 114 163 #totw_modded:tower_waystones
Test passed

> /execute if block 797 115 163 #totw_modded:tower_waystones
Test passed

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /stop
Stopping the server
```
Blocks at the spots (region-file scan after stop):
```
regular_chest	154	112	158	minecraft:chest[facing=east,type=single,waterlogged=false]
regular_ws_lower	158	112	158	waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]
regular_ws_upper	158	113	158	waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]
desert_chest	476	138	168	minecraft:chest[facing=north,type=single,waterlogged=false]
desert_ws_lower	476	138	164	waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]
desert_ws_upper	476	139	164	waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]
jungle_chest	797	114	167	minecraft:chest[facing=north,type=single,waterlogged=false]
jungle_ws_lower	797	114	163	waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]
jungle_ws_upper	797	115	163	waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]
```
Case A config check:
```
$ cmp config/totw_modded-common.toml sample-totw_modded-common.toml
(no output: identical)
```
Log lines (WARN/ERROR mentioning totw/waystone/replacementBlock):
```
[09:14:18] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-26.1.2-1.1.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
Result: **PASS**

## Case B: waystones = false, replacementBlock = "minecraft:air"
Expected: both halves air, chest still there, nothing else changed

Config used (config/totw_modded-common.toml):
```toml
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
replacementBlock = "minecraft:air"
```
Server start: `java -Xmx4G -Dfabric.gameJarPath=server.jar -cp libraries/asm-9.10.1.jar:libraries/asm-analysis-9.10.1.jar:libraries/asm-commons-9.10.1.jar:libraries/asm-tree-9.10.1.jar:libraries/asm-util-9.10.1.jar:libraries/fabric-loader-0.19.3.jar:libraries/sponge-mixin-0.17.3+mixin.0.8.7.jar: net.fabricmc.loader.impl.launch.knot.KnotServer nogui`

RCON commands and outputs:
```
> /datapack list
There are 5 data pack(s) enabled: [vanilla (built-in)], [balm (Fabric mod)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]There are no more data packs available

> /forceload add 112 112 208 208
Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded

> /forceload add 432 112 528 208
Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded

> /forceload add 752 112 848 208
Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 158 112 158 minecraft:air
Test passed

> /execute if block 158 113 158 minecraft:air
Test passed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 476 138 164 minecraft:air
Test passed

> /execute if block 476 139 164 minecraft:air
Test passed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /execute if block 797 114 163 minecraft:air
Test passed

> /execute if block 797 115 163 minecraft:air
Test passed

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /stop
Stopping the server
```
Blocks at the spots (region-file scan after stop):
```
regular_chest	154	112	158	minecraft:chest[facing=east,type=single,waterlogged=false]
regular_ws_lower	158	112	158	minecraft:air
regular_ws_upper	158	113	158	minecraft:air
desert_chest	476	138	168	minecraft:chest[facing=north,type=single,waterlogged=false]
desert_ws_lower	476	138	164	minecraft:air
desert_ws_upper	476	139	164	minecraft:air
jungle_chest	797	114	167	minecraft:chest[facing=north,type=single,waterlogged=false]
jungle_ws_lower	797	114	163	minecraft:air
jungle_ws_upper	797	115	163	minecraft:air
```
Tower footprint compared with case A (13x13 around the waystone spot, chest-60 to chest+20; block names, ignoring leaf distance etc.):
```
desert tower footprint: 13689 blocks compared, 31 with a different block
   476,87,170  minecraft:air -> minecraft:brown_mushroom
   476,138,164  waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:air
   476,139,164  waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
   479,87,169  minecraft:air -> minecraft:brown_mushroom
   480,89,168  minecraft:spruce_leaves[distance=5,persistent=false,waterlogged=false] -> minecraft:air
   480,89,169  minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false] -> minecraft:air
   480,89,170  minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false] -> minecraft:air
   481,89,167  minecraft:spruce_leaves[distance=5,persistent=false,waterlogged=false] -> minecraft:air
   481,89,168  minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false] -> minecraft:air
   481,89,169  minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false] -> minecraft:air
   481,89,170  minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false] -> minecraft:air
   481,90,169  minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false] -> minecraft:air
   481,90,170  minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false] -> minecraft:air
   481,92,169  minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false] -> minecraft:air
   481,92,170  minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false] -> minecraft:air
   482,87,170  minecraft:brown_mushroom -> minecraft:air
   482,88,164  minecraft:air -> minecraft:fern
   482,88,170  minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false] -> minecraft:air
   482,89,167  minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false] -> minecraft:air
   482,89,168  minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false] -> minecraft:air
   482,89,169  minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false] -> minecraft:air
   482,89,170  minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false] -> minecraft:air
   482,90,168  minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false] -> minecraft:air
   482,90,169  minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false] -> minecraft:air
   482,90,170  minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false] -> minecraft:air
   482,91,170  minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false] -> minecraft:air
   482,92,168  minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false] -> minecraft:air
   482,92,169  minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false] -> minecraft:air
   482,92,170  minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false] -> minecraft:air
   482,93,170  minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false] -> minecraft:air
   482,95,170  minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false] -> minecraft:air
jungle tower footprint: 13689 blocks compared, 3 with a different block
   792,60,162  minecraft:powder_snow -> minecraft:water[level=8]
   797,114,163  waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:air
   797,115,163  waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
regular tower footprint: 13689 blocks compared, 4 with a different block
   153,56,160  minecraft:kelp[age=20] -> minecraft:kelp_plant
   153,57,160  minecraft:water[level=0] -> minecraft:kelp[age=21]
   158,112,158  waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:air
   158,113,158  waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
```
Log lines (WARN/ERROR mentioning totw/waystone/replacementBlock):
```
[09:14:54] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-26.1.2-1.1.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
Result: **PASS**

## Case C: waystones = false, replacementBlock = "minecraft:lodestone"
Expected: lower spot lodestone, upper spot air, chest still there

Config used (config/totw_modded-common.toml):
```toml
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
replacementBlock = "minecraft:lodestone"
```
Server start: `java -Xmx4G -Dfabric.gameJarPath=server.jar -cp libraries/asm-9.10.1.jar:libraries/asm-analysis-9.10.1.jar:libraries/asm-commons-9.10.1.jar:libraries/asm-tree-9.10.1.jar:libraries/asm-util-9.10.1.jar:libraries/fabric-loader-0.19.3.jar:libraries/sponge-mixin-0.17.3+mixin.0.8.7.jar: net.fabricmc.loader.impl.launch.knot.KnotServer nogui`

RCON commands and outputs:
```
> /datapack list
There are 5 data pack(s) enabled: [vanilla (built-in)], [balm (Fabric mod)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]There are no more data packs available

> /forceload add 112 112 208 208
Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded

> /forceload add 432 112 528 208
Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded

> /forceload add 752 112 848 208
Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 158 112 158 minecraft:lodestone
Test passed

> /execute if block 158 113 158 minecraft:air
Test passed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 476 138 164 minecraft:lodestone
Test passed

> /execute if block 476 139 164 minecraft:air
Test passed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /execute if block 797 114 163 minecraft:lodestone
Test passed

> /execute if block 797 115 163 minecraft:air
Test passed

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /stop
Stopping the server
```
Blocks at the spots (region-file scan after stop):
```
regular_chest	154	112	158	minecraft:chest[facing=east,type=single,waterlogged=false]
regular_ws_lower	158	112	158	minecraft:lodestone
regular_ws_upper	158	113	158	minecraft:air
desert_chest	476	138	168	minecraft:chest[facing=north,type=single,waterlogged=false]
desert_ws_lower	476	138	164	minecraft:lodestone
desert_ws_upper	476	139	164	minecraft:air
jungle_chest	797	114	167	minecraft:chest[facing=north,type=single,waterlogged=false]
jungle_ws_lower	797	114	163	minecraft:lodestone
jungle_ws_upper	797	115	163	minecraft:air
```
Tower footprint compared with case A (13x13 around the waystone spot, chest-60 to chest+20; block names, ignoring leaf distance etc.):
```
desert tower footprint: 13689 blocks compared, 2 with a different block
   476,138,164  waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:lodestone
   476,139,164  waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
jungle tower footprint: 13689 blocks compared, 2 with a different block
   797,114,163  waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:lodestone
   797,115,163  waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
regular tower footprint: 13689 blocks compared, 2 with a different block
   158,112,158  waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:lodestone
   158,113,158  waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
```
Log lines (WARN/ERROR mentioning totw/waystone/replacementBlock):
```
[09:15:32] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-26.1.2-1.1.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
Result: **PASS**

## Case D: waystones = false, replacementBlock = "minecraft:not_a_real_block"
Expected: boots, towers place, waystone spots air, exactly one warning line, no crash

Config used (config/totw_modded-common.toml):
```toml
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
replacementBlock = "minecraft:not_a_real_block"
```
Server start: `java -Xmx4G -Dfabric.gameJarPath=server.jar -cp libraries/asm-9.10.1.jar:libraries/asm-analysis-9.10.1.jar:libraries/asm-commons-9.10.1.jar:libraries/asm-tree-9.10.1.jar:libraries/asm-util-9.10.1.jar:libraries/fabric-loader-0.19.3.jar:libraries/sponge-mixin-0.17.3+mixin.0.8.7.jar: net.fabricmc.loader.impl.launch.knot.KnotServer nogui`

RCON commands and outputs:
```
> /datapack list
There are 5 data pack(s) enabled: [vanilla (built-in)], [balm (Fabric mod)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]There are no more data packs available

> /forceload add 112 112 208 208
Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded

> /forceload add 432 112 528 208
Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded

> /forceload add 752 112 848 208
Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 158 112 158 minecraft:air
Test passed

> /execute if block 158 113 158 minecraft:air
Test passed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 476 138 164 minecraft:air
Test passed

> /execute if block 476 139 164 minecraft:air
Test passed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /execute if block 797 114 163 minecraft:air
Test passed

> /execute if block 797 115 163 minecraft:air
Test passed

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /stop
Stopping the server
```
Blocks at the spots (region-file scan after stop):
```
regular_chest	154	112	158	minecraft:chest[facing=east,type=single,waterlogged=false]
regular_ws_lower	158	112	158	minecraft:air
regular_ws_upper	158	113	158	minecraft:air
desert_chest	476	138	168	minecraft:chest[facing=north,type=single,waterlogged=false]
desert_ws_lower	476	138	164	minecraft:air
desert_ws_upper	476	139	164	minecraft:air
jungle_chest	797	114	167	minecraft:chest[facing=north,type=single,waterlogged=false]
jungle_ws_lower	797	114	163	minecraft:air
jungle_ws_upper	797	115	163	minecraft:air
```
Tower footprint compared with case A (13x13 around the waystone spot, chest-60 to chest+20; block names, ignoring leaf distance etc.):
```
desert tower footprint: 13689 blocks compared, 2 with a different block
   476,138,164  waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:air
   476,139,164  waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
jungle tower footprint: 13689 blocks compared, 3 with a different block
   792,60,162  minecraft:powder_snow -> minecraft:water[level=8]
   797,114,163  waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:air
   797,115,163  waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
regular tower footprint: 13689 blocks compared, 2 with a different block
   158,112,158  waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:air
   158,113,158  waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
```
Warning count:
```
$ grep -c 'replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id' logs/latest.log
1
$ grep -ciE 'exception|crash' (lines mentioning totw_modded)
0
```
Log lines (WARN/ERROR mentioning totw/waystone/replacementBlock):
```
[09:16:11] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-26.1.2-1.1.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
[09:16:39] [Server thread/WARN]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
```
Result: **PASS**

## Case E: Forge-written file with waystones = false and replacementBlock = "minecraft:lodestone" # test
Expected: same as C

Config used (config/totw_modded-common.toml):
```toml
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
```
Server start: `java -Xmx4G -Dfabric.gameJarPath=server.jar -cp libraries/asm-9.10.1.jar:libraries/asm-analysis-9.10.1.jar:libraries/asm-commons-9.10.1.jar:libraries/asm-tree-9.10.1.jar:libraries/asm-util-9.10.1.jar:libraries/fabric-loader-0.19.3.jar:libraries/sponge-mixin-0.17.3+mixin.0.8.7.jar: net.fabricmc.loader.impl.launch.knot.KnotServer nogui`

RCON commands and outputs:
```
> /datapack list
There are 5 data pack(s) enabled: [vanilla (built-in)], [balm (Fabric mod)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]There are no more data packs available

> /forceload add 112 112 208 208
Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded

> /forceload add 432 112 528 208
Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded

> /forceload add 752 112 848 208
Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 158 112 158 minecraft:lodestone
Test passed

> /execute if block 158 113 158 minecraft:air
Test passed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 476 138 164 minecraft:lodestone
Test passed

> /execute if block 476 139 164 minecraft:air
Test passed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /execute if block 797 114 163 minecraft:lodestone
Test passed

> /execute if block 797 115 163 minecraft:air
Test passed

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /stop
Stopping the server
```
Blocks at the spots (region-file scan after stop):
```
regular_chest	154	112	158	minecraft:chest[facing=east,type=single,waterlogged=false]
regular_ws_lower	158	112	158	minecraft:lodestone
regular_ws_upper	158	113	158	minecraft:air
desert_chest	476	138	168	minecraft:chest[facing=north,type=single,waterlogged=false]
desert_ws_lower	476	138	164	minecraft:lodestone
desert_ws_upper	476	139	164	minecraft:air
jungle_chest	797	114	167	minecraft:chest[facing=north,type=single,waterlogged=false]
jungle_ws_lower	797	114	163	minecraft:lodestone
jungle_ws_upper	797	115	163	minecraft:air
```
Tower footprint compared with case A (13x13 around the waystone spot, chest-60 to chest+20; block names, ignoring leaf distance etc.):
```
desert tower footprint: 13689 blocks compared, 2 with a different block
   476,138,164  waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:lodestone
   476,139,164  waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
jungle tower footprint: 13689 blocks compared, 2 with a different block
   797,114,163  waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:lodestone
   797,115,163  waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
regular tower footprint: 13689 blocks compared, 2 with a different block
   158,112,158  waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:lodestone
   158,113,158  waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
```
Log lines (WARN/ERROR mentioning totw/waystone/replacementBlock):
```
[09:16:45] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-26.1.2-1.1.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
Result: **PASS**

## Case F: default config + no-waystones datapack zip in world/datapacks
Expected: waystone spots air

Config used (config/totw_modded-common.toml):
```toml
(no file before start)
```
Server start: `java -Xmx4G -Dfabric.gameJarPath=server.jar -cp libraries/asm-9.10.1.jar:libraries/asm-analysis-9.10.1.jar:libraries/asm-commons-9.10.1.jar:libraries/asm-tree-9.10.1.jar:libraries/asm-util-9.10.1.jar:libraries/fabric-loader-0.19.3.jar:libraries/sponge-mixin-0.17.3+mixin.0.8.7.jar: net.fabricmc.loader.impl.launch.knot.KnotServer nogui`

RCON commands and outputs:
```
> /datapack list
There are 6 data pack(s) enabled: [vanilla (built-in)], [balm (Fabric mod)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)], [file/no-waystones-26.1.2.zip (world)]There are no more data packs available

> /forceload add 112 112 208 208
Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded

> /forceload add 432 112 528 208
Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded

> /forceload add 752 112 848 208
Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 158 112 158 minecraft:air
Test passed

> /execute if block 158 113 158 minecraft:air
Test passed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 476 138 164 minecraft:air
Test passed

> /execute if block 476 139 164 minecraft:air
Test passed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /execute if block 797 114 163 minecraft:air
Test passed

> /execute if block 797 115 163 minecraft:air
Test passed

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /stop
Stopping the server
```
Blocks at the spots (region-file scan after stop):
```
regular_chest	154	112	158	minecraft:chest[facing=east,type=single,waterlogged=false]
regular_ws_lower	158	112	158	minecraft:air
regular_ws_upper	158	113	158	minecraft:air
desert_chest	476	138	168	minecraft:chest[facing=north,type=single,waterlogged=false]
desert_ws_lower	476	138	164	minecraft:air
desert_ws_upper	476	139	164	minecraft:air
jungle_chest	797	114	167	minecraft:chest[facing=north,type=single,waterlogged=false]
jungle_ws_lower	797	114	163	minecraft:air
jungle_ws_upper	797	115	163	minecraft:air
```
Tower footprint compared with case A (13x13 around the waystone spot, chest-60 to chest+20; block names, ignoring leaf distance etc.):
```
desert tower footprint: 13689 blocks compared, 2 with a different block
   476,138,164  waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:air
   476,139,164  waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
jungle tower footprint: 13689 blocks compared, 2 with a different block
   797,114,163  waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:air
   797,115,163  waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
regular tower footprint: 13689 blocks compared, 2 with a different block
   158,112,158  waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:air
   158,113,158  waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
```
Log lines (WARN/ERROR mentioning totw/waystone/replacementBlock):
```
[09:17:23] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-26.1.2-1.1.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
Result: **PASS**

## Case G: waystones = false, replacementBlock = "minecraft:oak_door"
Expected: report: lower/upper door halves, facing copied from the waystone

Config used (config/totw_modded-common.toml):
```toml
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
replacementBlock = "minecraft:oak_door"
```
Server start: `java -Xmx4G -Dfabric.gameJarPath=server.jar -cp libraries/asm-9.10.1.jar:libraries/asm-analysis-9.10.1.jar:libraries/asm-commons-9.10.1.jar:libraries/asm-tree-9.10.1.jar:libraries/asm-util-9.10.1.jar:libraries/fabric-loader-0.19.3.jar:libraries/sponge-mixin-0.17.3+mixin.0.8.7.jar: net.fabricmc.loader.impl.launch.knot.KnotServer nogui`

RCON commands and outputs:
```
> /datapack list
There are 5 data pack(s) enabled: [vanilla (built-in)], [balm (Fabric mod)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]There are no more data packs available

> /forceload add 112 112 208 208
Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded

> /forceload add 432 112 528 208
Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded

> /forceload add 752 112 848 208
Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 158 112 158 minecraft:oak_door[half=lower]
Test passed

> /execute if block 158 113 158 minecraft:oak_door[half=upper]
Test passed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 476 138 164 minecraft:oak_door[half=lower]
Test passed

> /execute if block 476 139 164 minecraft:oak_door[half=upper]
Test passed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /execute if block 797 114 163 minecraft:oak_door[half=lower]
Test passed

> /execute if block 797 115 163 minecraft:oak_door[half=upper]
Test passed

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /stop
Stopping the server
```
Blocks at the spots (region-file scan after stop):
```
regular_chest	154	112	158	minecraft:chest[facing=east,type=single,waterlogged=false]
regular_ws_lower	158	112	158	minecraft:oak_door[facing=east,half=lower,hinge=left,open=false,powered=false]
regular_ws_upper	158	113	158	minecraft:oak_door[facing=east,half=upper,hinge=left,open=false,powered=false]
desert_chest	476	138	168	minecraft:chest[facing=north,type=single,waterlogged=false]
desert_ws_lower	476	138	164	minecraft:oak_door[facing=south,half=lower,hinge=left,open=false,powered=false]
desert_ws_upper	476	139	164	minecraft:oak_door[facing=south,half=upper,hinge=left,open=false,powered=false]
jungle_chest	797	114	167	minecraft:chest[facing=north,type=single,waterlogged=false]
jungle_ws_lower	797	114	163	minecraft:oak_door[facing=north,half=lower,hinge=left,open=false,powered=false]
jungle_ws_upper	797	115	163	minecraft:oak_door[facing=north,half=upper,hinge=left,open=false,powered=false]
```
Tower footprint compared with case A (13x13 around the waystone spot, chest-60 to chest+20; block names, ignoring leaf distance etc.):
```
desert tower footprint: 13689 blocks compared, 2 with a different block
   476,138,164  waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:oak_door[facing=south,half=lower,hinge=left,open=false,powered=false]
   476,139,164  waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:oak_door[facing=south,half=upper,hinge=left,open=false,powered=false]
jungle tower footprint: 13689 blocks compared, 3 with a different block
   792,60,162  minecraft:powder_snow -> minecraft:water[level=8]
   797,114,163  waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:oak_door[facing=north,half=lower,hinge=left,open=false,powered=false]
   797,115,163  waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:oak_door[facing=north,half=upper,hinge=left,open=false,powered=false]
regular tower footprint: 13689 blocks compared, 2 with a different block
   158,112,158  waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:oak_door[facing=east,half=lower,hinge=left,open=false,powered=false]
   158,113,158  waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:oak_door[facing=east,half=upper,hinge=left,open=false,powered=false]
```
Log lines (WARN/ERROR mentioning totw/waystone/replacementBlock):
```
[09:18:01] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-26.1.2-1.1.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
Result: **PASS**

## Case H: extra: [section] header, waystones=maybe with trailing comment, single-quoted replacementBlock, unknown key
Expected: one warning naming waystones, default true used (waystones kept), file not rewritten

Config used (config/totw_modded-common.toml):
```toml
[general]
  waystones=maybe   # not a boolean
replacementBlock   =   'minecraft:lodestone'
unknownKey = 5
```
Server start: `java -Xmx4G -Dfabric.gameJarPath=server.jar -cp libraries/asm-9.10.1.jar:libraries/asm-analysis-9.10.1.jar:libraries/asm-commons-9.10.1.jar:libraries/asm-tree-9.10.1.jar:libraries/asm-util-9.10.1.jar:libraries/fabric-loader-0.19.3.jar:libraries/sponge-mixin-0.17.3+mixin.0.8.7.jar: net.fabricmc.loader.impl.launch.knot.KnotServer nogui`

RCON commands and outputs:
```
> /datapack list
There are 5 data pack(s) enabled: [vanilla (built-in)], [balm (Fabric mod)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]There are no more data packs available

> /forceload add 112 112 208 208
Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded

> /forceload add 432 112 528 208
Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded

> /forceload add 752 112 848 208
Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /execute if block 158 112 158 #totw_modded:tower_waystones
Test passed

> /execute if block 476 138 164 #totw_modded:tower_waystones
Test passed

> /execute if block 797 114 163 #totw_modded:tower_waystones
Test passed

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /stop
Stopping the server
```
Blocks at the spots (region-file scan after stop):
```
regular_chest	154	112	158	minecraft:chest[facing=east,type=single,waterlogged=false]
regular_ws_lower	158	112	158	waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]
regular_ws_upper	158	113	158	waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]
desert_chest	476	138	168	minecraft:chest[facing=north,type=single,waterlogged=false]
desert_ws_lower	476	138	164	waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]
desert_ws_upper	476	139	164	waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]
jungle_chest	797	114	167	minecraft:chest[facing=north,type=single,waterlogged=false]
jungle_ws_lower	797	114	163	waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]
jungle_ws_upper	797	115	163	waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]
```
Checks:
```
$ grep "\[totw_modded\]" logs/latest.log
[09:18:53] [main/WARN]: [totw_modded] waystones = maybe in totw_modded-common.toml is not a valid value; using the default instead.
$ cmp <config used> config/totw_modded-common.toml   (after the server stopped)
(no output: identical, file not rewritten)
```
Log lines (WARN/ERROR mentioning totw/waystone/replacementBlock):
```
[09:18:46] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-26.1.2-1.1.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
[09:18:53] [main/WARN]: [totw_modded] waystones = maybe in totw_modded-common.toml is not a valid value; using the default instead.
```
Result: **PASS**

## Other observations
- Every case log contains one pre-existing loader WARN mentioning totw_modded: "Mod totw_modded uses the version fabric-26.1.2-1.1.3 which isn't compatible with Loader's extended semantic version format". It comes from the branch's existing version scheme (fabric-<mc>-<mod_version>, unchanged by this work; the 1.1.2 build logs the same). It is not from the config, processor or replacementBlock. No other WARN/ERROR mentions the mod.
- Outside the target spot, the footprint comparisons sometimes show a few vanilla terrain blocks differing between fresh worlds of the same seed (powder snow/water at y=60 under the jungle tower; kelp growing in water under the regular tower; in some runs spruce leaves/mushrooms of a tree next to the desert tower). On the 26.1-fabric check, running the identical case A config twice showed the same kind of difference (verify/waystone-toml-26.1-fabric-results), so it is worldgen/random-tick noise, not the config. No tower block other than the target spot changed in any case.
- Not tested: a read-only config folder (the test runs as root, which ignores file permissions). The code path catches the IOException, logs one warning and uses defaults.
- Case G: the door's facing in each tower equals the facing of the waystone it replaced (regular east, desert south, jungle north), lower half in the lower spot and upper half in the upper spot.

## Summary
| Case | Result | What |
|---|---|---|
| A | PASS | missing config file, defaults |
| B | PASS | waystones = false, replacementBlock = "minecraft:air" |
| C | PASS | waystones = false, replacementBlock = "minecraft:lodestone" |
| D | PASS | waystones = false, replacementBlock = "minecraft:not_a_real_block" |
| E | PASS | Forge-written file with waystones = false and replacementBlock = "minecraft:lodestone" # test |
| F | PASS | default config + no-waystones datapack zip in world/datapacks |
| G | PASS | waystones = false, replacementBlock = "minecraft:oak_door" |
| H | PASS | extra: [section] header, waystones=maybe with trailing comment, single-quoted replacementBlock, unknown key |

One line: A=PASS B=PASS C=PASS D=PASS E=PASS F=PASS G=PASS H=PASS
