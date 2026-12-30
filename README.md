# Kablamity

Offline collectible-card designer for Android. Authoritative spec:
`Kablamity_Handoff_Spec_v2.md` (v2.4). Every non-fixed choice: `DECISIONS.md`.
Phase 0 measurements: `docs/phase0-results.md`.

## Phone-only build order (spec 2.4 / BX-6 — do it exactly once, in this order)

1. Push this skeleton to `main` from Spck. (No build runs yet if only docs changed;
   a code push without the keystore fails fast with a clear message — that is intended.)
2. GitHub → Actions → **bootstrap-wrapper** → Run workflow. A bot commits the
   Gradle 8.13 wrapper. Bot pushes do not trigger build-apk (GitHub recursion guard) — good:
   the keystore must come first.
3. Actions → **create-keystore** → Run workflow. Download the
   `kablamity-debug-keystore` artifact (a zip), unzip it in Files, then in Spck import
   `kablamity-debug.jks` into `keystore/` at the repo root. Commit + push.
4. That push runs **build-apk**. Download `kablamity-debug-apk`, unzip, tap
   `Kablamity-debug.apk`, install. If One UI blocks it, turn off Auto Blocker (OP-10).
5. Every later push installs over the previous build with data intact (NFR-12).

## Benchmark build (BX-1)
Actions → build-apk → Run workflow → tick `build_benchmark`. Installs beside the main
app as “Kablamity Bench” with separate data. Frame-time claims are measured ONLY on
this build (AC-04). The R8 smoke panel on its home screen must show 4× OK.

## Session 1 fonts: Actions -> fetch-fonts -> Run workflow (once). Then PULL in Spck before pushing again.

## Release
GitHub web → Releases → Draft new release → create tag `v0.0.1` → Publish.
The tag push runs release-apk and attaches `Kablamity-v0.0.1.apk`.

## Budget
2,000 private-repo minutes/month; the 6-min-per-build assumption is measured by the
“Build minutes” step on every run. Docs-only pushes (`*.md`, `docs/`) skip CI.