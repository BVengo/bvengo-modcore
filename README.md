# BVengo ModCore

Shared configuration and client UI library for BVengo's Minecraft mods.
Installed separately from the mods that require it.

## Installation

Place the matching Fabric or NeoForge JAR in your `mods` folder. The 26.1 binary
also supports 26.1.1 and 26.1.2. Use separate binaries for 26.2 and 26.3.

## Running

Requires Java 25 and the ModKit source revision pinned in
`.github/workflows/build.yml`.

```sh
./gradlew -Pmodkit.includeBuild=../bvengo-modkit buildAll
```

Built JARs are collected in `build/libs`.
