# Phase 0 results

Protocol: spec §17.2. NFR-01 numbers come from the `benchmark` build only (AC-04).

## Session 0 — pipeline (CLOSED 2026-12-31)

| Check | Result |
| --- | --- |
| bootstrap-wrapper green (after D-016 fix); wrapper jar validated in CI (AC-02) | PASS |
| create-keystore ran before first build (BX-6); early red runs were the guard working | PASS |
| SDK 36 on runner; pins confirmed at first green build (OP-14, D-018) | PASS |
| Merged-manifest guard green: no INTERNET / FOREGROUND_SERVICE, allowBackup false (AC-03) | PASS |
| Push from Spck -> installable APK; install-over v0.0.1 -> v0.0.2, no uninstall (AC-01, NFR-12) | PASS |
| Benchmark installs beside main app as "Kablamity Bench", separate .bench data (EC-128) | PASS |
| HUD live on S20 FE, debug + benchmark: 120 Hz, deadline 8.3 ms, thermal, build type | PASS |
| R8 smoke on MINIFIED benchmark: serialization / Hilt / Room / WorkManager (EC-100) | 4x OK — PASS |
| Build minutes (run #15, debug+benchmark, warm): Gradle 1m 40s, job 2m 23s vs 6-min assumption | PASS |
| release-apk first tag run | pending (optional; not a session-0 gate) |

Observations (NOT NFR-01 measurements — static hello screen, cold start, AC-04):
- First frames 52.2 / 354.5 ms (debug), 94.6 ms (benchmark), windows 1-5: cold-start artefacts.
- Thermal SEVERE right after installs -> MODERATE minutes later: phone cooling.
  Session-4 protocol requires a cool start, 60 Hz, brightness 50%, saver off (17.2).
- Billing counts job time (~2.5 min/run): ~700 runs/month inside the 2,000-minute budget.

## Session 1 — setup

| Check | Result |
| --- | --- |
| fetch-fonts green: 5 fonts + 5 OFL texts bot-committed, pulled in Spck (H15) | PASS |
| checkAssetManifest green with fonts + all images in manifest (H16) | PASS |
| Test card opens offline on the S20 FE; fonts load; v0.0.3 installs over v0.0.2 | PASS |
| Tier / finish / input-mode panel works; rotation sensor present | PASS |
| Memory logged (13.2): SM-G781B API 33, class 256 MB, large 512 MB, lowRam no; Java 7.1/256 MB, native 11.4 MB (size 14.1) — 160 MiB ceiling fits the standard heap, no largeHeap needed | PASS |
| AGSL probe: first attempt failed on probe syntax (0.8h suffix, D-032), not the driver; ERR-40 pattern verified on device (icon + text, no crash) | FINDING |
| AGSL probe green after half() fix + swatch visible | PASS |
| R8 smoke regression on debug: 4x OK | PASS |

Observations (debug, not NFR-01 measurements — AC-04):
- HUD at 120 Hz: frame 5.4 ms, p95 -0.4 ms over full 600-frame window, 28/600 dropped.
- Thermal SEVERE during heavy install activity; session-4 benchmarks require a cool
  start (17.2). Re-check thermal when cool and idle; record if it persists.

## Session 2 — frames (in progress)

| Check | Result |
| --- | --- |
| Generator renders all four tiers from 6.2 numbers (steps, notch, marquee, breakout) | _pending_ |
| Grayscale 12-tile grid at 120 px: tiers named from silhouette alone (target 11+/12) | _pending_ |
| Long title (40 chars): Oswald one line, shrunk or warned at 9 pt | _pending_ |
| Syndicate: Anton stacked two lines, outlined, legible | _pending_ |
| Four steps beside 0.70 mm ink: owner verdict (busy / fine) | _pending_ |
| Limelight top-bar verdict (OP-07: keep / swap to Oswald) | _pending_ |

## Session 2 — frames (CLOSED, delegated per D-039)

## Session 3 — tier/finish + offscreen spike (in progress)

| Check | Result |
| --- | --- |
| Matte Syndicate + holo Street keep pip, geometry, title (17.1 decoupling) | _pending_ |
| Tier change preserves explicit override; "Use tier default" restores (AC-18) | _pending_ |
| Gilded is an override, not a fifth tier; starburst behind pip (6.4) | _pending_ |
| Offscreen spike 815x1110 and 1630x2220 produce correct shader PNGs (AC-05) | _pending_ |
| Shader compile failure path shows ERR-40 row, never crashes | _pending (probe only)_ |
## Sessions 1–5
To be added per §17.1. Go/no-go record per §17.3 (AC-27).