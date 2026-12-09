# Voltavia Map-First Discovery — Senior Work Order

## Improved master prompt (English)

> Rework Voltavia's charging discovery around the driver's immediate task: see the real map, explore it with one hand, find nearby charging stations, and understand why a station is shown. Inspect the current KMP implementation before editing. Split work into five non-overlapping senior assignments. Give every assignment a role title, an English task prompt, owned files or read-only scope, evidence, concrete deliverables, acceptance criteria, dependencies, and claims it must not make. The product integrator must reconcile agent findings with the repository and review all diffs.
>
> Treat the geographic map as the primary surface. Remove tall nested-scroll overlays from the map canvas. Keep only a compact search/filter strip, a small set of common quick filters, a compact station peek, and 48dp utility actions. Move advanced filters, source explanations, and secondary settings into focused sheets or their existing destinations. Preserve map dragging and pinch zoom from the open canvas, synchronize map pins with the horizontal station cards and list, and provide an obvious recenter action with honest permission, loading, denied, stale, and unavailable states.
>
> When a fresh foreground location fix exists, order coordinate-backed stations by Haversine straight-line distance; place records without usable coordinates last. Label those distances as approximate/straight-line and never present them as driving distance, route time, or availability. If location is absent, do not reuse demo distances as if they were the driver's proximity: explain how to request location and retain a deterministic source order until a fix is available.
>
> Use current official first-party EV charging product documentation to compare workflows. Separate observed product facts, repository facts, and design hypotheses. Preserve KMP boundaries, current station sources, privacy disclosures, map attribution, navigation/back behavior, dynamic type, keyboard handling, and usable touch targets. No fabricated live availability, tariffs, queue, charger status, route detour, or telemetry. Deliver a buildable customer-facing slice and report what was source-reviewed, what was built, what was run on a device, and what remains unverified.

## Five senior assignments

1. **Senior EV Map UX Architect — read-only screen audit**
   - Trace map layers, control bounds, touch interception, selected pin/card behavior, and basemap failure state in `MapHomeScreen.kt` and the platform map wrappers.
   - Return exact file locations and explain confirmed source structure separately from runtime hypotheses.
2. **Senior Location Ranking Engineer — isolated commonMain implementation**
   - Own only `feature/stations/domain/StationProximity.kt`.
   - Validate WGS84 coordinates; calculate straight-line distance; order nearest first, unknown coordinates last, and preserve source order without a valid device fix.
3. **Senior Compose Map Gesture Specialist — read-only interaction audit**
   - Inspect MapLibre and Compose gesture ownership, overlay hit areas, camera refit behavior, and a manual acceptance matrix.
   - Do not label a runtime gesture defect as confirmed without device evidence.
4. **Senior EV Charging Product Researcher — first-party product research**
   - Compare map-first nearby discovery and station-card/filter flows using ChargePoint and PlugShare official support pages.
   - Return direct citations; separate documented behavior from recommendations.
5. **Senior Mobile Map Interaction Designer — compact-layout specification**
   - Specify top controls, quick filters, station peek, touch-safe map canvas, and compact/large-text acceptance targets for 360×800dp and 393×852dp.
   - No file edits; integrator implements after cross-checking the current code.

## Integrated implementation in this slice

- Replaced the tall, vertically scrollable discovery rail with a short search/filter row and horizontally scrolling quick filters.
- Replaced the large station-card area with compact horizontally swipable station previews. Selecting a card still selects/recenters its map marker; station detail remains directly accessible.
- Moved map attribution into a small action beside the station peek; kept advanced filters in the existing filter sheet.
- Integrated the isolated proximity helper into the shared discovery pipeline. With a valid device fix, results now sort by straight-line distance and the selected sort preference switches to nearest; without a fix, distance is unknown instead of inheriting static demo distances.
- The location control remains on the map; the station peek explicitly tells the driver to use it when location distance is not available.
- `:composeApp:assembleDebug --no-daemon --offline` succeeded. The APK was created at `kmp/composeApp/build/outputs/apk/debug/composeApp-debug.apk` (67,091,910 bytes).
- This is source-backed restructuring and compilation evidence only until the APK is exercised on a real device; native map panning, pin taps, and style loading require device validation. Automated tests were not run in this slice.

## First-party reference evidence

- ChargePoint says its driver map opens around current location and uses map pins with a site card, filter controls, and pin summaries: [finding charging stations in the ChargePoint Driver App](https://www.chargepoint.com/en-ca/drivers/support/faqs/how-do-i-find-charging-stations-chargepoint-app).
- PlugShare documents map-based nearby discovery and location centering: [Find a Station Location Near You](https://help.plugshare.com/hc/en-us/articles/6126505381907-Find-A-Station-Location-Near-You).
- PlugShare's filter guide documents narrowing stations by connector/network and other map filters: [Guide to PlugShare Map Filters](https://help.plugshare.com/hc/en-us/articles/6136655353491-Guide-To-PlugShare-Map-Filters).

These sources inform the interaction pattern. Voltavia's source catalog and location permissions determine what data it can actually show.
