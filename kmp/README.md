# Voltavia KMP

The maintained Voltavia EV charging mobile client. It uses Compose Multiplatform and Material 3; the legacy Flutter application and its platform shells were removed.

## Targets

- Android application
- iOS ARM64 and Apple Silicon simulator framework
- Browser preview using Kotlin/Wasm and shared Compose UI (beta)
- Shared UI and product state in `composeApp/src/commonMain`

## First UI slice

- A calm, light Material 3 home dashboard opens first with vehicle/battery summary, clear map and route actions, saved-station count, and an explicitly labeled sample station
- Separate map-first discovery screen with city/operator/station search, quick filters, vehicle range summary, and a selected-station preview
- Searchable list and details for the checked-in public EPDK station snapshot, connector/power filters where source fields exist, favorites, and transparent route planning
- First-run appearance: light EnergyGlass palette with mint surfaces, deep green primary actions, and high-contrast button text. Harbor, Glass, Rose, Violet, Amber, Rose Glass, and Violet Glass remain selectable. Existing saved palette and dark-mode choices are preserved.
- Independent light/dark mode, custom HEX accent color, and persisted theme/favorite/vehicle settings with KMP DataStore Preferences
- Searchable starter EV catalogue with variant selection; the selected vehicle appears on Home and Profile and is used by the route estimate
- Vehicle consumption/reserve estimates and transparent energy calculation for a user-entered distance
- Material 3 components and theme system
- A `StationCatalogRepository` boundary with a checked-in EPDK snapshot adapter and an explicit demo adapter; shared `discoverStations` use case owns query/filter/sort behavior for list and map flows

Android map browsing uses geographic MapLibre/OpenFreeMap tiles and the checked-in EPDK snapshot's public station coordinates. The packaged snapshot contains 2,029 `HALKA_ACIK` stations parsed from a 2,933-feature GeoJSON, with socket types/power joined from the source CSV. The preserved source inputs live in `../data/stations/source/`. They are static data: retrieval/update time is unknown, and live availability, tariffs, distance-to-user, and charging start are not provided. Unknown source values remain unknown. The app does not claim this snapshot is current. iOS and Wasm use the schematic map fallback.

The route-energy result is an estimate based on user input. It does not provide road geometry, live vehicle data, or a charging-stop guarantee. Station facts carry source, update time, and confidence fields, but no licensed production feed is connected yet.

## Build

Open this directory as a Gradle project in Android Studio with Kotlin Multiplatform support. Android debug build: `./gradlew :composeApp:assembleDebug` (Windows: `gradlew.bat :composeApp:assembleDebug`). iOS builds require macOS and Xcode. Current prototype toolchain: Compose Multiplatform 1.11.1, Kotlin 2.4.20, AGP 9.1.1, Gradle 9.3.1, compileSdk 37, and Material 3 1.11.0-alpha07. Material 3 is alpha and the AGP 9/KMP application plugin arrangement emits migration warnings; treat this as a demo build and align stable releases before production.

Run the browser preview from this directory with `./gradlew :composeApp:wasmJsBrowserDevelopmentRun` (Windows: `gradlew.bat :composeApp:wasmJsBrowserDevelopmentRun`). The browser stores settings in local storage. Compose Multiplatform's web target is currently beta, so use it for preview/testing rather than treating it as a release build without platform validation.

## Architecture notes

- `core/model` — station, connector, field-provenance and vehicle profile models
- `core/domain/vehicle` and `core/domain/route` — UI-independent range and energy estimate use cases
- `core/domain/stations` — replaceable station catalogue contract and snapshot metadata
- `core/data` — EPDK snapshot and demo catalogue adapters; platform settings stores
- `feature/stations/domain` — shared discovery filter/sort/favorite behavior
- `feature/*` — shared Compose presentation for map-first discovery, station details, route and vehicle profile
- `androidMain` / `iosMain` — platform entry points and settings persistence

Android currently renders an interactive OpenFreeMap Liberty basemap through MapLibre Compose with the static public EPDK snapshot. The current MapLibre Compose guide documents no Kotlin/Wasm target, so Wasm and iOS retain the schematic fallback. OpenFreeMap has no SLA and must be evaluated before production; map and catalogue provenance are shown in the UI. The EPDK snapshot is not a live API integration; see [`../docs/analysis/voltavia-benchmark-and-product-analysis.md`](../docs/analysis/voltavia-benchmark-and-product-analysis.md).

