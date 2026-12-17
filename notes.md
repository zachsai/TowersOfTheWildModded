# Results: TOML config for tower waystones, 1.19.2-forge

- Branch: `feat/waystone-toml-1.19.2-forge` (from `origin/1.19.2-forge` at `03a78d8466b2bfbcf3915eea9f241aabc471d22a`)
- Commit: `046da974f9b39f05f7331cfbd2d8b51d7ec2af17`
- mod_version: `1.0.6` -> `1.0.7`
- Jar: `totw_modded-1.19.2-1.0.7.jar` (exact name produced by Gradle, unrenamed)
- sha256: `e1647e540696656ca8bfbf96847671fd8b2972494c44e816a251623df0873e66`
- Datapack zip: `no-waystones-1.19.2.zip` (pack_format 10, the data pack format of Minecraft 1.19.2)

## Summary

| Case | Config | Lower spot | Upper spot | Chest | Result |
|---|---|---|---|---|---|
| A | defaults (file freshly generated) | waystone | waystone | yes | pass, all 3 towers |
| B | waystones=false, minecraft:air | air | air | yes | pass, only the 2 waystone blocks changed per tower |
| C | waystones=false, minecraft:lodestone | lodestone | air | yes | pass, only the 2 waystone blocks changed per tower |
| D | waystones=false, minecraft:not_a_real_block | air | air | yes | pass, booted, exactly 1 WARN, no crash |
| E | defaults + no-waystones datapack in the world | air | air | yes | pass, datapack still wins over the config |

Behaviour, option names, defaults and TOML comments are identical to the tested 1.20.1 prototype.

## Changed files

```
 gradle.properties                                  |   2 +-
 optional-datapacks/README.md                       |  30 ++++++
 .../worldgen/processor_list/waystone_swap.json     |  24 +++++
 optional-datapacks/no-waystones/pack.mcmeta        |   6 ++
 .../totw_modded/TowersOfTheWildModded.java         |  28 +++++-
 .../celsiusqc/totw_modded/config/TotwConfig.java   | 104 ++++++++++++++++++++
 .../worldgen/WaystoneConfigProcessor.java          | 109 +++++++++++++++++++++
 .../totw_modded/tags/blocks/tower_waystones.json   |  29 ++++++
 .../worldgen/processor_list/waystone_swap.json     |   7 ++
 49 files changed, 377 insertions(+), 42 deletions(-)
```

## Template pools

Elements with `"processors": "minecraft:empty"` before: 40 (one per file). After: 0. Elements with `"processors": "totw_modded:waystone_swap"` after: 40. No element used any other processor list, so nothing was left out.

```
data/totw_modded/worldgen/template_pool/aether/aether_skyroot_1.json
data/totw_modded/worldgen/template_pool/aether/aether_skyroot_2.json
data/totw_modded/worldgen/template_pool/badlands/bottom.json
data/totw_modded/worldgen/template_pool/badlands/top.json
data/totw_modded/worldgen/template_pool/bumblezone/bottom.json
data/totw_modded/worldgen/template_pool/bumblezone/top.json
data/totw_modded/worldgen/template_pool/derelict/bottom.json
data/totw_modded/worldgen/template_pool/derelict/top.json
data/totw_modded/worldgen/template_pool/derelict_grass/bottom.json
data/totw_modded/worldgen/template_pool/derelict_grass/top.json
data/totw_modded/worldgen/template_pool/desert/bottom.json
data/totw_modded/worldgen/template_pool/desert/top.json
data/totw_modded/worldgen/template_pool/end/bottom.json
data/totw_modded/worldgen/template_pool/end/top.json
data/totw_modded/worldgen/template_pool/everbright/bottom.json
data/totw_modded/worldgen/template_pool/everbright/top.json
data/totw_modded/worldgen/template_pool/everdawn/bottom.json
data/totw_modded/worldgen/template_pool/everdawn/top.json
data/totw_modded/worldgen/template_pool/glacio/bottom.json
data/totw_modded/worldgen/template_pool/ice/bottom.json
data/totw_modded/worldgen/template_pool/ice/top.json
data/totw_modded/worldgen/template_pool/jungle/bottom.json
data/totw_modded/worldgen/template_pool/jungle/top.json
data/totw_modded/worldgen/template_pool/mars/bottom.json
data/totw_modded/worldgen/template_pool/mercury/bottom.json
data/totw_modded/worldgen/template_pool/moon/bottom.json
data/totw_modded/worldgen/template_pool/nether/bottom.json
data/totw_modded/worldgen/template_pool/ocean/bottom.json
data/totw_modded/worldgen/template_pool/ocean/top.json
data/totw_modded/worldgen/template_pool/ocean_warm/bottom.json
data/totw_modded/worldgen/template_pool/ocean_warm/top.json
data/totw_modded/worldgen/template_pool/ratlantis/bottom.json
data/totw_modded/worldgen/template_pool/ratlantis/top.json
data/totw_modded/worldgen/template_pool/regular/bottom.json
data/totw_modded/worldgen/template_pool/regular/top.json
data/totw_modded/worldgen/template_pool/tw_canopy/bottom.json
data/totw_modded/worldgen/template_pool/tw_canopy/top.json
data/totw_modded/worldgen/template_pool/tw_mangrove/bottom.json
data/totw_modded/worldgen/template_pool/tw_mangrove/top.json
data/totw_modded/worldgen/template_pool/venus/bottom.json
```

Tag: `data/totw_modded/tags/blocks/tower_waystones.json` (plural `blocks` folder, correct for 1.19.2). It loads: in-game `execute if block ... #totw_modded:tower_waystones` matched the waystones (see 'Finding the spots').

## API differences handled

Same code as 1.20.1 except:

- `Registries.STRUCTURE_PROCESSOR` does not exist on 1.19.2: the processor type is registered with `DeferredRegister.create(Registry.STRUCTURE_PROCESSOR_REGISTRY, ...)` (`net.minecraft.core.Registry`).
- `StructureTemplate.StructureBlockInfo` is a class with public fields on 1.19.2, not a record: `relativeBlockInfo.state` / `relativeBlockInfo.pos` instead of `state()` / `pos()`. The constructor `(BlockPos, BlockState, CompoundTag)` is the same.
- Unchanged and compiled as-is: `ForgeConfigSpec` (with `isLoaded()`), `ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ...)`, `FMLJavaModLoadingContext.get().getModEventBus()`, `ModConfigEvent.Reloading`, `ServerAboutToStartEvent`, `BlockTags.create`, `processBlock(LevelReader, BlockPos, BlockPos, StructureBlockInfo, StructureBlockInfo, StructurePlaceSettings)`, `DirectionProperty`, `ForgeRegistries.BLOCKS`.
- Data folders: 1.19.2 uses plural folders, so the tag is `data/totw_modded/tags/blocks/tower_waystones.json`.
- `optional-datapacks/no-waystones/pack.mcmeta`: `pack_format` 10 (data pack format for 1.19.2; the 1.20.1 one used 15).

## Build

```
$ JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./gradlew clean build   # Java 17.0.21, Gradle 7.5, ForgeGradle 5.1
BUILD SUCCESSFUL in 13m 58s
12 actionable tasks: 12 executed
$ ls build/libs
totw_modded-1.19.2-1.0.7.jar
$ sha256sum totw_modded-1.19.2-1.0.7.jar
e1647e540696656ca8bfbf96847671fd8b2972494c44e816a251623df0873e66  totw_modded-1.19.2-1.0.7.jar
$ unzip -l totw_modded-1.19.2-1.0.7.jar | grep -E 'TotwConfig|WaystoneConfigProcessor|TowersOfTheWildModded.class|processor_list|tower_waystones'
     3319  2026-12-17 04:09   net/celsiusqc/totw_modded/TowersOfTheWildModded.class
     5779  2026-12-17 04:09   net/celsiusqc/totw_modded/config/TotwConfig.class
     9005  2026-12-17 04:09   net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class
        0  2026-12-17 04:09   data/totw_modded/worldgen/processor_list/
      110  2026-12-17 04:09   data/totw_modded/worldgen/processor_list/waystone_swap.json
      636  2026-12-17 04:09   data/totw_modded/tags/blocks/tower_waystones.json
$ unzip -p totw_modded-1.19.2-1.0.7.jar data/totw_modded/worldgen/processor_list/waystone_swap.json
{
    "processors": [
        {
            "processor_type": "totw_modded:waystone_config"
        }
    ]
}
```

## Server test setup

- Dev server: `sh ./gradlew runServer` (Forge 1.19.2-43.2.2, Java 17.0.21), headless. `--args=--nogui` cannot be used on this ForgeGradle 5 setup (it replaces Forge's own launch arguments and the launcher fails with "Missing required option(s) [fml.forgeVersion ...]"); without it the server starts headless with no GUI.
- Real Waystones in the dev runtime, from the branch's own build.gradle dev deps (curse.maven): Waystones 11.4.0 for Forge 1.19.x (CurseForge file 4513838) and Balm 4.5.7 (file 4442591). The other dev mods in build.gradle were loaded as well.
- `run/eula.txt`: `eula=true`; `run/server.properties`: `online-mode=false`, `level-seed=12345`, a new `level-name` per case (fresh world each time), RCON on 127.0.0.1 to send commands (Gradle does not forward stdin).
- `run/config/totw_modded-common.toml`: deleted before A and E (so Forge generates it), and for B, C, D the generated file with only the two values changed. Server restarted for every case.
- After `stop`, the server saves and exits normally ("All dimensions are saved"); Gradle then prints "Gradle build daemon disappeared unexpectedly", so the outputs show `EXIT 1`. That is the dev server's own exit ending the single-use Gradle process, not a crash.
- Blocked host during the runs: `moddinglegacy.com` (an update check from one of the other dev mods, Blue Skies / Structure Gel). Not needed for the test.
- Small difference from 1.20.1: on a fresh config, Forge 43 prints the "Correcting" line and the "replacementBlock was corrected" line, but no line for `waystones`; the generated file still contains `waystones = true` (shown in case A).
- Nothing from the test run (run/, worlds, Waystones/Balm jars) is committed.

## Finding the spots (scratch world A0, same seed, defaults)

Scanned 21x21 columns, y 60-199, around each placed tower with `execute if block X Y Z #totw_modded:tower_waystones` and `execute if block X Y Z minecraft:chest`:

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

## Case A: defaults (config file freshly generated)

Generated `config/totw_modded-common.toml` (in full):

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
PID 3269
SERVER READY after 64s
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
  158, 112, 158 has the following block data: {x: 158, y: 112, z: 158, id: "waystones:waystone", UUID: [I; 845098576, 1879524642, -1816311702, -2105376226]}
  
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
  476, 138, 164 has the following block data: {x: 476, y: 138, z: 164, id: "waystones:waystone", UUID: [I; -1339013460, 542656824, -1451824784, 2010933660]}
  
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
  797, 114, 163 has the following block data: {x: 797, y: 114, z: 163, id: "waystones:waystone", UUID: [I; 1095383270, 139084155, -1936219132, -472057859]}
  
> datapack list
  There are 20 data packs enabled: [vanilla (built-in)], [mod:totw_modded], [mod:mixinextras], [mod:blue_skies], [mod:resourcefullib], [mod:cumulus_menus], [mod:botarium], [mod:aether], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:hangglider], [mod:the_bumblezone], [mod:resourcefulconfig], [mod:paraglider], [mod:forge], [mod:curios], [mod:waystones], [mod:structure_gel], [mod:ad_astra]
  There are no more data packs available
  
> save-all flush
  Saving the game (this may take a moment!)
  Saved the game
  
EXIT 1
```

WARN/ERROR lines mentioning totw_modded / waystone_config / processor / replacementBlock:

```
[04:17:26] [main/WARN] [ne.mi.co.ForgeConfigSpec/CORE]: Configuration file <tmp>/repo/run/config/totw_modded-common.toml is not correct. Correcting
[04:17:26] [main/WARN] [ne.mi.co.ForgeConfigSpec/CORE]: Incorrect key replacementBlock was corrected from null to its default, minecraft:air. 
```
Total ERROR lines in the server log: 0

The ForgeConfigSpec lines are Forge's own message when it fills a brand-new config file with defaults (allowed by the test plan).

## Case B: waystones = false, replacementBlock = "minecraft:air"

```
=== case B: config before start ===
waystones = false
replacementBlock = "minecraft:air"

PID 3655
SERVER READY after 72s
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
  There are 20 data packs enabled: [vanilla (built-in)], [mod:totw_modded], [mod:mixinextras], [mod:blue_skies], [mod:resourcefullib], [mod:cumulus_menus], [mod:botarium], [mod:aether], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:hangglider], [mod:the_bumblezone], [mod:resourcefulconfig], [mod:paraglider], [mod:forge], [mod:curios], [mod:waystones], [mod:structure_gel], [mod:ad_astra]
  There are no more data packs available
  
> save-all flush
  Saving the game (this may take a moment!)
  Saved the game
  
EXIT 1
```

WARN/ERROR lines mentioning totw_modded / waystone_config / processor / replacementBlock:

```
(none)
```
Total ERROR lines in the server log: 0

## Case C: waystones = false, replacementBlock = "minecraft:lodestone"

```
=== case C: config before start ===
waystones = false
replacementBlock = "minecraft:lodestone"

PID 4269
SERVER READY after 67s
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
  There are 20 data packs enabled: [vanilla (built-in)], [mod:totw_modded], [mod:mixinextras], [mod:blue_skies], [mod:resourcefullib], [mod:cumulus_menus], [mod:botarium], [mod:aether], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:hangglider], [mod:the_bumblezone], [mod:resourcefulconfig], [mod:paraglider], [mod:forge], [mod:curios], [mod:waystones], [mod:structure_gel], [mod:ad_astra]
  There are no more data packs available
  
> save-all flush
  Saving the game (this may take a moment!)
  Saved the game
  
EXIT 1
```

WARN/ERROR lines mentioning totw_modded / waystone_config / processor / replacementBlock:

```
(none)
```
Total ERROR lines in the server log: 0

## Case D: waystones = false, replacementBlock = "minecraft:not_a_real_block"

```
=== case D: config before start ===
waystones = false
replacementBlock = "minecraft:not_a_real_block"

PID 4657
SERVER READY after 69s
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
  There are 20 data packs enabled: [vanilla (built-in)], [mod:totw_modded], [mod:mixinextras], [mod:blue_skies], [mod:resourcefullib], [mod:cumulus_menus], [mod:botarium], [mod:aether], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:hangglider], [mod:the_bumblezone], [mod:resourcefulconfig], [mod:paraglider], [mod:forge], [mod:curios], [mod:waystones], [mod:structure_gel], [mod:ad_astra]
  There are no more data packs available
  
> save-all flush
  Saving the game (this may take a moment!)
  Saved the game
  
EXIT 1
```

WARN/ERROR lines mentioning totw_modded / waystone_config / processor / replacementBlock:

```
[04:22:09] [Server thread/WARN] [ne.ce.to.co.TotwConfig/]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
```
Total ERROR lines in the server log: 0

Exactly 1 WARN line for the bad id; no crash, server stopped normally.

## Case E: default config (freshly generated) + no-waystones datapack in the world

```
=== case E: config before start ===
(no config file; Forge will generate defaults)
datapack copied: run/world_E/datapacks/no-waystones
PID 5037
SERVER READY after 73s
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
  There are 21 data packs enabled: [vanilla (built-in)], [mod:totw_modded], [mod:mixinextras], [mod:blue_skies], [mod:resourcefullib], [mod:cumulus_menus], [mod:botarium], [mod:aether], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:hangglider], [mod:the_bumblezone], [mod:resourcefulconfig], [mod:paraglider], [mod:forge], [mod:curios], [mod:waystones], [mod:structure_gel], [mod:ad_astra], [file/no-waystones (world)]
  There are no more data packs available
  
> save-all flush
  Saving the game (this may take a moment!)
  Saved the game
  
EXIT 1
```

WARN/ERROR lines mentioning totw_modded / waystone_config / processor / replacementBlock:

```
[04:23:34] [main/WARN] [ne.mi.co.ForgeConfigSpec/CORE]: Configuration file <tmp>/repo/run/config/totw_modded-common.toml is not correct. Correcting
[04:23:34] [main/WARN] [ne.mi.co.ForgeConfigSpec/CORE]: Incorrect key replacementBlock was corrected from null to its default, minecraft:air. 
```
Total ERROR lines in the server log: 0

The ForgeConfigSpec lines are Forge's own message when it fills a brand-new config file with defaults (allowed by the test plan).

## Nothing else changed (block diff of each world against case A)

Saved region files were compared block by block in the upper part of each tower (y 100-200, 23x23 columns centred on each tower; ground level is below y 100 and has ordinary worldgen noise between worlds such as grass and ferns, which is unrelated to the towers).

```
== A vs B (tower upper part, y 100-200, 23x23 around each tower)
  158 112 158: waystones:waystone[facing=east,half=lower,waterlogged=false] -> minecraft:air
  158 113 158: waystones:waystone[facing=east,half=upper,waterlogged=false] -> minecraft:air
box 148:100:148:170:200:170: 2 block(s) differ
  476 138 164: waystones:sandy_waystone[facing=south,half=lower,waterlogged=false] -> minecraft:air
  476 139 164: waystones:sandy_waystone[facing=south,half=upper,waterlogged=false] -> minecraft:air
box 466:100:152:488:200:174: 2 block(s) differ
  797 114 163: waystones:mossy_waystone[facing=north,half=lower,waterlogged=false] -> minecraft:air
  797 115 163: waystones:mossy_waystone[facing=north,half=upper,waterlogged=false] -> minecraft:air
box 787:100:153:809:200:175: 2 block(s) differ
TOTAL differing blocks: 6
== A vs C (tower upper part, y 100-200, 23x23 around each tower)
  158 112 158: waystones:waystone[facing=east,half=lower,waterlogged=false] -> minecraft:lodestone
  158 113 158: waystones:waystone[facing=east,half=upper,waterlogged=false] -> minecraft:air
box 148:100:148:170:200:170: 2 block(s) differ
  476 138 164: waystones:sandy_waystone[facing=south,half=lower,waterlogged=false] -> minecraft:lodestone
  476 139 164: waystones:sandy_waystone[facing=south,half=upper,waterlogged=false] -> minecraft:air
box 466:100:152:488:200:174: 2 block(s) differ
  797 114 163: waystones:mossy_waystone[facing=north,half=lower,waterlogged=false] -> minecraft:lodestone
  797 115 163: waystones:mossy_waystone[facing=north,half=upper,waterlogged=false] -> minecraft:air
box 787:100:153:809:200:175: 2 block(s) differ
TOTAL differing blocks: 6
== A vs D (tower upper part, y 100-200, 23x23 around each tower)
  158 112 158: waystones:waystone[facing=east,half=lower,waterlogged=false] -> minecraft:air
  158 113 158: waystones:waystone[facing=east,half=upper,waterlogged=false] -> minecraft:air
box 148:100:148:170:200:170: 2 block(s) differ
  476 138 164: waystones:sandy_waystone[facing=south,half=lower,waterlogged=false] -> minecraft:air
  476 139 164: waystones:sandy_waystone[facing=south,half=upper,waterlogged=false] -> minecraft:air
box 466:100:152:488:200:174: 2 block(s) differ
  797 114 163: waystones:mossy_waystone[facing=north,half=lower,waterlogged=false] -> minecraft:air
  797 115 163: waystones:mossy_waystone[facing=north,half=upper,waterlogged=false] -> minecraft:air
box 787:100:153:809:200:175: 2 block(s) differ
TOTAL differing blocks: 6
== A vs E (tower upper part, y 100-200, 23x23 around each tower)
  158 112 158: waystones:waystone[facing=east,half=lower,waterlogged=false] -> minecraft:air
  158 113 158: waystones:waystone[facing=east,half=upper,waterlogged=false] -> minecraft:air
box 148:100:148:170:200:170: 2 block(s) differ
  476 138 164: waystones:sandy_waystone[facing=south,half=lower,waterlogged=false] -> minecraft:air
  476 139 164: waystones:sandy_waystone[facing=south,half=upper,waterlogged=false] -> minecraft:air
box 466:100:152:488:200:174: 2 block(s) differ
  797 114 163: waystones:mossy_waystone[facing=north,half=lower,waterlogged=false] -> minecraft:air
  797 115 163: waystones:mossy_waystone[facing=north,half=upper,waterlogged=false] -> minecraft:air
box 787:100:153:809:200:175: 2 block(s) differ
TOTAL differing blocks: 6
```
