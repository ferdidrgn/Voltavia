# Voltavia KMP — Progress ve İş Planı

> Ürün araştırma ve ilk KMP prototip işi için izleme dosyası. Durumlar tamamlandıkça güncellenir.

> **Güncel durum kaynağı (6 Aralık 2026):** En yeni cihaz/build kanıtı [09 rol kırılımı ve ilerleme kaydında](09-kmp-50-role-work-breakdown.md) ve [skill uygulama matrisinde](../analysis/kmp-skill-application-matrix.md) tutulur. Son koşuda Pixel 7 API 36 UI 15/15, JVM 44/44, Android APK ve Wasm derlemeleri geçti. REA ile eski Voltavia Flutter APK'sı statik olarak incelendi; **rakip APK'sı elde edilip tersine mühendislik yapılmadı**. Eski Flutter kaynakları commit geçmişinden salt okunur iş mantığı referansı olarak okundu.

## Durum

- [x] İlk 10 KMP arayüz/ürün işi teslim edildi; [iş dökümü](05-batch-10-core-features.md).

- [x] İlk KMP planı sırasında eski Flutter ve Android host yapısı tarihsel bağlam için incelendi; 24 Kasım 2026'da Flutter mobil istemci ve shell'leri kaldırıldı, KMP tek mobil istemci yapıldı.
- [x] Benzer ürünlerin kamuya açık özellikleri karşılaştırıldı; web gözlemi, depo kodu iddiası ve çıkarım birbirinden ayrıldı.
- [x] REA ile eski Voltavia Flutter APK'sının statik paketi incelendi; rakip APK'ya erişim başarısız olduğundan rakip uygulama tersine mühendisliği yapılmış sayılmaz.
- [x] Güncel Android KMP APK derlendi; cihaz etkileşimleri Pixel 7 AVD instrumentation testlerinde doğrulandı.
- [x] KMP başlangıç uygulaması ve tema değiştirilebilir Material 3 UI iskeleti oluşturuldu.
- [x] KMP Gradle wrapper eklendi.
- [x] DataStore Preferences ile tema, vurgu, favori ve araç ayarları Android/iOS KMP katmanında saklanacak biçimde bağlandı.
- [x] Araç tüketim/rezerv hesabı ve kullanıcı mesafesiyle enerji tahmini eklendi.
- [x] İstasyon alanı için kaynak, güncelleme zamanı ve güven seviyesi modeli eklendi.
- [x] Android debug build ve Wasm derlemesi alındı; KMP görünüm/akışları başsız Pixel 7 AVD testleriyle doğrulandı. Kullanıcı ekranı açılmadı veya devralınmadı.
- [ ] EVMap ve diğer rakip APK'larını REA ile analiz et. **Bloke:** F-Droid'in 137 MiB EVMap APK indirme bağlantısı browser ortamında `ERR_BLOCKED_BY_CLIENT`; binary çalışma alanına ulaşmadı.
- [ ] iOS host build'i macOS/Xcode ortamında doğrulama.
- [ ] Harita sağlayıcısı, şarj verisi kaynağı, fiyat lisansı ve operatör API anlaşmaları kararı.

## Uygulama işleri

Detaylı iş akışları:

- [01 · KMP kabuğu ve tema sistemi](01-kmp-ui-and-theme.md)
- [02 · İstasyon kataloğu ve veri güveni](02-station-data-and-discovery.md)
- [03 · Araç profili ve yol planı](03-vehicle-and-route.md)
- [04 · Operatör entegrasyonu ve şarj](04-operator-charging-integration.md)

- [06 - Kalici ayarlar, arac hesabi ve veri guveni](06-settings-vehicle-route-and-data-trust.md)
- [07 - Istasyon kesfi devam isleri](07-station-discovery-follow-up.md)

### A. KMP kabuğu ve tasarım sistemi

- [x] `commonMain` içinde Material 3 tema ve paletler; renk, tipografi ölçeği ve kart yüzeyleri ortak tasarım sistemi üzerinden uygulanıyor. Tam bir tipografi/boşluk token kataloğu takip işi.
- [x] Tema seçimi: açık/koyu + yeşil, gül/pembe, mor, amber vurgu; isteğe bağlı glass yüzey görünümü.
- [x] Serbest vurgu HEX seçici ve canlı kontrast önizlemesi var; palet kontrast eşikleri JVM testinde ölçülüyor.
- [x] Tema, favori ve araç tercihlerini KMP DataStore ile kalıcı sakla.
- [x] Büyük metin (sistem %200 + uygulama ölçeği), tema kontrastı ve kritik dokunma akışları AVD/JVM'de test edildi; fiziksel TalkBack/VoiceOver ve tam 48dp ölçüm matrisi açık.
- [x] Android Activity ve iOS Compose host girişleri var; gerçek iOS build/runtime Mac/Xcode doğrulaması açık.

### B. MVP kullanıcı modülleri

- [x] Ana sayfa özeti, arama/keşif geçişi, hızlı filtre, istasyon/favori metrikleri ve veri durumu var; yakınlık kullanıcı konum izni ve katalog kapsamıyla sınırlı.
- [x] Harita/liste arama, filtre, firma, sonuç kartı, kaynak ve biliniyorsa güç/konnektör bilgisi içeriyor; bilinmeyen fiyat ve canlı durum bilinmiyor olarak kalıyor.
- [x] İstasyon detayı adres/soket/kaynak ve desteklenen navigasyon akışını sunuyor; sağlayıcının vermediği saat/olanak/ödeme bilgisi uydurulmuyor.
- [x] Araç profili: marka/model, konnektör uyumu, tüketim tahmini ve menzil rezervi.
- [x] Yol planı: başlangıç/hedef/araç/batarya bilgisi ve mesafe bazlı enerji tahmini; gerçek rota durakları routing verisi bekliyor.
- [ ] Favori ve profil ayarları çalışıyor; geçmiş gerçek oturuma bağlı değil ve bildirim servisi yok.
- [x] Gerçek şarj/ödeme capability'si olmayan operatör için başlatma iddiası kapalı ve açık servis/handoff durumu var; sözleşmeli entegrasyon takip işi.

### C. Veri ve entegrasyon

- [ ] EPDK snapshot ve OSM/Overpass kaynakları envanterlendi; güncel üretim lisansı, SLA ve operatör anlaşmaları doğrulanmadı.
- [x] Alan bazında `source`, `updatedAt`, `confidence`, `liveState` modeli.
- [x] Paketli snapshot çevrimdışı ilk katalog olarak var; snapshot tazeliği bilinmiyor. Versiyonlu indirme/güncelleme servisi ve eski veri garantisi açık.
- [ ] Operatör capability matrisi: istasyon görüntüleme, canlı durum, fiyat, rezervasyon, başlat/durdur, ödeme.
- [ ] OCPI veya operatör özel API sözleşme/kimlik doğrulama ve secret yönetimi.
- [ ] Şarj oturumu makbuzu, hata/toparlanma ve idempotent başlat/durdur.

### D. Doğrulama ve teslim

- [x] Android debug APK derlemesi ve Pixel 7 API 36 instrumentation doğrulaması.
- [ ] Küçük/büyük ekran, tablet ve landscape genel kabul matrisi; 320dp ve yüksek yazı testleri yalnızca kapsanan akışlarda kanıttır.
- [ ] iOS Simulator build (Mac/Xcode gerektirir).
- [ ] Erişilebilirlik, çevrimdışı, boş, yükleniyor, hata ve eski veri durumları.
- [ ] Test istasyonlarından uygulama içi şarj iddiası/yanlış fiyat üretilmediğini doğrula.

## Öncelik sırası / karar kapıları

1. **P0 — Uygulama kabuğu:** KMP yapılandırması, ortak Material 3 UI, tema sistemi, etkileşimli mock ekranları.
2. **P1 — İstasyon keşfi:** veri kaynağı/lisans netleşince model ve offline katalog.
3. **P2 — Yol/araç deneyimi:** sürücü araç uyumu ve menzil rezerviyle rota adayları.
4. **P3 — Şarj ortaklıkları:** operatör bazında gerçek capability ve sözleşmeli bağlantı.
5. **P4 — Ölçek ve gelir:** analitik, filo, B2B lisans/panel ve destek akışları.

## Sınırlar ve varsayımlar

- KMP artık tek mobil istemcidir; eski Flutter uygulama kaynakları taşınmadan kaldırılmıştır.
- Şu anki veriler UI prototipi için mock olabilir; hiçbir mock alan gerçek canlı veri olarak etiketlenmez.
- Rakip APK binary'si mevcut değil; yalnızca kamuya açık ürün açıklamaları ve sarj.dev repo/web gözlemleri araştırıldı. Voltavia'nın eski Flutter APK'sı REA ile statik olarak incelendi.
- Açık kaynak repo incelemesinde README ve çalışma kopyası kodunun kanıt kapsamı ilgili araştırma notunda belirtilir.
- Şarj başlatma/ödeme için operatör API erişimi ve sözleşmesi olmadan production logic yazılmaz.

