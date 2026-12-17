# Results: TOML config for tower waystones, 26.3-neoforge

- Branch: `feat/waystone-toml-26.3-neoforge` (based on `origin/26.3-neoforge`)
- Commit: `5067aafa4aeb705ecaa25f1de36c11c227c38815`
- mod_version: `1.2.2` -> `1.2.3`
- Jar: `totw_modded-neoforge-26.3-1.2.3.jar` (`./gradlew clean build`, Java 25.0.5.1+2, from the committed source)
- sha256: `fe21d08a837102d177cb1c11138f5084bc5f5455dbc1669ff352245e81f7550e`
- Optional datapack zip: `no-waystones-26.3.zip` (sha256 `620d91230b49e89c1038725bf217faf105a378a37631c185833f1292923cfa16`)
- Dev runtime mods: Waystones 26.3.0.4 (waystones-neoforge-26.3-26.3.0.4.jar), Balm 26.3.0.4 (balm-neoforge-26.3-26.3.0.4.jar) and Shogi 26.3.0.3 (shogi-neoforge-26.3-26.3.0.3.jar, also a required dependency of this Waystones build), from Modrinth

## Summary

| Case | Config | Lower spot | Upper spot | Chest | Result |
|---|---|---|---|---|---|
| A | defaults (file freshly generated) | waystone | waystone | yes | pass |
| B | waystones=false, minecraft:air | air | air | yes | pass |
| C | waystones=false, minecraft:lodestone | lodestone | air | yes | pass |
| D | waystones=false, minecraft:not_a_real_block | air | air | yes | pass, booted, 1 WARN, no crash |
| E | defaults + no-waystones datapack in the world | air | air | yes | pass, datapack wins |
| extra | waystones=false, minecraft:oak_door | oak_door lower, waystone's facing | oak_door upper | yes | pass |

Per-case "Test passed / Test failed" lines are in full below; every expected check passed in every case.

## API differences handled (vs the 1.20.1 Forge reference)

- Loader: NeoForge instead of Forge. `ModConfigSpec` (`net.neoforged.neoforge.common.ModConfigSpec`) instead of `ForgeConfigSpec`.
- **Config type renamed in NeoForge 26.3 (FML 12)**: `ModConfig.Type.COMMON` no longer exists; the types are now LOCAL, CLIENT, SYNCED and STARTUP. LOCAL is the old COMMON: loaded from the `config/` folder during mod loading, never synced (NeoForge registers its own former common config as LOCAL too). Its default file name would be `totw_modded-local.toml`, so the config is registered with an explicit name to keep `config/totw_modded-common.toml`: `modContainer.registerConfig(ModConfig.Type.LOCAL, TotwConfig.SPEC, MODID + "-common.toml")`. Case A shows the file generated at `run/config/totw_modded-common.toml` with the same contents. The `@Mod` constructor now takes `(IEventBus modBus, ModContainer modContainer)`. Server event listener on `NeoForge.EVENT_BUS` (`ServerAboutToStartEvent`), config reload listener `ModConfigEvent.Reloading` on the mod bus. Same option names, defaults and comments (compare the sample TOML).
- **Processor API changed in 26.2** (same on 26.3): `StructureProcessor` is now an interface (was an abstract class), the `StructureProcessorType` wrapper is gone, and the `worldgen/structure_processor` registry holds the processors' `MapCodec`s directly. So the processor `implements StructureProcessor`, returns its `MapCodec` from `codec()` (instead of `getType()`), and is registered with `DeferredRegister<MapCodec<? extends StructureProcessor>>` on `Registries.STRUCTURE_PROCESSOR` (a `DeferredHolder` instead of `RegistryObject`). The JSON id stays `totw_modded:waystone_config`.
- `processBlock` has a new parameter list since 26.2: `(level, targetPosition, referencePos, templateRelativePos, processedBlockInfo, settings)`. The processor still works on the processed block info, as on 1.20.1. `@Nullable` is now `org.jspecify.annotations.Nullable`.
- `ResourceLocation` is called `Identifier` (`Identifier.fromNamespaceAndPath`, `Identifier.tryParse`). Block lookup uses `BuiltInRegistries.BLOCK.containsKey/getValue` instead of `ForgeRegistries.BLOCKS`.
- `DirectionProperty` no longer exists (facing is an `EnumProperty<Direction>`); the facing copy checks `EnumProperty` with value class `Direction`. Behaviour is the same (checked by the extra door case: doors face east/south/north like each waystone).
- `StructureTemplate.StructureBlockInfo` is a record (as on 1.20.1), constructor `(pos, state, nbt)` unchanged; null NBT still drops the waystone's block-entity data.
- `processBlock(...)` is still reached from NeoForge's `process(...)` default, which `StructureTemplate` calls for every block, so the override is kept; javac notes it as deprecated by NeoForge. No behaviour change.
- Data folders: tag at `data/totw_modded/tags/block/tower_waystones.json` (singular `block`, 1.21+ layout); processor list stays at `worldgen/processor_list/`, pools at `worldgen/template_pool/`. The README path was updated to `tags/block/`.
- **Waystones block ids changed in Waystones 26.x**: the tower templates contain `waystones:waystone`, `waystones:sandy_waystone`, `waystones:mossy_waystone`, but Waystones 26.x loads them as `waystones:andesite_waystone`, `waystones:sandstone_waystone`, `waystones:mossy_andesite_waystone` (seen in the saved world). The 1.20.1 tag would not match those, so the tag keeps the six 1.20.1 ids and adds the current Waystones ids (all `required: false`): andesite_waystone, mossy_andesite_waystone, sandstone_waystone, mud_bricks_waystone, prismarine_waystone, purpur_waystone, red_nether_bricks_waystone. Case A shows `#totw_modded:tower_waystones` matches the placed waystones; without Waystones installed every entry is optional, so the tag still loads.
- Optional datapack `pack.mcmeta`: Minecraft 26.3 reports data pack version 121.0 (from the server jar's version.json), and packs this new use `min_format` / `max_format` instead of `pack_format`. Used `"min_format": [121, 0], "max_format": [121, 0]`. Case E shows the pack listed as enabled with no incompatibility warning.
- **Block-state JSON format changed in 26.3**: a block state in data JSON is now either a plain id string (`"minecraft:air"`) or `{"id": ..., "properties": {...}}`; the old `{"Name": "minecraft:air"}` is rejected. With the 1.20.1 datapack file unchanged, case E did not boot on the first try:
  ```
  [Worker-Main-3/ERROR] [minecraft/RegistryDataLoader]: Registry loading errors:
  java.lang.IllegalStateException: Unbound values in registry ResourceKey[minecraft:root / minecraft:worldgen/processor_list]: [totw_modded:waystone_swap]
  >> Errors in element totw_modded:waystone_swap:
  java.lang.IllegalStateException: Failed to parse totw_modded:waystone_swap from pack file/no-waystones-26.3.zip
  Caused by: java.lang.IllegalStateException: Failed to parse either. First: Not a string: {"Name":"minecraft:air"}; Second: No key id in MapLike[{"Name":"minecraft:air"}]
  ```
  Fixed in this branch only: the no-waystones datapack now uses `"output_state": "minecraft:air"`, and the README example uses `"output_state": "minecraft:lodestone"`. Case E was re-run in a fresh world and passes (output below). The mod jar itself has no block-state JSON, so it was not affected (cases A to D and extra passed before the fix).
- Dev runtime: Waystones 26.3.0.4 with Balm 26.3.0.4 and Shogi 26.3.0.3 loaded on this branch's NeoForge 26.3.0.119 with no version problem.

## Changed files

```
 gradle.properties                                  |   2 +-
 optional-datapacks/README.md                       |  28 ++++++
 .../worldgen/processor_list/waystone_swap.json     |  22 ++++
 optional-datapacks/no-waystones/pack.mcmeta        |   7 ++
 .../totw_modded/TowersOfTheWildModded.java         |  33 +++++-
 .../celsiusqc/totw_modded/config/TotwConfig.java   | 104 +++++++++++++++++++
 .../worldgen/WaystoneConfigProcessor.java          | 112 +++++++++++++++++++++
 .../totw_modded/tags/block/tower_waystones.json    |  57 +++++++++++
 .../worldgen/processor_list/waystone_swap.json     |   7 ++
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
 47 files changed, 407 insertions(+), 41 deletions(-)
```

## Template pools

- Elements using "processors": "minecraft:empty" before: **38** (in 38 files; 38 elements in total).
- After: **0** use minecraft:empty, **38** use "totw_modded:waystone_swap". No element used any other processor list, so nothing was left out.

Files changed (one element each):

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

## Build

```
$ ./gradlew clean build
BUILD SUCCESSFUL in 6s
$ ls build/libs
totw_modded-neoforge-26.3-1.2.3.jar
$ sha256sum totw_modded-neoforge-26.3-1.2.3.jar
fe21d08a837102d177cb1c11138f5084bc5f5455dbc1669ff352245e81f7550e  totw_modded-neoforge-26.3-1.2.3.jar
$ unzip -l totw_modded-neoforge-26.3-1.2.3.jar | grep -E 'TotwConfig|WaystoneConfigProcessor|TowersOfTheWildModded.class|tower_waystones|processor_list'
     3123  1980-02-01 00:00   net/celsiusqc/totw_modded/TowersOfTheWildModded.class
     5763  1980-02-01 00:00   net/celsiusqc/totw_modded/config/TotwConfig.class
     9151  1980-02-01 00:00   net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class
     1354  1980-02-01 00:00   data/totw_modded/tags/block/tower_waystones.json
        0  1980-02-01 00:00   data/totw_modded/worldgen/processor_list/
      110  1980-02-01 00:00   data/totw_modded/worldgen/processor_list/waystone_swap.json
$ unzip -p totw_modded-neoforge-26.3-1.2.3.jar data/totw_modded/worldgen/processor_list/waystone_swap.json
{
    "processors": [
        {
            "processor_type": "totw_modded:waystone_config"
        }
    ]
}
```

## Dev server setup

- `./gradlew runServer` (the branch's `server` run already passes `--nogui`), Java 25.
- `run/eula.txt` eula=true; `run/server.properties`: online-mode=false, level-seed=12345, a new level-name per case (fresh world each time), RCON on 127.0.0.1:25575 (Gradle does not forward stdin). Server stopped with RCON `stop` between cases.
- `run/mods`: Waystones 26.3.0.4 (waystones-neoforge-26.3-26.3.0.4.jar), Balm 26.3.0.4 (balm-neoforge-26.3-26.3.0.4.jar) and Shogi 26.3.0.3 (shogi-neoforge-26.3-26.3.0.3.jar, also a required dependency of this Waystones build), from Modrinth. Downloaded only for the test, not committed, not in this branch.
- Case A starts with no config file (NeoForge generates it). Cases B to E use that generated file with only the two values edited.
- Tower spots found once in a scratch world (world_A0, same seed, defaults) by reading the saved region files:
  - regular: andesite_waystone 158 112 158 (lower, facing east) / 158 113 158 (upper), chest 154 112 158
  - desert: sandstone_waystone 476 138 164 (lower, facing south) / 476 139 164 (upper), chest 476 138 168
  - jungle: mossy_andesite_waystone 797 114 163 (lower, facing north) / 797 115 163 (upper), chest 797 114 167
  - These match the 1.20.1 spots exactly. The templates store `waystones:waystone` / `sandy_waystone` / `mossy_waystone`; Waystones 26.x loads them as `andesite_waystone` / `sandstone_waystone` / `mossy_andesite_waystone` (see API notes).
  - Same spots as on 26.1.2.
  - Note: 26.3 saves chunk palettes in a new format (`{"": id}` or `{id, properties}` instead of `{Name, Properties}`); the region reader used for this was adjusted, results are unaffected.

Command list sent in every case except "extra" (`execute if block` prints Test passed / Test failed):

```
forceload add 96 96 223 223
forceload add 416 96 543 223
forceload add 736 96 863 223
place structure totw_modded:regular 160 100 160
place structure totw_modded:desert 480 100 160
place structure totw_modded:jungle 800 100 160
execute if block 158 112 158 waystones:andesite_waystone[half=lower]
execute if block 158 113 158 waystones:andesite_waystone[half=upper]
execute if block 158 112 158 #totw_modded:tower_waystones
execute if block 158 112 158 minecraft:air
execute if block 158 113 158 minecraft:air
execute if block 158 112 158 minecraft:lodestone
execute if block 154 112 158 minecraft:chest
data get block 158 112 158
execute if block 476 138 164 waystones:sandstone_waystone[half=lower]
execute if block 476 139 164 waystones:sandstone_waystone[half=upper]
execute if block 476 138 164 #totw_modded:tower_waystones
execute if block 476 138 164 minecraft:air
execute if block 476 139 164 minecraft:air
execute if block 476 138 164 minecraft:lodestone
execute if block 476 138 168 minecraft:chest
data get block 476 138 164
execute if block 797 114 163 waystones:mossy_andesite_waystone[half=lower]
execute if block 797 115 163 waystones:mossy_andesite_waystone[half=upper]
execute if block 797 114 163 #totw_modded:tower_waystones
execute if block 797 114 163 minecraft:air
execute if block 797 115 163 minecraft:air
execute if block 797 114 163 minecraft:lodestone
execute if block 797 114 167 minecraft:chest
data get block 797 114 163
datapack list
save-all flush
```

Command list for the extra door case:

```
forceload add 96 96 223 223
forceload add 416 96 543 223
forceload add 736 96 863 223
place structure totw_modded:regular 160 100 160
place structure totw_modded:desert 480 100 160
place structure totw_modded:jungle 800 100 160
execute if block 158 112 158 minecraft:oak_door[half=lower,facing=east]
execute if block 158 113 158 minecraft:oak_door[half=upper,facing=east]
execute if block 154 112 158 minecraft:chest
execute if block 476 138 164 minecraft:oak_door[half=lower,facing=south]
execute if block 476 139 164 minecraft:oak_door[half=upper,facing=south]
execute if block 476 138 168 minecraft:chest
execute if block 797 114 163 minecraft:oak_door[half=lower,facing=north]
execute if block 797 115 163 minecraft:oak_door[half=upper,facing=north]
execute if block 797 114 167 minecraft:chest
save-all flush
```

## Case A: defaults (config file freshly generated)

Generated `run/config/totw_modded-common.toml` (in full, also in sample-totw_modded-common.toml):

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
(no config file; NeoForge will generate defaults)
PID 10180
SERVER READY after 18s
> forceload add 96 96 223 223
  Marked 64 chunks in Overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked 64 chunks in Overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked 64 chunks in Overworld from [46, 6] to [53, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  Generated structure "totw_modded:regular" at 160, 100, 160
> place structure totw_modded:desert 480 100 160
  Generated structure "totw_modded:desert" at 480, 100, 160
> place structure totw_modded:jungle 800 100 160
  Generated structure "totw_modded:jungle" at 800, 100, 160
> execute if block 158 112 158 waystones:andesite_waystone[half=lower]
  Test passed
> execute if block 158 113 158 waystones:andesite_waystone[half=upper]
  Test passed
> execute if block 158 112 158 #totw_modded:tower_waystones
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
  158, 112, 158 has the following block data: {components: {}, StructurePlacement: 0b, x: 158, y: 112, Items: [], z: 158, id: "waystones:waystone", UUID: [I; 61246516, 864108800, -1655595207, 1702112341]}
> execute if block 476 138 164 waystones:sandstone_waystone[half=lower]
  Test passed
> execute if block 476 139 164 waystones:sandstone_waystone[half=upper]
  Test passed
> execute if block 476 138 164 #totw_modded:tower_waystones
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
  476, 138, 164 has the following block data: {components: {}, StructurePlacement: 0b, x: 476, y: 138, Items: [], z: 164, id: "waystones:waystone", UUID: [I; 461604119, 72828898, -1596655771, 1641945463]}
> execute if block 797 114 163 waystones:mossy_andesite_waystone[half=lower]
  Test passed
> execute if block 797 115 163 waystones:mossy_andesite_waystone[half=upper]
  Test passed
> execute if block 797 114 163 #totw_modded:tower_waystones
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
  797, 114, 163 has the following block data: {components: {}, StructurePlacement: 0b, x: 797, y: 114, Items: [], z: 163, id: "waystones:waystone", UUID: [I; 804934161, -1804517280, -2024386717, -855946186]}
> datapack list
  There are 2 data pack(s) enabled: [vanilla (built-in)], [mod_data]
  There are no more data packs available
> save-all flush
  Saving the game (this may take a moment!)
  Saved the game
EXIT 0
```

Log check:

```
--- A.txt.console.log: WARN/ERROR lines matching totw_modded|waystone_config|processor|replacementBlock
(none)
--- A.txt.latest.log: WARN/ERROR lines matching totw_modded|waystone_config|processor|replacementBlock
(none)
```

No NeoForge "Correcting" lines were printed for the brand-new config file in this case (NeoForge writes the new file silently).

## Case B: waystones = false, replacementBlock = "minecraft:air"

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
PID 10404
SERVER READY after 18s
> forceload add 96 96 223 223
  Marked 64 chunks in Overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked 64 chunks in Overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked 64 chunks in Overworld from [46, 6] to [53, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  Generated structure "totw_modded:regular" at 160, 100, 160
> place structure totw_modded:desert 480 100 160
  Generated structure "totw_modded:desert" at 480, 100, 160
> place structure totw_modded:jungle 800 100 160
  Generated structure "totw_modded:jungle" at 800, 100, 160
> execute if block 158 112 158 waystones:andesite_waystone[half=lower]
  Test failed
> execute if block 158 113 158 waystones:andesite_waystone[half=upper]
  Test failed
> execute if block 158 112 158 #totw_modded:tower_waystones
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
> execute if block 476 138 164 waystones:sandstone_waystone[half=lower]
  Test failed
> execute if block 476 139 164 waystones:sandstone_waystone[half=upper]
  Test failed
> execute if block 476 138 164 #totw_modded:tower_waystones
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
> execute if block 797 114 163 waystones:mossy_andesite_waystone[half=lower]
  Test failed
> execute if block 797 115 163 waystones:mossy_andesite_waystone[half=upper]
  Test failed
> execute if block 797 114 163 #totw_modded:tower_waystones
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
  There are 2 data pack(s) enabled: [vanilla (built-in)], [mod_data]
  There are no more data packs available
> save-all flush
  Saving the game (this may take a moment!)
  Saved the game
EXIT 0
```

Log check:

```
--- B.txt.console.log: WARN/ERROR lines matching totw_modded|waystone_config|processor|replacementBlock
(none)
--- B.txt.latest.log: WARN/ERROR lines matching totw_modded|waystone_config|processor|replacementBlock
(none)
```

Nothing else changed: block-by-block comparison of the saved world_A and world_B (three 61x61 boxes around the towers, y >= 64, every position where either world has a block used by the regular/desert/jungle tower templates):

```
158 112 158 waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:air
158 113 158 waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
476 138 164 waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:air
476 139 164 waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
797 114 163 waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false] -> minecraft:air
797 115 163 waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false] -> minecraft:air
tower-template block positions in first world: 3034 | changed: 6
```

Other differences between the two worlds are natural decoration placed in a different order (trees, ferns, podzol, lush-cave vines, ore blobs), none at a tower block.

## Case C: waystones = false, replacementBlock = "minecraft:lodestone"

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
PID 10623
SERVER READY after 18s
> forceload add 96 96 223 223
  Marked 64 chunks in Overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked 64 chunks in Overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked 64 chunks in Overworld from [46, 6] to [53, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  Generated structure "totw_modded:regular" at 160, 100, 160
> place structure totw_modded:desert 480 100 160
  Generated structure "totw_modded:desert" at 480, 100, 160
> place structure totw_modded:jungle 800 100 160
  Generated structure "totw_modded:jungle" at 800, 100, 160
> execute if block 158 112 158 waystones:andesite_waystone[half=lower]
  Test failed
> execute if block 158 113 158 waystones:andesite_waystone[half=upper]
  Test failed
> execute if block 158 112 158 #totw_modded:tower_waystones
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
> execute if block 476 138 164 waystones:sandstone_waystone[half=lower]
  Test failed
> execute if block 476 139 164 waystones:sandstone_waystone[half=upper]
  Test failed
> execute if block 476 138 164 #totw_modded:tower_waystones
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
> execute if block 797 114 163 waystones:mossy_andesite_waystone[half=lower]
  Test failed
> execute if block 797 115 163 waystones:mossy_andesite_waystone[half=upper]
  Test failed
> execute if block 797 114 163 #totw_modded:tower_waystones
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
  There are 2 data pack(s) enabled: [vanilla (built-in)], [mod_data]
  There are no more data packs available
> save-all flush
  Saving the game (this may take a moment!)
  Saved the game
EXIT 0
```

Log check:

```
--- C.txt.console.log: WARN/ERROR lines matching totw_modded|waystone_config|processor|replacementBlock
(none)
--- C.txt.latest.log: WARN/ERROR lines matching totw_modded|waystone_config|processor|replacementBlock
(none)
```

## Case D: waystones = false, replacementBlock = "minecraft:not_a_real_block"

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
PID 10841
SERVER READY after 18s
> forceload add 96 96 223 223
  Marked 64 chunks in Overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked 64 chunks in Overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked 64 chunks in Overworld from [46, 6] to [53, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  Generated structure "totw_modded:regular" at 160, 100, 160
> place structure totw_modded:desert 480 100 160
  Generated structure "totw_modded:desert" at 480, 100, 160
> place structure totw_modded:jungle 800 100 160
  Generated structure "totw_modded:jungle" at 800, 100, 160
> execute if block 158 112 158 waystones:andesite_waystone[half=lower]
  Test failed
> execute if block 158 113 158 waystones:andesite_waystone[half=upper]
  Test failed
> execute if block 158 112 158 #totw_modded:tower_waystones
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
> execute if block 476 138 164 waystones:sandstone_waystone[half=lower]
  Test failed
> execute if block 476 139 164 waystones:sandstone_waystone[half=upper]
  Test failed
> execute if block 476 138 164 #totw_modded:tower_waystones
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
> execute if block 797 114 163 waystones:mossy_andesite_waystone[half=lower]
  Test failed
> execute if block 797 115 163 waystones:mossy_andesite_waystone[half=upper]
  Test failed
> execute if block 797 114 163 #totw_modded:tower_waystones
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
  There are 2 data pack(s) enabled: [vanilla (built-in)], [mod_data]
  There are no more data packs available
> save-all flush
  Saving the game (this may take a moment!)
  Saved the game
EXIT 0
```

Log check:

```
--- D.txt.console.log: WARN/ERROR lines matching totw_modded|waystone_config|processor|replacementBlock
[04:32:27] [Server thread/WARN] [ne.ce.to.co.TotwConfig/]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
--- D.txt.latest.log: WARN/ERROR lines matching totw_modded|waystone_config|processor|replacementBlock
[17Dec2026 04:32:27.504] [Server thread/WARN] [net.celsiusqc.totw_modded.config.TotwConfig/]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
```

Exactly one WARN from the mod (count of the warning line in latest.log: 1); server booted and stopped normally (EXIT 0), no crash report:

```
run/crash-reports: (none)
```

## Case E: default config + no-waystones datapack in the world

```
=== case E: config before start ===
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
datapack in world: world_E/datapacks/no-waystones-26.3.zip
PID 11580
SERVER READY after 18s
> forceload add 96 96 223 223
  Marked 64 chunks in Overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked 64 chunks in Overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked 64 chunks in Overworld from [46, 6] to [53, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  Generated structure "totw_modded:regular" at 160, 100, 160
> place structure totw_modded:desert 480 100 160
  Generated structure "totw_modded:desert" at 480, 100, 160
> place structure totw_modded:jungle 800 100 160
  Generated structure "totw_modded:jungle" at 800, 100, 160
> execute if block 158 112 158 waystones:andesite_waystone[half=lower]
  Test failed
> execute if block 158 113 158 waystones:andesite_waystone[half=upper]
  Test failed
> execute if block 158 112 158 #totw_modded:tower_waystones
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
> execute if block 476 138 164 waystones:sandstone_waystone[half=lower]
  Test failed
> execute if block 476 139 164 waystones:sandstone_waystone[half=upper]
  Test failed
> execute if block 476 138 164 #totw_modded:tower_waystones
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
> execute if block 797 114 163 waystones:mossy_andesite_waystone[half=lower]
  Test failed
> execute if block 797 115 163 waystones:mossy_andesite_waystone[half=upper]
  Test failed
> execute if block 797 114 163 #totw_modded:tower_waystones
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
  There are 3 data pack(s) enabled: [vanilla (built-in)], [mod_data], [file/no-waystones-26.3.zip (world)]
  There are no more data packs available
> save-all flush
  Saving the game (this may take a moment!)
  Saved the game
EXIT 0
```

Log check:

```
--- E.txt.console.log: WARN/ERROR lines matching totw_modded|waystone_config|processor|replacementBlock
(none)
--- E.txt.latest.log: WARN/ERROR lines matching totw_modded|waystone_config|processor|replacementBlock
(none)
```

## Extra case: waystones = false, replacementBlock = "minecraft:oak_door"

```
=== case F: config before start ===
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
PID 11257
SERVER READY after 18s
> forceload add 96 96 223 223
  Marked 64 chunks in Overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked 64 chunks in Overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked 64 chunks in Overworld from [46, 6] to [53, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  Generated structure "totw_modded:regular" at 160, 100, 160
> place structure totw_modded:desert 480 100 160
  Generated structure "totw_modded:desert" at 480, 100, 160
> place structure totw_modded:jungle 800 100 160
  Generated structure "totw_modded:jungle" at 800, 100, 160
> execute if block 158 112 158 minecraft:oak_door[half=lower,facing=east]
  Test passed
> execute if block 158 113 158 minecraft:oak_door[half=upper,facing=east]
  Test passed
> execute if block 154 112 158 minecraft:chest
  Test passed
> execute if block 476 138 164 minecraft:oak_door[half=lower,facing=south]
  Test passed
> execute if block 476 139 164 minecraft:oak_door[half=upper,facing=south]
  Test passed
> execute if block 476 138 168 minecraft:chest
  Test passed
> execute if block 797 114 163 minecraft:oak_door[half=lower,facing=north]
  Test passed
> execute if block 797 115 163 minecraft:oak_door[half=upper,facing=north]
  Test passed
> execute if block 797 114 167 minecraft:chest
  Test passed
> save-all flush
  Saving the game (this may take a moment!)
  Saved the game
EXIT 0
```

Log check:

```
--- F.txt.console.log: WARN/ERROR lines matching totw_modded|waystone_config|processor|replacementBlock
(none)
--- F.txt.latest.log: WARN/ERROR lines matching totw_modded|waystone_config|processor|replacementBlock
(none)
```

