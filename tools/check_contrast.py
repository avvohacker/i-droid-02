#!/usr/bin/env python3
"""Check the contrast ratio of colour pairs used by the site.

Usage:
    python3 tools/check_contrast.py --css _site/assets/main.css
    python3 tools/check_contrast.py --css _site/assets/main.css --check

The tool parses a compiled CSS file, extracts the colours for a fixed list of
selector/property pairs, computes the WCAG 2.1 relative luminance and contrast
ratio, and prints a table. With --check it exits with status 1 if any pair is
below its threshold (4.5:1 for normal text, 3:1 for large text and for user
interface components such as borders).
"""

import argparse
import re
import sys


def parse_css(text):
    rules = {}
    for selector_block, body in re.findall(r"([^{}]+)\{([^{}]*)\}", text):
        for declaration in body.split(";"):
            if ":" not in declaration:
                continue
            prop, value = declaration.split(":", 1)
            prop = prop.strip()
            value = value.strip()
            for selector in selector_block.split(","):
                selector = selector.strip()
                if not selector:
                    continue
                rules.setdefault(selector, {})[prop] = value
    return rules


def hex_to_rgb(value):
    value = value.strip()
    if not value.startswith("#"):
        return None
    value = value.lstrip("#")
    if len(value) == 3:
        value = "".join(char * 2 for char in value)
    if len(value) != 6:
        return None
    try:
        return tuple(int(value[i:i + 2], 16) for i in (0, 2, 4))
    except ValueError:
        return None


def relative_luminance(rgb):
    def channel(value):
        value = value / 255.0
        if value <= 0.03928:
            return value / 12.92
        return ((value + 0.055) / 1.055) ** 2.4

    r, g, b = rgb
    return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b)


def contrast_ratio(foreground, background):
    l1 = relative_luminance(foreground)
    l2 = relative_luminance(background)
    lighter = max(l1, l2)
    darker = min(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)


def colour(rules, selector, prop, fallback=None):
    rule = rules.get(selector, {})
    value = rule.get(prop, fallback)
    if value is None:
        return None
    return hex_to_rgb(value)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--css", default="_site/assets/main.css", help="compiled CSS file to read")
    parser.add_argument("--check", action="store_true", help="exit non-zero if any pair is below threshold")
    args = parser.parse_args()

    try:
        text = open(args.css, encoding="utf-8").read()
    except OSError as error:
        print(f"cannot read CSS file {args.css}: {error}", file=sys.stderr)
        sys.exit(1)

    rules = parse_css(text)
    body_background = colour(rules, "body", "background-color", "#fdfdfd")
    if body_background is None:
        body_background = (253, 253, 253)

    # (label, foreground selector, property, background, threshold, kind)
    pairs = [
        ("body text", "body", "color", body_background, 4.5),
        ("link", "a", "color", body_background, 4.5),
        ("visited link", "a:visited", "color", body_background, 4.5),
        ("blockquote", "blockquote", "color", body_background, 4.5),
        ("table text", "table", "color", body_background, 4.5),
        ("table text on even row", "table", "color", colour(rules, "table tr:nth-child(even)", "background-color", "#f7f7f7"), 4.5),
        ("table text on header", "table", "color", colour(rules, "table th", "background-color", "#f0f0f0"), 4.5),
        ("footer text", ".footer-col-wrapper", "color", body_background, 4.5),
        ("post meta", ".post-meta", "color", body_background, 4.5),
        ("site title (large)", ".site-title", "color", body_background, 3.0),
        ("button border (UI)", None, None, None, 3.0),
    ]

    # Manual pair for the button border colour, which is set in page styles.
    manual_pairs = [
        ("button border (UI)", (89, 89, 89), (244, 246, 248), 3.0),
    ]

    print(f"{'Pair':<32}{'Foreground':<12}{'Background':<12}{'Ratio':>8}  {'Threshold':>10}  Result")
    print("-" * 88)

    failures = 0
    for label, selector, prop, background, threshold in pairs:
        if selector is None:
            continue
        foreground = colour(rules, selector, prop)
        if foreground is None:
            print(f"{label:<32}{'n/a':<12}{'n/a':<12}{'n/a':>8}  {threshold:>10.1f}  FAIL (colour not found)")
            failures += 1
            continue
        if isinstance(background, tuple):
            bg = background
            bg_text = "#{:02x}{:02x}{:02x}".format(*bg)
        else:
            bg = body_background
            bg_text = "#{:02x}{:02x}{:02x}".format(*bg)
        ratio = contrast_ratio(foreground, bg)
        passed = ratio >= threshold
        if not passed:
            failures += 1
        fg_text = "#{:02x}{:02x}{:02x}".format(*foreground)
        print(f"{label:<32}{fg_text:<12}{bg_text:<12}{ratio:>8.2f}  {threshold:>10.1f}  {'PASS' if passed else 'FAIL'}")

    for label, foreground, background, threshold in manual_pairs:
        ratio = contrast_ratio(foreground, background)
        passed = ratio >= threshold
        if not passed:
            failures += 1
        fg_text = "#{:02x}{:02x}{:02x}".format(*foreground)
        bg_text = "#{:02x}{:02x}{:02x}".format(*background)
        print(f"{label:<32}{fg_text:<12}{bg_text:<12}{ratio:>8.2f}  {threshold:>10.1f}  {'PASS' if passed else 'FAIL'}")

    print("-" * 88)
    print(f"Failures: {failures}")
    if args.check and failures:
        sys.exit(1)


if __name__ == "__main__":
    main()
