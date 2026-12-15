# 1.21-fabric

| Field | Value |
|---|---|
| Branch | `1.21-fabric` |
| Head SHA | `ac671742b8200b2ad4bfaed146dcfd86bf9ffd3c` |
| Jar | `totw_modded-fabric-1.21-1.0.11.jar` |
| SHA-256 | `2560b2111f5d98d131c38538606d6621d104c24ef30e291acc3f95579c277db7` |
| Mod version (fabric.mod.json) | `fabric-1.21-1.0.11` |
| depends.minecraft | `~1.21` |
| depends.fabricloader | `>=0.15.11` |
| Class files | 1 |
| Class major versions (major: count) | 65: 1 |
| Expected major | 65 (Java 21) |
| Build | `./gradlew clean build` succeeded |

description (fabric.mod.json):

> This is an example description! Tell everyone what your mod is about!

Build notes: built with JDK 21.0.13 (`options.release = 21`). First attempts failed on HTTP 429 from repo.maven.apache.org; succeeded on retry 4 after backoff with `--refresh-dependencies`.
