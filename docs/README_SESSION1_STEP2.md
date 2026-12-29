# Session 1 — Step 2: offline setup screen

Apply this overlay only after Step 1 has been pushed and its GitHub Actions build is green.

1. Extract the Step 2 archive into the repository root, merging the included `app/`, `gradle/`, `DECISIONS.md`, and `docs/` paths. Overwrite only matching paths; do not replace the wrapper, keystore, workflows, or unrelated files.
2. Commit with: `Add Phase 0 Session 1 offline setup screen`.
3. Push and wait for the `build-apk` workflow. Do not mark the Android build as successful until Actions confirms it.
4. Download the new debug APK and try installing it over the previously installed APK. Do not uninstall if Android reports a signing mismatch; stop and report the message so the repository’s signing state can be checked first.
5. On the phone, verify that the app opens with no network connection; the tier, finish, and input selectors respond; the starter artwork, transparent cutout, ornament, and all five font samples appear; and memory-class/maximum-heap values are shown. The same memory values are written to Logcat under `KablamityMemory`.
6. Record the Actions run and phone observations in `docs/phase0-results.md`. Selectors are transient demo state only: no finish renderer, sensor reading, database, library, or full editor is included.

Before replacing `DECISIONS.md` or `docs/phase0-results.md`, compare each with your repository copy and merge rather than overwrite if you have added newer decisions or results.
