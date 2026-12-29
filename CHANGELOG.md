# Changelog

## 1.21.1-3.6.40.0

- Ported Industrial Foregoing 3.6.40 from NeoForge to Fabric 1.21.1 with all blocks, items, fluids, machines, generators, conveyors, transporters, addons, Infinity tools, recipes, advancements, loot tables and textures preserved
- Bundled Fabric ports of Titanium 4.0.57 and Graft 1.0.0 (started from NeoPort, with Forge Config API Port and the Energy API) as Jar-in-Jar libraries
- Added Fabric optional integrations: JEI and EMI recipe categories with droplet-correct fluid amounts, the Patchouli guide book and custom Dissolution Chamber page, FTB Chunks claim protection, and a Trinkets replacement for Curios (Infinity Backpack in `chest/back`, Meat Feeder in `head/hat`)
- Translated all 340 condition-gated data files from `neoforge:conditions` to Fabric resource conditions
- Added Fabric data generation (`./gradlew runDatagen`) for recipes, recipe advancements, tags, block loot tables, blockstates and missing block-item models, writing to `src/generated/resources`
- Added headless Fabric GameTests and server/client smoke verification scripts, including optional-mod absence/presence checks
- Fixed fluid and entity localization across all bundled locales, and bridged NeoForge `FluidType` attributes to Fabric so Jade shows fluid names such as `Latex` instead of raw translation keys
- Fixed the Mob Crusher placement crash on production (intermediary-mapped) clients by calling `Mob.dropCustomDeathLoot` directly and making `ObfuscationReflectionHelper` mapping-aware
- Completed EMI support with Machine Outputs recipes, brewing/anvil/laser drill catalysts, mycelial generator workstations, ghost-slot drag and drop for conveyors/transporters, and component-aware tool/addon comparisons
- Removed the donation button from machine GUIs
- Rewrote the bundled NeoPort compatibility shim as Graft (`graft/`, `dev.xhyrom.graft`, mod id `graft`), with shared weak wrapper caches and transactions for the transfer bridges, a rewritten event bus, trimmed tags, reusable soil mixin checks, direct unit tests and lookup benchmarks; credited Acula Corporation (original NeoPort) and NeoForge in the metadata and `graft/NOTICE`
- Added a third-person/F5 hold pose and drilling animation for the Infinity Drill, with client/server drilling state sync for other players
- Added third-person poses and action animations for the Infinity Saw, Hammer and Launcher through the shared tool pose system
- Added a fourth version component reserved for Fabric port revisions (`1.21.1-3.6.40.0+mc1.21.1`)
- Added laser lens tooltips that list the ores a lens boosts and the fluids that require it, read from the loaded recipes
- Added a recipe shortcut to machine screens: left-click the work progress bar to open the machine's recipes in EMI or JEI
- Added optional Jade integration syncing live machine progress bars, active generator output and laser mining depth from the server alongside Jade's built-in energy and fluid bars
- Added the mod icon (`assets/industrialforegoing/icon.png`) to `fabric.mod.json`
- Expanded EMI/JEI integration: crushing recipes, Pitiful Generator fuels, Biofuel Generator output, Dye Mixer dye inputs, Machine Outputs catalysts for producing machines, and JEI bucket-to-fluid recipe lookups
- Fixed viewer-facing issues: laser drill requirement icon texture, Spores Recreator lava/water requirement, stable Mycelial Generator recipe ids, and the recipe shortcut on Pitiful and Biofuel generators
- Documented port differences and known limitations in `DIFFERENCES.md`
