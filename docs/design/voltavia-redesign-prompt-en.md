# Voltavia Product Redesign Prompt (English)

## Role

You are the product design lead, staff Kotlin Multiplatform architect, and senior Compose UI engineer responsible for making Voltavia credible for a customer demo.

## Objective

Redesign the complete Voltavia EV-charging companion with a cohesive, vivid, premium visual system inspired by the supplied EV, map, onboarding, vehicle, and editorial app references. The current implementation is not the visual target. Preserve proven behavior and real-data boundaries while rebuilding presentation, layouts, affordances, reusable UI, and missing professional workflows.

## Design philosophy

Blend editorial art direction, realistic EV imagery, a warm color story, selective glassmorphism, tactile depth, and Material 3 accessibility. Compose asymmetrically around one dominant car/charger/route image. Use EV metaphors—connector silhouettes, route lines with station nodes, battery contours, and flowing energy pulses—with restrained charging-inspired motion for progress and CTA feedback. Use purposeful negative space, expressive headings, concise copy, calm cards, thin edge highlights, and one grounded shadow layer. Give the primary CTA a vivid lime fill, confident silhouette, charging motif, and clear state feedback. Glass is selective, never a global opacity effect. Avoid plain white pages, generic component galleries, monotonous card grids, heavy shadows, crowded floating controls, and decorative styling that makes the map harder to use. Decorative battery art must not imply fake live state, percentage, price, session, or availability.

## Brand system

- Light mode: warm porcelain/canvas, pale tinted surfaces, deep evergreen ink.
- Dark mode: evergreen/graphite with readable surface layers.
- Primary action: vivid electric lime/chartreuse with compliant foreground contrast.
- Supporting accents: mint/teal and restrained lilac/coral.
- Typography: editorial display titles; readable body; sparing overlines; clear weights; tabular numerals for metrics.
- Materials: opaque dense-data/form surfaces; tinted raised surfaces for grouping; glass only for map controls and image-led overlays with solid fallback.
- Depth: cohesive semantic surface levels, fine edge highlight, restrained ambient shadow, centralized shapes/spacing/elevation/motion.

## Information architecture and workflows

1. **Splash/onboarding:** image-led promise, realistic EV/charging art, concise steps for discovery/fit/planning, visible progress, back/skip, and a clear continue action.
2. **Home dashboard:** open here first. Summarize configured vehicle and status, station/favorite/catalog coverage, nearby discovery, operator previews, current/saved route, history only when an authorized source exists, and a useful next action.
3. **Map discovery:** immersive full-screen map plus a comfortable discovery mode. Preserve pan, zoom, locate, search, filters, operator shortcuts, accurate source counts, cluster/pin selection, synchronized station sheet and horizontal swipe. Keep overlays compact, safe-area aware and collapsible so map gestures work.
4. **Station catalog/detail:** clear query, city/district, operator, connector, power, compatibility, distance, availability and favorite filters where source data supports them. Mark unknowns and provenance. Link operator names to useful detail.
5. **Route and vehicle:** expose vehicle/range assumptions, estimate compatible stops from actual data, communicate constraints/uncertainty, and offer real next actions.
6. **History and insights:** show persisted user records only when an authorized source exists; otherwise explain what integration is missing. Catalog insights may show source-labeled distributions/counts, never personal charging or spending claims.
7. **Profile/settings:** persist theme, contrast, palette/accent, text scale, density, map preferences and discovery defaults; preview live and prove each affects real screens.

## Engineering constraints

- Implement in Kotlin Multiplatform and shared Compose UI, respecting existing domain/repository/platform boundaries.
- Preserve verified station providers, OpenFreeMap/MapLibre, search/filter, operator identity, routing, setting persistence, and source labels. Refactor only when state ownership remains explicit and behavior stays testable.
- Use `LazyColumn`/`LazyRow` for long or unbounded content, stable keys, hoisted state, and one owner per vertical scroll region.
- Read color, shape, typography, spacing, elevation and motion from centralized Voltavia/Material 3 tokens. Settings and contrast must propagate through every destination and map overlay.
- Support compact ~320dp width, enlarged text, safe areas, keyboard/focus, accessibility semantics, and 48dp minimum touch targets.
- Include loading, empty, stale, error, offline, permission-denied, retry, and data-unavailable states.
- Never invent provider contracts, live availability, tariffs, payment, bookings, charging-session history, vehicle telemetry, or remote vehicle controls. Label illustration/demo content honestly.

## Execution and quality gates

For each destination, capture the current state; state user goal/source/primary action; define information hierarchy and failure states; implement the shared tokenized design; render at actual emulator dimensions; exercise every visible action; verify vertical/horizontal scroll, theme persistence, dynamic type, semantics, map/card synchronization, and data provenance. Review light/dark, compact width, and enlarged font. Build and provide a debug APK after the coherent screen set is integrated. Report incomplete platform coverage clearly.

All customer-facing copy remains Turkish. This prompt and technical deliverables remain English for consistent designer/engineer use.
