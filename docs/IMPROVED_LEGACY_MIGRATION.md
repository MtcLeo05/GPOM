# Improved Legacy split

Improved Legacy owns the player-facing QoL features previously shipped with GPOM. Each mod builds and loads independently on Minecraft 1.12.2 with Cleanroom 0.5.12-alpha. Both can be installed in the same instance.

| Area | Improved Legacy now provides |
| --- | --- |
| Startup and world entry | Early splash and pack label, Forge phase and registry progress, HEI recipe registration progress, world-loading overlay through the first world render. |
| Title screen | Startup duration, world-only screenshot capture on exit, background replacement for vanilla and CustomMainMenu. |
| Inventory | Handler-backed Baubles rail, paging, quick equip, Aether accessory slots and Cosmetic Armor visibility controls. The compact Baubles panel remains selectable. Inventory mutations run on the server. |
| Random Things / QuantumThings | Per-rune grid and brush settings, editor, painting, connection editing and rendering, oriented placement, previews and paper pattern copy/place. Supports the previous GPOM tile and pattern formats, including occupancy and connection bits. |
| HEI and Thaumcraft | Extended Crafting lower-tier transfers, Draconic Evolution fusion transfers, craftable-first ordering, the Salis Mundus recipe and missing-research navigation through ThaumicJEI. |
| Woot | Mob-drop pages, JER-derived and learned drops, factory caps, Blood Magic information, previews and paging. Optional table extraction and unsupported-function learning run from the standalone category. |
| Just Enough Calculation | Pinned draggable calculator and optional volatile-NBT matching. |
| JourneyMap | Waypoint dimension dropup and persistent ordered pins. |

GPOM retains its startup, render and world-entry profiling, optimizations, JourneyMap world-reference cleanup, broken-recipe crash guards and third-party compatibility repairs. The player-facing registrations, packet handlers, textures, language keys and configuration switches listed above have been removed from GPOM.

The standalone Gradle and Git project lives in the sibling directory `../ImprovedLegacy` in the local IntelliJ workspace. Open that directory in IDEA or run `./gradlew build` from it.

## Configuration and existing packs

Improved Legacy writes Forge feature settings to `config/improvedlegacy.cfg` and early-window settings to `config/improvedlegacy-splash.cfg`. On upgrade, it fills missing settings from `gpom-early.properties`. Its own settings take precedence. GPOM’s previous rune settings, overlay positions, waypoint pins and title screenshot remain readable.

Both sides of a multiplayer pack using the injected inventory rail need matching slot settings. Packs using the compact rail can select `baublesContainerRail=false`. Runtime optional-mod code is gated by host presence. Improved Legacy uses Forge and host APIs for public operations and scoped mixins for privately owned GUI state, container slots, rune geometry and lifecycle points. It ships no access transformer.

## Verification

The two offline Gradle builds passed. The distribution audit checked every configured mixin and scanned all class files for dependencies on the other mod. The live MeatballCraft instance was left on its previously installed artifact. Build hashes and test details are recorded in the local project resume state.

- GPOM alone and Improved Legacy alone each reached the title screen and loaded an integrated world with 46 vanilla inventory slots when optional equipment mods were absent. Improved Legacy imported the test pack’s previous rail columns, rune switch and splash settings.
- With both mods installed, the client and integrated server each had 65 inventory slots, including seven Baubles, eight Aether and four Cosmetic Armor slots. JourneyMap’s dimension selector rendered in game. The client returned to the main menu and saved the world screenshot.
- With the optional hosts installed and GPOM absent, HEI registered Extended Crafting and Draconic Evolution transfer handlers. The live recipe registry contained Salis Mundus and 109 Woot pages. The Woot category rendered its mob preview and item slots. The extraction run wrote its loot-table cache.
- An integrated-server interaction placed an 8×8 legacy compact rune pattern and copied it back to paper. The check verified rune colors and both saved connection masks. The integrated server also quick-equipped a real Baubles ring and transferred inventory items to a Draconic fusion core and injector. The fusion handler rejected a stale window ID. These two checks invoked the server handlers directly. The screenshot and JEC overlay were also inspected on the isolated client.

The tests used disposable profiles and saves. Dedicated multiplayer, end-to-end transfer clicks, all editor and research interactions, and Woot learner convergence still need playtesting. The production modpack has not been tested with this pair.
