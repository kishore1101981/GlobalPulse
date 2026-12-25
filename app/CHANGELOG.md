# Changelog - WorldPulse

## v3.7.0 (2026-12-25)
- **Landscape Mode Fit & Cutout Support**: Adapted Flights, Live Map, Convert, Translate, World Time, Settings, launch splash, and navigation rail cleanly to landscape orientation without clipping.
- **Global Country/State/Airport Search & Transit Flights**: Expanded airport coverage to 110+ global hubs across 60+ countries (including Jakarta, Manila, Cebu, Cairo, Mexico City, Cancun, and more) with country/state grouping and 1-stop transit itineraries.
- **Inbuilt Flight Search Window & New Aviation Hero**: Searching flights now opens an inbuilt results sheet inside WorldPulse showing price outlook, price status, nonstop & 1-stop top departing flights, CO2e comparison, and a dedicated aviation hero graphic.
- **Reordered Flights Tab & Offline Vector Map**: Placed Flight Search first, followed by Live Flight Details, Arrivals & Departures, International Departures, and Quick Bookings with zero duplicates, powered by a lag-free offline vector map unobstructed by telemetry boxes.
- **Live Map Fullscreen Zoom & Out-of-Map Layer Bar**: Moved the compact `Terrain | Satellite | Street` switcher outside the map canvas and added Full-Screen Zoom Mode with a pill-shaped Back button.
- **Refined Splash, Glass Notifications & Icon-Only Settings Back**: Enlarged the launch logo, title, and motto (synced with takeoff, no bottom loader or season subtitle), styled bottom toast popups with Liquid Glass, and converted Settings Back into an icon-only button.

## v3.6.0 (2026-12-25)
- **Smooth Spring Morph & Expand Transitions**: Replaced hard page and converter stage cuts with bouncy spring `SizeTransform` and `animateContentSize` transitions so cards and views morph and expand fluidly.
- **Curved Node-to-Node Branch Connectors**: Added subtle animated cubic Bézier connector lines that smoothly branch destination queries in **Flights**, **Live Map**, and **World Time** into contextual **Convert Currency** and **Translate Locally** action cards.
- **Tactile Haptic Feedback Cues**: Added responsive haptic cues across button presses, voice translation activation, live flight radar refreshes, and currency FX syncs.

## v3.5.0 (2026-12-25)
- **Revamped Flight Search, Prices & 14-Day Forecast**: Redesigned Flights search with a world map silhouette & curved flight arc, Round Trip/One Way switcher, stacked **FROM / TO** cards with vertical swap button, 2x2 Depart/Return/Passengers/Class bento grid, expandable **Prices & Trends** 14-day dotted forecast chart, cabin class comparison, airline guide options, and an **Active Live Activity** card.
- **Dedicated Live Map Tab (Open Map API)**: Added a new **Live Map** bottom tab connecting to public Open Map APIs with instant **Terrain** (OpenTopoMap), **Satellite** (Esri World Imagery), and **Street** (OpenStreetMap) switching, live aircraft overlays, great-circle tracks, and flight/airport search.
- **Right-Slide Popup Animations & Cleaner Settings**: Added smooth fade-in from right and fade-out to right motion across all popups, and removed the theme count & theme subtitle from Settings.

## v3.4.0 (2026-12-25)
- **Clean 4-Tab Bottom Dock & Top-Only Settings Access**: Removed the redundant **Settings** tab from the bottom navigation dock; **Settings** now stays hidden until tapped from the top-right Settings icon and hides the bottom dock while open.
- **Dedicated Settings Back Button**: Added a top **Back** button inside **Settings** (plus top-icon toggle support) that returns directly to the **Flights** home page and hides Settings.

## v3.3.0 (2026-12-25)
- **Google Flights Route Search & Cabin Fares**: Added Google Flights-inspired search in **Flights** with GPS-detected Source, searchable Source & Destination combo boxes, swap button, trip type/passenger/cabin selectors, departure/return date pickers, live route matches, and Economy / Premium Economy / Business / First Class fare estimates that open live Google Flights prices.
- **55 Currencies & Detailed Conversion Insights**: Expanded **Convert** to 55 global currencies with a searchable picker plus inverse rates, a card/bank FX markup estimator, quick reference table, multi-currency comparison, central bank info, subunits, and common banknotes.
- **10 Curated Themes & Bouncy Transitions**: Removed sound effects and legacy animated wallpapers, added bouncy spring tab transitions, and introduced 10 clean themes (including AMOLED Neon, Pastel Dove, Glass, Retro 80s, Monochrome, iOS-Inspired, Nature, 3D Depth, and OEM Stock Theme Hubs).
- **Home-Screen Widgets (Flights, Currency, Time)**: Added Flight, Currency Converter, and live World Time home-screen widgets (pinnable from **Settings** or your launcher's widget picker).
- **Year-Round Global Seasonal Title & AI Studio Shortcut**: Added global seasonal events and particle effects to the **WorldPulse** header and an **AI Studio Usage & Limits** shortcut in Settings.

## v3.2.0 (2026-12-25)
- **Seasonal Brand Ornament**: Added a year-round seasonal ornament directly on top of the "W" in **WorldPulse** (red & white Santa beanie hat during Christmas!).
- **Developer Details**: Added Kishore Kumar's developer card inside **Settings** with tappable email and GitHub repository links.
- **Opening Sound Controls**: Trimmed opening jet sound strictly to **2 seconds**, removed exit sound effects completely, and added an **Opening Sound Effect On/Off** toggle in **Settings**.
- **Smarter Voice Translate**: Clearing source language now resets old text cleanly, swapping **From ↔ To** preserves and moves your text properly, and speaking auto-translates & speaks the target language right after you stop talking.
- **International & Domestic Flight Tabs**: Added separate **International** and **Domestic** Arrivals & Departures tabs above **Quick Bookings**.
- **Direct App Launch & Lighter Release APK**: Hotel, Cab, and Food links open installed apps directly (or browser to save phone storage), trimmed audio & compressed hero images, and removed `x86_64` from release builds so release APKs target **10–15 MB**.

## v2.8.0 (2026-12-24)
- **True Coordinate-Projected Flight Map (Zero API Key)**: Replaced the fixed decorative flight curve on the Flights hero with a live great-circle map projected from the **exact departure, live aircraft, and arrival latitude/longitude**, complete with offline coastline vectors, lat/lon grid, rotated jet heading silhouette, pulsing live position beacon, and true **route progress % / remaining km**—with zero Google Maps billing, API keys, or third-party watermarks.
- **Accurate Live Alerts Progress**: Pinned Live Alerts now use the real distance-based flight progress percentage and remaining km to the actual destination airport.

## v2.7.1 (2026-12-24)
- **Full WorldPulse Branding Across App & Releases**: Replaced all remaining legacy `PayPannu` references across app code, notification channels, status-bar icon (new globe & pulse vector), deep-link host (`worldpulse.app`), exported PDF/Excel statements, share sheets, README, and GitHub Actions workflow (`WorldPulse CI & Release` / `WorldPulse-v*.apk`). Kept the existing GitHub Releases API URL and signing keystore seed intact so in-app updates keep installing smoothly.

## v2.7.0 (2026-12-24)
- **Real Origin → Destination Routes**: Enriched live flights and search results with true route pairs (e.g., `6E508 / IGO508` displays **`BLR → RDP · Bangalore → Durgapur`**) right on the curved globe hero, flight cards, search suggestions, and pinned Live Alerts.
- **Arrivals / Departures / Overflight Tagging**: Automatically tags every live flight relative to your detected airport (**`TO MAA`**, **`FROM MAA`**, or **`OVERFLIGHT`**), tightens the default scan radius to **95 NM** to cut down distant overflights, and adds an **All Nearby / [Airport] Only** toggle so you can focus strictly on flights serving your local airport.
- **Search by Route**: Flight search now matches origin and destination airport codes and city names in addition to IATA/ICAO callsigns, airlines, and aircraft.

## v2.6.0 (2026-12-24)
- **Standalone WorldPulse Branding & Video Removal**: Removed the background video, Settings reel showcase, and all Skyscanner / third-party labels or links from the app UI so WorldPulse presents purely as its own standalone radar.
- **In Air / Arrived / Scheduled Statuses + Cargo Tagging**: Upgraded the flight radar tabs to **All**, **In Air**, **Arrived**, and **Scheduled** with live status counts and clear **CARGO** badges on freighter flights (such as `UPS962`, which passenger terminal boards omit).
- **Upgraded Flight Search**: Added a dedicated **Search / Enter** button and keyboard Search action, live dropdown suggestions beneath the search bar, automatic **IATA ↔ ICAO** flight code matching (e.g. `AS1463` matches `ASA1463`, `6E214` matches `IGO214`), worldwide live flight lookup, and a clear **"not found or not available"** message when no match exists.

## v2.5.0 (2026-12-24)
- **Real-Time Live Flight Radar (Keyless ADS-B)**: Replaced the static hardcoded flight list with genuine live aircraft telemetry around your GPS coordinates via `api.adsb.lol` (with `api.adsb.one` fallback) — displaying real callsigns, airlines, aircraft types, altitudes, ground speeds, headings, distances, and live flight phases (**Climbing / On Ground / Approaching / Airborne**). Never shows mock flights as live when offline.
- **25+ Airport GPS Matching**: Automatically locks onto the nearest major Indian or global airport based on live coordinates (Chennai `MAA`, Bengaluru `BLR`, Hyderabad `HYD`, Mumbai `BOM`, Delhi `DEL`, Kochi, Coimbatore, Trichy, Madurai, Pune, Goa, Singapore, Dubai, London, and more).
- **Fixed Search Button**: Search bar now opens right beneath the radar hero, scrolls immediately into view, auto-focuses the keyboard, adds a Clear/Close button, and filters live traffic by callsign, airline, aircraft, registration, or phase.
- **Skyscanner Live Board Integration**: Added a one-tap **Skyscanner Live Board** card that opens the exact official arrivals/departures page for your detected airport in the browser for gate, terminal, and scheduled departure details.

## v2.4.1 (2026-12-24)
- **Bundled Edited Motion Reel**: Found your uploaded video, created `app/src/main/res/raw/`, and optimized it into a compact **747 KB** `worldpulse_bg.mp4` (cropped margins, 2.2× timelapse ~22.8s, 30 fps, muted, H.264 `+faststart`, smooth fade-in/out).
- **WorldPulse Motion Showcase**: Embedded the looping reel directly inside **Settings & Themes** and added a **▶ Motion Reel** toggle button on the **Your flight today** card on Flights, while keeping full-bleed theme wallpapers sharp behind the app.

## v2.4.0 (2026-12-24)
- **Full-Bleed Theme Wallpapers**: Added custom high-resolution portrait wallpapers behind the entire app for every theme pack — including **911 GT3 R Carbon**, **Monza Rosso**, **Midnight GT**, **Hero Skyline**, and **Anime Twilight Sky** — visible right through the translucent liquid glass cards.
- **Settings & Themes**: Moved **Theme & Wallpaper** to the top of Settings with a live wallpaper preview card, **Follow Phone / Light / Dark** selector, category chips, and a **Video Backdrop** status indicator.
- **Translucent Flights Hero**: Made the Flights arc hero and summary sheet deeply translucent on wallpaper themes so the selected supercar, hero, or anime background shines directly behind the flight route.
- **Looping Video Backdrop Support**: Added a zero-dependency looping `TextureView` video player that activates automatically as soon as `worldpulse_bg.mp4` is placed in `app/src/main/res/raw/`.

## v2.3.0 (2026-12-24)
- **World Time**: Automatically hides any country whose time zone ID or current UTC offset matches the detected local time zone from the **Other Countries** list.
- **Appearance & Theme Packs**: Added **Follow Phone / Light / Dark** appearance selector plus 14 original theme packs across **Glass**, **Heroes**, **Anime**, and **Hypercars** categories (inspired by iconic hero, anime, and hypercar palettes) accessible from the header settings button.
- **Living Fluid Glass (Flights)**: Upgraded every card and surface on the Flights screen with deeper translucency, flowing specular shimmer, and responsive spring-press touch feedback.
- **Live Alerts / Live Updates**: Added a **Pin Live** flight tracker backed by Android 16+ promoted ongoing `ProgressStyle` notifications (with ongoing progress notification fallback on older Android versions) and an **Unpin** action.

## v2.2.1 (2026-12-24)
- Replaced **all 16 themed launcher alias icons** (`mipmap-anydpi-v26/ic_launcher_theme_*.xml` and `mipmap-xhdpi/ic_launcher_theme_*.png`) plus default adaptive and legacy PNG icons (`mdpi`–`xxxhdpi`) with the new text-free **WorldPulse** globe & jet logo on seamless `#040A16` obsidian background.
- Synced the splash screen badge and **App Update** circle hero logo directly to the new WorldPulse app icon.

## v2.2.0 (2026-12-24)
- Full **Obsidian Globe** (dark) & **Aurora Frost** (iridescent light) visual redesign matching uploaded aviation video and reference imagery.
- Added dramatic **3.6-second jet launch splash screen** (`"The world is One Flight Away"`) with frosted loading card and tap-to-continue.
- Upgraded **Flights** home screen with a curved **Earth globe flight arc tracker**, overlapping smoked glass sheet, quick-action tiles, curved progress gauge, rainbow weather arc, and live yellow timezone bento tile.
- Upgraded **World Time** to auto-detect timezone from live **GPS/network location** and `ACTION_TIMEZONE_CHANGED` (with source switcher between GPS and Device clock).
- Replaced remaining legacy branding and circle logo inside **App Update** with the custom circular **WorldPulse** globe & pulse emblem.

## v2.1.0 (2026-12-23)
- Fixed location service radar to default to **Chennai International Airport (MAA)** with live GPS listener, Geocoder city resolution, and genuine Chennai domestic and international departures.
- Revamped top header bar into pure **iOS Liquid Glass** with clean, static app name "WorldPulse" (removed logo and animations as requested).
- Revamped bottom dock and all tabs into **iOS Liquid Glass** with fluid Material ripple effects on every tap.
- Completely removed split toggle from Currency Converter for an instant, distraction-free live FX experience.
- Applied iOS Liquid Glass cards and containers with specular refraction borders across all screens.

## v2.0.0 (2026-12-23)
- Rebranded app to **WorldPulse** with a modern 3D holographic globe & pulse radar logo.
- Added **World Time Converter** page displaying major 10+ country time zones based on local time zone.
- Kept **Flight Departures Radar** as the default home screen with robust GPS location detection.
- Streamlined navigation to 5 essential daily world tools: Flights, Time, Convert, Translate, and Scan.

## v1.0.12 (2026-12-23)
- Added new Flight Departures tab as the home/first screen showing live domestic and international departures based on phone location and GPS.
