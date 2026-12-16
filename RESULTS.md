# Ice tower snowy-biome backport (26.3 / 26.4-neoforge) — results

Ice towers limited to 7 snowy land biomes (frozen_peaks, grove, ice_spikes, jagged_peaks, snowy_plains, snowy_slopes, snowy_taiga). Fix files copied byte for byte from 26.4-forge (Forge/NeoForge) and 26.4-fabric (Fabric). Dev check: headless dev server, seed 12345, no optional mods. Build: Java 25 (OpenJDK 25.0.5.1). No pull requests opened.

| Base branch | Fix branch | Head sha | Jar | sha256 | Version | Dev check | Notes |
|---|---|---|---|---|---|---|---|
| 26.3-forge | `fix/ice-snowy-26.3-forge` | `c631d18adfeecda695e34d178fb7ccc5ee7cab7a` | `totw_modded-forge-26.3-1.2.3.jar` | `9981ee5ed36c14450be7bf4e1851cf82ba48f896369e6cd3b32eb8ace6a55e61` | 1.2.3 | PASS | Tag = exactly 7; removes verified (snowy_beach from #c:is_snowy and all ocean/river/shore/taiga/windswept from #c:is_cold/overworld excluded); 10/10 locates in snowy land biomes; regular locates. |
| 26.3-neoforge | `fix/ice-snowy-26.3-neoforge` | `ec2f331939e863453a4da6b20f2453ff5afe4a3a` | `totw_modded-neoforge-26.3-1.2.2.jar` | `8cf414b2c7d5313a80fadd6ea1a34d69a953b75ff1dc61507c70bc9b451b48c7` | 1.2.2 | PASS | Tag = exactly 7; removes verified (snowy_beach from #c:is_snowy and all ocean/river/shore/taiga/windswept from #c:is_cold/overworld excluded); 10/10 locates in snowy land biomes; regular locates. |
| 26.3-fabric | `fix/ice-snowy-26.3-fabric` | `c9c33ccf3292d91b74cc25c527d5422025601ea4` | `totw_modded-fabric-26.3-1.2.2.jar` | `985b566add1d3a2e65df6734ff2dd8d9b5049b85619eed4ef4d28bf8556d9153` | 1.2.2 | PASS | Tag = exactly 7 (plain list, no remove key; old non-working fabric:remove dropped); 10/10 locates in snowy land biomes; regular locates. Only totw_modded warning: pre-existing Fabric SemVer notice on version string. |

Build environment note: Maven Central (repo.maven.apache.org) returned HTTP 429 Too Many Requests through the network proxy; runs and builds used a machine-local Gradle init script pointing Maven Central at Google's mirror (maven-central.storage-download.googleapis.com). Nothing in the repository was changed for this.
