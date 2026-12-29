# Session 1 asset source notes

Research date: 2026-12-29.

## Google Fonts (official `google/fonts` repository)

Each bundled font is from the matching official Google Fonts directory. Binary font files and each corresponding `OFL.txt` were downloaded from the `main` branch. The full license text is retained under `licenses/fonts/`.

| Family | Author credit (Google Fonts metadata) | Official directory | Font file |
|---|---|---|---|
| Limelight | Nicole Fally, Sorkin Type | https://github.com/google/fonts/tree/main/ofl/limelight | `Limelight-Regular.ttf` |
| Inter | Rasmus Andersson | https://github.com/google/fonts/tree/main/ofl/inter | `Inter[opsz,wght].ttf` |
| Oswald | Vernon Adams, Kalapi Gajjar, Cyreal | https://github.com/google/fonts/tree/main/ofl/oswald | `Oswald[wght].ttf` |
| Anton | Vernon Adams | https://github.com/google/fonts/tree/main/ofl/anton | `Anton-Regular.ttf` |
| Plus Jakarta Sans | Tokotype | https://github.com/google/fonts/tree/main/ofl/plusjakartasans | `PlusJakartaSans-Italic[wght].ttf` |

The GitHub directory pages were fetched to confirm the exact filenames, and each family’s `METADATA.pb` was inspected to record the designer. Each family directory contains its own SIL Open Font License text.

## Original project visual assets

- `starter_art.png`: generated 2026-12-29 for this Kablamity prototype with the Manus image-generation tool, using a prompt authored for Nathan Gregoire; no external image source.
- `character_cutout.png`: generated 2026-12-29 as a native-alpha variation referencing `starter_art.png`; no external image source.
- `deco_ornament.xml`: original geometric vector ornament drafted for Kablamity in this repository; no external source.

For project manifest values, generated art is credited as AI-generated for the project and references OpenAI’s Terms of Use: https://openai.com/policies/terms-of-use. The ornament is project-original and is not an externally licensed asset. Confirm project redistribution terms before any public distribution.

## Compose typography API note

The official Android Compose Material 3 design-system page states that Material 3 typography uses the `fontFamily` property on individual `TextStyle` entries rather than a `defaultFontFamily` constructor parameter. The Session 1 theme therefore applies the bundled Inter font to the Material 3 text scale and uses the other bundled families only in their named samples/use cases.

- Android Developers, Material 3 in Compose: https://developer.android.com/develop/ui/compose/designsystems/material3
- Verified 2026-12-29.

The pinned AndroidX Activity Compose 1.10.1 POM was checked; it declares `androidx.lifecycle:lifecycle-viewmodel` as a compile dependency and `kotlinx-coroutines-core` 1.7.3 as a runtime dependency. Session 1 declares the same coroutines version explicitly so its `Dispatchers.IO` and `withContext` API usage is on the compile classpath; it does not introduce an unlisted library.

- AndroidX Activity Compose 1.10.1 POM: https://dl.google.com/dl/android/maven2/androidx/activity/activity-compose/1.10.1/activity-compose-1.10.1.pom
- Verified 2026-12-29.
