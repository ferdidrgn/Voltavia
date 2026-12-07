# KMP / Compose Beceri Uygulama Matrisi

Son güncelleme: 6 Aralık 2026

> **Güncel kanıt (6 Aralık 2026):** Pixel 7 API 36 `connectedDebugAndroidTest` son tam koşuda 15/15; dar ekran/büyük yazı senaryosu yeni araç-profili son eylem doğrulamasıyla ayrıca hedefli 1/1 geçti. JVM 47/47. `LazyRow` son gerçek karta kaydırma, 320dp + sistem %200 + uygulama büyük yazı ile arama/filtre/araç profili Kaydet erişimi, tema/filtre, pin/küme→detay ve harita custom accessibility action'ları test edildi. EPDK kapsam koruması kısmi yanıtı pakete karşı kontrol ediyor; OSM işletmeci/brand/network önceliği testte. Android APK ve Wasm derlemesi başarılı. Açık doğrulamalar: fiziksel cihaz ve gerçek ağ, tam TalkBack/VoiceOver, iOS runtime, daha geniş cihaz matrisi. Bu tablo hostta mevcut bütün skill'lerin okunduğu iddiası değildir.

Bu not, Voltavia KMP prototipindeki mevcut geliştirme ve doğrulama sürecinde incelenen yerel becerilerin uygulanabilir maddelerini kaydeder. Host'ta listelenen tüm skill paketlerinin okunmuş olduğu anlamına gelmez. Platform bağımsız olmayan Flutter/React Native yönergeleri KMP uygulama kuralı olarak alınmamıştır.

## Uygulanan ve gözlenen ilkeler

| Beceri | Uygulanan ilke | Voltavia kanıtı / durumu |
|---|---|---|
| `compose-ui` | Uzun ekranlarda lazy/scroll bileşeni kullan; UI state'ini görünür duruma göre çiz; tasarım token'larını merkezileştir | Pixel 7 UI testleri ana sayfa `LazyColumn` swipe'ını, harita paneli swipe + devam ipucunu ve uzun form erişimini çalıştırıyor. Tema/filtre etkileşimleri bağlı UI testinde kapsanıyor. |
| `compose-architecture` | Ekranları tek state owner ve açık UI state'leriyle kur; domain kurallarını UI'dan ayır | Harita/liste discovery state'i ortak state holder/reducer ve `discoverStations` use case'ini kullanıyor. |
| `compose-feature` | Feature davranışını mevcut modül sınırları ve ortak domain sözleşmeleriyle genişlet | İstasyon/operatör/araç/rota akışları KMP `commonMain` sınırlarında geliştirildi; Android harita adapter'ı platform kaynaklı kaldı. |
| `kmp-compose-design-system` | Tekrarlanan renk, şekil ve boşluk kararlarını merkezi token'larda tut | Material 3 tabanlı Voltavia tema rolleri ve tercih edilen paletler kullanılıyor. Skill'in deneysel Compose Styles önerisi kararlı ürün tabanı için alınmadı. |
| `m3-expressive` | Görsel ifadeyi artırırken etkileşim hiyerarşisini ve okunabilirliği koru | Deneysel/alpha API'ler mevcut kararlı Material 3 uygulamasına taşınmadı; kullanıcı tercihi olan özelleştirilebilir Material 3 teması korundu. |
| `kmp-compose-accessibility` ve `accessibility-patterns` | Dokunma hedefi, semantik rol/etiket, başlık yapısı ve büyük metin davranışını kontrol et | 320dp / %200 metin koşulları ve semantik/scroll UI testleri var. Tam TalkBack/VoiceOver manuel turu ve iOS runtime açık. |
| `better-interface` | Tasarım kararını varsayımla değil, gerçek akış ve kanıtla değerlendir | Android UI testi Home/Map/Stations/Profile ve detay akışlarındaki tıklama/scroll davranışlarını kapsıyor. Geniş görsel A/B incelemesi ve gerçek telefon kontrolü açık. |
| `better-layout` | İçerik gruplarını anlamlı aralıklarla ayır; ana eylemi belirgin kıl; kaydırılabilir içeriğin devamını kullanıcıya sezdir | Büyük yazıda ana sayfa metrikleri dikey yığılıyor; harita keşif panelinde erişilebilir devam ipucu var ve test tıklayıp alta kayıyor. Tüm cihaz genişliklerinde taşma matrisi açık. |
| `better-colors` | Merkezi token kullan; kontrastı ölç; anlamı yalnızca renkle ifade etme | Palet/dark mode/accent state'i global MaterialTheme'e bağlanmış, görsel tek kare kanıtı var. Canlı palet değişimi doğrulanmadı; WCAG kontrast ölçüm raporu açık. |
| `better-typography` | Rol bazlı hiyerarşi, satır sarma ve metin büyütme davranışını gözle | Ana sayfa kullanıcının kayıtlı ölçek tercihinde (1.3) dikey özet düzenine geçti; TalkBack ve %200 / dar genişlik kabul matrisi açık. |
| `better-ui` | Görsel ciladan önce etkileşim, hata, boş ve yükleme durumlarını doğrula | 429 halinde paket snapshot fallback'i; geçmiş için servis bağlı değil durumu; rota için onaysız eylemin kapalı olması gözlendi. |
| `ui-ux-pro-max` | Mobil dokunma, erişilebilirlik, hiyerarşi ve performansı ürün bağlamında ele al | İlgili genel ilkeler kullanıldı; web'e özgü reçeteler Compose'a doğrudan aktarılmadı. |
| `kmp-audit` / `kmp-clean-architecture` | Platform sınırlarını, ortak domain modelini ve veri kaynağı doğruluğunu denetle | Ortak filtreleme/menzil/rota hesapları ile Android/iOS/Wasm platform adapter'ları ayrıldı. iOS ve Wasm interaktif harita doğrulaması açık. |
| `ui-ux-pro-max` | Dokunma, erişilebilirlik, hiyerarşi, performans ve ürün türüne uyan görsel sistemi önceliklendir | Yerel ürün veri tabanındaki EV/Charging Ecosystem kaydı “Energy/Utilities Dashboard”, mavi-yeşil renk ve Glassmorphism/organic biophilic stilini öneriyor. Tema paletinde yeşil cam/orman, teal ve pembe yardımcı vurgu rolleri var. Web'e özgü öneriler Compose'a taşınmadı. |

## Güncel resmi kaynaklarla mimari kontrolü (6 Aralık 2026)

| Resmi kaynak | Kaynağın yönlendirmesi | Voltavia kararı / açık iş |
|---|---|---|
| [Kotlin Multiplatform önerilen proje yapısı](https://kotlinlang.org/docs/multiplatform/multiplatform-project-recommended-structure.html) | Platform girişleri ile ortak kodu ayır; native UI varsa shared logic/UI sınırını değerlendirmek isteğe bağlıdır. Tek modüllü Compose örneği de geçiş başlangıcı olarak belgeleniyor. | Şu an Android/iOS girişleri ve ortak Compose UI `:composeApp` içindedir. Domain/repository/use-case sözleşmeleri ortak sınırda, Android ağ/harita adaptörleri platform kaynağındadır. Ayrı `sharedLogic` ve feature Gradle modüllerine geçiş, build/DI sınırları için ayrı migrasyon işi olarak kayıtlıdır; sırf modülerlik etiketi için büyük refactor yapılmayacak. |
| [Compose lazy list/grid rehberi](https://developer.android.com/develop/ui/compose/lists) | Büyük veya uzunluğu bilinmeyen veri listelerinde yalnız görünür öğeleri oluşturan `LazyColumn` / `LazyRow` kullan. | Ana dashboard, istasyon listesi, operatör detayları ve harita sonuç şeridi lazy bileşen kullanıyor; son yatay öğedeki boş kart ekranı davranışı bu turda düzeltildi ve AVD'ye ek scroll-to-end kabulü eklendi. |
| [Compose adaptive window size classes](https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes) | Pencere genişliği/orientation/resizing durumuna göre responsive davranış ve test breakpoints'i tanımla. | 320dp/yüksek yazı bazı Android akışlarında test edildi; tablet, landscape, foldable ve çoklu pencere bütün ekran kabulü açık kalıyor. |
| [Material 3 in Compose](https://developer.android.com/develop/ui/compose/designsystems/material3) ve [Compose semantics](https://developer.android.com/develop/ui/compose/accessibility/semantics) | Rol tabanlı color scheme/type scale ve semantik rol/durum/eylem kullan. | M3 semantic tokenlar ve tema/kontrast testleri kullanılıyor. Harita node'unda erişilebilir önceki/sonraki istasyon custom action'ları var ve instrumentation testi anlamsal eylemleri doğruluyor; fiziksel TalkBack/VoiceOver testi açık. |
| [MapLibre Compose](https://maplibre.org/maplibre-compose/) ve [MapLibre offline packs](https://maplibre.org/maplibre-compose/offline/) | MapLibre KMP Compose'ta interaktif harita yüzeyi sağlar; offline tile kapsamı ayrı tile-pack özelliğidir. | Harita Android davranışı AVD'de doğrulandı; iOS/desktop/web runtime ve bölgesel çevrimdışı tile paketi kapsamı test edilmiş/sağlanmış değildir. |
| [OCPI resmi deposu](https://github.com/ocpi/ocpi) | Şarj ağı roaming'i; lokasyon, auth, işlem/CDR ve smart charging modülleri. | Repo en güncel yayın satırını OCPI 2.3.0 olarak gösteriyor; bu, Voltavia'nın uyumlu olduğu anlamına gelmez. Operatör sözleşmesi, sürüm ve capability matrisi seçilene kadar canlı başlatma/ödeme kapalı kalır. |

## Karar kayıtları

- Proje açıkça Material 3 özelleştirmesi istediği için Material 3 tema yaklaşımı korundu. Deneysel Material 3 Expressive ve Compose Styles API'leri alpha/deneysel oldukları için tabana alınmadı.
- Glass görünümü, arka plan/kart/kontrast hiyerarşisini bastırmayan seçilmiş yüzeylerde ve palet tercihi olarak uygulanıyor; her bileşeni yarı saydam yapmak hedef değil.
- Gerçek oturum, ödeme, canlı soket uygunluğu veya CPO rezervasyonu için yetkili servis yoksa demo verisi gerçekmiş gibi gösterilmiyor.
- İlk kurulumdaki Togg/%64 varsayılanı artık “örnek araç profili” olarak etiketlenir; profil kaydedilince kullanıcı verisi olarak gösterilir. Eski sürümlerde araç alanı kaydı varsa migration bunu yapılandırılmış profil sayar. Home oturum kartı da kesin olmayan “Aktif oturum yok” yerine “Oturum kaynağı bağlı değil” der.
- Yerel UI/UX Pro Max `search.py` betiği bu Windows hostta Python çalışma zamanı bulunmadığı için çalıştırılamadı; öneriler paket CSV ürün kataloğundan doğrudan incelendi.
- Haritadaki dairesel kümeler ve yakınlaştırma Android AVD'de gözlendi. MapLibre `SymbolLayer` sayısal rozet denemesi daireleri görünmez yaptığı için geri alındı; sayılı küme etiketi açık iştir.
- Ruflo rol dağılımı taslakları notlarda bulunuyor; depo bağlamını dış API'ye gönderecek çalıştırma auto-review tarafından reddedildi. Bu nedenle 8/50 ajan gerçekten çalıştırılmış gibi raporlanmıyor.

## Açık doğrulama kontrol listesi

- [ ] Erişilebilirlik ağacını TalkBack ile ana ve istasyon akışında doğrula.
- [x] Başsız Pixel 7 AVD UI testinde Ana Sayfa, Harita filtre paneli ve uzun ekranlarda dikey/yatay gesture/swipe doğrulandı; bu kullanıcı masaüstünü devralmadı.
- [x] Pixel 7 AVD'de harita marker/küme→seçici/detay, istasyon arama/filtre ve ana sayfa favori metriği doğrulandı. Operator kartı→operator detail→geri akışı da son 12/12 koşusunda geçti.
- [x] Profilde palet, açık/koyu mod, HEX accent ve yazı ölçeği UI/regresyon testlerinde değiştirildi; paletin gerçek canvas değişimi piksel karşılaştırmasıyla doğrulandı.
- [ ] iOS VoiceOver, gerçek iOS build/runtime ve harita fallback davranışını doğrula.
- [ ] 320dp genişlikte ve %200 yazı ölçeğinde tüm ana akış ekranlarının taşma/eylem erişimini kontrol et.
- [x] 8 tema × açık/koyu mod metin/yüzey kontrastı JVM testleriyle ölçülüyor ve eşik altında kalan renkler düzeltiliyor.
- [x] MapLibre kümelerinde sayı rozeti AVD ekran kanıtında ve küme seçme/zoom instrumentation akışında yer alıyor.
- [ ] Servis hata/boş/yavaş ağ durumlarında her ana ekranın yeniden deneme ve kullanıcı geri dönüşlerini tam turla doğrula.
