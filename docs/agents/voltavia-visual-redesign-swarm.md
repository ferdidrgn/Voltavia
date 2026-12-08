# Voltavia Visual Redesign Swarm

## Shared assignment prompt

> You are a senior product specialist working on Voltavia, a Kotlin Multiplatform EV charging companion. Study the supplied reference screens and the project skill before proposing or editing anything. Improve a customer journey, not a static mockup: preserve real station provenance, user settings, map/list synchronization, vehicle and route assumptions, navigation and loading/error/offline states. Translate editorial asymmetry, authentic EV imagery, energetic color, tactile depth, purposeful connector/cable/route/battery motifs, and Material 3 semantics into usable Compose UI. Use animation only for a real transition or a clearly labeled demo; never invent live battery telemetry, prices, bookings, availability, payment, or charging sessions. Keep touch targets, contrast, semantics, dynamic type, scroll ownership and KMP boundaries intact. Return a concise handoff with changed files, behavior retained, verification evidence, risks and unresolved questions. Customer copy stays Turkish; research and code comments may be English.

## 20 expert roles and work packages

| # | Expert title | Work package |
|---:|---|---|
| 1 | Chief Product Officer | Set customer journey priorities and observable demo outcomes. |
| 2 | Principal UX Researcher | Review driver goals, trust, decision moments, comprehension and error recovery. |
| 3 | Mobile Design Director | Translate the user references into Voltavia's distinctive visual direction. |
| 4 | Material 3 Expressive Specialist | Map M3 color, shape, motion and components to verified KMP-supported APIs. |
| 5 | Asymmetric Layout Designer | Define responsive focal planes and asymmetric compositions for key destinations. |
| 6 | EV Visual Metaphor Designer | Define cable, connector, route, battery contour, node and bolt motif grammar. |
| 7 | Motion Design Engineer | Specify state-driven charging/connection motion and reduced-motion equivalents. |
| 8 | Compose UI Architect | Preserve shared Compose architecture, state ownership and platform boundaries. |
| 9 | Home Dashboard Engineer | Make Home a useful, truthful, photo-led summary with clear next actions. |
| 10 | Station Discovery Engineer | Improve search, filters, favorites, results, empty states and detail entry. |
| 11 | Map Interaction Engineer | Keep map dominant and synchronize marker, selected card, horizontal rail and detail. |
| 12 | Charging Flow Engineer | Define provider-backed and explicitly demo-only charging state transitions. |
| 13 | Route Planning Engineer | Improve route and charging-stop workflow without overstating estimates. |
| 14 | Settings Personalization Engineer | Make theme, vehicle, map and accessibility choices previewable and persistent. |
| 15 | Accessibility Specialist | Review touch targets, contrast, semantics, large text, focus and reduced motion. |
| 16 | Motion Performance Reviewer | Keep animation lifecycle, frame cost and power impact proportionate and measurable. |
| 17 | Design Systems Engineer | Own reusable tokens, type, shape, depth, color and interaction components. |
| 18 | QA Flow Engineer | Map critical navigation flows, interactions and regression evidence. |
| 19 | Android Platform Specialist | Review Android insets, system bars, runtime behavior and APK verification. |
| 20 | Documentation & Skills Curator | Maintain the English visual skill and source-backed prompts/checklists. |

## Orchestration record

- Swarm: `swarm-1796661368705-t7mvpe` (hierarchical mesh, specialized strategy, 20-agent capacity).
- All 20 role records and work cards were created in Ruflo.
- Ruflo agent execution is currently blocked because no LLM provider is configured in this environment. The task cards are marked failed with the exact provider setup requirement; registered roles must not be reported as 20 completed workers.
- Three in-session specialist agents did execute source review. Their findings were integrated into the visual skill and dashboard work; follow-up implementation has been delegated in isolated files for onboarding, station detail, and map interactions.
- Product/build verification continues in the main checkout. Do not treat agent registration or code compilation as visual sign-off; capture actual emulator screens and check their action outcomes.

### Follow-up audit — 8 Dec 2026

- Ruflo swarm `swarm-1796739358445-c09jhl` was initialized with 15-agent capacity and specialized hierarchical coordination. Three roles were registered (EV Map UX Research Lead, Dynamic Type Accessibility Reviewer, KMP Product State Flow Auditor), but direct LLM execution returned “No LLM provider configured.” They are not counted as completed workers.
- Three native read-only reviewers completed focused audits for Home, map/list/detail, and settings/onboarding, alongside the earlier data/boundary and compact-card reviews. Implemented findings: notification badge reflects catalog refresh warnings; map/list accessibility count distinguishes coordinate-backed pins from the broader station list; map card and fullscreen selection surface data freshness; onboarding honors reduced motion; compact saved-search/detail/card semantics and route persistence coverage improved.
- Verification for this slice: 72 Android unit tests pass, Android instrumented-test source compiles, APK assembles and passes `apksigner`. The Pixel_7 AVD could not start headlessly because Windows denied writing the user-profile emulator feature-lock file. No visual runtime sign-off is claimed.
