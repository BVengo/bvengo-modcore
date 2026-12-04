# BVengo ModCore

Shared configuration and client UI library for BVengo's Minecraft mods.
Installed separately from the mods that require it.

## Installation

Place the matching Minecraft JAR in your `mods` folder. Each JAR supports both
Fabric and NeoForge. The 26.1 binary also supports 26.1.1 and 26.1.2.

## Running

Requires Java 25 and the ModKit source revision pinned in
`.github/workflows/build.yml`.

```sh
./gradlew -Pmodkit.includeBuild=../bvengo-modkit buildAll
```

Installable JARs are written to `build/libs`.
