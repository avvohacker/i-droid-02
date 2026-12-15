#!/usr/bin/env python3
"""Check that every protocol chunk type in the spec has an e2e test case.

Reads docs/research/protocol-spec.md (the "Chunk structures" section) for the
list of types and fields, and firmware/test/test_protocol_e2e.c for the list
of tested types. Fails if the two sets differ. Undocumented fields (proof
level "non documentato") are listed separately and do not fail the check.
"""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SPEC = ROOT / "docs" / "research" / "protocol-spec.md"
TEST = ROOT / "firmware" / "test" / "test_protocol_e2e.c"

def parse_spec():
    text = SPEC.read_text(encoding="utf-8")
    start = text.index("## Chunk structures (non-internal types)")
    end = text.index("\n## ", start + 1)
    section = text[start:end]
    types = {}  # type_number -> list of (field_name, proof_level)
    current = None
    for line in section.splitlines():
        m = re.match(r"\|\s*0\s*\|\s*Type byte\s*\|\s*fixed:\s*(\d+)\s*\|", line)
        if m:
            current = int(m.group(1))
            types[current] = []
            continue
        m = re.match(r"\|\s*[^|]+?\s*\|\s*(.+?)\s*\|\s*.+?\s*\|\s*(documentato|non documentato|inferito|mai provato|fonte esterna|osservato sull'hardware|dedotto dal codice esistente)\s*\|", line)
        if m and current is not None and "Type byte" not in line:
            field = m.group(1).strip()
            proof = m.group(2).strip()
            types[current].append((field, proof))
    return types

def parse_test():
    text = TEST.read_text(encoding="utf-8")
    m = re.search(r"static const unsigned char TYPES\[24\]\s*=\s*\{([^}]+)\}", text)
    if not m:
        raise SystemExit("TYPES array not found in test file")
    nums = [int(x.strip()) for x in m.group(1).split(",") if x.strip()]
    return set(nums)

def main():
    types = parse_spec()
    tested = parse_test()
    doc_set = set(types.keys())
    missing_in_test = doc_set - tested
    extra_in_test = tested - doc_set
    print(f"Compared {len(doc_set)} types from spec against {len(tested)} types in test.")
    ok = True
    if missing_in_test:
        print("FAIL: types in spec but not in test: " + ", ".join(str(x) for x in sorted(missing_in_test)))
        ok = False
    if extra_in_test:
        print("FAIL: types in test but not in spec: " + ", ".join(str(x) for x in sorted(extra_in_test)))
        ok = False
    total_fields = 0
    undocumented = []
    for t in sorted(types):
        for field, proof in types[t]:
            total_fields += 1
            if proof == "non documentato":
                undocumented.append((t, field))
    print(f"Fields compared: {total_fields} ({len(undocumented)} undocumented, listed separately).")
    if undocumented:
        print("Undocumented fields (not a failure):")
        for t, f in undocumented:
            print(f"  type {t}: {f}")
    if not ok:
        raise SystemExit(1)
    print("Protocol end-to-end coverage OK.")

if __name__ == "__main__":
    main()
