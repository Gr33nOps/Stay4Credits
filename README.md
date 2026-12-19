# Stay4Credits

An Android app for checking whether a movie has mid-credits or post-credits scenes so you know whether to stay in your seat or head out when the credits roll.

Written in Java 17 using native Android XML views.

## Download

Grab the latest installable APK (and the project report PDF) from the [Releases](https://github.com/Gr33nOps/Stay4Credits/releases/latest) page.

## Screenshots

| Explore | Verdict Sheet | Credits Timer | Saved Offline | Ticket Log |
| :---: | :---: | :---: | :---: | :---: |
| ![Explore](docs/screenshots/explore.png) | ![Verdict Sheet](docs/screenshots/verdict_sheet.png) | ![Credits Timer](docs/screenshots/timer.png) | ![Saved Offline](docs/screenshots/saved.png) | ![Ticket Log](docs/screenshots/tickets.png) |

## What it does

- **Movie search & verdicts:** Searches TMDB v3 and checks official stinger keyword tags (`179431` `duringcreditsstinger` and `179430` `aftercreditsstinger`), backed by a bundled offline catalog and Wikipedia fallback when no TMDB key is configured.
- **Spoiler Guard:** Hides scene descriptions by default. Turning it off in the top bar loads scene notes lazily on demand.
- **Theater Dimmer:** Toggles a 30% dark overlay and drops window brightness so checking your phone in a dark theater does not bother people nearby.
- **Credits Timer:** Countdown timer with quick `2m`, `5m`, `8m`, and `10m` presets. Runs in `MainActivity` so the countdown keeps ticking in the bottom navigation bar while you switch tabs.
- **Offline Saved List:** Caches selected film verdicts in `SharedPreferences` for theater halls with weak signal.
- **Ticket Log:** Uses `MediaStore.ACTION_IMAGE_CAPTURE` with runtime `CAMERA` permission to photograph and store paper ticket stubs locally on the device.

## Tech stack

- Java 17 (`sourceCompatibility` / `targetCompatibility` = `JavaVersion.VERSION_17`)
- Gradle + Android Gradle Plugin `8.13.2`
- `minSdk 24`, `compileSdk 35`, `targetSdk 35` (Android 7.0 – Android 15)
- `androidx.appcompat:appcompat:1.7.0`
- `com.google.android.material:material:1.12.0`
- `androidx.fragment:fragment:1.8.5`
- `junit:junit:4.13.2`

## Building locally

1. Clone the repo:
   ```bash
   git clone https://github.com/Gr33nOps/Stay4Credits.git
   cd Stay4Credits
   ```
2. Copy `local.properties.example` to `local.properties` and set your Android SDK path (and optional `TMDB_API_KEY`):
   ```properties
   sdk.dir=C\:\\Users\\YOUR_USER\\AppData\\Local\\Android\\Sdk
   TMDB_API_KEY=your_tmdb_v3_key_or_v4_token
   ```
3. Run unit tests and build the debug APK:
   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```
   On Windows PowerShell:
   ```powershell
   .\gradlew.bat testDebugUnitTest assembleDebug
   ```
   The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Project layout

```text
app/src/main/
├── assets/verified_movies.json          # Bundled verified theatrical catalog
├── java/com/stay4credits/app/
│   ├── MainActivity.java                # Header toggles, TabLayout, shared timer
│   ├── model/
│   │   ├── MovieStinger.java            # Verdict & timing helpers
│   │   └── TicketEntry.java             # Ticket stub model
│   ├── data/
│   │   ├── MovieCreditsApiClient.java   # Parallel TMDB v3 + Wikipedia client & LRU caches
│   │   ├── PosterImageLoader.java       # Deduplicated w185 RGB_565 LruCache loader
│   │   ├── VerifiedCatalog.java         # Offline catalog reader
│   │   └── WatchlistStorage.java        # SharedPreferences JSON storage
│   └── ui/
│       ├── SearchFragment.java          # Explore feed, live search, verdict filter chips
│       ├── FilmDetailBottomSheet.java   # Mid/post-credits modal sheet
│       ├── TimerFragment.java           # Countdown timer & presets
│       ├── SavedFragment.java           # Offline saved movies
│       └── TicketsFragment.java         # Camera ticket stub logger
└── res/                                 # XML layouts, dark theme, vector icons
```

## Authors

- Zain Mahmood
- Abdullah
- M Hassan Tariq
- Farhan

## License

MIT — see [LICENSE](LICENSE).
