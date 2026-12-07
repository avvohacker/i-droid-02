#!/usr/bin/env python3
"""Validate measurements/values.yaml."""

import argparse
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
VALUES_PATH = ROOT / "measurements" / "values.yaml"

sys.path.insert(0, str(Path(__file__).resolve().parent))
import build_gaps as bg

OUTCOMES = ("measured", "not doable", "not needed")
ALLOWED_KEYS = {"id", "outcome", "value", "unit", "date", "instrument",
                "conditions", "reason", "replaced_by"}


def valid_measures():
    ids = set()
    for it in bg.measurement_gaps():
        if it.get("_id"):
            ids.add(str(it["_id"]))
    for it in bg.empty_field_gaps():
        if it.get("_id"):
            ids.add(str(it["_id"]))
    return ids


def load_values(path=None):
    if path is None:
        path = VALUES_PATH
    path = Path(path)
    if not path.exists():
        return []
    import yaml

    data = yaml.safe_load(path.read_text(encoding="utf-8"))
    if data is None:
        return []
    if isinstance(data, list):
        return data
    raise ValueError("top-level value must be a list")


def infer_outcome(entry):
    has_value = bool(str(entry.get("value", "")).strip())
    has_reason = bool(str(entry.get("reason", "")).strip())
    has_replaced = bool(str(entry.get("replaced_by", "")).strip())
    present = [x for x in (has_value, has_reason, has_replaced) if x]
    if len(present) != 1:
        return None
    if has_value:
        return "measured"
    if has_reason:
        return "not doable"
    return "not needed"


def validate(root=None):
    if root is None:
        root = ROOT
    root = Path(root)
    path = root / "measurements" / "values.yaml"
    errors = []
    try:
        values = load_values(path)
    except Exception as e:
        return [f"measurements/values.yaml: cannot parse: {e}"]
    if not isinstance(values, list):
        return ["measurements/values.yaml: top-level value must be a list"]
    measures = valid_measures()
    for idx, entry in enumerate(values, 1):
        if not isinstance(entry, dict):
            errors.append(f"entry {idx}: not a mapping")
            continue
        mid = entry.get("id")
        if not isinstance(mid, str) or not mid.strip():
            errors.append(f"entry {idx}: 'id' must be a non-empty string")
        elif mid not in measures:
            errors.append(f"entry {idx}: unknown measure '{mid}'")
        extra = set(entry.keys()) - ALLOWED_KEYS
        if extra:
            errors.append(f"entry {idx}: unexpected keys {sorted(extra)}")
        outcome = entry.get("outcome")
        if outcome is not None:
            if not isinstance(outcome, str) or outcome not in OUTCOMES:
                errors.append(
                    f"entry {idx}: 'outcome' must be one of {list(OUTCOMES)}"
                )
                outcome = None
        if outcome is None:
            outcome = infer_outcome(entry)
            if outcome is None:
                errors.append(
                    f"entry {idx}: cannot infer outcome; set 'outcome' or fill "
                    f"exactly one of 'value', 'reason', 'replaced_by'"
                )
        if outcome == "measured":
            if not str(entry.get("value", "")).strip():
                errors.append(f"entry {idx}: outcome 'measured' requires a non-empty 'value'")
            if not str(entry.get("unit", "")).strip():
                errors.append(f"entry {idx}: outcome 'measured' requires a non-empty 'unit'")
        elif outcome == "not doable":
            if not str(entry.get("reason", "")).strip():
                errors.append(f"entry {idx}: outcome 'not doable' requires a non-empty 'reason'")
        elif outcome == "not needed":
            if not str(entry.get("replaced_by", "")).strip():
                errors.append(f"entry {idx}: outcome 'not needed' requires a non-empty 'replaced_by'")
        if outcome == "measured":
            if str(entry.get("reason", "")).strip():
                errors.append(f"entry {idx}: outcome 'measured' must not also carry 'reason'")
            if str(entry.get("replaced_by", "")).strip():
                errors.append(f"entry {idx}: outcome 'measured' must not also carry 'replaced_by'")
        if outcome == "not doable" and str(entry.get("replaced_by", "")).strip():
            errors.append(f"entry {idx}: outcome 'not doable' must not also carry 'replaced_by'")
        if outcome == "not needed" and str(entry.get("reason", "")).strip():
            errors.append(f"entry {idx}: outcome 'not needed' must not also carry 'reason'")
    return errors


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="validate measurements/values.yaml")
    args = parser.parse_args()

    errors = validate()
    if errors:
        for e in errors:
            print(f"ERROR: {e}", file=sys.stderr)
        sys.exit(1)
    try:
        values = load_values()
    except Exception:
        values = []
    print(f"measurements/values.yaml is valid ({len(values)} entries)")


if __name__ == "__main__":
    main()