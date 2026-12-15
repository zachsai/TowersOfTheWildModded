# Towers of the Wild Modded: 1.19.x tag spam fix results

Fixes: optional biome entries for other mods' biomes (no more "Couldn't load tag" errors), advancement root icon changed to lodestone (tree loads without Waystones). Fabric also drops the unused datagen entrypoint and gets a real description. Each folder has the jar exactly as Gradle built it, SHA256SUMS, and notes.md.

| Base branch | Fix branch | Head sha | Jar | sha256 | Version | Dev check | Notes |
|---|---|---|---|---|---|---|---|
| 1.19.2-fabric | `fix/tag-spam-1.19.2-fabric` | `86eb00089a67` | `totw_modded-fabric-1.19.2-1.0.7.jar` | `2e6f4e7a556b1cd6b581150f73d2332a19e28fb99d9f276123482eed04b17b92` | 1.0.7 | PASS | Tag errors 11 -> 0; advancements 1179 -> 1185; locate regular/ice OK; runDatagen OK before and after (old entry was empty, not crashing on 1.19) |
| 1.19.4-fabric | `fix/tag-spam-1.19.4-fabric` | `ac31849f5200` | `totw_modded-fabric-1.19.4-1.0.6.jar` | `e6eefba9b104fe5660e89dbe79dac515ce0b3fef68ebe25a7ec841dec49b59b3` | 1.0.6 | PASS | Tag errors 11 -> 0; advancements 1179 -> 1185; locate regular/ice OK; runDatagen OK before and after (old entry was empty, not crashing on 1.19) |
| 1.19.2-forge | `fix/tag-spam-1.19.2-forge` | `f25b24001349` | `totw_modded-1.19.2-1.0.6.jar` | `74e4641184686001138511151ec368d18a70f6987182cda94bb667a6f6cfcd59` | 1.0.6 | PASS | Tag errors 12 -> 0 (Forge wording; exact 'totw_modded' string is 0 both ways); advancements 1179 -> 1185; locate regular/ice OK; optional mods kept off dev runtime with a temporary compileOnly swap |
| 1.19.4-forge | `fix/tag-spam-1.19.4-forge` | `8863c5895b39` | `totw_modded-forge-1.19.4-1.0.6.jar` | `d5f0dc45b5084f74e8328f61588653f9807d2378b697628663ad483e3e177db5` | 1.0.6 | PASS | Tag errors 11 -> 0 (Forge wording); advancements 1179 -> 1185; locate regular/ice OK. Dev server needed temporary official 1.19.4 mappings because the committed Parchment 1.19.3 crashes (already on the branch, see notes) |

## Network
- maven.moddinglegacy.com: blocked by this environment (HTTP 403); listed in the Forge branches' build.gradle. Forge dev runs and builds still succeeded without it.
- repo.maven.apache.org: one-time HTTP 429 (rate limit) during the first setup; retried OK.
