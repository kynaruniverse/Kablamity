# Phase 0 results

Protocol: spec §17.2. NFR-01 numbers come from the `benchmark` build only (AC-04).

## Session 0 — pipeline (fill in from the phone + CI)

| Check | Result |
| --- | --- |
| bootstrap-wrapper green; wrapper jar validated by setup-gradle | |
| create-keystore run BEFORE first build (BX-6) | |
| First build-apk green; build wall time (min) | |
| Second push installs over the first, no uninstall (AC-01) | |
| benchmark installs beside main app as “Kablamity Bench” (AC-01) | |
| R8 smoke on benchmark: serialization / Hilt / Room / WorkManager | / / / |
| HUD shows frame times on the S20 FE (note Hz + p95 at idle) | |
| Merged-manifest guard green (no INTERNET / FOREGROUND_SERVICE) | |
| SDK 36 present on runner; Compose BOM pin confirmed (OP-14) | |
| Findings / keep-rule fixes | |

## Sessions 1–5
To be added per §17.1. Go/no-go record per §17.3 (AC-27).