# Research and product workstream — 8 December 2026

## Status

This is the first implementation slice in the requested five-hour work block. It is not an overall completion claim; the remaining audit and implementation work is listed below.

### Delivered in this slice

- Updated the repository design skill at `docs/skills/voltavia-visual-language/SKILL.md` with research-derived interaction criteria: recognition over recall, accurate feedback, synchronized map/list results, progressive disclosure, deliberate figure/ground hierarchy, state-driven motion, inclusive targets/reflow, human-centered validation, and cross-surface persistence.
- Added the English role prompts and evidence workflow for five research teams plus ten product/REA teams at `docs/agents/voltavia-research-and-product-workstream-2026-12-08.md`.
- Fixed the KMP web preview's misleading sidebar: every item now targets a real section (vehicle overview, catalog, profile settings), uses the actual current location for semantics, and honors reduced-motion preferences when scrolling.
- Made web-preview theme selection persist across reloads. Theme and profile storage now tolerate malformed browser storage; writes fail gracefully with a visible status message instead of interrupting the interaction.
- Created and assigned 15 persistent Ruflo task records. Ruflo `agent_execute` was tried once and could not invoke an LLM because this environment has no configured Anthropic/OpenRouter/Ollama provider. These tasks remain assigned records, not completed agent outputs. Three native collaborator agents did return independent work: academic HCI research, customer EV app benchmark, and web/mobile static surface audit.
- Reduced the Home photo hero's base height from 370dp to 325dp (with text-scale-aware growth), removed its duplicate route button because route is already a quick action, and added a named quick-actions heading plus an EV-energy path motif. The dashboard remains a `LazyColumn`; quick actions remain a horizontal `LazyRow`.
- Unified Home's notification-attention dot and the status center's attention state in `core/model/NotificationAttention.kt`. The indicator is deliberately described as attention, not an unread push count.
- Preserved the last successfully saved route while a station route is drafted or edited. A newly selected station no longer clears the persisted route before a replacement is saved. The route screen also differentiates an exact map coordinate from a text address that still requires matching.
- Fixed a pre-existing missing brace in `admin-panel/assets/app.js` that made the admin panel script fail JavaScript parsing. Theme/surface styling for admin and company panels remains aligned with Voltavia's evergreen/lime product palette.
- Android debug APK rebuilt successfully with `ANDROID_HOME` set and the existing offline dependency cache. The APK is a debug build, not a signed store release. Latest build result is verified after the Home and route changes; device installation/runtime verification remains unavailable because no ADB device was connected.
- Replaced common-source `String.format` calls with `core/util/DecimalFormatting.kt` so Turkish decimal values render consistently on both Android and Wasm. Replaced Android-only `LocalConfiguration` reads with KMP window/constraint measurements in station screens.
- Resolved the common-source Wasm compiler failures. `:composeApp:compileKotlinWasmJs --offline` now succeeds; remaining output is Compose text-field deprecation warnings.
- Final debug APK after onboarding, Home, route-integrity, formatting and adaptive-width changes: 67,281,469 bytes; SHA-256 `46E14FB594D0241B1FE499B36A640DFB0A464078500D740665C18E8C22D97FBE`.
- REA statically decoded that final APK: package `com.ferdidrgn.voltavia.kmp`, version `0.1.0`/code `1`, min SDK 24, target SDK 36, 11,036 classes and 290 resources. Evidence `ev_0cc1e1cb04d92503dd7ccff9e55762043c0c45665742306958d59312f9de0e16`; the APK was not executed and signature verification was not performed.

## Source-backed findings

### Human-centered design and interaction

- A 180-participant mobile location-search study found list search fastest among the tested modes and map-only search slowest; this supports a strong searchable station list beside the spatial map, but the older prototype/population limits direct transfer. [Goh et al. (2015), DOI 10.1002/asi.23566](https://doi.org/10.1002/asi.23566)
- A mobile map usability study (107 participants) reported difficulty finding information, panning/zooming and interpreting symbols, with outcomes dependent on context. [Meier et al. (2021), DOI 10.1080/15230406.2021.1933595](https://doi.org/10.1080/15230406.2021.1933595)
- ISO 9241-210 frames human-centered design as an iterative lifecycle activity, not a one-off visual review. [ISO 9241-210:2019](https://www.iso.org/standard/77520.html)
- Compose guidance recommends semantic Material 3 roles, and Android accessibility recommendations include 48dp touch targets. [Material 3 in Compose](https://developer.android.com/develop/ui/compose/designsystems/material3), [Compose accessibility codelab](https://developer.android.com/codelabs/jetpack-compose-accessibility)
- WCAG 2.2 sets contrast and target-size requirements for web content. [W3C WCAG 2.2](https://www.w3.org/TR/WCAG22/)
- Compose animation guidance notes that draw-phase animation and deferred reads can reduce work; animation should express state and remain performant. [Android Compose animation guide](https://developer.android.com/develop/ui/compose/animation/quick-guide)

### EV app workflow benchmark

- ChargePoint documents map quick/advanced filters (including network, connector, speed, price and amenities), a station preview, full detail, routing and account activity. [ChargePoint filters](https://www.chargepoint.com/drivers/support/faqs/how-do-i-use-filters-chargepoint-app), [finding charging stations](https://www.chargepoint.com/en-ca/drivers/support/faqs/how-do-i-find-charging-stations-chargepoint-app)
- PlugShare documents trip planning with connector/network/amenity filters, selectable stops, and charge/wait estimates; community check-ins represent user-submitted state, not a provider guarantee. [Trip Planner](https://www.plugshare.com/trip-planner.html), [advanced planner features](https://help.plugshare.com/hc/en-us/articles/8148004860563-Advanced-Features-For-Trip-Planner-On-The-Web), [station check-ins](https://help.plugshare.com/hc/en-us/articles/6182756117267-How-To-Check-In-At-A-Station-Location)
- Tesla documents route planning and real-time availability for its integrated Supercharger network, plus charge-monitor notifications. Those capabilities cannot be generalized to third-party Voltavia catalog records. [Tesla Supercharger](https://www.tesla.com/supercharger), [Tesla Supercharging support](https://www.tesla.com/en_qa/support/charging/supercharging)

### Voltavia state and REA evidence

- Current source already implements a Home-first dashboard, notification and map shortcuts, circular quick actions, a map/list selection carousel, filters, full-screen map, and station source/update labels. The implementation plan therefore prioritizes mismatches and clutter rather than claiming these core features are absent.
- Static audit found map discovery controls can compete with the map canvas. Continue reviewing the bounded control panel and provide progressive disclosure while preserving search, filters, station selection, pan and zoom.
- Static audit found web-preview navigation previously presented Stations and Trip Plan controls without corresponding screens, and theme changes were transient. The current patch changes navigation to the three actual in-page vehicle sections and persists the selected theme/profile.
- A follow-up source audit found the onboarding's three steps still reuse one photo as a full-screen background and have little page-specific illustration beyond labels/progress. Create page-specific visual storytelling without suggesting live station or vehicle data; the splash can retain its hero photo.
- A follow-up workflow audit identified and fixed premature deletion of the saved route during station-target planning. It also identified the false certainty of coordinate-less station geocoding; the UI now asks users to verify the address match.
- Notification state is a status center for catalog/nearby/favorite/route conditions, not a push inbox. Continue to label it accurately; only add read/unread history if real app events and persistence are implemented.
- REA opened the shipped debug APK and inspected its artifact graph: 798/798 ZIP entries, 0 integrity contradictions, digest `11f3bee51a39ecb558fc3882099da034c3597820d49ca87d7ad10b459653193d`. Evidence: `ev_083aff4c6653886591162b9dd9926e98d181a3913ac6767db44f4a40408b2eaf`; inventory link `ev_0423b46ddd1fd0a197e53c3b4b0b037682e1bfd2259da8fd6f53fccf0b7d7fbf`.
- REA statically decoded the APK manifest through JADX 0.7.1: package `com.ferdidrgn.voltavia.kmp`, version `0.1.0` / code `1`, min SDK 24, target SDK 36, declarations include coarse/fine location, internet and network state. REA explicitly did not execute the app or verify its APK signature. Evidence: `ev_99a1cb71d369a4e1cb797088c029d3f12fd0a823a52c082156ca1d21c8efc1ff`.
- No reference competitor binary was available for REA reverse-engineering in this workspace; competitor patterns above come from their official product/help sources, not from REA. Source scans are not runtime observation.

## Next implementation slices

- [ ] Tighten map's control density with an explicit compact/expanded interaction that does not lose state or steal map pan/zoom.
- [ ] Replace repeated full-screen onboarding background composition with page-specific, accessible visual narratives while retaining the splash's photographic entry point.
- [ ] Review all page-level user actions and error/empty/offline transitions; make cross-screen returns preserve the right source context.
- [ ] Check notification attention state derives from the same shared conditions everywhere; distinguish attention from unread push notifications.
- [ ] Bring admin/operator panel semantic colors into the Voltavia visual system while preserving their role-specific information architecture.
- [ ] Build web preview and Android APK; inspect updated output through an available authorized local renderer/device; note any runtime constraints.
- [ ] Use a new APK digest and incremental progress notes for subsequent slices; continue open items across later turns in the five-hour block.
- [ ] Resolve ADB service startup and capture an isolated emulator screenshot for actual visual review; the AVD inventory exists, but local `adb.exe` could not start its server (`could not read ok from ADB Server`). No emulator screenshot/runtime claim is made.
