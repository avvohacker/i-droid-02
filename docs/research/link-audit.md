---
layout: default
title: External link audit
---

# External link audit

Scope: every external URL cited in `docs/research/` and `docs/hardware/modules/`.

Checked: 80 unique URLs. Method: HTTP HEAD followed by GET where needed, with a 20-second timeout per URL, redirects followed.

## Summary

- Responding (HTTP 200): 78
- Redirecting: 0
- Dead or blocked: 2

## Dead or blocked

| URL | Result |
| --- | --- |
| https://www.jameco.com/Jameco/Products/ProdDS/2291039.pdf | HTTP 403 |
| https://www.vishay.com/docs/81015/tsal7600.pdf | HTTP 404 |

## Redirects

None. No URL in the audited set redirected.

## Responding

All remaining 78 URLs returned HTTP 200. They are not listed individually here; the full set is the union of the two scopes above.
