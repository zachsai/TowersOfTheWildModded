# Waystone TOML config: 1.21-neoforge verification

- Feature branch: feat/waystone-toml-1.21-neoforge
- Commit: d922a24f36421e0a5aab1879d847fefdc5e979b3 (on top of origin/1.21-neoforge 82ce74c3)
- mod_version: 1.1.4 -> 1.1.5
- Jar (unrenamed, as Gradle produced it): totw_modded-neoforge-1.21-1.1.5.jar
- sha256: a351db71ad289496919fba7248a178e34b2a17a39030dda92866ddd5c0eb0b17
- Toolchain: Java 21, NeoForge 21.0.83-beta, NeoGradle userdev 7.0.145, Gradle 8.9. `./gradlew clean build` succeeded.
- Jar contains: net/celsiusqc/totw_modded/config/TotwConfig.class, net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class, data/totw_modded/tags/block/tower_waystones.json, data/totw_modded/worldgen/processor_list/waystone_swap.json.
- no-waystones datapack: pack_format 48 (Minecraft 1.21 data pack version, read from the 1.21 server jar's version.json), zipped as no-waystones-1.21.zip.

## Template pools
- Before: 38 elements with `"processors": "minecraft:empty"` in 38 files under data/totw_modded/worldgen/template_pool.
- After: 0 with minecraft:empty, 38 with `"processors": "totw_modded:waystone_swap"`.
- No element used any other processor list.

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

## Port notes (API differences from the 1.20.1 Forge reference)
- ForgeConfigSpec -> net.neoforged.neoforge.common.ModConfigSpec; registered with modContainer.registerConfig(ModConfig.Type.COMMON, SPEC) from the @Mod constructor (IEventBus, ModContainer).
- Processor type registered with NeoForge DeferredRegister on Registries.STRUCTURE_PROCESSOR (DeferredHolder instead of RegistryObject).
- Processor codec is a MapCodec (MapCodec.unit) since 1.20.5; Codec.unit no longer fits StructureProcessorType.
- new ResourceLocation(ns, path) is gone in 1.21: ResourceLocation.fromNamespaceAndPath; BlockTags.create -> TagKey.create(Registries.BLOCK, ...).
- ForgeRegistries.BLOCKS -> BuiltInRegistries.BLOCK.
- MinecraftForge.EVENT_BUS -> NeoForge.EVENT_BUS; ServerAboutToStartEvent and ModConfigEvent.Reloading from NeoForge/FML packages.
- Facing copy checks the property value class (Direction) instead of DirectionProperty, same behaviour.
- Tag file is at data/totw_modded/tags/block/ (singular folder since 1.21). It loads: case B/C/D show the processor acting on the waystone blocks by tag.
- optional-datapacks/README.md path updated to tags/block.
- The main class previously had only unused imports; those were removed.

## Test setup (nothing of this is committed)
- Dev server: `./gradlew runServer` (runs/server), --nogui, eula=true, online-mode=false, level-seed=12345, RCON on 127.0.0.1:25575. Fresh world and server restart for every case.
- Real Waystones used: waystones-neoforge-1.21-21.0.8.jar + balm-neoforge-1.21-21.0.14-all.jar from Modrinth (projects LOpKHB2A, MBAkmtvl), put only in runs/server/mods for the test. Not committed and not in this branch.
- Structures placed: totw_modded:regular at 1600 64 1600, totw_modded:desert at 1800 64 1600, totw_modded:jungle at 2000 64 1600 (forceload first). Placement is deterministic with seed 12345.
- Waystone spots found once (discovery run, region-file scan): regular lower 1598 112 1598 / upper 1598 113 1598 / chest 1594 112 1598; desert 1788 116 1604 / 1788 117 1604 / chest 1788 116 1608; jungle 1997 118 1603 / 1997 119 1603 / chest 1997 118 1607. Discovery run and case A are identical in the tower footprint (0 differences).
- "Nothing else changed" is checked by scanning the saved region files and comparing every block within 12 blocks of the waystone (x/z) from 60 below it upward, against case A.

## Generated config (case A, fresh file)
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

## Case A
Default config, file freshly generated (deleted before start). Expected: waystone on both halves, chest present. Result: PASS.

Config used:
```toml
waystones = true
replacementBlock = "minecraft:air"
```
Commands and outputs (RCON):
```
> /forceload add 1552 1552 1664 1664
Marked 64 chunks in minecraft:overworld from [97, 97] to [104, 104] to be force loaded

> /forceload add 1752 1552 1864 1664
Marked 64 chunks in minecraft:overworld from [109, 97] to [116, 104] to be force loaded

> /forceload add 1952 1552 2064 1664
Marked 64 chunks in minecraft:overworld from [122, 97] to [129, 104] to be force loaded

> /place structure totw_modded:regular 1600 64 1600
Generated structure "totw_modded:regular" at 1600, 64, 1600

> /place structure totw_modded:desert 1800 64 1600
Generated structure "totw_modded:desert" at 1800, 64, 1600

> /place structure totw_modded:jungle 2000 64 1600
Generated structure "totw_modded:jungle" at 2000, 64, 1600

> /save-all flush
Saving the game (this may take a moment!)
Saved the game

> /execute if block 1598 112 1598 waystones:waystone
Test passed

> /execute if block 1598 112 1598 minecraft:air
Test failed

> /execute if block 1598 112 1598 minecraft:lodestone
Test failed

> /execute if block 1598 113 1598 waystones:waystone
Test passed

> /execute if block 1598 113 1598 minecraft:air
Test failed

> /execute if block 1594 112 1598 minecraft:chest
Test passed

> /execute if block 1788 116 1604 waystones:sandy_waystone
Test passed

> /execute if block 1788 116 1604 minecraft:air
Test failed

> /execute if block 1788 116 1604 minecraft:lodestone
Test failed

> /execute if block 1788 117 1604 waystones:sandy_waystone
Test passed

> /execute if block 1788 117 1604 minecraft:air
Test failed

> /execute if block 1788 116 1608 minecraft:chest
Test passed

> /execute if block 1997 118 1603 waystones:mossy_waystone
Test passed

> /execute if block 1997 118 1603 minecraft:air
Test failed

> /execute if block 1997 118 1603 minecraft:lodestone
Test failed

> /execute if block 1997 119 1603 waystones:mossy_waystone
Test passed

> /execute if block 1997 119 1603 minecraft:air
Test failed

> /execute if block 1997 118 1607 minecraft:chest
Test passed

> /datapack list enabled
There are 2 data pack(s) enabled: [vanilla (built-in)], [mod_data]

> /stop
Stopping the server

```
Block comparison with case A (region files, tower footprint):
```
regular: 0 differing positions in tower footprint (7944 blocks compared)
desert: 0 differing positions in tower footprint (8897 blocks compared)
jungle: 0 differing positions in tower footprint (8834 blocks compared)
```
Log check (WARN/ERROR lines mentioning totw_modded, waystone_config, processor or replacementBlock):
```
(none)
```
Correcting / corrected lines: 0. Crash reports: 0.

## Case B
waystones = false, replacementBlock = "minecraft:air". Expected: both halves air, chest still there, nothing else in the tower changed. Result: PASS.

Config used:
```toml
waystones = false
replacementBlock = "minecraft:air"
```
Commands and outputs (RCON):
```
> /forceload add 1552 1552 1664 1664
Marked 64 chunks in minecraft:overworld from [97, 97] to [104, 104] to be force loaded

> /forceload add 1752 1552 1864 1664
Marked 64 chunks in minecraft:overworld from [109, 97] to [116, 104] to be force loaded

> /forceload add 1952 1552 2064 1664
Marked 64 chunks in minecraft:overworld from [122, 97] to [129, 104] to be force loaded

> /place structure totw_modded:regular 1600 64 1600
Generated structure "totw_modded:regular" at 1600, 64, 1600

> /place structure totw_modded:desert 1800 64 1600
Generated structure "totw_modded:desert" at 1800, 64, 1600

> /place structure totw_modded:jungle 2000 64 1600
Generated structure "totw_modded:jungle" at 2000, 64, 1600

> /save-all flush
Saving the game (this may take a moment!)
Saved the game

> /execute if block 1598 112 1598 waystones:waystone
Test failed

> /execute if block 1598 112 1598 minecraft:air
Test passed

> /execute if block 1598 112 1598 minecraft:lodestone
Test failed

> /execute if block 1598 113 1598 waystones:waystone
Test failed

> /execute if block 1598 113 1598 minecraft:air
Test passed

> /execute if block 1594 112 1598 minecraft:chest
Test passed

> /execute if block 1788 116 1604 waystones:sandy_waystone
Test failed

> /execute if block 1788 116 1604 minecraft:air
Test passed

> /execute if block 1788 116 1604 minecraft:lodestone
Test failed

> /execute if block 1788 117 1604 waystones:sandy_waystone
Test failed

> /execute if block 1788 117 1604 minecraft:air
Test passed

> /execute if block 1788 116 1608 minecraft:chest
Test passed

> /execute if block 1997 118 1603 waystones:mossy_waystone
Test failed

> /execute if block 1997 118 1603 minecraft:air
Test passed

> /execute if block 1997 118 1603 minecraft:lodestone
Test failed

> /execute if block 1997 119 1603 waystones:mossy_waystone
Test failed

> /execute if block 1997 119 1603 minecraft:air
Test passed

> /execute if block 1997 118 1607 minecraft:chest
Test passed

> /datapack list enabled
There are 2 data pack(s) enabled: [vanilla (built-in)], [mod_data]

> /stop
Stopping the server

```
Block comparison with case A (region files, tower footprint):
```
regular: 2 differing positions in tower footprint (7944 blocks compared)
   1598,112,1598 waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false] air
   1598,113,1598 waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false] air
desert: 2 differing positions in tower footprint (8897 blocks compared)
   1788,116,1604 waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false] air
   1788,117,1604 waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false] air
jungle: 2 differing positions in tower footprint (8834 blocks compared)
   1997,118,1603 waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false] air
   1997,119,1603 waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false] air
```
Log check (WARN/ERROR lines mentioning totw_modded, waystone_config, processor or replacementBlock):
```
(none)
```
Correcting / corrected lines: 0. Crash reports: 0.

## Case C
waystones = false, replacementBlock = "minecraft:lodestone". Expected: lower spot lodestone, upper spot air. Result: PASS.

Config used:
```toml
waystones = false
replacementBlock = "minecraft:lodestone"
```
Commands and outputs (RCON):
```
> /forceload add 1552 1552 1664 1664
Marked 64 chunks in minecraft:overworld from [97, 97] to [104, 104] to be force loaded

> /forceload add 1752 1552 1864 1664
Marked 64 chunks in minecraft:overworld from [109, 97] to [116, 104] to be force loaded

> /forceload add 1952 1552 2064 1664
Marked 64 chunks in minecraft:overworld from [122, 97] to [129, 104] to be force loaded

> /place structure totw_modded:regular 1600 64 1600
Generated structure "totw_modded:regular" at 1600, 64, 1600

> /place structure totw_modded:desert 1800 64 1600
Generated structure "totw_modded:desert" at 1800, 64, 1600

> /place structure totw_modded:jungle 2000 64 1600
Generated structure "totw_modded:jungle" at 2000, 64, 1600

> /save-all flush
Saving the game (this may take a moment!)
Saved the game

> /execute if block 1598 112 1598 waystones:waystone
Test failed

> /execute if block 1598 112 1598 minecraft:air
Test failed

> /execute if block 1598 112 1598 minecraft:lodestone
Test passed

> /execute if block 1598 113 1598 waystones:waystone
Test failed

> /execute if block 1598 113 1598 minecraft:air
Test passed

> /execute if block 1594 112 1598 minecraft:chest
Test passed

> /execute if block 1788 116 1604 waystones:sandy_waystone
Test failed

> /execute if block 1788 116 1604 minecraft:air
Test failed

> /execute if block 1788 116 1604 minecraft:lodestone
Test passed

> /execute if block 1788 117 1604 waystones:sandy_waystone
Test failed

> /execute if block 1788 117 1604 minecraft:air
Test passed

> /execute if block 1788 116 1608 minecraft:chest
Test passed

> /execute if block 1997 118 1603 waystones:mossy_waystone
Test failed

> /execute if block 1997 118 1603 minecraft:air
Test failed

> /execute if block 1997 118 1603 minecraft:lodestone
Test passed

> /execute if block 1997 119 1603 waystones:mossy_waystone
Test failed

> /execute if block 1997 119 1603 minecraft:air
Test passed

> /execute if block 1997 118 1607 minecraft:chest
Test passed

> /datapack list enabled
There are 2 data pack(s) enabled: [vanilla (built-in)], [mod_data]

> /stop
Stopping the server

```
Block comparison with case A (region files, tower footprint):
```
regular: 2 differing positions in tower footprint (7944 blocks compared)
   1598,112,1598 waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false] minecraft:lodestone
   1598,113,1598 waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false] air
desert: 2 differing positions in tower footprint (8897 blocks compared)
   1788,116,1604 waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false] minecraft:lodestone
   1788,117,1604 waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false] air
jungle: 2 differing positions in tower footprint (8834 blocks compared)
   1997,118,1603 waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false] minecraft:lodestone
   1997,119,1603 waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false] air
```
Log check (WARN/ERROR lines mentioning totw_modded, waystone_config, processor or replacementBlock):
```
(none)
```
Correcting / corrected lines: 0. Crash reports: 0.

## Case D
waystones = false, replacementBlock = "minecraft:not_a_real_block". Expected: boots, exactly one WARN, air, no crash. Result: PASS (one WARN line, shown below; server started and stopped normally).

Config used:
```toml
waystones = false
replacementBlock = "minecraft:not_a_real_block"
```
Commands and outputs (RCON):
```
> /forceload add 1552 1552 1664 1664
Marked 64 chunks in minecraft:overworld from [97, 97] to [104, 104] to be force loaded

> /forceload add 1752 1552 1864 1664
Marked 64 chunks in minecraft:overworld from [109, 97] to [116, 104] to be force loaded

> /forceload add 1952 1552 2064 1664
Marked 64 chunks in minecraft:overworld from [122, 97] to [129, 104] to be force loaded

> /place structure totw_modded:regular 1600 64 1600
Generated structure "totw_modded:regular" at 1600, 64, 1600

> /place structure totw_modded:desert 1800 64 1600
Generated structure "totw_modded:desert" at 1800, 64, 1600

> /place structure totw_modded:jungle 2000 64 1600
Generated structure "totw_modded:jungle" at 2000, 64, 1600

> /save-all flush
Saving the game (this may take a moment!)
Saved the game

> /execute if block 1598 112 1598 waystones:waystone
Test failed

> /execute if block 1598 112 1598 minecraft:air
Test passed

> /execute if block 1598 112 1598 minecraft:lodestone
Test failed

> /execute if block 1598 113 1598 waystones:waystone
Test failed

> /execute if block 1598 113 1598 minecraft:air
Test passed

> /execute if block 1594 112 1598 minecraft:chest
Test passed

> /execute if block 1788 116 1604 waystones:sandy_waystone
Test failed

> /execute if block 1788 116 1604 minecraft:air
Test passed

> /execute if block 1788 116 1604 minecraft:lodestone
Test failed

> /execute if block 1788 117 1604 waystones:sandy_waystone
Test failed

> /execute if block 1788 117 1604 minecraft:air
Test passed

> /execute if block 1788 116 1608 minecraft:chest
Test passed

> /execute if block 1997 118 1603 waystones:mossy_waystone
Test failed

> /execute if block 1997 118 1603 minecraft:air
Test passed

> /execute if block 1997 118 1603 minecraft:lodestone
Test failed

> /execute if block 1997 119 1603 waystones:mossy_waystone
Test failed

> /execute if block 1997 119 1603 minecraft:air
Test passed

> /execute if block 1997 118 1607 minecraft:chest
Test passed

> /datapack list enabled
There are 2 data pack(s) enabled: [vanilla (built-in)], [mod_data]

> /stop
Stopping the server

```
Block comparison with case A (region files, tower footprint):
```
regular: 2 differing positions in tower footprint (7944 blocks compared)
   1598,112,1598 waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false] air
   1598,113,1598 waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false] air
desert: 2 differing positions in tower footprint (8897 blocks compared)
   1788,116,1604 waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false] air
   1788,117,1604 waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false] air
jungle: 2 differing positions in tower footprint (8834 blocks compared)
   1997,118,1603 waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false] air
   1997,119,1603 waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false] air
```
Log check (WARN/ERROR lines mentioning totw_modded, waystone_config, processor or replacementBlock):
```
79:[17Dec2026 04:26:19.087] [Server thread/WARN] [net.celsiusqc.totw_modded.config.TotwConfig/]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
```
Correcting / corrected lines: 0. Crash reports: 0.

## Case E
Default config (waystones = true) + optional-datapacks/no-waystones copied into world/datapacks before first start. Expected: waystone spot air (datapack wins). Result: PASS (datapack listed as enabled: file/no-waystones).

Config used:
```toml
waystones = true
replacementBlock = "minecraft:air"
```
Commands and outputs (RCON):
```
> /forceload add 1552 1552 1664 1664
Marked 64 chunks in minecraft:overworld from [97, 97] to [104, 104] to be force loaded

> /forceload add 1752 1552 1864 1664
Marked 64 chunks in minecraft:overworld from [109, 97] to [116, 104] to be force loaded

> /forceload add 1952 1552 2064 1664
Marked 64 chunks in minecraft:overworld from [122, 97] to [129, 104] to be force loaded

> /place structure totw_modded:regular 1600 64 1600
Generated structure "totw_modded:regular" at 1600, 64, 1600

> /place structure totw_modded:desert 1800 64 1600
Generated structure "totw_modded:desert" at 1800, 64, 1600

> /place structure totw_modded:jungle 2000 64 1600
Generated structure "totw_modded:jungle" at 2000, 64, 1600

> /save-all flush
Saving the game (this may take a moment!)
Saved the game

> /execute if block 1598 112 1598 waystones:waystone
Test failed

> /execute if block 1598 112 1598 minecraft:air
Test passed

> /execute if block 1598 112 1598 minecraft:lodestone
Test failed

> /execute if block 1598 113 1598 waystones:waystone
Test failed

> /execute if block 1598 113 1598 minecraft:air
Test passed

> /execute if block 1594 112 1598 minecraft:chest
Test passed

> /execute if block 1788 116 1604 waystones:sandy_waystone
Test failed

> /execute if block 1788 116 1604 minecraft:air
Test passed

> /execute if block 1788 116 1604 minecraft:lodestone
Test failed

> /execute if block 1788 117 1604 waystones:sandy_waystone
Test failed

> /execute if block 1788 117 1604 minecraft:air
Test passed

> /execute if block 1788 116 1608 minecraft:chest
Test passed

> /execute if block 1997 118 1603 waystones:mossy_waystone
Test failed

> /execute if block 1997 118 1603 minecraft:air
Test passed

> /execute if block 1997 118 1603 minecraft:lodestone
Test failed

> /execute if block 1997 119 1603 waystones:mossy_waystone
Test failed

> /execute if block 1997 119 1603 minecraft:air
Test passed

> /execute if block 1997 118 1607 minecraft:chest
Test passed

> /datapack list enabled
There are 3 data pack(s) enabled: [vanilla (built-in)], [mod_data], [file/no-waystones (world)]

> /stop
Stopping the server

```
Block comparison with case A (region files, tower footprint):
```
regular: 2 differing positions in tower footprint (7944 blocks compared)
   1598,112,1598 waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false] air
   1598,113,1598 waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false] air
desert: 2 differing positions in tower footprint (8897 blocks compared)
   1788,116,1604 waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false] air
   1788,117,1604 waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false] air
jungle: 2 differing positions in tower footprint (8834 blocks compared)
   1997,118,1603 waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false] air
   1997,119,1603 waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false] air
```
Log check (WARN/ERROR lines mentioning totw_modded, waystone_config, processor or replacementBlock):
```
(none)
```
Correcting / corrected lines: 0. Crash reports: 0.
