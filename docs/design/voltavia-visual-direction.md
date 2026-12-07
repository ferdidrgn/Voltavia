# Voltavia Visual Direction

**Status:** active design brief for the complete KMP visual refresh.

## Reference analysis

The supplied examples share these professional design qualities:

- Editorial onboarding: photographic hero crops, bold titles, asymmetric composition, soft tinted canvases, minimal navigation and purposeful negative space.
- Premium mobile product UI: crisp type, colorful but controlled accents, carefully grouped cards, fine edge highlights and restrained depth.
- EV companion screens: realistic vehicle and charging imagery, bright electric accent, readable battery/route summaries and compact bottom navigation.
- Charging discovery: full-bleed map, compact top search and operator shortcuts, legible high-contrast markers, and a bottom-anchored selected-station sheet with connector/power/status and clear actions.

Voltavia adapts these ideas to its own brand and truthful data boundary: **editorial energy + selective glass + real mobility imagery**. Light mode uses warm porcelain and tinted pale surfaces. Dark mode uses deep evergreen/graphite. Electric lime marks primary actions; mint, teal and lilac are supporting accents. Opaque, readable surfaces remain the default for forms and dense data. Glass is reserved for floating map controls and image overlays.

## Product-wide acceptance

- Home launches first and summarizes configured vehicle, favorites, catalog coverage, nearby status, operator previews, routes, honest history availability and next action using actual app state.
- Map supports pan/zoom/fullscreen, search, filters, operator shortcuts, accurate source counts, marker/cluster selection, selected-station synchronization and horizontal card swiping without obscuring the basemap.
- Station, operator, vehicle, route, history, profile and settings share the same design tokens, type hierarchy, surface rules, and motion.
- Theme, accent, text size and density persist and demonstrably alter actual screens; settings show a live preview.
- Long content uses lazy lists; essential actions are visible or naturally scrollable on compact phones and enlarged text.
- Personal charging analytics remain unavailable until an authorized session provider exists. Catalog counts/distributions may be computed from the loaded catalog and must identify their source and scope.
- All networked flows have appropriate loading, empty, stale, error, offline, permission and retry states. No fabricated operational facts.

## Redesign order

1. Shared Material 3/Voltavia tokens and reusable hero, glass panel, surface card, chip, navigation dock, button and metric components.
2. Home dashboard and image-led splash/onboarding.
3. Map discovery and station preview carousel.
4. Station list/detail, operator detail and filters.
5. Route planner, vehicle profile, history, profile/settings, theme and map previews.
6. Dynamic type, accessibility, compact-width review, screenshots, regression tests and APK.

Use the implementation prompt in [`voltavia-redesign-prompt-en.md`](voltavia-redesign-prompt-en.md) and the normative project skill in [`../skills/voltavia-visual-language/SKILL.md`](../skills/voltavia-visual-language/SKILL.md).
