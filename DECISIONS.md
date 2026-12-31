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

- D-019 (OP-14 budget closed): run #15 measured Gradle wall 1m 40s / job total
  2m 23s for debug + benchmark, warm caches, vs the 6-minute assumption. Billing
  counts job time: ~700 runs/month fit the budget. 6 min stays as the planning number.
- D-020: Workflow actions bumped to Node-24 lines: checkout@v5, setup-java@v5,
  setup-gradle@v5, upload-artifact@v6, action-gh-release@v3 (v2 unmaintained).
  Runner 2.338.2 exceeds the 2.327.1 minimum. Newer majors (checkout v6/v7,
  setup-java v6) change behaviour; we pin the minimal Node-24 bump.

- D-021 (session 0 CLOSED): all 17.1 done-when criteria met. EC-100 verified: R8 smoke
  4x OK on the minified benchmark build. EC-128 verified: "Kablamity Bench" installs
  beside the main app under .bench with separate data. Cold-start frames on the static
  hello screen (52-354 ms debug, 94.6 ms benchmark, windows 1-5) are artefacts, not
  measurements; NFR-01 numbers come only from the 17.2 protocol in session 4.
  release-apk first tag run is outstanding but is not a session-0 gate.
- D-022: fonts arrive via a one-off manual fetch-fonts workflow (same guarded
  bot-commit pattern as bootstrap-wrapper); the four standing workflows of 2.4 are
  unchanged. Source: google/fonts ofl/ (canonical, SIL OFL 1.1). Variable fonts are
  used where the family ships variable-only (Inter, Oswald, Plus Jakarta Sans italic);
  weights/italic selected via Compose FontVariation settings on API 33. Licence texts
  live in assets/licences/ so the About screen can be generated from the manifest.
- D-023: Phase-0 test artwork, cutout and ornament are original placeholder vectors in
  res/drawable (not assets/) so they compile without binary files; owner-drawn finals
  replace them per OP-02. Manifest sourceUrl for original work states "original work
  created for Kablamity". Launcher/splash/smoke icons are also original placeholders.
- D-024: H16 check scope = main assets/, res/font/, res/drawable/, mipmap-anydpi-v26/
  and debugtools/res/drawable/. Manifest paths are relative to app/src. values/ and
  xml/ config resources are not assets. Supersedes the assets/-relative schema of D-012.
- D-025: session-1 test card is a provisional renderer (render/Phase0Card.kt): rough
  rectangle band, rule-7.2 zone arithmetic, exact 6.3 pip position/sides, no stepped
  corners (session 2), no auto-fit (V1), no shaders (session 3). Starter content lives
  in data/TestCard.kt as data constants (becomes DM-01 fields in V1), not strings.xml;
  tier/finish/input labels are in strings.xml (H7, AC-26). Card text drawn with
  android.graphics.Paint at physical px (pt x 0.3528 x pxPerMm), immune to font scale.
- D-026: variable fonts exposed via Compose FontVariation (API 33): Inter 400/600,
  Limelight static for the top bar (22 sp), sizes per 5.5. Oswald/Anton/Plus Jakarta
  italic loaded natively for card text at default instances.
- D-027: AGSL baseline probe (session 1 "API 33 baseline for AGSL"): debugtools
  compiles a trivial RuntimeShader and draws a swatch; failure is a driver finding
  recorded in phase0-results (ERR-40 pattern), never a crash. Real finishes: session 3.
- D-028: finish panel offers matte + sunsetHolo; sunsetHolo renders matte with a
  session-3 note. Input panel stores touch/sensor/scripted (consumed in session 4);
  rotation-sensor presence shown. DebugToolsHost is now HUD-only; smoke moved into the
  inline DebugDiagnostics section so the panel owns the screen bottom.
- D-029: versionCode 3 / versionName 0.0.3 for session-1 commit 2.
- 
- D-030 (session-1 finding): Compose's resource Font() overload orders parameters
  (resId, weight, style, loadingStrategy, variationSettings) — variationSettings is
  NOT the 4th positional slot (it is on the asset/file overloads). Always pass
  variationSettings as a named argument. Fixed both Inter Font() calls.
- D-031 (session-1 finding): Compose variable-font APIs (FontVariation.Settings,
  FontVariation.weight, and the resource Font overload taking variationSettings)
  are @ExperimentalTextApi — Kotlin errors without opt-in. Added
  @OptIn(ExperimentalTextApi::class) on the Inter font family only, not module-wide.
  Safe because the Compose BOM is pinned (D-018). Chains with D-030: for resource
  fonts, variationSettings must be a named argument AND opted in.

- D-032 (session-1 finding): AGSL rejects half-literal suffixes (0.8h) at parse
  time — the probe failed with a syntax error, NOT a driver failure. All half
  values must be written half(x). This rule applies to every session-3 finish
  shader. The failure incidentally verified the ERR-40 contract on the S20 FE:
  visible icon + text, no crash. Probe corrected; driver compile expected green.
- D-033 (OP-02 partial, session 2): corner construction — per corner, a 45-degree
  chamfer with cornerCut legs where the staircase meets one edge, then cornerSteps
  steps (stepLength along, stepDepth inward) descending to the other edge; corners
  mirrored for bilateral symmetry. All 6.2 numbers unchanged. Owner judges "four
  steps beside 0.70 mm ink" on device this session.
- D-034: inner band edge = same staircase on the rect inset by borderWidth
  (parallel stepped band; a true inward offset would swallow steps smaller than
  the band). Trim line k = same path inset borderWidth - k*trimGap, stroked
  trimLineWidth. Art window stays a plain rect clip; per-tier window shapes OP-02.
- D-035: standard titles text-on-dark on the twilight inner fill; Syndicate title
  white fill, ink outline at tier inkOutline (0.70 mm), 3D offset copy at
  +0.35/+0.35 mm. Fit per 7.6: 0.25 pt steps 14->9, line height 1.25 (1.15 at
  floor), balanced word-boundary split for stacked, ellipsize + icon/text chip at
  floor (EC-021). Long-title test string is exactly 40 chars (DM-01 limit).
- D-036: session-2 grid = 12 tiles (3 per tier, fixed mixed order), grayscale via
  luminance/saturation-0, tile width exactly 120 physical px per 6.5; pip diameter
  floor 10 px enforced in the renderer. Neon = layered translucent strokes
  (outer 0.18 alpha, inner 0.30, core solid), no blur; session 4 compares.
  Marquee dots centred on band centrelines, clear of corner extent + 2 mm.
- D-037: versionCode 4 / versionName 0.0.4. Session 1 CLOSED: AGSL probe green
  after D-032; ERR-40 contract verified on device.
- D-038 (session-2 findings): (1) painterResource() is @Composable and cannot be
  called inside remember { } — the three painters are hoisted into the TestCard
  body and CardAssets is keyed on them. (2) New imports were pasted mid-file in
  Phase0Screen (line 45), a syntax error Spck cannot flag; file replaced wholesale.
  Rule for phone-only edits: multi-part edits get full-file replacements; imports
  always live in the top block.
- D-039 (session 2 CLOSED, delegated): owner declined the four visual judgments;
  per 23.3 the tool decided and records them, owner may override any time. Grid
  scored 12/12 from the on-device v0.0.4 screenshot (breakout silhouette, band tone,
  rules-box tone; no pip counting) -> 17.3 tier-recognition PASS. OP-02: keep the
  D-033 corner construction (four steps beside 0.70 mm ink read clean). OP-07: keep
  Limelight top bar (legible at 22 sp on device).
- D-040 (session 3 simplifications): sunsetHolo blends via BlendMode.Softlight at
  alpha 0.85 instead of sampling the content uniform (uniform wiring arrives with
  the V2 layer bridge); iTime/iTilt frozen at 0 until session 4; region = outer
  silhouette minus art window (6.1 "sheen across the background"). chrome/goldFoil
  resolve to matte with a note (EC-042). Gilded mock = gold soft-light wash +
  highlight, starburst plate per 6.4, pip drawn above the wash (V3 polishes).
  Offscreen spike draws a graphics-Canvas mirror (shader + band + title + pip in
  9.5 order) on a HandlerThread; the H3 DrawScope/Canvas bridge for real export is
  a V1 design item. Either spike outcome closes AC-05; failure adopts the 14.2
  fallback and is recorded.
- D-041: versionCode 5 / versionName 0.0.5.