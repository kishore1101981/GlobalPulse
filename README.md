# PayPannu

**PayPannu — Split, Convert & Scan.** An ultra-lightweight, offline-first Android daily and travel utility combining a **zero-friction expense splitter** (for personal self tracking & multi-friend groups), **real-time INR-default currency converter**, **on-device translator**, and **smart camera menu/receipt scanner** inside a ColorOS 17 liquid-glass workspace.

Designed to stay **under 8 MB** initial APK download size with zero bundled ML models, zero account sign-in, and full accessibility support.

---

## Architecture Overview

QuickPocket replaces traditional tabs and navigation drawers with a single-screen, thumb-friendly architecture:

- **Top Status Pill:** Live daily spend total, home currency indicator, offline/cached rate badge, and quick access to group settlement & settings.
- **Dynamic Contextual Canvas:** Smoothly morphs between four modes via the bottom **Thumb Mode Switcher**:
  - **Split** — Swipeable card stack (swipe right to split with group, swipe left to archive), one-tap presets (`+$5 Coffee`, `+$15 Lunch`), and hold-to-speak voice logging (`SpeechRecognizer`).
  - **Convert** — Instant dual-currency calculator backed by auto-cached daily exchange rates (Frankfurter API with jsDelivr fallback & DataStore cache) and one-tap **Log as Expense**.
  - **Translate** — Split-card live text & voice translator powered by on-demand ML Kit Translation models, `TextToSpeech` playback, quick-swap language pills, and a high-contrast **Show Fullscreen** placard.
  - **Scan** — Live CameraX viewfinder + unbundled Google Play Services ML Kit Text Recognition + multi-currency regex `PriceParser` + on-device translator. Displays side-by-side **Translated Text** and **Converted Home Currency Price** chips. Also supports zero-permission Photo Picker imports.
- **Zero-Account Group Settlement:** Minimum-cash-flow debt solver with shareable text summary and an offline Canvas-drawn QR code (ZXing Core).
- **Jetpack Glance Home-Screen Widget:** One-tap `+$5` / `+$15` expense logging and deep links (`quickpocket://mode/{mode}`) directly into Scan, Translate, or Convert.

### Package Layout

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Edge-to-edge host & Glance deep links
├── data/
│   ├── model/ExpenseModels.kt       # Entities, currencies, modes, scan models
│   ├── local/
│   │   ├── ExpenseDao.kt            # Room reactive Flow DAO
│   │   ├── QuickPocketDatabase.kt   # Local SQLite database
│   │   └── CurrencyPreferences.kt   # DataStore rate & preference cache
│   ├── remote/CurrencyApiClient.kt  # Keyless Frankfurter + jsDelivr HTTP client
│   ├── repository/QuickPocketRepository.kt
│   └── settlement/SettlementCalculator.kt
├── engine/
│   ├── PriceParser.kt               # Multi-currency regex price extractor
│   ├── OnDeviceTranslatorEngine.kt  # On-demand ML Kit translation engine
│   ├── SmartScannerPipeline.kt      # CameraX -> OCR -> Parser -> Translate -> FX
│   └── VoiceSpeechHelper.kt         # Android SpeechRecognizer + TextToSpeech
├── ui/
│   ├── theme/                       # Obsidian & Electric Mint M3 theme + bundled fonts
│   ├── viewmodel/QuickPocketViewModel.kt
│   ├── components/                  # TopStatusPill, ThumbModeSwitcher, QrCodeCanvas, SettlementSheet
│   └── screens/                     # SplitMode, ConvertMode, TranslateMode, ScanMode
└── widget/
    ├── QuickPocketWidget.kt         # Interactive Jetpack Glance widget
    └── QuickPocketWidgetReceiver.kt
```

---

## Size Optimization Strategy (< 8 MB APK)

1. **Unbundled ML Kit OCR:** Uses `com.google.android.gms:play-services-mlkit-text-recognition` so models live in Google Play Services instead of the APK.
2. **On-Demand Translation Models:** Uses `com.google.mlkit:translate` which downloads compact language packs only when selected.
3. **Zero HTTP/JSON Bloat:** Uses Android's built-in `HttpURLConnection` and `org.json` for exchange-rate fetching.
4. **R8 Full Mode & Resource Shrinking:** `isMinifyEnabled = true` and `isShrinkResources = true` enabled for release builds in `app/build.gradle.kts`.

---

## Local Setup

1. Clone this repository and open it in **Android Studio (Ladybug+ / JDK 17)**.
2. Sync Gradle and run unit tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
3. Build a shrunk release APK:
   ```bash
   ./gradlew :app:assembleRelease
   ```

No API keys are required — exchange rates use free, keyless public endpoints and OCR/translation run on-device.

---

## Commit Conventions (for Auto-Changelog)

Use Conventional Commits so `.github/workflows/release.yml` automatically groups release notes:

- `feat: ...` → **Features**
- `fix: ...` → **Fixes**
- `perf: ...` / `refactor: ...` / `style: ...` / `docs: ...` / `chore: ...` → **Improvements**

---

## Publishing a Release (`v1.0.0`)

```bash
git init
git add .
git commit -m "feat: initial QuickPocket MVP with Split, Convert, Translate, Scan, and Glance widget"
git branch -M main
git remote add origin https://github.com/<your-username>/QuickPocket.git
git push -u origin main

# Tag and trigger automated GitHub Release + APK attachment
git tag -a v1.0.0 -m "Release v1.0.0"
git push origin v1.0.0
```

### Optional Release Signing Secrets
Add these repository secrets under **Settings → Secrets and variables → Actions** for signed release APKs:
- `RELEASE_KEYSTORE_BASE64` — base64-encoded `.jks` keystore
- `STORE_PASSWORD` — keystore password
- `KEY_PASSWORD` — key password
