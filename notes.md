# Results: TOML config for tower waystones, 26.1.1-forge

- Branch: `feat/waystone-toml-26.1.1-forge` (base `origin/26.1.1-forge` at `2813380a`)
- Commit: `4f470a63493ee5e0d2646e385455079f0a498f1c`
- Minecraft 26.1.1, Forge 63.0.2, Java 25 (Temurin 25.0.5.1+2), Gradle 9.5.0 wrapper
- mod_version: `1.1.3` -> `1.1.4`
- Jar: `totw_modded-forge-26.1.1-1.1.4.jar` (from `sh ./gradlew clean build` on the committed source)
- sha256: `622bbdab3a302018920615c96d700a0971136fa8a24b52e10fc0a8ad89a063c1`

## Summary

Waystones in the dev runtime: **stand-in used**. Modrinth API (project LOpKHB2A, loader forge) has no Waystones build for Minecraft 26.x; the newest Forge builds are for 1.21.x (latest `21.1.48+forge-1.21.1`). The query `/v2/project/LOpKHB2A/version?loaders=["forge"]&game_versions=["26.1","26.1.1","26.1.2"]` returns `[]`.
Stand-in: a temporary world datapack (not committed, not in this branch) overriding `data/totw_modded/tags/block/tower_waystones.json` with `{"replace": true, "values": ["minecraft:chest"]}`, so the processor acts on the tower chest. Without Waystones the waystone spots themselves are always air (the template's waystone blocks are unknown ids), which every case also checks.

| Case | Config | Tower chest (stand-in) | Waystone spots | Log | Result |
|---|---|---|---|---|---|
| A | defaults, file freshly generated | chest (with loot table) in all 3 towers | air | only Forge's "Correcting / corrected from null" lines | pass |
| B | waystones=false, minecraft:air | air, block above air | air | clean | pass, only the 3 chest blocks changed vs A |
| C | waystones=false, minecraft:lodestone | lodestone, block above air | air | clean | pass, only the 3 chest blocks changed vs A |
| D | waystones=false, minecraft:not_a_real_block | air | air | exactly 1 WARN, no crash | pass |
| E | defaults + no-waystones datapack in world/datapacks | air | air | clean | pass, datapack wins over the config |

Tower spots (seed 12345, same as the 1.20.1 run; found once in a scratch world, identical every run):
- regular: chest 154 112 158 (facing east); waystone spot 158 112 158 / 158 113 158
- desert: chest 476 138 168 (facing north); waystone spot 476 138 164 / 476 139 164
- jungle: chest 797 114 167 (facing north); waystone spot 797 114 163 / 797 115 163
(waystone spot = chest + 4 blocks in the chest's facing direction, read from the top templates.)

## Changed files

```
 gradle.properties                                                           |   2 +-
 optional-datapacks/README.md                                                |  30 ++++++++++
 .../data/totw_modded/worldgen/processor_list/waystone_swap.json             |  24 ++++++++
 optional-datapacks/no-waystones/pack.mcmeta                                 |  10 ++++
 src/main/java/net/celsiusqc/totw_modded/TowersOfTheWildModded.java          |  31 +++++++++-
 src/main/java/net/celsiusqc/totw_modded/config/TotwConfig.java              | 104 +++++++++++++++++++++++++++++++++
 .../java/net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.java    | 112 ++++++++++++++++++++++++++++++++++++
 src/main/resources/data/totw_modded/tags/block/tower_waystones.json         |  29 ++++++++++
 .../resources/data/totw_modded/worldgen/processor_list/waystone_swap.json   |   7 +++
 .../data/totw_modded/worldgen/template_pool/aether/aether_skyroot_1.json    |   2 +-
 .../data/totw_modded/worldgen/template_pool/aether/aether_skyroot_2.json    |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/badlands/bottom.json  |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/badlands/top.json     |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/derelict/bottom.json  |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/derelict/top.json     |   2 +-
 .../data/totw_modded/worldgen/template_pool/derelict_grass/bottom.json      |   2 +-
 .../data/totw_modded/worldgen/template_pool/derelict_grass/top.json         |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/desert/bottom.json    |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/desert/top.json  |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/end/bottom.json  |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/end/top.json     |   2 +-
 .../data/totw_modded/worldgen/template_pool/everbright/bottom.json          |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/everbright/top.json   |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/everdawn/bottom.json  |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/everdawn/top.json     |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/glacio/bottom.json    |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/ice/bottom.json  |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/ice/top.json     |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/jungle/bottom.json    |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/jungle/top.json  |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/mars/bottom.json |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/mercury/bottom.json   |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/moon/bottom.json |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/nether/bottom.json    |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/ocean/bottom.json     |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/ocean/top.json   |   2 +-
 .../data/totw_modded/worldgen/template_pool/ocean_warm/bottom.json          |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/ocean_warm/top.json   |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/ratlantis/bottom.json |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/ratlantis/top.json    |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/regular/bottom.json   |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/regular/top.json |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/tw_canopy/bottom.json |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/tw_canopy/top.json    |   2 +-
 .../data/totw_modded/worldgen/template_pool/tw_mangrove/bottom.json         |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/tw_mangrove/top.json  |   2 +-
 .../resources/data/totw_modded/worldgen/template_pool/venus/bottom.json     |   2 +-
 47 files changed, 384 insertions(+), 41 deletions(-)
```

- `TowersOfTheWildModded.java`: registers the COMMON config and the processor type; clears the cached replacement on config reload and re-checks it on server start (one warning per start for a bad id).
- `config/TotwConfig.java`: ForgeConfigSpec with `waystones` (default true) and `replacementBlock` (default "minecraft:air"); comments identical to 1.20.1.
- `worldgen/WaystoneConfigProcessor.java`: processor `totw_modded:waystone_config`.
- `data/totw_modded/tags/block/tower_waystones.json`: the six Waystones blocks, all `required: false` (singular `block` folder for 1.21+).
- `data/totw_modded/worldgen/processor_list/waystone_swap.json`: `{"processors": [{"processor_type": "totw_modded:waystone_config"}]}`.
- 38 template pool files: `"processors": "minecraft:empty"` -> `"processors": "totw_modded:waystone_swap"`.
- `optional-datapacks/no-waystones/` + `optional-datapacks/README.md` (not in the jar). README tag path changed to `tags/block`.
- `gradle.properties`: `mod_version=1.1.4`.

## Template pools

Before: 38 elements in 38 files used `"processors": "minecraft:empty"`; no element used any other processor list. After: 0 `minecraft:empty`, 38 `totw_modded:waystone_swap`. Files:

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

Port note: `26.1.1-forge` differs from `26.1-forge` only in gradle.properties and mods.toml version ranges, so the code and data changes are the same as on `feat/waystone-toml-26.1-forge` (applied as a patch, then built and tested here against Forge 63.0.2). Minecraft 26.1.1's version.json still says data pack format 101.1, so pack.mcmeta is unchanged.

## API differences from 1.20.1 handled

- `ResourceLocation` is `net.minecraft.resources.Identifier` (`Identifier.tryParse`, `Identifier.fromNamespaceAndPath`).
- Mod constructor takes `FMLJavaModLoadingContext`; config via `context.registerConfig(ModConfig.Type.COMMON, SPEC)`; mod bus is a `BusGroup` (`context.getModBusGroup()`), `DeferredRegister.register(BusGroup)`.
- EventBus 7: `ModConfigEvent.Reloading.getBus(modBus).addListener(...)` and `ServerAboutToStartEvent.BUS.addListener(...)` instead of `MinecraftForge.EVENT_BUS`.
- `StructureProcessorType.codec()` returns a `MapCodec`: `MapCodec.unit(() -> INSTANCE)` instead of `Codec.unit`.
- `DirectionProperty` no longer exists: facing is an `EnumProperty<Direction>` (checked with `getValueClass() == Direction.class`).
- Tag key: `TagKey.create(Registries.BLOCK, id)` (vanilla) instead of Forge's `BlockTags.create`.
- Data folders are singular (`tags/block`, `structure`); template_pool and processor_list paths unchanged.
- The 6-argument `processBlock` is marked deprecated by Forge (a 7-argument overload with the template delegates to it). Same as on 1.20.1; it is the one compiler deprecation note and it works (cases B-E).
- World storage moved to `dimensions/minecraft/overworld/region` (only relevant to the test tooling).

## Optional datapack

`no-waystones-26.1.1.zip` = `optional-datapacks/no-waystones` zipped (pack.mcmeta + data at the zip root). Minecraft 26.1.1's version.json says data pack format 101.1; pack.mcmeta uses the new fields:

```json
{
    "pack": {
        "description": "Towers of the Wild Modded: towers without waystones",
        "min_format": [
            101,
            1
        ],
        "max_format": 101
    }
}
```

Case E shows it enabled as `[file/no-waystones (world)]` with no compatibility warning.

## Build

```
$ JAVA_HOME=/opt/jdk-25.0.5.1+2 sh ./gradlew clean build
BUILD SUCCESSFUL in 1s
$ ls build/libs
totw_modded-forge-26.1.1-1.1.4.jar
$ sha256sum totw_modded-forge-26.1.1-1.1.4.jar
622bbdab3a302018920615c96d700a0971136fa8a24b52e10fc0a8ad89a063c1  totw_modded-forge-26.1.1-1.1.4.jar
$ unzip -l totw_modded-forge-26.1.1-1.1.4.jar | grep -E 'class|processor_list|tower_waystones'
      636  1980-02-01 00:00   data/totw_modded/tags/block/tower_waystones.json
        0  1980-02-01 00:00   data/totw_modded/worldgen/processor_list/
      110  1980-02-01 00:00   data/totw_modded/worldgen/processor_list/waystone_swap.json
     3454  1980-02-01 00:00   net/celsiusqc/totw_modded/TowersOfTheWildModded.class
     5752  1980-02-01 00:00   net/celsiusqc/totw_modded/config/TotwConfig.class
     9418  1980-02-01 00:00   net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class
```

## Dev server setup

- `sh ./gradlew runServer` (the run config already passes `--nogui`). No Waystones/Balm in build.gradle; stand-in as above.
- `run/eula.txt` eula=true; `run/server.properties`: online-mode=false, level-seed=12345, a new level-name per case (fresh world each time), RCON on 127.0.0.1:25575 for commands. Server stopped with `stop` and restarted between cases.
- `run/config/totw_modded-common.toml`: deleted before case A (freshly generated); for B/C/D the generated file with only the values edited; for E the generated default file.
- Each case prints `execute if block` (Test passed / Test failed) for both waystone halves, the chest spot (chest / air / lodestone) and the block above the chest, plus `data get block` on the chest spot and `datapack list`.
- Log check: ERROR/WARN lines containing totw_modded, waystone_config, processor or replacementBlock. Other WARN/ERROR lines in every run are unrelated environment noise (offline mode, yggdrasil key fetch blocked, Forge correcting its own fresh config files, "Can't keep up").

## Generated config (case A, in full)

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

## Case A: defaults, config freshly generated

```
(no config file; Forge will generate defaults)
datapack in world: totw-standin-chest
server PID 4819
SERVER READY after 20s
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

> execute if block 158 112 158 minecraft:air
Test passed

> execute if block 158 113 158 minecraft:air
Test passed

> execute if block 154 112 158 minecraft:chest
Test passed

> execute if block 154 112 158 minecraft:air
Test failed

> execute if block 154 112 158 minecraft:lodestone
Test failed

> execute if block 154 113 158 minecraft:air
Test passed

> data get block 154 112 158
154, 112, 158 has the following block data: {LootTable: "totw_modded:tower_chest", components: {}, x: 154, y: 112, z: 158, id: "minecraft:chest", LootTableSeed: -6448480608767740088L}

> execute if block 476 138 164 minecraft:air
Test passed

> execute if block 476 139 164 minecraft:air
Test passed

> execute if block 476 138 168 minecraft:chest
Test passed

> execute if block 476 138 168 minecraft:air
Test failed

> execute if block 476 138 168 minecraft:lodestone
Test failed

> execute if block 476 139 168 minecraft:air
Test passed

> data get block 476 138 168
476, 138, 168 has the following block data: {LootTable: "totw_modded:tower_chest", components: {}, x: 476, y: 138, z: 168, id: "minecraft:chest", LootTableSeed: 2252923125886613474L}

> execute if block 797 114 163 minecraft:air
Test passed

> execute if block 797 115 163 minecraft:air
Test passed

> execute if block 797 114 167 minecraft:chest
Test passed

> execute if block 797 114 167 minecraft:air
Test failed

> execute if block 797 114 167 minecraft:lodestone
Test failed

> execute if block 797 115 167 minecraft:air
Test passed

> data get block 797 114 167
797, 114, 167 has the following block data: {LootTable: "totw_modded:tower_chest", components: {}, x: 797, y: 114, z: 167, id: "minecraft:chest", LootTableSeed: 6510931256004086379L}

> datapack list
There are 4 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:forge], [file/totw-standin-chest (world)]
There are no more data packs available

> save-all flush
Saving the game (this may take a moment!)
Saved the game

--- log check (ERROR/WARN lines mentioning totw_modded|waystone_config|processor|replacementBlock):
[17Dec2026 04:13:41.816] [main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Configuration file <repo>/run/config/totw_modded-common.toml is not correct. Correcting
[17Dec2026 04:13:41.818] [main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Incorrect key replacementBlock was corrected from null to its default, minecraft:air. 
--- WARN/ERROR count total: 18
```

## Case B: waystones=false, replacementBlock minecraft:air

```
--- config/totw_modded-common.toml before start:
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
datapack in world: totw-standin-chest
server PID 5040
SERVER READY after 18s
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

> execute if block 158 112 158 minecraft:air
Test passed

> execute if block 158 113 158 minecraft:air
Test passed

> execute if block 154 112 158 minecraft:chest
Test failed

> execute if block 154 112 158 minecraft:air
Test passed

> execute if block 154 112 158 minecraft:lodestone
Test failed

> execute if block 154 113 158 minecraft:air
Test passed

> data get block 154 112 158
The target block is not a block entity

> execute if block 476 138 164 minecraft:air
Test passed

> execute if block 476 139 164 minecraft:air
Test passed

> execute if block 476 138 168 minecraft:chest
Test failed

> execute if block 476 138 168 minecraft:air
Test passed

> execute if block 476 138 168 minecraft:lodestone
Test failed

> execute if block 476 139 168 minecraft:air
Test passed

> data get block 476 138 168
The target block is not a block entity

> execute if block 797 114 163 minecraft:air
Test passed

> execute if block 797 115 163 minecraft:air
Test passed

> execute if block 797 114 167 minecraft:chest
Test failed

> execute if block 797 114 167 minecraft:air
Test passed

> execute if block 797 114 167 minecraft:lodestone
Test failed

> execute if block 797 115 167 minecraft:air
Test passed

> data get block 797 114 167
The target block is not a block entity

> datapack list
There are 4 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:forge], [file/totw-standin-chest (world)]
There are no more data packs available

> save-all flush
Saving the game (this may take a moment!)
Saved the game

--- log check (ERROR/WARN lines mentioning totw_modded|waystone_config|processor|replacementBlock):
(none)
--- WARN/ERROR count total: 15
```

## Case C: waystones=false, replacementBlock minecraft:lodestone

```
--- config/totw_modded-common.toml before start:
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
datapack in world: totw-standin-chest
server PID 5257
SERVER READY after 16s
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

> execute if block 158 112 158 minecraft:air
Test passed

> execute if block 158 113 158 minecraft:air
Test passed

> execute if block 154 112 158 minecraft:chest
Test failed

> execute if block 154 112 158 minecraft:air
Test failed

> execute if block 154 112 158 minecraft:lodestone
Test passed

> execute if block 154 113 158 minecraft:air
Test passed

> data get block 154 112 158
The target block is not a block entity

> execute if block 476 138 164 minecraft:air
Test passed

> execute if block 476 139 164 minecraft:air
Test passed

> execute if block 476 138 168 minecraft:chest
Test failed

> execute if block 476 138 168 minecraft:air
Test failed

> execute if block 476 138 168 minecraft:lodestone
Test passed

> execute if block 476 139 168 minecraft:air
Test passed

> data get block 476 138 168
The target block is not a block entity

> execute if block 797 114 163 minecraft:air
Test passed

> execute if block 797 115 163 minecraft:air
Test passed

> execute if block 797 114 167 minecraft:chest
Test failed

> execute if block 797 114 167 minecraft:air
Test failed

> execute if block 797 114 167 minecraft:lodestone
Test passed

> execute if block 797 115 167 minecraft:air
Test passed

> data get block 797 114 167
The target block is not a block entity

> datapack list
There are 4 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:forge], [file/totw-standin-chest (world)]
There are no more data packs available

> save-all flush
Saving the game (this may take a moment!)
Saved the game

--- log check (ERROR/WARN lines mentioning totw_modded|waystone_config|processor|replacementBlock):
(none)
--- WARN/ERROR count total: 15
```

## Case D: waystones=false, replacementBlock minecraft:not_a_real_block

```
--- config/totw_modded-common.toml before start:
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
datapack in world: totw-standin-chest
server PID 5470
SERVER READY after 18s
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

> execute if block 158 112 158 minecraft:air
Test passed

> execute if block 158 113 158 minecraft:air
Test passed

> execute if block 154 112 158 minecraft:chest
Test failed

> execute if block 154 112 158 minecraft:air
Test passed

> execute if block 154 112 158 minecraft:lodestone
Test failed

> execute if block 154 113 158 minecraft:air
Test passed

> data get block 154 112 158
The target block is not a block entity

> execute if block 476 138 164 minecraft:air
Test passed

> execute if block 476 139 164 minecraft:air
Test passed

> execute if block 476 138 168 minecraft:chest
Test failed

> execute if block 476 138 168 minecraft:air
Test passed

> execute if block 476 138 168 minecraft:lodestone
Test failed

> execute if block 476 139 168 minecraft:air
Test passed

> data get block 476 138 168
The target block is not a block entity

> execute if block 797 114 163 minecraft:air
Test passed

> execute if block 797 115 163 minecraft:air
Test passed

> execute if block 797 114 167 minecraft:chest
Test failed

> execute if block 797 114 167 minecraft:air
Test passed

> execute if block 797 114 167 minecraft:lodestone
Test failed

> execute if block 797 115 167 minecraft:air
Test passed

> data get block 797 114 167
The target block is not a block entity

> datapack list
There are 4 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:forge], [file/totw-standin-chest (world)]
There are no more data packs available

> save-all flush
Saving the game (this may take a moment!)
Saved the game

--- log check (ERROR/WARN lines mentioning totw_modded|waystone_config|processor|replacementBlock):
[17Dec2026 04:15:40.825] [Server thread/WARN] [net.celsiusqc.totw_modded.config.TotwConfig/]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
--- WARN/ERROR count total: 16
```

`grep -c not_a_real_block latest.log` = 1

## Case E: default config + no-waystones datapack

```
--- config/totw_modded-common.toml before start:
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
datapack in world: totw-standin-chest
datapack in world: no-waystones
server PID 5687
SERVER READY after 16s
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

> execute if block 158 112 158 minecraft:air
Test passed

> execute if block 158 113 158 minecraft:air
Test passed

> execute if block 154 112 158 minecraft:chest
Test failed

> execute if block 154 112 158 minecraft:air
Test passed

> execute if block 154 112 158 minecraft:lodestone
Test failed

> execute if block 154 113 158 minecraft:air
Test passed

> data get block 154 112 158
The target block is not a block entity

> execute if block 476 138 164 minecraft:air
Test passed

> execute if block 476 139 164 minecraft:air
Test passed

> execute if block 476 138 168 minecraft:chest
Test failed

> execute if block 476 138 168 minecraft:air
Test passed

> execute if block 476 138 168 minecraft:lodestone
Test failed

> execute if block 476 139 168 minecraft:air
Test passed

> data get block 476 138 168
The target block is not a block entity

> execute if block 797 114 163 minecraft:air
Test passed

> execute if block 797 115 163 minecraft:air
Test passed

> execute if block 797 114 167 minecraft:chest
Test failed

> execute if block 797 114 167 minecraft:air
Test passed

> execute if block 797 114 167 minecraft:lodestone
Test failed

> execute if block 797 115 167 minecraft:air
Test passed

> data get block 797 114 167
The target block is not a block entity

> datapack list
There are 5 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:forge], [file/no-waystones (world)], [file/totw-standin-chest (world)]
There are no more data packs available

> save-all flush
Saving the game (this may take a moment!)
Saved the game

--- log check (ERROR/WARN lines mentioning totw_modded|waystone_config|processor|replacementBlock):
(none)
--- WARN/ERROR count total: 15
```

## Nothing else changed (B, C, D, E vs A)

Block-by-block comparison of the saved worlds inside the three tower bounding boxes (regular x153-163 y62-120 z153-163, desert x470-482 y88-146 z158-170, jungle x791-803 y64-122 z157-169). Natural decoration that differs between any two fresh worlds (ferns, vines, snow layers, podzol/coarse dirt) is listed as ignored by count; every other changed block is listed:

```
== diff world_A vs world_B
  154 112 158: minecraft:chest[facing=east,type=single,waterlogged=false] -> minecraft:air
  476 138 168: minecraft:chest[facing=north,type=single,waterlogged=false] -> minecraft:air
  797 114 167: minecraft:chest[facing=north,type=single,waterlogged=false] -> minecraft:air
  structure blocks changed: 3; natural-decoration-only differences ignored: 1
== diff world_A vs world_C
  154 112 158: minecraft:chest[facing=east,type=single,waterlogged=false] -> minecraft:lodestone
  476 138 168: minecraft:chest[facing=north,type=single,waterlogged=false] -> minecraft:lodestone
  797 114 167: minecraft:chest[facing=north,type=single,waterlogged=false] -> minecraft:lodestone
  structure blocks changed: 3; natural-decoration-only differences ignored: 2
== diff world_A vs world_D
  154 112 158: minecraft:chest[facing=east,type=single,waterlogged=false] -> minecraft:air
  476 138 168: minecraft:chest[facing=north,type=single,waterlogged=false] -> minecraft:air
  797 114 167: minecraft:chest[facing=north,type=single,waterlogged=false] -> minecraft:air
  structure blocks changed: 3; natural-decoration-only differences ignored: 1
== diff world_A vs world_E
  154 112 158: minecraft:chest[facing=east,type=single,waterlogged=false] -> minecraft:air
  476 138 168: minecraft:chest[facing=north,type=single,waterlogged=false] -> minecraft:air
  797 114 167: minecraft:chest[facing=north,type=single,waterlogged=false] -> minecraft:air
  structure blocks changed: 3; natural-decoration-only differences ignored: 2
```
