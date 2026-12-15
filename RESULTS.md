# Player feedback fixes: results

Each base branch got one fix branch (not merged, no PR). Each folder has the jar, SHA256SUMS and notes.md with the full test output.

| Base branch | Fixes | Fix branch | Fix head sha | Jar | sha256 | Build | Test |
|---|---|---|---|---|---|---|---|
| 1.20.1-forge | A, D | fix/player-feedback-totw-1.20.1-forge | `62c22322cadff89a92f43c11d6df3c0725adfa57` | `totw_modded-forge-1.20.1-1.0.7.jar` | `2fd0f41284df66ae0675ca2a3f660ad9cb740fb41a7e0cb34d7ccbef90c41302` | pass | pass: A, D verified (no optional mods: zero tag/advancement errors, 6 advancements; with mods: Aether/Ad Astra/Twilight biomes still in the tags) |
| 1.20.1-fabric | A, D, E | fix/player-feedback-totw-1.20.1-fabric | `8be58964cd5a86dc754f00d7bd3d7475eda2ef7a` | `totw_modded-fabric-1.20.1-1.0.7.jar` | `82ff1df3e6495d96d2042557a5740b6ec3d20ecfce424feb9d96c54e4c61ad72` | pass | pass: A, D, E verified with before/after dev runs (errors gone, 6 advancements load, datagen no longer crashes) |
| 1.21-forge | B, C (End + oceans), D, F | fix/player-feedback-totw-1.21-forge | `06ff5dc8b706872422d0e7fa96afec0954a20315` | `totw_modded-forge-1.21-1.0.10.jar` | `24adc6efddd255c1fc99ef3146abda0f93e2355534c40518cdfb5a66d4ba5994` | pass | pass: B, C, D verified in dev server; F not applicable on MC 1.21 (see notes) |
| 1.21-fabric | B, C (oceans), D, F | fix/player-feedback-totw-1.21-fabric | `1dcabd99963522016af98ffffcf642fc36a9de5a` | `totw_modded-fabric-1.21-1.0.11.jar` | `aa2602271c7349d3e66d252041f22d3393f6ea9bc37006891d22220c78c777be` | pass | pass: B, C, D verified; fabric:remove proven ignored, land-only list used; F not applicable on MC 1.21 |
| 1.21-neoforge | B, D, F | fix/player-feedback-totw-1.21-neoforge | `c8d9edcefac1f85de103174d88114ae33b570c3f` | `totw_modded-neoforge-1.21-1.1.3.jar` | `64b22926eef5cd33f2310991a12bd16b8ea719e0d08d0a7e2789208c7d3ff957` | pass | pass: B, D verified; shipped C confirmed working; F not applicable on MC 1.21 |
| 1.21.11-forge | C (oceans), D (verify), F | fix/player-feedback-totw-1.21.11-forge | `b7afaeae1cb15ffade78ca101fc407672afd3af1` | `totw_modded-forge-1.21.11-1.1.2.jar` | `90cbee72b16d6f03e811deebb79fd5c3ea94f3f7e6ea589849539ce8f6513fd2` | pass | pass: C, F verified in dev server (F before/after shown); D loads with zero errors (no change needed) |

## Findings for the team

1. **`fabric:remove` only works on newer Fabric API, not on 1.21.** The 26.3-fabric and 26.4-fabric ice tower
   fix uses `"fabric:remove"`. That key is handled by Fabric API's Tag API v1 (`TagRemovalInternals`), which is in
   the Fabric API those branches use (checked in fabric-api 0.169.0+26.3), so that fix uses a real key. It was not
   run in a 26.x dev server here (out of scope). On Fabric 1.21 (Fabric API 0.100.6) the key does not exist and is
   silently ignored: a test tag written exactly that way still contained cold_ocean, deep_cold_ocean,
   deep_frozen_ocean and frozen_ocean. So 1.21-fabric uses a land-only list instead. The Forge and NeoForge
   `"remove"` key works (checked on Forge 1.21, Forge 1.21.11 and NeoForge 1.21).
2. **F (towers above 320) needs a newer MC than 1.21 (1.21.11 has the start check).** On MC 1.21 `dimension_padding` exists but
   never skips the start piece, so it was not added on the three 1.21 branches (details in 1.21-forge/notes.md).
   The 1.21 jars declare `minecraft [1.21,)`, and issue #36 was on MC 1.21.10. A padding on those jars would
   help players on newer MC; that is a team decision.
3. Small choices made without asking (smallest safe option):
   - Root advancement criterion `{"item": ...}` changed to `{"items": ...}` on the 1.21 line to match 1.21.11-forge.
     Before, the old key was ignored and the root unlocked on any item; now it unlocks on a crafting table.
   - 1.20.1 tag files kept their meaningless top-level `"required": false`; only the entries changed.
