# Release builds (rel-c)

## 26.2-neoforge

- expected sha: `dec69054d7a26280ec2e0b215f7e90dfae155bf8`
- cloned head: `dec69054d7a26280ec2e0b215f7e90dfae155bf8`
- built sha: `dec69054d7a26280ec2e0b215f7e90dfae155bf8`
- gradle.properties: `minecraft_version=26.2`
- gradle.properties: `mod_version=1.1.3`
- java: /opt/jdk-25.0.5.1+2
- build result: ok (first attempt hit HTTP 429 from repo.maven.apache.org, retried once)
- jar: `totw_modded-neoforge-26.2-1.1.3.jar`
- size: 288772 bytes
- sha256: `bb82ae68b40b68e484b6466967f9f55df1c9ee747686444382189c4e09813f2f`
- metadata file: META-INF/neoforge.mods.toml
- metadata version line: `5:version="1.1.3"`
- manifest Implementation-Version: none (version is literal, not ${file.jarVersion)}
- class check:
  - data/totw_modded/tags/block/tower_waystones.json
  - data/totw_modded/worldgen/processor_list/waystone_swap.json
  - net/celsiusqc/totw_modded/config/TotwConfig.class
  - net/celsiusqc/totw_modded/worldgen/WaystoneConfigProcessor.class
  - TotwConfig.class count=1
  - WaystoneConfigProcessor.class count=1
  - tower_waystones.json count=1
  - waystone_swap.json count=1
- class major version: major version: 69 (all mod classes: 3 69 )
- net/blay09 / Waystones / Balm content: none

