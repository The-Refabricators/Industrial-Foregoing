<h1 align="center">
  <img src=".github/logo.png" alt="Industrial Foregoing Refabricated" width="720">
</h1>

<div align="center">

[![github](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/github_vector.svg)](https://github.com/The-Refabricators/Industrial-Foregoing)

![fabric](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/fabric_vector.svg)

[![Support Buuz135 (original author) on Patreon](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/donate/patreon-singular_vector.svg)](https://www.patreon.com/buuz135)
[![Support the refabricator on Ko-fi](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/donate/kofi-singular-alt_vector.svg)](https://ko-fi.com/xhyrom)

<!-- Support buttons: can be moved to a dedicated section or site later if preferred. -->

</div>

**Industrial Foregoing Refabricated** is an unofficial Fabric 1.21.1 port of
[Industrial Foregoing](https://github.com/InnovativeOnlineIndustries/Industrial-Foregoing) 3.6.40, bringing its
machines, generators, transport, storage and automation tools to Fabric.

## What is Industrial Foregoing Refabricated?

Industrial Foregoing automates everything from farming and mob spawning to ore processing, fluids, power
generation and item/energy teleportation. Refabricated keeps the full 3.6.40 content set — machines,
conveyors, transporters, generators, addons, Infinity tools, the guide book, recipes, advancements and
loot tables — and runs it on Fabric API through the bundled Fabric port of Titanium and the shared
[Graft](https://github.com/The-Refabricators/Graft) compatibility layer.

<p align="center">
  <img src=".github/screenshots/machine-gui.png" alt="An Industrial Foregoing machine GUI opened in game" width="720">
</p>

## How do I use it?

1. Install **Minecraft 1.21.1**, **Fabric Loader 0.16.10+**, **Java 21** and **Fabric API**.
2. Drop `industrialforegoing-fabric-1.21.1-3.6.40.0+mc1.21.1.jar` into your `mods` folder. Titanium, Graft,
   Forge Config API Port and the Energy API are bundled inside the jar.
3. Optionally add any of the integrations below — the mod works without them.
4. Machine and item configs are generated in `config/industrialforegoing/` on first launch. The Infinity
   Backpack can be opened with the **Open Infinity Backpack** keybind.

The Infinity Backpack is Industrial Foregoing's own portable storage: a world-saved item inventory with
configurable stack size, energy storage, three fluid tanks (biofuel, essence and liquid meat), magnet and
auto-pickup modes, and automatic feeding. It also has a placeable block form. When **Trinkets** is installed
the backpack can be worn in the `chest/back` slot and the Meat Feeder in `head/hat`.

## Supported versions

| Minecraft | Fabric | Quilt |
| --- | :---: | :---: |
| 1.21.1 | ✅ | not tested |

Required mods: [Fabric API](https://modrinth.com/mod/fabric-api). Everything else the mod needs is bundled
inside the mod jar. Fresh Fabric worlds and datapacks are supported (see [DIFFERENCES.md](DIFFERENCES.md)).

## Optional integrations

| Mod | Version used in development | What it adds |
|---|---|---|
| JEI (Fabric) | 19.21.0.247 | Recipe categories for Industrial Foregoing machines, with bucket-to-fluid lookups |
| EMI (Fabric) | 1.1.20+1.21.1 | Recipe categories for Industrial Foregoing machines, with item and fluid lookups |
| Jade (Fabric) | 15.11.1+fabric | Server-synced machine progress bars, active generator output and laser depth (alongside Jade's energy and fluid bars) |
| Patchouli (Fabric) | 1.21.1-93-FABRIC | In-game guide book and the custom Dissolution Chamber recipe page |
| Trinkets | 3.10.0 (+ Cardinal Components API 6.1.2) | Wearing the Infinity Backpack in `chest/back` and Meat Feeder in `head/hat` (replaces Curios) |
| FTB Chunks (Fabric) | 2101.1.25 (+ FTB Library 2101.1.41, FTB Teams 2101.1.12, Architectury 13.0.11) | Claim protection for machines and explosions |

JEI and EMI can be used together, but only one recipe viewer is needed. When both are installed in a dev run,
EMI's JEI bridge can log duplicate synthetic recipe warnings for shared block/item tag recipes.

### Finding recipes in game

- Hover a laser lens to see which ores it boosts and which fluids need it. This works without a recipe viewer.
- With EMI or JEI, press the viewer's Uses key (`U` by default) on a lens to see depths, biomes, dimensions and
  required mobs for each recipe.
- Left-click the work progress bar in a machine's screen to open that machine's recipes. The bar's tooltip says so
  when there are recipes to show. EMI is used when both viewers are installed.
- Recipes cover every Industrial Foregoing recipe type, including Material Stonework Factory crushing, Pitiful
  Generator fuels and Biofuel Generator output. Machine Outputs recipes list the items and fluids produced by
  mob, animal and fluid-collecting machines, and all machines with recipes appear as catalysts/workstations in the
  recipe viewers.
- Fluid-producing and fluid-consuming recipes link their buckets in JEI, so looking up a bucket finds recipes that
  make or use its fluid.
- With Jade installed, looking at a machine shows live server-synced progress bars, active generator output per
  tick, and the selected mining depth on laser bases, alongside Jade's built-in energy and fluid bars.

## Configuration

Config files are generated on first launch in `config/industrialforegoing/`:

- `client-config.toml`
- `item-core.toml`
- `machine-core.toml`
- `machine-generator.toml`
- `machine-agriculture-husbandry.toml`
- `machine-misc.toml`
- `machine-resource-production.toml`

They are the same Forge Config API Port / Titanium TOML configs as upstream, with the same keys and defaults.

## Building from source

Requires JDK 21 and a checkout with submodules (`git clone --recurse-submodules`, or
`git submodule update --init --recursive`). The Gradle wrapper is included.

```bash
./gradlew build
```

The mod jar is written to `build/libs/industrialforegoing-fabric-1.21.1-3.6.40.0+mc1.21.1.jar`. Titanium and
Graft are embedded in `META-INF/jars/`; Forge Config API Port and the Energy API are embedded inside the
Graft jar, so Fabric API is the only external mod dependency.

Other useful Gradle tasks:

```bash
./gradlew :graft:build :titanium:build   # build the library module and Titanium on their own
./gradlew runDatagen                       # regenerate recipes, tags, loot tables, blockstates and missing item models
./gradlew runClient                        # dev client
./gradlew runServer                        # dev dedicated server
```

The dev run directory is `run/`. By default the dev runtime includes Trinkets, Patchouli, FTB Chunks, Jade and EMI.
Additional Gradle properties choose the optional mod set for a dev run:

| Property | Effect |
|---|---|
| *(none)* | Trinkets, Patchouli, FTB Chunks, Jade and EMI |
| `-Pjei` | Trinkets, Patchouli, FTB Chunks, Jade and JEI instead of EMI |
| `-Pjei -Pemi` | Trinkets, Patchouli, FTB Chunks, Jade, JEI and EMI |
| `-PnoOptional` | None of the optional mods |

### Data generation

The mod uses Fabric's data generation API (`fabric-data-generation-api-v1`). The entrypoint is
`com.buuz135.industrial.datagen.IndustrialDataGenerator` (registered under `fabric-datagen` in
`fabric.mod.json`) and lives in the `datagen` source set (`src/datagen/java`).

```bash
./gradlew runDatagen
```

`runDatagen` writes the Fabric-format data pack/resource pack output into `src/generated/resources`, which is
also on the main resource path:

- recipes and recipe advancements (`data/industrialforegoing/recipe`, `data/industrialforegoing/advancement`)
- item and block tags (`data/c/tags`, `data/minecraft/tags`, `data/industrialforegoing/tags`)
- block loot tables (`data/industrialforegoing/loot_table`)
- blockstates (`assets/industrialforegoing/blockstates`)
- simple block-item models only for blocks that do not already have an item model in `src/main/resources`
  (existing hand-tuned item models, such as custom display transforms and the Transporter item model, are
  preserved)

Fabric resource conditions (`fabric:load_conditions`: `registry_contains`, `tags_populated`, `all_mods_loaded`)
are emitted directly during generation. `scripts/translate_conditions.py` remains available for converting any
legacy `neoforge:conditions` JSON and its unit tests remain part of the verification suite. The generator cache
(`src/generated/resources/.cache/`) is ignored by Git. Running datagen can rewrite all generated JSON files with
Fabric's canonical key ordering and formatting; the result should be semantically identical. `runDatagen` works
headlessly (no display required).

## Testing and verification

The repository includes the scripts used to verify the port during development. They expect a Linux environment
with `python3`; the dev client smoke test also needs a display at `:0` (for example Xvfb), while the HeadlessMC
smoke test runs without a display.

```bash
python3 -m unittest scripts/test_translate_conditions.py   # data-condition translation unit tests
./scripts/run_gametests.sh                                 # Fabric GameTests (headless dedicated server)
./scripts/run_server_smoke.sh                              # boot dedicated server, validate log + resources
./scripts/run_client_smoke.sh                              # boot client, open a machine screen, screenshot
./scripts/run_headlessmc_client_smoke.sh                   # launch the built production jar with Fabric Loader via HeadlessMC
```

`scripts/run_server_smoke.sh` checks the server log (`scripts/check_server_log.py`), the generated config
count, the condition file count and resource parity counts. `scripts/run_client_smoke.sh` prepares a superflat
smoke world on a dedicated server, launches the client into it, opens a machine GUI, takes a screenshot and
validates the client log (`scripts/check_client_log.py`), including checks that the standalone Cat Ears and
Hydroponic Simulation Processor models and the conveyor/transporter upgrade models baked correctly, that laser
lens previews and machine recipe shortcuts work, plus checks
for each optional mod that is loaded (EMI/JEI recipe counts and item/bucket coverage, EMI fluid droplet units,
Jade machine tooltip data, Patchouli page + book, Trinkets renderer, FTB Chunks manager). The GameTests cover machine capabilities and processing, NBT
persistence, data conditions, item components, Trinkets and FTB Chunks when those mods are present.

To run the smoke scripts without optional mods, pass the Gradle property through the environment:

```bash
GRADLE_EXTRA_ARGS=-PnoOptional ./scripts/run_server_smoke.sh
GRADLE_EXTRA_ARGS=-PnoOptional ./scripts/run_gametests.sh
GRADLE_EXTRA_ARGS=-PnoOptional ./scripts/run_client_smoke.sh
GRADLE_EXTRA_ARGS=-Pjei ./scripts/run_client_smoke.sh
GRADLE_EXTRA_ARGS="-Pjei -Pemi" ./scripts/run_client_smoke.sh
```

`scripts/run_client_smoke.sh` only stops the client it started (matched through this checkout's
`fabric.dli.config` path), not other Fabric development clients running on the same machine. The client smoke
test uses two development-only switches: the `-PquickPlay=<world>` run property and the
`-Dindustrialforegoing.smoke.openGui=true` JVM property. That property is only set by the smoke run configuration;
it has no effect in normal launches.

`scripts/run_headlessmc_client_smoke.sh` launches the built mod jar with Fabric 1.21.1 and Fabric API through
[HeadlessMC](https://github.com/headlesshq/headlessmc) in headless mode, without a display or Xvfb. It uses an
isolated HeadlessMC profile under `run/headlessmc/` and validates the production log (Fabric Loader, resource
reload, machine GUI, model and localization checks). The first run downloads the Minecraft version, libraries
and assets; later runs reuse the cache. Set `HEADLESSMC_BIN` to use an existing HeadlessMC executable.

## Differences from upstream

See [DIFFERENCES.md](DIFFERENCES.md) for the full list of differences and known limitations, including the
Fabric port's optional integrations, datagen setup and gameplay/tooltip differences.

## Licensing + Credit

Industrial Foregoing Refabricated is an unofficial community port. Industrial Foregoing is Copyright Buuz135 and
released under the MIT License (see [LICENSE](LICENSE)). Textures are by CyanideX and the Unity team.

The port vendors two LGPL libraries as separate Gradle modules so they remain separable and their source and
license notices are preserved:

| Component | License | License file |
|---|---|---|
| Industrial Foregoing (upstream) / this port | MIT | [LICENSE](LICENSE) |
| Titanium (Fabric port) | LGPL-3.0-only | [titanium/LICENSE.md](titanium/LICENSE.md) |
| Graft (Fabric compatibility shim, started from NeoPort and derived in part from NeoForge) | LGPL-2.1-only | [Graft repository](https://github.com/The-Refabricators/Graft), [LICENSE](https://github.com/The-Refabricators/Graft/blob/port/fabric/1.21.1/LICENSE), [NOTICE](https://github.com/The-Refabricators/Graft/blob/port/fabric/1.21.1/NOTICE) |
| Forge Config API Port (from Fuzs, embedded in Graft) | MPL-2.0 | embedded in the Graft jar (`LICENSE.md` and third-party notices inside) |
| Energy API (`team.reborn.energy`) | MIT | embedded in the Graft jar |

Titanium and Graft are credited to The CodedOne, Buuz135, Acula Corporation (original NeoPort) and the NeoForge
contributors as noted in their sources and license files.

- [Industrial Foregoing](https://github.com/InnovativeOnlineIndustries/Industrial-Foregoing) by Buuz135 and
  contributors — the original mod, content, textures, recipes and API.
- [Titanium](https://github.com/InnovativeOnlineIndustries/Titanium) by TheCodedOne and Buuz135 — the machine
  framework, screens and components.
- [Graft](https://github.com/The-Refabricators/Graft) — the shared Fabric shim for the NeoForge API surface used by Industrial Foregoing, Titanium and Create Crafts & Additions, started from NeoPort by Acula Corporation.

Refabricated is an unofficial port and is not affiliated with or endorsed by the Industrial Foregoing or
NeoForge maintainers.
