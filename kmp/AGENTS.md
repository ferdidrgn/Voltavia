# Voltavia KMP Working Agreements

These project rules distill the selected KMP, Compose, product design, and motion references. They are implementation guidance for Voltavia, not copied upstream skill packages.

## Product and navigation

- Launch into the Home dashboard. Keep the map as a separate navigation destination.
- Make the next useful action obvious: find a station, inspect its details, plan energy for a trip, or review the vehicle.
- Keep station discovery usable as either a map or a list. A station selection must resolve through a stable station ID.
- Give every control visible feedback and an explicit loading, empty, offline, unavailable, or error state where applicable.

## Trust and data

- Keep demo fixtures behind repository interfaces and label synthetic fields as examples. Treat the packaged EPDK catalogue as a static snapshot: preserve its unknown source timestamp and never infer live availability, tariff, or user distance.
- Never imply that a route estimate is a road route, live ETA, charging stop recommendation, or guaranteed arrival range.
- Only expose start/stop charging, booking, or payment when the selected operator and connector have a verified capability and authorized integration.
- Carry source and last-updated metadata with live station fields. Unknown or stale values stay unknown or stale; do not fill them with plausible-looking guesses.

## KMP architecture

- Keep shared domain rules and models platform-independent in `commonMain`.
- UI calls use cases or state holders; it does not query platform services or embed network/data decisions.
- Depend on repository interfaces from domain-facing code. Put demo, network, persistence, location, and map-provider implementations behind adapters.
- Use immutable UI state and explicit user intents. Keep reducers/pure calculations deterministic and side effects in state holders or platform adapters.
- Add a new module or platform library when it creates a real ownership or platform boundary, not only to imitate a template.
- Preserve explicit Android, iOS, and Wasm capability differences. A fallback must say what the platform supports.

## Material 3 and visual design

- Use Material 3 color roles, typography, and component behavior as the foundation. Keep body text, labels, and actions readable against every surface.
- Prefer a legible, bright or dark surface hierarchy with clear spacing and a compact but expressive accent palette. Use photo-led editorial composition and deliberate asymmetry on brand moments; keep dense data areas calm and readable. Keep primary actions easy to locate.
- Use glass effects selectively on floating controls or overlays. Keep the surface behind the glass legible; preserve an opaque fallback and sufficient contrast.
- Use gradients, fine edge light, and restrained glow when they reinforce the EV energy/route motif or identify a primary action. Avoid decorative shimmer and animation; motion must communicate state, continuity, or interaction feedback.
- Do not force every screen into a centered stack, identical card grid, or repeated pill controls. Use the Voltavia visual-language screen recipes for home, onboarding, map, detail, and theme selection. Keep each viewport to one focal image/plane and one primary action.
- Charging progress visuals must be driven by a verified provider state or explicitly labeled as a local example/demo; never imply live vehicle telemetry or an operational charging session without an authorized integration.
- Use touch targets of at least 48dp, support text scaling, and provide semantic labels for icon-only controls.

## Motion and implementation review

- Add motion only for meaningful state change, continuity, or feedback. Respect reduced-motion preferences.
- Keep animation work cheap: defer animated state reads to draw/layout where possible; avoid recomposing large screen trees on every frame.
- Review loading, long labels, empty and failure data, narrow screens, large text, and selection feedback for each changed screen.
- Before calling a feature done, inspect its state transitions, platform boundaries, contrast/semantics, and build the target that changed. Do not claim visual verification without a user-authorized device or screenshot review.

## Adopted references

- KMP boundaries and workflow: [kmp-agent-skills](https://github.com/ronjunevaldoz/kmp-agent-skills), [kmp-skill](https://github.com/firdaus1453/kmp-skill)
- Compose architecture and feature flow: [compose-skill](https://github.com/Meet-Miyani/compose-skill)
- Mobile agent workflow patterns: [everything-claude-code-mobile](https://github.com/ahmed3elshaer/everything-claude-code-mobile)
- Product design review prompts: [UI UX Pro Max](https://github.com/nextlevelbuilder/ui-ux-pro-max-skill), [AI UX Playground Material 3](https://aiuxplayground.com/skills/material-3)
- Glass surface ideas: [kmp-glassmorphism-skill](https://github.com/Aks-4125/kmp-glassmorphism-skill); use only the restrained treatment above.
- Interaction craft and animation: [Emil Kowalski skills](https://github.com/emilkowalski/skills), [Android Compose animation performance](https://developer.android.com/agents/skills/jetpack-compose/jetpack-compose-performance/references/animation)
- Micro-interaction review: [microinteractions skill](https://www.claudemarketplace.net/skills/microinteractions)

Upstream README claims and generated design suggestions are reference material, not independent quality guarantees. Check upstream licenses and compatibility before importing code or scripts.
