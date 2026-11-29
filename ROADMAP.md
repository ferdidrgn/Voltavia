# Voltavia product roadmap

The product client is KMP-only. This roadmap distinguishes the customer demo that exists today from production capabilities that still require data agreements, service contracts, and operational safeguards.

## Phase 0 — Stable customer demo

- [x] Android Compose Multiplatform application with Home, Map, Stations, Route, Vehicle, and Profile destinations.
- [x] Static EPDK-derived station catalogue with unknown fields preserved as unknown.
- [x] Android MapLibre/OpenFreeMap map, attribution, marker selection, and station detail.
- [x] Shared station discovery filters, vehicle compatibility, favorites, and estimate domain functions.
- [ ] Complete home dashboard summary using only verified or explicitly labeled snapshot and user-entered data.
- [ ] Smoke-check every visible action on supported Android target and resolve crash logs.
- [ ] Improve map and data-provider failure recovery and disclose platform differences.

## Phase 1 — Trusted station discovery

- [ ] Verify current EPDK response schema, data freshness, usage terms, request limits, and provenance.
- [ ] Define a versioned station API contract and typed source/timestamp/confidence for each changing field.
- [ ] Add bounded cache and stale/offline policy with observable retry and empty states.
- [ ] Add geocoding and distance only through a documented provider and user permission flow.
- [ ] Complete station history, recents, comparison, and accessible map/list parity.

## Phase 2 — Real journey planning

- [ ] Select an authorized routing provider and model route geometry, traffic, and charging stops.
- [ ] Incorporate vehicle-specific battery assumptions, reserve, connector fit, and source freshness.
- [ ] Explain uncertainty and allow the driver to change recommended stops before handing off to navigation.

## Phase 3 — Operator capabilities

- [ ] Create a capability matrix by operator, station, EVSE, and connector.
- [ ] Secure operator credentials on backend services; never embed private credentials in mobile clients.
- [ ] Implement authorized start/stop, idempotency, session-state recovery, receipts, and support workflows.
- [ ] Add payment only through contracted, audited, tokenized provider flows.

## Phase 4 — Platform and operations

- [ ] Replace Android-only map fallback gaps with a reviewed iOS map adapter and platform parity decision.
- [ ] Stabilize Material 3, Kotlin, Gradle, and Android plugin versions; complete the AGP/KMP migration.
- [ ] Reduce Wasm payload size and validate browser deployment/security/attribution requirements.
- [ ] Complete accessibility, localization, analytics privacy, observability, and release processes.

## Release gates

- Do not present static snapshot fields as live or current.
- Do not synthesize charging activity, session metrics, station availability, tariff, route geometry, or ETA.
- Every visible action must either complete a real local flow, open an authorized destination with error handling, or be visibly disabled with a clear explanation.
- A production release needs Android and iOS verification, crash-free interaction checks, a11y review, source-backed data contracts, and an operational rollback path.

See [research and architecture](docs/analysis/voltavia-benchmark-and-product-analysis.md) and the [living delivery checklist](docs/progress/08-kmp-product-research-and-demo.md).
