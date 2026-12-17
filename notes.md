# Results: TOML config for tower waystones on `26.3-forge`

- Branch: `feat/waystone-toml-26.3-forge` (from `origin/26.3-forge` at `93b7000a42fdf20b2b150374cd5e5ed2b69718f6`)
- Commit: `e3f7db319e908ed465cc1716cfef7a4f854ea1f2`
- mod_version: `1.2.3` -> `1.2.4`
- Jar (name exactly as Gradle produced it): `totw_modded-forge-26.3-1.2.4.jar`
- sha256: `2cb65ef736bb1a085a9e9181921f6621e32e0f5c4c635c4435ab564059e802a1`
- Datapack zip: `no-waystones-26.3.zip` (contents of `optional-datapacks/no-waystones`, not in the jar)
- Waystones in the dev runtime: **stand-in used**. Modrinth (project LOpKHB2A) has no Waystones build for Forge 26.3 (checked via the API on 2026-12-17: Forge builds stop before 26.x; only Fabric and NeoForge have 26.1.2-26.4 builds), and build.gradle has no Waystones/Balm dev dependency. A temporary test-only datapack overrode the tag `totw_modded:tower_waystones` with `{"replace": true, "values": ["minecraft:chest"]}`, so the processor acts on the tower chest. Nothing of Waystones was downloaded or committed.

## Summary (stand-in: the target is the tower chest)

| Case | Config | Chest spot (regular / desert / jungle) | Result |
|---|---|---|---|
| A | defaults, file freshly generated | chest, loot table kept | pass |
| B | waystones=false, minecraft:air | air, nothing else in the tower changed | pass |
| C | waystones=false, minecraft:lodestone | lodestone (no block entity) | pass |
| D | waystones=false, minecraft:not_a_real_block | air; booted; exactly 1 WARN; no crash | pass |
| E | defaults + no-waystones datapack in the world | air (datapack wins over the config) | pass |

The real waystone spots (from the templates: 4 blocks in front of the chest) are air in every case, because Waystones is not installed and the game drops unknown template blocks.

## API differences handled (vs the 1.20.1 reference)

- `ResourceLocation` is `net.minecraft.resources.Identifier` on 26.x: `Identifier.tryParse` in TotwConfig, `Identifier.fromNamespaceAndPath` for the tag key.
- `StructureProcessor` is now an interface (was an abstract class), and the registry `Registries.STRUCTURE_PROCESSOR` holds `MapCodec<? extends StructureProcessor>` directly (no `StructureProcessorType`). The processor `implements StructureProcessor`, registers `MapCodec.unit(() -> INSTANCE)` through `DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, MODID)` under `waystone_config`, and returns it from `codec()` (was `getType()`).
- `processBlock` has a new signature: `(level, targetPosition, referencePos, templateRelativePos, processedBlockInfo, settings, template)`; the processed block info (the 1.20.1 `relativeBlockInfo`) is the one the logic reads and replaces. `StructureBlockInfo` is still a record. `@Nullable` from `org.jspecify.annotations`.
- `DirectionProperty` no longer exists (facing is an `EnumProperty<Direction>`): `copyFacing` checks `getValueClass() == Direction.class` instead of `instanceof DirectionProperty`. Same result.
- Forge 66 mod constructor (same as Forge 65 on 26.2) takes `FMLJavaModLoadingContext context`; config registered with `context.registerConfig(ModConfig.Type.COMMON, TotwConfig.SPEC)`; the DeferredRegister is registered on `context.getModBusGroup()` (EventBus 7 `BusGroup`); listeners use `ModConfigEvent.Reloading.getBus(modBusGroup).addListener(...)` and `ServerAboutToStartEvent.BUS.addListener(...)` (no more `MinecraftForge.EVENT_BUS` / `IEventBus`).
- `ForgeConfigSpec`, `ForgeRegistries.BLOCKS`, `BlockTags.create(Identifier)` and `BlockState.is(TagKey)` work as on 1.20.1. TotwConfig is otherwise identical (same option names, defaults and comments).
- Data folders: the tag is at `data/totw_modded/tags/block/tower_waystones.json` (singular, as on 1.21+); `worldgen/template_pool` and `worldgen/processor_list` unchanged. The README path to the tag file was updated to `tags/block/`.
- `pack.mcmeta` for 26.x uses `min_format` / `max_format` (data pack format 121.0 for 26.3), same style as the mod's own `pack.mcmeta`.
- 26.x saves the overworld under `<world>/dimensions/minecraft/overworld/region` (only matters for the test tooling).
- New on 26.3: block states in JSON use `"id"` instead of `"Name"` (the codec takes `"minecraft:air"` or `{"id": "minecraft:air", "properties": {...}}`; `{"Name": ...}` is rejected). The no-waystones datapack therefore uses `"output_state": {"id": "minecraft:air"}`, and the README example uses `"id": "minecraft:lodestone"`. With the old `"Name"` form the world fails to load on 26.3 (see "Case E, first attempt" below). The mod's own data has no `"Name"` block states, so nothing else needed changing.
- New on 26.3: saved chunk palettes leave out default property values (only matters for the test tooling; e.g. a north-facing chest is saved as plain `minecraft:chest`).
- Java code: identical to the 26.2 port (the 26.3 `StructureProcessor`, `Registries.STRUCTURE_PROCESSOR` and Forge APIs are unchanged from 26.2).

## Changed files

```
 gradle.properties                                                                           |   2 +-
 optional-datapacks/README.md                                                                |  30 +++++++++++++++++++++++++++
 optional-datapacks/no-waystones/data/totw_modded/worldgen/processor_list/waystone_swap.json |  24 ++++++++++++++++++++++
 optional-datapacks/no-waystones/pack.mcmeta                                                 |  10 +++++++++
 src/main/java/net/celsiusqc/totw_modded/TowersOfTheWildModded.java                          |  31 ++++++++++++++++++++++++++--
 src/main/java/net/celsiusqc/totw_modded/config/TotwConfig.java                              | 104 +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 src/main/java/net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.java               | 111 ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 src/main/resources/data/totw_modded/tags/block/tower_waystones.json                         |  29 ++++++++++++++++++++++++++
 src/main/resources/data/totw_modded/worldgen/processor_list/waystone_swap.json              |   7 +++++++
 src/main/resources/data/totw_modded/worldgen/template_pool/aether/aether_skyroot_1.json     |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/aether/aether_skyroot_2.json     |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/badlands/bottom.json             |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/badlands/top.json                |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/derelict/bottom.json             |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/derelict/top.json                |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/derelict_grass/bottom.json       |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/derelict_grass/top.json          |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/desert/bottom.json               |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/desert/top.json                  |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/end/bottom.json                  |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/end/top.json                     |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/everbright/bottom.json           |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/everbright/top.json              |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/everdawn/bottom.json             |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/everdawn/top.json                |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/glacio/bottom.json               |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/ice/bottom.json                  |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/ice/top.json                     |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/jungle/bottom.json               |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/jungle/top.json                  |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/mars/bottom.json                 |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/mercury/bottom.json              |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/moon/bottom.json                 |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/nether/bottom.json               |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/ocean/bottom.json                |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/ocean/top.json                   |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/ocean_warm/bottom.json           |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/ocean_warm/top.json              |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/ratlantis/bottom.json            |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/ratlantis/top.json               |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/regular/bottom.json              |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/regular/top.json                 |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/tw_canopy/bottom.json            |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/tw_canopy/top.json               |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/tw_mangrove/bottom.json          |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/tw_mangrove/top.json             |   2 +-
 src/main/resources/data/totw_modded/worldgen/template_pool/venus/bottom.json                |   2 +-
 47 files changed, 383 insertions(+), 41 deletions(-)
```

## Template pools

"processors": "minecraft:empty" before: 38, after: 0. "totw_modded:waystone_swap" after: 38. Elements using any other processor list: 0 (none left alone).
Files changed (38, one element each):

```
src/main/resources/data/totw_modded/worldgen/template_pool/aether/aether_skyroot_1.json
src/main/resources/data/totw_modded/worldgen/template_pool/aether/aether_skyroot_2.json
src/main/resources/data/totw_modded/worldgen/template_pool/badlands/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/badlands/top.json
src/main/resources/data/totw_modded/worldgen/template_pool/derelict/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/derelict/top.json
src/main/resources/data/totw_modded/worldgen/template_pool/derelict_grass/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/derelict_grass/top.json
src/main/resources/data/totw_modded/worldgen/template_pool/desert/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/desert/top.json
src/main/resources/data/totw_modded/worldgen/template_pool/end/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/end/top.json
src/main/resources/data/totw_modded/worldgen/template_pool/everbright/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/everbright/top.json
src/main/resources/data/totw_modded/worldgen/template_pool/everdawn/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/everdawn/top.json
src/main/resources/data/totw_modded/worldgen/template_pool/glacio/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/ice/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/ice/top.json
src/main/resources/data/totw_modded/worldgen/template_pool/jungle/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/jungle/top.json
src/main/resources/data/totw_modded/worldgen/template_pool/mars/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/mercury/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/moon/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/nether/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/ocean/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/ocean/top.json
src/main/resources/data/totw_modded/worldgen/template_pool/ocean_warm/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/ocean_warm/top.json
src/main/resources/data/totw_modded/worldgen/template_pool/ratlantis/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/ratlantis/top.json
src/main/resources/data/totw_modded/worldgen/template_pool/regular/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/regular/top.json
src/main/resources/data/totw_modded/worldgen/template_pool/tw_canopy/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/tw_canopy/top.json
src/main/resources/data/totw_modded/worldgen/template_pool/tw_mangrove/bottom.json
src/main/resources/data/totw_modded/worldgen/template_pool/tw_mangrove/top.json
src/main/resources/data/totw_modded/worldgen/template_pool/venus/bottom.json
```

## Build

```
$ ./gradlew clean build      # Java 25 toolchain (Gradle foojay resolver), Gradle wrapper of the branch
BUILD SUCCESSFUL
$ ls build/libs
totw_modded-forge-26.3-1.2.4.jar
$ sha256sum totw_modded-forge-26.3-1.2.4.jar
2cb65ef736bb1a085a9e9181921f6621e32e0f5c4c635c4435ab564059e802a1  totw_modded-forge-26.3-1.2.4.jar
$ unzip -l totw_modded-forge-26.3-1.2.4.jar | grep -E 'TotwConfig|WaystoneConfigProcessor|TowersOfTheWildModded.class|tower_waystones|processor_list'
      636  1980-02-01 00:00   data/totw_modded/tags/block/tower_waystones.json
        0  1980-02-01 00:00   data/totw_modded/worldgen/processor_list/
      110  1980-02-01 00:00   data/totw_modded/worldgen/processor_list/waystone_swap.json
     3459  1980-02-01 00:00   net/celsiusqc/totw_modded/TowersOfTheWildModded.class
     5752  1980-02-01 00:00   net/celsiusqc/totw_modded/config/TotwConfig.class
     9133  1980-02-01 00:00   net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class
```

`optional-datapacks/no-waystones/pack.mcmeta` (Minecraft 26.3 client version.json pack_version: data_major 121, data_minor 0 (resource 97.1)):

```json
{
    "pack": {
        "description": "Towers of the Wild Modded: towers without waystones",
        "min_format": [
            121,
            0
        ],
        "max_format": 121
    }
}
```

## Dev server setup (nothing of this committed)

- `./gradlew runServer` (the branch's `server` run, `--nogui`), working dir `run/` (git-ignored).
- `run/eula.txt`: `eula=true`; `run/server.properties`: `online-mode=false`, `level-seed=12345`, a new `level-name` per case (fresh world each time), RCON on 127.0.0.1:25575 (Gradle does not forward stdin).
- `run/config/totw_modded-common.toml` deleted (A, E) or written (B, C, D) before each start; server stopped (`stop` over RCON) and started again for every case.
- Datapacks copied into `run/world_<case>/datapacks/` before the world was created; `datapack list` shows them enabled.
- Stand-in datapack (test only): `pack.mcmeta` with the same min/max format as below, plus `data/totw_modded/tags/block/tower_waystones.json` = `{"replace": true, "values": ["minecraft:chest"]}`.
- Spots found once in scout world `world_A0` (defaults + stand-in) by reading the saved region files: the `tower_chest` block entity near each tower, waystone spot = 4 blocks in the direction the chest faces:

```
{
 "regular": {
  "chest": [
   154,
   112,
   158
  ],
  "chest_state": "minecraft:chest[facing=east,type=single,waterlogged=false]",
  "waystone_lower": [
   158,
   112,
   158
  ],
  "waystone_upper": [
   158,
   113,
   158
  ],
  "lower_now": "minecraft:air",
  "upper_now": "minecraft:air",
  "below_lower": "minecraft:dark_prismarine"
 },
 "desert": {
  "chest": [
   476,
   138,
   168
  ],
  "chest_state": "minecraft:chest",
  "waystone_lower": [
   476,
   138,
   164
  ],
  "waystone_upper": [
   476,
   139,
   164
  ],
  "lower_now": "minecraft:air",
  "upper_now": "minecraft:air",
  "below_lower": "minecraft:sandstone"
 },
 "jungle": {
  "chest": [
   797,
   114,
   167
  ],
  "chest_state": "minecraft:chest",
  "waystone_lower": [
   797,
   114,
   163
  ],
  "waystone_upper": [
   797,
   115,
   163
  ],
  "lower_now": "minecraft:air",
  "upper_now": "minecraft:air",
  "below_lower": "minecraft:dark_prismarine"
 }
}
```

Commands sent in every case A-E (each `execute if block` prints Test passed / Test failed):

```
forceload add 96 96 223 223
forceload add 416 96 543 223
forceload add 736 96 863 223
place structure totw_modded:regular 160 100 160
place structure totw_modded:desert 480 100 160
place structure totw_modded:jungle 800 100 160
execute if block 154 112 158 minecraft:chest
execute if block 154 112 158 minecraft:air
execute if block 154 112 158 minecraft:lodestone
data get block 154 112 158
execute if block 158 112 158 minecraft:air
execute if block 158 113 158 minecraft:air
execute if block 476 138 168 minecraft:chest
execute if block 476 138 168 minecraft:air
execute if block 476 138 168 minecraft:lodestone
data get block 476 138 168
execute if block 476 138 164 minecraft:air
execute if block 476 139 164 minecraft:air
execute if block 797 114 167 minecraft:chest
execute if block 797 114 167 minecraft:air
execute if block 797 114 167 minecraft:lodestone
data get block 797 114 167
execute if block 797 114 163 minecraft:air
execute if block 797 115 163 minecraft:air
datapack list
save-all flush
```

## Scout run (defaults + stand-in, to find the spots)

```
=== case A0: config before start ===
(no config file; Forge will generate defaults)
=== world datapacks folder ===
standin-tower-waystones-chest
gradle PID 3909
SERVER READY after 21s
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

> datapack list
There are 4 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:forge], [file/standin-tower-waystones-chest (world)]
There are no more data packs available

> save-all flush
Saving the game (this may take a moment!)
Saved the game

> stop
server/gradle exit code 0
=== config after run ===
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
=== log lines: WARN/ERROR mentioning totw_modded|waystone_config|processor|replacementBlock ===
[17Dec2026 04:17:34.940] [main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Configuration file <repo>/run/config/totw_modded-common.toml is not correct. Correcting
[17Dec2026 04:17:34.944] [main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Incorrect key replacementBlock was corrected from null to its default, minecraft:air. 
=== all WARN/ERROR count ===
27
```

## Case A: defaults, config freshly generated

Generated `run/config/totw_modded-common.toml`, in full:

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
=== case A: config before start ===
(no config file; Forge will generate defaults)
=== world datapacks folder ===
standin-tower-waystones-chest
gradle PID 4135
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

> execute if block 154 112 158 minecraft:chest
Test passed

> execute if block 154 112 158 minecraft:air
Test failed

> execute if block 154 112 158 minecraft:lodestone
Test failed

> data get block 154 112 158
154, 112, 158 has the following block data: {LootTable: "totw_modded:tower_chest", components: {}, x: 154, y: 112, z: 158, id: "minecraft:chest", LootTableSeed: 3767858304962015841L}

> execute if block 158 112 158 minecraft:air
Test passed

> execute if block 158 113 158 minecraft:air
Test passed

> execute if block 476 138 168 minecraft:chest
Test passed

> execute if block 476 138 168 minecraft:air
Test failed

> execute if block 476 138 168 minecraft:lodestone
Test failed

> data get block 476 138 168
476, 138, 168 has the following block data: {LootTable: "totw_modded:tower_chest", components: {}, x: 476, y: 138, z: 168, id: "minecraft:chest", LootTableSeed: -8713842140818361629L}

> execute if block 476 138 164 minecraft:air
Test passed

> execute if block 476 139 164 minecraft:air
Test passed

> execute if block 797 114 167 minecraft:chest
Test passed

> execute if block 797 114 167 minecraft:air
Test failed

> execute if block 797 114 167 minecraft:lodestone
Test failed

> data get block 797 114 167
797, 114, 167 has the following block data: {LootTable: "totw_modded:tower_chest", components: {}, x: 797, y: 114, z: 167, id: "minecraft:chest", LootTableSeed: -2122471674237930684L}

> execute if block 797 114 163 minecraft:air
Test passed

> execute if block 797 115 163 minecraft:air
Test passed

> datapack list
There are 4 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:forge], [file/standin-tower-waystones-chest (world)]
There are no more data packs available

> save-all flush
Saving the game (this may take a moment!)
Saved the game

> stop
server/gradle exit code 0
=== config after run ===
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
=== log lines: WARN/ERROR mentioning totw_modded|waystone_config|processor|replacementBlock ===
[17Dec2026 04:18:09.764] [main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Configuration file <repo>/run/config/totw_modded-common.toml is not correct. Correcting
[17Dec2026 04:18:09.767] [main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Incorrect key replacementBlock was corrected from null to its default, minecraft:air. 
=== all WARN/ERROR count ===
22
```

## Case B: waystones=false, replacementBlock "minecraft:air"

```
=== case B: config before start ===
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
=== world datapacks folder ===
standin-tower-waystones-chest
gradle PID 4345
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

> execute if block 154 112 158 minecraft:chest
Test failed

> execute if block 154 112 158 minecraft:air
Test passed

> execute if block 154 112 158 minecraft:lodestone
Test failed

> data get block 154 112 158
The target block is not a block entity

> execute if block 158 112 158 minecraft:air
Test passed

> execute if block 158 113 158 minecraft:air
Test passed

> execute if block 476 138 168 minecraft:chest
Test failed

> execute if block 476 138 168 minecraft:air
Test passed

> execute if block 476 138 168 minecraft:lodestone
Test failed

> data get block 476 138 168
The target block is not a block entity

> execute if block 476 138 164 minecraft:air
Test passed

> execute if block 476 139 164 minecraft:air
Test passed

> execute if block 797 114 167 minecraft:chest
Test failed

> execute if block 797 114 167 minecraft:air
Test passed

> execute if block 797 114 167 minecraft:lodestone
Test failed

> data get block 797 114 167
The target block is not a block entity

> execute if block 797 114 163 minecraft:air
Test passed

> execute if block 797 115 163 minecraft:air
Test passed

> datapack list
There are 4 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:forge], [file/standin-tower-waystones-chest (world)]
There are no more data packs available

> save-all flush
Saving the game (this may take a moment!)
Saved the game

> stop
server/gradle exit code 0
=== config after run ===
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
=== log lines: WARN/ERROR mentioning totw_modded|waystone_config|processor|replacementBlock ===
(none)
=== all WARN/ERROR count ===
19
```

## Case C: waystones=false, replacementBlock "minecraft:lodestone"

```
=== case C: config before start ===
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
=== world datapacks folder ===
standin-tower-waystones-chest
gradle PID 4549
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

> execute if block 154 112 158 minecraft:chest
Test failed

> execute if block 154 112 158 minecraft:air
Test failed

> execute if block 154 112 158 minecraft:lodestone
Test passed

> data get block 154 112 158
The target block is not a block entity

> execute if block 158 112 158 minecraft:air
Test passed

> execute if block 158 113 158 minecraft:air
Test passed

> execute if block 476 138 168 minecraft:chest
Test failed

> execute if block 476 138 168 minecraft:air
Test failed

> execute if block 476 138 168 minecraft:lodestone
Test passed

> data get block 476 138 168
The target block is not a block entity

> execute if block 476 138 164 minecraft:air
Test passed

> execute if block 476 139 164 minecraft:air
Test passed

> execute if block 797 114 167 minecraft:chest
Test failed

> execute if block 797 114 167 minecraft:air
Test failed

> execute if block 797 114 167 minecraft:lodestone
Test passed

> data get block 797 114 167
The target block is not a block entity

> execute if block 797 114 163 minecraft:air
Test passed

> execute if block 797 115 163 minecraft:air
Test passed

> datapack list
There are 4 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:forge], [file/standin-tower-waystones-chest (world)]
There are no more data packs available

> save-all flush
Saving the game (this may take a moment!)
Saved the game

> stop
server/gradle exit code 0
=== config after run ===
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
=== log lines: WARN/ERROR mentioning totw_modded|waystone_config|processor|replacementBlock ===
(none)
=== all WARN/ERROR count ===
19
```

## Case D: waystones=false, replacementBlock "minecraft:not_a_real_block"

WARN lines for the bad id in latest.log: 1

```
=== case D: config before start ===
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
=== world datapacks folder ===
standin-tower-waystones-chest
gradle PID 4762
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

> execute if block 154 112 158 minecraft:chest
Test failed

> execute if block 154 112 158 minecraft:air
Test passed

> execute if block 154 112 158 minecraft:lodestone
Test failed

> data get block 154 112 158
The target block is not a block entity

> execute if block 158 112 158 minecraft:air
Test passed

> execute if block 158 113 158 minecraft:air
Test passed

> execute if block 476 138 168 minecraft:chest
Test failed

> execute if block 476 138 168 minecraft:air
Test passed

> execute if block 476 138 168 minecraft:lodestone
Test failed

> data get block 476 138 168
The target block is not a block entity

> execute if block 476 138 164 minecraft:air
Test passed

> execute if block 476 139 164 minecraft:air
Test passed

> execute if block 797 114 167 minecraft:chest
Test failed

> execute if block 797 114 167 minecraft:air
Test passed

> execute if block 797 114 167 minecraft:lodestone
Test failed

> data get block 797 114 167
The target block is not a block entity

> execute if block 797 114 163 minecraft:air
Test passed

> execute if block 797 115 163 minecraft:air
Test passed

> datapack list
There are 4 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:forge], [file/standin-tower-waystones-chest (world)]
There are no more data packs available

> save-all flush
Saving the game (this may take a moment!)
Saved the game

> stop
server/gradle exit code 0
=== config after run ===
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
=== log lines: WARN/ERROR mentioning totw_modded|waystone_config|processor|replacementBlock ===
[17Dec2026 04:19:53.905] [Server thread/WARN] [net.celsiusqc.totw_modded.config.TotwConfig/]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
=== all WARN/ERROR count ===
20
```

## Case E: defaults + no-waystones datapack

```
=== case E: config before start ===
(no config file; Forge will generate defaults)
=== world datapacks folder ===
no-waystones
standin-tower-waystones-chest
gradle PID 5407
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

> execute if block 154 112 158 minecraft:chest
Test failed

> execute if block 154 112 158 minecraft:air
Test passed

> execute if block 154 112 158 minecraft:lodestone
Test failed

> data get block 154 112 158
The target block is not a block entity

> execute if block 158 112 158 minecraft:air
Test passed

> execute if block 158 113 158 minecraft:air
Test passed

> execute if block 476 138 168 minecraft:chest
Test failed

> execute if block 476 138 168 minecraft:air
Test passed

> execute if block 476 138 168 minecraft:lodestone
Test failed

> data get block 476 138 168
The target block is not a block entity

> execute if block 476 138 164 minecraft:air
Test passed

> execute if block 476 139 164 minecraft:air
Test passed

> execute if block 797 114 167 minecraft:chest
Test failed

> execute if block 797 114 167 minecraft:air
Test passed

> execute if block 797 114 167 minecraft:lodestone
Test failed

> data get block 797 114 167
The target block is not a block entity

> execute if block 797 114 163 minecraft:air
Test passed

> execute if block 797 115 163 minecraft:air
Test passed

> datapack list
There are 5 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:forge], [file/no-waystones (world)], [file/standin-tower-waystones-chest (world)]
There are no more data packs available

> save-all flush
Saving the game (this may take a moment!)
Saved the game

> stop
server/gradle exit code 0
=== config after run ===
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
=== log lines: WARN/ERROR mentioning totw_modded|waystone_config|processor|replacementBlock ===
[17Dec2026 04:22:19.330] [main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Configuration file <repo>/run/config/totw_modded-common.toml is not correct. Correcting
[17Dec2026 04:22:19.337] [main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Incorrect key replacementBlock was corrected from null to its default, minecraft:air. 
=== all WARN/ERROR count ===
22
```

## Case E, first attempt (datapack in the old block-state format, before the fix)

The first run of case E used the no-waystones datapack with `"output_state": {"Name": "minecraft:air"}` as on 1.20.1 / 26.2. The server refused to load the world (it never reached RCON; the server process was stopped by hand). Errors from latest.log:

```
java.lang.IllegalStateException: Unbound values in registry ResourceKey[minecraft:root / minecraft:worldgen/processor_list]: [totw_modded:waystone_swap]
java.lang.IllegalStateException: Failed to parse totw_modded:waystone_swap from pack file/no-waystones
Caused by: java.lang.IllegalStateException: Failed to parse either. First: Not a string: {"Name":"minecraft:air"}; Second: No key id in MapLike[{"Name":"minecraft:air"}]
[17Dec2026 04:20:26.314] [main/WARN] [net.minecraft.server.Main/]: Failed to load datapacks, can't proceed with server load. You can either fix your datapacks or reset to vanilla with --safeMode
```

After changing the datapack to `"output_state": {"id": "minecraft:air"}` (commit above), case E was run again on a fresh world: the result shown above.

Log check: in every case the only WARN/ERROR lines mentioning totw_modded, waystone_config, processor or replacementBlock are Forge's own "is not correct. Correcting" / "was corrected from null to its default" lines when the config file is freshly generated (A0, A, E), and the single expected replacementBlock warning in D. The other WARN/ERROR lines are the usual dev-server ones (offline mode, forge-server.toml generated per world, Minecraft services / Yggdrasil key fetch without network, assets URL, "Can't keep up").

## Nothing else changed

Every block state compared in the tower top-piece box (13x13 around the waystone column, waystone y-19 to y+7), read from the saved region files. A vs A0 (two default worlds) shows the comparison is stable; B to E differ from A only at the chest spot:

```
== world_A vs world_A0
regular: 4563 blocks compared, 0 differ
desert: 4563 blocks compared, 0 differ
jungle: 4563 blocks compared, 0 differ
== world_A vs world_B
regular: 4563 blocks compared, 1 differ
  154 112 158: minecraft:chest[facing=east,type=single,waterlogged=false] -> minecraft:air
desert: 4563 blocks compared, 1 differ
  476 138 168: minecraft:chest -> minecraft:air
jungle: 4563 blocks compared, 1 differ
  797 114 167: minecraft:chest -> minecraft:air
== world_A vs world_C
regular: 4563 blocks compared, 1 differ
  154 112 158: minecraft:chest[facing=east,type=single,waterlogged=false] -> minecraft:lodestone
desert: 4563 blocks compared, 1 differ
  476 138 168: minecraft:chest -> minecraft:lodestone
jungle: 4563 blocks compared, 1 differ
  797 114 167: minecraft:chest -> minecraft:lodestone
== world_A vs world_D
regular: 4563 blocks compared, 1 differ
  154 112 158: minecraft:chest[facing=east,type=single,waterlogged=false] -> minecraft:air
desert: 4563 blocks compared, 1 differ
  476 138 168: minecraft:chest -> minecraft:air
jungle: 4563 blocks compared, 1 differ
  797 114 167: minecraft:chest -> minecraft:air
== world_A vs world_E
regular: 4563 blocks compared, 1 differ
  154 112 158: minecraft:chest[facing=east,type=single,waterlogged=false] -> minecraft:air
desert: 4563 blocks compared, 1 differ
  476 138 168: minecraft:chest -> minecraft:air
jungle: 4563 blocks compared, 1 differ
  797 114 167: minecraft:chest -> minecraft:air
```

(Outside the tower, natural terrain such as leaf `distance` values and ore veins differs a little between any two fresh worlds, including two default ones, so the comparison is limited to the tower.)
