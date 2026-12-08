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

### Signature composition recipes

Use these recipes as starting points, then adapt to content, font scale, and device size. Do not copy a reference screen pixel-for-pixel.

- **Splash / welcome:** full-bleed landscape or vehicle photograph; brand mark in a quiet upper corner; vehicle/charger remains the subject; a bottom scrim carries a short promise and one electric-lime CTA. Use focal-point-aware crops. On compact/tall screens, keep the CTA above the gesture area and allow copy to scroll.
- **Onboarding:** one distinct story per step, with an asymmetric image plane and visible step number. Discovery uses a route/node motif; vehicle fit uses connector silhouettes; trip planning uses a route arc and destination. A cable-like progress rail advances only when the user advances. Each step has skip/back, a short explanation, and one primary action.
- **Home dashboard:** begin with a photo-led editorial hero occupying about 36–42% of a typical phone viewport. Brand/vehicle context anchors one side; a short headline and discovery action anchor the opposite/lower side. Put notifications and map entry in the upper corner on a dark, high-contrast backing; show an attention marker only when an actual error/alert state exists. Follow with true circular, independently tappable quick actions (map, station search, route, vehicle), then a source-labelled glance summary and scrollable vehicle, nearby stations, favorites, operator, route, and history sections. Ensure the first fold exposes at least one useful, honest dashboard metric after the actions. Do not make the first viewport a wall of equal-weight cards. On compact phones, budget the hero for both the brand row and lower content; remove redundant decorative journey labels before allowing any overlap. Clamp or shorten the subtitle before it crowds the notification/map controls. Recheck the rendered composition at enlarged text and 320dp width.
- **Notification center:** distinguish app-local status from push delivery. Show actionable source/load/nearby/favorite/route state with links to the relevant destination. If push infrastructure is unavailable, say so plainly; never simulate unread alerts or fabricate event history.
- **Notification state contract:** distinguish “not searched yet”, “searching”, “results found”, “no results”, and “request failed”; never render a pre-search zero as a result. The action label and destination must agree (a map retry must open the map and resume/request location). Avoid route-safety claims unless a route is actually computed. Catalog and favorite links must enter a predictable filter state, and Back must return to the notification center.
- **Map discovery:** keep most pixels available to the basemap. Search and filter counts belong in a compact upper rail. Selected station content belongs in a draggable lower sheet with a horizontal station rail; only one card may dominate at a time. Full-screen mode hides nonessential rails. Marker, card, and detail share one stable station ID.
- **Station detail:** use a strong station/operator title, compact connector/power specifications, source/status provenance, and a prioritized action row. A station photo is optional; never use generic EV art as a false station photograph.
- **Charging history:** separate provider-verified sessions from user-entered manual notes. Manual entries use their own clearly visible badge, edit/delete affordances, and summaries computed only from saved manual values. Never mix them into operator receipts, live charging progress, or payment claims. Forms stay opaque, compact, scroll-safe, and validate date/energy/cost before save.
- **Settings and themes:** use large, labeled theme previews containing palette, shape, and surface samples. Preview immediately, persist on selection, and demonstrate the result on actual app surfaces. Avoid unlabeled color-dot grids.

### EV charging visual grammar

- Use an editorial silhouette rather than repeating rounded rectangles: combine one large image plane, one offset panel, an occasional capsule rail, an arc/cut-corner motif, and stable Material controls. Limit each viewport to one obvious overlap and one focal action.
- Build reusable motifs from a cable path, connector head, battery contour, station node, bolt, and charge segments. Use arcs/lines to connect steps; use filled segments to communicate progress only when an explicit state source exists.
- **State contract:** `idle → connecting → charging → complete` may be shown as an operational session only when an authorized provider supplies those states. A local illustrative animation must say “Örnek akış” or “Demo”; never show changing percentage, time, price, availability, or vehicle status without real data. Pause animation when off-screen.
- **Motion budget:** one short 160–260 ms transition for selection/press/entry and at most one low-amplitude ambient pulse in a visible focal component. No simultaneous shimmer, glow, scaling, and card travel. Prefer state-driven transitions and deterministic values for verification. Add a static equivalent and honor reduced-motion/system animator settings.
- **Depth recipe:** hero photo + tonal scrim + fine light edge + one soft grounded shadow; data uses a tinted opaque surface with one highlight or accent rail. Keep translucent glass away from dense text, forms, and map-pin fields.
- **Energy color contract:** vivid lime is reserved for primary progress/action and active energy nodes; evergreen carries readable text; mint/teal is secondary; lilac/coral can distinguish non-energy categories. Use M3 roles and verify text contrast before assigning colors to text.

### Glass and depth

Use glass selectively on floating map controls, selected bottom sheets, image overlays, and navigation surfaces. Glass needs a visible edge, adequate text contrast, and a solid/opaque fallback. Dense lists, forms, and accessibility-critical controls must remain readable on opaque or near-opaque surfaces. Depth uses surface tint, a fine highlight, and one soft shadow; no stack of competing borders and shadows. Gradients frame focal content rather than decorate every section. Respect reduced-motion; use restrained 160–260ms transitions.

## Component rules

- **Hero:** one authentic photo or art-directed illustration, intentional asymmetric crop, subtle tonal scrim, bold title, one concise benefit, a charging motif with restrained energy motion, and one obvious vivid action. No text embedded in images. Do not let empty space push the action off-screen.
- **Cards:** use only to group related information. Establish a clear hierarchy and one primary tap target. Avoid nesting cards or repeating the same generic tile grid.
- **Buttons:** primary filled action with a clear verb; secondary tonal/outline; tertiary text/icon. Minimum 48dp target and clear pressed, selected and disabled states.
- **Dense action groups:** when saved-filter/profile controls or dialog actions no longer fit at 320–360dp or enlarged text, stack them with comfortable vertical spacing instead of squeezing labels into one row. Preserve a clear primary action, make destructive actions visually distinct, and keep the group in the screen's scroll owner.
- **Accessible station summaries:** a clickable station card's spoken summary must include visible location/address, connector and power facts, unknown/live status, tariff state, source and freshness. Do not hide useful child content behind a shorter parent description; keep nested operator and favorite controls independently named.
- **Chips:** horizontally scroll when useful, reveal continuation, and show selection through both text/icon and color. Filters remain reachable at compact width and large text.
- **Bottom navigation:** stable, clearly selected, safe-area aware; a translucent dock is allowed only if it preserves contrast and scrolling.
- **Map:** keep the basemap dominant and unobstructed. Compact glass search/control rail; docked, draggable station preview; synchronized marker selection and horizontal carousel; accurate source counts; fullscreen map; controls never intercept map gestures unnecessarily.
- **Statistics:** show source, scope, period and units. Separate personal charging history from computed station-catalog insights. Missing integrations must be honest; never fabricate sessions, tariffs, live connectors or telemetry.
- **Settings/forms:** group by task, persist values, give save/apply feedback, and show a live preview that proves the chosen option affects actual screens.

## Product flows

### Honest status and storage copy

- Every prominent count, timestamp, connector fact, compatibility cue, estimate, favorite snapshot, and error has an identifiable source and freshness state. Distinguish “when Voltavia fetched it” from “when the provider published it.”
- When refresh fails but a bundled or cached catalog remains usable, keep that content visible and show a stale/refresh warning in both the map context and the in-app notification center; do not present the catalog as freshly verified.
- Unknown availability, socket occupancy, tariff, reservation, payment, session control, push delivery, and route-stop recommendations stay explicitly unknown/unavailable until the matching provider and workflow exist. Do not imply an integration merely because its screen or button is attractive.
- Describe locally persisted user data as app-local only when that is accurate. If operating-system device backup can copy it, disclose that separately from Voltavia account sync; do not call it “never leaves this device” unless backup behavior is enforced and verified on each platform.
- A CTA and its explanatory sentence must match the actual state transition. If opening a map only enables the user to choose a location, say so; do not promise a nearby search until location is available and the search is triggered.
- Distinguish coordinate-backed map results from the broader station list in button labels and spoken summaries. Selected-marker previews include source and update recency so users can judge freshness without opening detail.

### Compact screens and enlarged text

- Treat 320dp width and Android font scaling up to 2.0x as first-class layouts. Measure available width with `BoxWithConstraints` and branch composition when needed; increasing a fixed panel height alone does not prevent horizontal collisions.
- At narrow width or large font scale, move secondary icon actions to a separate row, give text a real weighted column, and use one-line ellipsis only for nonessential brand/support copy. Never ellipsize the action name or a critical station, charging, route, or setting value.
- Let quick-action captions wrap to two lines or use a horizontally scrollable `LazyRow`; preserve a 48dp minimum hit target and an explicit localized semantic name on each clickable action.
- Prefer `LazyColumn`/`LazyRow` for long or horizontal collections. Verify the intended scroll owner remains usable when cards, map overlays, IME, bottom navigation, and system insets share the viewport.
- Test the Home hero, quick actions, map search/filter rail, station carousel, dialogs, and settings at 320dp and 2.0x font scale. Acceptance: no overlap, essential labels remain understandable, actions stay reachable by touch and TalkBack, and horizontal collections expose that they scroll.
- Keep app copy concise at default scale, but let content expand vertically. Avoid reducing font size to make a fixed composition fit. Respect system font scaling and contrast.

## Product flows

1. **Splash/onboarding:** image-led promise, realistic EV/charging art, concise benefit steps, progress, back/skip, one clear continue action.
2. **Home:** summarize configured vehicle, station/favorite/catalog coverage, nearby discovery state, operator previews, saved route, truthful history availability and next action. Add connected, labeled quick actions and a source-aware notification entry.
3. **Map/stations:** search, operator shortcuts, source-aware counts, marker/cluster to selected station, list/card synchronization, useful filters, fullscreen, and accessible navigation.
4. **Station/operator detail:** readable location, connector/power/provenance, unknown fields, compatibility, directions and valid actions.
5. **Vehicle/route:** visible assumptions, real range calculations, compatible stops, uncertainty and explicit route state.
6. **History/insights:** real persisted sessions only when an authorized source exists; otherwise clear unavailable explanation. Catalog statistics must state that they describe the loaded catalog.
7. **Profile/settings:** persistent theme, contrast, accent, text scale, density, map and discovery defaults; all choices visibly affect the UI.

For cross-page actions, capture the originating destination and restore it on Back when opening a contextual destination (for example, notifications → map retry or notifications → favorites). Reset only filters that conflict with the explicit entry intent, but always persist the same state that is shown. A button is complete only when its visual label, callback, state update and return path agree.

## Accessibility and responsive acceptance

- Verify contrast; never encode status by color alone. Add useful semantic roles, labels, headings and accessibility actions.
- Support at least 48dp actions, dynamic text, compact ~320dp phone width, safe areas and keyboard/focus behavior.
- Long content uses `LazyColumn`/`LazyRow` or one deliberately bounded scroll owner. Avoid competing nested vertical scroll. Reveal horizontal continuation and provide semantics.
- Verify default and enlarged (1.5–2x) font sizes. Important actions must stay visible or naturally reachable.
- Keep the Home photo-led, but cap responsive hero height so quick actions and an honest dashboard metric are reachable early. At enlarged text, stack header actions and shorten decorative copy before allowing a tall image panel to push all useful dashboard content below the initial viewport.
- Apply reduced-motion preferences to onboarding step changes, progress fills, hero pulses and every other animated transition; use direct state changes when motion is reduced.
- Include loading, empty, error, offline, stale, permission-denied, retry and unavailable-data states.
- At 320dp width and 1.5× text, title/copy/action must wrap without clipping, overlap, or horizontal page scroll. A horizontal carousel must visibly hint at continuation and remain independently scrollable.
- Give splash and image-led dashboard heroes enough height for wrapped copy and controls at compact widths and 1.5–2× font scale; if the viewport is short, keep the focal image and make the full content naturally reachable by vertical scrolling.
- Persisted JSON is user data: distinguish absent, valid, malformed, and unsupported schema values. Never turn malformed data into an empty list and then overwrite it on save/delete. Fail closed, preserve the raw value, and explain the recovery state.

### Research-derived interaction principles

Apply these as testable decisions, not decorative theory:

- **Recognition over recall:** keep active vehicle, filter, selected station, and route assumptions visible at the point where they affect a decision. Preserve state when moving between map, list, detail, and route planning.
- **Immediate system feedback:** every tap communicates selection, progress, success, failure, or unavailability. A notification badge represents an actual attention state; it is not an invented unread count.
- **Spatial context plus searchable results:** map and station list are complementary. A pin selects the matching station card, and the card identifies data source and freshness. Never make the map the only way to find results.
- **Progressive disclosure:** keep pan/zoom and the selected station visible; put advanced filters, provenance details, and secondary controls behind bounded, clearly labeled surfaces. A user can collapse or expand a surface without losing search/filter state.
- **Perceptual hierarchy:** use figure/ground contrast, proximity, alignment and consistent grouping to clarify one primary action. Asymmetry belongs in the editorial/hero plane; dense factual controls retain a predictable reading order.
- **Motion communicates state:** use short, purposeful connector-to-battery pulses, button compression, selected-card transitions, or progress fills. Reduce or remove nonessential movement when the user's reduced-motion preference is active; keep frame work cheap.
- **Inclusive controls:** Compose targets are at least 48 dp; browser UI follows WCAG 2.2 target-size requirements where applicable. Check text contrast, semantic names, keyboard/screen-reader focus, content reflow and 200% font scaling instead of shrinking type to preserve a fixed mockup.
- **Human-centered validation:** identify users, tasks, context and failure cases before visual polish; inspect whether representative drivers can discover, select, assess fit and recover from failure. A competitor screenshot or a polished preview is not usability evidence.

Reference grounding: [Goh et al., mobile location-search comparison (2015)](https://doi.org/10.1002/asi.23566); [Meier et al., mobile map usability study (2021)](https://doi.org/10.1080/15230406.2021.1933595); [ISO 9241-210:2019](https://www.iso.org/standard/77520.html); [Material 3](https://m3.material.io/); [Compose accessibility](https://developer.android.com/codelabs/jetpack-compose-accessibility); [WCAG 2.2](https://www.w3.org/TR/WCAG22/); [Compose animation guidance](https://developer.android.com/develop/ui/compose/animation/quick-guide). Study findings have specific populations and prototypes; use them to form hypotheses and then validate Voltavia tasks, not as proof of local usability.

### Cross-surface interaction contract

- Web surfaces must not show navigation items that only change selected styling. Each visible navigation control either opens a real route/section or is omitted and described as a prototype-only surface.
- Theme selection persists and visibly updates the canvas, raised surfaces, text, focus outline, and energy accent; a reload must retain the selection.
- Use the same semantic Voltavia palette and interaction principles across KMP, web preview, and operations panels, while keeping driver and operator/admin information architecture distinct.
- Badges, charts, charge pulses and summary metrics must be traceable to user input, a named static dataset, a verified provider, or a clearly marked illustration.

### Screen-level visual proof

Capture actual screenshots for splash, each onboarding step, home initial viewport + scrolled summary, map normal + full-screen + selected station, detail, settings theme preview, and one meaningful state transition. Compare hierarchy and rhythm against supplied references (photo-led, editorial, asymmetric, lively, legible), not literal imagery. Record each screen's focal element, user goal, primary action, source of dynamic values, scroll owner, and accessibility/motion alternative. Source code alone is not visual sign-off.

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

> Extend the visual execution rules: avoid a repeated centered stack/card template. Give each destination its own asymmetric composition and one focal plane. Home begins with a photo-led editorial dashboard hero, a top-right notification entry, circular quick actions, and a compact honest glance summary; the map remains visually quiet enough to pan/select; detail prioritizes connector facts; settings use large live previews. Use Voltavia's route arc, cable path, connector, battery contour, station node, and bolt motifs to explain hierarchy and interaction. Animate energy only when a real session or explicitly labeled demo state drives it; never fabricate telemetry. Use one deliberate overlap, one restrained shadow, fine highlights, and opaque readable data surfaces. Buttons need distinct primary/secondary silhouettes, clear state feedback, and 48dp targets. Every cross-screen action must update state, preserve the originating tab where appropriate, and restore it on Back; filter entry points must persist the same state shown on screen. Review every screen against reference hierarchy, image dominance, asymmetry, typography, contrast, scroll ownership, and action outcomes. Include reduced-motion equivalents and screenshot proof at compact and enlarged-text sizes.

> Apply research-informed interaction rules: keep active selections and assumptions visible (recognition over recall); provide immediate, accurate status feedback; synchronize map pins and searchable station results; progressively disclose dense controls while preserving map gestures and state; and use motion only to communicate meaningful feedback. Check Compose 48dp targets, WCAG 2.2 contrast and target size for web, dynamic text reflow, semantics, keyboard/screen-reader paths, error recovery and reduced motion. Do not call an app usable based on screenshots or competitor imitation; validate representative driver tasks and record study context, observed evidence and limitations. Web navigation must reach real content, and theme preferences must persist visibly across reloads.

## Product iteration and agent work rules

- Compare an existing Voltavia task against at least two first-party product or platform references before proposing a new workflow. Record the exact behavior, user value, source URL, implementation fit, and data/integration boundary.
- Assign specialist agents bounded English briefs with named ownership, deliverables, acceptance checks, and explicit no-fabrication rules. The lead reconciles duplicate or conflicting proposals and reports queued work separately from completed findings and merged code.
- Implement complete vertical slices: entry point → state transition → destination/content → persistence or provider boundary → success/empty/error feedback → Back/return behavior. A tappable control with no meaningful transition is not complete.
- Route planning must distinguish a road route and energy estimate from a charging itinerary. User-selected corridor candidates require actual route geometry and station coordinates; mark candidates as user-selected and show source/freshness. Never imply optimized stops, live availability, queue, detour, charging duration or arrival state of charge without real supporting data.
- Home shortcuts should perform the named task directly. “Manuel şarj kaydı ekle” opens the existing local form and is gated when saved data needs recovery. A saved search applies its exact persisted filters before opening station discovery. Consume one-shot navigation requests so recomposition or returning to a screen cannot replay the action.
- Use Compose's 48dp touch-target baseline, semantic selection, readable dynamic type, reduced-motion alternatives and lazy lists for growing content. Preserve scroll ownership under dialogs, insets, keyboard, overlays and bottom navigation.
- Close an iteration only after tracing changed controls through navigation/state, checking storage recovery and truth labels, and recording the relevant build or device evidence. A brief patch does not complete a broad roadmap.
