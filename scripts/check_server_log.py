#!/usr/bin/env python3
"""Validate a dedicated-server smoke run log and the built mod resources."""
import glob
import json
import os
import sys


def fail(msg):
    print(f"FAIL: {msg}")
    return 1


def main():
    root = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
    log_path = sys.argv[1] if len(sys.argv) > 1 else os.path.join(root, "run", "logs", "latest.log")
    if not os.path.exists(log_path):
        return fail(f"server log not found: {log_path}")
    log = open(log_path, encoding="utf-8", errors="replace").read()
    errors = []
    if "Done (" not in log:
        errors.append("server did not reach 'Done ('")
    bad_patterns = [
        "Mixin apply failed",
        "Failed to start the minecraft server",
        "Could not execute entrypoint",
        "Failed to parse recipe",
        "Couldn't parse advancement",
        "No data fixer registered for",
        "No key layers in MapLike",
    ]
    for pat in bad_patterns:
        if pat in log:
            errors.append(f"log contains forbidden text: {pat}")
    for line in log.splitlines():
        if "ERROR" in line or "FATAL" in line:
            if any(tag in line for tag in ("(Minecraft)", "(FabricLoader)", "(industrialforegoing)", "(titanium)", "(neoport)")):
                errors.append(f"error log line: {line.strip()}")

    # Resource parity counts against upstream.
    def count(pattern):
        return len([p for p in glob.glob(os.path.join(root, pattern), recursive=True) if os.path.isfile(p)])

    expected = {
        "blockstates": (count("src/generated/resources/assets/industrialforegoing/blockstates/**/*.json"), 69),
        "models": (count("src/main/resources/assets/industrialforegoing/models/**/*.json")
                   + count("src/generated/resources/assets/industrialforegoing/models/**/*.json"), 409),
        "recipes": (count("src/main/resources/data/industrialforegoing/recipe/**/*.json")
                    + count("src/generated/resources/data/industrialforegoing/recipe/**/*.json"), 214),
        "advancements": (count("src/generated/resources/data/industrialforegoing/advancement/**/*.json")
                         + count("src/main/resources/data/industrialforegoing/advancement/**/*.json"), 212),
        "loot_tables": (count("src/main/resources/data/industrialforegoing/loot_table/**/*.json")
                        + count("src/generated/resources/data/industrialforegoing/loot_table/**/*.json"), 71),
        "textures": (count("src/main/resources/assets/industrialforegoing/textures/**/*"), 420),
    }
    for name, (actual, want) in expected.items():
        if actual != want:
            errors.append(f"resource count mismatch for {name}: {actual} != {want}")

    conditions = 0
    neoforge_conditions = 0
    for folder in ("src/main/resources/data", "src/generated/resources/data"):
        for path in glob.glob(os.path.join(root, folder, "**", "*.json"), recursive=True):
            doc = json.load(open(path, encoding="utf-8"))
            if "fabric:load_conditions" in doc:
                conditions += 1
            if "neoforge:conditions" in doc:
                neoforge_conditions += 1
    if conditions != 340:
        errors.append(f"expected 340 translated condition files, found {conditions}")
    if neoforge_conditions != 0:
        errors.append(f"found {neoforge_conditions} untranslated neoforge:conditions files")

    configs = glob.glob(os.path.join(root, "run", "config", "industrialforegoing", "*.toml"))
    if len(configs) != 7:
        errors.append(f"expected 7 industrialforegoing config files, found {len(configs)}")

    if errors:
        for e in errors:
            print(f"FAIL: {e}")
        return 1
    print("Server smoke check passed:")
    print(f"  log: {log_path}")
    print(f"  resources: {expected}")
    print(f"  translated condition files: {conditions}")
    print(f"  config files: {len(configs)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
