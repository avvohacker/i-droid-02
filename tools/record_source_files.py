#!/usr/bin/env python3
"""Record the PDF sources in docs/data/sources-files.json.

Usage:
    python3 tools/record_source_files.py          # (re)writes the JSON
    python3 tools/record_source_files.py --check  # exit non-zero if out of date

For every PDF under sources/ the record holds the byte size, the SHA-256 of
the file in hand, the page count, and whether text can be extracted from it.
Sigle with no file in the repository (searched for, not downloaded) are
recorded as status "metadata-only" with a reason; no hash is invented for
them. The script only records a file that is present on disk.
"""

import argparse
import hashlib
import os
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SOURCES = ROOT / "sources"
OUTPUT = ROOT / "docs" / "data" / "sources-files.json"

try:
    from pypdf import PdfReader
except Exception:  # pragma: no cover
    PdfReader = None

# Sigle searched for on the public web but NOT downloaded. Each entry states
# the case found, with the evidence used. No bytes, hash or pages are recorded.
METADATA_ONLY = [
    {
        "sigla": "CUR10G1A-40",
        "manufacturer": "ChinaSound (Changzhou China Sound Electronics)",
        "role": "40 kHz ultrasonic receiver, Base controller",
        "status": "metadata-only",
        "reason": (
            "No public datasheet found: searches for the exact part number "
            "return only generic 40 kHz ultrasonic listings and other models "
            "(e.g. UC10-TR40ASP); no PDF for CUR10G1A-40 was reachable. "
            "Treated as not reachable in any downloadable form."
        ),
        "url_searched": "https://www.procureinc.com/manufacturer/Chinasound_Electronics",
    },
    {
        "sigla": "CUT10G1A-40",
        "manufacturer": "ChinaSound (Changzhou China Sound Electronics)",
        "role": "40 kHz ultrasonic transmitter, Base controller",
        "status": "metadata-only",
        "reason": (
            "No public datasheet found: searches for the exact part number "
            "return only generic 40 kHz ultrasonic listings and other models; "
            "no PDF for CUT10G1A-40 was reachable. Treated as not reachable "
            "in any downloadable form."
        ),
        "url_searched": "https://www.procureinc.com/manufacturer/Chinasound_Electronics",
    },
    {
        "sigla": "Motor + Encoder (no part number)",
        "manufacturer": "not identified",
        "role": "DC gearmotors with optical encoder circuit (head, arms, base)",
        "status": "metadata-only",
        "reason": (
            "No manufacturer part number is stated anywhere in the repository "
            "sources (RoboTech slides say only 'Motors and Encoders'), so no "
            "datasheet surface exists to search. A document may exist with "
            "the parts as spares, but it is not reachable: no model, no file."
        ),
        "url_searched": None,
    },
    {
        "sigla": "Microphone (Sound Follower / Voice, no part number)",
        "manufacturer": "not identified",
        "role": "microphones for sound localisation and speech recognition",
        "status": "metadata-only",
        "reason": (
            "No manufacturer part number is stated in the repository sources; "
            "the microphones are named only as 'Microphone for Sound Follower "
            "module'. Without a model there is no datasheet to download."
        ),
        "url_searched": None,
    },
    {
        "sigla": "Speaker (no part number)",
        "manufacturer": "not identified",
        "role": "torso speaker, Voice module (8 ohm, about 0.25 W)",
        "status": "metadata-only",
        "reason": (
            "No manufacturer part number is stated in the repository sources; "
            "fascicolo 25 gives only 8 ohm and about 0.25 W. Without a model "
            "there is no datasheet to download."
        ),
        "url_searched": None,
    },
]


def describe(path):
    data = path.read_bytes()
    entry = {
        "file": f"sources/{path.name}",
        "bytes": len(data),
        "sha256": hashlib.sha256(data).hexdigest(),
        "status": "downloaded",
    }
    if PdfReader is None:
        entry["pages"] = None
        entry["text_extractable"] = None
        return entry
    reader = PdfReader(str(path))
    entry["pages"] = len(reader.pages)
    chars = 0
    for page in reader.pages:
        try:
            chars += len(page.extract_text() or "")
        except Exception:
            pass
    entry["text_extractable"] = chars > 0
    if chars == 0:
        entry["note"] = "scan without extractable text; measures stay no-page"
    return entry


def describe_outside(path):
    data = path.read_bytes()
    entry = {
        "file": str(path.relative_to(ROOT)).replace(os.sep, "/"),
        "bytes": len(data),
        "sha256": hashlib.sha256(data).hexdigest(),
        "status": "downloaded",
        "pages": None,
        "text_extractable": None,
    }
    if path.suffix.lower() == ".pdf" and PdfReader is not None:
        try:
            reader = PdfReader(str(path))
            entry["pages"] = len(reader.pages)
            chars = 0
            for page in reader.pages:
                try:
                    chars += len(page.extract_text() or "")
                except Exception:
                    pass
            entry["text_extractable"] = chars > 0
            if chars == 0:
                entry["note"] = "scan without extractable text; measures stay no-page"
        except Exception:
            pass
    elif path.suffix.lower() in (".html", ".htm", ".txt"):
        try:
            text = path.read_text(encoding="utf-8", errors="ignore")
            entry["text_extractable"] = len(text.strip()) > 0
        except Exception:
            pass
    return entry


def build():
    files = [describe(p) for p in sorted(SOURCES.glob("*.pdf"))]
    outside_dir = SOURCES / "outside"
    if outside_dir.is_dir():
        for p in sorted(outside_dir.rglob("*")):
            if p.is_file() and p.suffix.lower() in (".pdf", ".html", ".htm", ".txt"):
                files.append(describe_outside(p))
    return {
        "version": 1,
        "sources_dir": "sources/",
        "files": files,
        "metadata_only": METADATA_ONLY,
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true",
                        help="exit non-zero if the JSON is out of date")
    args = parser.parse_args()
    content = json.dumps(build(), indent=2, ensure_ascii=False) + "\n"
    if args.check:
        try:
            existing = OUTPUT.read_text(encoding="utf-8")
        except OSError:
            existing = ""
        if existing != content:
            print("sources-files.json is out of date", file=sys.stderr)
            sys.exit(1)
        print("sources-files.json is up to date")
        return
    OUTPUT.write_text(content, encoding="utf-8")
    print(f"wrote {OUTPUT}")


if __name__ == "__main__":
    main()
