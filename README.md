# BVengo ModCore

Shared configuration and client UI library for BVengo's Minecraft mods.
Installed separately from the mods that require it.

See [configuration components](docs/configuration.md) for the native editor and
JSON migration contracts.

## Installation

Place the matching Minecraft JAR in your `mods` folder. See [mod.toml](mod.toml)
for supported Minecraft versions and loaders.

## Running

Requires Java 25 and the ModKit source revision pinned in
`.github/workflows/build.yml`.

```sh
./gradlew -Pmodkit.includeBuild=../bvengo-modkit buildAll
```

Installable JARs are written to `build/libs`.
