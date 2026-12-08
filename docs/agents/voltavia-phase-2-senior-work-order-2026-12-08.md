# Voltavia Phase 2 — Senior Product Work Order

## Master prompt (English)

> Continue Voltavia as a senior, evidence-led Kotlin Multiplatform product team. Inspect the exact current `main` revision before acting. Break the remaining work into parallel, non-overlapping senior assignments; each assignment must have a role title, an English prompt, owned files or read-only scope, concrete deliverables, user-task acceptance criteria, dependencies, and prohibited unsupported claims. The product owner integrates work only after reviewing returned evidence and file diffs.
>
> Prioritize end-to-end driver outcomes over more project-management artifacts. For each opportunity, compare Voltavia's implemented behavior with first-party EV product documentation and current platform guidance. Cite direct sources; separate source-backed facts, repository observations, and design hypotheses. Preserve KMP boundaries, existing persisted data, Turkish customer-facing copy, navigation return behavior, and data-recovery safeguards.
>
> Implement complete interaction slices. Every visible control must update a real state, navigate to a useful destination, or be visibly disabled with an explanation. Every data view must distinguish known, unknown, stale, unavailable, loading, empty, and failed states. Check dynamic text, 48dp Compose targets, semantics, reduced motion, lazy scrolling, keyboard/Back behavior, compact layouts, and save/restore behavior.
>
> Never manufacture provider-backed charger availability, road detour, optimal charging stop, queue, charge duration, arrival state of charge, payment, booking, operator session, push notification history, or vehicle telemetry. For route-corridor candidates, use only the actual route polyline and stations with source coordinates. Name calculated cross-track distance and route progress as approximate geometry values; never label them road detour or energy recommendation. Let the driver choose, remove, and order stops manually. Clearly state whether the stop list is an unsaved draft or persisted itinerary.
>
> Before delivery, inspect all changed source and diffs, run the narrowest relevant verification available, and report code work, agent findings, queued tasks, build/runtime evidence, blocked checks, and remaining scope separately. A queued assignment is not completed agent work; source inspection is not runtime validation.

## Senior role assignments

1. **Senior EV Route Itinerary Architect — assigned to `/root/senior_route_itinerary`**
   - Verify route geometry, source-coordinate availability, candidate selection boundaries, and competitor workflows.
   - Deliver an implementation contract and forbidden-claim list. No file edits.
2. **Senior Home & Notification Workflow Designer — assigned to `/root/senior_home_notifications`**
   - Trace Home shortcuts, saved searches, manual record recovery, notification source/status and Back paths.
   - Recommend only interactions grounded in existing state; distinguish a status center from a remote notification inbox. No file edits.
3. **Senior KMP Accessibility & Regression Engineer — assigned to `/root/senior_kmp_qa`**
   - Review new Home flows for recovery honesty, one-shot action replay, touch target, semantic labels, 320dp and enlarged text.
   - Return source locations and a compact manual regression matrix. No file edits.
4. **Senior Geospatial Algorithms Engineer — assigned to `/root/senior_corridor_geometry`**
   - Own one pure commonMain helper file for nearest point-to-route-polyline distance and approximate progress using WGS84 station coordinates and actual route geometry.
   - Exclude coordinate-less stations, clamp segment projection, handle degenerate paths, return deterministic route order, document approximation limits. Do not edit UI, infer road detours, or run tests/build.
5. **Senior KMP Product Integrator / CTO — assigned to the lead**
   - Own RoutePlannerScreen and VoltaviaApp integration, selected-stop draft state, customer copy, return navigation, and evidence reconciliation.
   - Do not overwrite the geo helper without review; verify every CTA has a real outcome.

## Phase 2 driver-task plan

| Priority | Driver task | Evidence and target behavior | Acceptance |
|---|---|---|---|
| P0 | Recover a previously saved manual history | Home and History must distinguish unreadable protected data from a genuinely empty history | Home explains protection and opens existing recovery guidance; no write or “no records” false claim |
| P1 | Find candidate chargers along a real road route | Route geometry exists; catalog entries may have source coordinates, connector details may be unknown | Show a bounded list of geometry-near stations with approximate straight-line-to-route distance and approximate along-route position; user can add/remove in an explicitly unsaved draft; detail opens source/freshness; never claim detour or optimum |
| P1 | Reuse a saved station search | Persisted profiles are capped at 20; Home previews three | Existing first three apply the full profile and return to Home on Back; recovery is read-only and explained |
| P2 | See and act on local data status | Current notification center is an in-app status hub, not an event inbox | Keep status facts actionable and source-aware; do not create unread/read events absent a durable event source |

## Reference evidence

- ChargePoint documents a charging-aware route that suggests stations using vehicle range/current and target state of charge, with charging stops shown on the route: [official route-planning FAQ](https://www.chargepoint.com/drivers/support/faqs/how-do-i-plan-trip-using-route-planning-chargepoint-app).
- PlugShare documents driver-selected stops within range and along-route charging discovery: [official Trip Planner](https://www.plugshare.com/trip-planner.html).
- Android Compose accessibility guidance recommends 48dp touch targets: [Android Developers](https://developer.android.com/codelabs/jetpack-compose-accessibility).

These product capabilities depend on data and providers Voltavia does not currently possess. Use references to inform driver controls, not to imply parity in live availability or optimization.

## Iteration record

- Current base: `67f349e` on `main`; the implementation in this work order is still uncommitted.
- Three senior read-only agents returned findings. The geospatial helper is in progress; route UI integration is owned by the lead.
- Senior route review confirmed that sampled OSRM geometry and coordinate-backed EPDK station records support a conservative manual candidate list, but not road-detour or optimal-stop claims. The geo agent added a pure helper that orders candidates by approximate progress and precomputes segment projection factors.
- Previous phase added Home saved-search shortcuts and a one-shot manual-record entry intent. Senior QA found a recovery-state wording gap; Home now says the records are protected/unreadable and links to History guidance.
- Home now provides “Tümünü gör” when more than three saved searches exist; a one-shot request opens the existing saved-search manager and Back returns to Home.
- RoutePlanner now shows up to 12 coordinate-backed candidates within a selectable 5/15/30 km straight-line corridor. Each shows route-line proximity, approximate progress, station source/freshness and connector knowledge; drivers can add/remove candidates in an explicitly unsaved route draft and open station detail.
- Verification: `:composeApp:assembleDebug --no-daemon --offline` completed successfully after setting `ANDROID_HOME` and `ANDROID_SDK_ROOT` to the installed local SDK. It produced `kmp/composeApp/build/outputs/apk/debug/composeApp-debug.apk` (67,115,440 bytes). This is compile/package evidence only; no device runtime session was performed in this slice.
- Build emitted existing Android Gradle Plugin/KMP migration and SDK XML version warnings. They did not block this APK. No automated tests were added or run in this slice.
