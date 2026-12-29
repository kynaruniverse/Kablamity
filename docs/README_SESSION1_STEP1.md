# Session 1 — Step 1: assets and provenance gate

Apply this overlay to the root of the existing Kablamity repository. It preserves the existing Android project, workflows, wrapper, keystore, and Session 0 screen while adding the Session 1 assets and H16 validation.

1. Extract the Step 1 archive and merge its `app/`, `assets/`, `licenses/`, and `docs/` paths into the repository root. Overwrite only matching paths. Do not replace or delete the wrapper, keystore, workflows, or other existing files.
2. Commit with: `Add Phase 0 Session 1 assets and manifest validation`.
3. Push and wait for the existing GitHub Actions `build-apk` workflow to finish. The Gradle `preBuild` task now runs `verifyAssetManifest`; a successful build should report that all registered source assets were found.
4. Continue to Step 2 only after this commit is green.

This first commit intentionally retains the existing Session 0 hello screen. It adds one starter artwork, one native-alpha character cutout, an original Deco ornament, the five OFL fonts and full license texts, attribution metadata, and the manifest check. No app feature, library, database, network permission, or editor is added in Step 1.

The owner-reported Session 0 APK download/install is recorded in `phase0-results.md`; that record does not assert stable signing or install-over-install success.

Before replacing `docs/phase0-results.md`, compare it with your repository copy. Merge the owner-reported result and Session 1 placeholder into your copy if it contains any newer notes; do not discard your own entries.
