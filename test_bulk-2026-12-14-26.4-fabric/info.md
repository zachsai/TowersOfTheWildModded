# test/bulk-2026-12-14-26.4-fabric

- Branch: `test/bulk-2026-12-14-26.4-fabric`
- Head SHA: `9fd0727b7d4ea4c064de4638c384349cf232a5c0`
- Build: SUCCESS (`./gradlew build`, Java 25, Gradle 9.9.4, Loom 1.20.1). First attempt hit HTTP 429 from repo.maven.apache.org; retry succeeded.
- Jar: `totw_modded-fabric-26.4-1.2.2.jar` (also produced: totw_modded-fabric-26.4-1.2.2-sources.jar, not delivered)
- SHA256: `5d1eecdb3f90c008eb81d878df60baa83f8886cf2e80dd4b06bfc0555d1aaab9`
- Minecraft: 26.4 (`minecraft: ~26.4`)
- Loader: Fabric, minimum `fabricloader >=0.20.1`
- Required dependencies (fabric.mod.json `depends`):
  - fabricloader: `>=0.20.1`
  - minecraft: `~26.4`
  - java: `>=25`
  - fabric-api: `*` (built against 0.169.3+26.4)
