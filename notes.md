# Waystone TOML config: 1.20.1-fabric verification

## Summary

| Case | Config | Lower spot | Upper spot | Chest | Result |
|---|---|---|---|---|---|
| A | no file (created, identical to reference) | waystone | waystone | yes | PASS |
| B | waystones=false, minecraft:air | air | air | yes | PASS (only the 2 waystone blocks changed in the tower; see world-gen note) |
| C | waystones=false, minecraft:lodestone | lodestone | air | yes | PASS |
| D | waystones=false, minecraft:not_a_real_block | air | air | yes | PASS (1 warning, no crash) |
| E | Forge file, lodestone + `# test` comment | lodestone | air | yes | PASS (same as C) |
| F | defaults + no-waystones datapack | air | air | yes | PASS (datapack wins) |
| G | waystones=false, minecraft:oak_door | oak_door lower, facing copied | oak_door upper | yes | PASS |

All cases on the regular, desert and jungle towers. Real Waystones mod used (no stand-in).

## Build
- Feature branch: `feat/waystone-toml-1.20.1-fabric`
- Commit: `64ca5871f792ace5724a3dd64932e42c39bfca7a`
- Base: `origin/1.20.1-fabric` at `d93914fa863706e0d4d9e7a2595b8455c784346c` (head had not moved)
- mod_version: 1.0.7 -> 1.0.8
- Toolchain: OpenJDK 21 compiling with `--release 17` (build.gradle `options.release = 17`; class files are Java 17, major version 61), Gradle 8.6, fabric-loom 1.5-SNAPSHOT, Minecraft 1.20.1, yarn 1.20.1+build.10, Fabric Loader 0.15.7, Fabric API 0.92.0+1.20.1 (build). No Java 17 JDK is installed here; the release flag gives Java 17 bytecode and API checks.
- `./gradlew clean build --no-daemon`: BUILD SUCCESSFUL. Rebuilt again after committing: same sha256 as the tested jar.
- Jar (exactly as Gradle produced it, not renamed): `totw_modded-fabric-1.20.1-1.0.8.jar`
- Size: 294702 bytes
- sha256: `f60b72b3b0380c54c48681bbaeaab55625c5f1d34255a939429eefe7a372a3d3`

```
$ unzip -l totw_modded-fabric-1.20.1-1.0.8.jar | grep -E "config/|worldgen/Waystone|processor_list|tower_waystones|META-INF/jars"
      636  1980-01-01 00:00   data/totw_modded/tags/blocks/tower_waystones.json
        0  1980-01-01 00:00   data/totw_modded/worldgen/processor_list/
      110  1980-01-01 00:00   data/totw_modded/worldgen/processor_list/waystone_swap.json
        0  1980-01-01 00:00   net/celsiusqc/totw_modded/config/
     7941  1980-01-01 00:00   net/celsiusqc/totw_modded/config/TotwConfig.class
     6720  1980-01-01 00:00   net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class
$ unzip -l ... | grep -c "worldgen/template_pool/.*json"
38
$ unzip -l ... | grep -ciE "toml|nightconfig|electronwill|cloth|fuzs|jackson"
0
$ unzip -l ... | grep -c META-INF/jars/
0
$ unzip -p totw_modded-fabric-1.20.1-1.0.8.jar fabric.mod.json | grep -E '"version"|"license"'
	"version": "fabric-1.20.1-1.0.8",
	"license": "All Rights Reserved",
```
No new dependency: build.gradle (including its dev-only curse.maven entries) and fabric.mod.json "depends" unchanged. The compiled classes were checked for references to the dev-only mods (fuzs, electronwill/NightConfig, blay09/Waystones/Balm, mezz/JEI, shedaniel/Cloth): none. The reader only uses the JDK, Fabric Loader (config dir) and Minecraft classes.

## Changed files
```
M	gradle.properties
A	optional-datapacks/README.md
A	optional-datapacks/no-waystones/data/totw_modded/worldgen/processor_list/waystone_swap.json
A	optional-datapacks/no-waystones/pack.mcmeta
M	src/main/java/net/celsiusqc/totw_modded/TowersOfTheWildModded.java
A	src/main/java/net/celsiusqc/totw_modded/config/TotwConfig.java
A	src/main/java/net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.java
A	src/main/resources/data/totw_modded/tags/blocks/tower_waystones.json
A	src/main/resources/data/totw_modded/worldgen/processor_list/waystone_swap.json
M	src/main/resources/data/totw_modded/worldgen/template_pool/... (38 files, one line each)
```

## Template pools
- Before: 38 elements in 38 files, all `"processors": "minecraft:empty"`.
- After: 38 elements `"processors": "totw_modded:waystone_swap"`, 0 `minecraft:empty`.
- No element used any other processor list.

## Tag and datapack
- Tag `data/totw_modded/tags/blocks/tower_waystones.json` (plural folder, 1.20.1), copied from the 1.20.1 Forge prototype (origin/proto/waystone-swap-toml-1.20.1-forge): waystone, mossy_, sandy_, blackstone_, deepslate_, end_stone_waystone, all `required: false`.
- `optional-datapacks/` copied from the same prototype (README already says `tags/blocks`). pack_format **15** = data pack version read from the 1.20.1 server jar's version.json (`"pack_version": {"resource": 15, "data": 15}`). Rule processor output_state style `{"Name": ...}` is valid for 1.20.1. Zipped as `no-waystones-1.20.1.zip`.

## License
- Before: LICENSE identical to `origin/26.4-fabric:LICENSE` (All Rights Reserved), fabric.mod.json `"license": "All Rights Reserved"`, CREDITS.md present.
- After: unchanged (confirmed only). No other license file on the branch.

## Port notes / API differences handled
- Same TotwConfig reader as the 1.21-fabric branch (see that branch's notes): reads `FabricLoader.getInstance().getConfigDir().resolve("totw_modded-common.toml")` once in onInitialize, creates it if missing, never rewrites an existing file, one warning on bad values or on a read-only folder. Same public methods: keepWaystones(), replacementState(), clearCache(). Cache cleared on Fabric API `ServerLifecycleEvents.SERVER_STARTING`.
- Default text: the 1.20.1 reference sample (`origin/verify/waystone-swap-toml-1.20.1-forge-results:sample-totw_modded-common.toml`) ends with an empty line (`...minecraft:air"\n\n`, the Forge 1.20.1 config writer adds it), unlike the 1.21 sample. The 1.20.1 default text includes that extra `\n` so the created file is byte-identical to the 1.20.1 reference (`cmp`: identical).
- 1.20.1 API: `StructureProcessorType.codec()` returns a `Codec` (not `MapCodec`), so the codec is `Codec.unit(...)`; ids use `new Identifier(ns, path)` (no `Identifier.of(ns, path)` builder like 1.21). Registered with `Registry.register(Registries.STRUCTURE_PROCESSOR, new Identifier("totw_modded", "waystone_config"), ...)`.
- Processor logic identical to the Forge 1.20.1 prototype (Yarn names: `process`, `isIn`, `contains`, `with`). The facing copy tries `with(facing, dir)` and keeps the block unchanged if the value is not allowed, which is the same result as the prototype's `getPossibleValues().contains(...)` check.
- Nothing from the dev-only build.gradle dependencies (forge-config-api-port, Night Config, Waystones, Balm, JEI, ...) is imported or used. Waystones is matched only by block id/tag.
- The pre-existing unused `import com.sun.jna.WString;` in the main class was left as is (unrelated).

## Test setup (nothing of this is committed)
- Real Fabric dedicated server, release jar from build/libs (not the dev classpath).
- meta.fabricmc.net (and meta2/meta3) is blocked in this environment (HTTP 403 from the network proxy), so neither the meta server-launcher URL nor `fabric-installer server -downloadMinecraft` worked. The server was assembled the same way the installer does it: fabric-loader **0.15.7** (the branch's loader_version) + its libraries (asm 9.6, sponge-mixin 0.12.5+mixin.0.8.5) + intermediary 1.20.1 from maven.fabricmc.net, vanilla 1.20.1 server.jar from Mojang, started with `java -Dfabric.gameJarPath=server.jar -cp <libs> net.fabricmc.loader.impl.launch.knot.KnotServer nogui`. Not `runServer`.
- Fabric API: the newest 1.20.1 build on Modrinth (0.92.13+1.20.1, and every build back to 0.92.4) requires Fabric Loader >= 0.16.10, so it refused to start with the branch's loader 0.15.7 ("Replace mod 'Fabric Loader' 0.15.7 with version 0.16.10 or later"). Smallest safe choice: keep the branch's loader and use the newest Fabric API that runs on it, **fabric-api-0.92.3+1.20.1** (depends fabricloader >=0.15.6).
- mods/: totw_modded-fabric-1.20.1-1.0.8.jar, fabric-api-0.92.3+1.20.1.jar, waystones-fabric-1.20.1-14.1.21.jar (newest Waystones Fabric for 1.20.1), balm-fabric-1.20.1-7.3.44.jar (its required library, newest for 1.20.1). Downloaded from Modrinth API/CDN to the test folder only. Real Waystones, no stand-in.
- server.properties: eula=true, online-mode=false, level-seed=12345, RCON on 127.0.0.1 for the commands. Fresh world every case, stopped with `stop`.
- Towers: forceload the area, then `place structure totw_modded:regular 160 100 160`, `desert 480 100 160`, `jungle 800 100 160` (`/place structure` exists on 1.20.1).
- Waystone spots found by scanning the saved region files (discovery run A0, same seed; identical to case A in the tower):
  - regular: lower 158 112 158, upper 158 113 158 (waystones:waystone, facing east), chest 154 112 158
  - desert: lower 476 138 164, upper 476 139 164 (waystones:sandy_waystone, facing south), chest 476 138 168
  - jungle: lower 797 114 163, upper 797 115 163 (waystones:mossy_waystone, facing north), chest 797 114 167
- Only log line mentioning totw_modded at WARN outside case D: Fabric Loader's note that the version string `fabric-1.20.1-1.0.8` is not SemVer (existing build.gradle version scheme, unchanged; not about the config or processor). ERROR lines in the logs: only the offline Yggdrasil key fetch (no internet auth in the test box), unrelated.

## World-generation note for the "nothing else changed" check
On 1.20.1 the natural terrain around the towers is not fully repeatable between runs of the same seed with `/place` (ore veins, trees/leaves, snow, ice, kelp, podzol move a little). Proof: A0 and A both use the default config, and they already differ in 142 (desert) and 383 (jungle) positions, all natural blocks (coal_ore/stone/granite veins, leaves, snow, ice, kelp...). The towers themselves are identical. So the comparison below separates natural blocks from the rest. Result: in every case, the only non-natural differences from case A inside the tower footprint are the 2 waystone positions per tower (plus ore/snow/ice blocks that also differ between the two default runs A0 and A). The raw per-layer counts per case are in each case section.

```
== case A0 vs A
regular: 0 differing positions in total; 0 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 0 other:
desert: 142 differing positions in total; 117 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 25 other:
   471,87,154  A=minecraft:coal_ore  A0=minecraft:stone
   471,87,155  A=minecraft:coal_ore  A0=minecraft:stone
   472,87,153  A=minecraft:coal_ore  A0=minecraft:stone
   472,88,153  A=minecraft:coal_ore  A0=minecraft:stone
   472,87,154  A=minecraft:coal_ore  A0=minecraft:stone
   472,88,154  A=minecraft:coal_ore  A0=minecraft:stone
   472,87,155  A=minecraft:coal_ore  A0=minecraft:stone
   472,88,155  A=minecraft:coal_ore  A0=minecraft:stone
   472,87,156  A=minecraft:coal_ore  A0=minecraft:stone
   472,88,156  A=minecraft:coal_ore  A0=minecraft:stone
   473,85,152  A=minecraft:stone  A0=minecraft:coal_ore
   473,86,152  A=minecraft:stone  A0=minecraft:coal_ore
   473,88,154  A=minecraft:coal_ore  A0=minecraft:stone
   474,85,152  A=minecraft:stone  A0=minecraft:coal_ore
   474,86,152  A=minecraft:stone  A0=minecraft:coal_ore
   474,87,152  A=minecraft:stone  A0=minecraft:coal_ore
   474,86,153  A=minecraft:stone  A0=minecraft:coal_ore
   475,86,152  A=minecraft:stone  A0=minecraft:coal_ore
   475,86,153  A=minecraft:stone  A0=minecraft:coal_ore
   475,87,153  A=minecraft:stone  A0=minecraft:coal_ore
   475,86,154  A=minecraft:stone  A0=minecraft:coal_ore
   475,87,154  A=minecraft:stone  A0=minecraft:coal_ore
   476,86,153  A=minecraft:stone  A0=minecraft:coal_ore
   476,86,154  A=minecraft:stone  A0=minecraft:coal_ore
   476,87,154  A=minecraft:stone  A0=minecraft:coal_ore
jungle: 383 differing positions in total; 307 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 76 other:
   785,67,173  A=minecraft:snow_block  A0=minecraft:dirt
   787,64,161  A=minecraft:coal_ore  A0=minecraft:stone
   787,67,174  A=minecraft:dirt  A0=minecraft:snow_block
   788,57,156  A=minecraft:coal_ore  A0=minecraft:stone
   788,58,156  A=minecraft:coal_ore  A0=minecraft:stone
   788,57,157  A=minecraft:coal_ore  A0=minecraft:stone
   788,58,157  A=minecraft:coal_ore  A0=minecraft:stone
   788,57,158  A=minecraft:coal_ore  A0=minecraft:stone
   788,58,158  A=minecraft:coal_ore  A0=minecraft:stone
   788,57,159  A=minecraft:coal_ore  A0=minecraft:stone
   788,58,159  A=minecraft:coal_ore  A0=minecraft:stone
   788,57,160  A=minecraft:coal_ore  A0=minecraft:stone
   788,58,160  A=minecraft:coal_ore  A0=minecraft:stone
   788,54,163  A=minecraft:stone  A0=minecraft:coal_ore
   788,67,174  A=minecraft:snow_block  A0=minecraft:dirt
   789,57,155  A=minecraft:coal_ore  A0=minecraft:stone
   789,58,155  A=minecraft:coal_ore  A0=minecraft:stone
   789,57,156  A=minecraft:coal_ore  A0=minecraft:stone
   789,58,156  A=minecraft:coal_ore  A0=minecraft:stone
   789,57,157  A=minecraft:coal_ore  A0=minecraft:stone
   789,58,157  A=minecraft:coal_ore  A0=minecraft:stone
   789,57,158  A=minecraft:coal_ore  A0=minecraft:stone
   789,58,158  A=minecraft:coal_ore  A0=minecraft:stone
   789,57,159  A=minecraft:coal_ore  A0=minecraft:stone
   789,58,159  A=minecraft:coal_ore  A0=minecraft:stone
   789,54,162  A=minecraft:granite  A0=minecraft:coal_ore
   789,54,163  A=minecraft:stone  A0=minecraft:coal_ore
   789,54,164  A=minecraft:stone  A0=minecraft:coal_ore
   790,54,162  A=minecraft:granite  A0=minecraft:coal_ore
   790,54,163  A=minecraft:granite  A0=minecraft:coal_ore
   790,55,163  A=minecraft:stone  A0=minecraft:coal_ore
   790,54,164  A=minecraft:stone  A0=minecraft:coal_ore
   791,54,163  A=minecraft:granite  A0=minecraft:coal_ore
   791,55,163  A=minecraft:stone  A0=minecraft:coal_ore
   791,62,163  A=minecraft:water[level=0]  A0=minecraft:ice
   791,54,164  A=minecraft:granite  A0=minecraft:coal_ore
   791,62,164  A=minecraft:water[level=0]  A0=minecraft:ice
   791,54,165  A=minecraft:stone  A0=minecraft:coal_ore
   791,62,165  A=minecraft:water[level=0]  A0=minecraft:ice
   792,54,163  A=minecraft:granite  A0=minecraft:coal_ore
   792,54,164  A=minecraft:granite  A0=minecraft:coal_ore
   792,55,164  A=minecraft:stone  A0=minecraft:coal_ore
   792,54,165  A=minecraft:stone  A0=minecraft:coal_ore
   792,55,165  A=minecraft:stone  A0=minecraft:coal_ore
   793,54,164  A=minecraft:granite  A0=minecraft:coal_ore
   793,55,164  A=minecraft:stone  A0=minecraft:coal_ore
   793,63,164  A=minecraft:dirt  A0=minecraft:snow_block
   798,68,151  A=minecraft:coal_ore  A0=minecraft:stone
   798,68,152  A=minecraft:coal_ore  A0=minecraft:stone
   798,69,152  A=minecraft:coal_ore  A0=minecraft:stone
   799,68,152  A=minecraft:coal_ore  A0=minecraft:stone
   799,69,152  A=minecraft:coal_ore  A0=minecraft:stone
   799,68,153  A=minecraft:coal_ore  A0=minecraft:stone
   799,69,153  A=minecraft:coal_ore  A0=minecraft:stone
   799,64,162  A=minecraft:snow_block  A0=minecraft:dirt
   800,69,151  A=minecraft:coal_ore  A0=minecraft:stone
   800,68,152  A=minecraft:coal_ore  A0=minecraft:stone
   800,69,152  A=minecraft:coal_ore  A0=minecraft:stone
   805,54,158  A=minecraft:coal_ore  A0=minecraft:stone
   805,55,158  A=minecraft:coal_ore  A0=minecraft:stone
   806,54,158  A=minecraft:coal_ore  A0=minecraft:stone
   806,55,158  A=minecraft:coal_ore  A0=minecraft:stone
   806,54,159  A=minecraft:coal_ore  A0=minecraft:stone
   806,55,159  A=minecraft:coal_ore  A0=minecraft:stone
   807,54,158  A=minecraft:coal_ore  A0=minecraft:stone
   807,55,158  A=minecraft:coal_ore  A0=minecraft:stone
   807,54,159  A=minecraft:coal_ore  A0=minecraft:stone
   807,55,159  A=minecraft:coal_ore  A0=minecraft:stone
   808,54,158  A=minecraft:coal_ore  A0=minecraft:stone
   808,55,158  A=minecraft:coal_ore  A0=minecraft:stone
   808,54,159  A=minecraft:coal_ore  A0=minecraft:stone
   808,55,159  A=minecraft:coal_ore  A0=minecraft:stone
   809,54,158  A=minecraft:coal_ore  A0=minecraft:stone
   809,55,158  A=minecraft:coal_ore  A0=minecraft:stone
   809,54,159  A=minecraft:coal_ore  A0=minecraft:stone
   809,55,159  A=minecraft:coal_ore  A0=minecraft:stone
== case B vs A
regular: 52 differing positions in total; 50 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 2 other:
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  B=minecraft:air
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  B=minecraft:air
desert: 26 differing positions in total; 24 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 2 other:
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  B=minecraft:air
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  B=minecraft:air
jungle: 310 differing positions in total; 300 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 10 other:
   785,67,173  A=minecraft:snow_block  B=minecraft:dirt
   787,67,174  A=minecraft:dirt  B=minecraft:snow_block
   788,67,174  A=minecraft:snow_block  B=minecraft:dirt
   791,62,163  A=minecraft:water[level=0]  B=minecraft:ice
   791,62,164  A=minecraft:water[level=0]  B=minecraft:ice
   791,62,165  A=minecraft:water[level=0]  B=minecraft:ice
   793,63,164  A=minecraft:dirt  B=minecraft:snow_block
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  B=minecraft:air
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  B=minecraft:air
   799,64,162  A=minecraft:snow_block  B=minecraft:dirt
== case C vs A
regular: 2 differing positions in total; 0 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 2 other:
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  C=minecraft:lodestone
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  C=minecraft:air
desert: 56 differing positions in total; 54 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 2 other:
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  C=minecraft:lodestone
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  C=minecraft:air
jungle: 2 differing positions in total; 0 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 2 other:
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  C=minecraft:lodestone
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  C=minecraft:air
== case D vs A
regular: 45 differing positions in total; 43 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 2 other:
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  D=minecraft:air
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  D=minecraft:air
desert: 20 differing positions in total; 18 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 2 other:
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  D=minecraft:air
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  D=minecraft:air
jungle: 2 differing positions in total; 0 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 2 other:
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  D=minecraft:air
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  D=minecraft:air
== case E vs A
regular: 45 differing positions in total; 43 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 2 other:
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  E=minecraft:lodestone
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  E=minecraft:air
desert: 34 differing positions in total; 32 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 2 other:
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  E=minecraft:lodestone
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  E=minecraft:air
jungle: 2 differing positions in total; 0 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 2 other:
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  E=minecraft:lodestone
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  E=minecraft:air
== case F vs A
regular: 52 differing positions in total; 50 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 2 other:
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  F=minecraft:air
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  F=minecraft:air
desert: 145 differing positions in total; 118 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 27 other:
   471,87,154  A=minecraft:coal_ore  F=minecraft:stone
   471,87,155  A=minecraft:coal_ore  F=minecraft:stone
   472,87,153  A=minecraft:coal_ore  F=minecraft:stone
   472,88,153  A=minecraft:coal_ore  F=minecraft:stone
   472,87,154  A=minecraft:coal_ore  F=minecraft:stone
   472,88,154  A=minecraft:coal_ore  F=minecraft:stone
   472,87,155  A=minecraft:coal_ore  F=minecraft:stone
   472,88,155  A=minecraft:coal_ore  F=minecraft:stone
   472,87,156  A=minecraft:coal_ore  F=minecraft:stone
   472,88,156  A=minecraft:coal_ore  F=minecraft:stone
   473,85,152  A=minecraft:stone  F=minecraft:coal_ore
   473,86,152  A=minecraft:stone  F=minecraft:coal_ore
   473,88,154  A=minecraft:coal_ore  F=minecraft:stone
   474,85,152  A=minecraft:stone  F=minecraft:coal_ore
   474,86,152  A=minecraft:stone  F=minecraft:coal_ore
   474,87,152  A=minecraft:stone  F=minecraft:coal_ore
   474,86,153  A=minecraft:stone  F=minecraft:coal_ore
   475,86,152  A=minecraft:stone  F=minecraft:coal_ore
   475,86,153  A=minecraft:stone  F=minecraft:coal_ore
   475,87,153  A=minecraft:stone  F=minecraft:coal_ore
   475,86,154  A=minecraft:stone  F=minecraft:coal_ore
   475,87,154  A=minecraft:stone  F=minecraft:coal_ore
   476,86,153  A=minecraft:stone  F=minecraft:coal_ore
   476,86,154  A=minecraft:stone  F=minecraft:coal_ore
   476,87,154  A=minecraft:stone  F=minecraft:coal_ore
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  F=minecraft:air
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  F=minecraft:air
jungle: 310 differing positions in total; 300 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 10 other:
   785,67,173  A=minecraft:snow_block  F=minecraft:dirt
   787,67,174  A=minecraft:dirt  F=minecraft:snow_block
   788,67,174  A=minecraft:snow_block  F=minecraft:dirt
   791,62,163  A=minecraft:water[level=0]  F=minecraft:ice
   791,62,164  A=minecraft:water[level=0]  F=minecraft:ice
   791,62,165  A=minecraft:water[level=0]  F=minecraft:ice
   793,63,164  A=minecraft:dirt  F=minecraft:snow_block
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  F=minecraft:air
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  F=minecraft:air
   799,64,162  A=minecraft:snow_block  F=minecraft:dirt
== case G vs A
regular: 45 differing positions in total; 43 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 2 other:
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=east,half=lower,hinge=left,open=false,powered=false]
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=east,half=upper,hinge=left,open=false,powered=false]
desert: 20 differing positions in total; 18 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 2 other:
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=south,half=lower,hinge=left,open=false,powered=false]
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=south,half=upper,hinge=left,open=false,powered=false]
jungle: 310 differing positions in total; 300 are natural terrain/vegetation on both sides (trees, leaves, snow, kelp, water, podzol...); 10 other:
   785,67,173  A=minecraft:snow_block  G=minecraft:dirt
   787,67,174  A=minecraft:dirt  G=minecraft:snow_block
   788,67,174  A=minecraft:snow_block  G=minecraft:dirt
   791,62,163  A=minecraft:water[level=0]  G=minecraft:ice
   791,62,164  A=minecraft:water[level=0]  G=minecraft:ice
   791,62,165  A=minecraft:water[level=0]  G=minecraft:ice
   793,63,164  A=minecraft:dirt  G=minecraft:snow_block
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=north,half=lower,hinge=left,open=false,powered=false]
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=north,half=upper,hinge=left,open=false,powered=false]
   799,64,162  A=minecraft:snow_block  G=minecraft:dirt
```

## Generated config (case A)
```
$ cat -A config/totw_modded-common.toml   (cat -A shows line ends as $)
#Should towers keep their waystone at the top?$
#true  = towers keep their waystone (default, same as before).$
#false = the waystone is not placed. It is replaced by replacementBlock.$
#Only affects towers generated after the change. Restart the game or server after editing.$
waystones = true$
#Block placed instead of the waystone when waystones = false.$
#Use a block id such as "minecraft:air", "minecraft:lodestone" or a block from another mod$
#(for example a bonfire or an obelisk).$
#The waystone is two blocks tall:$
#  - a normal one-block block goes in the lower spot and the upper spot becomes air;$
#  - a two-block-tall block (doors, tall flowers, tall grass...) fills both spots,$
#    facing the same way as the waystone did when it can.$
#Waystone data is never copied to the new block.$
#If the id is unknown or not a block, minecraft:air is used and one warning is logged.$
replacementBlock = "minecraft:air"$
$
$ cmp config/totw_modded-common.toml <(git show origin/verify/waystone-swap-toml-1.20.1-forge-results:sample-totw_modded-common.toml)
(no output: identical)
```

## Case E file
The 1.20.1 reference sample with only two lines changed:
```
$ diff reference-sample.toml case-E.toml
5c5
< waystones = true
---
> waystones = false
15c15
< replacementBlock = "minecraft:air"
---
> replacementBlock = "minecraft:lodestone" # test
```

## Case G result
oak_door lower half in the lower spot, upper half in the upper spot, facing copied from the waystone: regular facing=east, desert facing=south, jungle facing=north (hinge=left, open=false). Chest untouched.

## Case A: missing file, defaults

Expected: file created identical to the reference sample; both halves waystone; chest present; no WARN/ERROR from the mod  
Result: **PASS**

Config: no file before start (created by the mod).

Commands and outputs (server console via RCON, fresh world, seed 12345):
```
> /forceload add 104 104 216 216
Marked [6, 6] chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded

> /forceload add 424 104 536 216
Marked [26, 6] chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded

> /forceload add 744 104 856 216
Marked [46, 6] chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /execute if block 158 112 158 waystones:waystone
Test passed

> /execute if block 158 112 158 minecraft:air
Test failed

> /execute if block 158 112 158 minecraft:lodestone
Test failed

> /execute if block 158 112 158 minecraft:oak_door[half=lower]
Test failed

> /execute if block 158 113 158 waystones:waystone
Test passed

> /execute if block 158 113 158 minecraft:air
Test failed

> /execute if block 158 113 158 minecraft:oak_door[half=upper]
Test failed

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 476 138 164 waystones:sandy_waystone
Test passed

> /execute if block 476 138 164 minecraft:air
Test failed

> /execute if block 476 138 164 minecraft:lodestone
Test failed

> /execute if block 476 138 164 minecraft:oak_door[half=lower]
Test failed

> /execute if block 476 139 164 waystones:sandy_waystone
Test passed

> /execute if block 476 139 164 minecraft:air
Test failed

> /execute if block 476 139 164 minecraft:oak_door[half=upper]
Test failed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 797 114 163 waystones:mossy_waystone
Test passed

> /execute if block 797 114 163 minecraft:air
Test failed

> /execute if block 797 114 163 minecraft:lodestone
Test failed

> /execute if block 797 114 163 minecraft:oak_door[half=lower]
Test failed

> /execute if block 797 115 163 waystones:mossy_waystone
Test passed

> /execute if block 797 115 163 minecraft:air
Test failed

> /execute if block 797 115 163 minecraft:oak_door[half=upper]
Test failed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /datapack list enabled
There are 2 data pack(s) enabled: [vanilla (built-in)], [fabric (Fabric mod)]

> /stop
Stopping the server
```
Region-file scan, spots found (all blocks within 40 of each tower start):
```
regular blocks scanned: 2519424
   154 112 158 minecraft:chest[facing=east,type=single,waterlogged=false]
   158 112 158 waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]
   158 113 158 waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]
   180 47 169 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 170 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 173 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 48 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 49 169 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   180 49 170 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   181 47 168 minecraft:chest[facing=south,type=single,waterlogged=true]
desert blocks scanned: 2519424
   476 138 164 waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]
   476 138 168 minecraft:chest[facing=north,type=single,waterlogged=false]
   476 139 164 waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]
jungle blocks scanned: 2519424
   797 114 163 waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]
   797 114 167 minecraft:chest[facing=north,type=single,waterlogged=false]
   797 115 163 waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]
   823 -29 160 minecraft:chest[facing=east,type=single,waterlogged=false]
   828 -29 157 minecraft:chest[facing=south,type=single,waterlogged=false]
```
Log check, WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:
```
[09:09:50] [ForkJoinPool-1-worker-4/WARN]: Mod totw_modded uses the version fabric-1.20.1-1.0.8 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
`grep -c 'replacementBlock "' logs/latest.log` = 0. Crash reports: none. Server stopped with /stop, exit code 0.

## Case B: waystones = false, replacementBlock = "minecraft:air"

Expected: both halves air, chest there, nothing else changed  
Result: **PASS**

Config file used (`config/totw_modded-common.toml`, only non-comment lines shown):
```toml
waystones = false
replacementBlock = "minecraft:air"
```

Commands and outputs (server console via RCON, fresh world, seed 12345):
```
> /forceload add 104 104 216 216
Marked [6, 6] chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded

> /forceload add 424 104 536 216
Marked [26, 6] chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded

> /forceload add 744 104 856 216
Marked [46, 6] chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /execute if block 158 112 158 waystones:waystone
Test failed

> /execute if block 158 112 158 minecraft:air
Test passed

> /execute if block 158 112 158 minecraft:lodestone
Test failed

> /execute if block 158 112 158 minecraft:oak_door[half=lower]
Test failed

> /execute if block 158 113 158 waystones:waystone
Test failed

> /execute if block 158 113 158 minecraft:air
Test passed

> /execute if block 158 113 158 minecraft:oak_door[half=upper]
Test failed

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 476 138 164 waystones:sandy_waystone
Test failed

> /execute if block 476 138 164 minecraft:air
Test passed

> /execute if block 476 138 164 minecraft:lodestone
Test failed

> /execute if block 476 138 164 minecraft:oak_door[half=lower]
Test failed

> /execute if block 476 139 164 waystones:sandy_waystone
Test failed

> /execute if block 476 139 164 minecraft:air
Test passed

> /execute if block 476 139 164 minecraft:oak_door[half=upper]
Test failed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 797 114 163 waystones:mossy_waystone
Test failed

> /execute if block 797 114 163 minecraft:air
Test passed

> /execute if block 797 114 163 minecraft:lodestone
Test failed

> /execute if block 797 114 163 minecraft:oak_door[half=lower]
Test failed

> /execute if block 797 115 163 waystones:mossy_waystone
Test failed

> /execute if block 797 115 163 minecraft:air
Test passed

> /execute if block 797 115 163 minecraft:oak_door[half=upper]
Test failed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /datapack list enabled
There are 2 data pack(s) enabled: [vanilla (built-in)], [fabric (Fabric mod)]

> /stop
Stopping the server
```
Region-file scan, spots found (all blocks within 40 of each tower start):
```
regular blocks scanned: 2519424
   154 112 158 minecraft:chest[facing=east,type=single,waterlogged=false]
   180 47 169 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 170 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 173 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 48 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 49 169 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   180 49 170 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   181 47 168 minecraft:chest[facing=south,type=single,waterlogged=true]
desert blocks scanned: 2519424
   476 138 168 minecraft:chest[facing=north,type=single,waterlogged=false]
jungle blocks scanned: 2519424
   797 114 167 minecraft:chest[facing=north,type=single,waterlogged=false]
   823 -29 160 minecraft:chest[facing=east,type=single,waterlogged=false]
   828 -29 157 minecraft:chest[facing=south,type=single,waterlogged=false]
```
Comparison with case A (x/z +-12 around the waystone, y from -60 to +20; non-air count per layer):
```
regular: 52 differing positions (50625 blocks compared)
   147,52,169  A=minecraft:water[level=0]  B=minecraft:kelp_plant
   147,53,169  A=minecraft:water[level=0]  B=minecraft:kelp_plant
   147,54,169  A=minecraft:water[level=0]  B=minecraft:kelp_plant
   147,55,169  A=minecraft:water[level=0]  B=minecraft:kelp_plant
   147,56,169  A=minecraft:water[level=0]  B=minecraft:kelp_plant
   147,57,169  A=minecraft:water[level=0]  B=minecraft:kelp_plant
   147,58,169  A=minecraft:water[level=0]  B=minecraft:kelp[age=21]
   149,52,148  A=minecraft:water[level=0]  B=minecraft:kelp_plant
   149,53,148  A=minecraft:water[level=0]  B=minecraft:kelp_plant
   149,54,148  A=minecraft:water[level=0]  B=minecraft:kelp_plant
   149,55,148  A=minecraft:water[level=0]  B=minecraft:kelp_plant
   149,56,148  A=minecraft:water[level=0]  B=minecraft:kelp[age=20]
   150,52,160  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   150,53,160  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   150,54,160  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   150,55,160  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   150,56,160  A=minecraft:kelp[age=21]  B=minecraft:water[level=0]
   150,52,167  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   150,53,167  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   150,54,167  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   150,55,167  A=minecraft:kelp[age=21]  B=minecraft:water[level=0]
   151,52,164  A=minecraft:water[level=0]  B=minecraft:kelp_plant
   151,53,164  A=minecraft:water[level=0]  B=minecraft:kelp_plant
   151,54,164  A=minecraft:water[level=0]  B=minecraft:kelp_plant
   151,55,164  A=minecraft:water[level=0]  B=minecraft:kelp_plant
   151,56,164  A=minecraft:water[level=0]  B=minecraft:kelp_plant
   151,57,164  A=minecraft:water[level=0]  B=minecraft:kelp[age=21]
   157,52,156  A=minecraft:water[level=0]  B=minecraft:kelp_plant
   157,53,156  A=minecraft:water[level=0]  B=minecraft:kelp[age=22]
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  B=minecraft:air
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  B=minecraft:air
   158,52,164  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   158,53,164  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   158,54,164  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   158,55,164  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   158,56,164  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   158,57,164  A=minecraft:kelp[age=23]  B=minecraft:water[level=0]
   158,52,165  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   158,53,165  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   158,54,165  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   158,55,165  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   158,56,165  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   158,57,165  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   158,58,165  A=minecraft:kelp[age=22]  B=minecraft:water[level=0]
   159,52,162  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   159,53,162  A=minecraft:kelp[age=21]  B=minecraft:water[level=0]
   162,52,169  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   162,53,169  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   162,54,169  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   162,55,169  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   162,56,169  A=minecraft:kelp_plant  B=minecraft:water[level=0]
   162,57,169  A=minecraft:kelp[age=20]  B=minecraft:water[level=0]
   non-air per layer: 68 layers compared, layers that differ: y=112 A=36 B=35, y=113 A=5 B=4
desert: 26 differing positions (50625 blocks compared)
   464,85,152  A=minecraft:podzol[snowy=false]  B=minecraft:dirt
   464,97,152  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   464,85,153  A=minecraft:podzol[snowy=false]  B=minecraft:dirt
   464,97,153  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   464,85,154  A=minecraft:podzol[snowy=false]  B=minecraft:dirt
   465,85,152  A=minecraft:podzol[snowy=false]  B=minecraft:dirt
   465,85,153  A=minecraft:podzol[snowy=false]  B=minecraft:dirt
   465,85,154  A=minecraft:podzol[snowy=false]  B=minecraft:dirt
   465,85,155  A=minecraft:podzol[snowy=false]  B=minecraft:dirt
   466,85,152  A=minecraft:podzol[snowy=false]  B=minecraft:dirt
   466,88,152  A=minecraft:fern  B=minecraft:air
   466,85,153  A=minecraft:podzol[snowy=false]  B=minecraft:dirt
   466,85,154  A=minecraft:podzol[snowy=false]  B=minecraft:dirt
   466,85,155  A=minecraft:podzol[snowy=false]  B=minecraft:dirt
   466,85,156  A=minecraft:podzol[snowy=false]  B=minecraft:dirt
   467,85,153  A=minecraft:podzol[snowy=false]  B=minecraft:dirt
   467,85,154  A=minecraft:podzol[snowy=false]  B=minecraft:dirt
   475,84,176  A=minecraft:air  B=minecraft:fern
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  B=minecraft:air
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  B=minecraft:air
   476,87,167  A=minecraft:air  B=minecraft:fern
   480,87,172  A=minecraft:fern  B=minecraft:air
   481,86,176  A=minecraft:air  B=minecraft:spruce_leaves[distance=5,persistent=false,waterlogged=false]
   482,86,176  A=minecraft:air  B=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   483,86,176  A=minecraft:air  B=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   487,87,170  A=minecraft:air  B=minecraft:fern
   non-air per layer: 68 layers compared, layers that differ: y=84 A=552 B=553, y=86 A=438 B=441, y=87 A=330 B=331, y=88 A=376 B=375, y=97 A=55 B=53, y=138 A=39 B=38, y=139 A=8 B=7
jungle: 310 differing positions (50625 blocks compared)
   785,70,171  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   785,71,171  A=minecraft:air  B=minecraft:snow[layers=1]
   785,67,172  A=minecraft:snow[layers=1]  B=minecraft:air
   785,69,172  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,70,172  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,71,172  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,73,172  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   785,74,172  A=minecraft:air  B=minecraft:snow[layers=1]
   785,67,173  A=minecraft:snow_block  B=minecraft:dirt
   785,68,173  A=minecraft:air  B=minecraft:spruce_log[axis=y]
   785,69,173  A=minecraft:air  B=minecraft:spruce_log[axis=y]
   785,70,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:spruce_log[axis=y]
   785,71,173  A=minecraft:air  B=minecraft:spruce_log[axis=y]
   785,72,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:spruce_log[axis=y]
   785,73,173  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,74,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:snow[layers=1]
   785,75,173  A=minecraft:snow[layers=1]  B=minecraft:air
   785,69,174  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,70,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,71,174  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,72,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   785,73,174  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   785,74,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:snow[layers=1]
   785,75,174  A=minecraft:snow[layers=1]  B=minecraft:air
   785,70,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   785,71,175  A=minecraft:air  B=minecraft:snow[layers=1]
   785,72,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   785,74,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   785,75,175  A=minecraft:snow[layers=1]  B=minecraft:air
   786,66,171  A=minecraft:snow[layers=1]  B=minecraft:air
   786,70,171  A=minecraft:air  B=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   786,71,171  A=minecraft:air  B=minecraft:snow[layers=1]
   786,70,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   786,71,172  A=minecraft:air  B=minecraft:snow[layers=1]
   786,72,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   786,74,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   786,75,172  A=minecraft:snow[layers=1]  B=minecraft:air
   786,69,173  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   786,70,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   786,71,173  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   786,72,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   786,73,173  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   786,74,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:snow[layers=1]
   786,75,173  A=minecraft:snow[layers=1]  B=minecraft:air
   786,70,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   786,71,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:snow[layers=1]
   786,72,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   786,73,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   786,74,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   786,75,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   786,77,174  A=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]  B=minecraft:air
   786,78,174  A=minecraft:snow[layers=1]  B=minecraft:air
   786,70,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   786,71,175  A=minecraft:air  B=minecraft:snow[layers=1]
   786,72,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   786,74,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   786,75,175  A=minecraft:snow[layers=1]  B=minecraft:air
   787,70,172  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   787,71,172  A=minecraft:air  B=minecraft:snow[layers=1]
   787,72,172  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   787,74,172  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   787,75,172  A=minecraft:snow[layers=1]  B=minecraft:air
   787,70,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   787,71,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:snow[layers=1]
   787,72,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   787,73,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   787,74,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   787,75,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   787,77,173  A=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]  B=minecraft:air
   787,78,173  A=minecraft:snow[layers=1]  B=minecraft:air
   787,67,174  A=minecraft:dirt  B=minecraft:snow_block
   787,68,174  A=minecraft:spruce_log[axis=y]  B=minecraft:air
   787,69,174  A=minecraft:spruce_log[axis=y]  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   787,70,174  A=minecraft:spruce_log[axis=y]  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   787,71,174  A=minecraft:spruce_log[axis=y]  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   787,72,174  A=minecraft:spruce_log[axis=y]  B=minecraft:air
   787,73,174  A=minecraft:spruce_log[axis=y]  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   787,74,174  A=minecraft:spruce_log[axis=y]  B=minecraft:snow[layers=1]
   787,75,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   787,76,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   787,77,174  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   787,78,174  A=minecraft:snow[layers=1]  B=minecraft:air
   787,70,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   787,71,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:snow[layers=1]
   787,72,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   787,73,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   787,74,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   787,75,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   787,77,175  A=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]  B=minecraft:air
   787,78,175  A=minecraft:snow[layers=1]  B=minecraft:air
   788,70,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   788,71,172  A=minecraft:air  B=minecraft:snow[layers=1]
   788,72,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   788,74,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   788,75,172  A=minecraft:snow[layers=1]  B=minecraft:air
   788,69,173  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,70,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,71,173  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,72,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   788,73,173  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   788,74,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:snow[layers=1]
   788,75,173  A=minecraft:snow[layers=1]  B=minecraft:air
   788,67,174  A=minecraft:snow_block  B=minecraft:dirt
   788,68,174  A=minecraft:air  B=minecraft:spruce_log[axis=y]
   788,69,174  A=minecraft:air  B=minecraft:spruce_log[axis=y]
   788,70,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:spruce_log[axis=y]
   788,71,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:spruce_log[axis=y]
   788,72,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:spruce_log[axis=y]
   788,74,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   788,75,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:snow[layers=1]
   788,77,174  A=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]  B=minecraft:air
   788,78,174  A=minecraft:snow[layers=1]  B=minecraft:air
   788,69,175  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,70,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,71,175  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,72,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   788,73,175  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   788,74,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:snow[layers=1]
   788,75,175  A=minecraft:snow[layers=1]  B=minecraft:air
   789,69,172  A=minecraft:snow[layers=1]  B=minecraft:air
   789,70,172  A=minecraft:air  B=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   789,71,172  A=minecraft:air  B=minecraft:snow[layers=1]
   789,70,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   789,71,173  A=minecraft:air  B=minecraft:snow[layers=1]
   789,72,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   789,74,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   789,75,173  A=minecraft:snow[layers=1]  B=minecraft:air
   789,69,174  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   789,70,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   789,71,174  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   789,72,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   789,73,174  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   789,74,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:snow[layers=1]
   789,75,174  A=minecraft:snow[layers=1]  B=minecraft:air
   789,70,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   789,71,175  A=minecraft:air  B=minecraft:snow[layers=1]
   789,72,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   789,74,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   789,75,175  A=minecraft:snow[layers=1]  B=minecraft:air
   790,69,173  A=minecraft:snow[layers=1]  B=minecraft:air
   790,70,173  A=minecraft:air  B=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   790,71,173  A=minecraft:air  B=minecraft:snow[layers=1]
   790,69,174  A=minecraft:snow[layers=1]  B=minecraft:air
   790,70,174  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   790,71,174  A=minecraft:air  B=minecraft:snow[layers=1]
   790,68,175  A=minecraft:snow[layers=1]  B=minecraft:air
   790,70,175  A=minecraft:air  B=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   790,71,175  A=minecraft:air  B=minecraft:snow[layers=1]
   791,62,163  A=minecraft:water[level=0]  B=minecraft:ice
   791,65,163  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   791,67,163  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   791,69,163  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   791,70,163  A=minecraft:snow[layers=1]  B=minecraft:air
   791,62,164  A=minecraft:water[level=0]  B=minecraft:ice
   791,65,164  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   791,67,164  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   791,69,164  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   791,70,164  A=minecraft:snow[layers=1]  B=minecraft:air
   791,62,165  A=minecraft:water[level=0]  B=minecraft:ice
   791,65,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   791,67,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   791,69,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   791,70,165  A=minecraft:snow[layers=1]  B=minecraft:air
   792,65,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   792,67,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   792,69,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   792,70,162  A=minecraft:snow[layers=1]  B=minecraft:air
   792,63,163  A=minecraft:air  B=minecraft:snow[layers=1]
   792,65,163  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   792,67,163  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   792,69,163  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   792,70,163  A=minecraft:snow[layers=1]  B=minecraft:air
   792,63,164  A=minecraft:air  B=minecraft:snow[layers=1]
   792,65,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   792,66,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   792,67,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   792,68,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   792,69,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   792,70,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   792,72,164  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   792,73,164  A=minecraft:snow[layers=1]  B=minecraft:air
   792,63,165  A=minecraft:air  B=minecraft:snow[layers=1]
   792,65,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   792,67,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   792,69,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   792,70,165  A=minecraft:snow[layers=1]  B=minecraft:air
   792,64,166  A=minecraft:air  B=minecraft:snow[layers=1]
   792,65,166  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   792,67,166  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   792,69,166  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   792,70,166  A=minecraft:snow[layers=1]  B=minecraft:air
   793,65,162  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   793,67,162  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   793,69,162  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   793,70,162  A=minecraft:snow[layers=1]  B=minecraft:air
   793,64,163  A=minecraft:air  B=minecraft:snow[layers=1]
   793,65,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   793,66,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   793,67,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   793,68,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   793,69,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   793,70,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   793,72,163  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   793,73,163  A=minecraft:snow[layers=1]  B=minecraft:air
   793,63,164  A=minecraft:dirt  B=minecraft:snow_block
   793,64,164  A=minecraft:spruce_log[axis=y]  B=minecraft:snow[layers=1]
   793,65,164  A=minecraft:spruce_log[axis=y]  B=minecraft:air
   793,66,164  A=minecraft:spruce_log[axis=y]  B=minecraft:air
   793,67,164  A=minecraft:spruce_log[axis=y]  B=minecraft:air
   793,68,164  A=minecraft:spruce_log[axis=y]  B=minecraft:air
   793,69,164  A=minecraft:spruce_log[axis=y]  B=minecraft:air
   793,70,164  A=minecraft:spruce_log[axis=y]  B=minecraft:air
   793,71,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   793,72,164  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   793,73,164  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   793,74,164  A=minecraft:snow[layers=1]  B=minecraft:air
   793,64,165  A=minecraft:air  B=minecraft:snow[layers=1]
   793,65,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   793,66,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   793,67,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   793,68,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   793,69,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   793,70,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   793,72,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   793,73,165  A=minecraft:snow[layers=1]  B=minecraft:air
   793,65,166  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:snow[layers=1]
   793,67,166  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   793,69,166  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   793,70,166  A=minecraft:snow[layers=1]  B=minecraft:air
   794,64,162  A=minecraft:air  B=minecraft:snow[layers=1]
   794,65,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   794,67,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   794,69,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   794,70,162  A=minecraft:snow[layers=1]  B=minecraft:air
   794,64,163  A=minecraft:air  B=minecraft:snow[layers=1]
   794,69,163  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   794,70,163  A=minecraft:snow[layers=1]  B=minecraft:air
   794,64,164  A=minecraft:air  B=minecraft:snow[layers=1]
   794,65,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   794,66,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   794,67,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   794,68,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   794,69,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   794,70,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  B=minecraft:air
   794,72,164  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   794,73,164  A=minecraft:snow[layers=1]  B=minecraft:air
   794,64,165  A=minecraft:air  B=minecraft:snow[layers=1]
   794,65,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   794,67,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   794,69,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   794,70,165  A=minecraft:snow[layers=1]  B=minecraft:air
   794,66,166  A=minecraft:air  B=minecraft:snow[layers=1]
   794,67,166  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   794,69,166  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   794,70,166  A=minecraft:snow[layers=1]  B=minecraft:air
   795,62,163  A=minecraft:air  B=minecraft:snow[layers=1]
   795,61,164  A=minecraft:air  B=minecraft:snow[layers=1]
   795,65,164  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  B=minecraft:air
   795,65,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:snow[layers=1]
   795,67,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   795,69,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  B=minecraft:air
   795,70,165  A=minecraft:snow[layers=1]  B=minecraft:air
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  B=minecraft:air
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  B=minecraft:air
   798,74,160  A=minecraft:air  B=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   798,75,160  A=minecraft:air  B=minecraft:snow[layers=1]
   798,74,161  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   798,75,162  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   799,74,160  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   799,75,160  A=minecraft:air  B=minecraft:snow[layers=1]
   799,73,161  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   799,74,161  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   799,75,161  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   799,76,161  A=minecraft:air  B=minecraft:snow[layers=1]
   799,64,162  A=minecraft:snow_block  B=minecraft:dirt
   799,65,162  A=minecraft:snow[layers=1]  B=minecraft:spruce_log[axis=y]
   799,68,162  A=minecraft:air  B=minecraft:spruce_log[axis=y]
   799,69,162  A=minecraft:air  B=minecraft:spruce_log[axis=y]
   799,70,162  A=minecraft:air  B=minecraft:spruce_log[axis=y]
   799,71,162  A=minecraft:air  B=minecraft:spruce_log[axis=y]
   799,72,162  A=minecraft:air  B=minecraft:spruce_log[axis=y]
   799,73,162  A=minecraft:air  B=minecraft:spruce_log[axis=y]
   799,74,162  A=minecraft:air  B=minecraft:spruce_log[axis=y]
   799,75,162  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   799,76,162  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   799,77,162  A=minecraft:air  B=minecraft:snow[layers=1]
   799,66,164  A=minecraft:snow[layers=1]  B=minecraft:air
   799,74,164  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   799,75,164  A=minecraft:air  B=minecraft:snow[layers=1]
   800,74,160  A=minecraft:air  B=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   800,75,160  A=minecraft:air  B=minecraft:snow[layers=1]
   800,74,161  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   800,75,161  A=minecraft:air  B=minecraft:snow[layers=1]
   800,73,162  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   800,74,162  A=minecraft:air  B=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   800,75,162  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   800,76,162  A=minecraft:air  B=minecraft:snow[layers=1]
   800,66,163  A=minecraft:snow[layers=1]  B=minecraft:air
   800,74,163  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   800,75,163  A=minecraft:air  B=minecraft:snow[layers=1]
   800,66,164  A=minecraft:snow[layers=1]  B=minecraft:air
   800,74,164  A=minecraft:air  B=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   800,75,164  A=minecraft:air  B=minecraft:snow[layers=1]
   801,74,161  A=minecraft:air  B=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   801,75,161  A=minecraft:air  B=minecraft:snow[layers=1]
   801,74,162  A=minecraft:air  B=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   801,75,162  A=minecraft:air  B=minecraft:snow[layers=1]
   801,66,163  A=minecraft:snow[layers=1]  B=minecraft:air
   801,74,163  A=minecraft:air  B=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   801,75,163  A=minecraft:air  B=minecraft:snow[layers=1]
   non-air per layer: 68 layers compared, layers that differ: y=61 A=621 B=622, y=62 A=618 B=619, y=63 A=545 B=548, y=64 A=531 B=538, y=65 A=531 B=515, y=66 A=495 B=486, y=67 A=471 B=452, y=68 A=413 B=409, y=69 A=382 B=369, y=70 A=333 B=322, y=71 A=236 B=256, y=72 A=167 B=147, y=73 A=113 B=115, y=74 A=82 B=86, y=75 A=132 B=129, y=76 A=144 B=146, y=77 A=133 B=129, y=78 A=150 B=145, y=114 A=48 B=47, y=115 A=6 B=5
```
Log check, WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:
```
[09:11:11] [ForkJoinPool-1-worker-4/WARN]: Mod totw_modded uses the version fabric-1.20.1-1.0.8 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
`grep -c 'replacementBlock "' logs/latest.log` = 0. Crash reports: none. Server stopped with /stop, exit code 0.

## Case C: waystones = false, replacementBlock = "minecraft:lodestone"

Expected: lower lodestone, upper air, chest there  
Result: **PASS**

Config file used (`config/totw_modded-common.toml`, only non-comment lines shown):
```toml
waystones = false
replacementBlock = "minecraft:lodestone"
```

Commands and outputs (server console via RCON, fresh world, seed 12345):
```
> /forceload add 104 104 216 216
Marked [6, 6] chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded

> /forceload add 424 104 536 216
Marked [26, 6] chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded

> /forceload add 744 104 856 216
Marked [46, 6] chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /execute if block 158 112 158 waystones:waystone
Test failed

> /execute if block 158 112 158 minecraft:air
Test failed

> /execute if block 158 112 158 minecraft:lodestone
Test passed

> /execute if block 158 112 158 minecraft:oak_door[half=lower]
Test failed

> /execute if block 158 113 158 waystones:waystone
Test failed

> /execute if block 158 113 158 minecraft:air
Test passed

> /execute if block 158 113 158 minecraft:oak_door[half=upper]
Test failed

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 476 138 164 waystones:sandy_waystone
Test failed

> /execute if block 476 138 164 minecraft:air
Test failed

> /execute if block 476 138 164 minecraft:lodestone
Test passed

> /execute if block 476 138 164 minecraft:oak_door[half=lower]
Test failed

> /execute if block 476 139 164 waystones:sandy_waystone
Test failed

> /execute if block 476 139 164 minecraft:air
Test passed

> /execute if block 476 139 164 minecraft:oak_door[half=upper]
Test failed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 797 114 163 waystones:mossy_waystone
Test failed

> /execute if block 797 114 163 minecraft:air
Test failed

> /execute if block 797 114 163 minecraft:lodestone
Test passed

> /execute if block 797 114 163 minecraft:oak_door[half=lower]
Test failed

> /execute if block 797 115 163 waystones:mossy_waystone
Test failed

> /execute if block 797 115 163 minecraft:air
Test passed

> /execute if block 797 115 163 minecraft:oak_door[half=upper]
Test failed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /datapack list enabled
There are 2 data pack(s) enabled: [vanilla (built-in)], [fabric (Fabric mod)]

> /stop
Stopping the server
```
Region-file scan, spots found (all blocks within 40 of each tower start):
```
regular blocks scanned: 2519424
   154 112 158 minecraft:chest[facing=east,type=single,waterlogged=false]
   158 112 158 minecraft:lodestone
   180 47 169 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 170 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 173 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 48 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 49 169 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   180 49 170 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   181 47 168 minecraft:chest[facing=south,type=single,waterlogged=true]
desert blocks scanned: 2519424
   476 138 164 minecraft:lodestone
   476 138 168 minecraft:chest[facing=north,type=single,waterlogged=false]
jungle blocks scanned: 2519424
   797 114 163 minecraft:lodestone
   797 114 167 minecraft:chest[facing=north,type=single,waterlogged=false]
   823 -29 160 minecraft:chest[facing=east,type=single,waterlogged=false]
   828 -29 157 minecraft:chest[facing=south,type=single,waterlogged=false]
```
Comparison with case A (x/z +-12 around the waystone, y from -60 to +20; non-air count per layer):
```
regular: 2 differing positions (50625 blocks compared)
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  C=minecraft:lodestone
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  C=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=113 A=5 C=4
desert: 56 differing positions (50625 blocks compared)
   464,85,152  A=minecraft:podzol[snowy=false]  C=minecraft:dirt
   464,97,152  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  C=minecraft:air
   464,85,153  A=minecraft:podzol[snowy=false]  C=minecraft:dirt
   464,87,153  A=minecraft:air  C=minecraft:fern
   464,97,153  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  C=minecraft:air
   464,85,154  A=minecraft:podzol[snowy=false]  C=minecraft:dirt
   465,85,152  A=minecraft:podzol[snowy=false]  C=minecraft:dirt
   465,85,153  A=minecraft:podzol[snowy=false]  C=minecraft:dirt
   465,87,153  A=minecraft:air  C=minecraft:fern
   465,85,154  A=minecraft:podzol[snowy=false]  C=minecraft:dirt
   465,85,155  A=minecraft:podzol[snowy=false]  C=minecraft:dirt
   465,86,156  A=minecraft:fern  C=minecraft:air
   465,85,159  A=minecraft:air  C=minecraft:fern
   466,85,152  A=minecraft:podzol[snowy=false]  C=minecraft:dirt
   466,88,152  A=minecraft:fern  C=minecraft:air
   466,85,153  A=minecraft:podzol[snowy=false]  C=minecraft:dirt
   466,85,154  A=minecraft:podzol[snowy=false]  C=minecraft:dirt
   466,85,155  A=minecraft:podzol[snowy=false]  C=minecraft:dirt
   466,87,155  A=minecraft:air  C=minecraft:fern
   466,85,156  A=minecraft:podzol[snowy=false]  C=minecraft:dirt
   466,87,156  A=minecraft:air  C=minecraft:fern
   466,85,160  A=minecraft:air  C=minecraft:fern
   467,88,152  A=minecraft:air  C=minecraft:fern
   467,85,153  A=minecraft:podzol[snowy=false]  C=minecraft:dirt
   467,88,153  A=minecraft:fern  C=minecraft:air
   467,85,154  A=minecraft:podzol[snowy=false]  C=minecraft:dirt
   467,86,158  A=minecraft:air  C=minecraft:grass
   468,88,154  A=minecraft:air  C=minecraft:fern
   470,87,160  A=minecraft:air  C=minecraft:fern
   471,93,153  A=minecraft:fern  C=minecraft:air
   472,85,173  A=minecraft:air  C=minecraft:fern
   475,84,176  A=minecraft:air  C=minecraft:fern
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  C=minecraft:lodestone
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  C=minecraft:air
   477,86,174  A=minecraft:air  C=minecraft:grass
   480,96,160  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   480,96,161  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   480,96,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   480,85,174  A=minecraft:coarse_dirt  C=minecraft:podzol[snowy=false]
   480,86,174  A=minecraft:fern  C=minecraft:air
   481,96,159  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   481,96,160  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   481,96,161  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   481,96,162  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   481,96,163  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   482,96,159  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   482,96,160  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   482,96,162  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   482,96,163  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   483,96,160  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   483,96,161  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   483,96,162  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   483,96,163  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   484,96,160  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   484,96,161  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   484,96,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  C=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   non-air per layer: 68 layers compared, layers that differ: y=84 A=552 C=553, y=85 A=487 C=490, y=87 A=330 C=335, y=93 A=168 C=167, y=97 A=55 C=53, y=139 A=8 C=7
jungle: 2 differing positions (50625 blocks compared)
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  C=minecraft:lodestone
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  C=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=115 A=6 C=5
```
Log check, WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:
```
[09:12:34] [ForkJoinPool-1-worker-4/WARN]: Mod totw_modded uses the version fabric-1.20.1-1.0.8 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
`grep -c 'replacementBlock "' logs/latest.log` = 0. Crash reports: none. Server stopped with /stop, exit code 0.

## Case D: waystones = false, replacementBlock = "minecraft:not_a_real_block"

Expected: boots, towers place, spots air, exactly one warning, no crash  
Result: **PASS**

Config file used (`config/totw_modded-common.toml`, only non-comment lines shown):
```toml
waystones = false
replacementBlock = "minecraft:not_a_real_block"
```

Commands and outputs (server console via RCON, fresh world, seed 12345):
```
> /forceload add 104 104 216 216
Marked [6, 6] chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded

> /forceload add 424 104 536 216
Marked [26, 6] chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded

> /forceload add 744 104 856 216
Marked [46, 6] chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /execute if block 158 112 158 waystones:waystone
Test failed

> /execute if block 158 112 158 minecraft:air
Test passed

> /execute if block 158 112 158 minecraft:lodestone
Test failed

> /execute if block 158 112 158 minecraft:oak_door[half=lower]
Test failed

> /execute if block 158 113 158 waystones:waystone
Test failed

> /execute if block 158 113 158 minecraft:air
Test passed

> /execute if block 158 113 158 minecraft:oak_door[half=upper]
Test failed

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 476 138 164 waystones:sandy_waystone
Test failed

> /execute if block 476 138 164 minecraft:air
Test passed

> /execute if block 476 138 164 minecraft:lodestone
Test failed

> /execute if block 476 138 164 minecraft:oak_door[half=lower]
Test failed

> /execute if block 476 139 164 waystones:sandy_waystone
Test failed

> /execute if block 476 139 164 minecraft:air
Test passed

> /execute if block 476 139 164 minecraft:oak_door[half=upper]
Test failed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 797 114 163 waystones:mossy_waystone
Test failed

> /execute if block 797 114 163 minecraft:air
Test passed

> /execute if block 797 114 163 minecraft:lodestone
Test failed

> /execute if block 797 114 163 minecraft:oak_door[half=lower]
Test failed

> /execute if block 797 115 163 waystones:mossy_waystone
Test failed

> /execute if block 797 115 163 minecraft:air
Test passed

> /execute if block 797 115 163 minecraft:oak_door[half=upper]
Test failed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /datapack list enabled
There are 2 data pack(s) enabled: [vanilla (built-in)], [fabric (Fabric mod)]

> /stop
Stopping the server
```
Region-file scan, spots found (all blocks within 40 of each tower start):
```
regular blocks scanned: 2519424
   154 112 158 minecraft:chest[facing=east,type=single,waterlogged=false]
   180 47 169 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 170 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 173 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 48 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 49 169 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   180 49 170 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   181 47 168 minecraft:chest[facing=south,type=single,waterlogged=true]
desert blocks scanned: 2519424
   476 138 168 minecraft:chest[facing=north,type=single,waterlogged=false]
jungle blocks scanned: 2519424
   797 114 167 minecraft:chest[facing=north,type=single,waterlogged=false]
   823 -29 160 minecraft:chest[facing=east,type=single,waterlogged=false]
   828 -29 157 minecraft:chest[facing=south,type=single,waterlogged=false]
```
Comparison with case A (x/z +-12 around the waystone, y from -60 to +20; non-air count per layer):
```
regular: 45 differing positions (50625 blocks compared)
   147,52,169  A=minecraft:water[level=0]  D=minecraft:kelp_plant
   147,53,169  A=minecraft:water[level=0]  D=minecraft:kelp_plant
   147,54,169  A=minecraft:water[level=0]  D=minecraft:kelp_plant
   147,55,169  A=minecraft:water[level=0]  D=minecraft:kelp_plant
   147,56,169  A=minecraft:water[level=0]  D=minecraft:kelp_plant
   147,57,169  A=minecraft:water[level=0]  D=minecraft:kelp_plant
   147,58,169  A=minecraft:water[level=0]  D=minecraft:kelp[age=21]
   150,52,160  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   150,53,160  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   150,54,160  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   150,55,160  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   150,56,160  A=minecraft:kelp[age=21]  D=minecraft:water[level=0]
   150,52,167  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   150,53,167  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   150,54,167  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   150,55,167  A=minecraft:kelp[age=21]  D=minecraft:water[level=0]
   151,52,164  A=minecraft:water[level=0]  D=minecraft:kelp_plant
   151,53,164  A=minecraft:water[level=0]  D=minecraft:kelp_plant
   151,54,164  A=minecraft:water[level=0]  D=minecraft:kelp_plant
   151,55,164  A=minecraft:water[level=0]  D=minecraft:kelp_plant
   151,56,164  A=minecraft:water[level=0]  D=minecraft:kelp_plant
   151,57,164  A=minecraft:water[level=0]  D=minecraft:kelp[age=21]
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  D=minecraft:air
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  D=minecraft:air
   158,52,164  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   158,53,164  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   158,54,164  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   158,55,164  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   158,56,164  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   158,57,164  A=minecraft:kelp[age=23]  D=minecraft:water[level=0]
   158,52,165  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   158,53,165  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   158,54,165  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   158,55,165  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   158,56,165  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   158,57,165  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   158,58,165  A=minecraft:kelp[age=22]  D=minecraft:water[level=0]
   159,52,162  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   159,53,162  A=minecraft:kelp[age=21]  D=minecraft:water[level=0]
   162,52,169  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   162,53,169  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   162,54,169  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   162,55,169  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   162,56,169  A=minecraft:kelp_plant  D=minecraft:water[level=0]
   162,57,169  A=minecraft:kelp[age=20]  D=minecraft:water[level=0]
   non-air per layer: 68 layers compared, layers that differ: y=112 A=36 D=35, y=113 A=5 D=4
desert: 20 differing positions (50625 blocks compared)
   464,85,152  A=minecraft:podzol[snowy=false]  D=minecraft:dirt
   464,97,152  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  D=minecraft:air
   464,85,153  A=minecraft:podzol[snowy=false]  D=minecraft:dirt
   464,97,153  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  D=minecraft:air
   464,85,154  A=minecraft:podzol[snowy=false]  D=minecraft:dirt
   465,85,152  A=minecraft:podzol[snowy=false]  D=minecraft:dirt
   465,85,153  A=minecraft:podzol[snowy=false]  D=minecraft:dirt
   465,85,154  A=minecraft:podzol[snowy=false]  D=minecraft:dirt
   465,85,155  A=minecraft:podzol[snowy=false]  D=minecraft:dirt
   466,85,152  A=minecraft:podzol[snowy=false]  D=minecraft:dirt
   466,88,152  A=minecraft:fern  D=minecraft:air
   466,85,153  A=minecraft:podzol[snowy=false]  D=minecraft:dirt
   466,85,154  A=minecraft:podzol[snowy=false]  D=minecraft:dirt
   466,85,155  A=minecraft:podzol[snowy=false]  D=minecraft:dirt
   466,85,156  A=minecraft:podzol[snowy=false]  D=minecraft:dirt
   467,85,153  A=minecraft:podzol[snowy=false]  D=minecraft:dirt
   467,85,154  A=minecraft:podzol[snowy=false]  D=minecraft:dirt
   475,84,176  A=minecraft:air  D=minecraft:fern
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  D=minecraft:air
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  D=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=84 A=552 D=553, y=88 A=376 D=375, y=97 A=55 D=53, y=138 A=39 D=38, y=139 A=8 D=7
jungle: 2 differing positions (50625 blocks compared)
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  D=minecraft:air
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  D=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=114 A=48 D=47, y=115 A=6 D=5
```
Log check, WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:
```
[09:14:01] [ForkJoinPool-1-worker-4/WARN]: Mod totw_modded uses the version fabric-1.20.1-1.0.8 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
[09:14:57] [Server thread/WARN]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
```
`grep -c 'replacementBlock "' logs/latest.log` = 1. Crash reports: none. Server stopped with /stop, exit code 0.

## Case E: Forge-written file with trailing comment

Expected: same as C  
Result: **PASS**

Config file used (`config/totw_modded-common.toml`, only non-comment lines shown):
```toml
waystones = false
replacementBlock = "minecraft:lodestone" # test
```

Commands and outputs (server console via RCON, fresh world, seed 12345):
```
> /forceload add 104 104 216 216
Marked [6, 6] chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded

> /forceload add 424 104 536 216
Marked [26, 6] chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded

> /forceload add 744 104 856 216
Marked [46, 6] chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /execute if block 158 112 158 waystones:waystone
Test failed

> /execute if block 158 112 158 minecraft:air
Test failed

> /execute if block 158 112 158 minecraft:lodestone
Test passed

> /execute if block 158 112 158 minecraft:oak_door[half=lower]
Test failed

> /execute if block 158 113 158 waystones:waystone
Test failed

> /execute if block 158 113 158 minecraft:air
Test passed

> /execute if block 158 113 158 minecraft:oak_door[half=upper]
Test failed

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 476 138 164 waystones:sandy_waystone
Test failed

> /execute if block 476 138 164 minecraft:air
Test failed

> /execute if block 476 138 164 minecraft:lodestone
Test passed

> /execute if block 476 138 164 minecraft:oak_door[half=lower]
Test failed

> /execute if block 476 139 164 waystones:sandy_waystone
Test failed

> /execute if block 476 139 164 minecraft:air
Test passed

> /execute if block 476 139 164 minecraft:oak_door[half=upper]
Test failed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 797 114 163 waystones:mossy_waystone
Test failed

> /execute if block 797 114 163 minecraft:air
Test failed

> /execute if block 797 114 163 minecraft:lodestone
Test passed

> /execute if block 797 114 163 minecraft:oak_door[half=lower]
Test failed

> /execute if block 797 115 163 waystones:mossy_waystone
Test failed

> /execute if block 797 115 163 minecraft:air
Test passed

> /execute if block 797 115 163 minecraft:oak_door[half=upper]
Test failed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /datapack list enabled
There are 2 data pack(s) enabled: [vanilla (built-in)], [fabric (Fabric mod)]

> /stop
Stopping the server
```
Region-file scan, spots found (all blocks within 40 of each tower start):
```
regular blocks scanned: 2519424
   154 112 158 minecraft:chest[facing=east,type=single,waterlogged=false]
   158 112 158 minecraft:lodestone
   180 47 169 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 170 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 173 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 48 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 49 169 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   180 49 170 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   181 47 168 minecraft:chest[facing=south,type=single,waterlogged=true]
desert blocks scanned: 2519424
   476 138 164 minecraft:lodestone
   476 138 168 minecraft:chest[facing=north,type=single,waterlogged=false]
jungle blocks scanned: 2519424
   797 114 163 minecraft:lodestone
   797 114 167 minecraft:chest[facing=north,type=single,waterlogged=false]
   823 -29 160 minecraft:chest[facing=east,type=single,waterlogged=false]
   828 -29 157 minecraft:chest[facing=south,type=single,waterlogged=false]
```
Comparison with case A (x/z +-12 around the waystone, y from -60 to +20; non-air count per layer):
```
regular: 45 differing positions (50625 blocks compared)
   147,52,169  A=minecraft:water[level=0]  E=minecraft:kelp_plant
   147,53,169  A=minecraft:water[level=0]  E=minecraft:kelp_plant
   147,54,169  A=minecraft:water[level=0]  E=minecraft:kelp_plant
   147,55,169  A=minecraft:water[level=0]  E=minecraft:kelp_plant
   147,56,169  A=minecraft:water[level=0]  E=minecraft:kelp_plant
   147,57,169  A=minecraft:water[level=0]  E=minecraft:kelp_plant
   147,58,169  A=minecraft:water[level=0]  E=minecraft:kelp[age=21]
   150,52,160  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   150,53,160  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   150,54,160  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   150,55,160  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   150,56,160  A=minecraft:kelp[age=21]  E=minecraft:water[level=0]
   150,52,167  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   150,53,167  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   150,54,167  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   150,55,167  A=minecraft:kelp[age=21]  E=minecraft:water[level=0]
   151,52,164  A=minecraft:water[level=0]  E=minecraft:kelp_plant
   151,53,164  A=minecraft:water[level=0]  E=minecraft:kelp_plant
   151,54,164  A=minecraft:water[level=0]  E=minecraft:kelp_plant
   151,55,164  A=minecraft:water[level=0]  E=minecraft:kelp_plant
   151,56,164  A=minecraft:water[level=0]  E=minecraft:kelp_plant
   151,57,164  A=minecraft:water[level=0]  E=minecraft:kelp[age=21]
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  E=minecraft:lodestone
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  E=minecraft:air
   158,52,164  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   158,53,164  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   158,54,164  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   158,55,164  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   158,56,164  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   158,57,164  A=minecraft:kelp[age=23]  E=minecraft:water[level=0]
   158,52,165  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   158,53,165  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   158,54,165  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   158,55,165  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   158,56,165  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   158,57,165  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   158,58,165  A=minecraft:kelp[age=22]  E=minecraft:water[level=0]
   159,52,162  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   159,53,162  A=minecraft:kelp[age=21]  E=minecraft:water[level=0]
   162,52,169  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   162,53,169  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   162,54,169  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   162,55,169  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   162,56,169  A=minecraft:kelp_plant  E=minecraft:water[level=0]
   162,57,169  A=minecraft:kelp[age=20]  E=minecraft:water[level=0]
   non-air per layer: 68 layers compared, layers that differ: y=113 A=5 E=4
desert: 34 differing positions (50625 blocks compared)
   464,85,152  A=minecraft:podzol[snowy=false]  E=minecraft:dirt
   464,97,152  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  E=minecraft:air
   464,85,153  A=minecraft:podzol[snowy=false]  E=minecraft:dirt
   464,97,153  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  E=minecraft:air
   464,85,154  A=minecraft:podzol[snowy=false]  E=minecraft:dirt
   465,85,152  A=minecraft:podzol[snowy=false]  E=minecraft:dirt
   465,85,153  A=minecraft:podzol[snowy=false]  E=minecraft:dirt
   465,85,154  A=minecraft:podzol[snowy=false]  E=minecraft:dirt
   465,85,155  A=minecraft:podzol[snowy=false]  E=minecraft:dirt
   466,85,152  A=minecraft:podzol[snowy=false]  E=minecraft:dirt
   466,88,152  A=minecraft:fern  E=minecraft:air
   466,85,153  A=minecraft:podzol[snowy=false]  E=minecraft:dirt
   466,85,154  A=minecraft:podzol[snowy=false]  E=minecraft:dirt
   466,85,155  A=minecraft:podzol[snowy=false]  E=minecraft:dirt
   466,85,156  A=minecraft:podzol[snowy=false]  E=minecraft:dirt
   467,85,153  A=minecraft:podzol[snowy=false]  E=minecraft:dirt
   467,85,154  A=minecraft:podzol[snowy=false]  E=minecraft:dirt
   475,84,176  A=minecraft:air  E=minecraft:fern
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  E=minecraft:lodestone
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  E=minecraft:air
   477,94,156  A=minecraft:fern  E=minecraft:air
   477,87,170  A=minecraft:fern  E=minecraft:air
   479,87,169  A=minecraft:fern  E=minecraft:air
   480,87,170  A=minecraft:air  E=minecraft:fern
   480,87,172  A=minecraft:fern  E=minecraft:air
   481,87,168  A=minecraft:fern  E=minecraft:air
   482,87,166  A=minecraft:air  E=minecraft:fern
   482,87,172  A=minecraft:fern  E=minecraft:air
   484,87,170  A=minecraft:fern  E=minecraft:air
   485,87,170  A=minecraft:air  E=minecraft:fern
   486,88,167  A=minecraft:grass  E=minecraft:air
   487,87,170  A=minecraft:air  E=minecraft:fern
   487,86,175  A=minecraft:air  E=minecraft:fern
   488,87,173  A=minecraft:air  E=minecraft:fern
   non-air per layer: 68 layers compared, layers that differ: y=84 A=552 E=553, y=86 A=438 E=439, y=87 A=330 E=329, y=88 A=376 E=374, y=94 A=141 E=140, y=97 A=55 E=53, y=139 A=8 E=7
jungle: 2 differing positions (50625 blocks compared)
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  E=minecraft:lodestone
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  E=minecraft:air
   non-air per layer: 68 layers compared, layers that differ: y=115 A=6 E=5
```
Log check, WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:
```
[09:15:23] [ForkJoinPool-1-worker-4/WARN]: Mod totw_modded uses the version fabric-1.20.1-1.0.8 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
`grep -c 'replacementBlock "' logs/latest.log` = 0. Crash reports: none. Server stopped with /stop, exit code 0.

## Case F: default config + no-waystones datapack

Expected: waystone spots air (datapack wins)  
Result: **PASS**

Config file used (`config/totw_modded-common.toml`, only non-comment lines shown):
```toml
waystones = true
replacementBlock = "minecraft:air"
```
Datapack in world/datapacks: `no-waystones-1.20.1.zip`

Commands and outputs (server console via RCON, fresh world, seed 12345):
```
> /forceload add 104 104 216 216
Marked [6, 6] chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded

> /forceload add 424 104 536 216
Marked [26, 6] chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded

> /forceload add 744 104 856 216
Marked [46, 6] chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /execute if block 158 112 158 waystones:waystone
Test failed

> /execute if block 158 112 158 minecraft:air
Test passed

> /execute if block 158 112 158 minecraft:lodestone
Test failed

> /execute if block 158 112 158 minecraft:oak_door[half=lower]
Test failed

> /execute if block 158 113 158 waystones:waystone
Test failed

> /execute if block 158 113 158 minecraft:air
Test passed

> /execute if block 158 113 158 minecraft:oak_door[half=upper]
Test failed

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 476 138 164 waystones:sandy_waystone
Test failed

> /execute if block 476 138 164 minecraft:air
Test passed

> /execute if block 476 138 164 minecraft:lodestone
Test failed

> /execute if block 476 138 164 minecraft:oak_door[half=lower]
Test failed

> /execute if block 476 139 164 waystones:sandy_waystone
Test failed

> /execute if block 476 139 164 minecraft:air
Test passed

> /execute if block 476 139 164 minecraft:oak_door[half=upper]
Test failed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 797 114 163 waystones:mossy_waystone
Test failed

> /execute if block 797 114 163 minecraft:air
Test passed

> /execute if block 797 114 163 minecraft:lodestone
Test failed

> /execute if block 797 114 163 minecraft:oak_door[half=lower]
Test failed

> /execute if block 797 115 163 waystones:mossy_waystone
Test failed

> /execute if block 797 115 163 minecraft:air
Test passed

> /execute if block 797 115 163 minecraft:oak_door[half=upper]
Test failed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /datapack list enabled
There are 3 data pack(s) enabled: [vanilla (built-in)], [fabric (Fabric mod)], [file/no-waystones-1.20.1.zip (world)]

> /stop
Stopping the server
```
Region-file scan, spots found (all blocks within 40 of each tower start):
```
regular blocks scanned: 2519424
   154 112 158 minecraft:chest[facing=east,type=single,waterlogged=false]
   180 47 169 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 170 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 173 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 48 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 49 169 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   180 49 170 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   181 47 168 minecraft:chest[facing=south,type=single,waterlogged=true]
desert blocks scanned: 2519424
   476 138 168 minecraft:chest[facing=north,type=single,waterlogged=false]
jungle blocks scanned: 2519424
   797 114 167 minecraft:chest[facing=north,type=single,waterlogged=false]
   823 -29 160 minecraft:chest[facing=east,type=single,waterlogged=false]
   828 -29 157 minecraft:chest[facing=south,type=single,waterlogged=false]
```
Comparison with case A (x/z +-12 around the waystone, y from -60 to +20; non-air count per layer):
```
regular: 52 differing positions (50625 blocks compared)
   147,52,169  A=minecraft:water[level=0]  F=minecraft:kelp_plant
   147,53,169  A=minecraft:water[level=0]  F=minecraft:kelp_plant
   147,54,169  A=minecraft:water[level=0]  F=minecraft:kelp_plant
   147,55,169  A=minecraft:water[level=0]  F=minecraft:kelp_plant
   147,56,169  A=minecraft:water[level=0]  F=minecraft:kelp_plant
   147,57,169  A=minecraft:water[level=0]  F=minecraft:kelp_plant
   147,58,169  A=minecraft:water[level=0]  F=minecraft:kelp[age=21]
   149,52,148  A=minecraft:water[level=0]  F=minecraft:kelp_plant
   149,53,148  A=minecraft:water[level=0]  F=minecraft:kelp_plant
   149,54,148  A=minecraft:water[level=0]  F=minecraft:kelp_plant
   149,55,148  A=minecraft:water[level=0]  F=minecraft:kelp_plant
   149,56,148  A=minecraft:water[level=0]  F=minecraft:kelp[age=20]
   150,52,160  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   150,53,160  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   150,54,160  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   150,55,160  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   150,56,160  A=minecraft:kelp[age=21]  F=minecraft:water[level=0]
   150,52,167  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   150,53,167  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   150,54,167  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   150,55,167  A=minecraft:kelp[age=21]  F=minecraft:water[level=0]
   151,52,164  A=minecraft:water[level=0]  F=minecraft:kelp_plant
   151,53,164  A=minecraft:water[level=0]  F=minecraft:kelp_plant
   151,54,164  A=minecraft:water[level=0]  F=minecraft:kelp_plant
   151,55,164  A=minecraft:water[level=0]  F=minecraft:kelp_plant
   151,56,164  A=minecraft:water[level=0]  F=minecraft:kelp_plant
   151,57,164  A=minecraft:water[level=0]  F=minecraft:kelp[age=21]
   157,52,156  A=minecraft:water[level=0]  F=minecraft:kelp_plant
   157,53,156  A=minecraft:water[level=0]  F=minecraft:kelp[age=22]
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  F=minecraft:air
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  F=minecraft:air
   158,52,164  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   158,53,164  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   158,54,164  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   158,55,164  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   158,56,164  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   158,57,164  A=minecraft:kelp[age=23]  F=minecraft:water[level=0]
   158,52,165  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   158,53,165  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   158,54,165  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   158,55,165  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   158,56,165  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   158,57,165  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   158,58,165  A=minecraft:kelp[age=22]  F=minecraft:water[level=0]
   159,52,162  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   159,53,162  A=minecraft:kelp[age=21]  F=minecraft:water[level=0]
   162,52,169  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   162,53,169  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   162,54,169  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   162,55,169  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   162,56,169  A=minecraft:kelp_plant  F=minecraft:water[level=0]
   162,57,169  A=minecraft:kelp[age=20]  F=minecraft:water[level=0]
   non-air per layer: 68 layers compared, layers that differ: y=112 A=36 F=35, y=113 A=5 F=4
desert: 145 differing positions (50625 blocks compared)
   464,85,152  A=minecraft:podzol[snowy=false]  F=minecraft:dirt
   464,97,152  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   464,85,153  A=minecraft:podzol[snowy=false]  F=minecraft:dirt
   464,97,153  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   464,85,154  A=minecraft:podzol[snowy=false]  F=minecraft:dirt
   465,85,152  A=minecraft:podzol[snowy=false]  F=minecraft:dirt
   465,85,153  A=minecraft:podzol[snowy=false]  F=minecraft:dirt
   465,85,154  A=minecraft:podzol[snowy=false]  F=minecraft:dirt
   465,85,155  A=minecraft:podzol[snowy=false]  F=minecraft:dirt
   466,85,152  A=minecraft:podzol[snowy=false]  F=minecraft:dirt
   466,88,152  A=minecraft:fern  F=minecraft:air
   466,85,153  A=minecraft:podzol[snowy=false]  F=minecraft:dirt
   466,85,154  A=minecraft:podzol[snowy=false]  F=minecraft:dirt
   466,85,155  A=minecraft:podzol[snowy=false]  F=minecraft:dirt
   466,85,156  A=minecraft:podzol[snowy=false]  F=minecraft:dirt
   467,85,153  A=minecraft:podzol[snowy=false]  F=minecraft:dirt
   467,85,154  A=minecraft:podzol[snowy=false]  F=minecraft:dirt
   471,87,154  A=minecraft:coal_ore  F=minecraft:stone
   471,87,155  A=minecraft:coal_ore  F=minecraft:stone
   472,87,153  A=minecraft:coal_ore  F=minecraft:stone
   472,88,153  A=minecraft:coal_ore  F=minecraft:stone
   472,87,154  A=minecraft:coal_ore  F=minecraft:stone
   472,88,154  A=minecraft:coal_ore  F=minecraft:stone
   472,87,155  A=minecraft:coal_ore  F=minecraft:stone
   472,88,155  A=minecraft:coal_ore  F=minecraft:stone
   472,87,156  A=minecraft:coal_ore  F=minecraft:stone
   472,88,156  A=minecraft:coal_ore  F=minecraft:stone
   472,85,173  A=minecraft:air  F=minecraft:fern
   473,85,152  A=minecraft:stone  F=minecraft:coal_ore
   473,86,152  A=minecraft:stone  F=minecraft:coal_ore
   473,88,154  A=minecraft:coal_ore  F=minecraft:stone
   474,85,152  A=minecraft:stone  F=minecraft:coal_ore
   474,86,152  A=minecraft:stone  F=minecraft:coal_ore
   474,87,152  A=minecraft:stone  F=minecraft:coal_ore
   474,86,153  A=minecraft:stone  F=minecraft:coal_ore
   474,88,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   474,90,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   474,88,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   474,90,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   474,88,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   474,90,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   475,86,152  A=minecraft:stone  F=minecraft:coal_ore
   475,86,153  A=minecraft:stone  F=minecraft:coal_ore
   475,87,153  A=minecraft:stone  F=minecraft:coal_ore
   475,86,154  A=minecraft:stone  F=minecraft:coal_ore
   475,87,154  A=minecraft:stone  F=minecraft:coal_ore
   475,87,168  A=minecraft:fern  F=minecraft:air
   475,88,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   475,90,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   475,88,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   475,90,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   475,87,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   475,88,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   475,89,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   475,90,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   475,91,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   475,93,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   475,88,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   475,90,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   475,88,176  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   475,90,176  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   476,86,153  A=minecraft:stone  F=minecraft:coal_ore
   476,86,154  A=minecraft:stone  F=minecraft:coal_ore
   476,87,154  A=minecraft:stone  F=minecraft:coal_ore
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  F=minecraft:air
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  F=minecraft:air
   476,88,172  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   476,90,172  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   476,87,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   476,88,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   476,89,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   476,90,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   476,91,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   476,93,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   476,85,174  A=minecraft:spruce_log[axis=y]  F=minecraft:air
   476,86,174  A=minecraft:spruce_log[axis=y]  F=minecraft:air
   476,87,174  A=minecraft:spruce_log[axis=y]  F=minecraft:air
   476,88,174  A=minecraft:spruce_log[axis=y]  F=minecraft:spruce_leaves[distance=5,persistent=false,waterlogged=false]
   476,89,174  A=minecraft:spruce_log[axis=y]  F=minecraft:air
   476,90,174  A=minecraft:spruce_log[axis=y]  F=minecraft:air
   476,91,174  A=minecraft:spruce_log[axis=y]  F=minecraft:air
   476,92,174  A=minecraft:spruce_log[axis=y]  F=minecraft:air
   476,93,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   476,94,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   476,87,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   476,88,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   476,89,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   476,90,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   476,91,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   476,93,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   476,88,176  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   476,90,176  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   477,90,172  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   477,88,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   477,89,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   477,90,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   477,91,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   477,86,174  A=minecraft:air  F=minecraft:grass
   477,87,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   477,88,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   477,89,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   477,90,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   477,91,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   477,93,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   477,88,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=5,persistent=false,waterlogged=false]
   477,90,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   477,88,176  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   477,90,176  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   478,90,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   478,88,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   478,89,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   478,90,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   478,91,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   478,88,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   478,90,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   479,87,167  A=minecraft:grass  F=minecraft:air
   480,96,160  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   480,96,161  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   480,96,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   480,85,174  A=minecraft:coarse_dirt  F=minecraft:podzol[snowy=false]
   480,86,174  A=minecraft:fern  F=minecraft:air
   481,96,159  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   481,96,160  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   481,96,161  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   481,96,162  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   481,96,163  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   481,87,167  A=minecraft:fern  F=minecraft:air
   482,96,159  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   482,96,160  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   482,96,162  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   482,96,163  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   482,87,172  A=minecraft:fern  F=minecraft:air
   483,96,160  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   483,96,161  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   483,96,162  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   483,96,163  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   484,96,160  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   484,96,161  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   484,91,162  A=minecraft:air  F=minecraft:fern
   484,96,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
   484,87,170  A=minecraft:fern  F=minecraft:air
   485,90,163  A=minecraft:air  F=minecraft:grass
   487,88,166  A=minecraft:air  F=minecraft:fern
   487,87,170  A=minecraft:air  F=minecraft:fern
   488,89,165  A=minecraft:air  F=minecraft:fern
   non-air per layer: 68 layers compared, layers that differ: y=86 A=438 F=437, y=87 A=330 F=321, y=88 A=376 F=365, y=89 A=284 F=280, y=90 A=293 F=273, y=91 A=248 F=244, y=92 A=193 F=192, y=93 A=168 F=163, y=94 A=141 F=140, y=97 A=55 F=53, y=138 A=39 F=38, y=139 A=8 F=7
jungle: 310 differing positions (50625 blocks compared)
   785,70,171  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   785,71,171  A=minecraft:air  F=minecraft:snow[layers=1]
   785,67,172  A=minecraft:snow[layers=1]  F=minecraft:air
   785,69,172  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,70,172  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,71,172  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,73,172  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   785,74,172  A=minecraft:air  F=minecraft:snow[layers=1]
   785,67,173  A=minecraft:snow_block  F=minecraft:dirt
   785,68,173  A=minecraft:air  F=minecraft:spruce_log[axis=y]
   785,69,173  A=minecraft:air  F=minecraft:spruce_log[axis=y]
   785,70,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:spruce_log[axis=y]
   785,71,173  A=minecraft:air  F=minecraft:spruce_log[axis=y]
   785,72,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:spruce_log[axis=y]
   785,73,173  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,74,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:snow[layers=1]
   785,75,173  A=minecraft:snow[layers=1]  F=minecraft:air
   785,69,174  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,70,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,71,174  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,72,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   785,73,174  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   785,74,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:snow[layers=1]
   785,75,174  A=minecraft:snow[layers=1]  F=minecraft:air
   785,70,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   785,71,175  A=minecraft:air  F=minecraft:snow[layers=1]
   785,72,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   785,74,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   785,75,175  A=minecraft:snow[layers=1]  F=minecraft:air
   786,66,171  A=minecraft:snow[layers=1]  F=minecraft:air
   786,70,171  A=minecraft:air  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   786,71,171  A=minecraft:air  F=minecraft:snow[layers=1]
   786,70,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   786,71,172  A=minecraft:air  F=minecraft:snow[layers=1]
   786,72,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   786,74,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   786,75,172  A=minecraft:snow[layers=1]  F=minecraft:air
   786,69,173  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   786,70,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   786,71,173  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   786,72,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   786,73,173  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   786,74,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:snow[layers=1]
   786,75,173  A=minecraft:snow[layers=1]  F=minecraft:air
   786,70,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   786,71,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:snow[layers=1]
   786,72,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   786,73,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   786,74,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   786,75,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   786,77,174  A=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]  F=minecraft:air
   786,78,174  A=minecraft:snow[layers=1]  F=minecraft:air
   786,70,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   786,71,175  A=minecraft:air  F=minecraft:snow[layers=1]
   786,72,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   786,74,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   786,75,175  A=minecraft:snow[layers=1]  F=minecraft:air
   787,70,172  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   787,71,172  A=minecraft:air  F=minecraft:snow[layers=1]
   787,72,172  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   787,74,172  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   787,75,172  A=minecraft:snow[layers=1]  F=minecraft:air
   787,70,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   787,71,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:snow[layers=1]
   787,72,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   787,73,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   787,74,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   787,75,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   787,77,173  A=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]  F=minecraft:air
   787,78,173  A=minecraft:snow[layers=1]  F=minecraft:air
   787,67,174  A=minecraft:dirt  F=minecraft:snow_block
   787,68,174  A=minecraft:spruce_log[axis=y]  F=minecraft:air
   787,69,174  A=minecraft:spruce_log[axis=y]  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   787,70,174  A=minecraft:spruce_log[axis=y]  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   787,71,174  A=minecraft:spruce_log[axis=y]  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   787,72,174  A=minecraft:spruce_log[axis=y]  F=minecraft:air
   787,73,174  A=minecraft:spruce_log[axis=y]  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   787,74,174  A=minecraft:spruce_log[axis=y]  F=minecraft:snow[layers=1]
   787,75,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   787,76,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   787,77,174  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   787,78,174  A=minecraft:snow[layers=1]  F=minecraft:air
   787,70,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   787,71,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:snow[layers=1]
   787,72,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   787,73,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   787,74,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   787,75,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   787,77,175  A=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]  F=minecraft:air
   787,78,175  A=minecraft:snow[layers=1]  F=minecraft:air
   788,70,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   788,71,172  A=minecraft:air  F=minecraft:snow[layers=1]
   788,72,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   788,74,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   788,75,172  A=minecraft:snow[layers=1]  F=minecraft:air
   788,69,173  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,70,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,71,173  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,72,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   788,73,173  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   788,74,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:snow[layers=1]
   788,75,173  A=minecraft:snow[layers=1]  F=minecraft:air
   788,67,174  A=minecraft:snow_block  F=minecraft:dirt
   788,68,174  A=minecraft:air  F=minecraft:spruce_log[axis=y]
   788,69,174  A=minecraft:air  F=minecraft:spruce_log[axis=y]
   788,70,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:spruce_log[axis=y]
   788,71,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:spruce_log[axis=y]
   788,72,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:spruce_log[axis=y]
   788,74,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   788,75,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:snow[layers=1]
   788,77,174  A=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]  F=minecraft:air
   788,78,174  A=minecraft:snow[layers=1]  F=minecraft:air
   788,69,175  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,70,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,71,175  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,72,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   788,73,175  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   788,74,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:snow[layers=1]
   788,75,175  A=minecraft:snow[layers=1]  F=minecraft:air
   789,69,172  A=minecraft:snow[layers=1]  F=minecraft:air
   789,70,172  A=minecraft:air  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   789,71,172  A=minecraft:air  F=minecraft:snow[layers=1]
   789,70,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   789,71,173  A=minecraft:air  F=minecraft:snow[layers=1]
   789,72,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   789,74,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   789,75,173  A=minecraft:snow[layers=1]  F=minecraft:air
   789,69,174  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   789,70,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   789,71,174  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   789,72,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   789,73,174  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   789,74,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:snow[layers=1]
   789,75,174  A=minecraft:snow[layers=1]  F=minecraft:air
   789,70,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   789,71,175  A=minecraft:air  F=minecraft:snow[layers=1]
   789,72,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   789,74,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   789,75,175  A=minecraft:snow[layers=1]  F=minecraft:air
   790,69,173  A=minecraft:snow[layers=1]  F=minecraft:air
   790,70,173  A=minecraft:air  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   790,71,173  A=minecraft:air  F=minecraft:snow[layers=1]
   790,69,174  A=minecraft:snow[layers=1]  F=minecraft:air
   790,70,174  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   790,71,174  A=minecraft:air  F=minecraft:snow[layers=1]
   790,68,175  A=minecraft:snow[layers=1]  F=minecraft:air
   790,70,175  A=minecraft:air  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   790,71,175  A=minecraft:air  F=minecraft:snow[layers=1]
   791,62,163  A=minecraft:water[level=0]  F=minecraft:ice
   791,65,163  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   791,67,163  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   791,69,163  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   791,70,163  A=minecraft:snow[layers=1]  F=minecraft:air
   791,62,164  A=minecraft:water[level=0]  F=minecraft:ice
   791,65,164  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   791,67,164  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   791,69,164  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   791,70,164  A=minecraft:snow[layers=1]  F=minecraft:air
   791,62,165  A=minecraft:water[level=0]  F=minecraft:ice
   791,65,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   791,67,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   791,69,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   791,70,165  A=minecraft:snow[layers=1]  F=minecraft:air
   792,65,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   792,67,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   792,69,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   792,70,162  A=minecraft:snow[layers=1]  F=minecraft:air
   792,63,163  A=minecraft:air  F=minecraft:snow[layers=1]
   792,65,163  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   792,67,163  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   792,69,163  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   792,70,163  A=minecraft:snow[layers=1]  F=minecraft:air
   792,63,164  A=minecraft:air  F=minecraft:snow[layers=1]
   792,65,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   792,66,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   792,67,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   792,68,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   792,69,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   792,70,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   792,72,164  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   792,73,164  A=minecraft:snow[layers=1]  F=minecraft:air
   792,63,165  A=minecraft:air  F=minecraft:snow[layers=1]
   792,65,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   792,67,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   792,69,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   792,70,165  A=minecraft:snow[layers=1]  F=minecraft:air
   792,64,166  A=minecraft:air  F=minecraft:snow[layers=1]
   792,65,166  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   792,67,166  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   792,69,166  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   792,70,166  A=minecraft:snow[layers=1]  F=minecraft:air
   793,65,162  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   793,67,162  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   793,69,162  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   793,70,162  A=minecraft:snow[layers=1]  F=minecraft:air
   793,64,163  A=minecraft:air  F=minecraft:snow[layers=1]
   793,65,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   793,66,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   793,67,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   793,68,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   793,69,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   793,70,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   793,72,163  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   793,73,163  A=minecraft:snow[layers=1]  F=minecraft:air
   793,63,164  A=minecraft:dirt  F=minecraft:snow_block
   793,64,164  A=minecraft:spruce_log[axis=y]  F=minecraft:snow[layers=1]
   793,65,164  A=minecraft:spruce_log[axis=y]  F=minecraft:air
   793,66,164  A=minecraft:spruce_log[axis=y]  F=minecraft:air
   793,67,164  A=minecraft:spruce_log[axis=y]  F=minecraft:air
   793,68,164  A=minecraft:spruce_log[axis=y]  F=minecraft:air
   793,69,164  A=minecraft:spruce_log[axis=y]  F=minecraft:air
   793,70,164  A=minecraft:spruce_log[axis=y]  F=minecraft:air
   793,71,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   793,72,164  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   793,73,164  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   793,74,164  A=minecraft:snow[layers=1]  F=minecraft:air
   793,64,165  A=minecraft:air  F=minecraft:snow[layers=1]
   793,65,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   793,66,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   793,67,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   793,68,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   793,69,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   793,70,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   793,72,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   793,73,165  A=minecraft:snow[layers=1]  F=minecraft:air
   793,65,166  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:snow[layers=1]
   793,67,166  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   793,69,166  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   793,70,166  A=minecraft:snow[layers=1]  F=minecraft:air
   794,64,162  A=minecraft:air  F=minecraft:snow[layers=1]
   794,65,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   794,67,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   794,69,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   794,70,162  A=minecraft:snow[layers=1]  F=minecraft:air
   794,64,163  A=minecraft:air  F=minecraft:snow[layers=1]
   794,69,163  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   794,70,163  A=minecraft:snow[layers=1]  F=minecraft:air
   794,64,164  A=minecraft:air  F=minecraft:snow[layers=1]
   794,65,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   794,66,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   794,67,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   794,68,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   794,69,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   794,70,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  F=minecraft:air
   794,72,164  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   794,73,164  A=minecraft:snow[layers=1]  F=minecraft:air
   794,64,165  A=minecraft:air  F=minecraft:snow[layers=1]
   794,65,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   794,67,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   794,69,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   794,70,165  A=minecraft:snow[layers=1]  F=minecraft:air
   794,66,166  A=minecraft:air  F=minecraft:snow[layers=1]
   794,67,166  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   794,69,166  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   794,70,166  A=minecraft:snow[layers=1]  F=minecraft:air
   795,62,163  A=minecraft:air  F=minecraft:snow[layers=1]
   795,61,164  A=minecraft:air  F=minecraft:snow[layers=1]
   795,65,164  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  F=minecraft:air
   795,65,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:snow[layers=1]
   795,67,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   795,69,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  F=minecraft:air
   795,70,165  A=minecraft:snow[layers=1]  F=minecraft:air
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  F=minecraft:air
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  F=minecraft:air
   798,74,160  A=minecraft:air  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   798,75,160  A=minecraft:air  F=minecraft:snow[layers=1]
   798,74,161  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   798,75,162  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   799,74,160  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   799,75,160  A=minecraft:air  F=minecraft:snow[layers=1]
   799,73,161  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   799,74,161  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   799,75,161  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   799,76,161  A=minecraft:air  F=minecraft:snow[layers=1]
   799,64,162  A=minecraft:snow_block  F=minecraft:dirt
   799,65,162  A=minecraft:snow[layers=1]  F=minecraft:spruce_log[axis=y]
   799,68,162  A=minecraft:air  F=minecraft:spruce_log[axis=y]
   799,69,162  A=minecraft:air  F=minecraft:spruce_log[axis=y]
   799,70,162  A=minecraft:air  F=minecraft:spruce_log[axis=y]
   799,71,162  A=minecraft:air  F=minecraft:spruce_log[axis=y]
   799,72,162  A=minecraft:air  F=minecraft:spruce_log[axis=y]
   799,73,162  A=minecraft:air  F=minecraft:spruce_log[axis=y]
   799,74,162  A=minecraft:air  F=minecraft:spruce_log[axis=y]
   799,75,162  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   799,76,162  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   799,77,162  A=minecraft:air  F=minecraft:snow[layers=1]
   799,66,164  A=minecraft:snow[layers=1]  F=minecraft:air
   799,74,164  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   799,75,164  A=minecraft:air  F=minecraft:snow[layers=1]
   800,74,160  A=minecraft:air  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   800,75,160  A=minecraft:air  F=minecraft:snow[layers=1]
   800,74,161  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   800,75,161  A=minecraft:air  F=minecraft:snow[layers=1]
   800,73,162  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   800,74,162  A=minecraft:air  F=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   800,75,162  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   800,76,162  A=minecraft:air  F=minecraft:snow[layers=1]
   800,66,163  A=minecraft:snow[layers=1]  F=minecraft:air
   800,74,163  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   800,75,163  A=minecraft:air  F=minecraft:snow[layers=1]
   800,66,164  A=minecraft:snow[layers=1]  F=minecraft:air
   800,74,164  A=minecraft:air  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   800,75,164  A=minecraft:air  F=minecraft:snow[layers=1]
   801,74,161  A=minecraft:air  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   801,75,161  A=minecraft:air  F=minecraft:snow[layers=1]
   801,74,162  A=minecraft:air  F=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   801,75,162  A=minecraft:air  F=minecraft:snow[layers=1]
   801,66,163  A=minecraft:snow[layers=1]  F=minecraft:air
   801,74,163  A=minecraft:air  F=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   801,75,163  A=minecraft:air  F=minecraft:snow[layers=1]
   non-air per layer: 68 layers compared, layers that differ: y=61 A=621 F=622, y=62 A=618 F=619, y=63 A=545 F=548, y=64 A=531 F=538, y=65 A=531 F=515, y=66 A=495 F=486, y=67 A=471 F=452, y=68 A=413 F=409, y=69 A=382 F=369, y=70 A=333 F=322, y=71 A=236 F=256, y=72 A=167 F=147, y=73 A=113 F=115, y=74 A=82 F=86, y=75 A=132 F=129, y=76 A=144 F=146, y=77 A=133 F=129, y=78 A=150 F=145, y=114 A=48 F=47, y=115 A=6 F=5
```
Log check, WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:
```
[09:16:52] [ForkJoinPool-1-worker-4/WARN]: Mod totw_modded uses the version fabric-1.20.1-1.0.8 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
`grep -c 'replacementBlock "' logs/latest.log` = 0. Crash reports: none. Server stopped with /stop, exit code 0.

## Case G: waystones = false, replacementBlock = "minecraft:oak_door"

Expected: report lower/upper and facing  
Result: **PASS**

Config file used (`config/totw_modded-common.toml`, only non-comment lines shown):
```toml
waystones = false
replacementBlock = "minecraft:oak_door"
```

Commands and outputs (server console via RCON, fresh world, seed 12345):
```
> /forceload add 104 104 216 216
Marked [6, 6] chunks in minecraft:overworld from [6, 6] to [13, 13] to be force loaded

> /forceload add 424 104 536 216
Marked [26, 6] chunks in minecraft:overworld from [26, 6] to [33, 13] to be force loaded

> /forceload add 744 104 856 216
Marked [46, 6] chunks in minecraft:overworld from [46, 6] to [53, 13] to be force loaded

> /place structure totw_modded:regular 160 100 160
Generated structure "totw_modded:regular" at 160, 100, 160

> /place structure totw_modded:desert 480 100 160
Generated structure "totw_modded:desert" at 480, 100, 160

> /place structure totw_modded:jungle 800 100 160
Generated structure "totw_modded:jungle" at 800, 100, 160

> /save-all flush
Saving the game (this may take a moment!)Saved the game

> /execute if block 158 112 158 waystones:waystone
Test failed

> /execute if block 158 112 158 minecraft:air
Test failed

> /execute if block 158 112 158 minecraft:lodestone
Test failed

> /execute if block 158 112 158 minecraft:oak_door[half=lower]
Test passed

> /execute if block 158 113 158 waystones:waystone
Test failed

> /execute if block 158 113 158 minecraft:air
Test failed

> /execute if block 158 113 158 minecraft:oak_door[half=upper]
Test passed

> /execute if block 154 112 158 minecraft:chest
Test passed

> /execute if block 476 138 164 waystones:sandy_waystone
Test failed

> /execute if block 476 138 164 minecraft:air
Test failed

> /execute if block 476 138 164 minecraft:lodestone
Test failed

> /execute if block 476 138 164 minecraft:oak_door[half=lower]
Test passed

> /execute if block 476 139 164 waystones:sandy_waystone
Test failed

> /execute if block 476 139 164 minecraft:air
Test failed

> /execute if block 476 139 164 minecraft:oak_door[half=upper]
Test passed

> /execute if block 476 138 168 minecraft:chest
Test passed

> /execute if block 797 114 163 waystones:mossy_waystone
Test failed

> /execute if block 797 114 163 minecraft:air
Test failed

> /execute if block 797 114 163 minecraft:lodestone
Test failed

> /execute if block 797 114 163 minecraft:oak_door[half=lower]
Test passed

> /execute if block 797 115 163 waystones:mossy_waystone
Test failed

> /execute if block 797 115 163 minecraft:air
Test failed

> /execute if block 797 115 163 minecraft:oak_door[half=upper]
Test passed

> /execute if block 797 114 167 minecraft:chest
Test passed

> /datapack list enabled
There are 2 data pack(s) enabled: [vanilla (built-in)], [fabric (Fabric mod)]

> /stop
Stopping the server
```
Region-file scan, spots found (all blocks within 40 of each tower start):
```
regular blocks scanned: 2519424
   154 112 158 minecraft:chest[facing=east,type=single,waterlogged=false]
   158 112 158 minecraft:oak_door[facing=east,half=lower,hinge=left,open=false,powered=false]
   158 113 158 minecraft:oak_door[facing=east,half=upper,hinge=left,open=false,powered=false]
   180 47 169 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 170 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 47 173 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 48 172 minecraft:dark_oak_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=true]
   180 49 169 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   180 49 170 minecraft:dark_oak_trapdoor[facing=east,half=top,open=true,powered=false,waterlogged=true]
   181 47 168 minecraft:chest[facing=south,type=single,waterlogged=true]
desert blocks scanned: 2519424
   476 138 164 minecraft:oak_door[facing=south,half=lower,hinge=left,open=false,powered=false]
   476 138 168 minecraft:chest[facing=north,type=single,waterlogged=false]
   476 139 164 minecraft:oak_door[facing=south,half=upper,hinge=left,open=false,powered=false]
jungle blocks scanned: 2519424
   797 114 163 minecraft:oak_door[facing=north,half=lower,hinge=left,open=false,powered=false]
   797 114 167 minecraft:chest[facing=north,type=single,waterlogged=false]
   797 115 163 minecraft:oak_door[facing=north,half=upper,hinge=left,open=false,powered=false]
   823 -29 160 minecraft:chest[facing=east,type=single,waterlogged=false]
   828 -29 157 minecraft:chest[facing=south,type=single,waterlogged=false]
```
Comparison with case A (x/z +-12 around the waystone, y from -60 to +20; non-air count per layer):
```
regular: 45 differing positions (50625 blocks compared)
   147,52,169  A=minecraft:water[level=0]  G=minecraft:kelp_plant
   147,53,169  A=minecraft:water[level=0]  G=minecraft:kelp_plant
   147,54,169  A=minecraft:water[level=0]  G=minecraft:kelp_plant
   147,55,169  A=minecraft:water[level=0]  G=minecraft:kelp_plant
   147,56,169  A=minecraft:water[level=0]  G=minecraft:kelp_plant
   147,57,169  A=minecraft:water[level=0]  G=minecraft:kelp_plant
   147,58,169  A=minecraft:water[level=0]  G=minecraft:kelp[age=21]
   150,52,160  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   150,53,160  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   150,54,160  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   150,55,160  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   150,56,160  A=minecraft:kelp[age=21]  G=minecraft:water[level=0]
   150,52,167  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   150,53,167  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   150,54,167  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   150,55,167  A=minecraft:kelp[age=21]  G=minecraft:water[level=0]
   151,52,164  A=minecraft:water[level=0]  G=minecraft:kelp_plant
   151,53,164  A=minecraft:water[level=0]  G=minecraft:kelp_plant
   151,54,164  A=minecraft:water[level=0]  G=minecraft:kelp_plant
   151,55,164  A=minecraft:water[level=0]  G=minecraft:kelp_plant
   151,56,164  A=minecraft:water[level=0]  G=minecraft:kelp_plant
   151,57,164  A=minecraft:water[level=0]  G=minecraft:kelp[age=21]
   158,112,158  A=waystones:waystone[facing=east,half=lower,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=east,half=lower,hinge=left,open=false,powered=false]
   158,113,158  A=waystones:waystone[facing=east,half=upper,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=east,half=upper,hinge=left,open=false,powered=false]
   158,52,164  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   158,53,164  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   158,54,164  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   158,55,164  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   158,56,164  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   158,57,164  A=minecraft:kelp[age=23]  G=minecraft:water[level=0]
   158,52,165  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   158,53,165  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   158,54,165  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   158,55,165  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   158,56,165  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   158,57,165  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   158,58,165  A=minecraft:kelp[age=22]  G=minecraft:water[level=0]
   159,52,162  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   159,53,162  A=minecraft:kelp[age=21]  G=minecraft:water[level=0]
   162,52,169  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   162,53,169  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   162,54,169  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   162,55,169  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   162,56,169  A=minecraft:kelp_plant  G=minecraft:water[level=0]
   162,57,169  A=minecraft:kelp[age=20]  G=minecraft:water[level=0]
   non-air per layer: 68 layers compared, layers that differ: none
desert: 20 differing positions (50625 blocks compared)
   464,85,152  A=minecraft:podzol[snowy=false]  G=minecraft:dirt
   464,97,152  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   464,85,153  A=minecraft:podzol[snowy=false]  G=minecraft:dirt
   464,97,153  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   464,85,154  A=minecraft:podzol[snowy=false]  G=minecraft:dirt
   465,85,152  A=minecraft:podzol[snowy=false]  G=minecraft:dirt
   465,85,153  A=minecraft:podzol[snowy=false]  G=minecraft:dirt
   465,85,154  A=minecraft:podzol[snowy=false]  G=minecraft:dirt
   465,85,155  A=minecraft:podzol[snowy=false]  G=minecraft:dirt
   466,85,152  A=minecraft:podzol[snowy=false]  G=minecraft:dirt
   466,88,152  A=minecraft:fern  G=minecraft:air
   466,85,153  A=minecraft:podzol[snowy=false]  G=minecraft:dirt
   466,85,154  A=minecraft:podzol[snowy=false]  G=minecraft:dirt
   466,85,155  A=minecraft:podzol[snowy=false]  G=minecraft:dirt
   466,85,156  A=minecraft:podzol[snowy=false]  G=minecraft:dirt
   467,85,153  A=minecraft:podzol[snowy=false]  G=minecraft:dirt
   467,85,154  A=minecraft:podzol[snowy=false]  G=minecraft:dirt
   475,84,176  A=minecraft:air  G=minecraft:fern
   476,138,164  A=waystones:sandy_waystone[facing=south,half=lower,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=south,half=lower,hinge=left,open=false,powered=false]
   476,139,164  A=waystones:sandy_waystone[facing=south,half=upper,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=south,half=upper,hinge=left,open=false,powered=false]
   non-air per layer: 68 layers compared, layers that differ: y=84 A=552 G=553, y=88 A=376 G=375, y=97 A=55 G=53
jungle: 310 differing positions (50625 blocks compared)
   785,70,171  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   785,71,171  A=minecraft:air  G=minecraft:snow[layers=1]
   785,67,172  A=minecraft:snow[layers=1]  G=minecraft:air
   785,69,172  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,70,172  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,71,172  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,73,172  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   785,74,172  A=minecraft:air  G=minecraft:snow[layers=1]
   785,67,173  A=minecraft:snow_block  G=minecraft:dirt
   785,68,173  A=minecraft:air  G=minecraft:spruce_log[axis=y]
   785,69,173  A=minecraft:air  G=minecraft:spruce_log[axis=y]
   785,70,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:spruce_log[axis=y]
   785,71,173  A=minecraft:air  G=minecraft:spruce_log[axis=y]
   785,72,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:spruce_log[axis=y]
   785,73,173  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,74,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:snow[layers=1]
   785,75,173  A=minecraft:snow[layers=1]  G=minecraft:air
   785,69,174  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,70,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,71,174  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   785,72,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   785,73,174  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   785,74,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:snow[layers=1]
   785,75,174  A=minecraft:snow[layers=1]  G=minecraft:air
   785,70,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   785,71,175  A=minecraft:air  G=minecraft:snow[layers=1]
   785,72,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   785,74,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   785,75,175  A=minecraft:snow[layers=1]  G=minecraft:air
   786,66,171  A=minecraft:snow[layers=1]  G=minecraft:air
   786,70,171  A=minecraft:air  G=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   786,71,171  A=minecraft:air  G=minecraft:snow[layers=1]
   786,70,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   786,71,172  A=minecraft:air  G=minecraft:snow[layers=1]
   786,72,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   786,74,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   786,75,172  A=minecraft:snow[layers=1]  G=minecraft:air
   786,69,173  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   786,70,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   786,71,173  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   786,72,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   786,73,173  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   786,74,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:snow[layers=1]
   786,75,173  A=minecraft:snow[layers=1]  G=minecraft:air
   786,70,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   786,71,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:snow[layers=1]
   786,72,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   786,73,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   786,74,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   786,75,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   786,77,174  A=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]  G=minecraft:air
   786,78,174  A=minecraft:snow[layers=1]  G=minecraft:air
   786,70,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   786,71,175  A=minecraft:air  G=minecraft:snow[layers=1]
   786,72,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   786,74,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   786,75,175  A=minecraft:snow[layers=1]  G=minecraft:air
   787,70,172  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   787,71,172  A=minecraft:air  G=minecraft:snow[layers=1]
   787,72,172  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   787,74,172  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   787,75,172  A=minecraft:snow[layers=1]  G=minecraft:air
   787,70,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   787,71,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:snow[layers=1]
   787,72,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   787,73,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   787,74,173  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   787,75,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   787,77,173  A=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]  G=minecraft:air
   787,78,173  A=minecraft:snow[layers=1]  G=minecraft:air
   787,67,174  A=minecraft:dirt  G=minecraft:snow_block
   787,68,174  A=minecraft:spruce_log[axis=y]  G=minecraft:air
   787,69,174  A=minecraft:spruce_log[axis=y]  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   787,70,174  A=minecraft:spruce_log[axis=y]  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   787,71,174  A=minecraft:spruce_log[axis=y]  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   787,72,174  A=minecraft:spruce_log[axis=y]  G=minecraft:air
   787,73,174  A=minecraft:spruce_log[axis=y]  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   787,74,174  A=minecraft:spruce_log[axis=y]  G=minecraft:snow[layers=1]
   787,75,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   787,76,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   787,77,174  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   787,78,174  A=minecraft:snow[layers=1]  G=minecraft:air
   787,70,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   787,71,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:snow[layers=1]
   787,72,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   787,73,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   787,74,175  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   787,75,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   787,77,175  A=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]  G=minecraft:air
   787,78,175  A=minecraft:snow[layers=1]  G=minecraft:air
   788,70,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   788,71,172  A=minecraft:air  G=minecraft:snow[layers=1]
   788,72,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   788,74,172  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   788,75,172  A=minecraft:snow[layers=1]  G=minecraft:air
   788,69,173  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,70,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,71,173  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,72,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   788,73,173  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   788,74,173  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:snow[layers=1]
   788,75,173  A=minecraft:snow[layers=1]  G=minecraft:air
   788,67,174  A=minecraft:snow_block  G=minecraft:dirt
   788,68,174  A=minecraft:air  G=minecraft:spruce_log[axis=y]
   788,69,174  A=minecraft:air  G=minecraft:spruce_log[axis=y]
   788,70,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:spruce_log[axis=y]
   788,71,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:spruce_log[axis=y]
   788,72,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:spruce_log[axis=y]
   788,74,174  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   788,75,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:snow[layers=1]
   788,77,174  A=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]  G=minecraft:air
   788,78,174  A=minecraft:snow[layers=1]  G=minecraft:air
   788,69,175  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,70,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,71,175  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   788,72,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   788,73,175  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   788,74,175  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:snow[layers=1]
   788,75,175  A=minecraft:snow[layers=1]  G=minecraft:air
   789,69,172  A=minecraft:snow[layers=1]  G=minecraft:air
   789,70,172  A=minecraft:air  G=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   789,71,172  A=minecraft:air  G=minecraft:snow[layers=1]
   789,70,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   789,71,173  A=minecraft:air  G=minecraft:snow[layers=1]
   789,72,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   789,74,173  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   789,75,173  A=minecraft:snow[layers=1]  G=minecraft:air
   789,69,174  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   789,70,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   789,71,174  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   789,72,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   789,73,174  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   789,74,174  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:snow[layers=1]
   789,75,174  A=minecraft:snow[layers=1]  G=minecraft:air
   789,70,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   789,71,175  A=minecraft:air  G=minecraft:snow[layers=1]
   789,72,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   789,74,175  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   789,75,175  A=minecraft:snow[layers=1]  G=minecraft:air
   790,69,173  A=minecraft:snow[layers=1]  G=minecraft:air
   790,70,173  A=minecraft:air  G=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   790,71,173  A=minecraft:air  G=minecraft:snow[layers=1]
   790,69,174  A=minecraft:snow[layers=1]  G=minecraft:air
   790,70,174  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   790,71,174  A=minecraft:air  G=minecraft:snow[layers=1]
   790,68,175  A=minecraft:snow[layers=1]  G=minecraft:air
   790,70,175  A=minecraft:air  G=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   790,71,175  A=minecraft:air  G=minecraft:snow[layers=1]
   791,62,163  A=minecraft:water[level=0]  G=minecraft:ice
   791,65,163  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   791,67,163  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   791,69,163  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   791,70,163  A=minecraft:snow[layers=1]  G=minecraft:air
   791,62,164  A=minecraft:water[level=0]  G=minecraft:ice
   791,65,164  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   791,67,164  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   791,69,164  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   791,70,164  A=minecraft:snow[layers=1]  G=minecraft:air
   791,62,165  A=minecraft:water[level=0]  G=minecraft:ice
   791,65,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   791,67,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   791,69,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   791,70,165  A=minecraft:snow[layers=1]  G=minecraft:air
   792,65,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   792,67,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   792,69,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   792,70,162  A=minecraft:snow[layers=1]  G=minecraft:air
   792,63,163  A=minecraft:air  G=minecraft:snow[layers=1]
   792,65,163  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   792,67,163  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   792,69,163  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   792,70,163  A=minecraft:snow[layers=1]  G=minecraft:air
   792,63,164  A=minecraft:air  G=minecraft:snow[layers=1]
   792,65,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   792,66,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   792,67,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   792,68,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   792,69,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   792,70,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   792,72,164  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   792,73,164  A=minecraft:snow[layers=1]  G=minecraft:air
   792,63,165  A=minecraft:air  G=minecraft:snow[layers=1]
   792,65,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   792,67,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   792,69,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   792,70,165  A=minecraft:snow[layers=1]  G=minecraft:air
   792,64,166  A=minecraft:air  G=minecraft:snow[layers=1]
   792,65,166  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   792,67,166  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   792,69,166  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   792,70,166  A=minecraft:snow[layers=1]  G=minecraft:air
   793,65,162  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   793,67,162  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   793,69,162  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   793,70,162  A=minecraft:snow[layers=1]  G=minecraft:air
   793,64,163  A=minecraft:air  G=minecraft:snow[layers=1]
   793,65,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   793,66,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   793,67,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   793,68,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   793,69,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   793,70,163  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   793,72,163  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   793,73,163  A=minecraft:snow[layers=1]  G=minecraft:air
   793,63,164  A=minecraft:dirt  G=minecraft:snow_block
   793,64,164  A=minecraft:spruce_log[axis=y]  G=minecraft:snow[layers=1]
   793,65,164  A=minecraft:spruce_log[axis=y]  G=minecraft:air
   793,66,164  A=minecraft:spruce_log[axis=y]  G=minecraft:air
   793,67,164  A=minecraft:spruce_log[axis=y]  G=minecraft:air
   793,68,164  A=minecraft:spruce_log[axis=y]  G=minecraft:air
   793,69,164  A=minecraft:spruce_log[axis=y]  G=minecraft:air
   793,70,164  A=minecraft:spruce_log[axis=y]  G=minecraft:air
   793,71,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   793,72,164  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   793,73,164  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   793,74,164  A=minecraft:snow[layers=1]  G=minecraft:air
   793,64,165  A=minecraft:air  G=minecraft:snow[layers=1]
   793,65,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   793,66,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   793,67,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   793,68,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   793,69,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   793,70,165  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   793,72,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   793,73,165  A=minecraft:snow[layers=1]  G=minecraft:air
   793,65,166  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:snow[layers=1]
   793,67,166  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   793,69,166  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   793,70,166  A=minecraft:snow[layers=1]  G=minecraft:air
   794,64,162  A=minecraft:air  G=minecraft:snow[layers=1]
   794,65,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   794,67,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   794,69,162  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   794,70,162  A=minecraft:snow[layers=1]  G=minecraft:air
   794,64,163  A=minecraft:air  G=minecraft:snow[layers=1]
   794,69,163  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   794,70,163  A=minecraft:snow[layers=1]  G=minecraft:air
   794,64,164  A=minecraft:air  G=minecraft:snow[layers=1]
   794,65,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   794,66,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   794,67,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   794,68,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   794,69,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   794,70,164  A=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]  G=minecraft:air
   794,72,164  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   794,73,164  A=minecraft:snow[layers=1]  G=minecraft:air
   794,64,165  A=minecraft:air  G=minecraft:snow[layers=1]
   794,65,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   794,67,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   794,69,165  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   794,70,165  A=minecraft:snow[layers=1]  G=minecraft:air
   794,66,166  A=minecraft:air  G=minecraft:snow[layers=1]
   794,67,166  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   794,69,166  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   794,70,166  A=minecraft:snow[layers=1]  G=minecraft:air
   795,62,163  A=minecraft:air  G=minecraft:snow[layers=1]
   795,61,164  A=minecraft:air  G=minecraft:snow[layers=1]
   795,65,164  A=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]  G=minecraft:air
   795,65,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:snow[layers=1]
   795,67,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   795,69,165  A=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]  G=minecraft:air
   795,70,165  A=minecraft:snow[layers=1]  G=minecraft:air
   797,114,163  A=waystones:mossy_waystone[facing=north,half=lower,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=north,half=lower,hinge=left,open=false,powered=false]
   797,115,163  A=waystones:mossy_waystone[facing=north,half=upper,origin=village,waterlogged=false]  G=minecraft:oak_door[facing=north,half=upper,hinge=left,open=false,powered=false]
   798,74,160  A=minecraft:air  G=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   798,75,160  A=minecraft:air  G=minecraft:snow[layers=1]
   798,74,161  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   798,75,162  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   799,74,160  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   799,75,160  A=minecraft:air  G=minecraft:snow[layers=1]
   799,73,161  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   799,74,161  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   799,75,161  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   799,76,161  A=minecraft:air  G=minecraft:snow[layers=1]
   799,64,162  A=minecraft:snow_block  G=minecraft:dirt
   799,65,162  A=minecraft:snow[layers=1]  G=minecraft:spruce_log[axis=y]
   799,68,162  A=minecraft:air  G=minecraft:spruce_log[axis=y]
   799,69,162  A=minecraft:air  G=minecraft:spruce_log[axis=y]
   799,70,162  A=minecraft:air  G=minecraft:spruce_log[axis=y]
   799,71,162  A=minecraft:air  G=minecraft:spruce_log[axis=y]
   799,72,162  A=minecraft:air  G=minecraft:spruce_log[axis=y]
   799,73,162  A=minecraft:air  G=minecraft:spruce_log[axis=y]
   799,74,162  A=minecraft:air  G=minecraft:spruce_log[axis=y]
   799,75,162  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   799,76,162  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   799,77,162  A=minecraft:air  G=minecraft:snow[layers=1]
   799,66,164  A=minecraft:snow[layers=1]  G=minecraft:air
   799,74,164  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   799,75,164  A=minecraft:air  G=minecraft:snow[layers=1]
   800,74,160  A=minecraft:air  G=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   800,75,160  A=minecraft:air  G=minecraft:snow[layers=1]
   800,74,161  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   800,75,161  A=minecraft:air  G=minecraft:snow[layers=1]
   800,73,162  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   800,74,162  A=minecraft:air  G=minecraft:spruce_leaves[distance=1,persistent=false,waterlogged=false]
   800,75,162  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   800,76,162  A=minecraft:air  G=minecraft:snow[layers=1]
   800,66,163  A=minecraft:snow[layers=1]  G=minecraft:air
   800,74,163  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   800,75,163  A=minecraft:air  G=minecraft:snow[layers=1]
   800,66,164  A=minecraft:snow[layers=1]  G=minecraft:air
   800,74,164  A=minecraft:air  G=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   800,75,164  A=minecraft:air  G=minecraft:snow[layers=1]
   801,74,161  A=minecraft:air  G=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   801,75,161  A=minecraft:air  G=minecraft:snow[layers=1]
   801,74,162  A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
   801,75,162  A=minecraft:air  G=minecraft:snow[layers=1]
   801,66,163  A=minecraft:snow[layers=1]  G=minecraft:air
   801,74,163  A=minecraft:air  G=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
   801,75,163  A=minecraft:air  G=minecraft:snow[layers=1]
   non-air per layer: 68 layers compared, layers that differ: y=61 A=621 G=622, y=62 A=618 G=619, y=63 A=545 G=548, y=64 A=531 G=538, y=65 A=531 G=515, y=66 A=495 G=486, y=67 A=471 G=452, y=68 A=413 G=409, y=69 A=382 G=369, y=70 A=333 G=322, y=71 A=236 G=256, y=72 A=167 G=147, y=73 A=113 G=115, y=74 A=82 G=86, y=75 A=132 G=129, y=76 A=144 G=146, y=77 A=133 G=129, y=78 A=150 G=145
```
Log check, WARN/ERROR lines mentioning totw_modded / waystone_config / replacementBlock:
```
[09:18:13] [ForkJoinPool-1-worker-4/WARN]: Mod totw_modded uses the version fabric-1.20.1-1.0.8 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```
`grep -c 'replacementBlock "' logs/latest.log` = 0. Crash reports: none. Server stopped with /stop, exit code 0.

