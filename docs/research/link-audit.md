---
layout: default
title: Link audit
---

# External link audit

Checked 139 unique http(s) URLs found in the Markdown pages of `docs/` with a HEAD request. Only URLs returning 404, 410, or no response are listed; no corrections were made.

| URL | Status | Pages containing it |
|---|---|---|
| http://www.xmocular.com/Upload/CMpdf/GDM1602H-01010919900.pdf | no response (URLError) | research/bom-sample.md, research/link-health.md |
| http://web.archive.org/web/20240915180858/https://www.nxp.com/docs/en/data-sheet/MC68HC908AP64.pdf (archived) | 404 | evidence-map.md, hardware/modules/arms-controller.md, hardware/modules/head-controller.md, hardware/modules/motherboard.md, link-health.md, research/consistency.md, research/link-health.md, source-drift.md |
| http://web.archive.org/web/20250210100659/https://www.nxp.com/docs/en/data-sheet/MC9328MXL.pdf (archived) | 404 | evidence-map.md, hardware/modules/brain-and-vision.md, link-health.md, research/consistency.md, research/link-health.md, source-drift.md |
| http://web.archive.org/web/20260905083136/https://www.nxp.com/docs/en/data-sheet/MC9S08GB60.pdf (archived) | 404 | evidence-map.md, hardware/modules/base-controller.md, link-health.md, research/consistency.md, research/link-health.md, source-drift.md |
| http://web.archive.org/web/20260717110705/https://www.nxp.com/products/HC08AP (archived) | 404 | hardware/modules/arms-controller.md, hardware/modules/head-controller.md, hardware/modules/motherboard.md, research/consistency.md, research/link-health.md |
| link retired, source not reachable at 2026-12-08 | 404 | hardware/modules/base-controller.md, research/consistency.md, research/link-health.md |
| link retired, source not reachable at 2026-12-08 | 404 | hardware/modules/brain-and-vision.md, research/consistency.md, research/link-health.md |
| link retired, source not reachable at 2026-12-08 | no response (TimeoutError) | evidence-map.md, hardware/modules/voice.md, link-health.md, research/consistency.md, research/link-health.md, source-drift.md |
| http://web.archive.org/web/20170807105027/http://www.vishay.com/docs/81015/tsal7600.pdf (archived) | 404 | evidence-map.md, gap-audit.md, gaps.md, hardware/modules/head-controller.md, link-health.md, measure.md, measurement-form.md, open-gaps.md, research/consistency.md, research/link-audit.md, research/link-health.md, research/wanted.md, source-drift.md, work-graph.md |
| link retired, source not reachable at 2026-12-08 | 404 | research/link-health.md |

## Resolution of the ten dead links

- `http://www.xmocular.com/Upload/CMpdf/GDM1602H-01010919900.pdf` (manufacturer page; the distributor page that pointed to it is no longer reachable).
- `https://www.nxp.com/docs/en/data-sheet/MC68HC908AP64.pdf` -> `http://web.archive.org/web/20240915180858/https://www.nxp.com/docs/en/data-sheet/MC68HC908AP64.pdf` (archived).
- `https://www.nxp.com/docs/en/data-sheet/MC9328MXL.pdf` -> `http://web.archive.org/web/20250210100659/https://www.nxp.com/docs/en/data-sheet/MC9328MXL.pdf` (archived).
- `https://www.nxp.com/docs/en/data-sheet/MC9S08GB60.pdf` -> `http://web.archive.org/web/20260905083136/https://www.nxp.com/docs/en/data-sheet/MC9S08GB60.pdf` (archived).
- `https://www.nxp.com/products/HC08AP` -> `http://web.archive.org/web/20260717110705/https://www.nxp.com/products/HC08AP` (archived).
- `https://www.nxp.com/products/S08GB` -> retired: link retired, source not reachable at 2026-12-08.
- `https://www.nxp.com/products/i.MXL` -> retired: link retired, source not reachable at 2026-12-08.
- `https://www.radioradar.net/en/datasheets_search/R/S/C/RSC-4128_Sensory.pdf.html` -> retired: link retired, source not reachable at 2026-12-08.
- `https://www.vishay.com/docs/81015/tsal7600.pdf` -> `http://web.archive.org/web/20170807105027/http://www.vishay.com/docs/81015/tsal7600.pdf` (archived).
- `https://www.vishay.com/en/product/81015` -> retired: link retired, source not reachable at 2026-12-08.
