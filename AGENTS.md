# AGENTS.md — i-droid-02

Project rules. They apply to anyone working in this repository, human or automated.

## 1. Clean authors and commits

- No trailers, signatures, `Co-Authored-By`, "Generated with", or mentions of Freebuff, Codebuff, bots or assistants in commit messages.
- Contributors are real people only: no invented names, no "Uncle Scrooge", no bots added by hand.
- Commit messages are short, in English, imperative: what changes and why.
- The commit author is `Avvohacker <avvohacker@gmail.com>`.

## 2. Keep the work moving

- Delegate every task that involves waiting — research, long builds, downloads, deploys — to a subagent, and keep working in the main thread.
- Never block the main agent on a single operation: prepare the rest, then collect the result.
- Prefer batches of independent tool calls.

## 3. Automatic push

- Every meaningful change is committed and pushed to `main`; the push is part of the work, not an extra.
- After pushing, verify that GitHub Pages is up to date.
- No force pushes, no history rewrites.

## Context

- `docs/` holds the i-Droid 01 documentation; `site/` is the static site published to GitHub Pages from `main` via GitHub Actions.
- The project language is English throughout.
- Cite sources: data, quotes and links — not "I read it somewhere".

## License

All Rights Reserved. See [LICENSE](LICENSE).
