#!/usr/bin/env python3
"""Rebuild store/index.json from the .pulse files in store/. Run by .github/workflows/pulse-store.yml."""
import json
import re
import sys
import zipfile
from pathlib import Path

STORE = Path(__file__).resolve().parent.parent.parent / "store"


def manifests(path):
    """The manifest and icon bytes of a pulse; a pack returns (None, None)."""
    if not zipfile.is_zipfile(path):
        return json.loads(path.read_text(encoding="utf-8-sig")), None
    with zipfile.ZipFile(path) as z:
        if "pack.json" in z.namelist():
            return None, None
        manifest = json.loads(z.read("manifest.json").decode("utf-8-sig"))
        icon = manifest.get("icon", "")
        return manifest, z.read(icon) if icon.endswith(".png") and icon in z.namelist() else None


def main():
    index_path = STORE / "index.json"
    index = json.loads(index_path.read_text(encoding="utf-8"))
    old = {item["file"]: item for item in index["items"]}
    items, ids, problems = [], set(), []
    # keep the order the store already has; new files go to the end
    order = [f for f in old if (STORE / f).is_file()]
    order += sorted(p.name for p in STORE.glob("*.pulse") if p.name not in old)
    for name in order:
        try:
            if not re.fullmatch(r"[A-Za-z0-9_-][A-Za-z0-9_.-]{0,80}\.pulse", name):
                raise ValueError("use English letters, digits, - _ . in the file name")
            manifest, icon = manifests(STORE / name)
            item = dict(old.get(name, {}))
            if manifest is None:  # a pack keeps the entry written by hand
                if not item:
                    raise ValueError("add a pack to index.json by hand, with its ids")
            else:
                item.update(id=manifest["id"], file=name, version=str(manifest["version"]), name=manifest["name"])
                if "description" in manifest:
                    item["description"] = manifest["description"]
                item.setdefault("category", manifest.get("category", {"ar": "عام", "en": "General"}))
                if icon and "image" not in item:
                    image = name[: -len(".pulse")] + ".png"
                    (STORE / image).write_bytes(icon)
                    item["image"] = image
            if item["id"] in ids:
                raise ValueError("another file has the same id " + item["id"])
            ids.add(item["id"])
            items.append(item)
        except (KeyError, ValueError, zipfile.BadZipFile) as error:
            problems.append(f"{name}: {error}")
    if problems:  # publish nothing rather than a store with a pulse missing
        sys.exit("\n".join(problems))
    index["items"] = items
    index_path.write_text(json.dumps(index, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
    print(f"{len(items)} items")


if __name__ == "__main__":
    main()
