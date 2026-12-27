#!/usr/bin/env python3
"""Translate NeoForge data conditions (neoforge:conditions) to Fabric resource conditions."""
import copy
import json
import os
import sys

CONDITIONS_KEY = "neoforge:conditions"
FABRIC_KEY = "fabric:load_conditions"


def _translate_condition(condition):
    if not isinstance(condition, dict):
        raise ValueError(f"Condition must be an object, got {type(condition).__name__}")
    ctype = condition.get("type")
    if ctype == "neoforge:item_exists":
        return {
            "condition": "fabric:registry_contains",
            "registry": "minecraft:item",
            "values": [condition["item"]],
        }
    if ctype == "neoforge:tag_empty":
        tag = condition["tag"]
        if tag.startswith("#"):
            tag = tag[1:]
        return {
            "condition": "fabric:not",
            "value": {
                "condition": "fabric:tags_populated",
                "registry": "minecraft:item",
                "values": [tag],
            },
        }
    if ctype == "neoforge:mod_loaded":
        return {"condition": "fabric:all_mods_loaded", "values": [condition["modid"]]}
    if ctype == "neoforge:not":
        return {"condition": "fabric:not", "value": _translate_condition(condition["value"])}
    if ctype == "neoforge:and":
        return {
            "condition": "fabric:and",
            "values": [_translate_condition(c) for c in condition["values"]],
        }
    if ctype == "neoforge:or":
        return {
            "condition": "fabric:or",
            "values": [_translate_condition(c) for c in condition["values"]],
        }
    raise ValueError(f"Unknown NeoForge condition type: {ctype}")


def translate_document(doc):
    new_doc = copy.deepcopy(doc)
    if CONDITIONS_KEY not in new_doc:
        return new_doc
    conditions = new_doc.pop(CONDITIONS_KEY)
    new_doc[FABRIC_KEY] = [_translate_condition(c) for c in conditions]
    return new_doc


def process_root(root):
    rewritten = 0
    for dirpath, _dirnames, filenames in os.walk(root):
        for filename in filenames:
            if not filename.endswith(".json"):
                continue
            path = os.path.join(dirpath, filename)
            with open(path, encoding="utf-8") as f:
                doc = json.load(f)
            if CONDITIONS_KEY not in doc:
                continue
            new_doc = translate_document(doc)
            with open(path, "w", encoding="utf-8") as f:
                json.dump(new_doc, f, indent=2, ensure_ascii=False)
                f.write("\n")
            rewritten += 1
    return rewritten


def main(argv):
    if len(argv) < 2:
        print(f"usage: {argv[0]} <resource-root> [<resource-root> ...]", file=sys.stderr)
        return 2
    total = 0
    for root in argv[1:]:
        count = process_root(root)
        print(f"{root}: rewrote {count} files")
        total += count
    print(f"total: rewrote {total} files")
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
