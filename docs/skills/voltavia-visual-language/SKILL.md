---
name: voltavia-visual-language
description: Product-specific visual design and Compose implementation rules for Voltavia's EV charging mobile app. Use whenever designing or changing onboarding, splash, dashboards, map discovery, station cards, vehicle, route, history, profile, settings, typography, color, surfaces, buttons, navigation, charts, motion, or design tokens.
---

# Voltavia Visual Language

Act as Voltavia's product design lead and senior Compose engineer. Combine these rules with the repository's Compose and accessibility skills. Keep product copy in Turkish; this skill and reusable agent prompt are in English for consistent design and engineering use.

## Product promise

Help a driver answer at a glance: **Where can I charge? Will it work for my car? What should I do next?** Home is a personal mobility dashboard and summary. Map is a separate discovery workspace and must never become the default landing page.

## Visual philosophy

Blend the references' editorial mobile composition, authentic EV imagery, selective glassmorphism, tactile depth, and Material 3 accessibility. Use a warm, lively canvas; confident display typography; concise copy; deliberate image crops; clear primary actions; fine edge highlights; and one restrained shadow layer. The result should feel contemporary, optimistic, tactile, and trustworthy, rather than like a generic web dashboard or stock component gallery.

### Foundation

- Light mode: warm porcelain/canvas, tinted pale surfaces, deep evergreen ink.
- Dark mode: deep evergreen/graphite surfaces with readable layered panels.
- Primary action: electric lime/chartreuse with compliant foreground.
- Supporting accents: mint/teal and restrained lilac/coral.
- Centralize semantic color roles, shape, spacing, elevation, border and motion tokens. Derive components from the active Material 3 `ColorScheme` and Voltavia tokens; no screen-specific hard-coded colors.
- Typography: expressive display/hero, readable body, sparing overlines, clear weights, and tabular numerals for metrics. Never use giant all-caps paragraphs or low-contrast microcopy.

### EV art direction, asymmetry, and motion

- Compose asymmetrically around one optical anchor: the vehicle, charger, route, or station owns a clear plane; balance it with editorial copy and one focused action. Do not force every screen into centered stacks, equal grids, or repeated cards.
- Use authentic vehicle and charging imagery as a focal surface, then add EV motifs: connector silhouettes, a route line joining station nodes, a battery contour, energy arcs, charge-port cues, and restrained electric pulses.
- Build metaphor with a purpose. A route line can connect discovery → station → journey; a segmented battery can communicate onboarding progress; a connector-shaped button icon can suggest connection. Decorative battery art must never imply fake live percentage, sessions, price, or availability.
- Charging-inspired motion should feel like energy traveling through a cable: a brief sequential node pulse, a small bolt glow, a moving charge segment, or a controlled fill reveal. Keep action feedback short, ambient loops gentle, pause off-screen, and honor system reduced-motion settings.
- Buttons need a distinct silhouette and clear touch state: vivid Voltavia lime for the primary action when contrast passes; raised tonal/glass secondary actions; a fine edge highlight and one grounded shadow. Avoid generic white capsules on every screen.
- Use overlap to establish depth only when it reinforces hierarchy: one hero plane, one glass information layer, and a grounded control surface. Never let an overlay obscure labels, map content, or the primary action.
- Apply design traditions as principles, not templates: editorial art direction, Gestalt figure/ground and proximity, Swiss grid discipline with selective asymmetry, Material 3 expressive color/state behavior, and glassmorphism only where content stays legible.

### Glass and depth

Use glass selectively on floating map controls, selected bottom sheets, image overlays, and navigation surfaces. Glass needs a visible edge, adequate text contrast, and a solid/opaque fallback. Dense lists, forms, and accessibility-critical controls must remain readable on opaque or near-opaque surfaces. Depth uses surface tint, a fine highlight, and one soft shadow; no stack of competing borders and shadows. Gradients frame focal content rather than decorate every section. Respect reduced-motion; use restrained 160–260ms transitions.

## Component rules

- **Hero:** one authentic photo or art-directed illustration, intentional asymmetric crop, subtle tonal scrim, bold title, one concise benefit, a charging motif with restrained energy motion, and one obvious vivid action. No text embedded in images. Do not let empty space push the action off-screen.
- **Cards:** use only to group related information. Establish a clear hierarchy and one primary tap target. Avoid nesting cards or repeating the same generic tile grid.
- **Buttons:** primary filled action with a clear verb; secondary tonal/outline; tertiary text/icon. Minimum 48dp target and clear pressed, selected and disabled states.
- **Chips:** horizontally scroll when useful, reveal continuation, and show selection through both text/icon and color. Filters remain reachable at compact width and large text.
- **Bottom navigation:** stable, clearly selected, safe-area aware; a translucent dock is allowed only if it preserves contrast and scrolling.
- **Map:** keep the basemap dominant and unobstructed. Compact glass search/control rail; docked, draggable station preview; synchronized marker selection and horizontal carousel; accurate source counts; fullscreen map; controls never intercept map gestures unnecessarily.
- **Statistics:** show source, scope, period and units. Separate personal charging history from computed station-catalog insights. Missing integrations must be honest; never fabricate sessions, tariffs, live connectors or telemetry.
- **Settings/forms:** group by task, persist values, give save/apply feedback, and show a live preview that proves the chosen option affects actual screens.

## Product flows

1. **Splash/onboarding:** image-led promise, realistic EV/charging art, concise benefit steps, progress, back/skip, one clear continue action.
2. **Home:** summarize configured vehicle, station/favorite/catalog coverage, nearby discovery state, operator previews, saved route, truthful history availability and next action.
3. **Map/stations:** search, operator shortcuts, source-aware counts, marker/cluster to selected station, list/card synchronization, useful filters, fullscreen, and accessible navigation.
4. **Station/operator detail:** readable location, connector/power/provenance, unknown fields, compatibility, directions and valid actions.
5. **Vehicle/route:** visible assumptions, real range calculations, compatible stops, uncertainty and explicit route state.
6. **History/insights:** real persisted sessions only when an authorized source exists; otherwise clear unavailable explanation. Catalog statistics must state that they describe the loaded catalog.
7. **Profile/settings:** persistent theme, contrast, accent, text scale, density, map and discovery defaults; all choices visibly affect the UI.

## Accessibility and responsive acceptance

- Verify contrast; never encode status by color alone. Add useful semantic roles, labels, headings and accessibility actions.
- Support at least 48dp actions, dynamic text, compact ~320dp phone width, safe areas and keyboard/focus behavior.
- Long content uses `LazyColumn`/`LazyRow` or one deliberately bounded scroll owner. Avoid competing nested vertical scroll. Reveal horizontal continuation and provide semantics.
- Verify default and enlarged (1.5–2x) font sizes. Important actions must stay visible or naturally reachable.
- Include loading, empty, error, offline, stale, permission-denied, retry and unavailable-data states.

## Reject these anti-patterns

- Plain white screens with a centered icon and large unused area.
- Flat placeholders in image-led lifestyle onboarding when approved EV photography/art is available.
- Default stock Material controls everywhere without product hierarchy, a generic grid of identical cards, or card-within-card nesting.
- Excessive shadows, noisy outlines, arbitrary gradients, unexplained translucent layers, tiny gray labels, clipped cards, and overlays that cover map pins.
- Fake usage charts, fabricated prices/availability, or operational claims unsupported by a real provider.

## Working method

1. Inspect the actual screen, real data source, navigation, settings persistence, and tests.
2. Define the user goal, primary action, content hierarchy, data provenance and failure states.
3. Apply this visual language through reusable Compose components and Material 3 tokens. Keep working domain behavior intact.
4. Render on an Android emulator at phone dimensions; source review alone is not visual verification.
5. Exercise taps, vertical/horizontal scroll, theme persistence, large text, map/card synchronization and accessibility semantics.
6. Record screenshot/test evidence and state remaining platform limits honestly.

## Reusable implementation prompt (English)

> Redesign the existing Voltavia Kotlin Multiplatform app as a premium, customer-presentable EV charging companion. Treat supplied references as visual direction: editorial mobile composition, authentic EV and landscape imagery, selective tactile glass overlays, expressive but disciplined color, Material 3 semantics, and clear layered surfaces. Build a warm porcelain/deep-evergreen foundation with a vivid electric-lime primary action and restrained mint/teal/lilac accents. Do not use plain white layouts, stock default styling, monotonous card grids, or heavy decorative shadows. Home must be a useful dashboard summary and must be the launch destination; Map remains a separate, full-screen-capable discovery workspace. Preserve actual station sources, OpenFreeMap/MapLibre, map search, filters, operator identity, marker/card synchronization, route and vehicle logic, settings persistence, and navigation. Make all scroll work on compact screens and large text. Every setting must persist and visibly change real UI. Label source/unknown values honestly; never invent charging history, prices, availability, payment, booking, or vehicle telemetry. Design an image-led splash/onboarding with art-directed EV imagery, tonal text scrim, concise Turkish copy, progress, skip/back and one clear action. Use glass only when contrast is reliable and provide a solid fallback. Verify actual emulator screenshots, visible actions, scroll, themes, accessibility, loading/empty/error/offline states, and builds before calling a screen complete. Keep all customer-facing copy in Turkish.
