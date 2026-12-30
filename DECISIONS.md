# DECISIONS

Choices not fixed by spec v2.4, per §0 and §23.3. SETTLED items are never changed here.

- D-001 (UNVERIFIED, OP-14): Provisional pins — Kotlin 2.2.21, KSP 2.2.21-2.0.4,
  Compose BOM 2025.10.01, Room 2.8.3, Hilt 2.57.2, WorkManager 2.11.2,
  core-ktx 1.17.0, activity-compose 1.11.0, core-splashscreen 1.0.1,
  coroutines 1.10.2, serialization-json 1.9.0. All verified to exist; final pin at
  first green build. AGP 8.13.0 / Gradle 8.13 / JDK 17 are SETTLED.
- D-002: Keystore at `keystore/kablamity-debug.jks`, alias/store/key passwords all
  `kablamity`, RSA 2048, 30-year validity. Debug-only key; repo stays private (§2.4).
- D-003: “Kablamity Bench” label via `src/benchmark/res/values/strings.xml` override
  of `app_name` (still strings.xml, H7/AC-26); `.bench` id suffix per §2.3.
- D-004: Debug tools live in `app/src/debugtools/java`, added to the debug and
  benchmark source sets; `src/release` carries a no-op `DebugToolsHost` stub so main
  code compiles unchanged (§2.3 rule 3).
- D-005: R8 smoke (serialization/Hilt/Room/WorkManager) lives in debugtools so the
  benchmark build verifies keep rules (§2.3 rule 2, EC-100). It moves into real
  features in V1; release never contains it.
- D-006: H5 reads as “no INTERNET, no dangerous permissions”. WorkManager’s normal
  permissions (WAKE_LOCK, ACCESS_NETWORK_STATE, RECEIVE_BOOT_COMPLETED) remain —
  they move no data. FOREGROUND_SERVICE and FOREGROUND_SERVICE_DATA_SYNC are removed
  with tools:node="remove" (H17/BX-7/AC-03). CI greps the merged manifest every build.
  OP-12 (expedited work while backgrounded) is tested in session 5.
- D-007: If the keystore file is absent, Gradle warns and falls back to default debug
  signing for local convenience; CI fails fast instead, enforcing BX-6 order.
- D-008: bootstrap-wrapper generates the wrapper in a temp dir (no AGP/SDK needed),
  verifies the distribution SHA-256, and bot-commits. Bot pushes intentionally do not
  trigger build-apk, so the keystore commit becomes the first build.
- D-009: Session-0 HUD is on by default with an in-memory toggle; the persisted
  `hudEnabled` setting (DM-09) arrives with V1 settings. HUD thermal labels are
  technical diagnostics, not localisable copy.
- D-010: Splash reads “288 dp asset, 192 dp visible circle” (standard SplashScreen
  geometry): dark circle on #14123A, no animation (§5.6).
- D-011: Launcher/splash emblem is a placeholder stepped ziggurat; final ornaments
  are OP-02 (session 2). Button corner treatment (45° stepped) also lands with the
  real UI components.
- D-012: Asset manifest schema: `{"assets":[{"path","sourceUrl","author","licence","date"}]}`
  relative to `assets/`; `checkAssetManifest` runs before every build (H16). The
  Licences screen will be generated from this file in V1.
- D-013: Phase 0 disables lintVital and configuration cache for CI speed/safety;
  re-enable lint for the V1 accessibility pass. Coil, Compose Navigation and
  hilt-work are deferred until their features land (§2.2 stays the target stack).
- D-014: versionName 0.0.1 / versionCode 1 for Phase 0; APK artifact retention 3 days
  (§2.4), keystore artifact 7 days; benchmark shares the concurrency group so a new
  push cancels a superseded run.
- D-015: Fonts are bundled in session 1 (§17.1); the session-0 wordmark uses the
  system font temporarily. Packages `render`, `data`, `export`, `work`, `tokens`
  (§23.1) are created when their first real file lands, not as empty folders.

- D-016 (session-0 finding): Gradle 8.13 will not execute the wrapper task in a
  directory without a settings file; bootstrap-wrapper now writes a stub
  settings.gradle.kts in the temp dir. Wrapper files are merge-copied into gradle/
  so libs.versions.toml is preserved (plain cp -r would nest gradle/gradle).
  The first automatic build-apk run failed at the BX-6 keystore guard before the
  keystore existed — expected behaviour, not a defect.

- D-017 (session-0 finding): Material3 1.4.0 (Compose BOM 2025.10.01) no longer
  depends on material-icons-core, and the material-icons artifacts are deprecated
  in favour of Material Symbols. Rather than add a deprecated dependency for two
  glyphs, the R8 smoke panel uses hand-drawn vector drawables in
  src/debugtools/res (wired into debug + benchmark source sets). Real Material
  Symbols assets arrive with the session-2 UI work. First-build log also showed:
  wrapper validation green, KSP/Room/Hilt green, SDK 36 present, ~2 min cold build.

- D-018 (OP-14 closed): first green build pins the toolchain — Kotlin 2.2.21,
  KSP 2.2.21-2.0.4, Compose BOM 2025.10.01, Room 2.8.3, Hilt 2.57.2,
  WorkManager 2.11.2, core-ktx 1.17.0, activity-compose 1.11.0,
  core-splashscreen 1.0.1, coroutines 1.10.2, serialization-json 1.9.0,
  on AGP 8.13.0 / Gradle 8.13 / JDK 17 with SDK 36 on the runner. D-001 is now PINNED.
  Install-over (AC-01) is proven via a versionCode/versionName bump because
  docs-only pushes skip CI.