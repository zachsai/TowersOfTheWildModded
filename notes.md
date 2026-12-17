# Results: TOML config for tower waystones on 1.21-forge

- Branch: `feat/waystone-toml-1.21-forge` (from `origin/1.21-forge` 09da20ec)
- Commit: `37b35992c56771a1f0de4db58da23b763d76b756`
- mod_version: `1.0.10` -> `1.0.11`
- Minecraft 1.21, Forge 51.0.18, Java 21 (OpenJDK 21.0.13)
- Jar: `totw_modded-forge-1.21-1.0.11.jar`, sha256 `3536f6905d2f6b60959b50dd1fa5b5e671e70bfb2911a4816fc2739386acdad8`
- Optional datapack: `no-waystones-1.21.zip` (pack_format 48, the 1.21 data pack format), sha256 `042aa414901ce9ef3fee9e394dd6d607ea7952026c19f4b38aed03631f8b96a7`
- Ported from `proto/waystone-swap-toml-1.20.1-forge` (e0d54342 + db2b6ef4). Option names, defaults, TOML comments and behaviour unchanged.

## Summary

| Case | Config | Lower spot | Upper spot | Chest | Result |
|---|---|---|---|---|---|
| A | defaults (file freshly generated) | waystone | waystone | yes | pass, all 3 towers |
| B | waystones=false, minecraft:air | air | air | yes | pass, only the 6 waystone blocks differ from A |
| C | waystones=false, minecraft:lodestone | lodestone | air | yes | pass |
| D | waystones=false, minecraft:not_a_real_block | air | air | yes | pass, booted, exactly 1 WARN, no crash |
| E | defaults + no-waystones datapack in the world | air | air | yes | pass, datapack still wins over the config |

Waystone block-entity data: `data get block` on the lower spot says "The target block is not a block entity" in B, C, D and E (nothing left behind).

## Real Waystones used (test only, not committed, not in this branch)

Downloaded from Modrinth only into `run/mods` for the test:
- `waystones-forge-1.21-21.0.6.jar` (Waystones 21.0.6+forge-1.21), sha256 `68ac4c07b193cd721c4bc839516f39c0b548a74fadc33acb8727e8abccf4b58f`
- `balm-forge-1.21-21.0.14-all.jar` (Balm 21.0.14+forge-1.21), sha256 `06e8b845d9989476b2cace198848fb716b9484d47a96f112a05a0aa7a7aa812a`

Why not the newest: the newest Waystones whose game_versions include 1.21 is 21.1.19+forge-1.21.1 (needs Balm >= 21.0.39, also only on 1.21.1). With Balm 21.0.39 both Waystones and Balm fail to load on this branch's Forge 51.0.18 (`NoSuchMethodError: FMLJavaModLoadingContext.getContainer()`, a method added in a later Forge 51 build). So I used the newest pair built for plain 1.21 that loads on 51.0.18: Waystones 21.0.6 + Balm 21.0.14. (The `NoSuchMethodException` for our own mod in that same run was the constructor issue below, fixed before any case was run.)

## Changed files

```
 gradle.properties                                  |   2 +-
 optional-datapacks/README.md                       |  30 ++++++
 .../worldgen/processor_list/waystone_swap.json     |  24 +++++
 optional-datapacks/no-waystones/pack.mcmeta        |   6 ++
 .../totw_modded/TowersOfTheWildModded.java         |  29 ++++++
 .../celsiusqc/totw_modded/config/TotwConfig.java   | 104 ++++++++++++++++++++
 .../worldgen/WaystoneConfigProcessor.java          | 109 +++++++++++++++++++++
 .../totw_modded/tags/block/tower_waystones.json    |  29 ++++++
 .../worldgen/processor_list/waystone_swap.json     |   7 ++
 47 files changed, 377 insertions(+), 39 deletions(-)
```

- `TowersOfTheWildModded.java`: registers the COMMON config and the processor type, clears the replacementBlock cache on config reload and at server start.
- `config/TotwConfig.java`: ForgeConfigSpec with `waystones` (default true) and `replacementBlock` (default "minecraft:air"), comments identical to 1.20.1.
- `worldgen/WaystoneConfigProcessor.java`: processor `totw_modded:waystone_config`.
- `data/totw_modded/tags/block/tower_waystones.json`: block tag (singular `block` folder for 1.21), all 6 Waystones blocks with `required: false`.
- `data/totw_modded/worldgen/processor_list/waystone_swap.json`: `{"processors": [{"processor_type": "totw_modded:waystone_config"}]}`.
- 38 template pool files: `"processors": "minecraft:empty"` -> `"processors": "totw_modded:waystone_swap"`.
- `optional-datapacks/` (README + no-waystones datapack, not in the jar). README path updated to `tags/block`.
- `gradle.properties`: mod_version 1.0.11.

## Template pools

Before: 38 elements with `"processors": "minecraft:empty"`, 0 with any other processor list. After: 0 with `minecraft:empty`, 38 with `totw_modded:waystone_swap`. Nothing left out. Files (each has one element):

```
aether/aether_skyroot_1.json
aether/aether_skyroot_2.json
badlands/bottom.json
badlands/top.json
derelict/bottom.json
derelict/top.json
derelict_grass/bottom.json
derelict_grass/top.json
desert/bottom.json
desert/top.json
end/bottom.json
end/top.json
everbright/bottom.json
everbright/top.json
everdawn/bottom.json
everdawn/top.json
glacio/bottom.json
ice/bottom.json
ice/top.json
jungle/bottom.json
jungle/top.json
mars/bottom.json
mercury/bottom.json
moon/bottom.json
nether/bottom.json
ocean/bottom.json
ocean/top.json
ocean_warm/bottom.json
ocean_warm/top.json
ratlantis/bottom.json
ratlantis/top.json
regular/bottom.json
regular/top.json
tw_canopy/bottom.json
tw_canopy/top.json
tw_mangrove/bottom.json
tw_mangrove/top.json
venus/bottom.json
```

## API differences from 1.20.1 handled

- `ResourceLocation` constructor is private on 1.21: `ResourceLocation.fromNamespaceAndPath(...)`.
- `StructureProcessorType` takes a `MapCodec` on 1.21: `MapCodec.unit(() -> INSTANCE)` instead of `Codec.unit`.
- Mod constructor: Forge 51.0.18 has no constructor injection of `FMLJavaModLoadingContext` (a first try with it failed at load with `NoSuchMethodException: TowersOfTheWildModded.<init>()`) and `FMLJavaModLoadingContext` has no `registerConfig`, so it stays a no-arg constructor using `FMLJavaModLoadingContext.get().getModEventBus()` and `ModLoadingContext.get().registerConfig(COMMON, SPEC)`, same as 1.20.1.
- Tag folder: `tags/block` (singular) on 1.21.
- javac prints one deprecation warning: `StructureProcessor.processBlock(LevelReader, BlockPos, BlockPos, StructureBlockInfo, StructureBlockInfo, StructurePlaceSettings)` is marked deprecated in Forge 51. It is still called by the game and works (cases B to E), not an error.

## Build

```
$ ./gradlew clean build      # Java 21.0.13
BUILD SUCCESSFUL
$ ls build/libs
totw_modded-forge-1.21-1.0.11.jar
$ sha256sum totw_modded-forge-1.21-1.0.11.jar
3536f6905d2f6b60959b50dd1fa5b5e671e70bfb2911a4816fc2739386acdad8  totw_modded-forge-1.21-1.0.11.jar
$ unzip -l totw_modded-forge-1.21-1.0.11.jar | grep -E 'TotwConfig|WaystoneConfigProcessor|tower_waystones|processor_list'
     5782  2026-12-17 04:01   net/celsiusqc/totw_modded/config/TotwConfig.class
     9201  2026-12-17 04:01   net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class
        0  2026-12-17 04:01   data/totw_modded/worldgen/processor_list/
      110  2026-12-17 04:01   data/totw_modded/worldgen/processor_list/waystone_swap.json
      636  2026-12-17 04:01   data/totw_modded/tags/block/tower_waystones.json
```

## Dev server setup

- `./gradlew runServer` (the branch's server run already passes `--nogui`), dev runtime Forge 51.0.18.
- `run/eula.txt`: `eula=true`; `run/server.properties`: `online-mode=false`, `level-seed=12345`, a new `level-name` per case (fresh world each time), RCON on 127.0.0.1 (Gradle does not forward stdin to the server).
- `run/config/totw_modded-common.toml`: deleted before case A; for B to D the generated file from A was copied and only the two values edited; E uses the generated defaults. Server restarted for each case.
- Tower spots found once in a scratch world (world_A0, same seed, defaults) by reading the saved region files; identical to the 1.20.1 test:
  - regular: waystone 158 112 158 (lower) / 158 113 158 (upper), chest 154 112 158
  - desert: sandy_waystone 476 138 164 / 476 139 164, chest 476 138 168
  - jungle: mossy_waystone 797 114 163 / 797 115 163, chest 797 114 167
- Block diff: every block at y >= 100 in a 49x49 area around each tower is compared with case A from the saved region files. Small coal-ore/stone vein differences in the hillside next to the desert tower show up in every case against A (same 68 blocks each time, terrain decoration, not the tower); they are counted separately.

Commands sent in every case:

```
forceload add 96 96 223 223
forceload add 416 96 543 223
forceload add 736 96 863 223
place structure totw_modded:regular 160 100 160
place structure totw_modded:desert 480 100 160
place structure totw_modded:jungle 800 100 160
execute if block 158 112 158 waystones:waystone[half=lower]
execute if block 158 113 158 waystones:waystone[half=upper]
execute if block 158 112 158 minecraft:air
execute if block 158 113 158 minecraft:air
execute if block 158 112 158 minecraft:lodestone
execute if block 154 112 158 minecraft:chest
data get block 158 112 158
execute if block 476 138 164 waystones:sandy_waystone[half=lower]
execute if block 476 139 164 waystones:sandy_waystone[half=upper]
execute if block 476 138 164 minecraft:air
execute if block 476 139 164 minecraft:air
execute if block 476 138 164 minecraft:lodestone
execute if block 476 138 168 minecraft:chest
data get block 476 138 164
execute if block 797 114 163 waystones:mossy_waystone[half=lower]
execute if block 797 115 163 waystones:mossy_waystone[half=upper]
execute if block 797 114 163 minecraft:air
execute if block 797 115 163 minecraft:air
execute if block 797 114 163 minecraft:lodestone
execute if block 797 114 167 minecraft:chest
data get block 797 114 163
datapack list
save-all flush
```

## Cases

### Case A

Config before start:
```
(no config file; Forge generates the defaults)
```

Generated `run/config/totw_modded-common.toml` after the first start (in full):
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
SERVER READY after 32s
(server stopped with "stop"; the lingering dev JVM was then killed by the test script)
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
> execute if block 158 112 158 minecraft:air
Test failed
> execute if block 158 113 158 minecraft:air
Test failed
> execute if block 158 112 158 minecraft:lodestone
Test failed
> execute if block 154 112 158 minecraft:chest
Test passed
> data get block 158 112 158
158, 112, 158 has the following block data: {x: 158, y: 112, Items: {Size: 5, Items: []}, z: 158, id: "waystones:waystone", UUID: [I; 845098576, 1879524642, -1816311702, -2105376226]}
> execute if block 476 138 164 waystones:sandy_waystone[half=lower]
Test passed
> execute if block 476 139 164 waystones:sandy_waystone[half=upper]
Test passed
> execute if block 476 138 164 minecraft:air
Test failed
> execute if block 476 139 164 minecraft:air
Test failed
> execute if block 476 138 164 minecraft:lodestone
Test failed
> execute if block 476 138 168 minecraft:chest
Test passed
> data get block 476 138 164
476, 138, 164 has the following block data: {x: 476, y: 138, Items: {Size: 5, Items: []}, z: 164, id: "waystones:waystone", UUID: [I; 1827137947, -775469826, -2063946365, -1236944099]}
> execute if block 797 114 163 waystones:mossy_waystone[half=lower]
Test passed
> execute if block 797 115 163 waystones:mossy_waystone[half=upper]
Test passed
> execute if block 797 114 163 minecraft:air
Test failed
> execute if block 797 115 163 minecraft:air
Test failed
> execute if block 797 114 163 minecraft:lodestone
Test failed
> execute if block 797 114 167 minecraft:chest
Test passed
> data get block 797 114 163
797, 114, 163 has the following block data: {x: 797, y: 114, Items: {Size: 5, Items: []}, z: 163, id: "waystones:waystone", UUID: [I; -1282479619, 980829659, -1395225630, -495444116]}
> datapack list
There are 6 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:kuma_api], [mod:forge], [mod:waystones], [mod:balm]
There are no more data packs available
> save-all flush
Saving the game (this may take a moment!)
Saved the game
```

Log check (ERROR/WARN lines mentioning totw_modded, waystone_config, processor or replacementBlock):
```
[17Dec2026 04:03:12.884] [main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Configuration file run/config/totw_modded-common.toml is not correct. Correcting
[17Dec2026 04:03:12.886] [main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Incorrect key replacementBlock was corrected from null to its default, minecraft:air. 
```

### Case B

Config before start:
```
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

```
SERVER READY after 29s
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
> execute if block 158 112 158 minecraft:air
Test passed
> execute if block 158 113 158 minecraft:air
Test passed
> execute if block 158 112 158 minecraft:lodestone
Test failed
> execute if block 154 112 158 minecraft:chest
Test passed
> data get block 158 112 158
The target block is not a block entity
> execute if block 476 138 164 waystones:sandy_waystone[half=lower]
Test failed
> execute if block 476 139 164 waystones:sandy_waystone[half=upper]
Test failed
> execute if block 476 138 164 minecraft:air
Test passed
> execute if block 476 139 164 minecraft:air
Test passed
> execute if block 476 138 164 minecraft:lodestone
Test failed
> execute if block 476 138 168 minecraft:chest
Test passed
> data get block 476 138 164
The target block is not a block entity
> execute if block 797 114 163 waystones:mossy_waystone[half=lower]
Test failed
> execute if block 797 115 163 waystones:mossy_waystone[half=upper]
Test failed
> execute if block 797 114 163 minecraft:air
Test passed
> execute if block 797 115 163 minecraft:air
Test passed
> execute if block 797 114 163 minecraft:lodestone
Test failed
> execute if block 797 114 167 minecraft:chest
Test passed
> data get block 797 114 163
The target block is not a block entity
> datapack list
There are 6 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:kuma_api], [mod:forge], [mod:waystones], [mod:balm]
There are no more data packs available
> save-all flush
Saving the game (this may take a moment!)
Saved the game
```

Log check (ERROR/WARN lines mentioning totw_modded, waystone_config, processor or replacementBlock):
```
```

Block diff against case A (all blocks at y>=100 in the three tower areas, read from the saved region files):
```
blocks compared (y>=100, 3 tower areas): 2703360 differences: 74
of which natural ore/stone vein differences (worldgen noise, not tower): 68
(158, 112, 158) waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false] -> minecraft:air
(158, 113, 158) waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false] -> minecraft:air
(476, 138, 164) waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false] -> minecraft:air
(476, 139, 164) waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false] -> minecraft:air
(797, 114, 163) waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false] -> minecraft:air
(797, 115, 163) waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false] -> minecraft:air
```

### Case C

Config before start:
```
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

```
SERVER READY after 30s
(server stopped with "stop"; the lingering dev JVM was then killed by the test script)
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
> execute if block 158 112 158 minecraft:air
Test failed
> execute if block 158 113 158 minecraft:air
Test passed
> execute if block 158 112 158 minecraft:lodestone
Test passed
> execute if block 154 112 158 minecraft:chest
Test passed
> data get block 158 112 158
The target block is not a block entity
> execute if block 476 138 164 waystones:sandy_waystone[half=lower]
Test failed
> execute if block 476 139 164 waystones:sandy_waystone[half=upper]
Test failed
> execute if block 476 138 164 minecraft:air
Test failed
> execute if block 476 139 164 minecraft:air
Test passed
> execute if block 476 138 164 minecraft:lodestone
Test passed
> execute if block 476 138 168 minecraft:chest
Test passed
> data get block 476 138 164
The target block is not a block entity
> execute if block 797 114 163 waystones:mossy_waystone[half=lower]
Test failed
> execute if block 797 115 163 waystones:mossy_waystone[half=upper]
Test failed
> execute if block 797 114 163 minecraft:air
Test failed
> execute if block 797 115 163 minecraft:air
Test passed
> execute if block 797 114 163 minecraft:lodestone
Test passed
> execute if block 797 114 167 minecraft:chest
Test passed
> data get block 797 114 163
The target block is not a block entity
> datapack list
There are 6 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:kuma_api], [mod:forge], [mod:waystones], [mod:balm]
There are no more data packs available
> save-all flush
Saving the game (this may take a moment!)
Saved the game
```

Log check (ERROR/WARN lines mentioning totw_modded, waystone_config, processor or replacementBlock):
```
```

Block diff against case A (all blocks at y>=100 in the three tower areas, read from the saved region files):
```
blocks compared (y>=100, 3 tower areas): 2703360 differences: 74
of which natural ore/stone vein differences (worldgen noise, not tower): 68
(158, 112, 158) waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false] -> minecraft:lodestone
(158, 113, 158) waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false] -> minecraft:air
(476, 138, 164) waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false] -> minecraft:lodestone
(476, 139, 164) waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false] -> minecraft:air
(797, 114, 163) waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false] -> minecraft:lodestone
(797, 115, 163) waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false] -> minecraft:air
```

### Case D

Config before start:
```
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

```
SERVER READY after 31s
(server stopped with "stop"; the lingering dev JVM was then killed by the test script)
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
> execute if block 158 112 158 minecraft:air
Test passed
> execute if block 158 113 158 minecraft:air
Test passed
> execute if block 158 112 158 minecraft:lodestone
Test failed
> execute if block 154 112 158 minecraft:chest
Test passed
> data get block 158 112 158
The target block is not a block entity
> execute if block 476 138 164 waystones:sandy_waystone[half=lower]
Test failed
> execute if block 476 139 164 waystones:sandy_waystone[half=upper]
Test failed
> execute if block 476 138 164 minecraft:air
Test passed
> execute if block 476 139 164 minecraft:air
Test passed
> execute if block 476 138 164 minecraft:lodestone
Test failed
> execute if block 476 138 168 minecraft:chest
Test passed
> data get block 476 138 164
The target block is not a block entity
> execute if block 797 114 163 waystones:mossy_waystone[half=lower]
Test failed
> execute if block 797 115 163 waystones:mossy_waystone[half=upper]
Test failed
> execute if block 797 114 163 minecraft:air
Test passed
> execute if block 797 115 163 minecraft:air
Test passed
> execute if block 797 114 163 minecraft:lodestone
Test failed
> execute if block 797 114 167 minecraft:chest
Test passed
> data get block 797 114 163
The target block is not a block entity
> datapack list
There are 6 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:kuma_api], [mod:forge], [mod:waystones], [mod:balm]
There are no more data packs available
> save-all flush
Saving the game (this may take a moment!)
Saved the game
```

Log check (ERROR/WARN lines mentioning totw_modded, waystone_config, processor or replacementBlock):
```
[17Dec2026 04:18:08.216] [Server thread/WARN] [net.celsiusqc.totw_modded.config.TotwConfig/]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
```

Block diff against case A (all blocks at y>=100 in the three tower areas, read from the saved region files):
```
blocks compared (y>=100, 3 tower areas): 2703360 differences: 74
of which natural ore/stone vein differences (worldgen noise, not tower): 68
(158, 112, 158) waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false] -> minecraft:air
(158, 113, 158) waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false] -> minecraft:air
(476, 138, 164) waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false] -> minecraft:air
(476, 139, 164) waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false] -> minecraft:air
(797, 114, 163) waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false] -> minecraft:air
(797, 115, 163) waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false] -> minecraft:air
```

### Case E

Config before start:
```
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

World datapack: `run/world_E/datapacks/no-waystones-1.21.zip` (copied in before the first start of the fresh world). Config: defaults (waystones = true).

```
SERVER READY after 28s
(server stopped with "stop"; the lingering dev JVM was then killed by the test script)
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
> execute if block 158 112 158 minecraft:air
Test passed
> execute if block 158 113 158 minecraft:air
Test passed
> execute if block 158 112 158 minecraft:lodestone
Test failed
> execute if block 154 112 158 minecraft:chest
Test passed
> data get block 158 112 158
The target block is not a block entity
> execute if block 476 138 164 waystones:sandy_waystone[half=lower]
Test failed
> execute if block 476 139 164 waystones:sandy_waystone[half=upper]
Test failed
> execute if block 476 138 164 minecraft:air
Test passed
> execute if block 476 139 164 minecraft:air
Test passed
> execute if block 476 138 164 minecraft:lodestone
Test failed
> execute if block 476 138 168 minecraft:chest
Test passed
> data get block 476 138 164
The target block is not a block entity
> execute if block 797 114 163 waystones:mossy_waystone[half=lower]
Test failed
> execute if block 797 115 163 waystones:mossy_waystone[half=upper]
Test failed
> execute if block 797 114 163 minecraft:air
Test passed
> execute if block 797 115 163 minecraft:air
Test passed
> execute if block 797 114 163 minecraft:lodestone
Test failed
> execute if block 797 114 167 minecraft:chest
Test passed
> data get block 797 114 163
The target block is not a block entity
> datapack list
There are 7 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:kuma_api], [mod:forge], [mod:waystones], [mod:balm], [file/no-waystones-1.21.zip (world)]
There are no more data packs available
> save-all flush
Saving the game (this may take a moment!)
Saved the game
```

Log check (ERROR/WARN lines mentioning totw_modded, waystone_config, processor or replacementBlock):
```
```

Block diff against case A (all blocks at y>=100 in the three tower areas, read from the saved region files):
```
blocks compared (y>=100, 3 tower areas): 2703360 differences: 74
of which natural ore/stone vein differences (worldgen noise, not tower): 68
(158, 112, 158) waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false] -> minecraft:air
(158, 113, 158) waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false] -> minecraft:air
(476, 138, 164) waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false] -> minecraft:air
(476, 139, 164) waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false] -> minecraft:air
(797, 114, 163) waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false] -> minecraft:air
(797, 115, 163) waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false] -> minecraft:air
```

