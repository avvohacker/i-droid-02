#!/usr/bin/env python3
"""Validate measures/links.yaml.

Usage:
    python3 tools/check_measure_links.py
    python3 tools/check_measure_links.py --check

Every entry must declare three fields:
    - measure:    id of a protocol measure that exists in docs/measure.md
    - component:  exact component name as printed in docs/research/bom.md
    - source:     non-empty string stating where the link is established

The command exits non-zero and prints every problem if any entry is invalid.
A non-existent measure or component is reported loudly.
"""

import argparse
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
LINKS_PATH = ROOT / "measures" / "links.yaml"

sys.path.insert(0, str(Path(__file__).resolve().parent))
import build_measurement_form as bmf
import build_procurement as bp


def valid_measures():
    return {it["id"] for it in bmf.collect()}


def valid_components():
    return {row["component"] for row in bp.parse_bom_rows()}


def load_links(path=None):
    if path is None:
        path = LINKS_PATH
    path = Path(path)
    if not path.exists():
        return []
    import yaml

    data = yaml.safe_load(path.read_text(encoding="utf-8"))
    if data is None:
        return []
    if isinstance(data, list):
        return data
    if isinstance(data, dict):
        links = data.get("links")
        if links is None:
            return []
        if not isinstance(links, list):
            raise ValueError("'links' must be a list")
        return links
    raise ValueError("top-level value must be a list or a mapping with 'links'")


def validate(root=None):
    if root is None:
        root = ROOT
    root = Path(root)
    path = root / "measures" / "links.yaml"
    errors = []
    try:
        links = load_links(path)
    except Exception as e:
        return [f"measures/links.yaml: cannot parse: {e}"]
    if not isinstance(links, list):
        return ["measures/links.yaml: 'links' must be a list"]
    measures = valid_measures()
    components = valid_components()
    for idx, entry in enumerate(links, 1):
        if not isinstance(entry, dict):
            errors.append(f"entry {idx}: not a mapping")
            continue
        m = entry.get("measure")
        c = entry.get("component")
        s = entry.get("source")
        if not isinstance(m, str) or not m.strip():
            errors.append(f"entry {idx}: 'measure' must be a non-empty string")
        elif m not in measures:
            errors.append(f"entry {idx}: unknown measure '{m}'")
        if not isinstance(c, str) or not c.strip():
            errors.append(f"entry {idx}: 'component' must be a non-empty string")
        elif c not in components:
            errors.append(f"entry {idx}: unknown component '{c}'")
        if not isinstance(s, str) or not s.strip():
            errors.append(f"entry {idx}: 'source' must be a non-empty string")
        extra = set(entry.keys()) - {"measure", "component", "source"}
        if extra:
            errors.append(f"entry {idx}: unexpected keys {sorted(extra)}")
    return errors


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="validate measures/links.yaml")
    args = parser.parse_args()

    try:
        errors = validate()
    except Exception as exc:
        import traceback
        from pathlib import Path
        Path("docs/data/wg_debug.txt").write_text("EXCEPTION:\n" + traceback.format_exc(), encoding="utf-8")
        raise
    if errors:
        for e in errors:
            print(f"ERROR: {e}", file=sys.stderr)
        from pathlib import Path
        Path("docs/data/wg_debug.txt").write_text("ERRORS:\n" + "\n".join(errors), encoding="utf-8")
        sys.exit(1)
    try:
        links = load_links()
    except Exception:
        links = []
    from pathlib import Path
    Path("docs/data/wg_debug.txt").write_text("OK", encoding="utf-8")
    print(f"measures/links.yaml is valid ({len(links)} links)")


if __name__ == "__main__":
    main()
