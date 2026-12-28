#!/usr/bin/env python3
"""Rewrite net.neoforged.* imports/references to NeoPort's dev.xhyrom.neoport.* package."""
import os
import sys

OLD_PREFIX = "net.neoforged."
NEW_PREFIX = "dev.xhyrom.neoport."


def rewrite_text(text):
    return text.replace(OLD_PREFIX, NEW_PREFIX)


def rewrite_tree(root, check_only=False):
    changed_files = []
    remaining = []
    for dirpath, _dirnames, filenames in os.walk(root):
        for filename in filenames:
            if not filename.endswith(".java"):
                continue
            path = os.path.join(dirpath, filename)
            with open(path, encoding="utf-8") as f:
                text = f.read()
            if OLD_PREFIX not in text:
                continue
            if check_only:
                remaining.append(path)
                continue
            new_text = rewrite_text(text)
            with open(path, "w", encoding="utf-8") as f:
                f.write(new_text)
            changed_files.append(path)
    return changed_files, remaining


def main(argv):
    check_only = False
    args = argv[1:]
    if args and args[0] == "--check":
        check_only = True
        args = args[1:]
    if len(args) != 1:
        print(f"usage: {argv[0]} [--check] <java-root>", file=sys.stderr)
        return 2
    changed, remaining = rewrite_tree(args[0], check_only=check_only)
    if check_only:
        if remaining:
            print(f"{len(remaining)} files still contain {OLD_PREFIX}")
            for path in remaining[:20]:
                print(f"  {path}")
            return 1
        print("OK: no net.neoforged references remain")
        return 0
    print(f"rewrote {len(changed)} files")
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
