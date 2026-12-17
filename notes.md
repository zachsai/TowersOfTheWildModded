# Results: TOML config for tower waystones on 1.21.11-forge

- Branch: `feat/waystone-toml-1.21.11-forge` (from `origin/1.21.11-forge` c8637c45)
- Commit: `645ebde60369a2011ae632658ad7bacbfbb4ac03`
- mod_version: `1.1.2` -> `1.1.3`
- Minecraft 1.21.11, Forge 61.2.1, ForgeGradle 7, Java 21 (OpenJDK 21.0.13)
- Jar: `totw_modded-forge-1.21.11-1.1.3.jar`, sha256 `3cdc053a3f6f78326e59b3a9fe40fb4cf0671802d67b9c674784a3a019358066`
- Optional datapack: `no-waystones-1.21.11.zip` (`min_format` [94, 1], `max_format` 94: the 1.21.11 data pack format, same fields as the mod's own pack.mcmeta on this branch), sha256 `516b8ec6a3a92f63b3386c99b4adcc1fbdcb7242da195ee20b1c218dc7cd8851`
- Ported from `proto/waystone-swap-toml-1.20.1-forge` (e0d54342 + db2b6ef4). Option names, defaults, TOML comments and behaviour unchanged.

## Summary

| Case | Config | Lower spot | Upper spot | Chest | Result |
|---|---|---|---|---|---|
| A | defaults (file freshly generated) | waystone | waystone | yes | pass, all 3 towers |
| B | waystones=false, minecraft:air | air | air | yes | pass, only the 6 waystone blocks changed in the towers |
| C | waystones=false, minecraft:lodestone | lodestone | air | yes | pass |
| D | waystones=false, minecraft:not_a_real_block | air | air | yes | pass, booted, exactly 1 WARN, no crash |
| E | defaults + no-waystones datapack in the world | air | air | yes | pass, datapack still wins over the config |

Waystone block-entity data: in A `data get block` shows the waystone block entity; in B, C, D and E it says "The target block is not a block entity" (nothing left behind).

## Real Waystones used (test only, not committed, not in this branch)

Downloaded from Modrinth only into `run/mods` for the test:
- `waystones-forge-1.21.11-21.11.9.jar` (Waystones 21.11.9+forge-1.21.11, the newest for Forge 1.21.11), sha256 `7371c2f8633a0228147f37fb25308de1b930ac94a8eb9c83ac70528a9c1f7247`
- `balm-forge-1.21.11-21.11.9.1.jar` (Balm 21.11.9.1+forge-1.21.11, the newest), sha256 `b2f0e482a95f4f42d142fcf6d53ba11ba40c09f74b60896f73ed320640cd514e`

## Changed files

```
 gradle.properties                                  |   2 +-
 optional-datapacks/README.md                       |  30 ++++++
 .../worldgen/processor_list/waystone_swap.json     |  24 +++++
 optional-datapacks/no-waystones/pack.mcmeta        |  10 ++
 .../totw_modded/TowersOfTheWildModded.java         |  31 +++++-
 .../celsiusqc/totw_modded/config/TotwConfig.java   | 104 +++++++++++++++++++
 .../worldgen/WaystoneConfigProcessor.java          | 112 +++++++++++++++++++++
 .../totw_modded/tags/block/tower_waystones.json    |  29 ++++++
 .../worldgen/processor_list/waystone_swap.json     |   7 ++
 47 files changed, 384 insertions(+), 41 deletions(-)
```

- `TowersOfTheWildModded.java`: registers the COMMON config and the processor type, clears the replacementBlock cache on config reload and at server start.
- `config/TotwConfig.java`: ForgeConfigSpec with `waystones` (default true) and `replacementBlock` (default "minecraft:air"), comments identical to 1.20.1.
- `worldgen/WaystoneConfigProcessor.java`: processor `totw_modded:waystone_config`.
- `data/totw_modded/tags/block/tower_waystones.json`: block tag (singular `block` folder), all 6 Waystones blocks with `required: false`.
- `data/totw_modded/worldgen/processor_list/waystone_swap.json`: `{"processors": [{"processor_type": "totw_modded:waystone_config"}]}`.
- 38 template pool files: `"processors": "minecraft:empty"` -> `"processors": "totw_modded:waystone_swap"`.
- `optional-datapacks/` (README + no-waystones datapack, not in the jar). README path updated to `tags/block`.
- `gradle.properties`: mod_version 1.1.3.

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

- `ResourceLocation` is named `Identifier` on 1.21.11 (`net.minecraft.resources.Identifier`): `Identifier.fromNamespaceAndPath(...)` and `Identifier.tryParse(...)`.
- `DirectionProperty` no longer exists (facing is an `EnumProperty<Direction>`): the facing copy checks `EnumProperty` with value class `Direction`.
- `StructureProcessorType` takes a `MapCodec`: `MapCodec.unit(() -> INSTANCE)`.
- Forge 61 uses EventBus 7: the mod constructor takes `FMLJavaModLoadingContext context`; `context.getModBusGroup()` for `DeferredRegister.register(...)`, `context.registerConfig(COMMON, SPEC)`, `ModConfigEvent.Reloading.getBus(modBusGroup).addListener(...)` and `ServerAboutToStartEvent.BUS.addListener(...)` (static listeners; the branch runs with `eventbus.api.strictRuntimeChecks=true` and the eventbus-validator annotation processor, both fine).
- `ForgeConfigSpec`, `ForgeRegistries.BLOCKS`, `BlockTags.create`, `DeferredRegister`/`RegistryObject` and the `StructureBlockInfo` record work unchanged.
- Tag folder: `tags/block` (singular).
- javac prints one deprecation warning: `StructureProcessor.processBlock(LevelReader, BlockPos, BlockPos, StructureBlockInfo, StructureBlockInfo, StructurePlaceSettings)` is marked deprecated in Forge 61. It is still called by the game and works (cases B to E), not an error.

## Build

```
$ ./gradlew clean build      # Java 21.0.13
BUILD SUCCESSFUL in 3m 20s
$ ls build/libs
totw_modded-forge-1.21.11-1.1.3.jar
$ sha256sum totw_modded-forge-1.21.11-1.1.3.jar
3cdc053a3f6f78326e59b3a9fe40fb4cf0671802d67b9c674784a3a019358066  totw_modded-forge-1.21.11-1.1.3.jar
$ unzip -l totw_modded-forge-1.21.11-1.1.3.jar | grep -E 'TowersOf|TotwConfig|WaystoneConfigProcessor|tower_waystones|processor_list'
      636  1980-02-01 00:00   data/totw_modded/tags/block/tower_waystones.json
        0  1980-02-01 00:00   data/totw_modded/worldgen/processor_list/
      110  1980-02-01 00:00   data/totw_modded/worldgen/processor_list/waystone_swap.json
     3459  1980-02-01 00:00   net/celsiusqc/totw_modded/TowersOfTheWildModded.class
     5752  1980-02-01 00:00   net/celsiusqc/totw_modded/config/TotwConfig.class
     9363  1980-02-01 00:00   net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class
```

## Dev server setup

- `./gradlew runServer` (the branch's server run already passes `--nogui`), dev runtime Forge 61.2.1.
- `run/eula.txt`: `eula=true`; `run/server.properties`: `online-mode=false`, `level-seed=12345`, a new `level-name` per case (fresh world each time), RCON on 127.0.0.1 (Gradle does not forward stdin to the server).
- `run/config/totw_modded-common.toml`: deleted before case A; for B to D the generated file from A was copied and only the two values edited; E uses the generated defaults. Server restarted for each case. After `stop` the server saved and shut down; the dev JVM stayed alive afterwards, so the test script then killed its own process group.
- Tower spots found once in a scratch world (world_A0, same seed, defaults) by reading the saved region files; identical to 1.20.1 and 1.21:
  - regular: waystone 158 112 158 (lower) / 158 113 158 (upper), chest 154 112 158
  - desert: sandy_waystone 476 138 164 / 476 139 164, chest 476 138 168
  - jungle: mossy_waystone 797 114 163 / 797 115 163, chest 797 114 167
- Block diff: every block at y >= 100 in a 49x49 area around each tower is compared with case A from the saved region files. Coal-ore/stone vein differences in the hillside near the desert tower vary between runs (terrain decoration, not the tower) and are counted separately. In B one extra block differs: an azalea leaf at 481 101 152 (`distance=7, persistent=false`, a natural leaf decaying outside the tower).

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
SERVER READY after 24s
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
158, 112, 158 has the following block data: {components: {}, x: 158, y: 112, Items: [], z: 158, id: "waystones:waystone", UUID: [I; 267129582, 959989772, -1853757996, -2007672902]}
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
476, 138, 164 has the following block data: {components: {}, x: 476, y: 138, Items: [], z: 164, id: "waystones:waystone", UUID: [I; -1339469529, 249514692, -1685576633, 954413984]}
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
797, 114, 163 has the following block data: {components: {}, x: 797, y: 114, Items: [], z: 163, id: "waystones:waystone", UUID: [I; 1872417750, 277826002, -2086126459, 442796650]}
> datapack list
There are 6 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:kuma_api], [mod:forge], [mod:waystones], [mod:balm]
There are no more data packs available
> save-all flush
Saving the game (this may take a moment!)
Saved the game
```

Log check (ERROR/WARN lines mentioning totw_modded, waystone_config, processor or replacementBlock):
```
[17Dec2026 04:38:19.389] [main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Configuration file run/config/totw_modded-common.toml is not correct. Correcting
[17Dec2026 04:38:19.396] [main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Incorrect key replacementBlock was corrected from null to its default, minecraft:air. 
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
SERVER READY after 23s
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
blocks compared (y>=100, 3 tower areas): 2703360 differences: 30
of which natural ore/stone vein differences (worldgen noise, not tower): 23
(158, 112, 158) waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false] -> minecraft:air
(158, 113, 158) waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false] -> minecraft:air
(476, 138, 164) waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false] -> minecraft:air
(476, 139, 164) waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false] -> minecraft:air
(481, 101, 152) minecraft:azalea_leaves[distance=7,persistent=false,waterlogged=false] -> minecraft:air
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
SERVER READY after 25s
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
blocks compared (y>=100, 3 tower areas): 2703360 differences: 29
of which natural ore/stone vein differences (worldgen noise, not tower): 23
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
SERVER READY after 24s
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
[17Dec2026 04:40:48.881] [Server thread/WARN] [net.celsiusqc.totw_modded.config.TotwConfig/]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
```

Block diff against case A (all blocks at y>=100 in the three tower areas, read from the saved region files):
```
blocks compared (y>=100, 3 tower areas): 2703360 differences: 8
of which natural ore/stone vein differences (worldgen noise, not tower): 2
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

World datapack: `run/world_E/datapacks/no-waystones-1.21.11.zip` (copied in before the first start of the fresh world; the log says "Found new data pack file/no-waystones-1.21.11.zip, loading it automatically"). Config: defaults (waystones = true).

```
SERVER READY after 25s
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
There are 7 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:kuma_api], [mod:forge], [mod:waystones], [mod:balm], [file/no-waystones-1.21.11.zip (world)]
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
blocks compared (y>=100, 3 tower areas): 2703360 differences: 52
of which natural ore/stone vein differences (worldgen noise, not tower): 46
(158, 112, 158) waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false] -> minecraft:air
(158, 113, 158) waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false] -> minecraft:air
(476, 138, 164) waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false] -> minecraft:air
(476, 139, 164) waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false] -> minecraft:air
(797, 114, 163) waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false] -> minecraft:air
(797, 115, 163) waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false] -> minecraft:air
```

