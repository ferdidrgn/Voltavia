# Voltavia — Rakip, Ürün ve Teknik Analiz

**Araştırma tarihi:** 22 Kasım 2026  
**Kapsam:** Türkiye EV şarj istasyonu bulucu/roaming deneyimi; Compose Multiplatform ve Material 3 yönü.

## Ürün kararı

Voltavia; Türkiye'deki farklı operatörlerin istasyonlarını tek noktada keşfetme, kullanıcının aracına ve ihtiyacına uyan noktayı seçme, yolculuğa göre şarj durağı planlama ve entegrasyon bulunan ağlarda şarjı başlatma deneyimi sunar. İlk sürümde canlı doluluk, fiyat veya şarj başlatma kabiliyeti olmayan istasyonlarda bu durum açıkça gösterilir; mock veri gerçek veri gibi sunulmaz.

## Rakip araştırması

| Ürün | Gözlenen ürün güçlü yanları | Voltavia için çıkarım |
|---|---|---|
| [PlugShare](https://company.plugshare.com/plugshare.html) | Çok ülkeli ağ haritası, araç uyumlu filtreler, yorum/fotoğraf, PlugScore, navigasyon ve rota planı; katılımcı konumlarda uygulama içi ödeme | İstasyonun yalnızca varlığı değil, güvenilirliği ve kullanıcıya sağladığı bağlam gösterilmeli. |
| [Chargemap](https://play.google.com/store/apps/details?id=com.chargemap_beta.android) | Avrupa çapında kapsam, soket/güç/erişim/fiyat bilgisi, topluluk yorumları, araç profiline göre filtre, rota planı, RFID geçiş kartı ve desteklenen noktada uygulamadan şarj | Araca göre uyum ve rota üzerindeki hızlı şarj noktaları birincil karar girdileri olmalı. |
| [Electromaps](https://play.google.com/store/apps/details?id=com.enredats.electromaps) | Nokta/rota araması, konnektör ve güç filtresi, bağlı noktada canlı durum, topluluk içeriği, uyumlu ağda ödeme ve RFID; uyumsuz yerde hangi uygulamaya geçileceğini söyleme | Ağ entegrasyonu yoksa kullanıcıyı doğru operatör uygulamasına yönlendir; entegrasyon kapsamını istasyon seviyesinde belirt. |
| [ŞarjBul](https://play.google.com/store/apps/details?id=com.sarjbul.sarjbul) | Türkiye genelinde çok sayıda operatörü tek haritada toplama, EPDK verisi, desteklenen ağlarda canlı durum ve manuel doğrulanan fiyat iddiası | Yerel pazarın tek-harita ihtiyacı zaten karşılanıyor. Farkı veri tazeliği, kaynak/son güncelleme şeffaflığı, fiyat kıyaslama ve rota güveni oluşturmalı. |
| [Charz](https://play.google.com/store/apps/details?id=tr.com.charz) | Çok sayıda operatör, canlı harita/doluluk, rota planı ve fiyat karşılaştırma vaadi | Temel özellik listesi tek başına farklılaştırıcı değil. Verinin güven düzeyi ve bir sonraki doğru eylem açık olmalı. |
| [Şarj@TR / EPDK](https://sarjtr.epdk.gov.tr/) | Düzenleyici kurumun açık erişim platformu; kamuya açık açıklamalara göre lisanslı istasyon bilgisi ve durum/fiyat verisi için birincil kaynak | Lisanslı ağ ve istasyon envanterinde mümkün oldukça birincil/resmî veri tercih edilmeli; veri lisansı, API erişimi ve güncelleme koşulları ayrıca doğrulanmalı. |

### Pazar boşluğu / konumlandırma

Tek bir uygulamada ağları toplamak artık benzersiz bir öneri değildir. Voltavia'nın yönü şu dört niteliği birlikte sunmak olmalı:

1. **Karar desteği:** araç/soket uyumu, güç, fiyat, uygunluk, açık/kapalı durumu, olanak ve mesafeyi karşılaştırılabilir biçimde sun.
2. **Veri güveni:** her alanın kaynağını, son güncelleme zamanını ve canlı/mock/bilinmiyor durumunu ayır.
3. **Yolculuk bütünlüğü:** menzil ve hedefe varış rezerviyle rota üstünde şarj durağı öner; ağ entegrasyonu yoksa operatör uygulamasına güvenli geçiş sağla.
4. **Gerçek şarj akışı:** önce operatör sözleşmesi/API yetkisi; ardından OCPI/özel API üzerinden başlat/durdur, ücret ve makbuz. Yetki olmadan ödeme/şarj başlatma taklidi yapma.

## Açık kaynak proje incelemesi

Bu iki GitHub projesi kaynak/repository README düzeyinde incelendi; çalışma kopyası edinilip REA ile analiz edilmedi.

| Proje | Kamuya açık teknoloji/yapı | Alınan ders |
|---|---|---|
| [EVMap](https://github.com/ev-map/EVMap) | MIT lisanslı Android uygulaması; GoingElectric/Open Charge Map kaynakları, gelişmiş ve kaydedilebilir filtreler, favoriler, Google Maps/OSM backend seçenekleri, Android Auto ve Android Automotive varyantları. Repo README farklı FOSS/Google ve phone/automotive flavor'larını anlatıyor. | Kaynak sağlayıcılarını ve harita backend'ini adapter/feature flag arkasında tut. Araç içi deneyim telefon UI'sinden ayrı akış ve dağıtım hedefi olarak planlanmalı. |
| [EvoCharge-App](https://github.com/Aditya-gupta99/EvoCharge-App) | README; Kotlin Android uygulaması, Spring Boot backend, Google Maps, Ktor, Hilt, StateFlow/MVVM; harita/liste, yakın nokta önerisi, rezervasyon/ödeme ve profil akışları iddia ediyor. Repo örneği tek Android app olarak sunulmuş, KMP değil. | Ağ çağrısı ve ekran state'ini presentation'dan ayırmak için Ktor + StateFlow benzeri katmanları değerlendirebiliriz; rezervasyon/ödeme yalnız gerçek backend capability olduğunda açılmalı. |

Bu depolar, ürün içeriği ve yapı desenleri için referanstır; doğrudan kod/asset kopyalama veya güvenlik incelemesi yapılmamıştır. KMP hedefi için resmi Compose Multiplatform dokümantasyonu ayrıca esas alınır.

### EVMap APK erişim denemesi

F-Droid'in resmî ürün/sürüm sayfası EVMap `2.1.4 (280)` sürümünü 26 Ağustos 2026 tarihinde listeliyor; Android 6+, arm64/armeabi/x86/x86_64 ve F-Droid imzalı paket bildiriyor. APK sayfasındaki izin listesi foreground yaklaşık/kesin konum, ağ durumu ve erişimi, foreground location service, bildirim, boot completed ve wake lock içeriyor; ayrıca Android Auto/Automotive surface/template izinleri gösteriliyor. F-Droid sayfası Mapbox server bağımlılığını anti-feature olarak not ediyor. Bu, provider/permission ve otomotiv hedefleri için okunmuş mağaza metadatasıdır; APK binary analizi değildir. 137 MiB APK indirme bağlantısı bu browser ortamında `ERR_BLOCKED_BY_CLIENT` ile engellendi, dolayısıyla dosya alınmadı ve REA'ya verilemedi.

## Temel kullanıcı akışları

### İstasyondan şarja

`Konum/arama → araç uyumlu filtre → istasyon kartı → veri ve fiyat güveni → konnektör → operatör/uygulama içi başlatma → aktif oturum → özet/makbuz`

Şarj başlat düğmesi sadece operatör, istasyon ve soket için doğrulanmış entegrasyon varsa aktif olur. Aksi halde “Operatör uygulamasında aç” veya “Navigasyona git” sunulur.

### Yol planı

`Başlangıç/hedef + araç + mevcut batarya → menzil/rezerv ayarı → rota üzerindeki uyumlu noktalar → fiyat/süre/doluluk belirsizliğini dahil et → durak seç → harici navigasyon`

İlk dilimde rota optimizasyonu mock/plan olarak kalır. Gerçek ETA, batarya tahmini ve canlı trafik entegrasyonu daha sonraki iş kalemidir.

### Güvenli hata durumları

- Konum izni yok: şehir/ilçe aramasıyla devam et.
- Ağ yok: en son yerel istasyon paketini ve güncellik zamanını göster; şarj başlatmayı kapat.
- Durum/fiyat eski veya bilinmiyor: değeri tahmin edip kesinmiş gibi yazma; kaynak ve zamanla işaretle.
- İstasyon/operatör çelişkili veri gönderiyor: iki tarafı birleştirip yanıltıcı bir değer üretme; alanı doğrulanmamış işaretle.
- API erişimi yok: istasyon detayında operatör uygulamasına/navigasyona geçiş sun.

## KMP ve UI kararı

- İlk inceleme anında depo `lib/` altında Flutter uygulaması içeriyordu. Bu, tarihsel başlangıç durumudur; 24 Kasım 2026'da mobil istemci KMP-only olacak şekilde Flutter uygulaması ve platform shell'leri kaldırıldı. KMP güncel ve tek mobil uygulama yapısıdır.
- Ortak iş mantığı ve UI `commonMain` içinde, Android giriş noktası `androidMain`, iOS host bağlantısı `iosMain` içinde yer alır.
- Android/iOS ortak UI için Compose Multiplatform + Material 3; istasyon, rota, araç, profil ve ayarlar birbirinden ayrılabilir feature modüllerine taşınabilir.
- Tema sistemi cinsiyete kilitli değildir. Kullanıcı açık/koyu görünüm ve vurgu rengi seçebilir: deniz yeşili, gül/pembe, mor/menekşe, amber ve açık cam yüzey. Koyu pembe, koyu mor, deniz yeşili, amber ve açık cam kombinasyonları hazır paletler olarak verilebilir; ilerleyen aşamada renk seçici, vurgu tonu ve yüzey saydamlığı kullanıcı tercihine açılır.
- Glassmorphism yardımcı yüzeylerde kullanılır; harita, fiyat, müsaitlik, başlat/durdur ve form kontrollerinde kontrast, okunabilirlik ve dokunma hedefi önceliklidir.
- Önerilen alan ayrımı: `core/designsystem`, `core/model`, `core/network`, `core/database`, `core/location`, `feature/home`, `feature/stations`, `feature/route`, `feature/charging`, `feature/vehicle`, `feature/profile`.

Compose Multiplatform, Android/iOS arasında UI ve kod paylaşımı sağlar; resmi dokümantasyon M3 bileşenlerini ve Android/iOS için kararlı platform durumunu açıklıyor. KMP projesi gerçek iOS derlemesi için macOS/Xcode gerektirir.

### Legacy istasyon veri akışının araştırması ve KMP snapshot'ı

Flutter kodu kaldırılmadan önce yapılan salt okunur incelemede eski `StationRepository` akışının Overpass/OSM sorgusu, EPDK gateway isteği, GeoJSON/CSV fallback'i ve yerel cache kullandığı görüldü. Bu, eski uygulamanın çalışma zamanı akışıydı; artık repoda aktif Flutter kodu yok. KMP Android **statik snapshot** kullanıyor: 2.933 toplam feature içinden `HALKA_ACIK` olan 2.029 istasyon; soket türü/güç CSV'den istasyon numarasıyla eşleştiriliyor. Kaynak girdiler `data/stations/source/` altında korunur. Snapshot'ın kaynağa alınma tarihi bilinmiyor; canlı durum, tarife, mesafe veya şarj başlatma iddiası taşımıyor. GeoJSON'daki 904 `OZEL` kayıt atlanıyor. Eski gateway/cache/Overpass davranışları KMP'ye taşınmış değildir.

EPDK'nin resmi bilgilendirme sayfaları Şarj@TR'de halka açık istasyon/soket konumu, tip, güç, ödeme, anlık uygunluk ve fiyatların sunulduğunu; lisanslı istasyon listesi için standart veri değişim formatlarında okunabilir web servisleri ve kullanım kılavuzları bulunduğunu söylüyor. Resmî [Enerji Dönüşüm Piyasası Web Servisleri](https://www.epdk.gov.tr/Detay/Icerik/3-34680/enerji-donusum-piyasasi-web-servisleri) sayfası `https://apigateway.epdk.gov.tr/sarjIstasyonlari` REST servisini ve kullanım kılavuzlarını listeliyor. Yayımlanan [OpenAPI tanımı](https://apigateway.epdk.gov.tr/sarjIstasyonlari?swagger=) `GET /` ve JSON body örneğinde `lisansNo`, `sarjIstasyonuNo`, `markaAdi`, `yesilSarjIstasyonuMu`, `sarjIstasyonuAdi`, `hizmetSekli` alanlarını gösteriyor; response schema/examples ise boş. Bu nedenle endpoint'in alan dönüşümü, güncelliği ve istemci uyumu hâlâ kılavuz/runtime incelemesi istiyor. Kullanıcıya açık servis bilgisi ayrıca özel API erişim talebi gerekmediğini belirtiyor ([EPDK Enerji Dönüşümü SSS](https://www.epdk.gov.tr/Detay/Icerik/12-1040/enerji-donusum-dairesi)); bu, belirtilmeyen veri lisansı, çağrı sınırı veya kullanılabilirlik garantisi varsaymamızı sağlamaz. KMP üretim adapter'ı resmi kılavuz/yanıt doğrulandıktan sonra seçilmeli; eski istemci gateway isteğinin biçimi otomatik olarak taşınmamalı. Bu çalışma ortamında doğrudan endpoint isteği DNS çözümlemesinde başarısız olduğu için canlı yanıt yakalanmadı.

Overpass, önceki istemcide görülen ulusal sorgu/fallback yaklaşımıyla yüksek hacimli genel katalog için kullanılmamalı. [Overpass API kullanım bilgisi](https://wiki.openstreetmap.org/wiki/Overpass_API#Public_Overpass_API_instances) ve OSM atıf kuralları incelenerek bölgesel, kullanıcı isteğiyle yapılan zenginleştirme adayı olarak değerlendirilmeli. KMP statik EPDK snapshot'ını kaynak tazeliği ve canlı durum bilinmiyor açıklamasıyla kullanır.

## REA ile yerel APK incelemesi

REA, Flutter kaldırılmadan önce oluşturulmuş yerel Android debug APK'sını statik olarak inceledi. Bu geçmiş analiz artık mevcut bir build girdisine işaret etmez.

| Gözlem | Sonuç |
|---|---|
| SHA-256 | `069852e6b95a3e37a67a2ff54f996275771b8f76fff567af67e3c58b0f4cce69` |
| ZIP grafiği | 113 düğüm, 146 occurrence, 145 contains kenarı; kapsama envanter sınırında tam |
| Bileşenler | AndroidManifest, `classes.dex`–`classes5.dex`, `lib/x86_64/libflutter.so`, resources.arsc |
| Runtime ailesi | Flutter + Dalvik ART + native; APK mevcut Flutter projesiyle uyumlu |
| Kesin limit | REA grafiği DEX semantiğini çözmedi; JNI bağlantıları yalnızca yol temelli hipotez. APK çalıştırılmadı. Android bağlı cihaz listesi boştu. İmza bloğu ZIP merkezi dizin envanterinde görünmediğinden imza hakkında sonuç çıkarılamaz. |

### Benzer ürün APK sınırı

Bu çalışma oturumunda REA'ya girdi olarak yalnızca yerel Voltavia debug APK'sı sağlandı ve statik envanter/project projection yapıldı. Rakip APK'lardan yalnızca EVMap'in resmî F-Droid binary indirme sayfasına kadar erişildi; APK indirme engellendi. PlugShare, Chargemap, Electromaps, ŞarjBul ve Charz için binary elde edilmedi. Bu nedenle rakip özellik karşılaştırması yayımlanmış ürün açıklamalarına dayanır; rakip APK tersine mühendislik sonucu değildir. Mağaza açıklamalarındaki özellik iddiaları geliştirici tarafından doğrulanmalıdır. APK'lar yerel olarak edinilebilir olduğunda REA manifest/envanter, imza, izin ve runtime-projection incelemesi yapılabilir.

## Kaynaklar

- PlugShare ürün sayfası: https://company.plugshare.com/plugshare.html
- Chargemap Google Play: https://play.google.com/store/apps/details?id=com.chargemap_beta.android
- Electromaps Google Play: https://play.google.com/store/apps/details?id=com.enredats.electromaps
- ŞarjBul Google Play: https://play.google.com/store/apps/details?id=com.sarjbul.sarjbul
- Charz Google Play: https://play.google.com/store/apps/details?id=tr.com.charz
- EVMap (MIT, Android): https://github.com/ev-map/EVMap
- EVMap F-Droid sürüm/izin sayfası: https://f-droid.org/packages/net.vonforst.evmap/
- EvoCharge-App (Kotlin Android sample): https://github.com/Aditya-gupta99/EvoCharge-App
- Compose Multiplatform giriş: https://kotlinlang.org/docs/multiplatform/compose-multiplatform.html
- Compose Multiplatform uyumluluk/sürüm: https://kotlinlang.org/docs/multiplatform/compose-compatibility-and-versioning.html
- Compose Material 3 releases: https://developer.android.com/jetpack/androidx/releases/compose-material3
- Android Developers KMP: https://developer.android.com/kotlin/multiplatform
- Android Developers KMP setup: https://developer.android.com/kotlin/multiplatform/setup

## Sarj.dev — kaynak incelemesi ve REA mobil oturumu (23 Kasım 2026)

### Kaynak kod README/repo gözlemi

- [sarjdev/front-end](https://github.com/sarjdev/front-end) public `main` reposu; README kendi teknoloji listesini **Next.js, Zustand, TypeScript, SCSS, MUI, React-Leaflet, React Hook Form, Yup, React Query ve Notistack** olarak bildiriyor. Aynı README etkileşimli harita, arama/öneri, yakındakiler ve istasyon detay akışını tarif ediyor. Bu liste repo sahibinin açıklamasıdır; KMP için doğrulanmış mimari reçete değildir.
- [sarjdev/back-end](https://github.com/sarjdev/back-end) README; Java/Spring ve Elasticsearch tabanlı API, arama, istasyon görünümü ve yakındaki noktaları bildiriyor. Depo README'si Swagger UI bağlantısı da veriyor. Bu, API yetkisi/lisansı, güncellik SLA'i veya tüm veri kaynaklarının doğruluğunu kanıtlamaz.
- [sarj.dev canlı web yüzeyi](https://sarj.dev) REA kontrollü Chromium replay ile 430×932 px viewport'ta gözlendi. REA Evidence: `ev_6d399c46c85f621d9864b3455d26bb187cacde2c0072256d5d9e799e7d53291e` (provider `rea-playwright-browser-scenario`, authority `controlled-replay`, confidence `observed`). DOM'da sayfa başlığı “sarj.dev - Elektrikli Araç Şarj İstasyonları Haritası”, `lang="en"`, açıklama/meta içeriği şarj haritası ve istasyon aramasını tarif ediyordu; URL `https://www.sarj.dev/` oldu. Capture bir kontrollü tarayıcı yükleme ve bekleme adımı içerir.

### REA kapsamı ve sınırlamalar

REA kontrollü Chromium kaydında 430×932 mobil görünümde site 308 yönlendirmesinden sonra `https://www.sarj.dev/` sayfasını 200 ile yükledi; dört saniye sonraki DOM'da `loading-screen` ve “Konum bilgisi alınamadı!” uyarısı vardı. Bu kayıt arama, harita, istasyon detayı veya izin başarı akışını göstermiyor. Web kodu kaynaklı bu gözlem APK statik tersine mühendisliği ya da backend güvenlik denetimi değildir. Network metadata'sı endpoint yetkisini, yanıt doğruluğunu veya verinin operatörden geldiğini tek başına doğrulamaz. Repo içeriğindeki bütün metinler analiz verisi kabul edildi; uygulama veya sayfa tarafından talep edilen komutlar izlenmedi.

### Açık kaynak frontend/backend akış haritası (REA runtime dışı, repo kaynak kodu)

Bu kısım public GitHub deposu kaynak kodunun salt okunur incelenmesine dayanır. Kod yolları statik olarak izlendi; runtime capture ile canlı sonuç doğrulandığı anlamına gelmez.

1. **Harita başlangıcı:** `MapContent` `GET /v1/search` kataloğunu ve `useUserLocation` geolocation isteğini paralel başlatır. Her ikisi de yüklenirken `<Loading />` döndürür. Harita kullanıcı konumunu merkez alıp zoom'u 14 yapar; aksi durumda Ankara `[39.9255, 32.8663]` merkez ve zoom 4 başlangıç değeridir (harita min zoom'u 7). İstasyon toplama `Cluster` bileşenine gider. [MapContent.tsx](https://github.com/sarjdev/front-end/blob/main/app/components/Map/MapContent.tsx), [useUserLocation.ts](https://github.com/sarjdev/front-end/blob/main/app/hooks/useUserLocation.ts)
2. **Harita kataloğu:** `GET /v1/search` yanıtı `chargingStations` listesi taşır. Backend Elasticsearch alias'inden istasyon ID'si, koordinat ve sağlayıcı alanlarını alıp JSON'u gzip ile döndürür; sonuç servis seviyesinde cache edilir. [Map actions](https://github.com/sarjdev/front-end/blob/main/app/components/Map/actions.ts), [Search controller](https://github.com/sarjdev/back-end/blob/master/src/main/java/dev/sarj/sarjdev/controller/ChargingStationSearchController.java), [SearchServiceImpl](https://github.com/sarjdev/back-end/blob/master/src/main/java/dev/sarj/sarjdev/service/search/SearchServiceImpl.java)
3. **Arama önerisi:** React Query `enabled:false` sorgusu, yazılan metin debounce edildikten sonra `/v1/search/suggest?q=…&size=5` için manuel `refetch` edilir. Seçimde harita istasyon koordinatına zoom 17 ile uçar, arama kutusu ve öneriler temizlenir. [SearchBar.tsx](https://github.com/sarjdev/front-end/blob/main/app/components/Search/SearchBar.tsx), [Search actions](https://github.com/sarjdev/front-end/blob/main/app/components/Search/actions.ts)
4. **Yakındaki istasyon filtresi:** modal alt panel varsayılan olarak 10 km ve 10 sonuç seçer; alanlar sırasıyla 1–20 km ve 1–30 sonuçla sınırlıdır. Konum yoksa istek gönderilmez; varsa `/v1/search/nearest?latitude=…&longitude=…&distance=…&size=…` çağrılır ve sonuçlar Zustand store üzerinden haritaya aktarılır. [FilterForm.tsx](https://github.com/sarjdev/front-end/blob/main/app/components/Filter/FilterForm/FilterForm.tsx), [Filter actions](https://github.com/sarjdev/front-end/blob/main/app/components/Filter/FilterForm/actions.ts), [generalStore.ts](https://github.com/sarjdev/front-end/blob/main/app/stores/generalStore.ts)
5. **İstasyon detayı:** pin tıklaması `/v1/charging-stations/{id}/detail` çağırır; mobilde harita alttan açılan detay panelini, geniş ekranda popup'ı gösterir. Ayrıntıda istasyon uygunluğu, işletmeci, adres, telefon, yol tarifi/rezervasyon linkleri ve AC/DC soket accordion'ları bulunur. Soket alanları tip, numara, güç, fiyat ve adedi gösterir. [MarkerComponent.tsx](https://github.com/sarjdev/front-end/blob/main/app/components/Marker/MarkerComponent.tsx), [Marker actions](https://github.com/sarjdev/front-end/blob/main/app/components/Marker/actions.ts), [CustomPopup.tsx](https://github.com/sarjdev/front-end/blob/main/app/components/Marker/CustomPopup/CustomPopup.tsx), [Detail controller](https://github.com/sarjdev/back-end/blob/master/src/main/java/dev/sarj/sarjdev/controller/ChargingStationDetailController.java)
6. **Backend veri hazırlığı:** README backend'i Spring/Elasticsearch olarak tanımlar. Mevcut `EPDKElasticSearchIndexer` `providers/epdk/data.json` kaynağını Elasticsearch'e indeksler. Bu gözlem, uygulamanın bütün fiyat/uygunluk alanlarının anlık olduğu iddiasını kanıtlamaz; EPDK verisinin kaynak zamanı ve diğer provider indexer'larının güncelleme programı ayrıca doğrulanmadı. [EPDKElasticSearchIndexer.java](https://github.com/sarjdev/back-end/blob/master/src/main/java/dev/sarj/sarjdev/service/elasticsearch/indexer/template/provider/epdk/EPDKElasticSearchIndexer.java)

**Ürün dersi:** keşif akışı katalog → debounce öneri/konum tabanlı yakınlık → kimlikli detay olarak ayrılmalı. Geolocation map ekranının tek açılış kapısı olmamalı; izni reddeden kullanıcıya şehir aramasıyla devam seçeneği sunulmalı. Voltavia'da yükleme, hata ve boş durumları ayrı gösterip her alanın kaynak/tazelik bilgisini korumak gerekir. Sarj.dev repo'sundaki lisans GPL-3.0'dır; kod/asset kopyalama veya türetme yapılmadı.

### Voltavia için alınan somut dersler

1. **Harita ana giriş noktası:** harita, arama ve yakındakiler aynı keşif state'ini kullanmalı; filtre/arama değişince harita pini ve liste sonucu birlikte güncellenmeli.
2. **Katmanlı veri:** backend ve harita ayrı port/adaptör olarak tasarlanmalı; Leaflet/Google/OSM kararı KMP'nin ortak domain/use-case katmanına sızmamalı.
3. **UI ve asenkron veri ayrımı:** akış ekranı `Loading / Content / Empty / Error / Offline` durumlarını açık taşımalı; network isteğini composable içinde başlatmamalı.
4. **Arama/öneri:** debounce, iptal, loading ve sonuç yok durumları use case seviyesinde belirtilmeli; yerel şehir araması konum izninden bağımsız çalışmalı.
5. **Ürün kabiliyeti:** bu gözlem yalnız keşif ürününe kanıt verir. Rezervasyon, ödeme, şarj başlatma ve oturum izleme Voltavia'nın mevcut demo kabiliyeti değildir.

### KMP prototipinde uygulanan sınırlar

```mermaid
flowchart LR
  Home[Home / harita / istasyon listesi] --> Intent[StationDiscoveryAction]
  Intent --> Reducer[StationDiscoveryStateHolder + reducer]
  Reducer --> State[StateFlow<StationDiscoveryState>]
  State --> Discover[discoverStations use case]
  Home --> VehicleDomain[VehicleProfile core model]
  VehicleDomain --> RangeUseCase[estimateUsableRangeKm]
  Route --> RouteUseCase[estimateRouteEnergy]
  Discover --> Contract[StationCatalogRepository]
  Contract --> Demo[DemoStationCatalogRepository]
  App[Compose app host] --> Features[Map / Station / Route / Vehicle UI]
  Features --> VehicleDomain
  Features --> RangeUseCase
  Features --> RouteUseCase
  Features --> Settings[VoltaviaSettingsRepository]
  Settings --> Store[DataStore Preferences contract]
  Store --> Android[Android Okio file storage]
  Store --> IOS[iOS platform storage]
  Store --> Web[Wasm local storage]
```

Bu prototip tek Gradle uygulama modülünde kalıyor; feature/modül ayrıştırması sonraki mimari işi. Katalog `StationCatalogRepository` ile statik EPDK ve demo adapter'larına ayrılıyor. Araç profili `core/model` içinde; menzil ve rota enerji hesapları UI'dan bağımsız `core/domain` use case'lerinde. Android MapLibre/OpenFreeMap tabanı EPDK halka açık snapshot koordinatlarını kullanıyor; kaynak güncelleme zamanı bilinmiyor. iOS/Wasm Canvas fallback'leri şematiktir. Android/Wasm derlemesi doğrulandı; iOS runtime derlemesi bu Windows oturumunda doğrulanmadı.

### GitHub açık kaynak taraması

- [GitHub electric-vehicle-charging topic](https://github.com/topics/electric-vehicle-charging) çok farklı donanım, standart, backend ve uygulama türlerini bir arada listeliyor; konu etiketi proje kalitesi/ürün kabiliyeti garantisi değildir.
- [EVMap](https://github.com/ev-map/EVMap), Kotlin Android uygulaması olarak GoingElectric ve OpenChargeMap gibi topluluk veri tabanlarıyla istasyon keşfini hedefliyor. [charging-stations/Kotlin topic görünümü](https://github.com/topics/charging-stations?l=kotlin&o=desc&s=updated) EVMap'i yakın tarihli Kotlin örneği olarak gösteriyor.
- [Powerly Open EV Charge](https://github.com/powerly-ev/open-ev-charge-android-app) açık kaynak Android/Kotlin app olarak listeleniyor; [Powerly org](https://github.com/powerly-ev) ayrıca ayrı iOS uygulaması ve charging platform entegrasyonları sunuyor. Bu yaklaşım multi-platform UI paylaşımı değil, platforma özel istemciler olarak görünüyor.
- [Kotlin EV charging app sample](https://github.com/inesosoares6/electric-charging-app-kotlin) README; Firebase Auth/Firestore ve arama, QR/NFC/metin ile charger id, şarj modu/fiyat, işlem toplamı, çoklu araç ve geçmiş gereksinimlerini listeliyor. Bu bir öğrenci projesidir; üretim seviyesi kabul edilmemeli.

Araştırma sonucu: Voltavia için kopyalanacak UI veya kod değil, **map-first keşif, ortak filtre state'i, veri kaynağı adapter'ı, araç uyumu, güvenli charging capability gate'i ve açıklanabilir hata durumları** gereksinimdir. Lisans metnini (ör. GPL-3.0), attribution koşullarını ve upstream kod/asset kullanımını ayrı bir hukuk/teknik kararı olmadan koda taşımayın.

### KMP harita sağlayıcısı teknik kapısı

MapLibre Compose 0.20.0'un [resmî kurulum ve API rehberi](https://maplibre.org/maplibre-compose/getting-started/) Android runtime artifact'ini ve evolving API'yi belgeliyor; rehber Kotlin/Wasm için destek sunmuyor. KMP'de platform adapter sınırı kullanılır: Android'de MapLibre Compose + [OpenFreeMap Liberty](https://openfreemap.org/) taban haritası, iOS ve Wasm'da şematik Canvas fallback'i. Android istasyon noktaları EPDK statik snapshot'ından gelir; kaynak zamanı bilinmiyor ve canlı arama değildir. MapLibre Compose'un [GeoJSON clustering API'si](https://maplibre.org/maplibre-compose/api/lib/maplibre-compose/org.maplibre.compose.sources/-geo-json-options/index.html) düşük zoom seviyesinde çok sayıdaki pinin gruplanmasını destekler; Android başlangıç kamerası Türkiye geneline alınmış ve kümeler adet rozetiyle gösterilmiştir; cluster'a dokunma genişleme zoom'una animasyon yapar. [Konum rehberi](https://maplibre.org/maplibre-compose/location/) foreground izin akışı, konum state'i ve MapLibre konum katmanını belgeliyor; Android uygulaması coarse/fine izinlerini yalnız kullanıcının konum düğmesine bastıktan sonra ister, background permission istemez. İzinli konum bellekte kullanılır ve koordinatlarla WGS84 yaklaşık mesafe hesaplanır; konum/mesafe bilinmeyen istasyonlar unknown kalır. Bu akış yalnız Android interaktif harita adapter'ında bulunur. OpenFreeMap [atıf koşullarında](https://openfreemap.org/) OSM/OpenMapTiles kaynaklarının belirtilmesini istiyor; Android ekranda sağlayıcı ve kaynaklar görünür. OpenFreeMap SLA sunmadığından üretim kararı trafik, güvenilirlik ve tile koşulları izlenerek verilmelidir. Önceki istemcinin OSM harita uygulaması Flutter kaldırılmadan önce kaynak üzerinden incelenmiştir; bu kod artık aktif değildir.

### KMP-only mobil istemciye geçiş notları

- Flutter kaldırılmadan önceki salt okunur incelemede eski istasyon deposunun Overpass (OSM charging_station) ve EPDK gateway'ini paralel çağırdığı; EPDK yanıtı olmazsa GeoJSON/CSV'ye, uzaktan yanıt alınamazsa cache'e düşebildiği görüldü. Eski harita `flutter_map` ile OSM raster tile, uygulama User-Agent'ı ve © OpenStreetMap atfı kullanıyordu. Bu gözlemler tarihsel repo analizidir, aktif akış değildir.
- KMP `EpdkSnapshotStationCatalogRepository` yalnız paketli, statik GeoJSON/CSV snapshot'ını işler. Ham veri kaynak girdileri `data/stations/source/` altındadır. Üretim `StationCatalogRepository` için resmi response schema, alan provenansı, freshness ve cache politikası doğrulanmalıdır.
- Eski Flutter model incelemesinde fiyat alanı `0` sentinel'i ile eksik kalabiliyordu. Bu tarihsel bulgu KMP'de tekrarlanmamalı: KMP unknown değerleri `null`/unknown modeliyle taşır ve snapshot fiyat sağlamaz. OSM/EPDK parser varsayılanlarıyla kaynakça doğrulanmış konnektör/güç ayrılmalıdır.
- OSM'nin herkese açık standart tile sunucusu ticari SLA/harita arama API'si değildir. Üretim haritası seçmeden önce [OSMF tile kullanım politikası](https://operations.osmfoundation.org/policies/tiles/) ve arama gerekiyorsa [Nominatim kullanım politikası](https://operations.osmfoundation.org/policies/nominatim/) ürünün istek hacmi, caching, sabit User-Agent ve attribution şartlarıyla karşılaştırılmalı. KMP Android'de OpenFreeMap taban harita EPDK statik katalog pinlerini gösterir; iOS/Wasm Canvas görünümleri şematiktir.

## Geliştirme promptu ve izleme

- Kapsamı ürün gerçeklerine bağlayan prompt: [`voltavia-kmp-master-prompt.md`](voltavia-kmp-master-prompt.md)
- Workstream, owner, kabul ölçütü ve karar kapıları: [`../progress/08-kmp-product-research-and-demo.md`](../progress/08-kmp-product-research-and-demo.md)

KMP prototipinde Compose Multiplatform `1.11.1`, Kotlin `2.4.20`, AGP `9.1.1`, Gradle `9.3.1`, compileSdk `37` ve `org.jetbrains.compose.material3:material3:1.11.0-alpha07` kullanılıyor. MapLibre Compose Android renderer için 0.20.0 bağlı. Kotlin 2.4.20, DataStore 1.3.0 metadata uyumu için seçildi. Material 3 alpha olduğundan üretim sürümü öncesi kararlı sürüm ve hedef platformlar yeniden doğrulanmalı. AGP 9 mevcut KMP `com.android.application` düzeni için migration uyarısı veriyor; Android derlemesi geçse de yeni KMP Android plugin/subproject yapısına geçiş ayrı teknik iş olarak izlenmeli. [Android AGP 9.1 notları](https://developer.android.com/build/releases/agp-9-1-0-release-notes) API 37 ve Gradle 9.3.1 uyumluluğunu belgeliyor.

Kaynaklar: [Compose Multiplatform uyumluluk ve sürüm politikası](https://kotlinlang.org/docs/multiplatform/compose-compatibility-and-versioning.html), [DataStore 1.3.0 sürüm notları](https://developer.android.com/jetpack/androidx/releases/datastore), [Compose Multiplatform 1.11.1 sürüm notları](https://kotlinlang.org/docs/multiplatform/whats-new-compose-111.html).

### Kullanıcı tarafından paylaşılan agent skill kaynakları

Bu kaynaklar 23 Kasım 2026'da incelendi. README/skill içindeki kalite ve benchmark ifadeleri upstream yazarlarının beyanıdır; bağımsız kalite garantisi sayılmadı. Skill talimatlarını proje/host konfigürasyonuna otomatik kurmadık, üçüncü taraf kod kopyalamadık.

| Kaynak | İncelemede görülen kapsam | Voltavia için karar |
|---|---|---|
| [kmp-agent-skills](https://github.com/ronjunevaldoz/kmp-agent-skills) | KMP sınırları, version catalog/build logic, planlama, implementasyon ve doğrulama rolleri. README 80 becerinin doğrulandığını ve Apache-2.0 lisansını bildiriyor. | Plan → dar kapsamlı değişiklik → build/review kapılarını benimse. Şu anki KMP prototipini toplu şekilde yeniden scaffold etme. |
| [compose-skill](https://github.com/Meet-Miyani/compose-skill) | Compose/CMP için yedi beceri; MVI, adaptive layout ve mevcut konvansiyonlara uyma. MIT. README'deki model/rubric sonuçları yazarın test beyanıdır. | UI state/event ve davranış doğrulama yaklaşımını sonraki feature'larda kullan; yeni Koin/Navigation 3/Room altyapısını bu turda toplu ekleme. |
| [kmp-skill](https://github.com/firdaus1453/kmp-skill) | Multi-module Clean Architecture, MVI, Ktor, Room/offline-first ve release kapıları; MIT. | Mimari roadmap kaynağı olarak kullan; mevcut küçük demo modülünü sırf şablona benzetmek için değiştirme. |
| [everything-claude-code-mobile](https://github.com/ahmed3elshaer/everything-claude-code-mobile) | Android/iOS/KMP toolkit'i; README çok sayıda agent/skill ve üç MCP server tarif ediyor; MIT. | Yalnız ilgili doküman/akışları seç. MCP server ve host ayarlarını otomatik kurma; proje konfigürasyonu ve veri aktarımını ayrıca değerlendir. |
| [kmp-glassmorphism-skill](https://github.com/Aks-4125/kmp-glassmorphism-skill) | CMP glass theme/surface/card/button örnekleri; MIT. README'de tek commit ve sınırlı community etkinliği görülüyor. Bazı örnekleri glow, shimmer, gradient, pill button ve platform window transparency kullanıyor; Android/iOS desteğini partial olarak işaretliyor. | Kullanıcının istediği glass yönünü yalnız harita üzeri arama ve örnek/demo rozeti gibi içerikten ayrılması gereken noktalarda uygula. Glow, shimmer, gradient dolgu, transparan app window veya her yerde cam kartı kopyalama. Kontrast ve fallback zorunlu. |
| [AI UX Playground Material 3 becerisi](https://aiuxplayground.com/skills/material-3) | Üçüncü taraf skill; M3 theme tokens, adaptive layout ve erişilebilirlik başlıkları. | İlham/denetim listesi olarak gör. Uygulama kararı için [Android Developers — Material 3 in Compose](https://developer.android.com/develop/ui/compose/designsystems/material3) ve [Material Design](https://m3.material.io/) esas alınır. |
| [UI UX Pro Max](https://github.com/nextlevelbuilder/ui-ux-pro-max-skill) | Çoklu platform tasarım sistemi üretme ve öneri aracı; MIT olarak listeleniyor. | Alternatifleri ve tutarlılığı tartışmak için kullan; otomatik üretilen yönü marka/ürün gerçeklerinin yerine koyma. |
| [Emil Kowalski skills](https://github.com/emilkowalski/skills) ve Android animasyon rehberi | Hareket kararı, animasyon performansı ve Compose'ta animated state'i uygun draw/layout aşamasında okuma üzerine kaynaklar. | Önce gerçek etkileşim ihtiyacı. Animasyon eklendiğinde [Android Compose performans rehberi](https://developer.android.com/agents/skills/jetpack-compose/jetpack-compose-performance/references/animation) ile kontrol et; azaltılmış hareket seçeneğini koru. |
| [Microinteractions skill](https://www.claudemarketplace.net/skills/microinteractions) | Trigger, rules, feedback, loop/mode modeli; marketplace üçüncü taraf sunumu. | Kaydetme, filtre, izin ve yeniden deneme eylemlerinde görünür geri bildirim kontrolü olarak benimse; ayrı toolkit kurma. |
| [Glassmorphism Design System skill listing](https://mcpmarket.com/tools/skills/glassmorphism-design-system-1) | Sayfa tarayıcıdan açılamadı. | İncelenmiş ya da onaylanmış kabul etme; diğer KMP M3 kaynakları yeterli. |

**Kullanıcı düzeltmesine göre tasarım sonucu:** KMP uygulaması `HomeDashboardScreen` ile açılır; harita ayrı sekmede kalır. İlk kurulumda açık Glass Material 3 şeması seçilir, daha önce kaydedilmiş tema tercihleri korunur. Ana ekranda araç/batarya özeti, harita/rota eylemleri, favori sayısı ve açıkça örnek olarak işaretlenmiş bir istasyon gösterilir. Cam efekti yalnız harita üstündeki yüzen alanlarda kullanılır; tam ekran blur yoktur.

**Skill adoption notu:** Kullanıcının paylaştığı KMP/Compose/Material 3/glass/UX kaynakları ve yerel Impeccable craft-floor/native audit ilkeleri upstream paket kurulumu olmadan uygulanır: Home-first akış, ortak state/domain sınırı, Material semantik renkleri, 48dp hedefler, görünür yükleme/boş/hata/yeniden deneme, içerik kökeni, contrast-first seçici glass. Beceriler kalite garantisi değildir; host MCP/agent eklentileri veya çalıştırılabilir kod otomatik yüklenmez. Son UI, kullanıcının bilgisayar/AVD ekranı açılmadan kaynak ve derleme düzeyinde değerlendirildi.

