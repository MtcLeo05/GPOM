# Changelog

## Unreleased

- Moved Dank Storage portable pickup, ArchitectureCraft sawbench materials, Blockcraftery double slopes, and SFM magic resources to Improved Legacy, preserving existing settings, slope data, and resource identifiers.
- Deferred the optional ArchitectureCraft framed-material mixin until mod discovery and retained interoperability with Improved Legacy slope lighting and rendering.
- Split player-facing quality-of-life features into the separate Improved Legacy project. Removed GPOM's loading and menu UI, Baubles accessory rail, Random Things rune editor, HEI transfer and Woot browsing features, JEC overlay, and JourneyMap waypoint controls along with their registrations, settings, assets, and network handlers.
- Retained GPOM's startup and world-loading instrumentation, optimization paths, and compatibility repairs. Added profiler mixins for world lifecycle and loading screens after extracting their UI hooks.
- Exposed previously JVM-only GPOM settings in the early properties files, keeping JVM arguments as overrides. Enabled HEI tooltip search by default. Existing explicit config values remain authoritative.
- Fixed SFM transformer initialization ordering, avoided loading AoA configuration classes for unrelated mods, and recomputed Thaumcraft transformer stack frames to address startup verification failures.
- Updated the feature catalog, migration notes, and synchronized example configuration files.

The builds pass. The split and additional migrations were exercised in isolated Cleanroom clients and integrated worlds; full-pack gameplay and dedicated multiplayer remain unverified.
