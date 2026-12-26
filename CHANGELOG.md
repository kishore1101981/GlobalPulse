# Changelog

All notable changes to **WorldPulse** are documented in this file.

## v3.10.3 (2026-12-26)
- **Pinned Glowing Settings Back Header**: Moved the Settings header bar (including the continuously glowing back button, title, and Expand All / Collapse toggle) outside the scrollable list so your back button stays permanently visible while scrolling through Settings.

## v3.10.2 (2026-12-26)
- **Selected-Tab-Only Animated Glow**: Updated both the portrait bottom dock and landscape navigation rail so only the currently selected tab displays the animated pulsing radial halo, glowing border, and breathing label glow, keeping inactive tabs clean.

## v3.10.1 (2026-12-26)
- **Dark High-Contrast Auto-Update & What's New Screens**: Locked both the Auto-Update installer screen and the What's New dialog to a pure matte obsidian Nothing OS-inspired dark background with crisp white fonts and brightened wave accents, fixing unreadable light-theme screens (such as Nature & Seasonal) across every theme.
- **Animated Pulsing Glow on All Tabs**: Added continuous breathing radial glow halos, glowing borders, and pulsing label shadows to every tab across both the portrait bottom dock and landscape navigation rail, matching the animated Settings back button.

## v3.10.0 (2026-12-26)
- **Global Where To Countries & Major Cities**: Expanded the destination directory to 190+ major cities and hubs across 100+ countries, with dynamic country chips covering every country in the picker.
- **Preserved Expanded Sections Across Navigation**: Switching from Flight Search (or any Flights section) to Translation or another tab and pressing Back now restores your previously expanded sections.
- **Header Version Alignment & Theme-Matched Greetings**: Placed the version pill neatly beneath the Settings gear icon and harmonized the seasonal greeting text color with the active theme palette.
- **Nothing OS Auto-Update Screen**: Fixed unreadable white update styling with a crisp matte obsidian dot-matrix backdrop, Nothing red status dot, and high-contrast cards, wave ring, and buttons.
- **Subtle Glowing Tab Labels**: Added a soft luminous glow effect to all tab labels across the bottom navigation dock and landscape rail.
- **Compact Single-Screen 20-Theme Selector**: Replaced horizontal theme scrolling with a compact 2-column grid displaying key details (swatches, tag, mode, font) and added 10 mobile OS-inspired themes (**Apple iOS**, **Samsung One UI**, **Vivo Funtouch OS**, **OPPO ColorOS**, **Xiaomi HyperOS**, **Huawei HarmonyOS**, **Nothing OS**, **OnePlus OxygenOS**, **Google Pixel**, and **Sony Xperia**).

## v3.9.0 (2026-12-26)
- **Continuous Settings Back Glow**: The circular back button in Settings now radiates a continuous pulsing glow halo and illuminated border across light and dark themes.
- **Brand Header Ticker & Event Wishes**: Moved the app motto beside **WorldPulse** as a compact scrolling bullet ticker and placed the current seasonal/holiday event name with wishes directly beneath the app title.
- **Faster Opening Animation**: Trimmed the launch flight takeoff splash animation from ~2.6s to ~1.05s for a snappier start.
- **Auto-Open Flight Radar on Selection**: Selecting any flight from search results, arrivals/departures, international departures, or the live list now automatically expands Live Flight Radar, collapses the other sections, and scrolls directly to it.
- **Domestic vs. International Route Fix**: Fixed `isInternational()` so same-country routes longer than 1,650 km (such as `MAA → DEL`) stay properly classified as domestic instead of appearing in the International tab.

## v3.8.0 (2026-12-26)
- **Default Collapsed Single-Open Accordions**: Main Flights and Settings sections now load collapsed by default, and opening any section automatically collapses the other sections in that tab (including Domestic Arrivals/Departures).
- **Flight Search Alignment**: Fixed alignment of the **Hide Trends / Prices & Trends** toggle button and the **Choose To** action beside the forecast heading.
- **Cabin Label Auto-Resize**: Placed Economy, Premium Economy, Business, and First Class labels inside auto-resizing pill borders with separated launch icons so text never overlaps.
- **Live Radar Map Overhaul**: Upgraded to a realistic radar-style dark/light chart with animated flowing dotted flight paths, exact marker positioning (`GAU` added), graphical zoom ruler vs route distance, and non-overlapping fullscreen zoom controls.
- **Maps Directions, Currency Trillions & Widget Polish**: Made Airport Details and Food Guide locations clickable to open Google Maps, raised currency calculator limit to 15 integer digits (trillions) with auto-resizing display, enlarged dark translucent home screen widgets without white borders, and refined tab transition animations.

## v3.7.4 (2026-12-25)
- Dedicated cabin fare card labels (Economy, Premium Economy, Business, First Class) on their own full-width line to guarantee complete visibility without icon collision.
- Positioned live price check launch icon on the estimate price row with dedicated spacing.

## v3.7.3 (2026-12-25)
- Retain flight search selections when opening Currency or Translation.
- Apply the selected theme and preserve it across restarts.
- Add a scrollable recent-flight history to the home-screen widget.
- Remove widget confirmation toasts and the theme shortcut from the widget section.
- Improve fare label wrapping and separate update highlights.
- Use the WorldPulse repository for update checks.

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
- **55 Currencies & Detailed Conversion Insights**: Expanded **Convert** to 55 global currencies with a searchable picker plus inverse rates, a card/bank FX markup estimator (0% to +3.5%), quick reference table, multi-currency comparison, central bank info, subunits, and common banknotes.
- **10 Curated Themes & Bouncy Transitions**: Removed sound effects and legacy animated wallpapers, added bouncy spring tab transitions, and introduced 10 clean themes (**Minimal Vibrant**, **Dark / AMOLED Neon**, **Pastel Square-Circle**, **Neomorphic / Glass**, **Retro Neon 80s**, **Minimalist Monochrome**, **Editorial / iOS-Inspired**, **Nature & Seasonal**, **Interactive / 3D Depth**, and **OEM Stock Theme Hubs**).
- **Home-Screen Widgets (Flights, Currency, Time)**: Added Flight, Currency Converter, and live World Time widgets to the phone's widget picker and 1-tap pin shortcuts inside **Settings**.
- **Year-Round Global Seasonal Title & AI Studio Usage Shortcut**: Added global holiday & seasonal animations (Christmas snow, Chinese New Year, Holi, Diwali, Sakura, Songkran, and more) in the **WorldPulse** title plus an **AI Studio Usage & Limits** link in Settings.

## v3.2.0 (2026-12-25)
- **Theme-Adaptive Wavy Update Screen & Auto-Prompt**: Added the full-screen wavy sinusoidal circular progress ring with theme-specific ambient particles, and wired automatic prompting whenever a newer version is available (right after the launch splash).
- **Seasonal Brand Ornament**: Added a year-round seasonal ornament on top of the "W" in **WorldPulse** (red & white Santa beanie hat during Christmas).
- **Developer Details**: Added Kishore Kumar's developer card inside **Settings** with tappable email and GitHub repository links.
- **Opening Sound Controls**: Trimmed opening jet sound to **2 seconds**, removed exit sound effects completely, and added an **Opening Sound Effect On/Off** toggle in **Settings**.
- **Smarter Voice Translate**: Changing source language clears old text cleanly, swapping **From ↔ To** preserves your text, and speaking auto-translates and speaks the target language right after you stop talking.
- **International & Domestic Flight Tabs**: Added separate **International** and **Domestic** Arrivals & Departures tabs above **Quick Bookings**.
- **Direct App Launch & Lighter Release APK**: Booking links open installed apps directly (or browser to save phone storage), compressed assets, and removed `x86_64` from release builds so release APKs target **10–15 MB**.

## v2.9.5 (2026-12-25)
- Added **Press & Hold to Speak** pill button + longer listening windows and interactive **Fullscreen Speak & Translate** mode with two-way language switching.
- Added **Airport Details & Food/Amenities Directory** inside Flights with terminal guides, Wi-Fi status, food courts, lounges, and ground transit.
- Fixed **World Time search** across 55+ countries (including Germany & multi-zone Indonesia), grouped cities by shared time zone, and added a search **Clear** button.
- Added the grouped **Unit & Number System Converter Hub** in Convert (`Length`, `Area`, `Volume`, `Weight`, `Temperature`, `Speed`, `Pressure`, `Power`, `Binary/Octal/Decimal/Hex`) alongside Live Currency.
- Expanded themes to **21 styles** (7 signature travel themes + 14 readable frosted **Liquid Glass** themes) with `All / Glass / Classic` filters.

## v2.9.4 (2026-12-24)
- Fixed in-app and background update checks to pull live GitHub Releases from `kishore1101981/PayPannu` (with fallback to `WorldPulse`), resolving the false "is up to date" message.
- Added an **Automatic Updates** toggle in **Settings** (`Auto-checks every 15 min & pre-downloads new APKs`) plus last-checked status so updates are pre-downloaded and ready for 1-tap install.

## v2.9.3 (2026-12-24)
- Removed Cars and Anime themes and introduced a switchable **7-Theme Travel Design System** persisted via DataStore Preferences with animated transitions and `LocalTravelThemeTokens` (`Gemini Tonal`, `Red-Eye Cockpit`, `Departure Board`, `Aero Minimalist`, `First-Class Lounge`, `Passport & Postcard`, and `Material You Native`).
- Added bundled Google Fonts (`Roboto Flex`, `IBM Plex Mono`, `Plus Jakarta Sans`, `Playfair Display`, `Poppins`, `Space Grotesk`, `JetBrains Mono`, `Inter`), tabular numerals (`tnum`) across clocks, flights, and FX calculators, subtle module accents, and 4 day/night time-zone gradients.
- Added an interactive **Theme Picker & Live Preview** inside **Settings** showing miniature Flight, Time Zone, and Currency cards as you switch themes in real time.

## v2.9.2 (2026-12-24)
- Replaced the rotating circle rings on the **App Update** screen with an interactive **around-the-world flight animation** featuring a 3D rotating Earth, continents, international airport hubs (`SFO → JFK → LHR → DXB → BLR → SIN → HND`), great-circle contrails, and a banking jet aircraft (plus automatic `res/raw/world_flight_update` video playback support).
- Added a **View App Update Screen & Notes** button in **Settings** so you can view the App Update page and release notes anytime.

## v2.9.1 (2026-12-24)
- Switched live flight radar default map to **Terrain** with layer switching (`Terrain`, `Street`, `Hybrid`), green-to-white origin-to-destination tracks, IATA airport badges, heading-rotated jet silhouette, and metric/imperial scale bar.
- Added mandatory **Departure Times** (Gate Departure & Takeoff), **Arrival Times** (Landing & Gate Arrival), and **Aircraft Details & Flight Data** cards plus expanded **250 NM** international radar coverage and **Intl** tab filter.
- Replaced the Scan tab with a permanent **Settings** tab and top-bar Settings button holding all **Glass**, **Cars**, and **Anime** themes, random theme picker, app update checker, live FX/currency options, and features guide.
- Added pull-down refresh across Flights, World Time, and Currency Converter screens and ensured Settings FX & Currency labels dynamically adapt to every theme in both light and dark modes.

## v2.8.0 (2026-12-24)
- Integrated native Google Maps Compose (`GoogleMap`, `Polyline`, `Marker`) with great-circle curved flight paths, departure and arrival coordinates, dynamic map style toggles (Hybrid, Terrain, Normal), and heading-rotated 3D aircraft markers in the live flight radar hero.
- Expanded live radar scan radius to 240 NM to capture international flight traffic.
- Enhanced flight search with intelligent global lookup and curated offline fallback for flights like UPS962, SQ529, AS1463, ensuring searched flights always return rich telemetry, statuses (In Air, Arrived, Scheduled, On Ground), and route details or clear "not available" feedback.
- Completed full PayPannu-to-WorldPulse rebrand across all app code, notification channels, status-bar icons, exported PDF/Excel statements, README, and GitHub release workflows.

## v1.0.10 (2026-12-23)
- Added a prominent **"Check for updates"** button inside the Settings & Guide dialog (accessible via the top status pill) so you can manually trigger an immediate GitHub Releases check and install newer versions instantly.

## v1.0.9 (2026-12-23)
- Arranged the app logo and **WorldPulse** app name **side-by-side** in the top header with a clean horizontal layout and auto-fitting text scaling.

## v1.0.8 (2026-12-23)
- Kept both **`P`** letters crisp, upright, and steady across **all 4 logo models** while animating **only the central `₹` INR logo** (pulsing aura, shimmer sweep, and dynamic halo).
- Single-tapping the logo now **randomly cycles among all 4 logo models** (Classic 3D Pill, Neon Rings, Crystal Prism Shield, and Kinetic Halo) with a smooth glass crossfade alongside theme switching.
- Updated all **16** theme adaptive launcher icons and fallback raster icons to match the steady upright layout.

## v1.0.7 (2026-12-23)
- Upgraded to the **Model 4 Kinetic 3D Glass Pill** logo with continuous rotation and dynamic halo core inside the app, paired with matching Model 4 adaptive launcher icons across all **16** galaxy themes.
- Redesigned the top brand header into **Line 1 (animated logo)** and **Line 2 (full `WorldPulse` wordmark)** with dynamic `TextMeasurer` auto-fitting so the app title never truncates regardless of screen size or system font scaling.
- Standardized the Android home-screen app name to **`WorldPulse`** only across all 16 galaxy themes.
- Renamed GitHub Release APK downloads to **`WorldPulse-v1.0.7.apk`**.

## v1.0.6 (2026-12-23)
- Fixed GitHub Release **"App not installed"** errors permanently by ensuring every CI build uses a consistent signing certificate even without repository secrets.
- Added OS-managed **JobScheduler** (`UpdateCheckJobService`) every 15 minutes when online so automatic update notifications appear reliably even when the app is closed.
- Tapping an update notification now automatically downloads (or reuses cached APK) and opens Android's **system install popup** directly.

## v1.0.5 (2026-12-23)
- Fixed GitHub Releases missing release notes (`body_path` instead of `body_file` in CI workflow) so "What's new" and notification previews populate cleanly.
- Fixed update parser showing literal `"null"` when a GitHub Release has an empty body.
- Sped up background automatic update checks from every 12 hours to every 30 minutes without resetting active alarms on app launch, and added an automatic re-check whenever you return to WorldPulse (with a 2-minute cooldown).
- Retries posting the update notification immediately once notification permission is granted on Android 13+.

## v1.0.4 (2026-12-23)
- Upgraded all **16** themed adaptive launcher icons (and the default app icon) to a **3D liquid-glass frosted pill** style with refractive rim highlights and galaxy glow.
- Expanded the **3D glass logo** and **WorldPulse** wordmark to fill the full width of the screen cleanly across phones and tablets.
- Placed the active **galaxy theme name** as a subtle **translucent label** at the bottom-right side of the logo and app name.

## v1.0.3 (2026-12-23)
- Expanded galaxy themes to **16** including Milky Way and major neighboring Local Group galaxies.
- Added **Thai (`TH`)** language support to the on-device translator menu and voice controls.
- Upgraded **Settings & Guide** with live app version, manual update checker, all 16 galaxy swatches, month-end auto report instructions, and privacy summary.

## v1.0.2 (2026-12-23)
- Added full-screen **System Upgrade** update screen with animated concentric rings orbiting the WorldPulse logo.
- Added live 3-step update progress tracker, version/size/date chips, and scrollable "What's new" release notes.
- Added in-app GitHub Release APK downloader with redirect handling, byte progress, FileProvider handoff, and Android unknown-sources permission flow.

## v1.0.1 (2026-12-23)
- Added subtle live app version badge (`v1.0.1`) at the top right of the brand header while keeping the logo and app name centered.
- Fixed GitHub "App not installed" updates by re-signing CI release APKs with the repository's consistent keystore and verifying v2/v3 signatures and zip alignment.

## v1.0.0 (2026-12-22)
- Reduced release APK size from 114 MB to ~11.1 MB.
- Added background status-bar app update notifications.
- Offline-first expense groups, smart splits, currency converter, on-device translator, camera/photo scanner, PDF/Excel export, and month-end report scheduler.
