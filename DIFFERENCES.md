# Differences from upstream Industrial Foregoing 3.6.40

This document records how Industrial Foregoing Refabricated differs from the upstream NeoForge
`1.21` branch (Industrial Foregoing 3.6.40). It is an unofficial Fabric port; fresh Fabric worlds are
the supported use case.

## Platform and packaging

- **Loader and API:** NeoForge 21.1.240 is replaced by Fabric Loader 0.17.x and Fabric API. The
  NeoForge API surface used by Industrial Foregoing and Titanium 4.0.57 is provided by the shared
  **Graft** shim ([The-Refabricators/Graft](https://github.com/The-Refabricators/Graft), git submodule
  at `graft/`, started from NeoPort by Acula Corporation), and Titanium itself is the vendored Fabric port (`titanium/`). Both
  are LGPL and are bundled as Jar-in-Jar mods with their license files preserved. Source builds need
  the submodule checked out (`git clone --recurse-submodules` or `git submodule update --init --recursive`).
- **Mod metadata:** The mod is named *Industrial Foregoing Refabricated* and is built as
  `industrialforegoing-fabric-1.21.1-3.6.40.0+mc1.21.1.jar`, where the trailing `.0` is the Fabric port
  revision. The mod id `industrialforegoing`, all
  block/item/fluid/entity/recipe ids, config names and translation keys are unchanged. `fabric.mod.json`
  replaces `META-INF/neoforge.mods.toml`; Fabric entrypoints, mixins and access wideners are used.
- **Dependencies:** Fabric API is the only external mod dependency. Titanium and Graft are embedded
  in the final jar; Graft in turn embeds Forge Config API Port (`v21.1.6-1.21.1-Fabric`, MPL-2.0) and
  the Energy API (`team.reborn.energy` 4.1.0, MIT) it uses. Their license files stay inside the bundled
  jars.
- **Mappings:** Official Mojang mappings, matching upstream, with Fabric Loom 1.17.19. No Parchment.
- **Legacy worlds:** A world saved by the earlier bundled NeoPort build loads normally; Minecraft logs one
  `Missing data pack neoport` warning and drops that old pack reference on the next save.
- **Config API classes:** Config annotations and definitions use the `net.neoforged.fml.config.ModConfig`
  and `net.neoforged.neoforge.common.ModConfigSpec` types supplied by the bundled Forge Config API Port
  jar. Those references are to Forge Config API Port's implementation of the config API, not to
  NeoForge; no NeoForge code or classes are loaded.
- **Datagen:** The upstream datagen providers are ported to Fabric's `fabric-data-generation-api-v1`
  under `src/datagen/java` (`com.buuz135.industrial.datagen.IndustrialDataGenerator`, registered under
  the `fabric-datagen` entrypoint). `./gradlew runDatagen` generates recipes, recipe advancements,
  tags, block loot tables, blockstates, and simple block-item models for blocks that do not already
  have an item model in `src/main/resources`. Existing hand-tuned item models (for example machine
  display transforms and the custom Transporter item model) are skipped via
  `BlockModelGenerators.skipAutoItemBlock`. Conditions are emitted directly as Fabric
  `fabric:load_conditions` by `TitaniumShapedRecipeBuilder`, `Titanium`'s `RecipeConditions` helper and
  Fabric `ResourceConditions` in the recipe classes. The regenerated resources are semantically
  equivalent to the original translated files; Fabric's canonical generator output changes key
  order/formatting, normalizes the old double-negated tag conditions to `fabric:tags_populated`, emits
  `x: 270` instead of `x: -90` for upward-facing machine variants, and uses Fabric's `fabric:remove`
  tag removal format. `scripts/translate_conditions.py` and its tests are kept for any legacy
  `neoforge:conditions` source JSON.

## Worlds, data packs and data conditions

- **No NeoForge save/datapack migration:** worlds, level data and datapacks created under the NeoForge
  version are not migrated or loaded. Fresh Fabric worlds are required. NeoForge data-fix entries and
  NeoForge capability/attachment NBT are not converted; this is a non-goal of the port.
- **Resource conditions:** Every `neoforge:conditions` block in shipped data is translated to
  `fabric:load_conditions` (340 JSON files), using `scripts/translate_conditions.py`:
  - `neoforge:item_exists` -> `fabric:registry_contains` on `minecraft:item`
  - `neoforge:tag_empty` / `neoforge:not(tag_empty)` -> Fabric tag conditions
  - `neoforge:mod_loaded` and other boolean/and/or/not trees -> Fabric resource conditions
  - The same recipes/advancements remain gated by the same mods, items and tags. `scripts/test_translate_conditions.py`
    covers the mapping.
- **NeoForge-only recipe builders:** the PneumaticCraft oil recipe builder was removed from the
  recipe datagen code because PneumaticCraft is NeoForge-only; its already-generated recipe JSON is
  shipped in `src/main/resources/data/industrialforegoing/recipe/laser_drill_fluid/oil.json` with a
  translated `fabric:all_mods_loaded` (`pneumaticcraft`) condition, so it activates only if a
  datapack/mod provides the fluid. No content that exists in the upstream 3.6.40 jar is intentionally
  dropped.

## Optional integrations

### JEI (Fabric) and EMI (Fabric)

- Both recipe viewers are ported to their Fabric API artifacts (`jei-1.21.1-fabric-api`,
  `emi-fabric`). Entrypoints are registered in `fabric.mod.json` (`jei_mod_plugin` for Industrial
  Foregoing and Titanium, `emi` for Industrial Foregoing).
- **Fluid ingredients:** NeoForge recipe viewers describe fluids in millibuckets; the Fabric versions
  describe them in droplets (1 mB = 81 droplets). All JEI fluid ingredients and fluid renderer
  capacities and all EMI fluid stacks are converted at the boundary (`JeiFluids`, `EmiFluids`).
  Recipe contents, amounts and machine categories are otherwise the same.
- **EMI synthetic recipe ids:** Fabric EMI requires synthetic (non-recipe-manager) recipe ids to
  start with `/`. Industrial Foregoing's synthetic EMI recipe ids were updated accordingly; NeoForge
  EMI tolerated the old ids without the leading slash.
- **Crafting/stonework data:** both viewers read recipes through the Fabric-loaded recipe manager and
  the same generated data as upstream.
- **Recipe shortcuts (not in upstream):** left-clicking a machine's work progress bar opens its recipes in
  EMI or JEI, with EMI preferred when both are installed. The hint and the click only exist when the viewer
  has recipes for that machine, so the ore washing machines have no shortcut until a mod adds ore dusts.
- **Laser lens tooltips (not in upstream):** a lens lists up to three ores it boosts and up to three fluids
  that require it, followed by a count of the rest. The list comes from the loaded recipes and does not need
  a recipe viewer. It does not check whether the current depth, biome or dimension suits a recipe.
- **Expanded recipe coverage (not in upstream):** both viewers also expose Material Stonework Factory crushing
  recipes, Pitiful Generator fuels (from the active fuel registry), the Biofuel Generator's biofuel output, and
  the Dye Mixer's dye inputs. Spores Recreator uses lava for Crimson/Warped fungi and water for mushrooms; the
  Mycelial Generator recipe ids are stable across reloads; the laser drill requirement icon uses a bundled
  texture instead of a missing `neoforge:` asset. Machine Outputs recipes are also registered as catalysts and
  workstations for their producing machines, so looking up the machine finds its outputs as well.
- **JEI bucket lookups (not in upstream):** JEI does not associate fluid ingredients with bucket items on
  Fabric, so every fluid recipe adds hidden bucket ingredients in the same input/output role. Looking up a
  bucket in JEI now finds recipes that produce or consume its fluid, matching EMI's built-in behavior.

### Patchouli (Fabric)

- The custom `industrialforegoing:dissolution` page type is registered with Patchouli's Fabric
  `ClientBookRegistry` during client setup, and the guide book is added to the core creative tab when
  Patchouli is installed.
- Two stale upstream guide-book references were corrected so the book loads without warnings:
  - the Addons entry icon now points to `industrialforegoing:range_addon_tier_11` (the actual
    registered item id; upstream referenced `range_addon11`), and
  - the Infinity Backpack entry now uses Patchouli's `patchouli:crafting` page for
    `industrialforegoing:infinity_backpack`, matching the actual 3.6.40 crafting recipe (upstream
    referenced a removed `dissolution_chamber/infinity_backpack` recipe).

### Curios replaced by Trinkets

Curios is NeoForge-only, so the Fabric port uses **Trinkets** for the two Curios items. The old
`plugin/curios` classes and Curios data files are removed.

- **Infinity Backpack** is worn in the Trinkets `chest/back` slot and registered with an item tag
  (`data/trinkets/tags/item/chest/back.json`). Its Trinkets renderer draws the backpack on the
  wearer's back with the same transforms as the old Curios renderer; its Trinket tick runs the
  backpack's `inventoryTick` (magnet, auto-pickup, auto-feeding).
- **Meat Feeder** is worn in the Trinkets `head/hat` slot and registered with an item tag
  (`data/trinkets/tags/item/head/hat.json`). Its Trinket tick runs the feeder's `inventoryTick` so it
  feeds the wearer from stored liquid meat. Upstream's Curios renderer for the Meat Feeder was
  commented out/TODO, so no renderer is registered.
- **Slots:** Trinkets' built-in `chest/back` and `head/hat` slot definitions are used. Entity slot
  assignment is added in `data/trinkets/entities/players.json` for `minecraft:player` and
  `minecraft:armor_stand`, mirroring the upstream Curios entity file.
- **Locator:** `PlayerInventoryFinder` gets a `trinkets` finder for the `chest/back` slot, so backpack
  UI opening/refill logic works through Trinkets like it did through Curios.
- **Without Trinkets:** the integration plugin is not constructed; no Trinkets classes load, no slot
  data is required, and the backpack/feeder still work from the normal player inventory (the
  main-inventory finder is always registered). If a world had a backpack in a Trinkets slot, that
  item is part of Trinkets' inventory data and is only visible again with Trinkets installed.

### FTB Chunks (Fabric)

- On NeoForge, FTB Chunks cancels `BlockEvent.BreakEvent`, which `BlockUtils.canBlockBeBroken` posts.
  FTB Chunks on Fabric does not observe NeoForge's event bus, so the Fabric plugin sets
  `BlockUtils.CLAIMED_CHUNK_CHECKER` using `FTBChunksAPI.api().getManager().getChunk(...) == null`, and
  `canBlockBeBroken` now consults that checker as well as the break event. This keeps claim protection
  over machines that break/place blocks (block breaker, block placer, fluid collector/placer, wither
  builder) and over machine explosions, not just explosions.
- When FTB Chunks is absent the checker's default allows all operations, as upstream.

### Jade (Fabric)

- Upstream has no Industrial Foregoing-specific Jade code, so the port adds a Jade block data and tooltip
  provider for Industrial Foregoing machines. It syncs active machine progress bars, active generator output
  per tick and the selected mining depth of laser bases from the server and renders progress as Jade progress
  bars, leaving energy and fluid tanks to Jade's built-in universal storage bars. The provider is registered
  only through Fabric's `jade` entrypoint and no Jade classes load without the mod.
- Graft also registers Fabric `FluidVariantAttributes` from NeoForge `FluidType` metadata, and all locales
  include the namespaced `block.industrialforegoing.<fluid>` keys used by vanilla `LiquidBlock` fluid blocks,
  so Jade displays fluid names rather than raw translation keys.

### NeoForge-only integrations disabled

These integrations are disabled on Fabric because the target mods or APIs do not exist here. Their
corresponding source code is either removed or kept as non-compiled/no-op stubs so it never loads and
never causes classloading errors:

- **CraftTweaker** — no Tinkers/recipe-manager hooks on Fabric.
- **PneumaticCraft: Repressurized** — its oil laser-drill recipe remains gated in the shipped data by
  a translated `mod_loaded` condition, so it is absent unless a datapack/mod provides the content;
  its NeoForge recipe builder is not run.
- **Mekanism** — integration disabled.
- **Apotheosis** — radial-mining suppression in the Infinity Drill is a no-op; the drill still
  performs its own area mining, but Apotheosis' radial affix is never suppressed because Apotheosis is
  not available on Fabric.
- **EMI extras** — in addition to the shared recipe categories, EMI has its own Machine Outputs
  category, brewing/anvil/laser drill catalysts, all mycelial generator workstations, ghost-slot drag
  and drop for conveyor/transporter filters, and component-aware comparisons for Infinity tools and
  addons.
- **Machine GUIs** — the Patreon/GitHub Sponsors donation button that upstream adds to every machine
  and generator GUI has been removed.
- Upstream plugin classes that were already commented out (Astral Sorcery, Farmer's Delight,
  Immersive Engineering, the Industrial Foregoing resource plugin, etc.) remain disabled exactly as
  upstream.

## Behavior and visual differences

- **Rarity:** NeoForge's extensible rarity enum is unavailable. Industrial Foregoing's custom machine
  frame rarities are mapped to the closest vanilla `Rarity` values. This is cosmetic: item name
  colors/tooltip rarity colors can differ slightly from the NeoForge version; machine behavior is
  unchanged.
- **Ore Laser Base with empty outputs:** a datapack laser recipe whose output tag has no items is skipped.
  Upstream fails on it while choosing an output.
- **Graft event shims:** Graft implements the subset of NeoForge hooks Industrial Foregoing and
  Titanium use. Where Fabric API has no equivalent event, the remaining hooks are intentional no-ops:
  - `EventHooks.onPotionAttemptBrew` / `onPotionBrewed` — Fabric API has no brew-attempt or brewed
    event, so these hooks remain no-ops and other mods cannot cancel or observe Potion Brewer brews.
    The Potion Brewer still mixes and consumes ingredients through vanilla `PotionBrewing`.
  - `EventHooks.finalizeMobSpawn` — calls vanilla `Mob.finalizeSpawn`, so mobs spawned by Mechanical
    Dirt receive their normal spawn finalization (variants, equipment, attributes and similar).
    Fabric API has no cross-mod spawn-finalization event, so other mods cannot veto or replace it.
  - `CommonHooks.onLivingDrops` — Fabric API has no living-drops event, so this extra-drops hook
    remains a no-op; the mob crusher still captures and inserts custom death loot as upstream does.
- **Dead handler removed:** upstream's `CocoaBeanRightClickHarvesting` handler was a no-op on this
  branch and was removed during the port.
- **Conveyor/transporter upgrade rendering:** upgrade quads are rendered by the existing block entity
  renderers from baked upgrade models cached through Fabric's model loading hooks, instead of
  NeoForge's `ModelData` wrappers. Client smoke verifies every unique attachment model for all valid
  facings/actions was baked with geometry (19 conveyor upgrade models, 36 transporter upgrade models),
  and that all upgrade items plus the conveyor and transporter block items have non-missing item
  models. Upgrade selection uses the same model IDs and facing/action mapping as upstream; conveyor
  and transporter gameplay logic is unchanged.
- **Custom OBJ/model loading:** Graft implements a minimal NeoForge model loader, including a small
  OBJ parser for the Catears cosmetic model and a `neoforge:fluid_container` bucket loader. The OBJ
  loader assumes the upstream coordinates are in 1/16-block units and renders without back-face
  culling. The Catears cosmetic now uses the same block-atlas cutout render path as upstream (so the
  baked sprite UVs match the texture) and its placement was checked in third-person front and back
  views in the client smoke world.
- **Fluid visuals:** the 10 fluid block/item models that upstream generated through NeoForge model
  generators are shipped as generated JSON and loaded by Graft's fluid container model plugin; fluid
  textures, bucket colors and machine tank rendering are verified by the client smoke test.
- **Generated vs hand-maintained resources:** edit code-generated recipes/tags/loot/blockstates via
  the datagen providers in `src/datagen/java` and run `./gradlew runDatagen`; edit hand-maintained
  assets (item models, textures, Patchouli book, lang) in `src/main/resources` directly. Do not commit
  `src/generated/resources/.cache/`.

## Development and verification notes

- **Smoke test hooks:** the dev client has a JVM-property-gated smoke hook
  (`-Dindustrialforegoing.smoke.openGui=true`) used by `scripts/run_client_smoke.sh` to open the
  nearest machine GUI and run optional-mod checks; it is inert unless that property is set. The same
  script uses `-PquickPlay=<world>` from the dev run configuration. Neither exists in upstream.
- **GameTests:** added Fabric GameTests (`src/main/java/com/buuz135/industrial/gametest/`) cover
  machine item/fluid/energy capabilities (NeoForge-style capabilities and Fabric transfer bridges),
  dissolution chamber processing and NBT round-trip, recipe conditions, item data components, and
  (when the mods are present) Trinkets slot/tick behavior and FTB Chunks claim protection. These are
  development tests, not extra gameplay content.
- **Optional mod matrix:** dedicated server and client smoke runs pass with all optional mods present
  (EMI default, JEI via `-Pjei`, and both via `-Pjei -Pemi`) and with `-PnoOptional`; the optional plugins are isolated so their
  classes never load when the corresponding mod is absent.
- **No publishing:** this repository contains the Fabric port only; no CurseForge/Modrinth publishing
  or upstream push is performed.
