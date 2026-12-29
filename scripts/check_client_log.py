#!/usr/bin/env python3
"""Validate a client smoke run log and screenshot."""
import os
import re
import sys


def main():
    root = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
    headless = "--headless" in sys.argv[1:]
    args = [arg for arg in sys.argv[1:] if arg != "--headless"]
    log_path = args[0] if len(args) > 0 else os.path.join(root, "run", "logs", "latest.log")
    shot = args[1] if len(args) > 1 else os.path.join(root, "build", "client-smoke.png")
    if not os.path.exists(log_path):
        print(f"FAIL: client log not found: {log_path}")
        return 1
    log = open(log_path, encoding="utf-8", errors="replace").read()
    errors = []
    if headless:
        if "Loading Minecraft 1.21.1 with Fabric Loader" not in log:
            errors.append("production Fabric client did not start with Fabric Loader")
        if "industrialforegoing" not in log:
            errors.append("industrialforegoing was not loaded by Fabric")
    elif "Sound engine started" not in log:
        errors.append("client did not finish resource loading")
    if "Time elapsed:" not in log:
        errors.append("client did not join the world")
    if "Smoke GUI screen opened:" not in log:
        errors.append("machine GUI screen did not open")
    if "Smoke GUI screen did not open" in log:
        errors.append("machine GUI screen failed to open")
    if not headless and (not os.path.exists(shot) or os.path.getsize(shot) < 1000):
        errors.append(f"missing/empty screenshot: {shot}")
    loaded_mods = set(re.findall(r"^\s+- (\w+) ", log, re.M))
    emi_and_jei = "emi" in loaded_mods and "jei" in loaded_mods
    for line in log.splitlines():
        low = line.lower()
        if "error" in low or "exception" in low or "mixin apply failed" in low:
            # EMI's JEMI bridge assigns the same synthetic id to JEI's Block Tags and Item Tags recipes.
            if emi_and_jei and "[EMI] 2 recipes loaded with the same id: jei:/" in line:
                continue
            # Ignore unrelated vanilla/Fabric noise that is not from our mods.
            if any(tag in line for tag in ("industrialforegoing", "graft", "titanium")) and "WARN" not in line:
                errors.append(f"error log line: {line.strip()}")
        if "Unable to load model" in line or "missing model" in line or "Missing texture" in line:
            if "industrialforegoing" in line or "graft" in line:
                errors.append(f"model error: {line.strip()}")
    # Optional integration smoke checks: required only for mods that are actually loaded.

    def check_pattern(mod, pattern, description):
        if mod not in loaded_mods:
            return
        match = re.search(pattern, log)
        if not match:
            errors.append(f"optional integration check missing/failed for {mod}: {description}")

    if not re.search(r"Smoke client check: catears=true hydroponic=true icon=true conveyorUpgrades=[1-9]\d* transporterUpgrades=[1-9]\d*", log):
        errors.append("base client model/icon check missing/failed (standalone models, mod icon, or upgrade models not loaded)")
    if not re.search(r"Smoke base localization check: fluidNamesOk=true entityNameOk=true latex=Latex", log):
        errors.append("fluid/entity translations missing (Jade fluid names would show raw translation keys)")
    if "Smoke lens preview: ore=true fluid=true control=true" not in log:
        errors.append("laser lens tooltip missing or showing incorrect outputs")
    if "Smoke lens cases: empty=true duplicate=true capped=true preferred=true otherLens=true reload=true" not in log:
        errors.append("laser lens tooltip mishandles empty, duplicate, long or reloaded recipes")
    viewer = next((mod for mod in ("emi", "jei") if mod in loaded_mods), "none")
    if viewer == "none":
        machine_recipes = r"bar=true hint=false outside=true rightClick=true opened=none returned=true empty=all dyeBars=4 brewerBars=3 broken=\[\]"
    else:
        machine_recipes = rf"bar=true hint=true outside=true rightClick=true opened={viewer} returned=true empty=\[\] dyeBars=4 brewerBars=3 broken=\[\]"
    if not re.search("Smoke machine recipes: " + machine_recipes, log):
        errors.append(f"machine recipe shortcuts missing or broken (viewer: {viewer})")
    # When EMI is also installed, EMI's PluginCallerMixin disables our JEI plugin in favor of IFEmiPlugin.
    active_jei = "jei" in loaded_mods and "emi" not in loaded_mods
    check_pattern("emi", "Smoke EMI lens uses: copper=true lava=true", "missing orange lens uses")
    if active_jei:
        check_pattern("jei", "Smoke JEI lens uses: copper=true lava=true", "missing orange lens uses")
    if not re.search(r"Smoke transport visual check: upgradeItems=true conveyorItem=true transporterItem=true conveyorModels=19/19 transporterModels=36/36", log):
        errors.append("transport upgrade models or item models missing/failed")
    if not re.search(r"Smoke tool math check: ok=true", log):
        errors.append("infinity tool pose/animation math check missing/failed")
    if not headless and not re.search(r"Smoke tool render check: pose=true animation=true idleStable=true thirdPerson=true tools=drill=true,saw=true,hammer=true,launcher=true", log):
        errors.append("infinity tool third-person render check missing/failed")
    check_pattern("emi", r"Smoke optional check: EMI industrialforegoing recipes=[1-9]\d* fluidUnitsOk=true tankUnitsOk=true fluidStacks=[1-9]\d* categories=[1-9]\d* machineOutputs=7", "EMI recipes, fluid droplet units or machine output category missing")
    check_pattern("emi", r"Smoke optional check: EMI itemsCovered=true bucketOutput=true bucketInput=true fluidBuckets=true crusher=true pitiful=true biofuel=true", "EMI item or machine recipe coverage check failed")
    if active_jei:
        check_pattern("jei", r"Smoke optional check: JEI industrialforegoing recipes=[1-9]\d* categories=[1-9]\d* bucketOutput=true bucketInput=true fluidBuckets=true dryRubber=true crusher=true pitiful=true biofuel=true", "JEI recipe, bucket or machine coverage check failed")
    check_pattern("jade", r"Smoke optional check: Jade provider=true serverSync=true noDuplicateEnergy=true progressBar=true progressDetails=true", "Jade machine provider check failed")
    if not headless:
        check_pattern("jade", r"Smoke Jade live check: updated=true hasProgress=true noDuplicateEnergy=true", "Jade live progress bar sync check failed")
    check_pattern("patchouli", r"Smoke optional check: Patchouli page=true book=true ok=true", "dissolution page type or book failed to load")
    check_pattern("trinkets", r"Smoke optional check: Trinkets backpack renderer=true", "backpack renderer not registered")
    check_pattern("ftbchunks", r"Smoke optional check: FTBChunks managerLoaded=true", "chunk manager not loaded")

    if errors:
        for e in errors:
            print(f"FAIL: {e}")
        return 1
    print("Client smoke check passed:")
    print(f"  log: {log_path}")
    if headless:
        print("  mode: production jar via HeadlessMC (headless)")
    else:
        print(f"  screenshot: {shot} ({os.path.getsize(shot)} bytes)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
