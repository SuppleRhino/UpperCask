# UpperCask

**Whiskey journal & tasting notes — local-only, Android 8.0+.**

UpperCask is a personal whiskey ledger. Each entry records the label, what the bottle is and where it came from, what it cost, and what you found in the glass. Everything is stored on the device. There is no account, sync, analytics or internet permission; a manual backup file moves the library and its label photos to a new phone.

**Download:** [UpperCask v0.1.0 APK](https://github.com/SuppleRhino/UpperCask/releases/latest) — Android 8.0 or newer, sideload with "install unknown apps" allowed for your file manager or browser.

| Shelf (paper theme) | Shelf (ink theme) |
| --- | --- |
| ![UpperCask shelf in the paper theme](docs/shelf-light.png) | ![UpperCask shelf in the ink theme](docs/shelf-dark.png) |

## Design

The interface is a mid-century **Bauhaus ledger**: flat paper and slate ink, hard 2dp rules, offset shadows, numbered form sections, heavy grotesque headlines and tabular monospace data. There are no gradients except the functional whiskey-colour scale, no rounded cards, no pill-shaped chips, decorative eyebrow labels or paragraph-long card copy.

The palette is built on **Slate Color `#1B3644`** (colour 158) from Sanzo Wada's *A Dictionary of Color Combinations* (1933–34), using accents from documented Wada combinations that include Slate:

| Role | Colour | Source |
| --- | --- | --- |
| Ink / base | `#1B3644` Slate Color | Wada 158 |
| Action & error (paper theme) | `#A93400` Burnt Sienna | Wada 20, combo 263 |
| Sun blocks (paper theme) | `#FA9442` Golden Yellow | Wada 48, combo 140 |
| Teal family | `#0B5C6C` (darkened for text contrast) | derived from Antwarp Blue `#008AA1`, Wada 123, combo 140 |
| Olive | `#58771E` Olive Green | Wada 80, combo 243 |
| Paper canvas | `#F2E9D8` | tinted from Ivory Buff `#EBD999`, Wada 42, combo 243 |
| Warm shadow (ink theme) | `#D99E73` Ochraceous Salmon | Wada 50, combo 296 |
| Sun blocks (ink theme) | `#FFB852` Cream Yellow | Wada 47, combo 329 |

Both themes are checked automatically: `PaletteContrastTest` asserts WCAG AA (4.5:1) for every text/background pair the UI uses, including Material's snackbar, buttons and error colours.

The logo is deliberately simple: a paper cask silhouette with two hoops cut back to the slate ground and a golden bung. It is reused as the adaptive launcher icon, brand mark, loading screen and about mark.

## The log flow

One log is one complete tasting entry. The form is one scrollable page with five numbered sections, in this order:

1. **The label** — label photo, brand name\*, whiskey name\*, type\* (Single Malt, Blend, Bourbon, Rye, Other), age (leave blank for NAS).
2. **Origin** — country, region (if available).
3. **Cask & price** — cask types (Bourbon, Oak, Sherry, Port, Rum, Wine, Cognac, Virgin Oak, Peated, Mizunara; multi-select, plus **Other** free text for anything else), ABV, price with **Per bottle / Per drink** switch.
4. **In the glass** — colour slider from clear to dark with a **full-screen flat colour field** to hold beside your glass and match (also works from the detail screen), legs slider (thin & quick → thick & slow), nose suggestions with custom additions, flavour suggestions with custom additions, rating out of 10 in 0.1 steps.
5. **Verdict** — notes and favourite toggle.

### Required versus optional

Only four things are required, marked with `*` in the form: **brand name, whiskey name, type and rating**. Everything else can be left blank when you don't know it or didn't record it.

- Blank colour, legs, ABV, age, price, cask, origin, tags, notes and photo are stored as unset and shown as **Not recorded** / **NAS** rather than invented defaults.
- Type has no default: you choose it deliberately.
- If saving is blocked, the app scrolls to the first relevant section, marks the field with a 3dp error border and a specific message, lists every missing item in the sticky bar (`STILL NEEDED: …`) and announces that summary to screen readers.
- Leaving a form with unsaved edits asks **Discard changes?**; a new label photo picked for a log that is never saved is deleted.
- Colour choices are also given as text (`Amber · 58/100`), charts carry numbers, and selected options change luminance and weight, not just hue.

## Screens

- **Shelf** — count/score masthead, search, filter by favourites or style, log cards with label photo or geometric type artwork, price and colour.
- **Log detail** — large label photo (tap for full-screen viewer), rating, colour and legs (with full-screen compare/add colour), nose and flavour stamps, notes, facts table, delete.
- **Insights** — colour-block stat board, top pours, rating distribution, flavour map, style and origin breakdown.
- **Settings** — taster name, currency, System/Light/Dark appearance, backup export/import, erase library. Settings sections are editorial rules rather than a stack of cards.

## Data and backups

- Live data: `filesDir/uppercask-data.json` (one versioned document).
- Label photos: `filesDir/label-photos/photo-<uuid>.jpg`, copied from the system photo picker into private storage, downscaled to at most 1280px on the long edge (JPEG quality 82), with EXIF orientation applied. Source images over 32 MB are rejected.
- Saves write to a `.tmp` file, fsync, then atomically rename. An unreadable data file is moved aside as `uppercask-unreadable-<timestamp>.json` rather than overwritten.
- **Export backup** uses Android's system file picker (`CreateDocument`), default name `uppercask-backup-YYYY-MM-DD.json`. The file is a JSON envelope (`app: "uppercask"`, `formatVersion: 2`) holding every log and its label photos as base64.
- **Import backup** lets you pick any file, validates the envelope, photos, IDs, ranges and cross-references before showing a confirmation with log/photo counts and export date. Importing **replaces** the current library. A failed restore leaves the existing library untouched and removes newly written photos.
- No `INTERNET` permission. `allowBackup="false"`, so Android cloud backup is off as well.

Backup files from the pre-release `formatVersion: 1` layout are rejected with an explanation; this is the first shareable format.

## Accessibility and UX notes

- Primary controls are at least 48dp (top-bar buttons, bottom tabs, toggles, CTA, compare button); dense optional tag chips are at least ~32dp high with 8dp gaps.
- Text fields expose their label as an accessible name and error text as the field error; search has a hidden accessible label.
- Bottom navigation uses selectable tabs with icon descriptions suppressed so labels are not read twice.
- Focused fields change both border colour and border weight.
- No color-only status: favourite, errors, selection and chart values all have text or shape cues.

## Build and test

Requirements: JDK 17+ (Android Studio's JBR works), Android SDK platform **37.1**, build-tools **37.0.0**. The project uses AGP 9.5.2 (built-in Kotlin), Kotlin 2.4.21 compiler plugins, Compose BOM 2026.12.00, compileSdk 37.1, targetSdk 37, minSdk 26.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:lintDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. `assembleRelease` passes with R8 minification and resource shrinking.

### Release signing

The keystore is deliberately kept outside the repository and out of Git. To build a signed release, set these environment variables before running `:app:assembleRelease`:

```powershell
$env:UPPERCASK_KEYSTORE = 'C:\Users\Dean\AndroidKeys\uppercask-release.jks'
$env:UPPERCASK_KEYSTORE_PASSWORD = '<store password>'
$env:UPPERCASK_KEY_ALIAS = 'uppercask'
$env:UPPERCASK_KEY_PASSWORD = '<key password>'
.\gradlew.bat :app:assembleRelease
```

The signed APK is written to `app/build/outputs/apk/release/app-release.apk`; without those variables the release build is unsigned and only suitable for inspection. The v0.1.0 keystore and its credentials are stored on the build machine at `C:\Users\Dean\AndroidKeys\` (`uppercask-release.jks` and `uppercask-signing.txt`). **Back both up**: future updates must be signed with the same key to install over v0.1.0.

Unit tests cover backup round-trips and validation (including photos and nullable glass fields), analytics, pure log rules and palette contrast (30 tests). Lint passes with only dependency-update and adaptive-icon-folder advisory warnings.

## Project layout

```
app/src/main/java/com/supplerhino/uppercask/
  MainActivity.kt
  MainViewModel.kt              UI state, writes, export/import orchestration
  data/
    Models.kt                   WhiskeyLog, enums, taste suggestion groups
    Rules.kt                    rating snapping, colour/legs labels, bands
    Analytics.kt                ShelfStats and derived summaries
    Format.kt                   dates, money, ABV, age and volume formatting
    BackupCodec.kt              JSON envelope, sanitising, photo validation
    LocalStore.kt               atomic private data file + SAF I/O
    PhotoStore.kt               photo picker import, JPEG downscale, LRU cache
  ui/
    UpperCaskRoot.kt            navigation, bottom ledger bar, dialogs, snackbar
    theme/                      Wada palette, typography, shapes
    components/                 panels, buttons, fields, colour tools, rating, logo helpers
    screens/                    Shelf, LogDetail, LogForm, Insights, Settings
app/src/test/...                JVM unit tests
licenses/                       OFL texts for the bundled fonts
```

## Credits and licences

- [Sanzo Wada — A Dictionary of Color Combinations](https://sanzo-wada.dmbk.io/) (data from the public site) for the colour system and the 13 documented combinations containing Slate Color.
- **Archivo Black**, **Archivo** and **Space Mono** are bundled under the SIL Open Font License; licence texts are in `licenses/`.
- Material Symbols / Material 3 Compose components (Apache 2.0) for icons and base controls.
- UpperCask is a personal project; whiskey names and labels are the property of their respective owners.
