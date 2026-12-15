# Ice tower snowy-biome backport — results

Ice towers limited to 7 snowy land biomes (frozen_peaks, grove, ice_spikes, jagged_peaks, snowy_plains, snowy_slopes, snowy_taiga). Fix files copied byte for byte from 26.4-forge (Forge/NeoForge) and 26.4-fabric (Fabric). Dev check: headless dev server, seed 12345, no optional mods. Build: Java 25 (OpenJDK 25.0.5.1). No pull requests opened.

| Base branch | Fix branch | Head sha | Jar | sha256 | Version | Dev check | Notes |
|---|---|---|---|---|---|---|---|
| 26.1.2-forge | `fix/ice-snowy-26.1.2-forge` | `b20a1086667c67dac51d3db049539e0c8b52d31f` | `totw_modded-forge-26.1.2-1.1.3.jar` | `86627987c1e14be5b6575b3a6f1399d43b3e90b77d3fdf0141c89aeeb387abd6` | 1.1.3 | PASS | Tag = exactly 7; removes verified (snowy_beach from #c:is_snowy removed); 10/10 locates in snowy land biomes; regular locates. |
| 26.1.2-neoforge | `fix/ice-snowy-26.1.2-neoforge` | `431f32343db7add09ec419763005b538ac1547bb` | `totw_modded-neoforge-26.1.2-1.1.2.jar` | `81389063e6496f9968ec8d8c4379fe9d68f93f2a982d62a93b92dd8c7f7ecb5e` | 1.1.2 | PASS | Tag = exactly 7; removes verified; 10/10 locates in snowy land biomes; regular locates. Uses 26.4-forge file as instructed (26.4-neoforge's own file differs). |
| 26.1.2-fabric | `fix/ice-snowy-26.1.2-fabric` | `8400cd9e76e5447a758a5aaf72b67dbb7e3f2313` | `totw_modded-fabric-26.1.2-1.1.2.jar` | `07e55d0bb036c8d7bb60248999f63ec6ea3309765a0d17ab3fb0da19c7b8fb05` | 1.1.2 | PASS | Tag = exactly 7 (plain list); 10/10 locates in snowy land biomes; regular locates. Only totw_modded warning: pre-existing Fabric SemVer notice on version string. |
| 26.2-fabric | `fix/ice-snowy-26.2-fabric` | `815de01f486d425474e42649e57c0e3a8e0d5fa3` | `totw_modded-fabric-26.2-1.1.2.jar` | `1c6a96a9ece69a1a0d5e23d372f2fa3ea0be756a5f99737e30e679e7ccf7028d` | 1.1.2 | PASS | Tag = exactly 7 (plain list); 10/10 locates in snowy land biomes; regular locates. Only totw_modded warning: pre-existing Fabric SemVer notice on version string. |

Build environment note: Maven Central (repo.maven.apache.org) returned HTTP 429 Too Many Requests through the network proxy during the first runs; builds used a machine-local Gradle init script pointing Maven Central at Google's mirror (maven-central.storage-download.googleapis.com). Nothing in the repository was changed for this.
