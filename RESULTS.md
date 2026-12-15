# Ice tower biome fix — 26.1 / 26.1.1 backport results

| Base branch | Fix branch | Head sha | Jar | sha256 | Version | Dev check | Notes |
|---|---|---|---|---|---|---|---|
| `26.1-forge` | `fix/ice-snowy-26.1-forge` | `89440c15a8e8` | `totw_modded-forge-26.1-1.1.3.jar` | `b12bba9790b9357a253bc108c96639b1cbe59165626b591818fb46fe95207096` | 1.1.3 | PASS | Tag resolves to exactly the 7 snowy land biomes (Forge remove list applied); 8/8 locates in allowed biomes; regular tower locates; no totw_modded errors |
| `26.1.1-forge` | `fix/ice-snowy-26.1.1-forge` | `596d427f2810` | `totw_modded-forge-26.1.1-1.1.3.jar` | `c55a52301d39dae364f080331b79265ab6f4f155f03d9bef9614de5eece3ab02` | 1.1.3 | PASS | Tag resolves to exactly the 7 snowy land biomes (Forge remove list applied); 8/8 locates in allowed biomes; regular tower locates; no totw_modded errors |
| `26.1-neoforge` | `fix/ice-snowy-26.1-neoforge` | `b366dcf13f38` | `totw_modded-neoforge-26.1-1.1.2.jar` | `7ca8e3f6cee9405abcfc47468660428588ebb85600e463494d327fe0cfbb5be9` | 1.1.2 | PASS | Tag resolves to exactly the 7 snowy land biomes (NeoForge remove list applied); 8/8 locates in allowed biomes; regular tower locates; no totw_modded errors. File copied from origin/26.4-forge (origin/26.4-neoforge still has the older #c:is_cold/overworld version) |
