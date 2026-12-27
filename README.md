# Industrial Foregoing Refabricated

*Automating the unautomatable.*

Industrial Foregoing Refabricated is an unofficial Fabric 1.21.1 port of
[Industrial Foregoing](https://github.com/InnovativeOnlineIndustries/Industrial-Foregoing) 3.6.40
(upstream `1.21` branch). It keeps the `industrialforegoing` mod id and all namespaced content ids, so
blocks, items, fluids, recipes, tags, advancements, loot tables and translation keys match upstream.

See [DIFFERENCES.md](DIFFERENCES.md) for the full list of differences from upstream and known
limitations.

## Requirements

| Component | Version | Notes |
|---|---|---|
| Minecraft | 1.21.1 | Fabric version only, fresh worlds |
| Fabric Loader | >= 0.16.10 (built with 0.17.3) | |
| Fabric API | 0.116.19+1.21.1 | Required |
| Java | 21 | |
| Titanium (Fabric) | 1.21.1-4.0.57 | Bundled in the mod jar (Jar-in-Jar) |
| NeoPort | 1.21.1-1.0.0 | Bundled in the mod jar (Jar-in-Jar) |
| Forge Config API Port | `v21.1.6-1.21.1-Fabric` | Bundled inside NeoPort's jar (Jar-in-Jar) |
| Energy API (`team.reborn.energy`) | 4.1.0 | Bundled inside NeoPort's jar (Jar-in-Jar) |

## Optional integrations

These mods are optional; all content works without them, and the integrations load only when the mod
is present. Versions are the ones used and tested during development.

| Mod | Version used in development | What it adds |
|---|---|---|
| JEI (Fabric) | 19.21.0.247 | Recipe categories for Industrial Foregoing machines |
| EMI (Fabric) | 1.1.20+1.21.1 | Recipe categories for Industrial Foregoing machines |
| Patchouli (Fabric) | 1.21.1-93-FABRIC | In-game guide book and the custom Dissolution Chamber recipe page |
| Trinkets | 3.10.0 (+ Cardinal Components API 6.1.2) | Replaces Curios: Infinity Backpack in `chest/back`, Meat Feeder in `head/hat` |
| FTB Chunks (Fabric) | 2101.1.25 (+ FTB Library 2101.1.41, FTB Teams 2101.1.12, Architectury 13.0.11) | Claim protection for machines and explosions |

JEI and EMI can be used together, but only one recipe viewer is needed. When both are installed in a
dev run, EMI's JEI bridge can log duplicate synthetic recipe warnings for vanilla tag recipes.

## Building

Requires JDK 21. The Gradle wrapper is included.

```bash
./gradlew build
```

The mod jar is written to `build/libs/industrialforegoing-fabric-1.21.1-3.6.40+mc1.21.1.jar`.
Titanium and NeoPort are embedded in `META-INF/jars/`; Forge Config API Port and the Energy API are
embedded inside the NeoPort jar, so only Fabric API is an external mod dependency.

Other useful Gradle tasks:

```bash
./gradlew :neoport:build :titanium:build   # build the vendored library modules on their own
./gradlew runDatagen                       # regenerate recipes, tags, loot tables, blockstates and missing item models
./gradlew runClient                        # dev client
./gradlew runServer                        # dev dedicated server
```

### Data generation

The mod uses Fabric's data generation API (`fabric-data-generation-api-v1`). The entrypoint is
`com.buuz135.industrial.datagen.IndustrialDataGenerator` (registered under `fabric-datagen` in
`fabric.mod.json`) and lives in the `datagen` source set (`src/datagen/java`).

```bash
./gradlew runDatagen
```

`runDatagen` writes the Fabric-format data pack/resource pack output into `src/generated/resources`,
which is also on the main resource path:

- recipes and recipe advancements (`data/industrialforegoing/recipe`, `data/industrialforegoing/advancement`)
- item and block tags (`data/c/tags`, `data/minecraft/tags`, `data/industrialforegoing/tags`)
- block loot tables (`data/industrialforegoing/loot_table`)
- blockstates (`assets/industrialforegoing/blockstates`)
- simple block-item models only for blocks that do not already have an item model in
  `src/main/resources` (existing hand-tuned item models, such as custom display transforms and the
  Transporter item model, are preserved)

Fabric resource conditions (`fabric:load_conditions`: `registry_contains`, `tags_populated`,
`all_mods_loaded`) are emitted directly during generation. `scripts/translate_conditions.py` remains
available for converting any legacy `neoforge:conditions` JSON and its unit tests remain part of the
verification suite. The generator cache (`src/generated/resources/.cache/`) is ignored by Git. Running
datagen can rewrite all generated JSON files with Fabric's canonical key ordering and formatting; the
result should be semantically identical. `runDatagen` works headlessly (no display required).

The dev run directory is `run/`. By default the dev runtime includes Trinkets, Patchouli, FTB Chunks
and EMI. Additional Gradle properties choose the optional mod set for a dev run:

| Property | Effect |
|---|---|
| *(none)* | Trinkets, Patchouli, FTB Chunks and EMI |
| `-Pjei` | Trinkets, Patchouli, FTB Chunks and JEI instead of EMI |
| `-Pjei -Pemi` | Trinkets, Patchouli, FTB Chunks, JEI and EMI |
| `-PnoOptional` | None of the optional mods |

## Configuration

Config files are generated on first launch in `config/industrialforegoing/`:

- `client-config.toml`
- `item-core.toml`
- `machine-core.toml`
- `machine-generator.toml`
- `machine-agriculture-husbandry.toml`
- `machine-misc.toml`
- `machine-resource-production.toml`

They are the same Forge Config API Port / Titanium TOML configs as upstream, with the same keys and
defaults. Prefer editing them while the game is stopped; they are reloaded like any Forge Config API
Port config.

## Testing and verification

The repository includes the scripts used to verify the port during development. They expect a Linux
environment with `python3` and, for the client smoke test, a display at `:0` (for example Xvfb).

```bash
python3 -m unittest scripts/test_translate_conditions.py   # data-condition translation unit tests
./scripts/run_gametests.sh                                 # Fabric GameTests (headless dedicated server)
./scripts/run_server_smoke.sh                              # boot dedicated server, validate log + resources
./scripts/run_client_smoke.sh                              # boot client, open a machine screen, screenshot
```

`scripts/run_server_smoke.sh` checks the server log (`scripts/check_server_log.py`), the generated
config count, the translated data-condition count and resource parity counts. `scripts/run_client_smoke.sh`
prepares a superflat smoke world on a dedicated server, launches the client into it, opens a machine GUI,
takes a screenshot and validates the client log (`scripts/check_client_log.py`), including checks that
the standalone Cat Ears and Hydroponic Simulation Processor models and the conveyor/transporter upgrade
models baked correctly, plus checks for each optional mod that is loaded (EMI/JEI recipe counts, EMI
fluid droplet units, Patchouli page + book, Trinkets renderer, FTB Chunks manager). The GameTests cover machine capabilities and processing, NBT persistence, data
conditions, item components, Trinkets and FTB Chunks when those mods are present.

To run the smoke scripts without optional mods, pass the Gradle property through the environment:

```bash
GRADLE_EXTRA_ARGS=-PnoOptional ./scripts/run_server_smoke.sh
GRADLE_EXTRA_ARGS=-PnoOptional ./scripts/run_gametests.sh
GRADLE_EXTRA_ARGS=-PnoOptional ./scripts/run_client_smoke.sh
GRADLE_EXTRA_ARGS=-Pjei ./scripts/run_client_smoke.sh
```

`scripts/run_client_smoke.sh` only stops the client it started (matched through this checkout's
`fabric.dli.config` path), not other Fabric development clients running on the same machine.

The client smoke test uses two development-only switches: the `-PquickPlay=<world>` run property and
the `-Dindustrialforegoing.smoke.openGui=true` JVM property. That property is only set by the smoke
run configuration; it has no effect in normal launches.

## Licensing and attribution

Industrial Foregoing Refabricated is an unofficial community port. Industrial Foregoing is Copyright
Buuz135 and released under the MIT License (see [LICENSE](LICENSE)). Textures are by CyanideX and the
Unity team.

The port vendors two LGPL libraries as separate Gradle modules so they remain separable and their
source and license notices are preserved:

| Component | License | License file |
|---|---|---|
| Industrial Foregoing (upstream) / this port | MIT | [LICENSE](LICENSE) |
| Titanium (Fabric port, from `Acula-Corporation/titanium-neoport-fabric`) | LGPL-3.0-only | [titanium/LICENSE.md](titanium/LICENSE.md) |
| NeoPort (from `Acula-Corporation/titanium-neoport-fabric`, derived in part from NeoForge) | LGPL-2.1-only | [neoport/LICENSE](neoport/LICENSE) |
| Forge Config API Port (from Fuzs, embedded in NeoPort) | MPL-2.0 | embedded in the NeoPort jar (`LICENSE.md` and third-party notices inside) |
| Energy API (`team.reborn.energy`) | MIT | embedded in the NeoPort jar |

Titanium and NeoPort are credited to The CodedOne, Buuz135, Acula Corporation and the NeoForge
contributors as noted in their sources and license files.

## Contact and upstream links

- Upstream Industrial Foregoing: <https://github.com/InnovativeOnlineIndustries/Industrial-Foregoing>
- Upstream Discord: <https://discord.gg/4tPfwjn>
- Fabric port of Titanium/NeoPort: <https://github.com/Acula-Corporation/titanium-neoport-fabric>
