---
layout: default
title: External link audit
---

# External link audit

Checked on: 2026-12-06
Command: `python3 tools/audit_links.py`

Scope: every external URL cited in any published page under `docs/`.

Checked: 107 unique URLs. Method: HTTP HEAD followed by GET where needed, with a 20-second timeout per URL, redirects followed.

## Summary

- Responding (HTTP 200): 100
- Redirecting: 4
- Rate limited, not confirmed (HTTP 429): 2
- Dead or blocked: 5

## Dead or blocked

| URL | Result |
| --- | --- |
| http://win.adrirobot.it/id_01/istruzioni/ | HTTP 403 |
| https://ieeexplore.ieee.org/iel5/100/4624568/04624593.pdf | HTTP 418 |
| https://www.jameco.com/Jameco/Products/ProdDS/2291039.pdf | HTTP 403 |
| https://www.reddit.com/r/robotics/comments/1luvpm4/does_anyone_remember_idroid_01_iqbot_01/ | HTTP 403 |
| https://www.vishay.com/docs/81015/tsal7600.pdf | HTTP 404 |

## Rate limited, not confirmed

These hosts answered HTTP 429 during this run. They are not dead; the attempt is recorded here so a reader can repeat it.

| URL | Result | Attempted on |
| --- | --- | --- |
| https://robotyka.pl/robot-i-droid-01-w-twoim-domu | HTTP 429 | 2026-12-06 |
| https://robotyka.pl/robot-i-droid-01-w-twoim-domu/ | HTTP 429 | 2026-12-06 |

## Redirects

| From | To |
| --- | --- |
| https://robotyka.pl/robot-i-droid-01-w-twoim-domu | https://robotyka.pl/robot-i-droid-01-w-twoim-domu/ |
| https://www.adrirobot.it/robot-deagostini-con-componenti-allegati-a-fascicoli | https://www.adrirobot.it/robot-deagostini-con-componenti-allegati-a-fascicoli/ |
| https://www.adrirobot.it/robot_a-fascicoli/robot-i-droid-01 | https://www.adrirobot.it/robot_a-fascicoli/robot-i-droid-01/ |
| https://www.adrirobot.it/tag/i-droid-01 | https://www.adrirobot.it/tag/i-droid-01/ |

## Responding

All remaining 100 URLs returned HTTP 200. They are not listed individually here.
