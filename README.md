# BVengo ModCore

A standalone shared library mod for BVengo's Minecraft mods. ModKit manages the
build. ModCore provides runtime code and is installed separately from consumers.

## Targets and build

Requires Java 25 and Gradle 9.6.0. Targets Minecraft 26.1, 26.2 and 26.3 on Fabric
and NeoForge, with a separate JAR for each game version and loader. Compatibility
ranges stop at the next game version.

From this directory:

```sh
./gradlew -Pmodkit.includeBuild=../bvengo-modkit buildAll
```

Binary and source JARs are collected in `build/libs/`. The Gradle wrapper belongs
to this repository. ModKit is supplied explicitly as a composite build, or through
`modkit.repository` after installing its Gradle plugins in a Maven repository.
CI uses ModKit's reusable build workflow pinned to the matching source commit.

## Configuration storage

`JsonConfigStore<T>` is common code with no client or loader dependencies. It uses
Minecraft's Gson library. Pass the config path from the consumer's loader entry
point and supply any custom Gson adapters.

```java
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import dev.bvengo.modcore.config.JsonConfigStore;
import java.io.IOException;
import java.nio.file.Path;

public final class ExampleConfig {
    public record Settings(boolean enabled) {}

    public static Settings load(Path configDirectory) throws IOException {
        JsonConfigStore<Settings> store = new JsonConfigStore<>(
                configDirectory.resolve("example.json"),
                new GsonBuilder().setPrettyPrinting().create(),
                TypeToken.get(Settings.class));

        return store.load(() -> new Settings(true));
    }
}
```

Missing files return fresh defaults without creating files. Malformed, empty and
null JSON raises `JsonParseException`. Read errors propagate as `IOException`.
Neither case silently replaces the config with defaults.
`save(value)` writes UTF-8 to a sibling temporary file before replacing the
destination, using an atomic move where supported. Serialisation failures preserve
the existing file and remove the temporary file. The fallback replacement is not
atomic and does not guarantee recovery from power loss.

Consumers own semantic validation, schema migration, logging and recovery. Existing
config filenames and formats should remain unchanged when adopting this helper.
Callers must serialise concurrent reads and writes.

## Client UI

All UI APIs live in `dev.bvengo.modcore.client`, under `src/client/java`. Reference
them only from client code.

Register config screens during consumer client initialisation:

```java
import dev.bvengo.modcore.client.config.ConfigScreenRegistry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import java.util.function.Function;

public final class ExampleClient {
    public static void register(Function<Screen, Screen> screenFactory) {
        ConfigScreenRegistry.register(
                Identifier.fromNamespaceAndPath("example", "settings"),
                Component.translatable("example.settings.title"),
                screenFactory);
    }
}
```

Factories receive their parent and must create a fresh screen. Duplicate IDs fail
instead of replacing another registration. Register and access screens on the
client thread. ModCore's config screen lists registered consumers with pagination.
It opens from Mod Menu on Fabric and the mod list on NeoForge. Consumers can also
keep their own loader config-screen integrations. Mod Menu is optional. Fabric API
is not required by ModCore.

`SpriteToggleButton` accepts a narrated label, initial selection, change callback
and `ButtonSprites`. It updates selection before notifying the consumer.
`setSelected` updates the display without calling the callback. Mouse hover and
keyboard focus use the highlighted sprites. Consumers retain their textures and
tooltips. `ButtonSprites.forButton` supports the existing `<name>_button_on`,
`<name>_button_off` and corresponding `_hovered` sprite names in any namespace.

## Consumer dependency contract

Use an ordinary Gradle `implementation` dependency on the matching loader and
game-version artifact. Do not use Loom `include`, NeoForge Jar-in-Jar, shading or
copy ModCore classes into consumers. ModKit is a build dependency and must not
be declared as a runtime mod dependency.

ModKit's Maven publication coordinates are:

```text
dev.bvengo:bvengomodcore-fabric:0.1.0-mc26.3
dev.bvengo:bvengomodcore-neoforge:0.1.0-mc26.3
```

Use `26.1` or `26.2` for the other targets. These artifacts are not published yet.
For local consumer work, `:26.3-fabric:publishToMavenLocal` or the matching target
installs an artifact without uploading it. Add `mavenLocal()` to that consumer's
repositories explicitly. Avoid wildcard versions and use the exact target.

Consumers must also declare a required loader dependency on `bvengomodcore`.
For this initial API, Fabric's dependency range is `>=0.1.0 <0.2.0` and NeoForge's
range is `[0.1.0,0.2.0)`. The loaded mod version is `0.1.0`. Archive filenames and
Maven coordinates retain ModKit's game-version suffix. Loader dependency checks
and game compatibility checks both apply.

Fabric consumers can use this manifest declaration:

```toml
[metadata.fabric.depends]
bvengomodcore = ">=0.1.0 <0.2.0"
```

For NeoForge, add this to the consumer's loader descriptor, replacing `example`
with its mod ID. ModKit's generated NeoForge metadata currently supports only
Minecraft and NeoForge dependencies, so consumer integration needs an explicit
descriptor or an extension to ModKit before migration:

```toml
[[dependencies.example]]
modId = "bvengomodcore"
type = "required"
versionRange = "[0.1.0,0.2.0)"
ordering = "NONE"
side = "BOTH"
```

On each consumer's Modrinth release, declare ModCore's actual project or compatible
version ID with `dependency_type = "required"`. Do not mark it `embedded`. This
distribution relationship is separate from the loader descriptor and Gradle
dependency. Modrinth-aware installers can resolve it, while manual installations
still require the separate ModCore JAR. See the [Modrinth version API](https://docs.modrinth.com/api/operations/createversion/),
[Fabric mod metadata](https://docs.fabricmc.net/develop/loader/fabric-mod-json)
and [NeoForge mod files](https://docs.neoforged.net/docs/gettingstarted/modfiles/).

## Status

This is the initial API. Existing mods have not been migrated. Automated checks
cover JSON persistence, screen registration, sprite selection, toggle callbacks
and narration. All declared targets compile both common and client code. In-game
UI, optional Mod Menu behaviour and dedicated-server loading still need runtime
validation before release.

No project, Maven repository or release destination is configured. Publication
requires a licence decision, actual Modrinth IDs, runtime checks and a consumer
migration that exercises the APIs. Metadata retains all rights reserved until a
licence is selected.
