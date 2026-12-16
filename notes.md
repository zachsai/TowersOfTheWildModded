# Results: TOML config for tower waystones (prototype, 1.0.8-proto2)

Prototype for discussion, never for release.

- Branch: `proto/waystone-swap-toml-1.20.1-forge`
- Commit: `db2b6ef4bd7afb4a9ca3f0c3aebfe24d4b1da344` (base `e0d54342`)
- Jar: `totw_modded-forge-1.20.1-1.0.8-proto2.jar` (built with `./gradlew clean build`, Java 17.0.21, from the exact committed source)
- sha256: `80466948f99517130cbc7f42b2d7259038bce8466ead8b6b522bee7f293383b9`

## Summary

| Case | Config | Lower spot | Upper spot | Chest | Result |
|---|---|---|---|---|---|
| A | defaults (file freshly generated) | waystone | waystone | yes | pass, all 3 towers |
| B | waystones=false, air | air | air | yes | pass, only the 2 waystone blocks changed |
| C | waystones=false, minecraft:lodestone | lodestone | air | yes | pass |
| D | waystones=false, minecraft:not_a_real_block | air | air | yes | pass, booted, exactly 1 warning, no crash |
| E | waystones=false, minecraft:oak_door | oak_door lower (same facing as the waystone) | oak_door upper | yes | pass |
| F | defaults + no-waystones datapack in world/datapacks | air | air | yes | pass, datapack still wins over the config |

Behaviour of replacementBlock (also written in the TOML comment):
- one-block block (or air) -> goes in the waystone's lower spot, upper spot becomes air (never stacked twice);
- two-tall block with the vanilla `half=lower/upper` property (doors, tall flowers, tall grass) -> lower half in the lower spot, upper half in the upper spot, facing copied from the waystone when the block has a facing;
- waystone block-entity data is always dropped (no leftover NBT);
- unknown / invalid id -> air, one WARN line per server start (or config reload), no crash;
- config not loaded yet -> treated as defaults (keep waystones).

The optional `optional-datapacks/no-waystones` datapack replaces the whole `totw_modded:waystone_swap` processor list, so when it is installed it wins over the config (waystones removed whatever the TOML says). Unchanged from proto1.

## Changed files

```
gradle.properties                                  |   2 +-
 .../totw_modded/TowersOfTheWildModded.java         |  30 +++++-
 .../celsiusqc/totw_modded/config/TotwConfig.java   | 104 ++++++++++++++++++++
 .../worldgen/WaystoneConfigProcessor.java          | 109 +++++++++++++++++++++
 .../worldgen/processor_list/waystone_swap.json     |   6 +-
 5 files changed, 247 insertions(+), 4 deletions(-)
```

- `TowersOfTheWildModded.java`: registers the config (COMMON) and the processor type.
- `config/TotwConfig.java`: ForgeConfigSpec with `waystones` and `replacementBlock`.
- `worldgen/WaystoneConfigProcessor.java`: processor `totw_modded:waystone_config`.
- `processor_list/waystone_swap.json`: now `{"processors": [{"processor_type": "totw_modded:waystone_config"}]}`.
- `gradle.properties`: `mod_version=1.0.8-proto2`.

## Build

```
$ ./gradlew clean build      # JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
BUILD SUCCESSFUL in 52s
$ ls build/libs
totw_modded-forge-1.20.1-1.0.8-proto2.jar
$ sha256sum totw_modded-forge-1.20.1-1.0.8-proto2.jar
80466948f99517130cbc7f42b2d7259038bce8466ead8b6b522bee7f293383b9  totw_modded-forge-1.20.1-1.0.8-proto2.jar
$ unzip -l totw_modded-forge-1.20.1-1.0.8-proto2.jar | grep -E 'class|processor_list|tower_waystones'
636  2026-12-16 20:57   data/totw_modded/tags/blocks/tower_waystones.json
        0  1970-01-11 22:58   data/totw_modded/worldgen/processor_list/
      110  2026-12-16 20:57   data/totw_modded/worldgen/processor_list/waystone_swap.json
     3319  2026-12-16 20:57   net/celsiusqc/totw_modded/TowersOfTheWildModded.class
     5779  2026-12-16 20:57   net/celsiusqc/totw_modded/config/TotwConfig.class
     9052  2026-12-16 20:57   net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class
$ unzip -p totw_modded-forge-1.20.1-1.0.8-proto2.jar data/totw_modded/worldgen/processor_list/waystone_swap.json
{
    "processors": [
        {
            "processor_type": "totw_modded:waystone_config"
        }
    ]
}
```

## Dev server setup

- `./gradlew runServer --args=--nogui` (dev server, no client), Waystones and Balm from the repo's own dev dependencies.
- `run/eula.txt`: `eula=true`; `run/server.properties`: `online-mode=false`, `level-seed=12345`, a new `level-name` per case (fresh world each time), RCON on localhost to send commands (Gradle does not forward stdin to the server).
- `run/config/totw_modded-common.toml` edited between runs; server restarted each time.
- Tower positions found once in a scratch world (world_A0, same seed, defaults) and identical in every run:
  - regular: waystone 158 112 158 (lower) / 158 113 158 (upper), chest 154 112 158
  - desert: sandy_waystone 476 138 164 / 476 139 164, chest 476 138 168
  - jungle: mossy_waystone 797 114 163 / 797 115 163, chest 797 114 167

Command list sent in every case (each `execute if block` prints Test passed / Test failed):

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
execute if block 158 112 158 minecraft:oak_door[half=lower]
execute if block 158 113 158 minecraft:oak_door[half=upper]
execute if block 154 112 158 minecraft:chest
data get block 158 112 158
execute if block 476 138 164 waystones:sandy_waystone[half=lower]
execute if block 476 139 164 waystones:sandy_waystone[half=upper]
execute if block 476 138 164 minecraft:air
execute if block 476 139 164 minecraft:air
execute if block 476 138 164 minecraft:lodestone
execute if block 476 138 164 minecraft:oak_door[half=lower]
execute if block 476 139 164 minecraft:oak_door[half=upper]
execute if block 476 138 168 minecraft:chest
data get block 476 138 164
execute if block 797 114 163 waystones:mossy_waystone[half=lower]
execute if block 797 115 163 waystones:mossy_waystone[half=upper]
execute if block 797 114 163 minecraft:air
execute if block 797 115 163 minecraft:air
execute if block 797 114 163 minecraft:lodestone
execute if block 797 114 163 minecraft:oak_door[half=lower]
execute if block 797 115 163 minecraft:oak_door[half=upper]
execute if block 797 114 167 minecraft:chest
data get block 797 114 163
datapack list
save-all flush
```

## Case A: defaults (config file freshly generated)

Generated `run/config/totw_modded-common.toml` (in full):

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
PID 3440
SERVER READY after 83s
> forceload add 96 96 223 223
  Marked [6, 6] chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked [26, 6] chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked [46, 6] chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded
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
> execute if block 158 112 158 minecraft:oak_door[half=lower]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper]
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
> execute if block 476 138 164 minecraft:oak_door[half=lower]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper]
  Test failed
> execute if block 476 138 168 minecraft:chest
  Test passed
> data get block 476 138 164
  476, 138, 164 has the following block data: {x: 476, y: 138, z: 164, id: "waystones:waystone", UUID: [I; 1827137947, -775469826, -2063946365, -1236944099]}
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
> execute if block 797 114 163 minecraft:oak_door[half=lower]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper]
  Test failed
> execute if block 797 114 167 minecraft:chest
  Test passed
> data get block 797 114 163
  797, 114, 163 has the following block data: {x: 797, y: 114, z: 163, id: "waystones:waystone", UUID: [I; -1282479619, 980829659, -1395225630, -495444116]}
> datapack list
  There are 28 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:crashutilities], [mod:botarium], [mod:aether], [mod:jei], [mod:suggestionproviderfix], [mod:resourcefulconfig], [mod:hangglider], [mod:flywheel], [mod:curios], [mod:create], [mod:waystones], [mod:citadel], [mod:rats], [mod:mixinextras], [mod:resourcefullib], [mod:worldedit], [mod:cumulus_menus], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:crafttweaker], [mod:paraglider], [mod:forge], [mod:twilightforest], [mod:ad_astra], [builtin/aether_accessories (built-in)]
  There are 3 data pack(s) available: [builtin/aether_ruined_portal (built-in)], [builtin/aether_temporary_freezing (built-in)], [ratlantis (feature)]
> save-all flush
  Saving the game (this may take a moment!)
  Saved the game
EXIT 0
```

WARN/ERROR lines mentioning totw_modded / processor / waystone_config / replacementBlock (server console; the `waystones` line is included for completeness):

```
[21:09:47] [main/WARN] [ne.mi.co.ForgeConfigSpec/CORE]: Configuration file /home/user/TowersOfTheWildModded/run/config/totw_modded-common.toml is not correct. Correcting
[21:09:47] [main/WARN] [ne.mi.co.ForgeConfigSpec/CORE]: Incorrect key waystones was corrected from null to its default, true.
[21:09:47] [main/WARN] [ne.mi.co.ForgeConfigSpec/CORE]: Incorrect key replacementBlock was corrected from null to its default, minecraft:air.
```

Note: these `ForgeConfigSpec` lines are Forge's own standard message when it fills a brand-new, empty config file with defaults (the same lines appear for other mods' configs, e.g. Balm's and Rats'). They are printed only on the very first start, when the file is created, and not in any later run (B to F show none). No line comes from the mod's code.

## Case B: waystones = false, replacementBlock = "minecraft:air"

```
=== case B: config before start ===
waystones = false
replacementBlock = "minecraft:air"
PID 3739
SERVER READY after 80s
> forceload add 96 96 223 223
  Marked [6, 6] chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked [26, 6] chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked [46, 6] chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded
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
> execute if block 158 112 158 minecraft:oak_door[half=lower]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper]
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
> execute if block 476 138 164 minecraft:oak_door[half=lower]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper]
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
> execute if block 797 114 163 minecraft:oak_door[half=lower]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper]
  Test failed
> execute if block 797 114 167 minecraft:chest
  Test passed
> data get block 797 114 163
  The target block is not a block entity
> datapack list
  There are 28 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:crashutilities], [mod:botarium], [mod:aether], [mod:jei], [mod:suggestionproviderfix], [mod:resourcefulconfig], [mod:hangglider], [mod:flywheel], [mod:curios], [mod:create], [mod:waystones], [mod:citadel], [mod:rats], [mod:mixinextras], [mod:resourcefullib], [mod:worldedit], [mod:cumulus_menus], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:crafttweaker], [mod:paraglider], [mod:forge], [mod:twilightforest], [mod:ad_astra], [builtin/aether_accessories (built-in)]
  There are 3 data pack(s) available: [builtin/aether_ruined_portal (built-in)], [builtin/aether_temporary_freezing (built-in)], [ratlantis (feature)]
> save-all flush
  Saving the game (this may take a moment!)
  Saved the game
EXIT 0
```

Log WARN/ERROR lines mentioning totw_modded / processor / waystone_config / replacementBlock: (none)

## Case C: waystones = false, replacementBlock = "minecraft:lodestone"

```
=== case C: config before start ===
waystones = false
replacementBlock = "minecraft:lodestone"
PID 4025
SERVER READY after 76s
> forceload add 96 96 223 223
  Marked [6, 6] chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked [26, 6] chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked [46, 6] chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded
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
> execute if block 158 112 158 minecraft:oak_door[half=lower]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper]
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
  Test failed
> execute if block 476 139 164 minecraft:air
  Test passed
> execute if block 476 138 164 minecraft:lodestone
  Test passed
> execute if block 476 138 164 minecraft:oak_door[half=lower]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper]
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
  Test failed
> execute if block 797 115 163 minecraft:air
  Test passed
> execute if block 797 114 163 minecraft:lodestone
  Test passed
> execute if block 797 114 163 minecraft:oak_door[half=lower]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper]
  Test failed
> execute if block 797 114 167 minecraft:chest
  Test passed
> data get block 797 114 163
  The target block is not a block entity
> datapack list
  There are 28 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:crashutilities], [mod:botarium], [mod:aether], [mod:jei], [mod:suggestionproviderfix], [mod:resourcefulconfig], [mod:hangglider], [mod:flywheel], [mod:curios], [mod:create], [mod:waystones], [mod:citadel], [mod:rats], [mod:mixinextras], [mod:resourcefullib], [mod:worldedit], [mod:cumulus_menus], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:crafttweaker], [mod:paraglider], [mod:forge], [mod:twilightforest], [mod:ad_astra], [builtin/aether_accessories (built-in)]
  There are 3 data pack(s) available: [builtin/aether_ruined_portal (built-in)], [builtin/aether_temporary_freezing (built-in)], [ratlantis (feature)]
> save-all flush
  Saving the game (this may take a moment!)
  Saved the game
EXIT 0
```

Log WARN/ERROR lines: (none)

## Case D: waystones = false, replacementBlock = "minecraft:not_a_real_block"

```
=== case D: config before start ===
waystones = false
replacementBlock = "minecraft:not_a_real_block"
PID 4301
SERVER READY after 82s
> forceload add 96 96 223 223
  Marked [6, 6] chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked [26, 6] chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked [46, 6] chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded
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
> execute if block 158 112 158 minecraft:oak_door[half=lower]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper]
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
> execute if block 476 138 164 minecraft:oak_door[half=lower]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper]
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
> execute if block 797 114 163 minecraft:oak_door[half=lower]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper]
  Test failed
> execute if block 797 114 167 minecraft:chest
  Test passed
> data get block 797 114 163
  The target block is not a block entity
> datapack list
  There are 28 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:crashutilities], [mod:botarium], [mod:aether], [mod:jei], [mod:suggestionproviderfix], [mod:resourcefulconfig], [mod:hangglider], [mod:flywheel], [mod:curios], [mod:create], [mod:waystones], [mod:citadel], [mod:rats], [mod:mixinextras], [mod:resourcefullib], [mod:worldedit], [mod:cumulus_menus], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:crafttweaker], [mod:paraglider], [mod:forge], [mod:twilightforest], [mod:ad_astra], [builtin/aether_accessories (built-in)]
  There are 3 data pack(s) available: [builtin/aether_ruined_portal (built-in)], [builtin/aether_temporary_freezing (built-in)], [ratlantis (feature)]
> save-all flush
  Saving the game (this may take a moment!)
  Saved the game
EXIT 0
```

Log WARN/ERROR lines (exactly one, logged at server start):

```
[16Dec2026 21:16:32.076] [Server thread/WARN] [net.celsiusqc.totw_modded.config.TotwConfig/]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
```

## Case E: waystones = false, replacementBlock = "minecraft:oak_door"

```
=== case E: config before start ===
waystones = false
replacementBlock = "minecraft:oak_door"
PID 4580
SERVER READY after 80s
> forceload add 96 96 223 223
  Marked [6, 6] chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked [26, 6] chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked [46, 6] chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded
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
  Test failed
> execute if block 158 112 158 minecraft:lodestone
  Test failed
> execute if block 158 112 158 minecraft:oak_door[half=lower]
  Test passed
> execute if block 158 113 158 minecraft:oak_door[half=upper]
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
  Test failed
> execute if block 476 138 164 minecraft:lodestone
  Test failed
> execute if block 476 138 164 minecraft:oak_door[half=lower]
  Test passed
> execute if block 476 139 164 minecraft:oak_door[half=upper]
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
  Test failed
> execute if block 797 114 163 minecraft:lodestone
  Test failed
> execute if block 797 114 163 minecraft:oak_door[half=lower]
  Test passed
> execute if block 797 115 163 minecraft:oak_door[half=upper]
  Test passed
> execute if block 797 114 167 minecraft:chest
  Test passed
> data get block 797 114 163
  The target block is not a block entity
> datapack list
  There are 28 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:crashutilities], [mod:botarium], [mod:aether], [mod:jei], [mod:suggestionproviderfix], [mod:resourcefulconfig], [mod:hangglider], [mod:flywheel], [mod:curios], [mod:create], [mod:waystones], [mod:citadel], [mod:rats], [mod:mixinextras], [mod:resourcefullib], [mod:worldedit], [mod:cumulus_menus], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:crafttweaker], [mod:paraglider], [mod:forge], [mod:twilightforest], [mod:ad_astra], [builtin/aether_accessories (built-in)]
  There are 3 data pack(s) available: [builtin/aether_ruined_portal (built-in)], [builtin/aether_temporary_freezing (built-in)], [ratlantis (feature)]
> save-all flush
  Saving the game (this may take a moment!)
  Saved the game
EXIT 0
```

What is at the two spots (from the saved world):
- regular: lower `minecraft:oak_door[facing=east,half=lower,hinge=left,open=false,powered=false]`, upper `minecraft:oak_door[facing=east,half=upper,...]` (waystone faced east)
- desert: lower/upper oak_door facing=south (waystone faced south)
- jungle: lower/upper oak_door facing=north (waystone faced north)

Log WARN/ERROR lines: (none)

## Case F: defaults + optional no-waystones datapack

```
$ (start world_F with default config, waystones = true, replacementBlock = "minecraft:air"; stop)
=== case F: config before start ===
waystones = true
replacementBlock = "minecraft:air"
PID 5004
SERVER READY after 78s
> datapack list
  There are 28 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:crashutilities], [mod:botarium], [mod:aether], [mod:jei], [mod:suggestionproviderfix], [mod:resourcefulconfig], [mod:hangglider], [mod:flywheel], [mod:curios], [mod:create], [mod:waystones], [mod:citadel], [mod:rats], [mod:mixinextras], [mod:resourcefullib], [mod:worldedit], [mod:cumulus_menus], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:crafttweaker], [mod:paraglider], [mod:forge], [mod:twilightforest], [mod:ad_astra], [builtin/aether_accessories (built-in)]
  There are 3 data pack(s) available: [builtin/aether_ruined_portal (built-in)], [builtin/aether_temporary_freezing (built-in)], [ratlantis (feature)]
EXIT 0
$ mkdir -p run/world_F/datapacks && cp -r optional-datapacks/no-waystones run/world_F/datapacks/
$ (restart world_F, same default config)
PID 5265
SERVER READY after 54s
> forceload add 96 96 223 223
  Marked [6, 6] chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded
> forceload add 416 96 543 223
  Marked [26, 6] chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded
> forceload add 736 96 863 223
  Marked [46, 6] chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded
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
> execute if block 158 112 158 minecraft:oak_door[half=lower]
  Test failed
> execute if block 158 113 158 minecraft:oak_door[half=upper]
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
> execute if block 476 138 164 minecraft:oak_door[half=lower]
  Test failed
> execute if block 476 139 164 minecraft:oak_door[half=upper]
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
> execute if block 797 114 163 minecraft:oak_door[half=lower]
  Test failed
> execute if block 797 115 163 minecraft:oak_door[half=upper]
  Test failed
> execute if block 797 114 167 minecraft:chest
  Test passed
> data get block 797 114 163
  The target block is not a block entity
> datapack list
  There are 29 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:crashutilities], [mod:botarium], [mod:aether], [mod:jei], [mod:suggestionproviderfix], [mod:resourcefulconfig], [mod:hangglider], [mod:flywheel], [mod:curios], [mod:create], [mod:waystones], [mod:citadel], [mod:rats], [mod:mixinextras], [mod:resourcefullib], [mod:worldedit], [mod:cumulus_menus], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:crafttweaker], [mod:paraglider], [mod:forge], [mod:twilightforest], [mod:ad_astra], [builtin/aether_accessories (built-in)], [file/no-waystones (world)]
  There are 3 data pack(s) available: [builtin/aether_ruined_portal (built-in)], [builtin/aether_temporary_freezing (built-in)], [ratlantis (feature)]
> save-all flush
  Saving the game (this may take a moment!)
  Saved the game
EXIT 0
```

Log WARN/ERROR lines: (none)

## Nothing else changed (B to E against A)

Per-layer non-air block counts in a 33x33 box centred on each waystone, from 20 layers below to 15 above it (the tower tops, above the terrain). Only the two waystone layers differ, by exactly the expected amount (B/D: -1 and -1; C: lodestone keeps the lower layer, -1 above; E: door keeps both):

```
regular (waystone lower half at y=112); columns: world_A world_B world_C world_D world_E
  y=127:     0     0     0     0     0
  y=126:     0     0     0     0     0
  y=125:     0     0     0     0     0
  y=124:     0     0     0     0     0
  y=123:     0     0     0     0     0
  y=122:     0     0     0     0     0
  y=121:     0     0     0     0     0
  y=120:     0     0     0     0     0
  y=119:     1     1     1     1     1
  y=118:     1     1     1     1     1
  y=117:     1     1     1     1     1
  y=116:     9     9     9     9     9
  y=115:    25    25    25    25    25
  y=114:     5     5     5     5     5
  y=113:     5     4     4     4     5   <- differs: world_B -1, world_C -1, world_D -1
  y=112:    36    35    36    35    36   <- differs: world_B -1, world_D -1
  y=111:    97    97    97    97    97
  y=110:    45    45    45    45    45
  y=109:    17    17    17    17    17
  y=108:    17    17    17    17    17
  y=107:    17    17    17    17    17
  y=106:    13    13    13    13    13
  y=105:    13    13    13    13    13
  y=104:    12    12    12    12    12
  y=103:    11    11    11    11    11
  y=102:    10    10    10    10    10
  y=101:    11    11    11    11    11
  y=100:    13    13    13    13    13
  y=99:    11    11    11    11    11
  y=98:    13    13    13    13    13
  y=97:    13    13    13    13    13
  y=96:    11    11    11    11    11
  y=95:    11    11    11    11    11
  y=94:    13    13    13    13    13
  y=93:    11    11    11    11    11
  y=92:    13    13    13    13    13
  total:   455   453   454   453   455
desert (waystone lower half at y=138); columns: world_A world_B world_C world_D world_E
  y=153:     0     0     0     0     0
  y=152:     0     0     0     0     0
  y=151:     0     0     0     0     0
  y=150:     0     0     0     0     0
  y=149:     0     0     0     0     0
  y=148:     0     0     0     0     0
  y=147:     0     0     0     0     0
  y=146:     0     0     0     0     0
  y=145:     4     4     4     4     4
  y=144:    10    10    10    10    10
  y=143:    26    26    26    26    26
  y=142:    42    42    42    42    42
  y=141:    64    64    64    64    64
  y=140:    21    21    21    21    21
  y=139:     8     7     7     7     8   <- differs: world_B -1, world_C -1, world_D -1
  y=138:    39    38    39    38    39   <- differs: world_B -1, world_D -1
  y=137:   108   108   108   108   108
  y=136:    50    50    50    50    50
  y=135:    23    23    23    23    23
  y=134:    20    20    20    20    20
  y=133:    19    19    19    19    19
  y=132:    13    13    13    13    13
  y=131:    13    13    13    13    13
  y=130:    12    12    12    12    12
  y=129:    11    11    11    11    11
  y=128:    10    10    10    10    10
  y=127:    11    11    11    11    11
  y=126:    13    13    13    13    13
  y=125:    11    11    11    11    11
  y=124:    13    13    13    13    13
  y=123:    13    13    13    13    13
  y=122:    11    11    11    11    11
  y=121:    15    15    15    15    15
  y=120:    17    17    17    17    17
  y=119:    23    23    23    23    23
  y=118:    37    37    37    37    37
  total:   657   655   656   655   657
jungle (waystone lower half at y=114); columns: world_A world_B world_C world_D world_E
  y=129:     0     0     0     0     0
  y=128:     0     0     0     0     0
  y=127:     0     0     0     0     0
  y=126:     0     0     0     0     0
  y=125:     0     0     0     0     0
  y=124:     0     0     0     0     0
  y=123:     0     0     0     0     0
  y=122:     0     0     0     0     0
  y=121:     1     1     1     1     1
  y=120:     1     1     1     1     1
  y=119:     1     1     1     1     1
  y=118:     9     9     9     9     9
  y=117:    30    30    30    30    30
  y=116:     7     7     7     7     7
  y=115:     6     5     5     5     6   <- differs: world_B -1, world_C -1, world_D -1
  y=114:    48    47    48    47    48   <- differs: world_B -1, world_D -1
  y=113:   102   102   102   102   102
  y=112:    58    58    58    58    58
  y=111:    28    28    28    28    28
  y=110:    28    28    28    28    28
  y=109:    23    23    23    23    23
  y=108:    20    20    20    20    20
  y=107:    21    21    21    21    21
  y=106:    18    18    18    18    18
  y=105:    18    18    18    18    18
  y=104:    18    18    18    18    18
  y=103:    18    18    18    18    18
  y=102:    19    19    19    19    19
  y=101:    18    18    18    18    18
  y=100:    17    17    17    17    17
  y=99:    16    16    16    16    16
  y=98:    18    18    18    18    18
  y=97:    15    15    15    15    15
  y=96:    17    17    17    17    17
  y=95:    15    15    15    15    15
  y=94:    13    13    13    13    13
  total:   603   601   602   601   603
```

Block-by-block comparison of every position in a 33x33 column (y >= 60) around each tower, A against each case. All tower blocks are identical; the only tower changes are the two waystone spots. The other differences are natural ground features (snow layers, spruce trees, ice, ores, ferns) at y 60 to 90 that also vary between two runs with identical settings (A vs A0, first block), because the modded dev world's surface decoration is not fully repeatable. Full lists are kept short here: only headers and waystone lines.

```
=== world_A vs world_A0
regular: 283140 positions compared (33x33 columns, y>=60), 0 differ: 0 natural-terrain noise, 0 other
desert: 283140 positions compared (33x33 columns, y>=60), 59 differ: 59 natural-terrain noise, 0 other
jungle: 283140 positions compared (33x33 columns, y>=60), 0 differ: 0 natural-terrain noise, 0 other
=== world_A vs world_B
regular: 283140 positions compared (33x33 columns, y>=60), 2 differ: 0 natural-terrain noise, 2 other
   (158, 112, 158): waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false] -> minecraft:air
   (158, 113, 158): waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false] -> minecraft:air
desert: 283140 positions compared (33x33 columns, y>=60), 28 differ: 26 natural-terrain noise, 2 other
   (476, 138, 164): waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false] -> minecraft:air
   (476, 139, 164): waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false] -> minecraft:air
jungle: 283140 positions compared (33x33 columns, y>=60), 349 differ: 190 natural-terrain noise, 159 other
   (797, 114, 163): waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false] -> minecraft:air
   (797, 115, 163): waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false] -> minecraft:air
=== world_A vs world_C
regular: 283140 positions compared (33x33 columns, y>=60), 2 differ: 0 natural-terrain noise, 2 other
   (158, 112, 158): waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false] -> minecraft:lodestone
   (158, 113, 158): waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false] -> minecraft:air
desert: 283140 positions compared (33x33 columns, y>=60), 157 differ: 147 natural-terrain noise, 10 other
   (476, 138, 164): waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false] -> minecraft:lodestone
   (476, 139, 164): waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false] -> minecraft:air
jungle: 283140 positions compared (33x33 columns, y>=60), 384 differ: 214 natural-terrain noise, 170 other
   (797, 114, 163): waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false] -> minecraft:lodestone
   (797, 115, 163): waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false] -> minecraft:air
=== world_A vs world_D
regular: 283140 positions compared (33x33 columns, y>=60), 2 differ: 0 natural-terrain noise, 2 other
   (158, 112, 158): waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false] -> minecraft:air
   (158, 113, 158): waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false] -> minecraft:air
desert: 283140 positions compared (33x33 columns, y>=60), 48 differ: 46 natural-terrain noise, 2 other
   (476, 138, 164): waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false] -> minecraft:air
   (476, 139, 164): waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false] -> minecraft:air
jungle: 283140 positions compared (33x33 columns, y>=60), 28 differ: 26 natural-terrain noise, 2 other
   (797, 114, 163): waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false] -> minecraft:air
   (797, 115, 163): waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false] -> minecraft:air
=== world_A vs world_E
regular: 283140 positions compared (33x33 columns, y>=60), 2 differ: 0 natural-terrain noise, 2 other
   (158, 112, 158): waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false] -> minecraft:oak_door[facing=east,half=lower,hinge=left,open=false,powered=false]
   (158, 113, 158): waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false] -> minecraft:oak_door[facing=east,half=upper,hinge=left,open=false,powered=false]
desert: 283140 positions compared (33x33 columns, y>=60), 265 differ: 256 natural-terrain noise, 9 other
   (476, 138, 164): waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false] -> minecraft:oak_door[facing=south,half=lower,hinge=left,open=false,powered=false]
   (476, 139, 164): waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false] -> minecraft:oak_door[facing=south,half=upper,hinge=left,open=false,powered=false]
jungle: 283140 positions compared (33x33 columns, y>=60), 2 differ: 0 natural-terrain noise, 2 other
   (797, 114, 163): waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false] -> minecraft:oak_door[facing=north,half=lower,hinge=left,open=false,powered=false]
   (797, 115, 163): waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false] -> minecraft:oak_door[facing=north,half=upper,hinge=left,open=false,powered=false]
```

## Other ERROR lines in the logs (not related to this change)

Same in every run, from other mods / offline dev environment:

```
[16Dec2026 21:09:47.113] [main/ERROR] [net.blay09.mods.balm.forge.config.ForgeBalmConfig/]: Invalid config value for exampleCategory.exampleFloat, expected float but got class java.lang.Double
[16Dec2026 21:09:47.113] [Thread-2/ERROR] [net.blay09.mods.balm.forge.config.ForgeBalmConfig/]: Invalid config value for exampleCategory.exampleFloat, expected float but got class java.lang.Double
[16Dec2026 21:09:47.113] [Thread-2/ERROR] [net.blay09.mods.balm.forge.config.ForgeBalmConfig/]: Invalid config value for exampleCategory.exampleFloat, expected float but got class java.lang.Double
[16Dec2026 21:09:54.330] [Yggdrasil Key Fetcher/ERROR] [com.mojang.authlib.yggdrasil.YggdrasilServicesKeyInfo/]: Failed to request yggdrasil public key
```

Also in every run: Forge's version checker NullPointerException ("promos is null") because update hosts (e.g. updates.blamejared.com, gh.tamaized.com) are not reachable from the test machine. No crash in any run; every server stopped cleanly (EXIT 0).
