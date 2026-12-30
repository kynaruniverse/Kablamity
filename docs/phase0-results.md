# Phase 0 results

Protocol: spec §17.2. NFR-01 numbers come from the `benchmark` build only (AC-04).

## Session 0 — pipeline

| Check | Result |
| --- | --- |
| bootstrap-wrapper green (after D-016 fix); wrapper jar validated in CI | PASS |
| create-keystore ran before first build (BX-6); early red runs were the guard working | PASS |
| SDK 36 present on runner; dependency pins confirmed (OP-14, D-018) | PASS |
| Merged-manifest guard green (no INTERNET / FOREGROUND_SERVICE; allowBackup false) | PASS |
| Debug APK installs and runs on the S20 FE (screenshot kept by owner) | PASS |
| HUD on S20 FE: 120 Hz, deadline 8.3 ms, thermal + build type shown | PASS |
| R8 smoke harness on debug: serialization / Hilt / Room / WorkManager | 4x OK |
| First green build wall time (from CI summary) | _fill in_ |
| Install-over, no uninstall, v0.0.1 -> v0.0.2 (AC-01) | _pending_ |
| Benchmark installs beside main app as "Kablamity Bench" (AC-01, EC-128) | _pending_ |
| R8 smoke on benchmark (EC-100 — the actual keep-rule verdict) | _pending_ |

Observations (not NFR-01 measurements, AC-04 — debug build):
- Startup frames 52.2 ms, p95 +112.0 ms, window 5: cold-start artefact on a static
  screen; expected, no action.
- Thermal status SEVERE at idle immediately after install; phone likely warm from
  install activity. Re-check when cool; session-4 benchmarks require a cool start (17.2).

## Sessions 1–5
To be added per §17.1. Go/no-go record per §17.3 (AC-27).