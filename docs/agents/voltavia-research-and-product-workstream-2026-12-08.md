# Voltavia research and product workstream — 8 December 2026

## Purpose

Improve Voltavia's driver experience and supporting web surfaces through a source-backed, user-centered review of the current product. Work in implementation-sized slices; do not treat the requested five-hour duration as evidence that work is finished. Preserve the current KMP architecture, Turkish customer copy, and truthful data boundaries.

## Ruflo execution status

- A hierarchical, 15-agent Ruflo task set was created and assigned to the 15 registered Voltavia roles.
- Each role has an English title, an English task prompt, explicit evidence expectations, and a no-conflicting-edits instruction.
- Ruflo's task persistence/assignment worked. `agent_execute` was attempted for a research task but returned `No LLM provider configured` (no Anthropic/OpenRouter/Ollama credential). Therefore the assigned Ruflo tasks are queued records, not completed agent research.
- Three live collaboration agents independently inspected/researched the app and returned findings. Their evidence is summarized in `docs/progress/11-research-and-product-workstream-2026-12-08.md`.

## Five research teams — English briefs

### 1. Academic HCI Evidence Lead

> Research peer-reviewed HCI evidence on discoverability, feedback, cognitive load, map/list search and navigation. Cite DOI or primary publication sources; distinguish observed findings from interpretation and record population, prototype and study limitations. Deliver an evidence matrix plus measurable acceptance criteria. Do not edit code.

### 2. Material 3 Expressive Design Researcher

> Research current official Material 3 Expressive guidance for color roles, shape, typography, motion, adaptive layouts and Compose support. Cite official documentation and version/API scope. Translate it into Voltavia tokens and screen rules without copying a reference screen. Do not edit code.

### 3. EV Charging UX Benchmark Analyst

> Compare ChargePoint, PlugShare and Tesla customer workflows using official support and product documentation: discovery, filters, station summary/detail, vehicle compatibility, route planning, session feedback and notifications. Separate integrated live capabilities from catalog-only information. Recommend only patterns Voltavia can truthfully support. Do not edit code.

### 4. Motion and Interaction Researcher

> Research official Android Compose motion/performance/reduced-motion/accessibility guidance and academic evidence for meaningful feedback animations. Propose connector-to-battery metaphors, button response and progress motion. Every energized state must be driven by verified state or labeled as an illustration/demo. Do not edit code.

### 5. Mobile Accessibility Researcher

> Research W3C WCAG 2.2 and Android accessibility guidance for contrast, touch size, dynamic text, semantics, reduced motion, keyboard and map interaction. Deliver a prioritized, measurable audit rubric with citations and known exceptions. Do not edit code.

## Ten product/REA teams — English briefs

Every team must inspect the current source and, where a shipped artifact applies, use REA evidence before assuming a feature is absent. Record evidence IDs and exact source locations. Static REA inspection does not prove runtime behavior.

### 6. Chief Product Opportunity Strategist

> Map current Voltavia journeys to customer outcomes. Identify the five highest-value product opportunities and rank them by user value, evidence, implementation risk and data boundary. Do not invent live charging or payment capabilities.

### 7. Home Dashboard Workflow Auditor

> Trace launch → dashboard → notification/map/station/route/vehicle flows. Check first-screen summary, header actions, attention signals and return paths. Report evidence and a small implementable improvement.

### 8. Map Discovery and Search Auditor

> Audit map/list search, filters, pins, clustering, carousel synchronization, fullscreen, pan/zoom and accessible counts. Prioritize changes that keep the spatial canvas usable and preserve station selection/filter state.

### 9. Station and Operator Data Integrity Auditor

> Trace station selection → detail → operator/directions. Audit provenance, timestamps, unknown fields, connectors, compatibility, price/availability claims and action availability. Recommend honest state transitions.

### 10. Trip Planning Workflow Auditor

> Audit route input, geocoding, estimates, charging assumptions, saved-plan persistence, failure/offline states and return navigation. Distinguish road routing from energy estimates; do not claim guaranteed charging stops.

### 11. Vehicle Compatibility Product Auditor

> Audit vehicle setup/edit/persistence, battery/range assumptions, connector fit, station filters and route calculations. Identify useful cross-screen logic without presenting user-entered values as telemetry.

### 12. History and Insights Integrity Auditor

> Audit session history, analytics and persistence. Ensure only actual user/provider records appear. Recommend useful empty states and insights derived strictly from available data.

### 13. Settings Personalization Auditor

> Check theme, accent, typography, contrast, motion and discovery preferences persist and visibly affect every applicable screen. Record exact evidence and prioritize implementation recommendations.

### 14. Web Surface Product Engineer

> Audit the KMP web preview, admin panel and operator panel. Identify misleading navigation, persistence, responsive/accessibility issues and design-token drift. Recommend clear demo scope and shared Voltavia visual language while keeping driver and business information architecture distinct.

### 15. Integration and Release Quality Auditor

> Audit navigation/state/data boundaries across destinations. Produce an acceptance matrix covering critical transitions, error states, scrolling and interaction checks, APK/web builds and remaining runtime limitations. Never report static inspection as live interaction proof.

## Shared execution workflow

1. Inspect the current worktree, local `AGENTS.md`, source, design skills and latest progress notes.
2. State the user task, data source, state transitions, empty/error/offline behavior and acceptance criteria.
3. Research authoritative sources and compare product behavior; label fact, recommendation and inference separately.
4. Inspect shipped artifacts with REA when applicable. Preserve evidence IDs, digest, tool limitations and any unknown runtime behavior.
5. Make a small, owned implementation; avoid simultaneous edits to the same files.
6. Build/verify the changed targets, inspect actual output where a device/browser is available, and record what could not be verified.
7. Integrate only findings that fit Voltavia's architecture and data boundary; update progress evidence and APK when the user needs a new test build.

## Acceptance gates

- Home remains the initial destination; notification/map/station/route/vehicle actions lead to the correct state and return path.
- Map/list selection is synchronized; counts describe the correct population; filters remain active; station data source/freshness remains visible.
- No unsupported live availability, tariffs, payment, booking, charging control, telemetry, charging history or guaranteed route-stop claims.
- Long content scrolls; horizontal collections are truly swipeable and their continuation is discoverable; the map retains pan/zoom except on visible controls.
- Theme and accessibility choices persist and visibly affect the UI; controls meet target-size and semantic-label checks; reduced motion suppresses nonessential transitions.
- Web navigation opens real sections/routes; theme survives reload; internal demo surfaces are not represented as finished public production websites.
- Record exact build, package path, file size and SHA-256 for a review APK; don't claim device visual verification unless observed.
