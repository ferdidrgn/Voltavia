# Voltavia Product Iteration Work Order — 8 December 2026

## Improved master prompt (English)

> Act as a coordinated senior product and engineering group improving Voltavia, a Kotlin Multiplatform EV charging companion. Do not equate a quick code change, a task board, or a polished screenshot with product completion. First inspect the current source, persistence, navigation, failure states, and the previous release evidence. Compare the actual driver workflows with at least two first-party EV products and current platform/design guidance. Cite URLs and distinguish observed product behavior, local implementation facts, and assumptions.
>
> Produce a prioritized comparison matrix and an implementation plan. For each proposed feature, state the driver problem, observed reference behavior, why it fits Voltavia, exact data source and freshness, offline/error behavior, architecture/state owner, screen entry and return path, accessibility, measurable acceptance checks, dependencies, and risks. Prefer features that can be completed against existing verified station, route, vehicle-profile, and user-entered data. Do not invent provider integrations, live charger availability, session control, pricing, payment, reservations, charge duration, queue length, route optimization, battery telemetry, or notification history.
>
> Implement complete, customer-facing vertical slices rather than isolated UI. Every control must lead to a real state change and destination; every flow needs loading, empty, error/recovery, success, and Back behavior where relevant. Persist user choices safely and preserve malformed stored data. Make the Home screen a useful summary with notification access, circular EV quick actions, saved station searches, manual charging records, and concise truthful metrics. A manual charge shortcut must open the existing local entry form directly and disclose that the record is user-entered. A saved-search shortcut must apply the saved query and every filter before opening discovery.
>
> Treat a road route plus energy estimate separately from a charging itinerary. Add user-selected charging candidates only when actual route geometry can be matched to station coordinates. Expose them as a list-first, editable set of candidate stops with source and freshness; do not label them optimal or imply live availability, detour, charge time, or arrival battery state without provider evidence.
>
> Visual direction: editorial, photo-led, asymmetric Voltavia compositions with a clear optical anchor; selective glass, tactile depth, electric route/cable/connector/battery motifs, disciplined Material 3 expressive color roles, lively but restrained energy motion, and strong typography. Keep dense map/data/form surfaces readable and grounded. Respect reduced motion, 48dp Compose targets, semantics, dynamic type, contrast, compact widths, lazy scrolling, map gestures, and screen-reader paths. All customer copy remains Turkish.
>
> Split work into named specialist roles with non-overlapping ownership. Each agent returns cited evidence, exact source locations, unresolved questions, deliverables, and acceptance criteria. The lead reviews overlaps, integrates only evidence-backed work, traces every action end to end, and reports what was researched, queued, implemented, built, and device-verified separately. Never claim an agent ran or a screen was validated unless the execution/evidence exists.

## 15 specialist roles and task prompts

The prompts below are ready to assign to a multi-agent coordinator. In this workstream, the role cards are persistent planning records; specialist model execution through Ruflo is separately subject to the connected-provider security gate.

1. **EV Product Benchmark Lead** — Compare Voltavia discovery, route, station detail, history, and vehicle tasks with at least three first-party EV products. Return a cited feature matrix, clear parity/gap distinctions, and feasible next steps; no code edits.
2. **Academic HCI Research Lead** — Find primary academic sources on mobile map/list choice, cognitive load, recognition, feedback, and progressive disclosure. State study limits, translate findings into measurable tasks, and do not present theory as usability proof.
3. **Material 3 and Accessibility Specialist** — Audit the app against official Compose/Material 3 guidance for color roles, semantics, touch targets, dynamic type, contrast, reduced motion, and focus. Return exact source locations and a severity-ranked remediation list.
4. **EV Visual Language Designer** — Turn the supplied references into a Voltavia art-direction system: photo hierarchy, asymmetric compositions, connector/cable/battery motifs, typography, color, depth, motion, and anti-patterns. Keep data surfaces legible and do not edit unrelated screens.
5. **Home Dashboard Product Designer** — Trace Home from launch through notification, quick actions, saved searches, vehicle, route, favorites, and manual history. Specify a useful first fold, responsive behavior, and direct action outcomes.
6. **Station Discovery and Map Engineer** — Audit search, filters, map/list modes, marker-card identity, selection, carousel gestures, full-screen mode, and source counts. Return reproducible defects and one measurable interaction plan.
7. **EV Route Workflow Architect** — Compare road routing with charge-aware itineraries. Verify route geometry and station coordinate availability before recommending corridor stops; define user-controlled stop editing and prohibited unsupported claims.
8. **Charging History and Data Trust Engineer** — Review manual records, persistence/recovery, summaries, and future provider boundaries. Ensure manual records never masquerade as operator sessions or receipts.
9. **Notification Product Analyst** — Separate local attention states from remote push events. Map every notification action to a valid destination and identify backend/platform dependencies for actual delivery.
10. **KMP State and Navigation Architect** — Trace state ownership, one-shot intents, tab return behavior, persistence, cancellation, and error recovery across Compose screens. Propose minimal shared-state changes with exact call sites.
11. **Design System Implementation Engineer** — Map palette, surface, shape, button, chip, card, focus, and theme-preview tokens to actual screens. Identify duplicated or bypassed tokens and provide a safe migration sequence.
12. **Motion and Performance Engineer** — Audit animations for meaningful state communication, reduced-motion compliance, off-screen suspension, recomposition cost, and map gesture conflicts. Specify deterministic checks.
13. **Web and Mobile Consistency Auditor** — Compare web preview and KMP behavior. Mark prototype-only surfaces honestly and ensure navigation/theme/actions are functional where presented.
14. **QA and Regression Lead** — Build a route matrix covering every destination, CTA, Back path, scroll owner, theme, offline/error state, and data-recovery guard. Return exact manual/device/build evidence; do not infer runtime success from source inspection.
15. **Program Integrator / CTO** — Own dependency order, file ownership, acceptance criteria, risk register, and evidence log. Reconcile parallel proposals, prevent conflicting writes, and publish an incremental delivery plan with explicit shipped, blocked, and deferred items.

## Evidence-backed comparison snapshot

| Driver job | Voltavia now | Reference behavior | Honest next action |
|---|---|---|---|
| Plan a road trip | Road route and energy estimate; no charging stops | ChargePoint suggests stations using vehicle range/current and target SoC; PlugShare allows user-selected stops and filters | Build a user-selected corridor candidate list only after route geometry ↔ station-coordinate matching is verified |
| Return to a useful search | Filter profiles are locally persisted and can be applied from Stations | Saved/recent tasks reduce repeated filter entry | Surface up to three saved searches on Home and apply the full profile before navigating |
| Record a charge | Manual entries are persisted locally; operator session feed is absent | EV apps commonly separate provider session history from user-owned records | Add a direct Home shortcut to the existing clearly labeled manual entry form |
| Check accessibility | Compose/Material 3 components and semantics exist in current surfaces | Android recommends 48dp targets and Material semantic color roles | Keep every new chip/action reachable at large text and compact widths; use semantic state, not color alone |

Sources: [ChargePoint route planning](https://www.chargepoint.com/drivers/support/faqs/how-do-i-plan-trip-using-route-planning-chargepoint-app), [PlugShare trip planner](https://www.plugshare.com/trip-planner.html), [Android Compose accessibility](https://developer.android.com/codelabs/jetpack-compose-accessibility), [Material 3 in Compose](https://developer.android.com/develop/ui/compose/designsystems/material3).

## Current implementation slice and acceptance

- Home saved-search chips: show up to three saved profiles, label them by user-given name, apply all query/operator/connector/radius/region/sort/filter values, and navigate to Stations. If storage recovery is required, explain why shortcuts are unavailable.
- One-tap manual charge record: Home action opens History and then opens the existing form exactly once. Consume the intent after handling; do not reopen after recomposition or returning to History. Respect recovery/read-only mode and keep the entry labeled manual/local.
- Regression: Home/Stations/History builds compile; profile application keeps the intended state; manual save/delete persistence remains unchanged; no fake provider data; compact and enlarged text do not clip the horizontal actions; Back returns to Home after the Home-originated history action.
- Route candidate workflow remains a separately scoped feature until route geometry/catalog joins have been verified in source and a customer-readable non-live data contract is agreed.

## Work status

- Read-only research teams completed source review of route and product flows. Findings: the road-route/energy estimate lacks charging-stop editing; Home lacks direct saved-search and manual-record shortcuts; all three can use existing local state for the latter two.
- Official EV references support charge-aware, user-editable stops, but local route-stop implementation still needs a coordinate and geometry feasibility review.
- Fifteen role-scoped English task cards were stored and assigned in Ruflo. These are queued assignments, not completed agent research. A direct Ruflo execution attempt was rejected by automatic approval review because it could transmit private Voltavia source context to Anthropic; no workaround was attempted.
- REA could not inspect a target in this session: the active provider selection reported unsupported target kind and no configured executable-analysis backend. No REA finding is claimed for this iteration.
- Local build verification is pending: Gradle's wrapper cache is permission-locked, and an isolated wrapper home cannot reach `services.gradle.org`; directly invoking the cached Gradle distribution also failed to load `native-platform.dll`. Source-level diff checks are not a substitute for a successful build or device interaction pass.
