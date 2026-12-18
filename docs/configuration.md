# Configuration components

`ConfigOption` binds consumer-owned boolean, enum and integer values to native
Minecraft buttons and sliders. Bindings apply immediately. Each stores both its
default and its value when the editor opened, supporting reset and undo without
changing the consumer's schema. Conditional availability uses a `BooleanSupplier`.
Consumers supply translated enum labels and own all validation rules.

`ConfigCategory` and `ConfigGroup` organise bindings for `ConfigEditorScreen`.
The screen provides category selection, search within the selected category,
collapsible groups, bounded pages, per-setting reset, reset all and undo. Native
widgets supply keyboard input, narration and tooltips. Setting labels use the
binding key, and descriptions use `<key>.tooltip`. Category and group descriptions
follow the same convention. Consumer translations remain in consumer resources.

Extend the editor to add a preview widget during `init()`. `activeOptionKey()`
identifies the hovered or focused setting. Keep preview rendering and feature
behaviour in the consumer. Register the screen factory with `ConfigScreenRegistry`
to expose it from ModCore's settings screen.

Done and Escape invoke the supplied `SaveAction`. A failed save shows an error
and allows returning to the editor with its live values intact. Consumers should
use atomic persistence and report errors from the save callback.

`JsonConfigMigration` applies a caller-supplied JSON transformation. The callback
must validate all known settings before returning. Changes to an existing file
first create an exclusive backup with `Files.copy`, then use `JsonConfigStore`
to replace the file atomically where supported. Invalid files and existing backups
are never overwritten. The caller owns schema versions, alias rules, defaults and
unknown-field retention, and must serialise access to the file. A missing file is
transformed in memory without creating directories or files.

## Native API boundaries

Configuration bindings, category rules and persistence are shared across the
historical targets. `client.compat` contains the native text, identifier, widget,
input and screen boundaries. Before 1.20, `LegacyGuiGraphics` adapts pose-based
rendering and restores the caller's model-view and scissor state. Tooltips before
1.19.3 are drawn after the editor's widgets. A narrow widget accessor supplies
height and older hover access where vanilla lacks public methods.

Consumers should use these shared boundaries instead of copying native API
conditions into their feature rules. Native tab widgets are available from 1.19.4.
`ConfigEditorScreen` supplies its own category buttons on earlier versions.
