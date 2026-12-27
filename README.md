# UpperCask

**A private whiskey journal and tasting notebook for Android — local-only, no account, no cloud.**

UpperCask helps you remember what you drank, what it cost, and what you actually thought of it. Log a bottle at home or a dram at the bar; keep label photos, tasting notes, flavour tags and scores together in one place. Everything stays on your phone. There is no sign-up, no sync, no analytics and no `INTERNET` permission. A manual backup file can move your library and photos to a new phone.

**Download:** [UpperCask APK](https://github.com/SuppleRhino/UpperCask/releases/latest) — Android 8.0 or newer. Sideload it with "install unknown apps" allowed for your file manager or browser.

## What it does

- **The Shelf** — a register of every whiskey you have logged, with a searchable, filterable list and a summary of counts, countries, favourites and average score.
- **Full log entries** — brand, whiskey name, style, age, ABV, country, region, cask types, price, colour, legs, nose and flavour tags, rating, notes, favourite flag and a label photo.
- **Label photos** — take or pick a photo from your gallery; it is stored privately on the device. Tap a photo on the detail screen to view it full screen.
- **Whiskey colour match** — match the shade in your glass with a slider, or open a full-screen colour field to hold beside the glass and compare.
- **Tasting vocabulary** — suggested nose and flavour tags with the ability to add your own custom tags.
- **Insights** — total logs and spend, average score, top pours, how your scores are distributed, your flavour map, and style/origin breakdowns.
- **Search and filters** — search names, brands, places, casks, tags and notes; filter by favourites or style.
- **Private backups** — export the whole library (logs and label photos) to a single JSON file and import it again on the same or a new phone.
- **Light, dark or system appearance** — choose your preferred theme in Settings.
- **No clutter** — no internet permission, no ads, no tracking, no accounts.

## How to use it

1. **Log your first whiskey** from the Shelf with the **LOG** button. Only four things are required: **brand name**, **whiskey name**, **type** and **rating**. Everything else can be left blank if you don't know it or didn't record it.
2. **Fill in as much as you like** across the form's five sections:
   - **The label** — photo, brand, name, type, age.
   - **Origin** — country and region.
   - **Cask & price** — cask types (multi-select, plus free-text "Other"), ABV, price and whether it was a bottle or a bar pour.
   - **In the glass** — colour, legs, nose tags, flavour tags and rating out of 10.
   - **Verdict** — your notes and a favourite toggle.
3. **Save** your entry. Missing items are highlighted clearly, and leaving with unsaved changes asks before discarding.
4. **Tap any card on the Shelf** to open the full log, edit it, change its colour, view its label photo, mark it as a favourite or delete it.
5. **Check Insights** to see your scoring and flavour patterns over time.
6. **Export a backup** from Settings whenever you want a safe copy. **Import backup** validates the file first and shows what will be restored before replacing the library on the device.

### Required vs optional fields

Only **brand**, **name**, **type** and **rating** are required. Blank colour, legs, ABV, age, price, cask, origin, tags, notes and photo are stored as unset and shown as **Not recorded** / **NAS** rather than guessed.

## Privacy and backups

- All data lives on the device: `uppercask-data.json` in the app's private storage, with label photos in a private `label-photos` folder.
- The app declares no `INTERNET` permission and disables Android cloud backup.
- **Export backup** creates `uppercask-backup-YYYY-MM-DD.json` containing every log and its label photos.
- **Import backup** checks the file, photos, IDs and cross-references before asking for confirmation. A failed import leaves the existing library untouched.
- Backups from pre-release version 1 files are rejected with an explanation; version 2 is the shareable format.

## Accessibility and UX

- Primary controls meet the 48dp touch-target guideline.
- Text fields expose their labels to screen readers and announce errors as field errors.
- Bottom navigation tabs expose their selected state without reading labels twice.
- Selection, errors, favourite state and chart values are conveyed with text or shape cues, not colour alone.

## Build and test

Requirements: JDK 17+ (Android Studio's JBR works), Android SDK platform **37.1**, build-tools **37.0.0**. The project uses AGP 9.5.2, Kotlin 2.4.21, Compose BOM 2026.12.00, compileSdk 37.1, targetSdk 37, minSdk 26.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:lintDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

### Release signing

The keystore is kept outside the repository. To build a signed release, set these environment variables before running `:app:assembleRelease`:

```powershell
$env:UPPERCASK_KEYSTORE = '<path to keystore>'
$env:UPPERCASK_KEYSTORE_PASSWORD = '<store password>'
$env:UPPERCASK_KEY_ALIAS = 'uppercask'
$env:UPPERCASK_KEY_PASSWORD = '<key password>'
.\gradlew.bat :app:assembleRelease
```

The signed APK is written to `app/build/outputs/apk/release/app-release.apk`; without those variables the release build is unsigned. Future updates must be signed with the same keystore to install over an existing release.

Unit tests cover backup round-trips and validation, analytics, log rules and palette contrast. Lint passes with only dependency-update and adaptive-icon-folder advisory warnings.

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
    UpperCaskRoot.kt            navigation, bottom bar, dialogs, snackbar
    theme/                      palette, typography, shapes
    components/                 shared controls, panels, fields, colour tools
    screens/                    Shelf, LogDetail, LogForm, Insights, Settings
app/src/test/...                JVM unit tests
```

## Credits and licences

- Bundled fonts are used under the SIL Open Font License; licence texts are in `licenses/`.
- Material Symbols / Material 3 Compose components (Apache 2.0) for icons and base controls.
- UpperCask is a personal project; whiskey names and labels are the property of their respective owners.
