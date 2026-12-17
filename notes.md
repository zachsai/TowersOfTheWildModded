# Waystone TOML config: 26.1-neoforge verification

- Feature branch: feat/waystone-toml-26.1-neoforge
- Commit: 52187ca06db0b31126b7ca1a6aeadc94e1c6d219 (on top of origin/26.1-neoforge 691db3fd)
- mod_version: 1.1.2 -> 1.1.3
- Jar (unrenamed, as Gradle produced it): totw_modded-neoforge-26.1-1.1.3.jar
- sha256: e9248a0d56dca91243aa05e41e089eeb33bcd11f256429e24a628080b57eef0e
- Toolchain: Java 25 (Gradle toolchain, auto-provisioned via the foojay resolver already in settings.gradle), NeoForge 26.1.0.19-beta, ModDevGradle 2.0.143, Gradle 9.2.1. `./gradlew clean build` succeeded.
- Jar contains: net/celsiusqc/totw_modded/config/TotwConfig.class, net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class, data/totw_modded/tags/block/tower_waystones.json, data/totw_modded/worldgen/processor_list/waystone_swap.json.
- no-waystones datapack: Minecraft 26.1 expects data pack version 101.1 (read from the 26.1 server jar's version.json: data_major 101, data_minor 1). Since 1.21.9 pack.mcmeta uses min_format/max_format instead of pack_format, so it has "min_format": [101, 1], "max_format": [101, 1]. Zipped as no-waystones-26.1.zip. Case E shows the server accepts and enables it.

## Waystones
Modrinth has no NeoForge Waystones build for Minecraft 26.1 (API query for project LOpKHB2A, loader neoforge, game version 26.1 returned an empty list). The STAND-IN was used: a temporary test datapack (not committed, not in this branch) with data/totw_modded/tags/block/tower_waystones.json = {"replace": true, "values": ["minecraft:chest"]} and the same pack.mcmeta format, so the processor acts on the tower chest.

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
- Processor type registered with NeoForge DeferredRegister on Registries.STRUCTURE_PROCESSOR (DeferredHolder).
- Processor codec is a MapCodec (MapCodec.unit).
- ResourceLocation is named Identifier on 26.x (net.minecraft.resources.Identifier, Identifier.fromNamespaceAndPath / tryParse). BlockTags.create -> TagKey.create(Registries.BLOCK, ...).
- ForgeRegistries.BLOCKS -> BuiltInRegistries.BLOCK; Registry.get(id) now returns an Optional holder, so getValue(id) is used.
- DirectionProperty no longer exists (replaced by EnumProperty<Direction>); the facing copy checks the property value class (Direction) instead. Same behaviour.
- MinecraftForge.EVENT_BUS -> NeoForge.EVENT_BUS; ServerAboutToStartEvent and ModConfigEvent.Reloading from NeoForge/FML packages.
- Tag file at data/totw_modded/tags/block/ (singular). It loads: with the stand-in overriding this exact tag, cases B/C/D/E act on the chest.
- optional-datapacks/README.md path updated to tags/block.

## Test setup (nothing of this is committed)
- Dev server: `./gradlew runServer` (ModDevGradle, game dir run/), --nogui, eula=true, online-mode=false, level-seed=12345, RCON on 127.0.0.1:25575. Fresh world and server restart for every case.
- Structures placed: totw_modded:regular at 1600 64 1600, totw_modded:desert at 1800 64 1600, totw_modded:jungle at 2000 64 1600 (forceload first).
- Spots found once (discovery run, region-file scan; world region files are under world/dimensions/minecraft/overworld/region on 26.x): tower chest regular 1594 112 1598, desert 1788 116 1608, jungle 1997 118 1607. Waystone spots (air here, no Waystones mod): 1598 112/113 1598, 1788 116/117 1604, 1997 118/119 1603.
- "Nothing else changed": every block within 12 blocks (x/z) of the chest, from 60 below it upward, compared with case A from the saved region files. Besides the chest spot, a few grass_block/dirt (snowy) and vine positions differ. The same kind of differences appear between the discovery run and case A, which used the identical config, so they come from random ticks in the force-loaded chunks (grass/snow spreading, vines growing), not from the config.

Discovery run vs case A (identical config, shows the random-tick noise):
```
regular: 0 differing positions in tower footprint (7878 blocks compared)
desert: 3 differing positions in tower footprint (8709 blocks compared)
   1779,61,1616 minecraft:dirt minecraft:grass_block[snowy=true]
   1779,62,1615 minecraft:grass_block[snowy=true] minecraft:dirt
   1784,63,1613 minecraft:grass_block[snowy=true] minecraft:dirt
jungle: 2 differing positions in tower footprint (9027 blocks compared)
   1994,98,1603 air minecraft:vine[east=true,north=false,south=false,up=false,west=false]
   1999,113,1602 air minecraft:vine[east=false,north=false,south=false,up=false,west=true]
```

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
Default config, file freshly generated (deleted before start), stand-in tag datapack in the world. Expected (stand-in): tower chest present. Result: PASS. Waystone spots are air because the Waystones mod is not installed (its blocks in the template are unknown and become air; this is normal and unrelated to the config).

Config used:
```toml
waystones = true
replacementBlock = "minecraft:air"
```
Commands and outputs (RCON):
```
> /forceload add 1552 1552 1664 1664
Marked 64 chunks in Overworld from [97, 97] to [104, 104] to be force loaded

> /forceload add 1752 1552 1864 1664
Marked 64 chunks in Overworld from [109, 97] to [116, 104] to be force loaded

> /forceload add 1952 1552 2064 1664
Marked 64 chunks in Overworld from [122, 97] to [129, 104] to be force loaded

> /place structure totw_modded:regular 1600 64 1600
Generated structure "totw_modded:regular" at 1600, 64, 1600

> /place structure totw_modded:desert 1800 64 1600
Generated structure "totw_modded:desert" at 1800, 64, 1600

> /place structure totw_modded:jungle 2000 64 1600
Generated structure "totw_modded:jungle" at 2000, 64, 1600

> /save-all flush
Saving the game (this may take a moment!)
Saved the game

> /execute if block 1598 112 1598 minecraft:air
Test passed

> /execute if block 1598 113 1598 minecraft:air
Test passed

> /execute if block 1594 112 1598 minecraft:chest
Test passed

> /execute if block 1594 112 1598 minecraft:air
Test failed

> /execute if block 1594 112 1598 minecraft:lodestone
Test failed

> /execute if block 1594 113 1598 minecraft:air
Test passed

> /execute if block 1788 116 1604 minecraft:air
Test passed

> /execute if block 1788 117 1604 minecraft:air
Test passed

> /execute if block 1788 116 1608 minecraft:chest
Test passed

> /execute if block 1788 116 1608 minecraft:air
Test failed

> /execute if block 1788 116 1608 minecraft:lodestone
Test failed

> /execute if block 1788 117 1608 minecraft:air
Test passed

> /execute if block 1997 118 1603 minecraft:air
Test passed

> /execute if block 1997 119 1603 minecraft:air
Test passed

> /execute if block 1997 118 1607 minecraft:chest
Test passed

> /execute if block 1997 118 1607 minecraft:air
Test failed

> /execute if block 1997 118 1607 minecraft:lodestone
Test failed

> /execute if block 1997 119 1607 minecraft:air
Test passed

> /datapack list enabled
There are 3 data pack(s) enabled: [vanilla (built-in)], [mod_data], [file/totw-standin-chest (world)]

> /stop
Stopping the server

```
Block comparison with case A (region files, tower footprint):
```
regular: 0 differing positions in tower footprint (7878 blocks compared)
desert: 0 differing positions in tower footprint (8709 blocks compared)
jungle: 0 differing positions in tower footprint (9027 blocks compared)
```
Log check (WARN/ERROR lines mentioning totw_modded, waystone_config, processor or replacementBlock):
```
(none)
```
Correcting / corrected lines: 0. Crash reports: 0.

## Case B
waystones = false, replacementBlock = "minecraft:air", stand-in. Expected: chest spot air, nothing else in the tower changed. Result: PASS.

Config used:
```toml
waystones = false
replacementBlock = "minecraft:air"
```
Commands and outputs (RCON):
```
> /forceload add 1552 1552 1664 1664
Marked 64 chunks in Overworld from [97, 97] to [104, 104] to be force loaded

> /forceload add 1752 1552 1864 1664
Marked 64 chunks in Overworld from [109, 97] to [116, 104] to be force loaded

> /forceload add 1952 1552 2064 1664
Marked 64 chunks in Overworld from [122, 97] to [129, 104] to be force loaded

> /place structure totw_modded:regular 1600 64 1600
Generated structure "totw_modded:regular" at 1600, 64, 1600

> /place structure totw_modded:desert 1800 64 1600
Generated structure "totw_modded:desert" at 1800, 64, 1600

> /place structure totw_modded:jungle 2000 64 1600
Generated structure "totw_modded:jungle" at 2000, 64, 1600

> /save-all flush
Saving the game (this may take a moment!)
Saved the game

> /execute if block 1598 112 1598 minecraft:air
Test passed

> /execute if block 1598 113 1598 minecraft:air
Test passed

> /execute if block 1594 112 1598 minecraft:chest
Test failed

> /execute if block 1594 112 1598 minecraft:air
Test passed

> /execute if block 1594 112 1598 minecraft:lodestone
Test failed

> /execute if block 1594 113 1598 minecraft:air
Test passed

> /execute if block 1788 116 1604 minecraft:air
Test passed

> /execute if block 1788 117 1604 minecraft:air
Test passed

> /execute if block 1788 116 1608 minecraft:chest
Test failed

> /execute if block 1788 116 1608 minecraft:air
Test passed

> /execute if block 1788 116 1608 minecraft:lodestone
Test failed

> /execute if block 1788 117 1608 minecraft:air
Test passed

> /execute if block 1997 118 1603 minecraft:air
Test passed

> /execute if block 1997 119 1603 minecraft:air
Test passed

> /execute if block 1997 118 1607 minecraft:chest
Test failed

> /execute if block 1997 118 1607 minecraft:air
Test passed

> /execute if block 1997 118 1607 minecraft:lodestone
Test failed

> /execute if block 1997 119 1607 minecraft:air
Test passed

> /datapack list enabled
There are 3 data pack(s) enabled: [vanilla (built-in)], [mod_data], [file/totw-standin-chest (world)]

> /stop
Stopping the server

```
Block comparison with case A (region files, tower footprint):
```
regular: 1 differing positions in tower footprint (7878 blocks compared)
   1594,112,1598 minecraft:chest[facing=east,type=single,waterlogged=false] air
desert: 3 differing positions in tower footprint (8709 blocks compared)
   1779,62,1615 minecraft:dirt minecraft:grass_block[snowy=true]
   1785,64,1613 minecraft:grass_block[snowy=true] minecraft:dirt
   1788,116,1608 minecraft:chest[facing=north,type=single,waterlogged=false] air
jungle: 3 differing positions in tower footprint (9027 blocks compared)
   1994,98,1603 minecraft:vine[east=true,north=false,south=false,up=false,west=false] air
   1997,118,1607 minecraft:chest[facing=north,type=single,waterlogged=false] air
   1999,113,1602 minecraft:vine[east=false,north=false,south=false,up=false,west=true] air
```
Log check (WARN/ERROR lines mentioning totw_modded, waystone_config, processor or replacementBlock):
```
(none)
```
Correcting / corrected lines: 0. Crash reports: 0.

## Case C
waystones = false, replacementBlock = "minecraft:lodestone", stand-in. Expected: chest spot lodestone (the chest has no half property, so it counts as the lower spot; the block above stays air). Result: PASS.

Config used:
```toml
waystones = false
replacementBlock = "minecraft:lodestone"
```
Commands and outputs (RCON):
```
> /forceload add 1552 1552 1664 1664
Marked 64 chunks in Overworld from [97, 97] to [104, 104] to be force loaded

> /forceload add 1752 1552 1864 1664
Marked 64 chunks in Overworld from [109, 97] to [116, 104] to be force loaded

> /forceload add 1952 1552 2064 1664
Marked 64 chunks in Overworld from [122, 97] to [129, 104] to be force loaded

> /place structure totw_modded:regular 1600 64 1600
Generated structure "totw_modded:regular" at 1600, 64, 1600

> /place structure totw_modded:desert 1800 64 1600
Generated structure "totw_modded:desert" at 1800, 64, 1600

> /place structure totw_modded:jungle 2000 64 1600
Generated structure "totw_modded:jungle" at 2000, 64, 1600

> /save-all flush
Saving the game (this may take a moment!)
Saved the game

> /execute if block 1598 112 1598 minecraft:air
Test passed

> /execute if block 1598 113 1598 minecraft:air
Test passed

> /execute if block 1594 112 1598 minecraft:chest
Test failed

> /execute if block 1594 112 1598 minecraft:air
Test failed

> /execute if block 1594 112 1598 minecraft:lodestone
Test passed

> /execute if block 1594 113 1598 minecraft:air
Test passed

> /execute if block 1788 116 1604 minecraft:air
Test passed

> /execute if block 1788 117 1604 minecraft:air
Test passed

> /execute if block 1788 116 1608 minecraft:chest
Test failed

> /execute if block 1788 116 1608 minecraft:air
Test failed

> /execute if block 1788 116 1608 minecraft:lodestone
Test passed

> /execute if block 1788 117 1608 minecraft:air
Test passed

> /execute if block 1997 118 1603 minecraft:air
Test passed

> /execute if block 1997 119 1603 minecraft:air
Test passed

> /execute if block 1997 118 1607 minecraft:chest
Test failed

> /execute if block 1997 118 1607 minecraft:air
Test failed

> /execute if block 1997 118 1607 minecraft:lodestone
Test passed

> /execute if block 1997 119 1607 minecraft:air
Test passed

> /datapack list enabled
There are 3 data pack(s) enabled: [vanilla (built-in)], [mod_data], [file/totw-standin-chest (world)]

> /stop
Stopping the server

```
Block comparison with case A (region files, tower footprint):
```
regular: 1 differing positions in tower footprint (7878 blocks compared)
   1594,112,1598 minecraft:chest[facing=east,type=single,waterlogged=false] minecraft:lodestone
desert: 5 differing positions in tower footprint (8709 blocks compared)
   1777,61,1615 minecraft:dirt minecraft:grass_block[snowy=true]
   1779,61,1616 minecraft:grass_block[snowy=true] minecraft:dirt
   1780,63,1617 minecraft:dirt minecraft:grass_block[snowy=false]
   1785,64,1613 minecraft:grass_block[snowy=true] minecraft:dirt
   1788,116,1608 minecraft:chest[facing=north,type=single,waterlogged=false] minecraft:lodestone
jungle: 3 differing positions in tower footprint (9027 blocks compared)
   1994,98,1603 minecraft:vine[east=true,north=false,south=false,up=false,west=false] air
   1997,118,1607 minecraft:chest[facing=north,type=single,waterlogged=false] minecraft:lodestone
   1999,113,1602 minecraft:vine[east=false,north=false,south=false,up=false,west=true] air
```
Log check (WARN/ERROR lines mentioning totw_modded, waystone_config, processor or replacementBlock):
```
(none)
```
Correcting / corrected lines: 0. Crash reports: 0.

## Case D
waystones = false, replacementBlock = "minecraft:not_a_real_block", stand-in. Expected: boots, exactly one WARN, air, no crash. Result: PASS (one WARN line below; server started and stopped normally).

Config used:
```toml
waystones = false
replacementBlock = "minecraft:not_a_real_block"
```
Commands and outputs (RCON):
```
> /forceload add 1552 1552 1664 1664
Marked 64 chunks in Overworld from [97, 97] to [104, 104] to be force loaded

> /forceload add 1752 1552 1864 1664
Marked 64 chunks in Overworld from [109, 97] to [116, 104] to be force loaded

> /forceload add 1952 1552 2064 1664
Marked 64 chunks in Overworld from [122, 97] to [129, 104] to be force loaded

> /place structure totw_modded:regular 1600 64 1600
Generated structure "totw_modded:regular" at 1600, 64, 1600

> /place structure totw_modded:desert 1800 64 1600
Generated structure "totw_modded:desert" at 1800, 64, 1600

> /place structure totw_modded:jungle 2000 64 1600
Generated structure "totw_modded:jungle" at 2000, 64, 1600

> /save-all flush
Saving the game (this may take a moment!)
Saved the game

> /execute if block 1598 112 1598 minecraft:air
Test passed

> /execute if block 1598 113 1598 minecraft:air
Test passed

> /execute if block 1594 112 1598 minecraft:chest
Test failed

> /execute if block 1594 112 1598 minecraft:air
Test passed

> /execute if block 1594 112 1598 minecraft:lodestone
Test failed

> /execute if block 1594 113 1598 minecraft:air
Test passed

> /execute if block 1788 116 1604 minecraft:air
Test passed

> /execute if block 1788 117 1604 minecraft:air
Test passed

> /execute if block 1788 116 1608 minecraft:chest
Test failed

> /execute if block 1788 116 1608 minecraft:air
Test passed

> /execute if block 1788 116 1608 minecraft:lodestone
Test failed

> /execute if block 1788 117 1608 minecraft:air
Test passed

> /execute if block 1997 118 1603 minecraft:air
Test passed

> /execute if block 1997 119 1603 minecraft:air
Test passed

> /execute if block 1997 118 1607 minecraft:chest
Test failed

> /execute if block 1997 118 1607 minecraft:air
Test passed

> /execute if block 1997 118 1607 minecraft:lodestone
Test failed

> /execute if block 1997 119 1607 minecraft:air
Test passed

> /datapack list enabled
There are 3 data pack(s) enabled: [vanilla (built-in)], [mod_data], [file/totw-standin-chest (world)]

> /stop
Stopping the server

```
Block comparison with case A (region files, tower footprint):
```
regular: 1 differing positions in tower footprint (7878 blocks compared)
   1594,112,1598 minecraft:chest[facing=east,type=single,waterlogged=false] air
desert: 4 differing positions in tower footprint (8709 blocks compared)
   1780,63,1617 minecraft:dirt minecraft:grass_block[snowy=false]
   1784,63,1613 minecraft:dirt minecraft:grass_block[snowy=true]
   1785,64,1613 minecraft:grass_block[snowy=true] minecraft:dirt
   1788,116,1608 minecraft:chest[facing=north,type=single,waterlogged=false] air
jungle: 3 differing positions in tower footprint (9027 blocks compared)
   1994,98,1603 minecraft:vine[east=true,north=false,south=false,up=false,west=false] air
   1997,118,1607 minecraft:chest[facing=north,type=single,waterlogged=false] air
   1999,113,1602 minecraft:vine[east=false,north=false,south=false,up=false,west=true] air
```
Log check (WARN/ERROR lines mentioning totw_modded, waystone_config, processor or replacementBlock):
```
89:[17Dec2026 04:42:21.111] [Server thread/WARN] [net.celsiusqc.totw_modded.config.TotwConfig/]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
```
Correcting / corrected lines: 0. Crash reports: 0.

## Case E
Default config (waystones = true) + optional-datapacks/no-waystones + stand-in in world/datapacks before first start. The no-waystones datapack replaces the whole processor list with a rule that turns anything in the tag totw_modded:tower_waystones into air; with the stand-in that tag is minecraft:chest. Expected: chest spot air even though the config says waystones = true (datapack wins). Result: PASS (both packs listed as enabled; the no-waystones pack.mcmeta is accepted).

Config used:
```toml
waystones = true
replacementBlock = "minecraft:air"
```
Commands and outputs (RCON):
```
> /forceload add 1552 1552 1664 1664
Marked 64 chunks in Overworld from [97, 97] to [104, 104] to be force loaded

> /forceload add 1752 1552 1864 1664
Marked 64 chunks in Overworld from [109, 97] to [116, 104] to be force loaded

> /forceload add 1952 1552 2064 1664
Marked 64 chunks in Overworld from [122, 97] to [129, 104] to be force loaded

> /place structure totw_modded:regular 1600 64 1600
Generated structure "totw_modded:regular" at 1600, 64, 1600

> /place structure totw_modded:desert 1800 64 1600
Generated structure "totw_modded:desert" at 1800, 64, 1600

> /place structure totw_modded:jungle 2000 64 1600
Generated structure "totw_modded:jungle" at 2000, 64, 1600

> /save-all flush
Saving the game (this may take a moment!)
Saved the game

> /execute if block 1598 112 1598 minecraft:air
Test passed

> /execute if block 1598 113 1598 minecraft:air
Test passed

> /execute if block 1594 112 1598 minecraft:chest
Test failed

> /execute if block 1594 112 1598 minecraft:air
Test passed

> /execute if block 1594 112 1598 minecraft:lodestone
Test failed

> /execute if block 1594 113 1598 minecraft:air
Test passed

> /execute if block 1788 116 1604 minecraft:air
Test passed

> /execute if block 1788 117 1604 minecraft:air
Test passed

> /execute if block 1788 116 1608 minecraft:chest
Test failed

> /execute if block 1788 116 1608 minecraft:air
Test passed

> /execute if block 1788 116 1608 minecraft:lodestone
Test failed

> /execute if block 1788 117 1608 minecraft:air
Test passed

> /execute if block 1997 118 1603 minecraft:air
Test passed

> /execute if block 1997 119 1603 minecraft:air
Test passed

> /execute if block 1997 118 1607 minecraft:chest
Test failed

> /execute if block 1997 118 1607 minecraft:air
Test passed

> /execute if block 1997 118 1607 minecraft:lodestone
Test failed

> /execute if block 1997 119 1607 minecraft:air
Test passed

> /datapack list enabled
There are 4 data pack(s) enabled: [vanilla (built-in)], [mod_data], [file/no-waystones (world)], [file/totw-standin-chest (world)]

> /stop
Stopping the server

```
Block comparison with case A (region files, tower footprint):
```
regular: 1 differing positions in tower footprint (7878 blocks compared)
   1594,112,1598 minecraft:chest[facing=east,type=single,waterlogged=false] air
desert: 3 differing positions in tower footprint (8709 blocks compared)
   1779,61,1616 minecraft:grass_block[snowy=true] minecraft:dirt
   1780,63,1617 minecraft:dirt minecraft:grass_block[snowy=false]
   1788,116,1608 minecraft:chest[facing=north,type=single,waterlogged=false] air
jungle: 4 differing positions in tower footprint (9028 blocks compared)
   1994,82,1603 air minecraft:vine[east=true,north=false,south=false,up=false,west=false]
   1994,98,1603 minecraft:vine[east=true,north=false,south=false,up=false,west=false] air
   1997,118,1607 minecraft:chest[facing=north,type=single,waterlogged=false] air
   1999,113,1602 minecraft:vine[east=false,north=false,south=false,up=false,west=true] air
```
Log check (WARN/ERROR lines mentioning totw_modded, waystone_config, processor or replacementBlock):
```
(none)
```
Correcting / corrected lines: 0. Crash reports: 0.
