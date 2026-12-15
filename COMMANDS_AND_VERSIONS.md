# Commands and versions used

Test date: 2026-12-15. All servers were real headless dedicated servers, run in a Linux sandbox.

## Loaders and Java

| | 1.20.1 | 1.21.1 |
|---|---|---|
| Loader | Forge 1.20.1-47.4.29 (latest 47.x) | NeoForge 21.1.268 (latest 21.1.x) |
| Installer | forge-1.20.1-47.4.29-installer.jar from maven.minecraftforge.net, `--installServer` | neoforge-21.1.268-installer.jar from maven.neoforged.net, `--installServer` |
| Java | OpenJDK 17.0.21 | OpenJDK 21.0.13 |
| Launch | `java -Xmx3G @libraries/net/minecraftforge/forge/1.20.1-47.4.29/unix_args.txt nogui` | `java -Xmx3G @libraries/net/neoforged/neoforge/21.1.268/unix_args.txt nogui` |

Installer SHA256: forge a60f4e219abc6ae5ab5c9c0458741fbb8aba15deaf444810ff61bf3e94e907f4, neoforge 6e9da1f350ab34b303ebdec2d446389bd176632d84b61f7ba52eb5a80086c8ff.

## Mod jars (all from the Modrinth API; none are committed here)

| File | SHA256 | Used in |
|---|---|---|
| totw_modded-forge-1.20.1-1.0.7.jar | 2fd0f41284df66ae0675ca2a3f660ad9cb740fb41a7e0cb34d7ccbef90c41302 (matches the expected hash) | A0, A, A2, B |
| totw_modded-neoforge-1.21-1.1.3.jar | c45f098d62441aa8ec4fa703ba5b1c95b502fd8317b9d6cb5f12fd1550fad8dd (matches the expected hash) | C0, C, D |
| Terralith_1.20_v2.5.1.jar | f4eb513ceb18ea37d28bbac63b63a8e0615df9baa9da5bead4fabbf5b056fa46 | A |
| Terralith_1.20.x_v2.5.4.jar | 8f65f309d8f2723754bf4b60c7b5763d3ab6ed04b01c172109ba6564e981b95f | A2 |
| Terralith_1.21.1_v2.6.2_Neoforge.jar | d38bd304897731b42f6c013cdc07e082e74411e80c74aabcee385251beb3b546 | C |
| lithostitched-1.8.1-neoforge-21.1.jar (required by Terralith 2.6.2, needs >=1.7.7; newest 1.21.1 NeoForge release) | e0da669fa5facc61a09b9b7bae21b322993de1fcd1eb05787adffb7309598cca | C |
| BiomesOPlenty-forge-1.20.1-19.0.0.96.jar | 84bbfe8fa25a453dae3a8e6c46e8e129f48f7d9df58e33bb7f3d28b90f591b3f | B |
| GlitchCore-forge-1.20.1-0.0.1.1.jar (BOP needs >=0.0.1.0) | dedd857b1ee356f002471ec97a2174c7d193d6d1aede60782d0bbe2c241b2a7f | B |
| TerraBlender-forge-1.20.1-3.0.1.11.jar (BOP needs >=3.0.1.7) | 63da472e55998162159ef3038ee9561bf5c23a4430e4155301cbecbf65d1e80a | B |
| BiomesOPlenty-neoforge-1.21.1-21.1.0.14.jar | 5f3c8d752c2e0464eca8c9527d8ffe498129fd37a2fe86a266b64c98371763b1 | D |
| GlitchCore-neoforge-1.21.1-2.1.0.2.jar (BOP needs >=2.1.0.0) | 59d2a3fb3d6877e43018fd6a2b199d526074a864276a5f49091409a1cdc62fae | D |
| TerraBlender-neoforge-1.21.1-4.1.0.8.jar (BOP needs >=4.1.0.0) | 0c49b5ef447a7f09100e9a210888a7347fbda0aa75322063991f6063b25fe3f9 | D |

Waystones was not installed and nothing asked for it.
Note: BOP 19.0.0.96 needs Forge 47.3.0 or newer. The issue #18 reporter was on Forge 47.2.0, which could not run this BOP version at all. Terralith alone has no Forge version limit.

## server.properties (same on every server)

```
level-seed=20261215
online-mode=false
enable-rcon=true
rcon.password=<random 32 hex chars, made fresh per server, never written anywhere else>
spawn-protection=0
view-distance=4
simulation-distance=4
max-tick-time=-1
level-type=minecraft:normal
generate-structures=true
```

## What was measured (the exact RCON commands and every reply are in each `rcon_commands.log`)

1. Locate: `execute in minecraft:overworld positioned X 64 Z run locate structure totw_modded:<id>` for the 9 overworld towers, from X,Z in {-4000, 0, 4000} x {-4000, 0, 4000}. File: `locate_structures.csv`.
2. Real generation: for up to 40 unique located towers (nearest first), `forceload add` the start chunk, wait for `execute if loaded`, `save-all flush`, then read the chunk from the region .mca file (`tools/mc.py`). `structures.starts` must hold `totw_modded:<id>` with pieces. The biome at that spot is read from the same chunk. File: `located_towers_verified.csv`.
3. Every possible tower spot: the tower structure set is random_spread spacing 45, separation 25, salt 1685777. `tools/mc.py candidate()` works out the one possible start chunk per 45x45-chunk cell. This matches /locate exactly. Every such chunk inside the 6000x6000 square around 0,0 (71 spots) was generated and read from disk, to see whether a tower really generated there and what biome sits at the start point. File: `grid_cells_6000.csv`. Column `biome_at_start_corner` is the biome where the game checks (the chunk's corner, at the surface). `surface_biome_at_cell` is the chunk centre.
4. Biomes: `locate biome <id>` from 0,0, then from 4000,4000 if not found, for every vanilla overworld biome plus every biome json in the Terralith or BOP jar. Skipped: Terralith `cave/*`, BOP nether and end biomes (BOP's own `minecraft:is_nether` tag and `end_*`). File: `biome_locate.csv`.
5. Coverage: at each found biome (chunk force-loaded, test point moved a few blocks until `execute if biome ~ ~ ~ <that biome>` passes), `execute ... if biome ~ ~ ~ #totw_modded:has_structure/<tag>` for all 9 tower tags. File: `coverage_matrix.csv` (`any_tower` = NO TOWER means that biome can never get any tower).

## Things to know about the data

* A0 and C0 `rcon_commands.log` also hold a first pass of steps 2 and 5 that had a test bug: it read the chunk next to the tower, and checked biomes in unloaded chunks. Those rows were thrown away and both steps were re-run on a fresh server with the same seed. Only the re-run is in the CSV files.
* In B and D, two coverage rows were wrong in the first pass: `biomesoplenty:glowing_grotto` (a cave biome found at y=0 but tested at y=64) and `biomesoplenty:mystic_grove` (a small biome where the test point never landed inside it). Both were re-tested; see `retest/` and the report.
* /locate on 1.20.1 and 1.21.1 reports the start chunk's corner block (x*16, z*16).
* Network: piston-meta and piston-data (Mojang), maven.minecraftforge.net, maven.neoforged.net and Modrinth all worked. The NeoForge installer tried mirrors.neoforged.net and maven.creeperhost.net (blocked here) and fell back to maven.neoforged.net on its own. launcher.mojang.com was blocked but not needed. api.minecraftservices.com (player key server) was not reachable, which only gives a harmless "Failed to request yggdrasil public key" line at startup.
* Fixed jars were built with `./gradlew build` (Java 17 for 1.20.1, Java 21 for 1.21.1) from the fix branches. Before that, an unchanged build of each branch was checked to see if it worked here.
