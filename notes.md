# Results: TOML config for tower waystones, 26.3-fabric

- Branch: `feat/waystone-toml-26.3-fabric`, commit `aeecfb40cf5688c9982bc6cd07ae8a8aac8a3182`
- Base: `origin/26.3-fabric` at `4c3cd7edd9a33883ccf080079a6b62761c053840`
- mod_version: `1.2.2` -> `1.2.3` (gradle.properties)
- Jar (unrenamed, from `./gradlew clean build --no-daemon`): `totw_modded-fabric-26.3-1.2.3.jar`, 299899 bytes, sha256 `9bd74f5422b917f5ba138755954781998d714c37dba8cddc01a7187242345ef9`
- Optional datapack zip: `no-waystones-26.3.zip` (sha256 `156f2da6601b0036a13b1d173db0b5939942c5eceff1058ae15438130107a6a1`), pack format `min_format/max_format [121, 0]` (Minecraft 26.3 server jar version.json: `{"resource_major": 97, "resource_minor": 1, "data_major": 121, "data_minor": 0}`)
- Test mods: totw_modded-fabric-26.3-1.2.3.jar (built), Fabric API 0.169.4+26.3 (newest Modrinth build for 26.3), Waystones 26.3.0.4+fabric-26.3 (waystones-fabric-26.3-26.3.0.4.jar) and its required libraries Balm 26.3.0.4+fabric-26.3 (balm-fabric-26.3-26.3.0.4.jar) and Shogi 26.3.0.3+fabric-26.3 (shogi-fabric-26.3-26.3.0.3.jar). No stand-in needed.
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
- Optional datapack: block states in data JSON are a plain id string (`"output_state": "minecraft:air"`), as in the 26.3/26.4 NeoForge references; pack.mcmeta uses `min_format/max_format [121, 0]` read from the server jar's version.json.

## License

Changed (Zach's standing approval). Before: LICENSE was the Creative Commons CC0 1.0 Universal text (`Creative Commons Legal Code  CC0 1.0 Universal ...`), there was no CREDITS.md, fabric.mod.json already said `"license": "All Rights Reserved"` (conflict). After: LICENSE = exactly `git show origin/26.4-fabric:LICENSE` (All Rights Reserved, celsiusqc), CREDITS.md = exactly `git show origin/26.4-fabric:CREDITS.md` (keeps the Towers of the Wild: Reworked MIT notice LICENSE points to), fabric.mod.json unchanged (already All Rights Reserved). No LICENSE.txt / LICENSE.md existed, nothing removed. The jar's LICENSE_totw_modded is now the All Rights Reserved text. Check: `git diff origin/26.4-fabric HEAD -- LICENSE CREDITS.md` is empty.

## Changed files

```
 CREDITS.md                                                      |  31 ++++++
 LICENSE                                                         | 122 +---------------------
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
 49 files changed, 471 insertions(+), 158 deletions(-)
```

## Template pools

- Before: 38 elements in 38 files, all `"processors": "minecraft:empty"`
- After: 38 of 38 elements use `"processors": "totw_modded:waystone_swap"`, 0 use `minecraft:empty`. No element used any other processor list.

## Build

Built with Temurin JDK 25.0.5.1+2 (the container only had Java 21 and the build targets Java 25). Maven Central (repo.maven.apache.org / repo1.maven.org) answered HTTP 429 Too Many Requests here, so a local Gradle init script (passed with `-I`, NOT committed, nothing in the repo changed) put Google's Maven Central mirror (maven-central.storage-download.googleapis.com) in front. The jar below was rebuilt from the committed source and is byte-identical to the jar tested on the server.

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
BUILD SUCCESSFUL in 10s
```

```
$ ls -l build/libs
total 584
-rw-r--r-- 1 root root 292850 Dec 17 09:22 totw_modded-fabric-26.3-1.2.3-sources.jar
-rw-r--r-- 1 root root 299899 Dec 17 09:22 totw_modded-fabric-26.3-1.2.3.jar
$ stat -c '%s' totw_modded-fabric-26.3-1.2.3.jar; sha256sum totw_modded-fabric-26.3-1.2.3.jar
299899
9bd74f5422b917f5ba138755954781998d714c37dba8cddc01a7187242345ef9  totw_modded-fabric-26.3-1.2.3.jar
$ unzip -l totw_modded-fabric-26.3-1.2.3.jar | grep -E 'config/|worldgen/Way|processor_list|tower_waystones'
        0  1980-02-01 00:00   net/celsiusqc/totw_modded/config/
     6695  1980-02-01 00:00   net/celsiusqc/totw_modded/config/TotwConfig.class
     8454  1980-02-01 00:00   net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class
     1354  1980-02-01 00:00   data/totw_modded/tags/block/tower_waystones.json
        0  1980-02-01 00:00   data/totw_modded/worldgen/processor_list/
      110  1980-02-01 00:00   data/totw_modded/worldgen/processor_list/waystone_swap.json
$ unzip -l totw_modded-fabric-26.3-1.2.3.jar | grep -c 'template_pool/.*json'
38
$ for f in $(unzip -Z1 totw_modded-fabric-26.3-1.2.3.jar | grep 'template_pool/.*json'); do unzip -p totw_modded-fabric-26.3-1.2.3.jar $f; done | grep -o '"processors": *"[^"]*"' | sort | uniq -c
     38 "processors": "totw_modded:waystone_swap"
$ unzip -l totw_modded-fabric-26.3-1.2.3.jar | grep -ciE 'toml|nightconfig|electronwill|tomlj|jackson|cloth|forgeconfig'  # library classes
0
$ unzip -l totw_modded-fabric-26.3-1.2.3.jar | grep -c 'META-INF/jars/'  # jar-in-jar
0
$ unzip -p totw_modded-fabric-26.3-1.2.3.jar fabric.mod.json
{
	"schemaVersion": 1,
	"id": "totw_modded",
	"version": "fabric-26.3-1.2.3",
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
		"minecraft": "~26.3",
		"java": ">=25",
		"fabric-api": "*"
	}
}
```


## Server setup

A real Fabric dedicated server, run from the release jar in `mods/` (not the dev classpath, not `runServer`). meta.fabricmc.net (and meta2/meta3) is blocked by this environment's network policy (HTTP 403), and the fabric-installer `server` command needs it too. So the server folder was built by hand exactly like the official launcher does: fabric-loader 0.20.1 and the libraries its own `fabric-loader-<v>.json` lists (asm 9.10.1 x5, sponge-mixin 0.17.5+mixin.0.8.7), downloaded from maven.fabricmc.net with sha256 checks, plus the official Mojang server jar (sha1 checked against Mojang's version manifest), started with `java -Dfabric.gameJarPath=server.jar -cp <loader+libs> net.fabricmc.loader.impl.launch.knot.KnotServer nogui`. Java 25 (Temurin 25.0.5.1+2). server.properties: online-mode=false, level-seed=12345, eula=true. Each case uses a fresh world `world_<case>` (level-name), same seed. Between cases the server is stopped with `stop` and config/totw_modded-common.toml is edited. Commands go through the server console; block states are also read straight from the saved region files after `save-all flush`.

mods/: totw_modded-fabric-26.3-1.2.3.jar (built), Fabric API 0.169.4+26.3 (newest Modrinth build for 26.3), Waystones 26.3.0.4+fabric-26.3 (waystones-fabric-26.3-26.3.0.4.jar) and its required libraries Balm 26.3.0.4+fabric-26.3 (balm-fabric-26.3-26.3.0.4.jar) and Shogi 26.3.0.3+fabric-26.3 (shogi-fabric-26.3-26.3.0.3.jar). No stand-in needed.. All downloaded from Modrinth (sha512 checked), only into the temp test folder, never committed.

Every case ran once, first try; no attempts were discarded on this branch.

Pre-existing, untouched: the 26.3-fabric branch tracks a `runs/` folder (old NeoForge dev-run files); left as is, not part of this change.

## Cases

### A. Missing config file (created, defaults) - pass

```
$ ls config/
ls: cannot access 'config': No such file or directory
(fresh server folder: no config folder and no totw_modded-common.toml before the start)
```

Driver output (every console command and its output; `[driver]` lines are block states read from the saved region files):

```
[driver] started server pid 2259, level-name=world_A
[driver] server ready: [09:15:41] [Server thread/INFO]: Done (5.209s)! For help, type "help"
> datapack list
  [09:15:41] [Server thread/INFO]: System chat: There are 4 data pack(s) enabled: [vanilla (built-in)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]
  [09:15:41] [Server thread/INFO]: System chat: There are no more data packs available
> forceload add 112 112 208 208
> forceload add 432 112 528 208
> forceload add 752 112 848 208
> place structure totw_modded:regular 160 100 160
  [09:15:49] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded
  [09:15:52] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded
> place structure totw_modded:desert 480 100 160
  [09:15:55] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded
  [09:15:55] [Server thread/INFO]: System chat: Generated structure "totw_modded:regular" at 160, 100, 160
  [09:15:55] [Server thread/INFO]: System chat: Generated structure "totw_modded:desert" at 480, 100, 160
  [09:15:55] [Server thread/WARN]: Can't keep up! Is the server overloaded? Running 11304ms or 226 ticks behind
> place structure totw_modded:jungle 800 100 160
  [09:15:57] [Server thread/INFO]: System chat: Generated structure "totw_modded:jungle" at 800, 100, 160
> save-all flush
  [09:16:01] [Server thread/INFO]: System chat: Saving the game (this may take a moment!)
  [09:16:01] [Server thread/INFO]: System chat: Saved the game
[driver] region dir: world_A/dimensions/minecraft/overworld/region
[driver] totw_modded:regular: waystone blocks [[158, 112, 158, 'waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]'], [158, 113, 158, 'waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]']]; chests [[154, 112, 158, 'minecraft:chest[facing=east,type=single,waterlogged=false]'], [181, 47, 168, 'minecraft:chest[facing=south,type=single,waterlogged=true]']]
[driver] totw_modded:desert: waystone blocks [[476, 138, 164, 'waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]'], [476, 139, 164, 'waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]']]; chests [[476, 138, 168, 'minecraft:chest']]
[driver] totw_modded:jungle: waystone blocks [[797, 114, 163, 'waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]'], [797, 115, 163, 'waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]']]; chests [[797, 114, 167, 'minecraft:chest']]
[driver] totw_modded:regular spot 158 112 158 (case A: waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]) now: waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]
[driver] totw_modded:regular spot 158 113 158 (case A: waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]) now: waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]
> execute if block 158 112 158 #totw_modded:tower_waystones
  [09:16:04] [Server thread/INFO]: System chat: Test passed
> execute if block 158 113 158 #totw_modded:tower_waystones
  [09:16:06] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:regular tower chest 154 112 158 now: minecraft:chest[facing=east,type=single,waterlogged=false]
> execute if block 154 112 158 minecraft:chest
  [09:16:07] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert spot 476 138 164 (case A: waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]) now: waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]
[driver] totw_modded:desert spot 476 139 164 (case A: waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]) now: waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]
> execute if block 476 138 164 #totw_modded:tower_waystones
  [09:16:09] [Server thread/INFO]: System chat: Test passed
> execute if block 476 139 164 #totw_modded:tower_waystones
  [09:16:10] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert tower chest 476 138 168 now: minecraft:chest
> execute if block 476 138 168 minecraft:chest
  [09:16:12] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle spot 797 114 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]) now: waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]
[driver] totw_modded:jungle spot 797 115 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]) now: waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]
> execute if block 797 114 163 #totw_modded:tower_waystones
  [09:16:13] [Server thread/INFO]: System chat: Test passed
> execute if block 797 115 163 #totw_modded:tower_waystones
  [09:16:15] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle tower chest 797 114 167 now: minecraft:chest
> execute if block 797 114 167 minecraft:chest
  [09:16:16] [Server thread/INFO]: System chat: Test passed
> data get block 158 112 158
  [09:16:18] [Server thread/INFO]: System chat: 158, 112, 158 has the following block data: {components: {}, StructurePlacement: 0b, x: 158, y: 112, Items: [], z: 158, id: "waystones:waystone", UUID: [I; -614637129, -1737734919, -1187732258, 1700971749]}
> data get block 158 113 158
  [09:16:18] [Server thread/INFO]: System chat: 158, 113, 158 has the following block data: {components: {}, StructurePlacement: 0b, x: 158, y: 113, Items: [], z: 158, id: "waystones:waystone", UUID: [I; -614637129, -1737734919, -1187732258, 1700971749]}
> data get block 476 138 164
  [09:16:19] [Server thread/INFO]: System chat: 476, 138, 164 has the following block data: {components: {}, StructurePlacement: 0b, x: 476, y: 138, Items: [], z: 164, id: "waystones:waystone", UUID: [I; -111268056, -539015923, -1702131340, -601640906]}
> data get block 476 139 164
  [09:16:19] [Server thread/INFO]: System chat: 476, 139, 164 has the following block data: {components: {}, StructurePlacement: 0b, x: 476, y: 139, Items: [], z: 164, id: "waystones:waystone", UUID: [I; -111268056, -539015923, -1702131340, -601640906]}
> data get block 797 114 163
  [09:16:20] [Server thread/INFO]: System chat: 797, 114, 163 has the following block data: {components: {}, StructurePlacement: 0b, x: 797, y: 114, Items: [], z: 163, id: "waystones:waystone", UUID: [I; 1340101146, 1794262577, -1724516513, 195043340]}
> data get block 797 115 163
  [09:16:20] [Server thread/INFO]: System chat: 797, 115, 163 has the following block data: {components: {}, StructurePlacement: 0b, x: 797, y: 115, Items: [], z: 163, id: "waystones:waystone", UUID: [I; 1340101146, 1794262577, -1724516513, 195043340]}
> stop
  [09:16:21] [Server thread/INFO]: System chat: Stopping the server
  [09:16:21] [Server thread/INFO]: Stopping server
  [09:16:21] [Server thread/INFO]: Saving players
  [09:16:21] [Server thread/INFO]: Saving worlds
  [09:16:21] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_A]'/minecraft:overworld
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
[09:15:25] [ForkJoinPool-1-worker-3/WARN]: Mod totw_modded uses the version fabric-26.3-1.2.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
(only Fabric Loader's notice that the version string "fabric-26.3-1.2.3" is not SemVer; the base branch uses the same version format, unrelated to this change. No ERROR/WARN mentions waystone_config or replacementBlock.)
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
[driver] started server pid 2356, level-name=world_B
[driver] server ready: [09:16:43] [Server thread/INFO]: Done (5.675s)! For help, type "help"
> datapack list
  [09:16:43] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_B]'/minecraft:overworld
  [09:16:43] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_B]'/minecraft:the_end
  [09:16:43] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_B]'/minecraft:the_nether
  [09:16:43] [Server thread/INFO]: System chat: There are 4 data pack(s) enabled: [vanilla (built-in)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]
  [09:16:43] [Server thread/INFO]: System chat: There are no more data packs available
> forceload add 112 112 208 208
> forceload add 432 112 528 208
> forceload add 752 112 848 208
  [09:16:50] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  [09:16:53] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded
> place structure totw_modded:desert 480 100 160
  [09:16:56] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded
  [09:16:56] [Server thread/INFO]: System chat: Generated structure "totw_modded:regular" at 160, 100, 160
  [09:16:56] [Server thread/INFO]: System chat: Generated structure "totw_modded:desert" at 480, 100, 160
  [09:16:56] [Server thread/WARN]: Can't keep up! Is the server overloaded? Running 10003ms or 200 ticks behind
> place structure totw_modded:jungle 800 100 160
  [09:16:59] [Server thread/INFO]: System chat: Generated structure "totw_modded:jungle" at 800, 100, 160
> save-all flush
  [09:17:03] [Server thread/INFO]: System chat: Saving the game (this may take a moment!)
  [09:17:03] [Server thread/INFO]: System chat: Saved the game
[driver] region dir: world_B/dimensions/minecraft/overworld/region
[driver] totw_modded:regular: waystone blocks []; chests [[154, 112, 158, 'minecraft:chest[facing=east,type=single,waterlogged=false]'], [181, 47, 168, 'minecraft:chest[facing=south,type=single,waterlogged=true]']]
[driver] totw_modded:desert: waystone blocks []; chests [[476, 138, 168, 'minecraft:chest']]
[driver] totw_modded:jungle: waystone blocks []; chests [[797, 114, 167, 'minecraft:chest']]
[driver] totw_modded:regular spot 158 112 158 (case A: waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:regular spot 158 113 158 (case A: waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 158 112 158 minecraft:air
  [09:17:06] [Server thread/INFO]: System chat: Test passed
> execute if block 158 113 158 minecraft:air
  [09:17:07] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:regular tower chest 154 112 158 now: minecraft:chest[facing=east,type=single,waterlogged=false]
> execute if block 154 112 158 minecraft:chest
  [09:17:09] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert spot 476 138 164 (case A: waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:desert spot 476 139 164 (case A: waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 476 138 164 minecraft:air
  [09:17:10] [Server thread/INFO]: System chat: Test passed
> execute if block 476 139 164 minecraft:air
  [09:17:12] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert tower chest 476 138 168 now: minecraft:chest
> execute if block 476 138 168 minecraft:chest
  [09:17:13] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle spot 797 114 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:jungle spot 797 115 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 797 114 163 minecraft:air
  [09:17:15] [Server thread/INFO]: System chat: Test passed
> execute if block 797 115 163 minecraft:air
  [09:17:16] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle tower chest 797 114 167 now: minecraft:chest
> execute if block 797 114 167 minecraft:chest
  [09:17:18] [Server thread/INFO]: System chat: Test passed
> data get block 158 112 158
  [09:17:19] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 158 113 158
  [09:17:20] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 138 164
  [09:17:20] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 139 164
  [09:17:21] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 114 163
  [09:17:21] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 115 163
  [09:17:22] [Server thread/INFO]: System chat: The target block is not a block entity
> stop
  [09:17:22] [Server thread/INFO]: System chat: Stopping the server
  [09:17:22] [Server thread/INFO]: Stopping server
  [09:17:22] [Server thread/INFO]: Saving players
  [09:17:22] [Server thread/INFO]: Saving worlds
  [09:17:23] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_B]'/minecraft:overworld
[driver] server exited with 0
```

Log check:

```
$ grep -iE 'ERROR|WARN' logs/latest.log | grep -iE 'totw_modded|waystone_config|replacementBlock'
[09:16:28] [ForkJoinPool-1-worker-3/WARN]: Mod totw_modded uses the version fabric-26.3-1.2.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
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
[driver] started server pid 2433, level-name=world_C
[driver] server ready: [09:17:42] [Server thread/INFO]: Done (4.759s)! For help, type "help"
> datapack list
  [09:17:42] [Server thread/INFO]: System chat: There are 4 data pack(s) enabled: [vanilla (built-in)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]
  [09:17:42] [Server thread/INFO]: System chat: There are no more data packs available
> forceload add 112 112 208 208
> forceload add 432 112 528 208
> forceload add 752 112 848 208
  [09:17:49] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  [09:17:52] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded
> place structure totw_modded:desert 480 100 160
  [09:17:55] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded
  [09:17:55] [Server thread/INFO]: System chat: Generated structure "totw_modded:regular" at 160, 100, 160
  [09:17:55] [Server thread/INFO]: System chat: Generated structure "totw_modded:desert" at 480, 100, 160
  [09:17:55] [Server thread/WARN]: Can't keep up! Is the server overloaded? Running 10134ms or 202 ticks behind
> place structure totw_modded:jungle 800 100 160
  [09:17:58] [Server thread/INFO]: System chat: Generated structure "totw_modded:jungle" at 800, 100, 160
> save-all flush
  [09:18:01] [Server thread/INFO]: System chat: Saving the game (this may take a moment!)
  [09:18:02] [Server thread/INFO]: System chat: Saved the game
[driver] region dir: world_C/dimensions/minecraft/overworld/region
[driver] totw_modded:regular: waystone blocks []; chests [[154, 112, 158, 'minecraft:chest[facing=east,type=single,waterlogged=false]'], [181, 47, 168, 'minecraft:chest[facing=south,type=single,waterlogged=true]']]
[driver] totw_modded:desert: waystone blocks []; chests [[476, 138, 168, 'minecraft:chest']]
[driver] totw_modded:jungle: waystone blocks []; chests [[797, 114, 167, 'minecraft:chest']]
[driver] totw_modded:regular spot 158 112 158 (case A: waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:lodestone
[driver] totw_modded:regular spot 158 113 158 (case A: waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 158 112 158 minecraft:lodestone
  [09:18:05] [Server thread/INFO]: System chat: Test passed
> execute if block 158 113 158 minecraft:air
  [09:18:07] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:regular tower chest 154 112 158 now: minecraft:chest[facing=east,type=single,waterlogged=false]
> execute if block 154 112 158 minecraft:chest
  [09:18:08] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert spot 476 138 164 (case A: waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:lodestone
[driver] totw_modded:desert spot 476 139 164 (case A: waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 476 138 164 minecraft:lodestone
  [09:18:10] [Server thread/INFO]: System chat: Test passed
> execute if block 476 139 164 minecraft:air
  [09:18:11] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert tower chest 476 138 168 now: minecraft:chest
> execute if block 476 138 168 minecraft:chest
  [09:18:13] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle spot 797 114 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:lodestone
[driver] totw_modded:jungle spot 797 115 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 797 114 163 minecraft:lodestone
  [09:18:14] [Server thread/INFO]: System chat: Test passed
> execute if block 797 115 163 minecraft:air
  [09:18:16] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle tower chest 797 114 167 now: minecraft:chest
> execute if block 797 114 167 minecraft:chest
  [09:18:17] [Server thread/INFO]: System chat: Test passed
> data get block 158 112 158
  [09:18:19] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 158 113 158
  [09:18:19] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 138 164
  [09:18:20] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 139 164
  [09:18:20] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 114 163
  [09:18:21] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 115 163
  [09:18:21] [Server thread/INFO]: System chat: The target block is not a block entity
> stop
  [09:18:22] [Server thread/INFO]: System chat: Stopping the server
  [09:18:22] [Server thread/INFO]: Stopping server
  [09:18:22] [Server thread/INFO]: Saving players
  [09:18:22] [Server thread/INFO]: Saving worlds
  [09:18:22] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_C]'/minecraft:overworld
[driver] server exited with 0
```

Log check:

```
$ grep -iE 'ERROR|WARN' logs/latest.log | grep -iE 'totw_modded|waystone_config|replacementBlock'
[09:17:26] [ForkJoinPool-1-worker-3/WARN]: Mod totw_modded uses the version fabric-26.3-1.2.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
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
[driver] started server pid 2512, level-name=world_D
[driver] server ready: [09:18:42] [Server thread/INFO]: Done (5.255s)! For help, type "help"
> datapack list
  [09:18:42] [Server thread/INFO]: System chat: There are 4 data pack(s) enabled: [vanilla (built-in)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]
  [09:18:42] [Server thread/INFO]: System chat: There are no more data packs available
> forceload add 112 112 208 208
> forceload add 432 112 528 208
> forceload add 752 112 848 208
> place structure totw_modded:regular 160 100 160
  [09:18:50] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded
  [09:18:53] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded
> place structure totw_modded:desert 480 100 160
  [09:18:57] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded
  [09:18:57] [Server thread/WARN]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
  [09:18:57] [Server thread/INFO]: System chat: Generated structure "totw_modded:regular" at 160, 100, 160
  [09:18:57] [Server thread/INFO]: System chat: Generated structure "totw_modded:desert" at 480, 100, 160
  [09:18:57] [Server thread/WARN]: Can't keep up! Is the server overloaded? Running 11632ms or 232 ticks behind
> place structure totw_modded:jungle 800 100 160
  [09:18:58] [Server thread/INFO]: System chat: Generated structure "totw_modded:jungle" at 800, 100, 160
> save-all flush
  [09:19:02] [Server thread/INFO]: System chat: Saving the game (this may take a moment!)
  [09:19:02] [Server thread/INFO]: System chat: Saved the game
[driver] region dir: world_D/dimensions/minecraft/overworld/region
[driver] totw_modded:regular: waystone blocks []; chests [[154, 112, 158, 'minecraft:chest[facing=east,type=single,waterlogged=false]'], [181, 47, 168, 'minecraft:chest[facing=south,type=single,waterlogged=true]']]
[driver] totw_modded:desert: waystone blocks []; chests [[476, 138, 168, 'minecraft:chest']]
[driver] totw_modded:jungle: waystone blocks []; chests [[797, 114, 167, 'minecraft:chest']]
[driver] totw_modded:regular spot 158 112 158 (case A: waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:regular spot 158 113 158 (case A: waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 158 112 158 minecraft:air
  [09:19:05] [Server thread/INFO]: System chat: Test passed
> execute if block 158 113 158 minecraft:air
  [09:19:07] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:regular tower chest 154 112 158 now: minecraft:chest[facing=east,type=single,waterlogged=false]
> execute if block 154 112 158 minecraft:chest
  [09:19:08] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert spot 476 138 164 (case A: waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:desert spot 476 139 164 (case A: waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 476 138 164 minecraft:air
  [09:19:10] [Server thread/INFO]: System chat: Test passed
> execute if block 476 139 164 minecraft:air
  [09:19:11] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert tower chest 476 138 168 now: minecraft:chest
> execute if block 476 138 168 minecraft:chest
  [09:19:13] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle spot 797 114 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:jungle spot 797 115 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 797 114 163 minecraft:air
  [09:19:14] [Server thread/INFO]: System chat: Test passed
> execute if block 797 115 163 minecraft:air
  [09:19:16] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle tower chest 797 114 167 now: minecraft:chest
> execute if block 797 114 167 minecraft:chest
  [09:19:17] [Server thread/INFO]: System chat: Test passed
> data get block 158 112 158
  [09:19:19] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 158 113 158
  [09:19:19] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 138 164
  [09:19:20] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 139 164
  [09:19:20] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 114 163
  [09:19:21] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 115 163
  [09:19:21] [Server thread/INFO]: System chat: The target block is not a block entity
> stop
  [09:19:22] [Server thread/INFO]: System chat: Stopping the server
  [09:19:22] [Server thread/INFO]: Stopping server
  [09:19:22] [Server thread/INFO]: Saving players
  [09:19:22] [Server thread/INFO]: Saving worlds
  [09:19:22] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_D]'/minecraft:overworld
[driver] server exited with 0
```

Log check:

```
$ grep -iE 'ERROR|WARN' logs/latest.log | grep -iE 'totw_modded|waystone_config|replacementBlock'
[09:18:26] [ForkJoinPool-1-worker-3/WARN]: Mod totw_modded uses the version fabric-26.3-1.2.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
[09:18:57] [Server thread/WARN]: [totw_modded] replacementBlock "minecraft:not_a_real_block" in totw_modded-common.toml is not a known block id; using minecraft:air instead.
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
[driver] started server pid 2594, level-name=world_E
[driver] server ready: [09:19:43] [Server thread/INFO]: Done (5.465s)! For help, type "help"
> datapack list
  [09:19:43] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_E]'/minecraft:the_nether
  [09:19:43] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_E]'/minecraft:the_end
  [09:19:44] [Server thread/INFO]: System chat: There are 4 data pack(s) enabled: [vanilla (built-in)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]
  [09:19:44] [Server thread/INFO]: System chat: There are no more data packs available
> forceload add 112 112 208 208
> forceload add 432 112 528 208
> forceload add 752 112 848 208
> place structure totw_modded:regular 160 100 160
  [09:19:52] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded
> place structure totw_modded:desert 480 100 160
  [09:19:56] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded
> place structure totw_modded:jungle 800 100 160
  [09:19:59] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded
  [09:19:59] [Server thread/INFO]: System chat: Generated structure "totw_modded:regular" at 160, 100, 160
  [09:19:59] [Server thread/INFO]: System chat: Generated structure "totw_modded:desert" at 480, 100, 160
  [09:19:59] [Server thread/INFO]: System chat: Generated structure "totw_modded:jungle" at 800, 100, 160
  [09:19:59] [Server thread/WARN]: Can't keep up! Is the server overloaded? Running 12953ms or 259 ticks behind
> save-all flush
  [09:20:03] [Server thread/INFO]: System chat: Saving the game (this may take a moment!)
  [09:20:03] [Server thread/INFO]: System chat: Saved the game
[driver] region dir: world_E/dimensions/minecraft/overworld/region
[driver] totw_modded:regular: waystone blocks []; chests [[154, 112, 158, 'minecraft:chest[facing=east,type=single,waterlogged=false]'], [181, 47, 168, 'minecraft:chest[facing=south,type=single,waterlogged=true]']]
[driver] totw_modded:desert: waystone blocks []; chests [[476, 138, 168, 'minecraft:chest']]
[driver] totw_modded:jungle: waystone blocks []; chests [[797, 114, 167, 'minecraft:chest']]
[driver] totw_modded:regular spot 158 112 158 (case A: waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:lodestone
[driver] totw_modded:regular spot 158 113 158 (case A: waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 158 112 158 minecraft:lodestone
  [09:20:07] [Server thread/INFO]: System chat: Test passed
> execute if block 158 113 158 minecraft:air
  [09:20:09] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:regular tower chest 154 112 158 now: minecraft:chest[facing=east,type=single,waterlogged=false]
> execute if block 154 112 158 minecraft:chest
  [09:20:10] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert spot 476 138 164 (case A: waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:lodestone
[driver] totw_modded:desert spot 476 139 164 (case A: waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 476 138 164 minecraft:lodestone
  [09:20:12] [Server thread/INFO]: System chat: Test passed
> execute if block 476 139 164 minecraft:air
  [09:20:13] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert tower chest 476 138 168 now: minecraft:chest
> execute if block 476 138 168 minecraft:chest
  [09:20:15] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle spot 797 114 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:lodestone
[driver] totw_modded:jungle spot 797 115 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 797 114 163 minecraft:lodestone
  [09:20:16] [Server thread/INFO]: System chat: Test passed
> execute if block 797 115 163 minecraft:air
  [09:20:18] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle tower chest 797 114 167 now: minecraft:chest
> execute if block 797 114 167 minecraft:chest
  [09:20:19] [Server thread/INFO]: System chat: Test passed
> data get block 158 112 158
  [09:20:21] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 158 113 158
  [09:20:21] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 138 164
  [09:20:22] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 139 164
  [09:20:22] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 114 163
  [09:20:23] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 115 163
  [09:20:23] [Server thread/INFO]: System chat: The target block is not a block entity
> stop
  [09:20:24] [Server thread/INFO]: System chat: Stopping the server
  [09:20:24] [Server thread/INFO]: Stopping server
  [09:20:24] [Server thread/INFO]: Saving players
  [09:20:24] [Server thread/INFO]: Saving worlds
  [09:20:24] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_E]'/minecraft:overworld
[driver] server exited with 0
```

Log check:

```
$ grep -iE 'ERROR|WARN' logs/latest.log | grep -iE 'totw_modded|waystone_config|replacementBlock'
[09:19:26] [ForkJoinPool-1-worker-3/WARN]: Mod totw_modded uses the version fabric-26.3-1.2.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
$ ls world_F/datapacks
no-waystones-26.3.zip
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
no-waystones-26.3.zip
```

Driver output (every console command and its output; `[driver]` lines are block states read from the saved region files):

```
[driver] started server pid 2678, level-name=world_F
[driver] server ready: [09:20:45] [Server thread/INFO]: Done (5.421s)! For help, type "help"
> datapack list
  [09:20:45] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_F]'/minecraft:the_end
  [09:20:45] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_F]'/minecraft:the_nether
  [09:20:45] [Server thread/INFO]: System chat: There are 5 data pack(s) enabled: [vanilla (built-in)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)], [file/no-waystones-26.3.zip (world)]
  [09:20:45] [Server thread/INFO]: System chat: There are no more data packs available
> forceload add 112 112 208 208
> forceload add 432 112 528 208
> forceload add 752 112 848 208
  [09:20:52] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  [09:20:55] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded
> place structure totw_modded:desert 480 100 160
  [09:20:58] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded
  [09:20:58] [Server thread/INFO]: System chat: Generated structure "totw_modded:regular" at 160, 100, 160
  [09:20:58] [Server thread/INFO]: System chat: Generated structure "totw_modded:desert" at 480, 100, 160
  [09:20:58] [Server thread/WARN]: Can't keep up! Is the server overloaded? Running 10090ms or 201 ticks behind
> place structure totw_modded:jungle 800 100 160
  [09:21:00] [Server thread/INFO]: System chat: Generated structure "totw_modded:jungle" at 800, 100, 160
> save-all flush
  [09:21:04] [Server thread/INFO]: System chat: Saving the game (this may take a moment!)
  [09:21:05] [Server thread/INFO]: System chat: Saved the game
[driver] region dir: world_F/dimensions/minecraft/overworld/region
[driver] totw_modded:regular: waystone blocks []; chests [[154, 112, 158, 'minecraft:chest[facing=east,type=single,waterlogged=false]'], [181, 47, 168, 'minecraft:chest[facing=south,type=single,waterlogged=true]']]
[driver] totw_modded:desert: waystone blocks []; chests [[476, 138, 168, 'minecraft:chest']]
[driver] totw_modded:jungle: waystone blocks []; chests [[797, 114, 167, 'minecraft:chest']]
[driver] totw_modded:regular spot 158 112 158 (case A: waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:regular spot 158 113 158 (case A: waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 158 112 158 minecraft:air
  [09:21:08] [Server thread/INFO]: System chat: Test passed
> execute if block 158 113 158 minecraft:air
  [09:21:09] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:regular tower chest 154 112 158 now: minecraft:chest[facing=east,type=single,waterlogged=false]
> execute if block 154 112 158 minecraft:chest
  [09:21:11] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert spot 476 138 164 (case A: waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:desert spot 476 139 164 (case A: waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 476 138 164 minecraft:air
  [09:21:12] [Server thread/INFO]: System chat: Test passed
> execute if block 476 139 164 minecraft:air
  [09:21:14] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert tower chest 476 138 168 now: minecraft:chest
> execute if block 476 138 168 minecraft:chest
  [09:21:15] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle spot 797 114 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:air
[driver] totw_modded:jungle spot 797 115 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:air
> execute if block 797 114 163 minecraft:air
  [09:21:17] [Server thread/INFO]: System chat: Test passed
> execute if block 797 115 163 minecraft:air
  [09:21:18] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle tower chest 797 114 167 now: minecraft:chest
> execute if block 797 114 167 minecraft:chest
  [09:21:20] [Server thread/INFO]: System chat: Test passed
> data get block 158 112 158
  [09:21:21] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 158 113 158
  [09:21:22] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 138 164
  [09:21:22] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 139 164
  [09:21:23] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 114 163
  [09:21:23] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 115 163
  [09:21:24] [Server thread/INFO]: System chat: The target block is not a block entity
> stop
  [09:21:24] [Server thread/INFO]: System chat: Stopping the server
  [09:21:24] [Server thread/INFO]: Stopping server
  [09:21:24] [Server thread/INFO]: Saving players
  [09:21:24] [Server thread/INFO]: Saving worlds
  [09:21:25] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_F]'/minecraft:overworld
[driver] server exited with 0
```

Log check:

```
$ grep -iE 'ERROR|WARN' logs/latest.log | grep -iE 'totw_modded|waystone_config|replacementBlock'
[09:20:28] [ForkJoinPool-1-worker-3/WARN]: Mod totw_modded uses the version fabric-26.3-1.2.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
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
[driver] started server pid 2759, level-name=world_G
[driver] server ready: [09:21:45] [Server thread/INFO]: Done (5.675s)! For help, type "help"
> datapack list
  [09:21:45] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_G]'/minecraft:the_nether
  [09:21:45] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_G]'/minecraft:the_end
  [09:21:45] [Server thread/INFO]: System chat: There are 4 data pack(s) enabled: [vanilla (built-in)], [fabric-convention-tags-v2 (Fabric mod)], [totw_modded (Fabric mod)], [waystones (Fabric mod)]
  [09:21:45] [Server thread/INFO]: System chat: There are no more data packs available
> forceload add 112 112 208 208
> forceload add 432 112 528 208
> forceload add 752 112 848 208
  [09:21:52] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [7, 7] to [13, 13] to be force loaded
> place structure totw_modded:regular 160 100 160
  [09:21:56] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [27, 7] to [33, 13] to be force loaded
> place structure totw_modded:desert 480 100 160
  [09:22:00] [Server thread/INFO]: System chat: Marked 49 chunks in minecraft:overworld from [47, 7] to [53, 13] to be force loaded
  [09:22:00] [Server thread/INFO]: System chat: Generated structure "totw_modded:regular" at 160, 100, 160
  [09:22:00] [Server thread/INFO]: System chat: Generated structure "totw_modded:desert" at 480, 100, 160
  [09:22:00] [Server thread/WARN]: Can't keep up! Is the server overloaded? Running 11688ms or 233 ticks behind
> place structure totw_modded:jungle 800 100 160
  [09:22:01] [Server thread/INFO]: System chat: Generated structure "totw_modded:jungle" at 800, 100, 160
> save-all flush
  [09:22:04] [Server thread/INFO]: System chat: Saving the game (this may take a moment!)
  [09:22:05] [Server thread/INFO]: System chat: Saved the game
[driver] region dir: world_G/dimensions/minecraft/overworld/region
[driver] totw_modded:regular: waystone blocks []; chests [[154, 112, 158, 'minecraft:chest[facing=east,type=single,waterlogged=false]'], [181, 47, 168, 'minecraft:chest[facing=south,type=single,waterlogged=true]']]
[driver] totw_modded:desert: waystone blocks []; chests [[476, 138, 168, 'minecraft:chest']]
[driver] totw_modded:jungle: waystone blocks []; chests [[797, 114, 167, 'minecraft:chest']]
[driver] totw_modded:regular spot 158 112 158 (case A: waystones:andesite_waystone[facing=east,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:oak_door[facing=east,half=lower,hinge=left,open=false,powered=false]
[driver] totw_modded:regular spot 158 113 158 (case A: waystones:andesite_waystone[facing=east,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:oak_door[facing=east,half=upper,hinge=left,open=false,powered=false]
> execute if block 158 112 158 minecraft:oak_door[half=lower]
  [09:22:08] [Server thread/INFO]: System chat: Test passed
> execute if block 158 113 158 minecraft:oak_door[half=upper]
  [09:22:10] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:regular tower chest 154 112 158 now: minecraft:chest[facing=east,type=single,waterlogged=false]
> execute if block 154 112 158 minecraft:chest
  [09:22:11] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert spot 476 138 164 (case A: waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:oak_door[facing=south,half=lower,hinge=left,open=false,powered=false]
[driver] totw_modded:desert spot 476 139 164 (case A: waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:oak_door[facing=south,half=upper,hinge=left,open=false,powered=false]
> execute if block 476 138 164 minecraft:oak_door[half=lower]
  [09:22:13] [Server thread/INFO]: System chat: Test passed
> execute if block 476 139 164 minecraft:oak_door[half=upper]
  [09:22:14] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:desert tower chest 476 138 168 now: minecraft:chest
> execute if block 476 138 168 minecraft:chest
  [09:22:16] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle spot 797 114 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]) now: minecraft:oak_door
[driver] totw_modded:jungle spot 797 115 163 (case A: waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]) now: minecraft:oak_door[facing=north,half=upper,hinge=left,open=false,powered=false]
> execute if block 797 114 163 minecraft:oak_door[half=lower]
  [09:22:17] [Server thread/INFO]: System chat: Test passed
> execute if block 797 115 163 minecraft:oak_door[half=upper]
  [09:22:19] [Server thread/INFO]: System chat: Test passed
[driver] totw_modded:jungle tower chest 797 114 167 now: minecraft:chest
> execute if block 797 114 167 minecraft:chest
  [09:22:20] [Server thread/INFO]: System chat: Test passed
> data get block 158 112 158
  [09:22:22] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 158 113 158
  [09:22:22] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 138 164
  [09:22:23] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 476 139 164
  [09:22:23] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 114 163
  [09:22:24] [Server thread/INFO]: System chat: The target block is not a block entity
> data get block 797 115 163
  [09:22:24] [Server thread/INFO]: System chat: The target block is not a block entity
> stop
  [09:22:25] [Server thread/INFO]: System chat: Stopping the server
  [09:22:25] [Server thread/INFO]: Stopping server
  [09:22:25] [Server thread/INFO]: Saving players
  [09:22:25] [Server thread/INFO]: Saving worlds
  [09:22:25] [Server thread/INFO]: Saving chunks for level 'ServerLevel[world_G]'/minecraft:overworld
[driver] server exited with 0
```

Log check:

```
$ grep -iE 'ERROR|WARN' logs/latest.log | grep -iE 'totw_modded|waystone_config|replacementBlock'
[09:21:28] [ForkJoinPool-1-worker-3/WARN]: Mod totw_modded uses the version fabric-26.3-1.2.3 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'fabric'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
```

## Nothing else changed (cases B-G vs A)

Every block in a 17 x 63 x 17 box around each tower (8 blocks each side of the waystone, 50 below to 12 above) compared with case A, same seed, read from the saved region files. Only the two waystone spots differ for the regular and desert towers. Around the jungle tower a few extra vine/snow blocks differ between runs: those are random-tick growth (vines spreading, snow) during the ~30 s each server ran, not tower blocks, and they also differ between cases with the same config logic (e.g. B vs D). On this branch the desert case G box also contains a small spruce tree and a few ferns at ground level (y 90-94, x 476-484, the box edge), present in G's world and not in A's. They are natural terrain decoration, not tower blocks (the processor only changes blocks in #totw_modded:tower_waystones), and the tower itself differs only at the two waystone spots.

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
  G: 24 positions differ:
     (476, 94, 157): A=minecraft:air  G=minecraft:fern
     (476, 138, 164): A=waystones:sandstone_waystone[facing=south,half=lower,origin=village,seen=false,waterlogged=false]  G=minecraft:oak_door[facing=south,half=lower,hinge=left,open=false,powered=false]
     (476, 139, 164): A=waystones:sandstone_waystone[facing=south,half=upper,origin=village,seen=false,waterlogged=false]  G=minecraft:oak_door[facing=south,half=upper,hinge=left,open=false,powered=false]
     (478, 92, 161): A=minecraft:air  G=minecraft:fern
     (479, 93, 160): A=minecraft:air  G=minecraft:fern
     (483, 90, 163): A=minecraft:air  G=minecraft:spruce_leaves[distance=6,persistent=false,waterlogged=false]
     (483, 90, 164): A=minecraft:air  G=minecraft:spruce_leaves[distance=5,persistent=false,waterlogged=false]
     (483, 90, 165): A=minecraft:air  G=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
     (483, 90, 166): A=minecraft:air  G=minecraft:spruce_leaves[distance=5,persistent=false,waterlogged=false]
     (483, 90, 167): A=minecraft:air  G=minecraft:spruce_leaves[distance=6,persistent=false,waterlogged=false]
     (483, 92, 161): A=minecraft:air  G=minecraft:fern
     (484, 90, 163): A=minecraft:air  G=minecraft:spruce_leaves[distance=5,persistent=false,waterlogged=false]
     (484, 90, 164): A=minecraft:air  G=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
     (484, 90, 165): A=minecraft:air  G=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
     (484, 90, 166): A=minecraft:air  G=minecraft:spruce_leaves[distance=4,persistent=false,waterlogged=false]
     (484, 90, 167): A=minecraft:air  G=minecraft:spruce_leaves[distance=5,persistent=false,waterlogged=false]
     (484, 90, 168): A=minecraft:air  G=minecraft:spruce_leaves[distance=6,persistent=false,waterlogged=false]
     (484, 91, 164): A=minecraft:air  G=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
     (484, 91, 165): A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
     (484, 91, 166): A=minecraft:air  G=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
     (484, 93, 164): A=minecraft:air  G=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
     (484, 93, 165): A=minecraft:air  G=minecraft:spruce_leaves[distance=2,persistent=false,waterlogged=false]
     (484, 93, 166): A=minecraft:air  G=minecraft:spruce_leaves[distance=3,persistent=false,waterlogged=false]
     (484, 94, 159): A=minecraft:air  G=minecraft:fern
totw_modded:jungle: box [[789, 64, 155, 805, 126, 171]], 18207 block positions
  B: 6 positions differ:
     (794, 94, 163): A=minecraft:air  B=minecraft:vine[east=true,north=false,south=false,up=false,west=false]
     (794, 116, 163): A=minecraft:vine[east=true,north=false,south=false,up=false,west=false]  B=minecraft:air
     (795, 79, 162): A=minecraft:air  B=minecraft:vine[east=false,north=false,south=true,up=false,west=false]
     (796, 67, 166): A=minecraft:air  B=minecraft:snow
     (797, 114, 163): A=waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]  B=minecraft:air
     (797, 115, 163): A=waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]  B=minecraft:air
  C: 3 positions differ:
     (794, 116, 163): A=minecraft:vine[east=true,north=false,south=false,up=false,west=false]  C=minecraft:air
     (797, 114, 163): A=waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]  C=minecraft:lodestone
     (797, 115, 163): A=waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]  C=minecraft:air
  D: 5 positions differ:
     (794, 116, 163): A=minecraft:vine[east=true,north=false,south=false,up=false,west=false]  D=minecraft:air
     (796, 67, 166): A=minecraft:air  D=minecraft:snow
     (797, 114, 163): A=waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]  D=minecraft:air
     (797, 115, 163): A=waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]  D=minecraft:air
     (798, 85, 161): A=minecraft:air  D=minecraft:vine[east=false,north=false,south=false,up=false,west=true]
  E: 3 positions differ:
     (794, 116, 163): A=minecraft:vine[east=true,north=false,south=false,up=false,west=false]  E=minecraft:air
     (797, 114, 163): A=waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]  E=minecraft:lodestone
     (797, 115, 163): A=waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]  E=minecraft:air
  F: 4 positions differ:
     (794, 116, 163): A=minecraft:vine[east=true,north=false,south=false,up=false,west=false]  F=minecraft:air
     (796, 66, 165): A=minecraft:snow  F=minecraft:air
     (797, 114, 163): A=waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]  F=minecraft:air
     (797, 115, 163): A=waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]  F=minecraft:air
  G: 4 positions differ:
     (794, 116, 163): A=minecraft:vine[east=true,north=false,south=false,up=false,west=false]  G=minecraft:air
     (796, 66, 165): A=minecraft:snow  G=minecraft:air
     (797, 114, 163): A=waystones:mossy_andesite_waystone[facing=north,half=lower,origin=village,seen=false,waterlogged=false]  G=minecraft:oak_door
     (797, 115, 163): A=waystones:mossy_andesite_waystone[facing=north,half=upper,origin=village,seen=false,waterlogged=false]  G=minecraft:oak_door[facing=north,half=upper,hinge=left,open=false,powered=false]
```

## One-line summary

26.3-fabric: commit aeecfb40cf, totw_modded-fabric-26.3-1.2.3.jar, sha256 9bd74f5422b917f5ba138755954781998d714c37dba8cddc01a7187242345ef9; A pass, B pass, C pass, D pass, E pass, F pass, G pass
