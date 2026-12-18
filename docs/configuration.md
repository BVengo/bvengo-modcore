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
