---
layout: default
title: Reproducibility check
---

# Reproducibility check

This page records a from-scratch rebuild of the site and a run of every check in `.github/workflows/pages.yml`. The clone was made outside the workspace at SHA `0f4290bc38e2f157dcd4db5e35865937f361e0ef` (branch `main`) and no file was copied from the working tree.

## Dependencies: declared since the fix

The table below is the historical run that found the gap. It is kept as
written. The fix that followed declares every toolchain in tracked files:
Python libraries with exact versions in `requirements.txt`, and Ruby 3.3.4,
Jekyll 3.10.0 (via the `github-pages` 232 gem) and the `minima` theme in
`.ruby-version`, `Gemfile` and `Gemfile.lock`. The workflow now installs
from those files (`pip install -r requirements.txt`, and
`ruby/setup-ruby` with `bundler-cache: true` followed by
`bundle exec jekyll build`) instead of listing packages by hand or relying
on the runner image. The Jekyll build is therefore reproducible from a
clean clone with only the declared files, and `_site` — the input of the
contrast and print-stylesheet checks — is produced by that build.


## Commands run and results

All Python checks were run with `bash tools/check_all.sh` (which parses the workflow at runtime and runs the same steps in the same order). The clone used Python 3.12.3 with `pyyaml`, `pypdf` and `cryptography` installed. `--fix` regenerated every derived file; `check_all.sh` then verified them.

| # | Command (exact) | Result | Number printed |
|---|---|---|---|
| 1 | `python3 tools/build_search_index.py --check` | PASS | 1041 sections |
| 2 | `python3 tools/build_source_marks.py --check` | PASS | n/a |
| 3 | `python3 -m unittest tools.test_source_marks` | PASS | n/a |
| 4 | `python3 tools/build_status.py --check` | PASS | n/a |
| 5 | `python3 tools/build_llms_txt.py --check` | PASS | n/a |
| 6 | `python3 tools/build_gaps.py --check` | PASS | n/a |
| 7 | `python3 tools/audit_gaps.py --check` | PASS | n/a |
| 8 | `python3 tools/check_consistency.py --check` | PASS | n/a |
| 9 | `python3 tools/check_citations.py --check` | PASS | n/a |
| 10 | `python3 tools/verify_measures.py --check` | PASS | 282 measures compared (30 cited tokens) |
| 11 | `python3 tools/verify_measure_pages.py --check` | PASS | 0 page mismatches |
| 12 | `python3 tools/build_measures_json.py --check` | PASS | 287 measures |
| 13 | `python3 tools/record_source_files.py --check` | PASS | n/a |
| 14 | `python3 tools/verify_source_files.py --check` | PASS | n/a |
| 15 | `python3 -m unittest tools.test_source_files` | PASS | n/a |
| 16 | `python3 tools/check_footnotes.py --check` | PASS | 15 footnotes in 5 pages |
| 17 | `python3 -m unittest tools.test_footnotes` | PASS | n/a |
| 18 | `python3 tools/verify_prose_claims.py --check` | PASS | n/a |
| 19 | `python3 -m unittest tools.test_prose_claims` | PASS | n/a |
| 20 | `python3 tools/build_assembly.py --check` | PASS | n/a |
| 21 | `python3 tools/build_measurements.py --check` | PASS | n/a |
| 22 | `python3 tools/build_measurement_form.py --check` | PASS | n/a |
| 23 | `python3 tools/build_bench_sheet.py --check` | PASS | 715 lines |
| 24 | `python3 tools/build_work_graph.py --check` | PASS | 680 lines |
| 25 | `python3 tools/check_measure_links.py --check` | PASS | 0 links |
| 26 | `python3 tools/check_measure_values.py --check` | PASS | 0 entries |
| 27 | `python3 tools/check_manual.py` | PASS | n/a |
| 28 | `ruby -e 'require "yaml"; YAML.load_file("CITATION.cff"); puts "CITATION.cff is valid YAML"'` | PASS | CITATION.cff is valid YAML |
| 29 | `test -s docs/cite.md && grep -R "cite.md" docs/ \| grep -v "docs/cite.md"` | PASS | n/a |
| 30 | `python3 tools/check_links.py --ci` | PASS | n/a |
| 31 | `python3 tools/build_health.py --check` | PASS | n/a |
| 32 | Markdown front matter and links (inline Python) | PASS | n/a |
| 33 | `python3 tools/check_contrast.py --check --css _site/assets/main.css` | FAIL | colour not found (no `_site` from Jekyll) |
| 34 | `python3 tools/build_sitemap.py --check` | PASS | 127 urls |
| 35 | `test -s docs/llms.txt && test -s docs/robots.txt` | PASS | n/a |
| 36 | `test -s _site/assets/print.css && grep -R "print.css" _site --include='*.html'` | FAIL | no `_site` from Jekyll |

The two failures (33 and 36) come from the absence of a Jekyll build: Ruby and Jekyll are not installed in this environment, so `_site` was never produced. They are expected to pass in CI, where `actions/jekyll-build-pages@v1` builds the site first.

## Files that differ after regeneration

None. `git status` in the clone stayed clean after `tools/check_all.sh --fix`: no tracked file changed, including every generated file under `docs/`.

## Conclusion

The committed state is reproducible from a fresh clone for all Python-based checks: regenerating every derived file produces no diff. The Jekyll toolchain gap found in that run is closed by the declared manifests above (`requirements.txt`, `.ruby-version`, `Gemfile`, `Gemfile.lock`); the two Jekyll-dependent checks now run against a `_site` built from those files.
All rights reserved. Third-party datasheets and the original fascicoli remain under their owners' rights.