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

## Session 1 — setup (in progress)

| Check | Result |
| --- | --- |
| fetch-fonts green: 5 fonts + 5 OFL texts bot-committed, pulled in Spck (H15) | PASS |
| checkAssetManifest green with fonts + all images in manifest (H16) | _this build_ |
| Test card opens offline on the S20 FE; fonts render (Oswald/Inter/Anton/Jakarta italic) | _pending_ |
| Tier / finish / input-mode panel works; tier switch changes band, pip sides, rules box | _pending_ |
| Memory class + large class + Java/native heap logged on the S20 FE (13.2) | _pending_ |
| AGSL probe: trivial RuntimeShader compiles on the S20 FE driver (API 33 baseline) | _pending_ |
| R8 smoke still 4x OK on benchmark (regression check) | _pending_ |

## Sessions 1–5
To be added per §17.1. Go/no-go record per §17.3 (AC-27).