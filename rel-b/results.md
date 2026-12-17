# rel-b release builds

## 1.21-neoforge
- expected sha: aadb86e701f57bbae73f1931b290b92e2cb54a7b
- built sha: aadb86e701f57bbae73f1931b290b92e2cb54a7b
- minecraft_version=1.21, mod_version=1.1.5
- JDK: OpenJDK 21.0.13.1
- build: SUCCESS (`./gradlew clean build --no-daemon`)
- jar: totw_modded-neoforge-1.21-1.1.5.jar (only jar in build/libs)
- size: 289642 bytes
- sha256: 5023a81eb9adffb43f599e8432443e12c711ce2f8e2f4d1e036f33f59aab7ec7
- metadata: META-INF/neoforge.mods.toml `version="1.1.5" #mandatory`
- manifest Implementation-Version: none (not needed, version is literal)
- class check: TotwConfig -> net/celsiusqc/totw_modded/config/TotwConfig.class; WaystoneConfigProcessor -> net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class; data/totw_modded/tags/block/tower_waystones.json; data/totw_modded/worldgen/processor_list/waystone_swap.json
- class major version: 65 (Java 21), all 3 mod classes
- net/blay09 / Balm / Waystones entries: 0
- errors: none
