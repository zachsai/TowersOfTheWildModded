# Java 21 build check: totw_modded-forge-1.21.11-1.1.2

- Fix commit (fix/player-feedback-totw-1.21.11-forge): 96ca2e7d8f8fb81e2f58250916a5915a63123e59 (parent bb701318)
- Merge commit (test/bulk-2026-12-14-1.21.11-forge): 8cb59ef242a458f8b725294da10979f629a53d6c (parents 25e4073f, 96ca2e7d)
- Tree (both branches): 4ac099c7818a0040948393a2d760737a1bfa6c62; git diff --stat between them: empty
- Build: ./gradlew clean build -> BUILD SUCCESSFUL (Gradle 9.5.0, JDK 21.0.13.1 toolchain)
- Jar: totw_modded-forge-1.21.11-1.1.2.jar
- SHA256: 0a5123139a2b77aec011c9f10f194f6de86d43f17ff28552c40334918bcc60d8

## build.gradle diff
```diff
diff --git a/build.gradle b/build.gradle
index 389e950..b28edd4 100644
--- a/build.gradle
+++ b/build.gradle
@@ -25,8 +25,8 @@ jar {
     }
 }
 
-// Mojang ships Java 25 to end users in 26.1+, so your mod should target Java 25.
-java.toolchain.languageVersion = JavaLanguageVersion.of(25)
+// Minecraft 1.21.11 runs on Java 21, so the mod must target Java 21.
+java.toolchain.languageVersion = JavaLanguageVersion.of(21)
 
 // Include generated resources
 sourceSets.main.resources { srcDir 'src/generated/resources' }
@@ -89,7 +89,7 @@ tasks.register('publishCurseForge', net.darkhax.curseforgegradle.TaskPublishCurs
     mainFile.changelogType = 'markdown'
     mainFile.addModLoader('Forge')
     mainFile.addGameVersion(minecraft_version)
-    mainFile.addJavaVersion('Java 25')
+    mainFile.addJavaVersion('Java 21')
     // CurseForge requires an environment tag
     mainFile.addGameVersion('Client')
     mainFile.addGameVersion('Server')
```

## Other Java version settings checked
- META-INF/mods.toml: no Java version field (modLoader javafml, loaderVersion [61,), minecraft [1.21.11,26.1)).
- pack.mcmeta / gradle.properties: no Java version setting.
- gradle-wrapper.properties: Gradle 9.5.0, no Java setting.
- .github/workflows/publish-curseforge.yml: already sets up Java 21 (temurin); no change needed.

## Class file versions
- Classes in jar: 1
- Distinct major versions: 65 (Java 21) x1
```
javap -verbose net.celsiusqc.totw_modded.TowersOfTheWildModded
  Compiled from "TowersOfTheWildModded.java"
public final class net.celsiusqc.totw_modded.TowersOfTheWildModded
  minor version: 0
  major version: 65
```

## Jar manifest / mods.toml
```
Manifest-Version: 1.0
Implementation-Version: 1.1.2

mods.toml: version="${file.jarVersion}" (resolves to 1.1.2)
```

## Dev server (./gradlew runServer --nogui, seed 12345, EULA accepted, no optional mods)
A temporary log line (not committed) printed the server JVM and the resolved tag.
```
[05:53:09] [Server thread/INFO] [minecraft/DedicatedServer]: Starting minecraft server version 1.21.11
[05:53:09] [Server thread/INFO] [minecraft/DedicatedServer]: Starting Minecraft server on *:25599
[05:53:14] [Server thread/INFO] [minecraft/DedicatedServer]: Done (5.094s)! For help, type "help"
[05:53:15] [Server thread/INFO] [TOTW-DEV/]: TAGDUMP #totw_modded:has_structure/ice_tower size=7 [minecraft:frozen_peaks, minecraft:grove, minecraft:ice_spikes, minecraft:jagged_peaks, minecraft:snowy_plains, minecraft:snowy_slopes, minecraft:snowy_taiga]
[05:53:15] [Server thread/INFO] [TOTW-DEV/]: SERVER JVM java.version=21.0.13.1 java.vm=OpenJDK 64-Bit Server VM /usr/lib/jvm/java-21-openjdk-amd64
[05:53:21] [Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:ice is at [1024, ~, -1264] (1542 blocks away)
[05:53:22] [Server thread/INFO] [minecraft/MinecraftServer]: The nearest totw_modded:regular is at [256, ~, -672] (659 blocks away)
[05:53:29] [Server thread/INFO] [minecraft/MinecraftServer]: Stopping server
```

## Errors in log
- No totw_modded errors or warnings.
- Environment-only, unrelated to the mod:
```
	at SECURE-BOOTSTRAP/io.netty.transport.classes.kqueue@4.2.7.Final/io.netty.channel.kqueue.Native.<clinit>(Native.java:76)
	at SECURE-BOOTSTRAP/io.netty.transport.classes.kqueue@4.2.7.Final/io.netty.channel.kqueue.Native.loadNativeLibrary(Native.java:159)
Caused by: java.lang.ExceptionInInitializerError: Exception java.lang.IllegalStateException: Only supported on OSX/BSD [in thread "Server thread"]
Caused by: java.lang.NoClassDefFoundError: Could not initialize class io.netty.channel.kqueue.Native
Caused by: java.net.UnknownHostException: api.minecraftservices.com
[05:53:08] [Yggdrasil Key Fetcher/ERROR] [mojang/YggdrasilServicesKeyInfo]: Failed to request yggdrasil public key
org.apache.logging.log4j.core.appender.AppenderLoggingException: java.lang.NoClassDefFoundError: Could not initialize class io.netty.channel.kqueue.Native
```
