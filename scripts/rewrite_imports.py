#!/usr/bin/env python3
"""Rewrite upstream NeoForge imports/references to the bundled Graft library.

Handles both the original ``net.neoforged.`` prefix (for upstream snapshots) and the
historical ``dev.xhyrom.neoport.`` prefix. The mapping is explicit: classes that Graft
implements point at their new home, deleted legacy classes are rejected, and classes
provided by the external Forge Config API Port are left untouched.
"""
import os
import re
import sys

GRAFT = "dev.xhyrom.graft."
OLD_PREFIXES = ("net.neoforged.", "dev.xhyrom.neoport.")

# Exact class overrides. Keys are suffixes after the old prefix, values are suffixes
# after ``dev.xhyrom.graft.``. Longer keys win, and a key only matches on a boundary.
EXACT = {
    # root entrypoints and glue
    "NeoPort": "Graft",
    "NeoPortServer": "GraftServer",
    "NeoPortClient": "client.GraftClient",
    "FabricEvents": "event.FabricEvents",
    "BlockEntityLoadQueue": "event.BlockEntityLoadQueue",
    "client.NeoPortModels": "client.GraftModels",
    "api.distmarker.Dist": "core.Dist",
    # fml
    "fml.ModContainer": "core.loader.ModContainer",
    "fml.ModList": "core.loader.ModList",
    "fml.ModLoadingContext": "core.loader.ModLoadingContext",
    "fml.FabricModLoading": "core.loader.FabricModLoading",
    "fml.LogicalSide": "core.loader.LogicalSide",
    # common single classes
    "neoforge.common.Tags": "tag.Tags",
    "neoforge.common.NeoForge": "event.NeoForge",
    "neoforge.common.CommonHooks": "event.CommonHooks",
    "neoforge.common.NeoForgeMod": "registry.NeoForgeMod",
    "neoforge.common.ItemAbilities": "item.ItemAbilities",
    "neoforge.common.ItemAbility": "item.ItemAbility",
    "neoforge.common.EffectCures": "item.EffectCures",
    "neoforge.common.MutableDataComponentHolder": "util.MutableDataComponentHolder",
    "neoforge.common.IShearable": "extension.IShearable",
    "neoforge.common.Soil": "extension.Soil",
    "neoforge.common.SpecialPlantable": "extension.SpecialPlantable",
    "neoforge.common.SoundAction": "fluid.SoundAction",
    "neoforge.common.SoundActions": "fluid.SoundActions",
    # server hook
    "neoforge.server.ServerLifecycleHooks": "core.ServerLifecycleHooks",
    # transfer helpers
    "transfer.ItemBridge": "item.ItemBridge",
    "transfer.FluidBridge": "fluid.FluidBridge",
    "transfer.EnergyBridge": "energy.EnergyBridge",
    "transfer.SlotMapped": "capability.transfer.SlotMapped",
    "transfer.StackSlot": "capability.transfer.StackSlot",
    "transfer.TransactionKeyed": "capability.transfer.TransactionKeyed",
}

# Package prefixes (suffixes ending in a dot).
PACKAGES = [
    ("bus.api.", "event."),
    ("bus.", "event."),
    ("client.", "client."),
    ("fluid.", "fluid."),
    ("mixin.", "mixin."),
    ("fml.event.config.", "event.config."),
    ("fml.event.lifecycle.", "event.lifecycle."),
    ("fml.loading.", "core.loading."),
    ("fml.util.", "util."),
    ("neoforge.capabilities.", "capability."),
    ("neoforge.client.event.", "client.event."),
    ("neoforge.client.extensions.common.", "client.extension."),
    ("neoforge.client.extensions.", "client.extension."),
    ("neoforge.client.model.data.", "client.model.data."),
    ("neoforge.client.model.", "client.model."),
    ("neoforge.common.crafting.", "item.crafting."),
    ("neoforge.common.extensions.", "extension."),
    ("neoforge.common.util.", "util."),
    ("neoforge.energy.", "energy."),
    ("neoforge.event.", "event."),
    ("neoforge.fluids.capability.templates.", "fluid.capability.template."),
    ("neoforge.fluids.capability.wrappers.", "fluid.capability.wrapper."),
    ("neoforge.fluids.capability.", "fluid.capability."),
    ("neoforge.fluids.crafting.", "fluid.crafting."),
    ("neoforge.fluids.", "fluid."),
    ("neoforge.items.wrapper.", "item.wrapper."),
    ("neoforge.items.", "item."),
    ("neoforge.network.handling.", "core.network."),
    ("neoforge.registries.", "registry."),
]

# Legacy classes removed because nothing references them.
DELETED = {
    "api.distmarker.OnlyIn",
    "neoforge.client.ClientHooks",
    "neoforge.client.event.ModelEvent",
    "neoforge.client.model.SimpleModelState",
    "neoforge.energy.ComponentEnergyStorage",
    "neoforge.energy.EmptyEnergyStorage",
    "neoforge.fluids.SimpleFluidContent",
    "neoforge.fluids.capability.templates.EmptyFluidHandler",
    "neoforge.fluids.capability.templates.FluidHandlerItemStack",
    "neoforge.items.wrapper.SidedInvWrapper",
}

# Classes resolved from the external Forge Config API Port dependency, not Graft.
EXTERNAL = {
    "fml.config.ModConfig",
    "fml.config.IConfigSpec",
    "neoforge.common.ModConfigSpec",
}

TOKEN = re.compile(r"(?:net\.neoforged|dev\.xhyrom\.neoport)\.[A-Za-z0-9_.$]+")


def _boundary(text, prefix):
    return text == prefix or (text.startswith(prefix) and text[len(prefix)] in ".$")


def _match_set(text, names):
    best = None
    for name in names:
        if _boundary(text, name) and (best is None or len(name) > len(best)):
            best = name
    return best


def map_suffix(suffix):
    """Map an old suffix to a full Graft class/prefix name, or None if external."""
    deleted = _match_set(suffix, DELETED)
    if deleted is not None:
        raise ValueError(f"legacy class was removed: {deleted}")
    external = _match_set(suffix, EXTERNAL)
    if external is not None:
        return None
    exact = _match_set(suffix, EXACT)
    if exact is not None:
        return GRAFT + EXACT[exact] + suffix[len(exact):]
    best = None
    for old, new in PACKAGES:
        if suffix.startswith(old) and (best is None or len(old) > len(best[0])):
            best = (old, new)
    if best is not None:
        return GRAFT + best[1] + suffix[len(best[0]):]
    return False


def map_token(token):
    for prefix in OLD_PREFIXES:
        if token.startswith(prefix):
            mapped = map_suffix(token[len(prefix):])
            if mapped is None:
                return token
            if mapped is False:
                raise ValueError(f"unmapped NeoForge reference: {token}")
            return mapped
    return token


def rewrite_text(text):
    return TOKEN.sub(lambda m: map_token(m.group(0)), text)


def check_text(text):
    problems = []
    for token in TOKEN.findall(text):
        try:
            mapped = map_token(token)
        except ValueError as error:
            problems.append((token, str(error)))
            continue
        if mapped.startswith("dev.xhyrom.neoport.") or mapped == token and not token.startswith("net.neoforged."):
            problems.append((token, "legacy reference remains"))
    return problems


def rewrite_tree(root, check_only=False):
    changed_files = []
    problems = []
    for dirpath, _dirnames, filenames in os.walk(root):
        for filename in filenames:
            if not filename.endswith(".java"):
                continue
            path = os.path.join(dirpath, filename)
            with open(path, encoding="utf-8") as handle:
                text = handle.read()
            if check_only:
                for token, reason in check_text(text):
                    problems.append(f"{path}: {token}: {reason}")
                continue
            new_text = rewrite_text(text)
            if new_text != text:
                with open(path, "w", encoding="utf-8") as handle:
                    handle.write(new_text)
                changed_files.append(path)
    return changed_files, problems


def main(argv):
    check_only = False
    args = argv[1:]
    if args and args[0] == "--check":
        check_only = True
        args = args[1:]
    elif args and args[0] == "--rewrite":
        args = args[1:]
    if len(args) != 1:
        print(f"usage: {argv[0]} [--check|--rewrite] <java-root>", file=sys.stderr)
        return 2
    changed, problems = rewrite_tree(args[0], check_only=check_only)
    if check_only:
        if problems:
            print(f"{len(problems)} unmapped or legacy references remain")
            for problem in problems[:40]:
                print(f"  {problem}")
            return 1
        print("OK: no unmapped NeoForge or NeoPort references remain")
        return 0
    print(f"rewrote {len(changed)} files")
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
