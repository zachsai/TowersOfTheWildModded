# Results: TOML config for tower waystones, 26.4-fabric

- Branch: `feat/waystone-toml-26.4-fabric`, commit `00e4726372fe2b46c31669e16006a3c92f95c050`
- Base: `origin/26.4-fabric` at `d2f7ebaee51b164657a6c1efea600daff492bdf4`
- mod_version: `1.2.2` -> `1.2.3` (gradle.properties)
- Jar (unrenamed, from `./gradlew clean build --no-daemon`): `totw_modded-fabric-26.4-1.2.3.jar`, 294605 bytes, sha256 `bdf316839e197e366da84c15f76da7a865705b7f8b59d6717ebb718e54903bf0`
- Optional datapack zip: `no-waystones-26.4.zip` (sha256 `aead15b73a21035369591584ad87e17253dc22bf148679315d7e77e724a59194`), pack format `min_format/max_format [129, 0]` (Minecraft 26.4 server jar version.json: `{"resource_major": 104, "resource_minor": 0, "data_major": 129, "data_minor": 0}`)
- Test mods: totw_modded-fabric-26.4-1.2.3.jar (built), Fabric API 0.169.4+26.4 (newest Modrinth build for exactly 26.4; 0.169.4+26.4.1 is the same build number aimed at 26.4.1), Waystones 26.4.0.1+fabric-26.4 (waystones-fabric-26.4-26.4.0.1.jar) and its required Balm 26.4.0.3+fabric-26.4 (balm-fabric-26.4-26.4.0.3.jar). No stand-in needed.
- Created config: `sample-totw_modded-common.toml` (byte-identical to the NeoForge reference sample, sha256 `9e48ddb888f8d905fe296daab26dba7742dfc27ca94eb7993f33a4619e0776f6`)

## Summary

| Case | Config | Lower spot | Upper spot | Chest | Result |
|---|---|---|---|---|---|
| A | missing -> created with defaults | waystone | waystone | yes | pass |
| B | waystones=false, minecraft:air | air | air | yes | pass |
| C | waystones=false, minecraft:lodestone | lodestone | air | yes | pass |
| D | waystones=false, minecraft:not_a_real_block | air | air | yes | pass, booted, exactly 1 warning, no crash |
| E | Forge-written file, false + lodestone # test | lodestone | air | yes | pass |
| F | defaults + no-waystones datapack | air | air | yes | pass, datapack wins |
| G | waystones=false, minecraft:oak_door | oak_door lower, waystone facing | oak_door upper | yes | pass |

Every `execute if block` check printed `Test passed` in every case (full output below). Each case: 3 towers (regular, desert, jungle) = 6 waystone-spot checks + 3 chest checks = 9 checks. Waystone block-entity data is gone in every replaced case (`data get block` -> "The target block is not a block entity"). Case G doors face east/south/north, the same as each tower's waystone.

## What changed

- `TotwConfig` (new, `net.celsiusqc.totw_modded.config`): reads `config/totw_modded-common.toml` once in `onInitialize` with a small hand-written reader (blank lines, `#` comments, trailing comments outside quotes, `key = value` with any spacing, true/false, double or single quoted strings; `[section]` headers and unknown keys ignored; missing key = default; bad value = default + one warning naming the key; an existing file is never rewritten). If the file is missing it is created with the exact default text of the Forge/NeoForge file. If it cannot be read or created, one warning is logged and defaults are used. Same public methods as the reference: `keepWaystones()`, `replacementState()`, `clearCache()`.
- `replacementState()` resolves the id lazily through `BuiltInRegistries.BLOCK` on first use by the processor; unknown/invalid id -> air with the reference's exact warning. The cache is cleared on Fabric API `ServerLifecycleEvents.SERVER_STARTING`, so the warning appears once per server start (case D: exactly 1 line for 3 towers).
- `WaystoneConfigProcessor` (new): same logic as the NeoForge reference, registered with `Registry.register(BuiltInRegistries.STRUCTURE_PROCESSOR, totw_modded:waystone_config, CODEC)`.
- Data: processor list `worldgen/processor_list/waystone_swap.json`, tag `tags/block/tower_waystones.json` (same 13 optional entries as the reference), 38 template pool elements now use `totw_modded:waystone_swap`.
- `optional-datapacks/` (README + no-waystones), copied from the NeoForge reference; not in the jar.
- No new dependency: nothing added to build.gradle or fabric.mod.json, no library classes and no `META-INF/jars/` in the jar (see Build).

## API differences handled (Fabric vs the NeoForge reference)

- Loader: Fabric has no config system and Zach chose no new dependency, so `ModConfigSpec` is replaced by the small reader in `TotwConfig` (same file, keys, defaults and comment text; the default file is written from a Java text block and is byte-identical to the reference sample, see case A).
- Config load: NeoForge loads the file itself and fires `ModConfigEvent.Reloading`; here the file is read once in `onInitialize` from `FabricLoader.getInstance().getConfigDir()`. No reload listener (restart needed, as the comment already says).
- Server-start hook: NeoForge `ServerAboutToStartEvent` -> Fabric API `ServerLifecycleEvents.SERVER_STARTING` (clears the cache only; the block is resolved lazily on first use, as asked).
- Registration: NeoForge `DeferredRegister`/`DeferredHolder` -> vanilla `Registry.register(BuiltInRegistries.STRUCTURE_PROCESSOR, Identifier, MapCodec)`. Since 26.2 that registry holds the `MapCodec` directly and `StructureProcessor` is an interface; same as the reference.
- Tag key: NeoForge `BlockTags.create(...)` -> vanilla `TagKey.create(Registries.BLOCK, ...)`.
- Vanilla `StructureProcessor.processBlock(LevelReader, BlockPos, BlockPos, BlockPos, StructureBlockInfo, StructurePlaceSettings)` is the same 6-argument method the reference overrides (checked with javap on the 26.x Minecraft jar), so the processing logic is unchanged.
- `Identifier`, `BuiltInRegistries.BLOCK.containsKey/getValue`, `EnumProperty<Direction>` facing copy and `org.jspecify.annotations.Nullable`: same as the reference.
- Optional datapack: block states in data JSON are a plain id string (`"output_state": "minecraft:air"`), as in the 26.3/26.4 NeoForge references; pack.mcmeta uses `min_format/max_format [129, 0]` read from the server jar's version.json.

## License

Confirm only (already done on this branch). `git diff origin/26.4-fabric HEAD -- LICENSE CREDITS.md` is empty: LICENSE is the All Rights Reserved text of origin/26.4-fabric:LICENSE, CREDITS.md (Towers of the Wild: Reworked MIT notice) is present, and fabric.mod.json already has `"license": "All Rights Reserved"` (see the jar listing). No LICENSE.txt / LICENSE.md exists. Before = after: All Rights Reserved.

## Changed files

```
 gradle.properties                                               |   2 +-
 optional-datapacks/README.md                                    |  28 ++++++
 .../data/totw_modded/worldgen/processor_list/waystone_swap.json |  22 ++++
 optional-datapacks/no-waystones/pack.mcmeta                     |   7 ++
 .../java/net/celsiusqc/totw_modded/TowersOfTheWildModded.java   |  15 ++-
 src/main/java/net/celsiusqc/totw_modded/config/TotwConfig.java  | 150 ++++++++++++++++++++++++++++
 .../celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.java | 112 +++++++++++++++++++++
 .../resources/data/totw_modded/tags/block/tower_waystones.json  |  57 +++++++++++
 .../data/totw_modded/worldgen/processor_list/waystone_swap.json |   7 ++
 .../worldgen/template_pool/aether/aether_skyroot_1.json         |   2 +-
 .../worldgen/template_pool/aether/aether_skyroot_2.json         |   2 +-
 .../totw_modded/worldgen/template_pool/badlands/bottom.json     |   2 +-
 .../data/totw_modded/worldgen/template_pool/badlands/top.json   |   2 +-
 .../totw_modded/worldgen/template_pool/derelict/bottom.json     |   2 +-
 .../data/totw_modded/worldgen/template_pool/derelict/top.json   |   2 +-
 .../worldgen/template_pool/derelict_grass/bottom.json           |   2 +-
 .../totw_modded/worldgen/template_pool/derelict_grass/top.json  |   2 +-
 .../data/totw_modded/worldgen/template_pool/desert/bottom.json  |   2 +-
 .../data/totw_modded/worldgen/template_pool/desert/top.json     |   2 +-
 .../data/totw_modded/worldgen/template_pool/end/bottom.json     |   2 +-
 .../data/totw_modded/worldgen/template_pool/end/top.json        |   2 +-
 .../totw_modded/worldgen/template_pool/everbright/bottom.json   |   2 +-
 .../data/totw_modded/worldgen/template_pool/everbright/top.json |   2 +-
 .../totw_modded/worldgen/template_pool/everdawn/bottom.json     |   2 +-
 .../data/totw_modded/worldgen/template_pool/everdawn/top.json   |   2 +-
 .../data/totw_modded/worldgen/template_pool/glacio/bottom.json  |   2 +-
 .../data/totw_modded/worldgen/template_pool/ice/bottom.json     |   2 +-
 .../data/totw_modded/worldgen/template_pool/ice/top.json        |   2 +-
 .../data/totw_modded/worldgen/template_pool/jungle/bottom.json  |   2 +-
 .../data/totw_modded/worldgen/template_pool/jungle/top.json     |   2 +-
 .../data/totw_modded/worldgen/template_pool/mars/bottom.json    |   2 +-
 .../data/totw_modded/worldgen/template_pool/mercury/bottom.json |   2 +-
 .../data/totw_modded/worldgen/template_pool/moon/bottom.json    |   2 +-
 .../data/totw_modded/worldgen/template_pool/nether/bottom.json  |   2 +-
 .../data/totw_modded/worldgen/template_pool/ocean/bottom.json   |   2 +-
 .../data/totw_modded/worldgen/template_pool/ocean/top.json      |   2 +-
 .../totw_modded/worldgen/template_pool/ocean_warm/bottom.json   |   2 +-
 .../data/totw_modded/worldgen/template_pool/ocean_warm/top.json |   2 +-
 .../totw_modded/worldgen/template_pool/ratlantis/bottom.json    |   2 +-
 .../data/totw_modded/worldgen/template_pool/ratlantis/top.json  |   2 +-
 .../data/totw_modded/worldgen/template_pool/regular/bottom.json |   2 +-
 .../data/totw_modded/worldgen/template_pool/regular/top.json    |   2 +-
 .../totw_modded/worldgen/template_pool/tw_canopy/bottom.json    |   2 +-
 .../data/totw_modded/worldgen/template_pool/tw_canopy/top.json  |   2 +-
 .../totw_modded/worldgen/template_pool/tw_mangrove/bottom.json  |   2 +-
 .../totw_modded/worldgen/template_pool/tw_mangrove/top.json     |   2 +-
 .../data/totw_modded/worldgen/template_pool/venus/bottom.json   |   2 +-
 47 files changed, 436 insertions(+), 40 deletions(-)
```

## Template pools

- Before: 38 elements in 38 files, all `"processors": "minecraft:empty"`
- After: 38 of 38 elements use `"processors": "totw_modded:waystone_swap"`, 0 use `minecraft:empty`. No element used any other processor list.

## Build

Built with Temurin JDK 25.0.5.1+2 (the container only had Java 21 and Loom 1.20 needs Java 25 to run Gradle). Maven Central (repo.maven.apache.org / repo1.maven.org) answered HTTP 429 Too Many Requests here, so a local Gradle init script (passed with `-I`, NOT committed, nothing in the repo changed) put Google's Maven Central mirror (maven-central.storage-download.googleapis.com) in front. The jar below was rebuilt from the committed source and is byte-identical to the jar tested on the server.

```
$ ./gradlew clean build --no-daemon
> Task :clean
> Task :compileJava
> Task :processResources
> Task :classes
> Task :processIncludeJars
> Task :jar
> Task :sourcesJar
> Task :assemble
> Task :compileTestJava NO-SOURCE
> Task :processTestResources NO-SOURCE
> Task :testClasses UP-TO-DATE
> Task :test NO-SOURCE
> Task :validateAccessWidener NO-SOURCE
> Task :check UP-TO-DATE
> Task :build
BUILD SUCCESSFUL in 30s
```

```
$ ls -l build/libs
total 572
-rw-r--r-- 1 root root 287525 Dec 17 09:11 totw_modded-fabric-26.4-1.2.3-sources.jar
-rw-r--r-- 1 root root 294605 Dec 17 09:11 totw_modded-fabric-26.4-1.2.3.jar
$ stat -c '%s' totw_modded-fabric-26.4-1.2.3.jar; sha256sum totw_modded-fabric-26.4-1.2.3.jar
294605
bdf316839e197e366da84c15f76da7a865705b7f8b59d6717ebb718e54903bf0  totw_modded-fabric-26.4-1.2.3.jar
$ unzip -l totw_modded-fabric-26.4-1.2.3.jar | grep -E 'config/|worldgen/Way|processor_list|tower_waystones'
        0  1980-02-01 00:00   net/celsiusqc/totw_modded/config/
     6695  1980-02-01 00:00   net/celsiusqc/totw_modded/config/TotwConfig.class
     8454  1980-02-01 00:00   net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class
     1354  1980-02-01 00:00   data/totw_modded/tags/block/tower_waystones.json
        0  1980-02-01 00:00   data/totw_modded/worldgen/processor_list/
      110  1980-02-01 00:00   data/totw_modded/worldgen/processor_list/waystone_swap.json
$ unzip -l totw_modded-fabric-26.4-1.2.3.jar | grep -c 'template_pool/.*json'
38
$ for f in $(unzip -Z1 totw_modded-fabric-26.4-1.2.3.jar | grep 'template_pool/.*json'); do unzip -p totw_modded-fabric-26.4-1.2.3.jar $f; done | grep -o '"processors": *"[^"]*"' | sort | uniq -c
     38 "processors": "totw_modded:waystone_swap"
$ unzip -l totw_modded-fabric-26.4-1.2.3.jar | grep -ciE 'toml|nightconfig|electronwill|tomlj|jackson|cloth|forgeconfig'  # library classes
0
$ unzip -l totw_modded-fabric-26.4-1.2.3.jar | grep -c 'META-INF/jars/'  # jar-in-jar
0
$ unzip -p totw_modded-fabric-26.4-1.2.3.jar fabric.mod.json
{
	"schemaVersion": 1,
	"id": "totw_modded",
	"version": "fabric-26.4-1.2.3",
	"name": "Towers of the Wild Modded",
	"description": "Towers of the Wild for modern Minecraft, with datapack-driven tower generation across many biomes.",
	"authors": [
		"celsiusqc"
	],
	"contact": {
		"sources": "https://github.com/zachsai/TowersOfTheWildModded"
	},
	"license": "All Rights Reserved",
	"icon": "assets/totw_modded/icon.png",
	"environment": "*",
	"entrypoints": {
		"main": [
			"net.celsiusqc.totw_modded.TowersOfTheWildModded"
		]
	},
	"depends": {
		"fabricloader": ">=0.20.1",
		"minecraft": "~26.4",
		"java": ">=25",
		"fabric-api": "*"
	}
}
```


## Server setup

A real Fabric dedicated server, run from the release jar in `mods/` (not the dev classpath, not `runServer`). meta.fabricmc.net (and meta2/meta3) is blocked by this environment's network policy (HTTP 403), and the fabric-installer `server` command needs it too. So the server folder was built by hand exactly like the official launcher does: fabric-loader 0.20.1 and the libraries its own `fabric-loader-<v>.json` lists (asm 9.10.1 x5, sponge-mixin 0.17.5+mixin.0.8.7), downloaded from maven.fabricmc.net with sha256 checks, plus the official Mojang server jar (sha1 checked against Mojang's version manifest), started with `java -Dfabric.gameJarPath=server.jar -cp <loader+libs> net.fabricmc.loader.impl.launch.knot.KnotServer nogui`. Java 25 (Temurin 25.0.5.1+2). server.properties: online-mode=false, level-seed=12345, eula=true. Each case uses a fresh world `world_<case>` (level-name), same seed. Between cases the server is stopped with `stop` and config/totw_modded-common.toml is edited. Commands go through the server console; block states are also read straight from the saved region files after `save-all flush`.

mods/: totw_modded-fabric-26.4-1.2.3.jar (built), Fabric API 0.169.4+26.4 (newest Modrinth build for exactly 26.4; 0.169.4+26.4.1 is the same build number aimed at 26.4.1), Waystones 26.4.0.1+fabric-26.4 (waystones-fabric-26.4-26.4.0.1.jar) and its required Balm 26.4.0.3+fabric-26.4 (balm-fabric-26.4-26.4.0.3.jar). No stand-in needed.. All downloaded from Modrinth (sha512 checked), only into the temp test folder, never committed.

Note on attempts: the first two case-A runs crashed in my test script's region-file reader (26.x stores palette entries in the new block-state format), after the config file had been created. I moved those worlds and created files aside (both runs had created a byte-identical file) and ran A again from scratch with no config file; that clean run is the one shown. A third attempt failed to bind the port because my previous server was still running; I stopped only that PID and re-ran.

## Cases

### A. Missing config file (created, defaults) - pass

```
$ ls config/
waystones-common.toml
(no totw_modded-common.toml before the start)
```

Driver output (every console command and its output; `[driver]` lines are block states read from the saved region files):

```
[driver] started server pid 631, level-name=world_A
[driver] server ready: [09:03:42] [Server thread/INFO]: Done (4.822s)! For help, type "help"
> datapack list
  [09:03:42] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_A]'/minecraft:the_end
  [09:03:42] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_A]'/minecraft:the_nether
  [09:03:42] [Server thread/INFO]: System chat: There are 4 data pack(s) enabled: [vanilla (built-in)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]
  [09:03:42] [Server thread/INFO]: System chat: There are no more data packs available
> forceload add 112 112 208 208
> forceload add 432 112 528 208
> forceload add 752 112 848 208
  [09:03:47] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  [09:03:50] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded
> place structure totw_modded:desert 480 100 160
  [09:03:52] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded
  [09:03:52] [Server thread/INFO]: System chat: Generated structure "totw_modded:regular" at 160, 100, 160
  [09:03:52] [Server thread/INFO]: System chat: Generated structure "totw_modded:desert" at 480, 100, 160
  [09:03:53] [Server thread/WARN]: Can't keep up! Is the server overloaded? Running 9073ms or 181 ticks behind
> place structure totw_modded:jungle 800 100 160
  [09:03:56] [Server thread/INFO]: System chat: Generated structure "totw_modded:jungle" at 800, 100, 160
> save-all flush
  [09:04:00] [Server thread/INFO]: System chat: Saving the game (this may take a moment!)
  [09:04:00] [Server thread/INFO]: System chat: Saved the game
[driver] region dir: world_A/dimensions/minecraft/overworld/region
[driver] totw_modded:regular: waystone blocks [[158, 112, 158, 'waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]'], [158, 113, 158, 'waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]']]; chests [[154, 112, 158, 'minecraft:chest[facing=east,type=single,waterlogged=false]'], [181, 47, 168, 'minecraft:chest[facing=south,type=single,waterlogged=true]']]
[driver] totw_modded:desert: waystone blocks [[476, 138, 164, 'waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]'], [476, 139, 164, 'waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]']]; chests [[476, 138, 168, 'minecraft:chest']]
[driver] totw_modded:jungle: waystone blocks [[797, 114, 163, 'waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]'], [797, 115, 163, 'waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]']]; chests [[797, 114, 167, 'minecraft:chest']]
[driver] totw_modded:regular spot 158 112 158 (case A: waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]) now: waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]
[driver] totw_modded:regular spot 158 113 158 (case A: waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]) now: waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]
> execute if block 158 112 158 #totw_modded:tower_waystones
  [09:04:04] [Server thread/INFO]: System chat: Test passed
> execute if block 158 113 158 #totw_modded:tower_waystones
  [09:04:05] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:regular tower chest 154 112 158 now: minecraft:chest[facing=east,type=single,waterlogged=false]
> execute if block 154 112 158 minecraft:chest
  [09:04:07] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert spot 476 138 164 (case A: waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]) now: waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]
[driver] totw_modded:desert spot 476 139 164 (case A: waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]) now: waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]
> execute if block 476 138 164 #totw_modded:tower_waystones
  [09:04:08] [Server thread/INFO]: System chat: Test passed
> execute if block 476 139 164 #totw_modded:tower_waystones
  [09:04:10] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert tower chest 476 138 168 now: minecraft:chest
> execute if block 476 138 168 minecraft:chest
  [09:04:11] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle spot 797 114 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]) now: waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]
[driver] totw_modded:jungle spot 797 115 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]) now: waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]
> execute if block 797 114 163 #totw_modded:tower_waystones
  [09:04:13] [Server thread/INFO]: System chat: Test passed
> execute if block 797 115 163 #totw_modded:tower_waystones
  [09:04:14] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle tower chest 797 114 167 now: minecraft:chest
> execute if block 797 114 167 minecraft:chest
  [09:04:16] [Server thread/INFO]: System chat: Test passed
> data get block 158 112 158
  [09:04:17] [Server thread/INFO]: System chat: 158, 112, 158 has the following block data: {components: {}, StructurePlacement: 0b, x: 158, y: 112, Items: [], z: 158, id: "waystones:waystone", UUID: [I; -1981228739, 1227640473, -1588061203, 1198299540]}
> data get block 158 113 158
  [09:04:18] [Server thread/INFO]: System chat: 158, 113, 158 has the following block data: {components: {}, StructurePlacement: 0b, x: 158, y: 113, Items: [], z: 158, id: "waystones:waystone", UUID: [I; -1981228739, 1227640473, -1588061203, 1198299540]}
> data get block 476 138 164
  [09:04:18] [Server thread/INFO]: System chat: 476, 138, 164 has the following block data: {components: {}, StructurePlacement: 0b, x: 476, y: 138, Items: [], z: 164, id: "waystones:waystone", UUID: [I; 514865414, -410630993, -1598254174, 1095118533]}
> data get block 476 139 164
  [09:04:19] [Server thread/INFO]: System chat: 476, 139, 164 has the following block data: {components: {}, StructurePlacement: 0b, x: 476, y: 139, Items: [], z: 164, id: "waystones:waystone", UUID: [I; 514865414, -410630993, -1598254174, 1095118533]}
> data get block 797 114 163
  [09:04:19] [Server thread/INFO]: System chat: 797, 114, 163 has the following block data: {components: {}, StructurePlacement: 0b, x: 797, y: 114, Items: [], z: 163, id: "waystones:waystone", UUID: [I; -303778135, 2135639739, -1521391401, 1585858510]}
> data get block 797 115 163
  [09:04:20] [Server thread/INFO]: System chat: 797, 115, 163 has the following block data: {components: {}, StructurePlacement: 0b, x: 797, y: 115, Items: [], z: 163, id: "waystones:waystone", UUID: [I; -303778135, 2135639739, -1521391401, 1585858510]}
> stop
  [09:04:20] [Server thread/INFO]: System chat: Stopping the server
  [09:04:20] [Server thread/INFO]: Stopping server
  [09:04:20] [Server thread/INFO]: Saving players
  [09:04:20] [Server thread/INFO]: Saving worlds
  [09:04:21] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_A]'/minecraft:overworld
[driver] server exited with 0
```

```
$ cat config/totw_modded-common.toml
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
$ diff ref-sample.toml config/totw_modded-common.toml && echo IDENTICAL
IDENTICAL
$ sha256sum ref-sample.toml config/totw_modded-common.toml
9e48ddb888f8d905fe296daab26dba7742dfc27ca94eb7993f33a4619e0776f6  ref-sample.toml
9e48ddb888f8d905fe296daab26dba7742dfc27ca94eb7993f33a4619e0776f6  config/totw_modded-common.toml
$ grep -iE 'ERROR|WARN' logs/latest.log | grep -iE 'totw_modded|waystone_config|replacementBlock'
[09:03:26] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-26.4-1.2.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
(only Fabric Loader's notice that the version string "fabric-26.4-1.2.3" is not SemVer; the base branch uses the same version format, unrelated to this change. No ERROR/WARN mentions waystone_config or replacementBlock.)
```

### B. waystones = false, replacementBlock = "minecraft:air" - pass

Config used:

```
$ cat config/totw_modded-common.toml
waystones=false
replacementBlock='minecraft:air'
```

Driver output (every console command and its output; `[driver]` lines are block states read from the saved region files):

```
[driver] started server pid 760, level-name=world_B
[driver] server ready: [09:05:01] [Server thread/INFO]: Done (3.974s)! For help, type "help"
> datapack list
  [09:05:02] [Server thread/INFO]: System chat: There are 4 data pack(s) enabled: [vanilla (built-in)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]
  [09:05:02] [Server thread/INFO]: System chat: There are no more data packs available
> forceload add 112 112 208 208
> forceload add 432 112 528 208
> forceload add 752 112 848 208
  [09:05:08] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  [09:05:10] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded
  [09:05:12] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded
  [09:05:12] [Server thread/INFO]: System chat: Generated structure "totw_modded:regular" at 160, 100, 160
  [09:05:12] [Server thread/WARN]: Can't keep up! Is the server overloaded? Running 7667ms or 153 ticks behind
> place structure totw_modded:desert 480 100 160
  [09:05:13] [Server thread/INFO]: System chat: Generated structure "totw_modded:desert" at 480, 100, 160
> place structure totw_modded:jungle 800 100 160
  [09:05:17] [Server thread/INFO]: System chat: Generated structure "totw_modded:jungle" at 800, 100, 160
> save-all flush
  [09:05:21] [Server thread/INFO]: System chat: Saving the game (this may take a moment!)
  [09:05:22] [Server thread/INFO]: System chat: Saved the game
[driver] region dir: world_B/dimensions/minecraft/overworld/region
[driver] totw_modded:regular: waystone blocks []; chests [[154, 112, 158, 'minecraft:chest[facing=east,type=single,waterlogged=false]'], [181, 47, 168, 'minecraft:chest[facing=south,type=single,waterlogged=true]']]
[driver] totw_modded:desert: waystone blocks []; chests [[476, 138, 168, 'minecraft:chest']]
[driver] totw_modded:jungle: waystone blocks []; chests [[797, 114, 167, 'minecraft:chest']]
[driver] totw_modded:regular spot 158 112 158 (case A: waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:regular spot 158 113 158 (case A: waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 158 112 158 minecraft:air
  [09:05:25] [Server thread/INFO]: System chat: Test passed
> execute if block 158 113 158 minecraft:air
  [09:05:26] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:regular tower chest 154 112 158 now: minecraft:chest[facing=east,type=single,waterlogged=false]
> execute if block 154 112 158 minecraft:chest
  [09:05:28] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert spot 476 138 164 (case A: waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:desert spot 476 139 164 (case A: waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 476 138 164 minecraft:air
  [09:05:29] [Server thread/INFO]: System chat: Test passed
> execute if block 476 139 164 minecraft:air
  [09:05:31] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert tower chest 476 138 168 now: minecraft:chest
> execute if block 476 138 168 minecraft:chest
  [09:05:32] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle spot 797 114 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:jungle spot 797 115 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 797 114 163 minecraft:air
  [09:05:34] [Server thread/INFO]: System chat: Test passed
> execute if block 797 115 163 minecraft:air
  [09:05:35] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle tower chest 797 114 167 now: minecraft:chest
> execute if block 797 114 167 minecraft:chest
  [09:05:37] [Server thread/INFO]: System chat: Test passed
> data get block 158 112 158
  [09:05:38] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 158 113 158
  [09:05:39] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 138 164
  [09:05:39] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 139 164
  [09:05:40] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 114 163
  [09:05:40] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 115 163
  [09:05:41] [Server thread/INFO]: System chat: The target block is not a block entity
> stop
  [09:05:41] [Server thread/INFO]: System chat: Stopping the server
  [09:05:41] [Server thread/INFO]: Stopping server
  [09:05:41] [Server thread/INFO]: Saving players
  [09:05:41] [Server thread/INFO]: Saving worlds
  [09:05:42] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_B]'/minecraft:overworld
[driver] server exited with 0
```

Log check:

```
$ grep -iE 'ERROR|WARN' logs/latest.log | grep -iE 'totw_modded|waystone_config|replacementBlock'
[09:04:48] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-26.4-1.2.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```

### C. waystones = false, replacementBlock = "minecraft:lodestone" - pass

Config used:

```
$ cat config/totw_modded-common.toml
waystones = false
replacementBlock = "minecraft:lodestone"
```

Driver output (every console command and its output; `[driver]` lines are block states read from the saved region files):

```
[driver] started server pid 836, level-name=world_C
[driver] server ready: [09:05:59] [Server thread/INFO]: Done (4.394s)! For help, type "help"
> datapack list
  [09:06:00] [Server thread/INFO]: System chat: There are 4 data pack(s) enabled: [vanilla (built-in)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]
  [09:06:00] [Server thread/INFO]: System chat: There are no more data packs available
> forceload add 112 112 208 208
> forceload add 432 112 528 208
> forceload add 752 112 848 208
  [09:06:05] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  [09:06:08] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded
  [09:06:10] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded
  [09:06:10] [Server thread/INFO]: System chat: Generated structure "totw_modded:regular" at 160, 100, 160
  [09:06:10] [Server thread/WARN]: Can't keep up! Is the server overloaded? Running 7762ms or 155 ticks behind
> place structure totw_modded:desert 480 100 160
  [09:06:11] [Server thread/INFO]: System chat: Generated structure "totw_modded:desert" at 480, 100, 160
> place structure totw_modded:jungle 800 100 160
  [09:06:15] [Server thread/INFO]: System chat: Generated structure "totw_modded:jungle" at 800, 100, 160
> save-all flush
  [09:06:19] [Server thread/INFO]: System chat: Saving the game (this may take a moment!)
  [09:06:19] [Server thread/INFO]: System chat: Saved the game
[driver] region dir: world_C/dimensions/minecraft/overworld/region
[driver] totw_modded:regular: waystone blocks []; chests [[154, 112, 158, 'minecraft:chest[facing=east,type=single,waterlogged=false]'], [181, 47, 168, 'minecraft:chest[facing=south,type=single,waterlogged=true]']]
[driver] totw_modded:desert: waystone blocks []; chests [[476, 138, 168, 'minecraft:chest']]
[driver] totw_modded:jungle: waystone blocks []; chests [[797, 114, 167, 'minecraft:chest']]
[driver] totw_modded:regular spot 158 112 158 (case A: waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:lodestone
[driver] totw_modded:regular spot 158 113 158 (case A: waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 158 112 158 minecraft:lodestone
  [09:06:22] [Server thread/INFO]: System chat: Test passed
> execute if block 158 113 158 minecraft:air
  [09:06:24] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:regular tower chest 154 112 158 now: minecraft:chest[facing=east,type=single,waterlogged=false]
> execute if block 154 112 158 minecraft:chest
  [09:06:25] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert spot 476 138 164 (case A: waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:lodestone
[driver] totw_modded:desert spot 476 139 164 (case A: waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 476 138 164 minecraft:lodestone
  [09:06:27] [Server thread/INFO]: System chat: Test passed
> execute if block 476 139 164 minecraft:air
  [09:06:28] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert tower chest 476 138 168 now: minecraft:chest
> execute if block 476 138 168 minecraft:chest
  [09:06:30] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle spot 797 114 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:lodestone
[driver] totw_modded:jungle spot 797 115 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 797 114 163 minecraft:lodestone
  [09:06:31] [Server thread/INFO]: System chat: Test passed
> execute if block 797 115 163 minecraft:air
  [09:06:33] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle tower chest 797 114 167 now: minecraft:chest
> execute if block 797 114 167 minecraft:chest
  [09:06:34] [Server thread/INFO]: System chat: Test passed
> data get block 158 112 158
  [09:06:36] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 158 113 158
  [09:06:36] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 138 164
  [09:06:37] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 139 164
  [09:06:37] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 114 163
  [09:06:38] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 115 163
  [09:06:38] [Server thread/INFO]: System chat: The target block is not a block entity
> stop
  [09:06:39] [Server thread/INFO]: System chat: Stopping the server
  [09:06:39] [Server thread/INFO]: Stopping server
  [09:06:39] [Server thread/INFO]: Saving players
  [09:06:39] [Server thread/INFO]: Saving worlds
  [09:06:39] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_C]'/minecraft:overworld
[driver] server exited with 0
```

Log check:

```
$ grep -iE 'ERROR|WARN' logs/latest.log | grep -iE 'totw_modded|waystone_config|replacementBlock'
[09:05:46] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-26.4-1.2.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```

### D. waystones = false, replacementBlock = "minecraft:not_a_real_block" - pass

Config used:

```
$ cat config/totw_modded-common.toml
[general]
waystones = false

replacementBlock = "minecraft:not_a_real_block"
```

Driver output (every console command and its output; `[driver]` lines are block states read from the saved region files):

```
[driver] started server pid 915, level-name=world_D
[driver] server ready: [09:06:58] [Server thread/INFO]: Done (4.064s)! For help, type "help"
> datapack list
  [09:06:58] [Server thread/INFO]: System chat: There are 4 data pack(s) enabled: [vanilla (built-in)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]
  [09:06:58] [Server thread/INFO]: System chat: There are no more data packs available
> forceload add 112 112 208 208
> forceload add 432 112 528 208
> forceload add 752 112 848 208
  [09:07:04] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  [09:07:07] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded
> place structure totw_modded:desert 480 100 160
  [09:07:10] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded
  [09:07:10] [Server thread/WARN]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
  [09:07:10] [Server thread/INFO]: System chat: Generated structure "totw_modded:regular" at 160, 100, 160
  [09:07:10] [Server thread/INFO]: System chat: Generated structure "totw_modded:desert" at 480, 100, 160
  [09:07:10] [Server thread/WARN]: Can't keep up! Is the server overloaded? Running 9341ms or 186 ticks behind
> place structure totw_modded:jungle 800 100 160
  [09:07:13] [Server thread/INFO]: System chat: Generated structure "totw_modded:jungle" at 800, 100, 160
> save-all flush
  [09:07:17] [Server thread/INFO]: System chat: Saving the game (this may take a moment!)
  [09:07:18] [Server thread/INFO]: System chat: Saved the game
[driver] region dir: world_D/dimensions/minecraft/overworld/region
[driver] totw_modded:regular: waystone blocks []; chests [[154, 112, 158, 'minecraft:chest[facing=east,type=single,waterlogged=false]'], [181, 47, 168, 'minecraft:chest[facing=south,type=single,waterlogged=true]']]
[driver] totw_modded:desert: waystone blocks []; chests [[476, 138, 168, 'minecraft:chest']]
[driver] totw_modded:jungle: waystone blocks []; chests [[797, 114, 167, 'minecraft:chest']]
[driver] totw_modded:regular spot 158 112 158 (case A: waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:regular spot 158 113 158 (case A: waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 158 112 158 minecraft:air
  [09:07:21] [Server thread/INFO]: System chat: Test passed
> execute if block 158 113 158 minecraft:air
  [09:07:23] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:regular tower chest 154 112 158 now: minecraft:chest[facing=east,type=single,waterlogged=false]
> execute if block 154 112 158 minecraft:chest
  [09:07:24] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert spot 476 138 164 (case A: waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:desert spot 476 139 164 (case A: waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 476 138 164 minecraft:air
  [09:07:26] [Server thread/INFO]: System chat: Test passed
> execute if block 476 139 164 minecraft:air
  [09:07:27] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert tower chest 476 138 168 now: minecraft:chest
> execute if block 476 138 168 minecraft:chest
  [09:07:29] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle spot 797 114 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:jungle spot 797 115 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 797 114 163 minecraft:air
  [09:07:30] [Server thread/INFO]: System chat: Test passed
> execute if block 797 115 163 minecraft:air
  [09:07:32] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle tower chest 797 114 167 now: minecraft:chest
> execute if block 797 114 167 minecraft:chest
  [09:07:33] [Server thread/INFO]: System chat: Test passed
> data get block 158 112 158
  [09:07:35] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 158 113 158
  [09:07:35] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 138 164
  [09:07:36] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 139 164
  [09:07:36] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 114 163
  [09:07:37] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 115 163
  [09:07:37] [Server thread/INFO]: System chat: The target block is not a block entity
> stop
  [09:07:38] [Server thread/INFO]: System chat: Stopping the server
  [09:07:38] [Server thread/INFO]: Stopping server
  [09:07:38] [Server thread/INFO]: Saving players
  [09:07:38] [Server thread/INFO]: Saving worlds
  [09:07:38] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_D]'/minecraft:overworld
[driver] server exited with 0
```

Log check:

```
$ grep -iE 'ERROR|WARN' logs/latest.log | grep -iE 'totw_modded|waystone_config|replacementBlock'
[09:06:43] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-26.4-1.2.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
[09:07:10] [Server thread/WARN]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
$ grep -c 'replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.' logs/latest.log
1
$ diff ref-sample.toml config/totw_modded-common.toml
5c5
< waystones = true
---
> waystones = false
15c15
< replacementBlock = "minecraft:air"
---
> replacementBlock = "minecraft:lodestone" # test
```

```
$ grep -c 'replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.' logs/latest.log
1
```

### E. Forge-written file, edited (waystones = false, lodestone with a trailing comment) - pass

Config used:

```
$ cat config/totw_modded-common.toml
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
replacementBlock = "minecraft:lodestone" # test
```

```
$ diff ref-sample.toml config/totw_modded-common.toml
5c5
< waystones = true
---
> waystones = false
15c15
< replacementBlock = "minecraft:air"
---
> replacementBlock = "minecraft:lodestone" # test
```

Driver output (every console command and its output; `[driver]` lines are block states read from the saved region files):

```
[driver] started server pid 995, level-name=world_E
[driver] server ready: [09:07:57] [Server thread/INFO]: Done (4.143s)! For help, type "help"
> datapack list
  [09:07:57] [Server thread/INFO]: System chat: There are 4 data pack(s) enabled: [vanilla (built-in)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]
  [09:07:57] [Server thread/INFO]: System chat: There are no more data packs available
> forceload add 112 112 208 208
> forceload add 432 112 528 208
> forceload add 752 112 848 208
> place structure totw_modded:regular 160 100 160
  [09:08:05] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded
  [09:08:08] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded
> place structure totw_modded:desert 480 100 160
  [09:08:10] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded
  [09:08:10] [Server thread/INFO]: System chat: Generated structure "totw_modded:regular" at 160, 100, 160
  [09:08:10] [Server thread/INFO]: System chat: Generated structure "totw_modded:desert" at 480, 100, 160
  [09:08:10] [Server thread/WARN]: Can't keep up! Is the server overloaded? Running 10060ms or 201 ticks behind
> place structure totw_modded:jungle 800 100 160
  [09:08:13] [Server thread/INFO]: System chat: Generated structure "totw_modded:jungle" at 800, 100, 160
> save-all flush
  [09:08:17] [Server thread/INFO]: System chat: Saving the game (this may take a moment!)
  [09:08:17] [Server thread/INFO]: System chat: Saved the game
[driver] region dir: world_E/dimensions/minecraft/overworld/region
[driver] totw_modded:regular: waystone blocks []; chests [[154, 112, 158, 'minecraft:chest[facing=east,type=single,waterlogged=false]'], [181, 47, 168, 'minecraft:chest[facing=south,type=single,waterlogged=true]']]
[driver] totw_modded:desert: waystone blocks []; chests [[476, 138, 168, 'minecraft:chest']]
[driver] totw_modded:jungle: waystone blocks []; chests [[797, 114, 167, 'minecraft:chest']]
[driver] totw_modded:regular spot 158 112 158 (case A: waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:lodestone
[driver] totw_modded:regular spot 158 113 158 (case A: waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 158 112 158 minecraft:lodestone
  [09:08:20] [Server thread/INFO]: System chat: Test passed
> execute if block 158 113 158 minecraft:air
  [09:08:22] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:regular tower chest 154 112 158 now: minecraft:chest[facing=east,type=single,waterlogged=false]
> execute if block 154 112 158 minecraft:chest
  [09:08:23] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert spot 476 138 164 (case A: waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:lodestone
[driver] totw_modded:desert spot 476 139 164 (case A: waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 476 138 164 minecraft:lodestone
  [09:08:25] [Server thread/INFO]: System chat: Test passed
> execute if block 476 139 164 minecraft:air
  [09:08:26] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert tower chest 476 138 168 now: minecraft:chest
> execute if block 476 138 168 minecraft:chest
  [09:08:28] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle spot 797 114 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:lodestone
[driver] totw_modded:jungle spot 797 115 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 797 114 163 minecraft:lodestone
  [09:08:29] [Server thread/INFO]: System chat: Test passed
> execute if block 797 115 163 minecraft:air
  [09:08:31] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle tower chest 797 114 167 now: minecraft:chest
> execute if block 797 114 167 minecraft:chest
  [09:08:32] [Server thread/INFO]: System chat: Test passed
> data get block 158 112 158
  [09:08:34] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 158 113 158
  [09:08:34] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 138 164
  [09:08:35] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 139 164
  [09:08:35] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 114 163
  [09:08:36] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 115 163
  [09:08:36] [Server thread/INFO]: System chat: The target block is not a block entity
> stop
  [09:08:37] [Server thread/INFO]: System chat: Stopping the server
  [09:08:37] [Server thread/INFO]: Stopping server
  [09:08:37] [Server thread/INFO]: Saving players
  [09:08:37] [Server thread/INFO]: Saving worlds
  [09:08:38] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_E]'/minecraft:overworld
[driver] server exited with 0
```

Log check:

```
$ grep -iE 'ERROR|WARN' logs/latest.log | grep -iE 'totw_modded|waystone_config|replacementBlock'
[09:07:42] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-26.4-1.2.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
$ ls world_F/datapacks
no-waystones-26.4.zip
```

### F. Default config + no-waystones datapack in world_F/datapacks - pass

Config used:

```
$ cat config/totw_modded-common.toml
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
$ ls world_F/datapacks
no-waystones-26.4.zip
```

Driver output (every console command and its output; `[driver]` lines are block states read from the saved region files):

```
[driver] started server pid 1075, level-name=world_F
[driver] server ready: [09:08:57] [Server thread/INFO]: Done (4.834s)! For help, type "help"
> datapack list
  [09:08:57] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_F]'/minecraft:the_end
  [09:08:57] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_F]'/minecraft:the_nether
  [09:08:57] [Server thread/INFO]: System chat: There are 5 data pack(s) enabled: [vanilla (built-in)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)], [file/no-waystones-26.4.zip (world)]
  [09:08:57] [Server thread/INFO]: System chat: There are no more data packs available
> forceload add 112 112 208 208
> forceload add 432 112 528 208
> forceload add 752 112 848 208
  [09:09:03] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  [09:09:07] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded
> place structure totw_modded:desert 480 100 160
  [09:09:09] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded
  [09:09:10] [Server thread/INFO]: System chat: Generated structure "totw_modded:regular" at 160, 100, 160
  [09:09:10] [Server thread/INFO]: System chat: Generated structure "totw_modded:desert" at 480, 100, 160
  [09:09:10] [Server thread/WARN]: Can't keep up! Is the server overloaded? Running 9885ms or 197 ticks behind
> place structure totw_modded:jungle 800 100 160
  [09:09:12] [Server thread/INFO]: System chat: Generated structure "totw_modded:jungle" at 800, 100, 160
> save-all flush
  [09:09:16] [Server thread/INFO]: System chat: Saving the game (this may take a moment!)
  [09:09:17] [Server thread/INFO]: System chat: Saved the game
[driver] region dir: world_F/dimensions/minecraft/overworld/region
[driver] totw_modded:regular: waystone blocks []; chests [[154, 112, 158, 'minecraft:chest[facing=east,type=single,waterlogged=false]'], [181, 47, 168, 'minecraft:chest[facing=south,type=single,waterlogged=true]']]
[driver] totw_modded:desert: waystone blocks []; chests [[476, 138, 168, 'minecraft:chest']]
[driver] totw_modded:jungle: waystone blocks []; chests [[797, 114, 167, 'minecraft:chest']]
[driver] totw_modded:regular spot 158 112 158 (case A: waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:regular spot 158 113 158 (case A: waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 158 112 158 minecraft:air
  [09:09:20] [Server thread/INFO]: System chat: Test passed
> execute if block 158 113 158 minecraft:air
  [09:09:21] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:regular tower chest 154 112 158 now: minecraft:chest[facing=east,type=single,waterlogged=false]
> execute if block 154 112 158 minecraft:chest
  [09:09:23] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert spot 476 138 164 (case A: waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:desert spot 476 139 164 (case A: waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 476 138 164 minecraft:air
  [09:09:24] [Server thread/INFO]: System chat: Test passed
> execute if block 476 139 164 minecraft:air
  [09:09:26] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert tower chest 476 138 168 now: minecraft:chest
> execute if block 476 138 168 minecraft:chest
  [09:09:27] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle spot 797 114 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:jungle spot 797 115 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 797 114 163 minecraft:air
  [09:09:29] [Server thread/INFO]: System chat: Test passed
> execute if block 797 115 163 minecraft:air
  [09:09:30] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle tower chest 797 114 167 now: minecraft:chest
> execute if block 797 114 167 minecraft:chest
  [09:09:32] [Server thread/INFO]: System chat: Test passed
> data get block 158 112 158
  [09:09:33] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 158 113 158
  [09:09:34] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 138 164
  [09:09:34] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 139 164
  [09:09:35] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 114 163
  [09:09:35] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 115 163
  [09:09:36] [Server thread/INFO]: System chat: The target block is not a block entity
> stop
  [09:09:36] [Server thread/INFO]: System chat: Stopping the server
  [09:09:36] [Server thread/INFO]: Stopping server
  [09:09:36] [Server thread/INFO]: Saving players
  [09:09:36] [Server thread/INFO]: Saving worlds
  [09:09:37] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_F]'/minecraft:overworld
[driver] server exited with 0
```

Log check:

```
$ grep -iE 'ERROR|WARN' logs/latest.log | grep -iE 'totw_modded|waystone_config|replacementBlock'
[09:08:41] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-26.4-1.2.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```

### G. waystones = false, replacementBlock = "minecraft:oak_door" - pass

Config used:

```
$ cat config/totw_modded-common.toml
waystones = false
replacementBlock = "minecraft:oak_door"
```

Driver output (every console command and its output; `[driver]` lines are block states read from the saved region files):

```
[driver] started server pid 1151, level-name=world_G
[driver] server ready: [09:09:56] [Server thread/INFO]: Done (4.452s)! For help, type "help"
> datapack list
  [09:09:57] [Server thread/INFO]: System chat: There are 4 data pack(s) enabled: [vanilla (built-in)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]
  [09:09:57] [Server thread/INFO]: System chat: There are no more data packs available
> forceload add 112 112 208 208
> forceload add 432 112 528 208
> forceload add 752 112 848 208
  [09:10:03] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  [09:10:07] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded
> place structure totw_modded:desert 480 100 160
  [09:10:10] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded
  [09:10:10] [Server thread/INFO]: System chat: Generated structure "totw_modded:regular" at 160, 100, 160
  [09:10:10] [Server thread/INFO]: System chat: Generated structure "totw_modded:desert" at 480, 100, 160
  [09:10:10] [Server thread/WARN]: Can't keep up! Is the server overloaded? Running 10153ms or 203 ticks behind
> place structure totw_modded:jungle 800 100 160
  [09:10:12] [Server thread/INFO]: System chat: Generated structure "totw_modded:jungle" at 800, 100, 160
> save-all flush
  [09:10:16] [Server thread/INFO]: System chat: Saving the game (this may take a moment!)
  [09:10:17] [Server thread/INFO]: System chat: Saved the game
[driver] region dir: world_G/dimensions/minecraft/overworld/region
[driver] totw_modded:regular: waystone blocks []; chests [[154, 112, 158, 'minecraft:chest[facing=east,type=single,waterlogged=false]'], [181, 47, 168, 'minecraft:chest[facing=south,type=single,waterlogged=true]']]
[driver] totw_modded:desert: waystone blocks []; chests [[476, 138, 168, 'minecraft:chest']]
[driver] totw_modded:jungle: waystone blocks []; chests [[797, 114, 167, 'minecraft:chest']]
[driver] totw_modded:regular spot 158 112 158 (case A: waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:oak_door[facing=east,half=lower,hinge=left,open=false,powered=false]
[driver] totw_modded:regular spot 158 113 158 (case A: waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:oak_door[facing=east,half=upper,hinge=left,open=false,powered=false]
> execute if block 158 112 158 minecraft:oak_door[half=lower]
  [09:10:20] [Server thread/INFO]: System chat: Test passed
> execute if block 158 113 158 minecraft:oak_door[half=upper]
  [09:10:21] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:regular tower chest 154 112 158 now: minecraft:chest[facing=east,type=single,waterlogged=false]
> execute if block 154 112 158 minecraft:chest
  [09:10:23] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert spot 476 138 164 (case A: waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:oak_door[facing=south,half=lower,hinge=left,open=false,powered=false]
[driver] totw_modded:desert spot 476 139 164 (case A: waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:oak_door[facing=south,half=upper,hinge=left,open=false,powered=false]
> execute if block 476 138 164 minecraft:oak_door[half=lower]
  [09:10:24] [Server thread/INFO]: System chat: Test passed
> execute if block 476 139 164 minecraft:oak_door[half=upper]
  [09:10:26] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert tower chest 476 138 168 now: minecraft:chest
> execute if block 476 138 168 minecraft:chest
  [09:10:27] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle spot 797 114 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:oak_door
[driver] totw_modded:jungle spot 797 115 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:oak_door[facing=north,half=upper,hinge=left,open=false,powered=false]
> execute if block 797 114 163 minecraft:oak_door[half=lower]
  [09:10:29] [Server thread/INFO]: System chat: Test passed
> execute if block 797 115 163 minecraft:oak_door[half=upper]
  [09:10:30] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle tower chest 797 114 167 now: minecraft:chest
> execute if block 797 114 167 minecraft:chest
  [09:10:32] [Server thread/INFO]: System chat: Test passed
> data get block 158 112 158
  [09:10:33] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 158 113 158
  [09:10:34] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 138 164
  [09:10:34] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 139 164
  [09:10:35] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 114 163
  [09:10:35] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 115 163
  [09:10:36] [Server thread/INFO]: System chat: The target block is not a block entity
> stop
  [09:10:36] [Server thread/INFO]: System chat: Stopping the server
  [09:10:37] [Server thread/INFO]: Stopping server
  [09:10:37] [Server thread/INFO]: Saving players
  [09:10:37] [Server thread/INFO]: Saving worlds
  [09:10:37] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_G]'/minecraft:overworld
[driver] server exited with 0
```

Log check:

```
$ grep -iE 'ERROR|WARN' logs/latest.log | grep -iE 'totw_modded|waystone_config|replacementBlock'
[09:09:41] [ForkJoinPool-1-worker-2/WARN]: Mod totw_modded uses the version fabric-26.4-1.2.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```

## Nothing else changed (cases B-G vs A)

Every block in a 17 x 63 x 17 box around each tower (8 blocks each side of the waystone, 50 below to 12 above) compared with case A, same seed, read from the saved region files. Only the two waystone spots differ for the regular and desert towers. Around the jungle tower a few extra vine/snow blocks differ between runs: those are random-tick growth (vines spreading, snow) during the ~30 s each server ran, not tower blocks, and they also differ between cases with the same config logic (e.g. B vs D).

```
totw_modded:regular: box [[150, 62, 150, 166, 124, 166]], 18207 block positions
  B: 2 positions differ:
     (158, 112, 158): A=waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]  B=minecraft:air
     (158, 113, 158): A=waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]  B=minecraft:air
  C: 2 positions differ:
     (158, 112, 158): A=waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]  C=minecraft:lodestone
     (158, 113, 158): A=waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]  C=minecraft:air
  D: 2 positions differ:
     (158, 112, 158): A=waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]  D=minecraft:air
     (158, 113, 158): A=waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]  D=minecraft:air
  E: 2 positions differ:
     (158, 112, 158): A=waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]  E=minecraft:lodestone
     (158, 113, 158): A=waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]  E=minecraft:air
  F: 2 positions differ:
     (158, 112, 158): A=waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]  F=minecraft:air
     (158, 113, 158): A=waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]  F=minecraft:air
  G: 2 positions differ:
     (158, 112, 158): A=waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]  G=minecraft:oak_door[facing=east,half=lower,hinge=left,open=false,powered=false]
     (158, 113, 158): A=waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]  G=minecraft:oak_door[facing=east,half=upper,hinge=left,open=false,powered=false]
totw_modded:desert: box [[468, 88, 156, 484, 150, 172]], 18207 block positions
  B: 2 positions differ:
     (476, 138, 164): A=waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]  B=minecraft:air
     (476, 139, 164): A=waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]  B=minecraft:air
  C: 2 positions differ:
     (476, 138, 164): A=waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]  C=minecraft:lodestone
     (476, 139, 164): A=waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]  C=minecraft:air
  D: 2 positions differ:
     (476, 138, 164): A=waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]  D=minecraft:air
     (476, 139, 164): A=waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]  D=minecraft:air
  E: 2 positions differ:
     (476, 138, 164): A=waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]  E=minecraft:lodestone
     (476, 139, 164): A=waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]  E=minecraft:air
  F: 2 positions differ:
     (476, 138, 164): A=waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]  F=minecraft:air
     (476, 139, 164): A=waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]  F=minecraft:air
  G: 2 positions differ:
     (476, 138, 164): A=waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]  G=minecraft:oak_door[facing=south,half=lower,hinge=left,open=false,powered=false]
     (476, 139, 164): A=waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]  G=minecraft:oak_door[facing=south,half=upper,hinge=left,open=false,powered=false]
totw_modded:jungle: box [[789, 64, 155, 805, 126, 171]], 18207 block positions
  B: 7 positions differ:
     (794, 116, 163): A=minecraft:air  B=minecraft:vine[east=true,north=false,south=false,up=false,west=false]
     (795, 106, 169): A=minecraft:air  B=minecraft:vine[east=false,north=true,south=false,up=false,west=false]
     (796, 66, 165): A=minecraft:air  B=minecraft:snow
     (796, 67, 166): A=minecraft:air  B=minecraft:snow
     (797, 114, 163): A=waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]  B=minecraft:air
     (797, 115, 163): A=waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]  B=minecraft:air
     (798, 82, 165): A=minecraft:air  B=minecraft:vine[east=false,north=true,south=false,up=false,west=false]
  C: 5 positions differ:
     (796, 66, 165): A=minecraft:air  C=minecraft:snow
     (796, 67, 166): A=minecraft:air  C=minecraft:snow
     (797, 114, 163): A=waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]  C=minecraft:lodestone
     (797, 115, 163): A=waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]  C=minecraft:air
     (803, 113, 165): A=minecraft:air  C=minecraft:vine[east=false,north=false,south=false,up=false,west=true]
  D: 4 positions differ:
     (796, 66, 165): A=minecraft:air  D=minecraft:snow
     (796, 67, 166): A=minecraft:air  D=minecraft:snow
     (797, 114, 163): A=waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]  D=minecraft:air
     (797, 115, 163): A=waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]  D=minecraft:air
  E: 4 positions differ:
     (796, 67, 166): A=minecraft:air  E=minecraft:snow
     (797, 114, 163): A=waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]  E=minecraft:lodestone
     (797, 115, 163): A=waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]  E=minecraft:air
     (800, 116, 163): A=minecraft:air  E=minecraft:vine[east=false,north=false,south=false,up=false,west=true]
  F: 3 positions differ:
     (796, 67, 166): A=minecraft:air  F=minecraft:snow
     (797, 114, 163): A=waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]  F=minecraft:air
     (797, 115, 163): A=waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]  F=minecraft:air
  G: 4 positions differ:
     (796, 66, 165): A=minecraft:air  G=minecraft:snow
     (797, 114, 163): A=waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]  G=minecraft:oak_door
     (797, 115, 163): A=waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]  G=minecraft:oak_door[facing=north,half=upper,hinge=left,open=false,powered=false]
     (799, 109, 164): A=minecraft:air  G=minecraft:vine[east=false,north=false,south=false,up=false,west=true]
```

## One-line summary

26.4-fabric: commit 00e4726372, totw_modded-fabric-26.4-1.2.3.jar, sha256 bdf316839e197e366da84c15f76da7a865705b7f8b59d6717ebb718e54903bf0; A pass, B pass, C pass, D pass, E pass, F pass, G pass
