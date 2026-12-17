# Waystone TOML config, 1.20.1 Forge: release check

## Branch
- Feature branch: `feat/waystone-toml-1.20.1-forge`, commit `794c7393684a8dce5f68a63397ab3a7ed7776b76`
- Base: `origin/1.20.1-forge` at `cfd17252c948dcb2db605c693a0d234ded3ef86f` (merge of #111, Terralith and Biomes O Plenty biome tags)
- Built from: merge of `origin/proto/waystone-swap-toml-1.20.1-forge` (db2b6ef4, which already contains e0d54342) into the base. One commit (a merge commit, parents base + db2b6ef4).
- mod_version: old `1.0.8` (base), new `1.0.9`. The only conflict was the mod_version line in gradle.properties (base 1.0.8 vs prototype value); resolved to 1.0.9.

## Changed files vs origin/1.20.1-forge
```
 gradle.properties                                                           |   2 +-
 optional-datapacks/README.md                                                |  30 ++++++++++
 .../data/totw_modded/worldgen/processor_list/waystone_swap.json             |  24 ++++++++
 optional-datapacks/no-waystones/pack.mcmeta                                 |   6 ++
 src/main/java/net/celsiusqc/totw_modded/TowersOfTheWildModded.java          |  30 +++++++++-
 src/main/java/net/celsiusqc/totw_modded/config/TotwConfig.java              | 104 ++++++++++++++++++++++++++++++++++
 .../java/net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.java    | 109 ++++++++++++++++++++++++++++++++++++
 src/main/resources/data/totw_modded/tags/blocks/tower_waystones.json        |  29 ++++++++++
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
 47 files changed, 376 insertions(+), 41 deletions(-)
```

- Biome tags: `git diff origin/1.20.1-forge -- src/main/resources/data/totw_modded/tags/worldgen/biome` is empty. Terralith/BOP tags from #111 are unchanged.
- Template pools: 38 pool elements switched from `minecraft:empty` to `totw_modded:waystone_swap` (38 files, one element each). Pool elements not switched: 0 (every element in every template_pool file now uses waystone_swap).
- `TotwConfig.java` and `WaystoneConfigProcessor.java` are byte-identical to db2b6ef4.
- `processor_list/waystone_swap.json` = `{"processors": [{"processor_type": "totw_modded:waystone_config"}]}`.
- `optional-datapacks/no-waystones/pack.mcmeta` pack_format 15.
- No word "proto" in any tracked file (`git grep -i proto` finds nothing). It only appears in history (the merged prototype commits).

## Jar
- Built with OpenJDK 17.0.21 (`./gradlew clean build --no-daemon`), BUILD SUCCESSFUL first try.
- Name as produced by Gradle: `totw_modded-forge-1.20.1-1.0.9.jar`
- Size: 294698 bytes
- sha256: `dd53fce74e80e91245d8b89c6e2eea2d8370853d7e7e843e3408f54b93732645`
- Contains: `net/celsiusqc/totw_modded/config/TotwConfig.class`, `net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class`, `data/totw_modded/tags/blocks/tower_waystones.json`, `data/totw_modded/worldgen/processor_list/waystone_swap.json`.
- META-INF/mods.toml `version="1.0.9"`; MANIFEST `Implementation-Version: forge-1.20.1-1.0.9`.
- No Waystones or Balm classes: 0 entries under `net/blay09`, no jar-in-jar (`META-INF/jarjar`). waystones is listed in mods.toml as `mandatory=false`.

## Results branch files
- `totw_modded-forge-1.20.1-1.0.9.jar` (unrenamed)
- `no-waystones-1.20.1.zip` (pack.mcmeta at the zip root, plus data/)
- `SHA256SUMS`
- `sample-totw_modded-common.toml` (generated default file; identical in cases A, E and F)

## How the servers were run
- Seed 12345, online-mode=false, RCON on 127.0.0.1, eula=true. Fresh world per case (unique level-name per case), server restarted between cases. `gamerule randomTickSpeed 0` set before placing so leaves/plants do not change between placing and counting.
- Placement: `forceload add 128 128 831 191`, then `place structure totw_modded:regular 160 100 160`, `totw_modded:desert 480 100 160`, `totw_modded:jungle 800 100 160`.
- Tower spots checked once in a scratch world; they match the prototype 2 test exactly: regular waystone 158 112 158 / 158 113 158, chest 154 112 158; desert sandy_waystone 476 138 164 / 476 139 164, chest 476 138 168; jungle mossy_waystone 797 114 163 / 797 115 163, chest 797 114 167.
- Block counts: `clone <box> <dest in sky> masked` copies only non-air blocks, so its "Successfully cloned N blocks" is the non-air count of the box. Box = waystone x/z +-10, y from waystone-40 to waystone+10.

### WITH Waystones (A-E)
Gradle `runServer --args="--nogui"` (repo dev run config, Forge 47.1.0 userdev). Loads the repo's dev dependencies, including Waystones (curse.maven waystones-245755:4584510) and Balm (balm-531761:4597440); `/datapack list` shows `mod:waystones` and `mod:balm`.

### WITHOUT Waystones (F-H)
Standalone Forge dedicated server: `forge-1.20.1-47.1.0-installer.jar --installServer` from maven.minecraftforge.net (installer sha256 4b25843ee9e42ae020c9081a31f2e7deef1fa2b87db3fdcee2c9248e3692c946), started with `java @user_jvm_args.txt @libraries/net/minecraftforge/forge/1.20.1-47.1.0/unix_args.txt nogui`. `mods/` contains only the built `totw_modded-forge-1.20.1-1.0.9.jar` (the mod has no required dependencies besides forge and minecraft).
Proof Waystones and Balm did not load:
- `/datapack list` = `[vanilla (built-in)], [mod:totw_modded], [mod:forge]` (every loaded mod adds a mod: pack; no mod:waystones, no mod:balm).
- `execute if block ... waystones:waystone` answers `Unknown block type 'waystones:waystone'`.
- latest.log of F, G, H has no line containing balm or blay09; the only "waystones" text is our own config key being created in F.
- Note: during install the installer tried the mirror maven.creeperhost.net, which is blocked here (HTTP 403 from the network proxy); it fell back to other hosts and finished ("The server installed successfully").

## Case results
| Case | Setup | Regular spot (lower / upper) | Desert | Jungle | Chests | Non-air counts regular / desert / jungle (jungle y79-124) | Log |
|---|---|---|---|---|---|---|---|
| A | Waystones, default config (fresh) | waystone / waystone | sandy_waystone / sandy_waystone | mossy_waystone / mossy_waystone | all 3 present | 695 / 1232 / 1318 (934) | clean |
| B | Waystones, waystones=false, air | air / air | air / air | air / air | all 3 present | 693 / 1230 / 1336 (932) | clean |
| C | Waystones, waystones=false, lodestone | lodestone / air | lodestone / air | lodestone / air | all 3 present | 694 / 1231 / 1317 (933) | clean |
| D | Waystones, waystones=false, minecraft:not_a_real_block | air / air | air / air | air / air | all 3 present | 693 / 1230 / 1336 (932) | exactly one WARN (below), no crash |
| E | Waystones, default config + no-waystones datapack | air / air | air / air | air / air | all 3 present | 693 / 1230 / 1317 (932) | clean |
| F | no Waystones, default config (fresh) | air / air | air / air | air / air | all 3 present | 693 / 1230 / 1336 (932) | clean |
| G | no Waystones, waystones=false, lodestone | air / air | air / air | air / air | all 3 present | 693 / 1230 / 1336 (932) | clean |
| H | no Waystones, waystones=false, air | air / air | air / air | air / air | all 3 present | 693 / 1230 / 1336 (932) | clean |

- B vs A: exactly 2 fewer non-air blocks per tower (the two waystone halves). Nothing else changed.
- C vs A: exactly 1 fewer (two waystone halves became lodestone + air).
- D: same as B. WARN: `[Server thread/WARN] [net.celsiusqc.totw_modded.config.TotwConfig/]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.` It appears once (at server start), not once per tower.
- E: datapack auto-enabled (`Found new data pack file/no-waystones, loading it automatically`; `/datapack list` shows `file/no-waystones (world)`). With the config left at default (waystones = true), the waystones are still gone: the datapack takes priority over the config.
- F: without Waystones the waystone blocks do not exist, so both spots are air. Counts are identical to B.
- G: both spots are **air, not lodestone**. Without the Waystones mod the tower templates' waystone blocks cannot be loaded, so there is no waystone block for the processor to replace; replacementBlock has no effect without Waystones. Expected behaviour, not a crash or error.
- H: spots air, no crash.
- Jungle full-box count note: the jungle box (y 74-124) includes jungle floor that differs between two fresh worlds with the same seed and same config (two default-config worlds gave 1318 and 1338). The difference is only in ground layers y 74-78 inside the tower footprint (cells next to the chunk borders x=800 / z=160; snow layers and similar ground cover), which the tower template does not place. The above-ground jungle count (y 79-124), which covers the whole tower top, is exact: A 934, B/D/E/F/G/H 932, C 933. Regular and desert full-box counts are exact in every case.

## Log check
For every case: no ERROR or WARN mentioning totw_modded, waystone_config, processor, tower_waystones or replacementBlock, except:
- A, E, F (fresh config generated): Forge's `Configuration file .../totw_modded-common.toml is not correct. Correcting` and `Incorrect key waystones was corrected from null to its default, true.` / `Incorrect key replacementBlock was corrected from null to its default, minecraft:air.` (Forge's normal lines when writing a new config file).
- D: the one expected warning above.

Other ERROR lines (not from this mod):
- `[net.blay09.mods.balm.forge.config.ForgeBalmConfig/]: Invalid config value for exampleCategory.exampleFloat, expected float but got class java.lang.Double` (A-E): from Balm's own example config, dev dependency.
- `[com.mojang.authlib.yggdrasil.YggdrasilServicesKeyInfo/]: Failed to request yggdrasil public key` (A-H): offline environment, Mojang auth host not reachable.
- Update checks from other dev-only mods (gh.tamaized.com, blamejared.com) were blocked by the network; they only log, not error.

## Not committed
Nothing from the server runs (run/, worlds, configs, logs) was committed to the feature branch.

## Appendix: raw command output per case

Commands sent over RCON, in order, for every case (case worlds are fresh; F-H use port 25576):

```
gamerule randomTickSpeed 0
forceload add 128 128 831 191
place structure totw_modded:regular 160 100 160
place structure totw_modded:desert 480 100 160
place structure totw_modded:jungle 800 100 160
execute if block 158 112 158 waystones:waystone[half=lower]
execute if block 158 113 158 waystones:waystone[half=upper]
execute if block 154 112 158 minecraft:chest
execute if block 476 138 164 waystones:sandy_waystone[half=lower]
execute if block 476 139 164 waystones:sandy_waystone[half=upper]
execute if block 476 138 168 minecraft:chest
execute if block 797 114 163 waystones:mossy_waystone[half=lower]
execute if block 797 115 163 waystones:mossy_waystone[half=upper]
execute if block 797 114 167 minecraft:chest
execute if block 158 112 158 minecraft:air
execute if block 158 112 158 minecraft:lodestone
execute if block 158 112 158 waystones:waystone
execute if block 158 113 158 minecraft:air
execute if block 158 113 158 minecraft:lodestone
execute if block 158 113 158 waystones:waystone
execute if block 476 138 164 minecraft:air
execute if block 476 138 164 minecraft:lodestone
execute if block 476 138 164 waystones:sandy_waystone
execute if block 476 139 164 minecraft:air
execute if block 476 139 164 minecraft:lodestone
execute if block 476 139 164 waystones:sandy_waystone
execute if block 797 114 163 minecraft:air
execute if block 797 114 163 minecraft:lodestone
execute if block 797 114 163 waystones:mossy_waystone
execute if block 797 115 163 minecraft:air
execute if block 797 115 163 minecraft:lodestone
execute if block 797 115 163 waystones:mossy_waystone
clone 148 72 148 168 122 168 148 260 148 masked
clone 466 98 154 486 148 174 466 260 154 masked
clone 787 74 153 807 124 173 787 260 153 masked
clone 787 79 153 807 124 173 787 260 153 masked
```

### Case A

```
place structure totw_modded:regular 160 100 160 => Generated structure "totw_modded:regular" at 160, 100, 160
place structure totw_modded:desert 480 100 160 => Generated structure "totw_modded:desert" at 480, 100, 160
place structure totw_modded:jungle 800 100 160 => Generated structure "totw_modded:jungle" at 800, 100, 160
execute if block 158 112 158 waystones:waystone[half=lower] => Test passed
execute if block 158 113 158 waystones:waystone[half=upper] => Test passed
execute if block 154 112 158 minecraft:chest => Test passed
execute if block 476 138 164 waystones:sandy_waystone[half=lower] => Test passed
execute if block 476 139 164 waystones:sandy_waystone[half=upper] => Test passed
execute if block 476 138 168 minecraft:chest => Test passed
execute if block 797 114 163 waystones:mossy_waystone[half=lower] => Test passed
execute if block 797 115 163 waystones:mossy_waystone[half=upper] => Test passed
execute if block 797 114 167 minecraft:chest => Test passed
execute if block 158 112 158 minecraft:air => Test failed
execute if block 158 112 158 minecraft:lodestone => Test failed
execute if block 158 112 158 waystones:waystone => Test passed
execute if block 158 113 158 minecraft:air => Test failed
execute if block 158 113 158 minecraft:lodestone => Test failed
execute if block 158 113 158 waystones:waystone => Test passed
execute if block 476 138 164 minecraft:air => Test failed
execute if block 476 138 164 minecraft:lodestone => Test failed
execute if block 476 138 164 waystones:sandy_waystone => Test passed
execute if block 476 139 164 minecraft:air => Test failed
execute if block 476 139 164 minecraft:lodestone => Test failed
execute if block 476 139 164 waystones:sandy_waystone => Test passed
execute if block 797 114 163 minecraft:air => Test failed
execute if block 797 114 163 minecraft:lodestone => Test failed
execute if block 797 114 163 waystones:mossy_waystone => Test passed
execute if block 797 115 163 minecraft:air => Test failed
execute if block 797 115 163 minecraft:lodestone => Test failed
execute if block 797 115 163 waystones:mossy_waystone => Test passed
clone 148 72 148 168 122 168 148 260 148 masked => Successfully cloned 695 block(s)
clone 466 98 154 486 148 174 466 260 154 masked => Successfully cloned 1232 block(s)
clone 787 74 153 807 124 173 787 260 153 masked => Successfully cloned 1318 block(s)
There are 28 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:crashutilities], [mod:botarium], [mod:aether], [mod:jei], [mod:suggestionproviderfix], [mod:resourcefulconfig], [mod:hangglider], [mod:flywheel], [mod:curios], [mod:create], [mod:waystones], [mod:citadel], [mod:rats], [mod:mixinextras], [mod:resourcefullib], [mod:worldedit], [mod:cumulus_menus], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:crafttweaker], [mod:paraglider], [mod:forge], [mod:twilightforest], [mod:ad_astra], [builtin/aether_accessories (built-in)]
```

Log check (latest.log):

```
-- relevant WARN/ERROR (totw_modded|waystone_config|processor|tower_waystones|replacementBlock):
[17Dec2026 09:03:41.353] [main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Configuration file <repo>/run/config/totw_modded-common.toml is not correct. Correcting
-- 'corrected from null' lines: 252
-- all ERROR lines (deduped by logger+start):
      2 [Thread-2/ERROR] [net.blay09.mods.balm.forge.config.ForgeBalmConfig/]: Invalid config value for exampleCategory.exampleFloat, expected float but got class java.lang.Double
      1 [main/ERROR] [net.blay09.mods.balm.forge.config.ForgeBalmConfig/]: Invalid config value for exampleCategory.exampleFloat, expected float but got class java.lang.Double
      1 [Yggdrasil Key Fetcher/ERROR] [com.mojang.authlib.yggdrasil.YggdrasilServicesKeyInfo/]: Failed to request yggdrasil public key
```

### Case B

```
place structure totw_modded:regular 160 100 160 => Generated structure "totw_modded:regular" at 160, 100, 160
place structure totw_modded:desert 480 100 160 => Generated structure "totw_modded:desert" at 480, 100, 160
place structure totw_modded:jungle 800 100 160 => Generated structure "totw_modded:jungle" at 800, 100, 160
execute if block 158 112 158 waystones:waystone[half=lower] => Test failed
execute if block 158 113 158 waystones:waystone[half=upper] => Test failed
execute if block 154 112 158 minecraft:chest => Test passed
execute if block 476 138 164 waystones:sandy_waystone[half=lower] => Test failed
execute if block 476 139 164 waystones:sandy_waystone[half=upper] => Test failed
execute if block 476 138 168 minecraft:chest => Test passed
execute if block 797 114 163 waystones:mossy_waystone[half=lower] => Test failed
execute if block 797 115 163 waystones:mossy_waystone[half=upper] => Test failed
execute if block 797 114 167 minecraft:chest => Test passed
execute if block 158 112 158 minecraft:air => Test passed
execute if block 158 112 158 minecraft:lodestone => Test failed
execute if block 158 112 158 waystones:waystone => Test failed
execute if block 158 113 158 minecraft:air => Test passed
execute if block 158 113 158 minecraft:lodestone => Test failed
execute if block 158 113 158 waystones:waystone => Test failed
execute if block 476 138 164 minecraft:air => Test passed
execute if block 476 138 164 minecraft:lodestone => Test failed
execute if block 476 138 164 waystones:sandy_waystone => Test failed
execute if block 476 139 164 minecraft:air => Test passed
execute if block 476 139 164 minecraft:lodestone => Test failed
execute if block 476 139 164 waystones:sandy_waystone => Test failed
execute if block 797 114 163 minecraft:air => Test passed
execute if block 797 114 163 minecraft:lodestone => Test failed
execute if block 797 114 163 waystones:mossy_waystone => Test failed
execute if block 797 115 163 minecraft:air => Test passed
execute if block 797 115 163 minecraft:lodestone => Test failed
execute if block 797 115 163 waystones:mossy_waystone => Test failed
clone 148 72 148 168 122 168 148 260 148 masked => Successfully cloned 693 block(s)
clone 466 98 154 486 148 174 466 260 154 masked => Successfully cloned 1230 block(s)
clone 787 74 153 807 124 173 787 260 153 masked => Successfully cloned 1336 block(s)
There are 28 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:crashutilities], [mod:botarium], [mod:aether], [mod:jei], [mod:suggestionproviderfix], [mod:resourcefulconfig], [mod:hangglider], [mod:flywheel], [mod:curios], [mod:create], [mod:waystones], [mod:citadel], [mod:rats], [mod:mixinextras], [mod:resourcefullib], [mod:worldedit], [mod:cumulus_menus], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:crafttweaker], [mod:paraglider], [mod:forge], [mod:twilightforest], [mod:ad_astra], [builtin/aether_accessories (built-in)]
```

Log check (latest.log):

```
-- relevant WARN/ERROR (totw_modded|waystone_config|processor|tower_waystones|replacementBlock):
   none
-- 'corrected from null' lines: 250
-- all ERROR lines (deduped by logger+start):
      5 [Thread-2/ERROR] [net.blay09.mods.balm.forge.config.ForgeBalmConfig/]: Invalid config value for exampleCategory.exampleFloat, expected float but got class java.lang.Double
      1 [main/ERROR] [net.blay09.mods.balm.forge.config.ForgeBalmConfig/]: Invalid config value for exampleCategory.exampleFloat, expected float but got class java.lang.Double
      1 [Yggdrasil Key Fetcher/ERROR] [com.mojang.authlib.yggdrasil.YggdrasilServicesKeyInfo/]: Failed to request yggdrasil public key
```

### Case C

```
place structure totw_modded:regular 160 100 160 => Generated structure "totw_modded:regular" at 160, 100, 160
place structure totw_modded:desert 480 100 160 => Generated structure "totw_modded:desert" at 480, 100, 160
place structure totw_modded:jungle 800 100 160 => Generated structure "totw_modded:jungle" at 800, 100, 160
execute if block 158 112 158 waystones:waystone[half=lower] => Test failed
execute if block 158 113 158 waystones:waystone[half=upper] => Test failed
execute if block 154 112 158 minecraft:chest => Test passed
execute if block 476 138 164 waystones:sandy_waystone[half=lower] => Test failed
execute if block 476 139 164 waystones:sandy_waystone[half=upper] => Test failed
execute if block 476 138 168 minecraft:chest => Test passed
execute if block 797 114 163 waystones:mossy_waystone[half=lower] => Test failed
execute if block 797 115 163 waystones:mossy_waystone[half=upper] => Test failed
execute if block 797 114 167 minecraft:chest => Test passed
execute if block 158 112 158 minecraft:air => Test failed
execute if block 158 112 158 minecraft:lodestone => Test passed
execute if block 158 112 158 waystones:waystone => Test failed
execute if block 158 113 158 minecraft:air => Test passed
execute if block 158 113 158 minecraft:lodestone => Test failed
execute if block 158 113 158 waystones:waystone => Test failed
execute if block 476 138 164 minecraft:air => Test failed
execute if block 476 138 164 minecraft:lodestone => Test passed
execute if block 476 138 164 waystones:sandy_waystone => Test failed
execute if block 476 139 164 minecraft:air => Test passed
execute if block 476 139 164 minecraft:lodestone => Test failed
execute if block 476 139 164 waystones:sandy_waystone => Test failed
execute if block 797 114 163 minecraft:air => Test failed
execute if block 797 114 163 minecraft:lodestone => Test passed
execute if block 797 114 163 waystones:mossy_waystone => Test failed
execute if block 797 115 163 minecraft:air => Test passed
execute if block 797 115 163 minecraft:lodestone => Test failed
execute if block 797 115 163 waystones:mossy_waystone => Test failed
clone 148 72 148 168 122 168 148 260 148 masked => Successfully cloned 694 block(s)
clone 466 98 154 486 148 174 466 260 154 masked => Successfully cloned 1231 block(s)
clone 787 74 153 807 124 173 787 260 153 masked => Successfully cloned 1317 block(s)
There are 28 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:crashutilities], [mod:botarium], [mod:aether], [mod:jei], [mod:suggestionproviderfix], [mod:resourcefulconfig], [mod:hangglider], [mod:flywheel], [mod:curios], [mod:create], [mod:waystones], [mod:citadel], [mod:rats], [mod:mixinextras], [mod:resourcefullib], [mod:worldedit], [mod:cumulus_menus], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:crafttweaker], [mod:paraglider], [mod:forge], [mod:twilightforest], [mod:ad_astra], [builtin/aether_accessories (built-in)]
```

Log check (latest.log):

```
-- relevant WARN/ERROR (totw_modded|waystone_config|processor|tower_waystones|replacementBlock):
   none
-- 'corrected from null' lines: 250
-- all ERROR lines (deduped by logger+start):
      5 [Thread-2/ERROR] [net.blay09.mods.balm.forge.config.ForgeBalmConfig/]: Invalid config value for exampleCategory.exampleFloat, expected float but got class java.lang.Double
      1 [main/ERROR] [net.blay09.mods.balm.forge.config.ForgeBalmConfig/]: Invalid config value for exampleCategory.exampleFloat, expected float but got class java.lang.Double
      1 [Yggdrasil Key Fetcher/ERROR] [com.mojang.authlib.yggdrasil.YggdrasilServicesKeyInfo/]: Failed to request yggdrasil public key
```

### Case D

```
place structure totw_modded:regular 160 100 160 => Generated structure "totw_modded:regular" at 160, 100, 160
place structure totw_modded:desert 480 100 160 => Generated structure "totw_modded:desert" at 480, 100, 160
place structure totw_modded:jungle 800 100 160 => Generated structure "totw_modded:jungle" at 800, 100, 160
execute if block 158 112 158 waystones:waystone[half=lower] => Test failed
execute if block 158 113 158 waystones:waystone[half=upper] => Test failed
execute if block 154 112 158 minecraft:chest => Test passed
execute if block 476 138 164 waystones:sandy_waystone[half=lower] => Test failed
execute if block 476 139 164 waystones:sandy_waystone[half=upper] => Test failed
execute if block 476 138 168 minecraft:chest => Test passed
execute if block 797 114 163 waystones:mossy_waystone[half=lower] => Test failed
execute if block 797 115 163 waystones:mossy_waystone[half=upper] => Test failed
execute if block 797 114 167 minecraft:chest => Test passed
execute if block 158 112 158 minecraft:air => Test passed
execute if block 158 112 158 minecraft:lodestone => Test failed
execute if block 158 112 158 waystones:waystone => Test failed
execute if block 158 113 158 minecraft:air => Test passed
execute if block 158 113 158 minecraft:lodestone => Test failed
execute if block 158 113 158 waystones:waystone => Test failed
execute if block 476 138 164 minecraft:air => Test passed
execute if block 476 138 164 minecraft:lodestone => Test failed
execute if block 476 138 164 waystones:sandy_waystone => Test failed
execute if block 476 139 164 minecraft:air => Test passed
execute if block 476 139 164 minecraft:lodestone => Test failed
execute if block 476 139 164 waystones:sandy_waystone => Test failed
execute if block 797 114 163 minecraft:air => Test passed
execute if block 797 114 163 minecraft:lodestone => Test failed
execute if block 797 114 163 waystones:mossy_waystone => Test failed
execute if block 797 115 163 minecraft:air => Test passed
execute if block 797 115 163 minecraft:lodestone => Test failed
execute if block 797 115 163 waystones:mossy_waystone => Test failed
clone 148 72 148 168 122 168 148 260 148 masked => Successfully cloned 693 block(s)
clone 466 98 154 486 148 174 466 260 154 masked => Successfully cloned 1230 block(s)
clone 787 74 153 807 124 173 787 260 153 masked => Successfully cloned 1336 block(s)
clone 787 79 153 807 124 173 787 260 153 masked => Successfully cloned 932 block(s)
There are 28 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:crashutilities], [mod:botarium], [mod:aether], [mod:jei], [mod:suggestionproviderfix], [mod:resourcefulconfig], [mod:hangglider], [mod:flywheel], [mod:curios], [mod:create], [mod:waystones], [mod:citadel], [mod:rats], [mod:mixinextras], [mod:resourcefullib], [mod:worldedit], [mod:cumulus_menus], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:crafttweaker], [mod:paraglider], [mod:forge], [mod:twilightforest], [mod:ad_astra], [builtin/aether_accessories (built-in)]
```

Log check (latest.log):

```
-- relevant WARN/ERROR (totw_modded|waystone_config|processor|tower_waystones|replacementBlock):
[17Dec2026 09:08:56.121] [Server thread/WARN] [net.celsiusqc.totw_modded.config.TotwConfig/]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
-- 'corrected from null' lines: 250
-- all ERROR lines (deduped by logger+start):
      1 [main/ERROR] [net.blay09.mods.balm.forge.config.ForgeBalmConfig/]: Invalid config value for exampleCategory.exampleFloat, expected float but got class java.lang.Double
      1 [Yggdrasil Key Fetcher/ERROR] [com.mojang.authlib.yggdrasil.YggdrasilServicesKeyInfo/]: Failed to request yggdrasil public key
      1 [Thread-2/ERROR] [net.blay09.mods.balm.forge.config.ForgeBalmConfig/]: Invalid config value for exampleCategory.exampleFloat, expected float but got class java.lang.Double
```

### Case E

```
place structure totw_modded:regular 160 100 160 => Generated structure "totw_modded:regular" at 160, 100, 160
place structure totw_modded:desert 480 100 160 => Generated structure "totw_modded:desert" at 480, 100, 160
place structure totw_modded:jungle 800 100 160 => Generated structure "totw_modded:jungle" at 800, 100, 160
execute if block 158 112 158 waystones:waystone[half=lower] => Test failed
execute if block 158 113 158 waystones:waystone[half=upper] => Test failed
execute if block 154 112 158 minecraft:chest => Test passed
execute if block 476 138 164 waystones:sandy_waystone[half=lower] => Test failed
execute if block 476 139 164 waystones:sandy_waystone[half=upper] => Test failed
execute if block 476 138 168 minecraft:chest => Test passed
execute if block 797 114 163 waystones:mossy_waystone[half=lower] => Test failed
execute if block 797 115 163 waystones:mossy_waystone[half=upper] => Test failed
execute if block 797 114 167 minecraft:chest => Test passed
execute if block 158 112 158 minecraft:air => Test passed
execute if block 158 112 158 minecraft:lodestone => Test failed
execute if block 158 112 158 waystones:waystone => Test failed
execute if block 158 113 158 minecraft:air => Test passed
execute if block 158 113 158 minecraft:lodestone => Test failed
execute if block 158 113 158 waystones:waystone => Test failed
execute if block 476 138 164 minecraft:air => Test passed
execute if block 476 138 164 minecraft:lodestone => Test failed
execute if block 476 138 164 waystones:sandy_waystone => Test failed
execute if block 476 139 164 minecraft:air => Test passed
execute if block 476 139 164 minecraft:lodestone => Test failed
execute if block 476 139 164 waystones:sandy_waystone => Test failed
execute if block 797 114 163 minecraft:air => Test passed
execute if block 797 114 163 minecraft:lodestone => Test failed
execute if block 797 114 163 waystones:mossy_waystone => Test failed
execute if block 797 115 163 minecraft:air => Test passed
execute if block 797 115 163 minecraft:lodestone => Test failed
execute if block 797 115 163 waystones:mossy_waystone => Test failed
clone 148 72 148 168 122 168 148 260 148 masked => Successfully cloned 693 block(s)
clone 466 98 154 486 148 174 466 260 154 masked => Successfully cloned 1230 block(s)
clone 787 74 153 807 124 173 787 260 153 masked => Successfully cloned 1317 block(s)
clone 787 79 153 807 124 173 787 260 153 masked => Successfully cloned 932 block(s)
There are 29 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:crashutilities], [mod:botarium], [mod:aether], [mod:jei], [mod:suggestionproviderfix], [mod:resourcefulconfig], [mod:hangglider], [mod:flywheel], [mod:curios], [mod:create], [mod:waystones], [mod:citadel], [mod:rats], [mod:mixinextras], [mod:resourcefullib], [mod:worldedit], [mod:cumulus_menus], [mod:balm], [mod:puzzleslib], [mod:nitrogen_internals], [mod:crafttweaker], [mod:paraglider], [mod:forge], [mod:twilightforest], [mod:ad_astra], [builtin/aether_accessories (built-in)], [file/no-waystones (world)]
```

Log check (latest.log):

```
-- relevant WARN/ERROR (totw_modded|waystone_config|processor|tower_waystones|replacementBlock):
[17Dec2026 09:10:21.929] [main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Configuration file <repo>/run/config/totw_modded-common.toml is not correct. Correcting
-- 'corrected from null' lines: 252
-- all ERROR lines (deduped by logger+start):
      1 [main/ERROR] [net.blay09.mods.balm.forge.config.ForgeBalmConfig/]: Invalid config value for exampleCategory.exampleFloat, expected float but got class java.lang.Double
      1 [Yggdrasil Key Fetcher/ERROR] [com.mojang.authlib.yggdrasil.YggdrasilServicesKeyInfo/]: Failed to request yggdrasil public key
      1 [Thread-2/ERROR] [net.blay09.mods.balm.forge.config.ForgeBalmConfig/]: Invalid config value for exampleCategory.exampleFloat, expected float but got class java.lang.Double
```

### Case F

```
place structure totw_modded:regular 160 100 160 => Generated structure "totw_modded:regular" at 160, 100, 160
place structure totw_modded:desert 480 100 160 => Generated structure "totw_modded:desert" at 480, 100, 160
place structure totw_modded:jungle 800 100 160 => Generated structure "totw_modded:jungle" at 800, 100, 160
execute if block 158 112 158 waystones:waystone[half=lower] => Unknown block type 'waystones:waystone'
execute if block 158 113 158 waystones:waystone[half=upper] => Unknown block type 'waystones:waystone'
execute if block 154 112 158 minecraft:chest => Test passed
execute if block 476 138 164 waystones:sandy_waystone[half=lower] => Unknown block type 'waystones:sandy_waystone'
execute if block 476 139 164 waystones:sandy_waystone[half=upper] => Unknown block type 'waystones:sandy_waystone'
execute if block 476 138 168 minecraft:chest => Test passed
execute if block 797 114 163 waystones:mossy_waystone[half=lower] => Unknown block type 'waystones:mossy_waystone'
execute if block 797 115 163 waystones:mossy_waystone[half=upper] => Unknown block type 'waystones:mossy_waystone'
execute if block 797 114 167 minecraft:chest => Test passed
execute if block 158 112 158 minecraft:air => Test passed
execute if block 158 112 158 minecraft:lodestone => Test failed
execute if block 158 112 158 waystones:waystone => Unknown block type 'waystones:waystone'
execute if block 158 113 158 minecraft:air => Test passed
execute if block 158 113 158 minecraft:lodestone => Test failed
execute if block 158 113 158 waystones:waystone => Unknown block type 'waystones:waystone'
execute if block 476 138 164 minecraft:air => Test passed
execute if block 476 138 164 minecraft:lodestone => Test failed
execute if block 476 138 164 waystones:sandy_waystone => Unknown block type 'waystones:sandy_waystone'
execute if block 476 139 164 minecraft:air => Test passed
execute if block 476 139 164 minecraft:lodestone => Test failed
execute if block 476 139 164 waystones:sandy_waystone => Unknown block type 'waystones:sandy_waystone'
execute if block 797 114 163 minecraft:air => Test passed
execute if block 797 114 163 minecraft:lodestone => Test failed
execute if block 797 114 163 waystones:mossy_waystone => Unknown block type 'waystones:mossy_waystone'
execute if block 797 115 163 minecraft:air => Test passed
execute if block 797 115 163 minecraft:lodestone => Test failed
execute if block 797 115 163 waystones:mossy_waystone => Unknown block type 'waystones:mossy_waystone'
clone 148 72 148 168 122 168 148 260 148 masked => Successfully cloned 693 block(s)
clone 466 98 154 486 148 174 466 260 154 masked => Successfully cloned 1230 block(s)
clone 787 74 153 807 124 173 787 260 153 masked => Successfully cloned 1336 block(s)
clone 787 79 153 807 124 173 787 260 153 masked => Successfully cloned 932 block(s)
There are 3 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:forge]
```

Log check (latest.log):

```
-- relevant WARN/ERROR (totw_modded|waystone_config|processor|tower_waystones|replacementBlock):
[17Dec2026 09:15:56.311] [main/WARN] [net.minecraftforge.common.ForgeConfigSpec/CORE]: Configuration file <forge-server>/config/totw_modded-common.toml is not correct. Correcting
-- 'corrected from null' lines: 9
-- all ERROR lines (deduped by logger+start):
      1 [Yggdrasil Key Fetcher/ERROR] [com.mojang.authlib.yggdrasil.YggdrasilServicesKeyInfo/]: Failed to request yggdrasil public key
```

### Case G

```
place structure totw_modded:regular 160 100 160 => Generated structure "totw_modded:regular" at 160, 100, 160
place structure totw_modded:desert 480 100 160 => Generated structure "totw_modded:desert" at 480, 100, 160
place structure totw_modded:jungle 800 100 160 => Generated structure "totw_modded:jungle" at 800, 100, 160
execute if block 158 112 158 waystones:waystone[half=lower] => Unknown block type 'waystones:waystone'
execute if block 158 113 158 waystones:waystone[half=upper] => Unknown block type 'waystones:waystone'
execute if block 154 112 158 minecraft:chest => Test passed
execute if block 476 138 164 waystones:sandy_waystone[half=lower] => Unknown block type 'waystones:sandy_waystone'
execute if block 476 139 164 waystones:sandy_waystone[half=upper] => Unknown block type 'waystones:sandy_waystone'
execute if block 476 138 168 minecraft:chest => Test passed
execute if block 797 114 163 waystones:mossy_waystone[half=lower] => Unknown block type 'waystones:mossy_waystone'
execute if block 797 115 163 waystones:mossy_waystone[half=upper] => Unknown block type 'waystones:mossy_waystone'
execute if block 797 114 167 minecraft:chest => Test passed
execute if block 158 112 158 minecraft:air => Test passed
execute if block 158 112 158 minecraft:lodestone => Test failed
execute if block 158 112 158 waystones:waystone => Unknown block type 'waystones:waystone'
execute if block 158 113 158 minecraft:air => Test passed
execute if block 158 113 158 minecraft:lodestone => Test failed
execute if block 158 113 158 waystones:waystone => Unknown block type 'waystones:waystone'
execute if block 476 138 164 minecraft:air => Test passed
execute if block 476 138 164 minecraft:lodestone => Test failed
execute if block 476 138 164 waystones:sandy_waystone => Unknown block type 'waystones:sandy_waystone'
execute if block 476 139 164 minecraft:air => Test passed
execute if block 476 139 164 minecraft:lodestone => Test failed
execute if block 476 139 164 waystones:sandy_waystone => Unknown block type 'waystones:sandy_waystone'
execute if block 797 114 163 minecraft:air => Test passed
execute if block 797 114 163 minecraft:lodestone => Test failed
execute if block 797 114 163 waystones:mossy_waystone => Unknown block type 'waystones:mossy_waystone'
execute if block 797 115 163 minecraft:air => Test passed
execute if block 797 115 163 minecraft:lodestone => Test failed
execute if block 797 115 163 waystones:mossy_waystone => Unknown block type 'waystones:mossy_waystone'
clone 148 72 148 168 122 168 148 260 148 masked => Successfully cloned 693 block(s)
clone 466 98 154 486 148 174 466 260 154 masked => Successfully cloned 1230 block(s)
clone 787 74 153 807 124 173 787 260 153 masked => Successfully cloned 1336 block(s)
clone 787 79 153 807 124 173 787 260 153 masked => Successfully cloned 932 block(s)
There are 3 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:forge]
```

Log check (latest.log):

```
-- relevant WARN/ERROR (totw_modded|waystone_config|processor|tower_waystones|replacementBlock):
   none
-- 'corrected from null' lines: 7
-- all ERROR lines (deduped by logger+start):
      1 [Yggdrasil Key Fetcher/ERROR] [com.mojang.authlib.yggdrasil.YggdrasilServicesKeyInfo/]: Failed to request yggdrasil public key
```

### Case H

```
place structure totw_modded:regular 160 100 160 => Generated structure "totw_modded:regular" at 160, 100, 160
place structure totw_modded:desert 480 100 160 => Generated structure "totw_modded:desert" at 480, 100, 160
place structure totw_modded:jungle 800 100 160 => Generated structure "totw_modded:jungle" at 800, 100, 160
execute if block 158 112 158 waystones:waystone[half=lower] => Unknown block type 'waystones:waystone'
execute if block 158 113 158 waystones:waystone[half=upper] => Unknown block type 'waystones:waystone'
execute if block 154 112 158 minecraft:chest => Test passed
execute if block 476 138 164 waystones:sandy_waystone[half=lower] => Unknown block type 'waystones:sandy_waystone'
execute if block 476 139 164 waystones:sandy_waystone[half=upper] => Unknown block type 'waystones:sandy_waystone'
execute if block 476 138 168 minecraft:chest => Test passed
execute if block 797 114 163 waystones:mossy_waystone[half=lower] => Unknown block type 'waystones:mossy_waystone'
execute if block 797 115 163 waystones:mossy_waystone[half=upper] => Unknown block type 'waystones:mossy_waystone'
execute if block 797 114 167 minecraft:chest => Test passed
execute if block 158 112 158 minecraft:air => Test passed
execute if block 158 112 158 minecraft:lodestone => Test failed
execute if block 158 112 158 waystones:waystone => Unknown block type 'waystones:waystone'
execute if block 158 113 158 minecraft:air => Test passed
execute if block 158 113 158 minecraft:lodestone => Test failed
execute if block 158 113 158 waystones:waystone => Unknown block type 'waystones:waystone'
execute if block 476 138 164 minecraft:air => Test passed
execute if block 476 138 164 minecraft:lodestone => Test failed
execute if block 476 138 164 waystones:sandy_waystone => Unknown block type 'waystones:sandy_waystone'
execute if block 476 139 164 minecraft:air => Test passed
execute if block 476 139 164 minecraft:lodestone => Test failed
execute if block 476 139 164 waystones:sandy_waystone => Unknown block type 'waystones:sandy_waystone'
execute if block 797 114 163 minecraft:air => Test passed
execute if block 797 114 163 minecraft:lodestone => Test failed
execute if block 797 114 163 waystones:mossy_waystone => Unknown block type 'waystones:mossy_waystone'
execute if block 797 115 163 minecraft:air => Test passed
execute if block 797 115 163 minecraft:lodestone => Test failed
execute if block 797 115 163 waystones:mossy_waystone => Unknown block type 'waystones:mossy_waystone'
clone 148 72 148 168 122 168 148 260 148 masked => Successfully cloned 693 block(s)
clone 466 98 154 486 148 174 466 260 154 masked => Successfully cloned 1230 block(s)
clone 787 74 153 807 124 173 787 260 153 masked => Successfully cloned 1336 block(s)
clone 787 79 153 807 124 173 787 260 153 masked => Successfully cloned 932 block(s)
There are 3 data pack(s) enabled: [vanilla (built-in)], [mod:totw_modded], [mod:forge]
```

Log check (latest.log):

```
-- relevant WARN/ERROR (totw_modded|waystone_config|processor|tower_waystones|replacementBlock):
   none
-- 'corrected from null' lines: 7
-- all ERROR lines (deduped by logger+start):
      1 [Yggdrasil Key Fetcher/ERROR] [com.mojang.authlib.yggdrasil.YggdrasilServicesKeyInfo/]: Failed to request yggdrasil public key
```

### Jungle above-ground recount (y 79-124), worlds A, B, C reopened without placing again

```
A: Successfully cloned 934 block(s)
B: Successfully cloned 932 block(s)
C: Successfully cloned 933 block(s)
```
