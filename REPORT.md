**Verdict: PARTLY REAL. Towers do spawn with Terralith and with Biomes O Plenty, but about 30% fewer of them, because many of those mods' biomes (on 1.20.1 every Terralith and BOP desert and snowy biome) can never get a tower.**

# Towers of the Wild Modded with Terralith and Biomes O Plenty: test results

Tested 2026-12-15 on real headless dedicated servers, with the live release jars from Modrinth (hashes match) and the same seed (20261215) everywhere.

## Plain English summary

* **"Towers don't spawn at all" is not true.** On every combo the closest regular tower is 818 to 1136 blocks from spawn. /locate finds every tower type. All 40 checked towers per run really exist in the saved world files (520 of 520 across all 13 runs).
* **What players notice is real: fewer towers.** Without a biome mod, 47 of the 71 possible tower spots around spawn (a 6000 x 6000 block square) get a tower. With Terralith or BOP only 32 to 34 do. The "missing" spots sit in modded biomes the tower rules do not know about.
* **Why:** Towers decides where it may spawn with biome lists ("tags"). On 1.20.1 these lists only name vanilla biomes and vanilla groups. Terralith and BOP put their own deserts, snow biomes, plains and mesas into the Forge groups (`forge:is_desert`, `forge:is_snowy`, `forge:is_plains`) and the `c:` groups, which Towers 1.0.7 does not read. On 1.21.1 Towers already reads the `c:` desert, snowy, forest, taiga, mountain and badlands groups, so the gap is smaller (plains-type and savanna-type modded biomes only).
* **Terralith 2.5.1 (the issue #18 reporter's version) and 2.5.4 give exactly the same result.** Updating Terralith does not help.
* **No startup errors.** Every combo started cleanly. No "Couldn't load tag", no missing references, no Towers errors in the log. The only startup error line is the offline auth key server, which is normal in a test sandbox.
* **Fix made and tested (not merged, no PR):** two small tag-only changes, one per loader. With these mods they bring tower spots back to 41 to 45 of 71. Worlds without these mods are proven unchanged (same 47 towers in the same places, 0 vanilla biomes changed). Ice towers stay on snowy land only.

## Results per combo

"Tower spots" means the 71 places inside 6000 x 6000 blocks around spawn where the game can put a tower. Each one was generated and read from disk.

| combo | tower spots that got a tower | nearest tower to spawn | biome of that nearest tower | regular tower from spawn (issue #18 test) | modded biomes found in world | modded biomes that can never get any tower | Towers errors at startup |
|---|---|---|---|---|---|---|---|
| A0: 1.20.1 Forge, Towers only | **47 of 71** | 695 blocks (ocean_warm) | deep_lukewarm_ocean | 992 blocks | - | - | none |
| A: + Terralith 2.5.1 | **32 of 71** | 695 blocks (ocean_warm) | deep_lukewarm_ocean | 818 blocks | 81 | **42** | none |
| A2: + Terralith 2.5.4 | **32 of 71** | 695 blocks (ocean_warm) | deep_lukewarm_ocean | 818 blocks | 81 | **42** | none |
| B: + BOP 19.0.0.96 | **33 of 71** | 480 blocks (derelict_grass) | forest | 1136 blocks | 61 | **35** | none |
| C0: 1.21.1 NeoForge, Towers only | **47 of 71** | 695 blocks (ocean_warm) | deep_lukewarm_ocean | 992 blocks | - | - | none |
| C: + Terralith 2.6.2 | **33 of 71** | 695 blocks (ocean_warm) | deep_lukewarm_ocean | 818 blocks | 82 | **25** | none |
| D: + BOP 21.1.0.14 | **34 of 71** | 480 blocks (derelict_grass) | forest | 818 blocks | 61 | **24** | none |

Towers per type inside the square:

| combo | regular | derelict_grass | jungle | derelict | ocean_warm | ocean | ice | desert | badlands |
|---|---|---|---|---|---|---|---|---|---|
| A0 | 23 | 11 | 8 | 0 | 4 | 1 | 0 | 0 | 0 |
| C0 | 23 | 11 | 8 | 0 | 3 | 2 | 0 | 0 | 0 |
| A, A2 | 19 | 6 | 1 | 1 | 5 | 0 | 0 | 0 | 0 |
| B | 16 | 4 | 7 | 1 | 4 | 1 | 0 | 0 | 0 |
| C | 20 | 6 | 1 | 1 | 3 | 2 | 0 | 0 | 0 |
| D | 17 | 4 | 7 | 1 | 3 | 2 | 0 | 0 | 0 |

There is no ice, desert or badlands tower in the square even without mods, because this seed has little of those biomes near spawn. Further out, /locate finds all of them on every combo (desert 5227 to 6109 blocks from spawn, ice 5736 to 8592, badlands 4408 to 6698). Full numbers are in `data/<combo>/locate_structures.csv`.

### Issue #18 check ("added Terralith biomes ... towers won't spawn; same seed without Terralith spawns towers")
On combo A (Terralith 2.5.1) `/locate structure totw_modded:regular` from 0,0 finds a tower **818 blocks away**, so yes within 5000 and within 10000. The tower is really in the world (chunk data checked). The report as written is not reproduced. The likely real experience is "fewer towers, and none in Terralith deserts, snow or highlands". Also, the reporter's Forge 47.2.0 cannot run this BOP version at all (BOP 19.0.0.96 needs Forge 47.3.0 or newer).

### Which modded biomes can never get a tower (live jars)

* **A / A2, Terralith on 1.20.1 (42):** every Terralith desert (desert_canyon, desert_oasis, desert_spires, lush_desert, sandstone_valley), every Terralith snow biome that is not a taiga, forest or mountain (cold_shrubland, gravel_desert, ice_marsh, snowy_badlands, rocky_shrubland, frozen_cliffs, glacial_chasm), Terralith mesas (ancient_sands, red_oasis, warped_mesa, white_mesa), savanna and plains highlands (alpine_highlands, arid_highlands, ashen_savanna, brushland, highlands, hot_shrubland, savanna_slopes, shrubland, steppe), plus basalt_cliffs, blooming_plateau, blooming_valley, granite_cliffs, gravel_beach, orchid_swamp, shield_clearing, skylands (4), stony_spires, valley_clearing, volcanic_crater, warm_river, windswept_spires, yosemite_cliffs.
* **B, BOP on 1.20.1 (35):** every BOP snow biome (auroral_garden, cold_desert, muskeg, snowblossom_grove, snowy_coniferous_forest, snowy_fir_clearing, snowy_maple_woods), both BOP deserts (dryland, lush_desert), BOP plains (grassland, lavender_field, lush_savanna, overgrown_greens, pasture, prairie, rocky_shrubland, scrubland, shrubland), plus bayou, dune_beach, forested_field, glowing_grotto (cave), gravel_beach, marsh, moor, old_growth_woodland, origin_valley, spider_nest (cave), tropics, volcanic_plains, volcano, wasteland, wasteland_steppe, wetland, wintry_origin_valley.
* **C, Terralith on 1.21.1 (25):** deserts and snow are covered here. Missing are the plains and savanna highlands (alpine_highlands, arid_highlands, brushland, highlands, hot_shrubland, shrubland, steppe), plus basalt_cliffs, blooming_plateau, granite_cliffs, gravel_beach, lush_valley, mirage_isles, orchid_swamp, shield_clearing, skylands (4), valley_clearing, warm_river, warped_mesa, white_cliffs, yellowstone, yosemite_cliffs.
* **D, BOP on 1.21.1 (24):** deserts and snow are covered. Missing are BOP plains (grassland, lavender_field, lush_savanna, overgrown_greens, pasture, prairie, rocky_shrubland, scrubland, shrubland), plus bayou, dune_beach, forested_field, glowing_grotto (cave), gravel_beach, marsh, old_growth_woodland, origin_valley, spider_nest (cave), tropics, volcanic_plains, wasteland, wasteland_steppe, wetland, wintry_origin_valley.

These match the static analysis almost exactly (regular tower: 32 / 35 Terralith biomes; ice: 0 on 1.20.1, 18 Terralith and 7 BOP on 1.21.1; desert: 0 on 1.20.1, 6 Terralith and 2 BOP on 1.21.1). The working theory is confirmed.

Most empty tower spots near spawn are oceans and beaches, the same in every world. The extra empty spots with mods are in exactly these biomes: Terralith alpine_highlands, brushland, steppe, highlands, arid_highlands, hot_shrubland, gravel_desert; BOP prairie, overgrown_greens, lavender_field, grassland, shrubland, scrubland, volcanic_plains, old_growth_woodland.

## The fix (two branches pushed, no PR opened)

Only `data/totw_modded/tags/worldgen/biome/has_structure/*.json` and `mod_version` changed. Every new entry is `required: false`, so nothing breaks when Terralith or BOP is missing.

**fix/terralith-bop-biome-tags-1.20.1-forge** (version 1.0.8, jar in `fix-terralith-bop-biome-tags-1.20.1-forge/`)
* desert tower: + `#forge:is_desert` (Terralith's 5 deserts, BOP dryland and lush_desert)
* ice tower: + `#forge:is_snowy`, then removes all oceans, rivers, beaches, stony shore, plus grove and jagged_peaks. So it gains only modded snowy land biomes, and vanilla stays exactly as before. Checked: no ocean, river, beach or End biome gets an ice tower.
* badlands tower: + `#c:badlands` (Terralith ships this group on Forge too: ancient_sands, bryce_canyon, painted_mountains, red_oasis, warped_mesa, white_mesa)
* regular tower: + `#forge:is_plains` and `#c:savanna`, minus `minecraft:snowy_plains` (so vanilla snowy plains keep only ice towers, as before)
* Forge 1.20.1 understands `remove` in tag files. This was checked in the Forge 47.4.29 TagFile class and proven by the test.

**fix/terralith-bop-biome-tags-1.21-neoforge** (version 1.1.4, jar in `fix-terralith-bop-biome-tags-1.21-neoforge/`)
* regular tower only: + `#c:is_plains` and `#c:is_savanna`, minus vanilla savanna_plateau and windswept_savanna (so vanilla stays exactly as before). The ice tower is not touched.

Results with the fixed jars (same seed; same tests 1, 2 and 6, plus the tower-spot scan and biome matrix):

| combo | tower spots before -> after | modded biomes that can never get a tower, before -> after | regular tower from spawn after | located towers really in world | vanilla biomes changed |
|---|---|---|---|---|---|
| 1.20.1 Towers only | 47 -> **47** (same spots, same towers) | - | 992 blocks | 40 of 40 | **0** |
| 1.20.1 + Terralith 2.5.1 | 32 -> **41** | 42 -> **19** | 480 blocks | 40 of 40 | **0** |
| 1.20.1 + BOP | 33 -> **43** | 35 -> **18** | 992 blocks | 40 of 40 | **0** |
| 1.21.1 Towers only | 47 -> **47** (same spots, same towers) | - | 992 blocks | 40 of 40 | **0** |
| 1.21.1 + Terralith 2.6.2 | 33 -> **42** | 25 -> **20** | 480 blocks | 40 of 40 | **0** |
| 1.21.1 + BOP | 34 -> **45** | 24 -> **15** | 992 blocks | 40 of 40 | **0** |

`tools/cmp.py` prints the biome-by-biome before/after lists. The per-biome matrices are in each folder's `coverage_matrix.csv`.

Side effects to know about:
* Terralith rocky_shrubland is in both the plains and the snowy groups, so on 1.20.1 it can now get a regular or an ice tower.
* On 1.20.1 the ice tower now also accepts Terralith snowy_badlands and gravel_desert (Terralith marks both as snowy).
* The fixed jars were only tested with Terralith and BOP, not with other biome mods.

Still not covered after the fix (proposal only, not changed): BOP old_growth_woodland and wetland biomes (bayou, marsh, wetland, moor); Terralith cliffs (basalt, granite, white, yosemite), skylands, blooming_plateau and blooming_valley; steppe on 1.20.1; hot_shrubland, shrubland and warped_mesa on 1.21.1 (Terralith 2.6.2 does not put these in any `c:` group Towers could use). Oceans, rivers and beaches stay empty on purpose.

## What is in this branch

* `data/<combo>/`: raw results for A0, A, A2, B, C0, C, D.
  * `locate_structures.csv` (test 1)
  * `located_towers_verified.csv` (test 2: chunk data proof and biome)
  * `grid_cells_6000.csv` (every possible tower spot, generated and read from disk)
  * `biome_locate.csv` (test 3)
  * `coverage_matrix.csv` (test 4)
  * `rcon_commands.log` (every command and its raw reply)
  * `log_excerpt.txt` and `mods_loaded.txt` (trimmed server log)
  * `mods_sha256.txt`
* `fix-terralith-bop-biome-tags-1.20.1-forge/` and `fix-terralith-bop-biome-tags-1.21-neoforge/`: the fixed jar, `SHA256SUMS`, and the same results with the fixed jar.
* `retest/`: re-runs of two BOP biome rows (see below).
* `tools/`: the scripts used. `COMMANDS_AND_VERSIONS.md`: exact versions, hashes, settings and commands.
* No mod jars except the two fixed Towers jars, no server files, no world data. The RCON password was random per server and is not stored anywhere in this branch.

## Things that went wrong or could not be done

* Java 17 was not installed. It was installed from the Ubuntu package mirror (OpenJDK 17.0.21).
* Two test-side mistakes, found and corrected:
  * In the first control pass, tests 2 and 4 read the chunk next to the tower and checked unloaded chunks. Both were re-run, and only good data is in the CSVs. The old lines are still in the A0 and C0 `rcon_commands.log`.
  * In B and D, `biomesoplenty:glowing_grotto` (a cave biome) and `biomesoplenty:mystic_grove` were tested at a wrong spot. They were re-tested in `retest/`. Corrected result: glowing_grotto gets no tower, mystic_grove does get regular towers. The `coverage_matrix.csv` rows were replaced, and each replaced row says so.
* Not found by `/locate biome` within range on this seed, so not tested for coverage: Terralith alpha_islands, alpha_islands_winter, and on 1.20.1 skylands and mountain_steppe. Terralith `cave/*` biomes and BOP nether and End biomes were skipped on purpose.
* For chunks not generated yet, /locate's answer is only a prediction. Every answer that was checked turned out right (520 of 520).
* The comparison with the no-mod worlds is not one-to-one: Terralith and BOP change the terrain, so the same seed gives a different world. It only shows density.
* Distant Horizons (mentioned on #28) was not tested.
* Waystones was not needed. No startup error asked for it.
