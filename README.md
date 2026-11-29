# Voltavia

Voltavia is a Kotlin Multiplatform EV charging discovery product for Türkiye. The maintained mobile client is in `kmp/`, built with Compose Multiplatform and Material 3. It opens on a driver dashboard; station discovery is a separate map/list flow.

## Product truth

- Android uses a packaged EPDK-derived public-station snapshot. Its source retrieval date is unknown; it does not provide live availability, current tariffs, user distance, charging start, or payment.
- iOS and Wasm currently use a schematic map fallback. The interactive MapLibre/OpenFreeMap map is Android-only.
- Route energy results are estimates from user-entered distance and vehicle settings. They are not road routes, ETAs, or guaranteed charging-stop plans.
- Charging, booking, and payment remain unavailable until an operator capability and authorized integration are verified.

## Repository layout

```text
Voltavia/
├── kmp/                         Compose Multiplatform application and Gradle build
├── data/stations/source/        Preserved source EPDK GeoJSON and socket CSV
├── backend/                     Cloudflare Workers API skeleton
├── admin-panel/                 Static HTML/JavaScript administration concept
├── company-panel/               Static HTML/JavaScript operator concept
├── firebase/                    Security rules
├── docs/analysis/               Research, architecture, and product decisions
└── docs/progress/               Delivery checklist and decision gates
```

The legacy Flutter application and its platform shells have been removed. The backend, static panels, research history, and source station datasets are separate assets and remain in the repository.

## Build the Android demo

Install JDK 17+, Android SDK platform 37, and set `ANDROID_HOME` (or create `kmp/local.properties` with `sdk.dir`). Then run:

```powershell
cd kmp
.\gradlew.bat :composeApp:assembleDebug
```

The APK is written to `kmp/composeApp/build/outputs/apk/debug/composeApp-debug.apk`.

For a local Kotlin/Wasm preview:

```powershell
cd kmp
.\gradlew.bat :composeApp:wasmJsBrowserDevelopmentRun
```

Open `kmp/` as the Gradle project in Android Studio. iOS builds require macOS and Xcode. See [KMP setup and architecture](kmp/README.md), [product research](docs/analysis/voltavia-benchmark-and-product-analysis.md), and the [progress checklist](docs/progress/08-kmp-product-research-and-demo.md).

## Reference material

The screenshots in `_app_gorseller/` are visual inspiration only. They do not establish that the illustrated vehicle telemetry, live charging, availability, pricing, or payment capabilities exist in Voltavia.
