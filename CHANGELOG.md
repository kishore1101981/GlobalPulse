# Changelog

All notable changes to **PayPannu** are documented in this file.

## v1.0.10 (2026-12-23)
- Added a prominent **"Check for updates"** button inside the Settings & Guide dialog (accessible via the top status pill) so you can manually trigger an immediate GitHub Releases check and install newer versions instantly.

## v1.0.9 (2026-12-23)
- Arranged the app logo and **PayPannu** app name **side-by-side** in the top header with a clean horizontal layout and auto-fitting text scaling.

## v1.0.8 (2026-12-23)
- Kept both **`P`** letters crisp, upright, and steady across **all 4 logo models** while animating **only the central `₹` INR logo** (pulsing aura, shimmer sweep, and dynamic halo).
- Single-tapping the logo now **randomly cycles among all 4 logo models** (Classic 3D Pill, Neon Rings, Crystal Prism Shield, and Kinetic Halo) with a smooth glass crossfade alongside theme switching.
- Updated all **16** theme adaptive launcher icons and fallback raster icons to match the steady upright `P — ₹ — P` layout.

## v1.0.7 (2026-12-23)
- Upgraded to the **Model 4 Kinetic 3D Glass Pill** logo: both `P` letters rotate continuously inside counter-rotating orbital halo rings flanking a pulsing, shimmering `₹` core inside the app, paired with matching Model 4 adaptive launcher icons across all **16** galaxy themes.
- Redesigned the top brand header into **Line 1 (animated logo)** and **Line 2 (full `PayPannu` wordmark)** with dynamic `TextMeasurer` auto-fitting so the app title never truncates (`PayPa...`) regardless of screen size or system font scaling.
- Standardized the Android home-screen app name to **`PayPannu`** only across all 16 galaxy themes (removing theme name suffixes).
- Renamed GitHub Release APK downloads to **`PayPannu-v1.0.7.apk`**.

## v1.0.6 (2026-12-23)
- Fixed GitHub Release **"App not installed"** errors permanently by ensuring every CI build uses a consistent signing certificate even without repository secrets.
- Added OS-managed **JobScheduler** (`UpdateCheckJobService`) every 15 minutes when online so automatic update notifications appear reliably even when the app is closed.
- Tapping an update notification now automatically downloads (or reuses cached APK) and opens Android's **system install popup** directly.

## v1.0.5 (2026-12-23)
- Fixed GitHub Releases missing release notes (`body_path` instead of `body_file` in CI workflow) so "What's new" and notification previews populate cleanly.
- Fixed update parser showing literal `"null"` when a GitHub Release has an empty body.
- Sped up background automatic update checks from every 12 hours to every 30 minutes without resetting active alarms on app launch, and added an automatic re-check whenever you return to PayPannu (with a 2-minute cooldown).
- Retries posting the update notification immediately once notification permission is granted on Android 13+.

## v1.0.4 (2026-12-23)
- Upgraded all **16** themed adaptive launcher icons (and the default app icon) to a **3D liquid-glass frosted pill** style with refractive rim highlights, soft galaxy glow, and high-contrast `P ₹ P` text tailored to every theme.
- Expanded the **3D glass logo** and **PayPannu** wordmark to fill the full width of the screen cleanly across phones and tablets.
- Placed the active **galaxy theme name** as a subtle **translucent label** at the bottom-right side of the logo and app name.
- Removed the legacy unused 280 KB logo JPEG to keep the release APK compact and lightweight.

## v1.0.3 (2026-12-23)
- Expanded galaxy themes to **16** including Milky Way and major neighboring Local Group galaxies (Andromeda, Triangulum, Large & Small Magellanic Clouds, Canis Major, Sagittarius, Ursa Minor, Draco, Sculptor, Carina, Fornax, Barnard's Galaxy, Sombrero, Dynamic Galaxy, and secret Supernova Gold).
- Removed bottom popup notifications when tapping the app logo; single taps switch galaxies silently and 3rd-tap Tanglish Easter eggs now display inline in the header.
- Added **Thai (`TH`)** language support to the on-device translator menu and voice controls.
- Added shareable **Join Group links** with **Copy link** and **Share link** buttons plus deep-link auto-fill in Join Group.
- Upgraded **Settings & Guide** with live app version, manual update checker, all 16 galaxy swatches, month-end auto report instructions, feature overview, and privacy summary.
- Restricted packaged third-party locale resources to English, Tamil, Hindi, and Thai to reduce APK & installed size with zero UI impact.

## v1.0.2 (2026-12-23)
- Added full-screen **System Upgrade** update screen with animated concentric rings orbiting the PayPannu logo.
- Added live 3-step update progress tracker (`Ready` → `Download` → `Install`), version/size/date chips, and scrollable "What's new" release notes.
- Added in-app GitHub Release APK downloader with redirect handling, byte progress, FileProvider handoff, and Android unknown-sources permission flow.
- Tapping a status-bar update notification now opens directly into the in-app Update Ready screen.
- Added "Not now" and "Download in browser" fallback controls on the update screen.
- Hardened GitHub Actions CI against Maven Central 429 rate-limits using Google's mirror and automatic retry backoff.

## v1.0.1 (2026-12-23)
- Added subtle live app version badge (`v1.0.1`) at the top right of the brand header while keeping the logo and app name centered.
- Fixed GitHub "App not installed" updates by re-signing CI release APKs with the repository's consistent keystore and verifying v2/v3 signatures and zip alignment.
- Updated GitHub Actions workflow to auto-publish a GitHub Release on pushes to `main` using `versionName`.

## v1.0.0 (2026-12-22)
- Reduced release APK size from 114 MB to ~11.1 MB (unbundled Play Services OCR, `arm64-v8a` release filter, compressed native libs).
- Added background status-bar app update notifications (checks on launch, every 12 hours, and after reboot).
- Removed separate theme button; single-tapping the app logo now cycles themes while every 3rd tap triggers a pure-Tanglish Easter egg.
- Full-width theme-adaptive **P ₹ P** header, 7 Galaxy Glass themes with animated ambient backdrops, and 40+ pure-Tanglish Easter eggs.
- Offline-first expense groups, smart splits, currency converter, on-device translator, camera/photo scanner, PDF/Excel export, and month-end 11:59 PM report scheduler.
