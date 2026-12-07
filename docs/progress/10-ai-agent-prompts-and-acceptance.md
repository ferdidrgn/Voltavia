# Voltavia KMP — AI Agent Briefs and Acceptance Gates

**Purpose:** Coordinate a production-minded redesign of the Voltavia KMP prototype. The English briefs below are ready to assign to autonomous engineering agents. All implementation must preserve the repository's established data, privacy, and platform boundaries.

## Current evidence — 6 December 2026

- [x] Map discovery radius (1–30 km) now persists in DataStore, restores to the shared map/list state, validates persisted input, and clears when quick-entry actions reset filters. Added reducer coverage.
- [x] Profile color editing now keeps the last valid saved accent separate from an incomplete HEX draft; changing dark mode or text scale cannot overwrite the valid accent. Choosing a palette or clearing HEX intentionally resets it.
- [x] A UI regression found that backspacing a custom HEX field to blank looked like an explicit clear and deleted the stored accent. Blank drafts now preserve the last applied color; a separate “Özel rengi temizle · palet rengini kullan” action performs the explicit reset.
- [x] Historical earlier verification on 6 Dec: Android JVM 38/38 and connected Pixel 7 instrumentation 6/6; superseded by the later 8/8 run recorded below.
- [x] Latest verification on 6 Dec: Android JVM 38/38, connected Pixel 7 API 36 instrumentation 9/9, Wasm compilation, and debug APK assembly succeeded. Tests cover the live WCAG accent preview and the theme picker constrained to 320dp width at simulated 200% font scale. WCAG tests exposed and fixed a tertiary foreground contrast below 4.5:1; translucent glass surfaces are composited over the actual theme backdrop before contrast calculation. All theme palette primary/on-color text pairs pass 4.5:1 in light and dark mode.
- [x] Native MapLibre pin regression uses an inline offline style and deterministic center fixture; tapping the rendered pin selects the matching sixth card in the production MapStationCarousel and scrolls it into view on Pixel 7 API 36. The desktop screen was not operated.
- [x] Actual MapLibre cluster-marker tap → progressive zoom → production picker is covered by a connected Pixel 7 test using the production Android map composable, offline style, two coincident stations, repeated real center taps, settled camera targets, and recomputed cluster levels. Both fixture station rows are asserted in the final picker.
- [x] Earlier native-input probe was inconclusive: Compose `captureToImage()` omitted MapLibre's Android Texture surface and a separate AVD `UiAutomation` capture showed a System UI warning. This evidence was superseded by the later passing real-map connected instrumentation; it was not treated as proof of an app crash.
- [x] After removing those temporary diagnostic hooks, `:composeApp:testDebugUnitTest :composeApp:compileDebugAndroidTestKotlinAndroid :composeApp:compileKotlinWasmJs :composeApp:assembleDebug` succeeded; 34 JVM tests report 0 failures, Android instrumentation source compiles, Wasm compiles, and the APK assembles. This does not rerun the connected AVD suite.
- [ ] Full process-death/relaunch persistence and manual high-font/landscape/accessibility checks remain open.
- [x] Ruflo swarm inventory/status was inspected. Starting a Ruflo-managed code auditor was rejected by automatic review because the agent could transmit private repo/APK material to an external Anthropic execution flow; no source or APK was sent. Native local read-only audit notes remain the safe review evidence.

- [x] Shared map station cards now use the same valid-coordinate subset as map rendering and source counts. Selecting a station scrolls the `LazyRow` to that station when it has a map marker.
- [x] `:composeApp:testDebugUnitTest :composeApp:assembleDebug :composeApp:compileKotlinWasmJs :composeApp:connectedDebugAndroidTest` passed on Windows / Pixel 7 API 36 AVD after setting `ANDROID_HOME` for the Gradle process. JVM tests: 24/24; Compose UI test: 1/1. The UI flow performed real swipe gestures on Home, Map's station carousel, Stations, and Profile; it also changed themes, opened a station detail, returned with system Back, and entered route distance.
- [x] Latest debug APK was reinstalled and launched to Home. REA observed package `com.ferdidrgn.voltavia.kmp`, version `0.1.0`, on `emulator-5554`; REA captured a 1080×2400 Home frame at `kmp/build/rea-current-apk-final/screen.png`.
- [x] Ruflo hierarchical swarm state was initialized with a 50-agent capacity for coordination. Three native local read-only auditors reviewed map/data, settings, and scroll/layout; no Ruflo-managed agents were executed and no claim of 50 running agents is made.
- [x] Map now has a dedicated full-screen mode: hides the bottom navigation and discovery overlays, retains map gestures and a compact selected-station/details affordance, and exits with either system Back or the visible “Kontroller” control. Leaving the Map tab restores regular mode.
- [x] Profile theme choices now use visual palette preview cards with selected-state treatment and current dark/accent palette context instead of text-only chips.
- [x] Latest instrumentation flow additionally checked full-screen entry, hidden bottom tabs, selected station peek, system Back restore, and the explicit controls exit; Pixel 7 API 36 AVD test passed 1/1.
- [x] Earlier debug APK from the theme contrast iteration: 68,732,180 bytes; SHA-256 `920C69329DB3EA22DE6BC805850DFBD8CAB5EA1D52BF57098684BDBD9113120F` (superseded by the latest artifact below).
- [x] Pixel 7 API 36 taps an actual rendered MapLibre marker in an offline deterministic test; the production MapStationCarousel highlights the same station and automatically scrolls to its sixth item.
- [x] Cluster zoom/picker selection and marker-to-station-card selection passed in the connected Pixel 7 test suite.
- [ ] Cold-start theme persistence, low-end-device map performance, and iOS native runtime remain unverified. iOS Simulator testing requires macOS.
- [ ] Flutter sources are absent from this checkout, so detailed behavior parity against Flutter cannot be re-derived from current files; rely on recorded product evidence until those sources are available.

Historical artifact (superseded): `kmp/build/Voltavia-debug-2026-12-06.apk` (64,098,326 bytes; SHA-256 `965BCC590057B8EC5E7105FC6EA8380AE5E8903E2AE6CA6572515A7C7B8C4A61`).

Current debug artifact: `kmp/composeApp/build/outputs/apk/debug/composeApp-debug.apk` (64,000,009 bytes; SHA-256 `6AD4E8B9F9C80AB385346356D054CE6C48E47A2DAE14DA78A5CFA74E79B3F8D3`).

### 6 December 2026 — latest UI and contrast follow-up

- [x] Custom accent settings now show the real Material primary/on-primary sample with live WCAG AA contrast ratios for text on surfaces and text on accent buttons. The values update with the effective palette and color mode.
- [x] Palettes were audited across light/dark and key text/container pairs; adjusted tertiary foreground and selected black/white foreground by maximum actual contrast. JVM 38/38; Pixel 7 API 36 instrumentation 9/9; Wasm compile and APK assembly passed. The palette picker fits and scrolls at a 320dp width under a simulated 200% system font scale; this does not verify every screen at device-level 200% scaling.

- [x] Custom HEX accent is contrast-adjusted before it becomes Material `primary`; a regression uncovered and fixed the light-mode path that still used the raw color. The safe-color calculation accounts for translucent glass surface compositing.
- [x] Palette preview accessibility text now describes the active light/dark mode and glass/satin treatment correctly.
- [x] Common unit tests assert at least 4.5:1 contrast for bright custom accents on light surfaces and custom accents on dark surfaces.
- [x] Android unit tests (26 total), debug APK assemble, Wasm compile, and Pixel 7 API 36 Compose UI test (1/1) passed in the latest run.
- [x] Latest APK installed/launched on `emulator-5554`; raw 1080×2400 screencap: `kmp/build/rea-apk-after-contrast-20261206/screen.png`; screenshot digest `e2c0fb1bf6f9bf1b27657493acc7f1b47940c4bd66525acc59255b54ea151f59`.
- [ ] The raw APK screenshot still contains pale rectangular bands inside dashboard card content. A source scan found no explicit Home text backgrounds and accessibility/high-contrast settings were not enabled; cause remains undetermined, so do not attribute it to Android or consider visual QA complete.
- [x] MapLibre pin selection and cluster-marker tap→progressive zoom→picker passed connected Pixel 7 instrumentation. Lower-density device behavior and gesture performance remain open.
- [ ] A focused UI test does not yet prove DataStore restoration after process restart or rendered token changes for HEX/text scale.

Latest artifact: `kmp/composeApp/build/outputs/apk/debug/composeApp-debug.apk` (63,982,788 bytes; SHA-256 `3714D0ECC77D7A3EE22CC3B899C2F75751D6FBC753978EC2BA4C639AAE2F7EE7`).

## Shared instructions for every agent

```text
You are working on Voltavia, a Kotlin Multiplatform EV charging discovery app. First inspect the current worktree, local AGENTS.md files, existing architecture, screenshots, and the relevant local skills. Treat the current repository as authoritative. Preserve unrelated user changes.

Implement working product behavior, not a static mock. Reuse the shared StationDiscoveryStateHolder and current repository/domain boundaries. Keep every fact honest: the checked-in EPDK catalogue is a static snapshot; OSM/Overpass is community data; availability, tariffs, payments, charging control, and vehicle telemetry are not live unless a real connected source proves otherwise. Do not fabricate records or present estimates as telemetry.

Use Compose Multiplatform idioms: one bounded LazyColumn/LazyRow per long collection, saveable UI state where appropriate, explicit loading/empty/error states, accessible labels and 48dp targets, and Material 3 tokens. Respect text scaling and insets. Do not use pointerInput to consume gestures globally. Keep map gestures available except where a visible, bounded control intentionally owns the gesture.

Before handing off, build or test only if authorized by the parent task. Report exact changed paths, evidence, unresolved risks, and the command/result if validation was run. Never claim a screenshot, test, agent run, data source, or interaction that you did not observe.
```

## Agent assignments

### 1. Chief Product & Engineering Lead

```text
Own the product outcome and cross-feature decisions for Voltavia. Convert user complaints into a prioritized acceptance checklist, reconcile map/list/home flows into one coherent discovery journey, and coordinate feature owners without duplicating state or changing real-data boundaries. Review the final diff and identify blocked dependencies. Deliver: prioritized P0/P1/P2 checklist, ownership map, explicit decisions, and release risks. Do not approve static mockups as completed product behavior.
```

### 2. EV Product Research Lead

```text
Research current EV charging applications and KMP/Compose guidance from authoritative sources. Separate observed facts from recommendations, cite URLs and publication/access dates, and translate useful patterns into Voltavia-specific workflows. Cover discovery, connector/power/operator filters, station details, directions, charging session boundaries, history, vehicle setup, accessibility, and empty/error states. Deliver a source-backed comparison matrix and prioritized opportunities; do not copy protected assets or claim unavailable integrations.
```

### 3. Flutter Behavior Forensics Lead

```text
Use the retained Flutter source/history as a behavior reference for Voltavia's previously working map, search, company filters, station selection, and map-to-detail navigation. Trace each user intent through event/state/data/render paths. Record the exact prior behavior and its current KMP equivalent, then identify regressions. Do not port Flutter layouts into Compose and do not infer behavior from names alone. Deliver a behavior parity matrix with source locations and evidence confidence.
```

### 4. Map & Spatial Interaction Engineer

```text
Own the Android MapLibre/OpenFreeMap experience and shared map interaction contract. Ensure valid filtered station coordinates render as legible, selectable markers or zoom-aware clusters; accurate source counts must stay distinct from visible pin counts. Map taps and station-card selections must select the same station, update a readable horizontal LazyRow carousel, and open the correct detail. Preserve pan/zoom on tab return, focus only intentional selections, and keep overlays from swallowing map gestures. Add map filters for connector, power, region, radius, vehicle fit, and favorites by reusing shared discovery state. Deliver a complete flow matrix, implementation, and truthful platform limitations (iOS/Wasm fallback if still applicable).
```

### 5. Compose Interaction & Navigation Engineer

```text
Audit and implement all KMP user interactions across Home, Map, Stations, Operator, Station Detail, Route Planner, Vehicle, History, and Profile. Every visible control needs a meaningful action or must be presented as non-interactive. Make long pages lazily/vertically scroll, horizontal shelves truly swipeable, bottom sheets bounded, keyboard-visible forms reachable, and app/tab/back navigation predictable. Preserve state between tabs and expose accessible labels. Deliver a screen-by-screen control map and implemented fixes; do not report static inspection as live gesture proof.
```

### 6. Mobile Product Designer / Design Systems Lead

```text
Define and implement a polished, energetic EV design system inspired by the supplied reference images: bright clean-energy greens, fresh mint/cream surfaces, strong ink contrast, restrained accent colors, layered cards with deliberate edge highlights and shadows, expressive but disciplined typography, and clear touch hierarchy. Make every theme control visibly affect real Material 3 color/shape/elevation/typography tokens. Provide a genuine live theme preview, preserve custom palettes, respect light/dark and text scale, and avoid low-contrast glass blur. Deliver token mapping, screen examples, and accessibility contrast evidence.
```

### 7. Dashboard UX / Content Designer

```text
Reshape the home screen into a useful at-a-glance dashboard and clear starting point, not a map launch screen or a stack of same-weight cards. Prioritize vehicle/profile truth, charging-network availability only where sourced, saved places, nearby discovery, planned route, and session status with explicit disconnected/unknown states. Use one obvious primary action, well-grouped LazyColumn sections, useful summaries, and compact secondary actions. Deliver content hierarchy, responsive Compose implementation, and empty/loading states without fake live information.
```

### 8. Data Integrity & Domain Architect

```text
Own domain/repository boundaries and user-facing data provenance. Verify that EPDK snapshot, OSM/Overpass, operator metadata, vehicle profile, range estimates, and connection states remain distinguishable. Validate coordinate bounds, deduplicate records deterministically, preserve unknown values, and ensure filters/search/sort share one source of truth. Add pure common tests for merge/filter/count/estimate behavior where appropriate. Deliver a data-flow map, edge-case table, and proof that sample data is labeled and never treated as live.
```

### 9. Accessibility & Adaptive Layout Specialist

```text
Audit screen behavior at narrow widths, landscape, system font scale up to 200%, keyboard open, and TalkBack semantics. Fix clipping, unreachable actions, nested-scroll traps, low contrast, inadequate targets, and missing content descriptions. Prefer adaptive layouts and lazy lists over fixed-height content. Deliver an issue-by-screen matrix, code fixes, and reproducible verification evidence. Clearly separate static findings from runtime observations.
```

### 10. Release QA / Runtime Verification Lead

```text
Own a failure-oriented acceptance pass for the current Android APK and supported shared targets. Verify launch defaults to Home; scroll and horizontal shelves; each primary control; search/filter/company/station selection; map marker-to-card parity; detail/back; theme persistence; vehicle settings; route form with keyboard; loading/empty/error states; and no-crash behavior. Use approved UI automation, not unreviewed shell input. Record device/emulator, APK digest, exact steps, expected/observed outcomes, screenshots, and logcat scoped to the Voltavia PID. Do not infer a pass from a green compile or a single dashboard screenshot.
```

## Current workstream status

- Local Compose audits have reported: map screen filters can only be removed there (they cannot be selected there); route form needs keyboard insets; the default fresh-install palette is not the requested light clean-energy green; map card carousel is missing; Android map markers and card/detail handoff require runtime interaction proof.
- Current Android-only MapLibre support is intentional in code; iOS and Wasm use a schematic fallback. Do not claim cross-platform interactive maps until those implementations exist and are verified.
- Ruflo currently has historical agent records, but the latest observed swarm is terminated. Native subagents are used for this active work; Ruflo execution is not to be represented as running unless a live task/result is observed.
- These prompts define real role assignments and acceptance criteria. They are not a claim that ten agents, fifty agents, or a timed two-hour run completed.

## 5 Aralık 2026 — Pixel 7 doğrulama güncellemesi

### Geçen kontroller

- [x] Android unit testleri: 24 test, 0 hata.
- [x] Güncel APK assemble ve Wasm derlemesi başarılı.
- [x] Android enstrümantasyon test kaynağı derlendi.
- [x] Pixel 7 API 36 üzerinde tek Compose UI testi geçti (1/1): Home gerçek swipe, harita kart seçimi ve yatay swipe, Map→Home sistem Back, Stations swipe, istasyon detay aç/kapat, Profil palet değişikliği ve scroll, rota ekranı ile manuel mesafe/enerji tahmini.
- [x] Son APK AVD’ye kuruldu, MainActivity ön planda görüldü. Paket: `com.ferdidrgn.voltavia.kmp`; 57,417,302 byte; SHA-256 `5E55A6CDC7BA132694F58EB402C7ED08BAC4E194057E2838FCC8223A682F3B56`.
- [x] Ana ekran karesi: `kmp/build/latest-apk-home.png`. İstasyon ekranı gözleminde 2.029 kayıt sayısı ve istasyon kartı vardı: `kmp/build/current-stations-screen.png`.

### Testte bulunan düzeltmeler

- [x] Ana ikincil sekmelerde Android sistem Geri Ana Sayfa’ya döner; detay ekranlarının özel Back callback'i korunur.
- [x] Erişilebilirlik yazısı büyütülmüş durumda profil yazı ölçeği seçimleri dikey dizilir.
- [x] Yakınlık tabanlı harita küme listesi “aynı konum” diye yanlış iddia etmez.
- [x] Enstrümantasyon testi, paket içi katalog asenkron yüklenirken istasyon kartlarının hazır olmasını bekler; ilk hızlı test gerçek katalog gelmeden kart aradığı için başarısız olmuştu.

### Hâlâ açık

- [ ] Harita üzerinde gerçek MapLibre pin dokunuşu, küme rozeti/zoom akışı ve pin↔kart seçiminin aynı istasyona gittiğini son APK’de cihaz üzerinden doğrula.
- [ ] Harita kaynağı sayaçlarını viewport pin sayısından ayır; mevcut değerler filtreyle eşleşen koordinat kayıt sayısıdır.
- [ ] iOS ve Wasm için gerçek harita sağlayıcısı/marker desteği uygula veya platform kapsamını açıkça belgelemeye devam et.
- [ ] Soğuk açılış jank'ı için Perfetto trace topla.
- [ ] HTTP 429 görüldü; çevrimiçi EPDK isteği başarısız olunca paket içi açık snapshot gösteriliyor. Canlı uygunluk/tarife/rezervasyon yok.
- [ ] Ruflo hiyerarşik swarm'a üç rol kaydedildi ama gerçek `agent_execute` API çağrısı otomatik inceleme tarafından dış veri aktarımı gerekçesiyle reddedildi. Üç yerel alt ajan salt-okunur denetim verdi; 50 Ruflo ajanı çalıştı iddiası yok.

### 5 Aralık 2026 — güncel harita doğrulaması

- [x] Android MapLibre Texture render modu ile overlay katmanlama düzeltildi.
- [x] Pixel AVD’de tekil pin → kamera odağı → seçilen kart akışı kontrol edildi.
- [x] Güncel APK assemble edildi; JVM unit testleri 24/24, Pixel 7 API 36 Compose UI testi 1/1 geçti. SHA-256: 6F92788E723F7829A7D0C9A096CA0181F49050217B58C22C213DEC03F2A76690.
- [ ] Texture render performansını düşük seviye gerçek Android cihazlarda ölç; AVD performans profili değildir.

## 6 Aralık 2026 — kompakt harita keşif paneli

- [x] Üst arama/filtre alanı tek bir kısa panele indirildi; arama, yatay kaydırılan hızlı filtreler ve gelişmiş filtre bottom sheet olarak ayrıldı.
- [x] İstasyon kartı ekran genişliğine göre ölçülüyor (maksimum 380 dp); uzun ad, operatör ve adresler tek satırda kesiliyor. Kart rayı yatay kaydırılabiliyor.
- [x] Kart yüzeyleri opaklaştırıldı; seçili kart yeşil yüzey, 24 dp köşe, 9 dp elevation, enerji renklerinde ince üst şerit ve yüksek kontrastlı güç rozeti alıyor. Böylece harita etiketleri kart metnine karışmıyor ve seçili istasyon daha belirgin.
- [x] Kart rayına viewport genişliğinde son boşluk eklendi; sonuç listesinin sonlarına yakın seçilmiş istasyonun kartı tam görünür konuma getirilebilir.
- [x] Sayaç başlığı kısaltıldı: `2029 nokta · Türkiye geneli`. Tam kaynak ayrıntısı erişilebilir açıklamada korunuyor.
- [x] Android emülatör ekranı kaydedildi: [Pixel 7 harita ekranı](evidence/voltavia-map-pixel7-2026-12-06.png). Harita altlığı, tekil seçili pin, 3D vurgulu seçili kart, alt gezinme ve güncel başlık görünür.
- [x] Pixel 7 üzerinde 876 sayılı kümeye dokunuldu; kamera İstanbul alanına yaklaştı ve 176 sayılı alt küme göründü. [Yakınlaştırma ekranı](evidence/voltavia-map-cluster-zoom-pixel7-2026-12-06.png).
- [x] Harita arama alanında `ZES` operatör sorgusu, temizleme, Hızlı/Tümü filtreleri enstrümantasyon testinde çalıştırıldı.
- [x] Seçili harita kartı, dolu yeşil/enerji gradyanlı üst şerit ve yükseltili güç rozetiyle cihazda kontrol edildi.
- [x] Enstrümantasyon testi, veri kataloğu geç ulaşsa da harita ekran karesini alıyor. İlk tekrarda kart bekleme 15 saniyede zaman aşımına uğradı; aynı test tekrarında geçti. Bu nedenle gerçek ağ/soğuk açılış gecikmesi hâlâ araştırılmalı.
- [x] Güncel APK: 63,860,252 byte; SHA-256 `5B9CC7EA7717025851797DB6113015BC4054AEE687B597613BA6BEE715791CA8`.
- [x] 29 JVM unit testi geçti; APK assemble edildi, Wasm derlemesi geçti, Pixel 7 API 36 enstrümantasyon testi 1/1 geçti. Test gerçek Home, detail, vehicle, history ve route sayfa swipe'larını; harita kart tıklaması/yatay kaydırma/fullscreen jestlerini; tema paletinin gerçek yüzey değişimi ve activity recreation sonrası geri yüklenmesini doğruluyor.
- [ ] Screenshot QA'da kart başlığı/hint ve kaynak attribution yakın yerleşiyor; düşük ekran yüksekliği/yazı ölçeğinde daha fazla alan testi yap.
- [ ] Tekil marker→kart aynı istasyon eşleşmesini cihaz üzerinde doğrula; küme yakınlaştırma artık gözle doğrulandı, UI testi kart seçme/yatay kaydırmayı ayrıca doğruluyor.
- [ ] iOS ve Wasm etkileşimli harita kapsamı, düşük seviye cihaz performansı ve soğuk ağ açılışı hâlâ açık.

## 6 Aralık 2026 — istasyon kartı derinlik ve APK doğrulaması

- [x] Seçili istasyon kartına kontrollü katman hissi eklendi: hafif renkli alt yüzey, yüzey yüksekliği, yeşil/tertiary başlık geçişi ve yükseltilmiş kW rozeti.
- [x] Mesafe, soket ve varsa uygunluk durumu küçük, ayrı etiketlerde gösteriliyor; operatör/adres ikincil satırda, kaynak bilgisi alt satırda kaldı. Kart dokunma ve Detay davranışları aynı kaldı.
- [x] Güncel Android APK yeniden derlendi: `kmp/composeApp/build/outputs/apk/debug/composeApp-debug.apk`; 63,865,298 byte; SHA-256 `CF6D38E27FB8D0315AE252CC9F7EC12BD4898E678CB47834383CFBC7D8CFA7E5`.
- [x] Doğrulama: JVM unit testleri 29/29, Wasm derlemesi ve APK assemble başarılı; Pixel 7 API 36 `connectedDebugAndroidTest` 1/1 geçti.
- [x] Emülatör görüntüsü uygulama ikonuna dokunmak yerine paket kimliğiyle doğrudan açılarak doğrulandı: `com.ferdidrgn.voltavia.kmp`; Voltavia ana ekranı açıldı. Yanlışlıkla görüntülenen YOLHUB ekranı başka bir launcher ikonundan kaynaklandı ve Voltavia test kanıtı olarak kullanılmıyor.
- [ ] Son kart görünümünü güncel APK’de doğrudan ekran karesiyle ayrıca karşılaştır; emülatörün UI testi bittiğinde Android ana ekranına döndüğü için son yakalama yeni bir etkileşim gerektiriyor.
- [ ] Gerçek MapLibre tekil piniyle seçilen istasyon kimliğinin karttaki istasyon kimliğiyle eşleşmesini cihaz üzerinde son APK’de doğrula.

## 6 Aralık 2026 — pin kimliği ve son derleme

- [x] Harita pin/cluster meta verisi ortak KMP domain resolver'ına alındı. Tekil istasyon kimliği doğrulanıp taşınıyor; küme kimliği hiçbir zaman sahte istasyon ID'si olarak seçilmiyor; hatalı küme içeriği yok sayılıyor.
- [x] Resolver için dört ortak test eklendi: tekil ID, tekrarlı küme ID'leri, hatalı küme ve boş özellik.
- [x] Son doğrulama: JVM unit testleri 33/33, Wasm derlemesi, APK assemble ve Pixel 7 API 36 Compose etkileşim testi 1/1 geçti.
- [x] Test edilen APK: `kmp/build/Voltavia-debug-2026-12-06.apk`; 63,865,298 byte; SHA-256 `DA5DCE3714E4AEA3A3BF7E1C6B00E564DFDCA2B1AFB2335A6D910B69F84C09D9`.
- [ ] Gerçek native harita pini dokunmasının son APK'de kart seçimini aynı istasyonla eşleştirdiğini cihaz üzerinde gözlemle; mevcut UI testi kart etkileşimini, ortak testler ise tıklanan feature kimliğinin ayrıştırılmasını ayrı ayrı kapsıyor.






## 6 Aralık 2026 — arka plan doğrulaması ve yeni APK

- [x] Ekran paylaşımı/devralma yapılmadı. REA ile bağlı Pixel 7 API 36 emülatörünün durumunu ve tek kare ekran görüntüsünü salt okunur kontrol ettim; testler tamamlandıktan sonra emülatör Android launcher ekranındaydı.
- [x] Gerçek offline MapLibre pin dokunuşu üretim `MapStationCarousel` bileşeninde aynı istasyonu seçip yatay LazyRow'u altıncı karta kaydırıyor: doğrulandı.
- [x] Cluster seçici üretim composable'ı iki kayıt başlığını/istasyonlarını gösteriyor; satıra dokunma doğru istasyon ID'sini detay callback'ine gönderiyor: doğrulandı.
- [ ] Küme pinine gerçek harita katmanı dokunuşu → zoom → seçici açılışı bu son AVD koşusunda yakalanmadı; test bekleme hatası nedeniyle bu davranış kanıtlanmış sayılmıyor. Son test yalnızca üretim seçici→detay adımını kapsar.
- [x] `:composeApp:connectedDebugAndroidTest :composeApp:compileKotlinWasmJs :composeApp:assembleDebug` başarılı; instrumentation 5/5. Çıktıda Gradle/KMP deprecation uyarıları var; test/build hatası yok.
- [x] Ayrı `:composeApp:testDebugUnitTest` komutu başarılı; 34 test, 0 hata.
- [x] Yenilenen APK: `kmp/build/Voltavia-debug-2026-12-06.apk`, 64,098,326 byte; SHA-256 `965BCC590057B8EC5E7105FC6EA8380AE5E8903E2AE6CA6572515A7C7B8C4A61`.
