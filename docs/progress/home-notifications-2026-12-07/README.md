# Ana sayfa ve bildirim merkezi — 7 Aralık 2026

## Bu dilimde tamamlananlar

- Ana sayfa açılış sekmesi olarak kaldı; ana içerik `LazyColumn`, hızlı eylemler `LazyRow` ile kaydırılabilir.
- Fotoğraflı hero üst sağında kontrastlı bildirim ve harita kısayolları var.
- Harita, şarj arama, yol planı ve araç hızlı eylemleri dairesel, bağımsız tıklanabilir hedefler.
- Üst marka satırıyla çakışan gereksiz “Bağlan · Keşfet · Yola çık” bandı kaldırıldı.
- Bildirim merkezi katalog, yakındaki noktalar, favoriler ve rota durumlarını kaynak/boş/yükleniyor/hata ayrımıyla gösteriyor. Yakın araması yapılmadan `0` sonucu göstermiyor; yakın noktalar eylemi Harita'yı açıyor.
- Home ve bildirim eylemlerinden istasyon arama/favori, rota ve haritaya geçiş; filtre sıfırlama/kalıcılık ve Geri dönüş sekmesi eşleştirildi.
- Geçmiş ekranındaki “İstasyonları keşfet” eylemi artık temiz varsayılan filtreyle istasyon aramasını açıyor ve geri dönüşü Geçmiş sekmesine bağlıyor.
- Geçmiş ekranı, henüz olmayan operatör hesabı bağlantısını varmış gibi sunmuyor; veri kaynağı durumunu açıkça gösteriyor.
- Bildirim merkezindeki işlevsiz zil görseli, düğme izlenimi vermeyen “UYGULAMA İÇİ” durum etiketine çevrildi. Push teslimatı olmadığını açıklama belirtiyor.
- Onboarding adımı `rememberSaveable` ile yapılandırma değişiminde korunuyor.
- İngilizce Voltavia tasarım skill'ine kompakt hero çakışma kuralı ve çapraz ekran state/geri dönüş kabulü eklendi.

## Kanıt ve doğrulama

- Debug derlemesi: `:composeApp:assembleDebug` — başarılı.
- Son APK: `kmp/composeApp/build/outputs/apk/debug/composeApp-debug.apk`.
- REA APK statik incelemesi paket adını `com.ferdidrgn.voltavia.kmp`, sürümü `0.1.0` ve SHA-256 değerini `305015f16bf8fca4f088c82696206fd35cfbc48e8913ccde30f6906ebfb937c8` olarak doğruladı. APK imzası doğrulanmadı; statik analiz çalışma zamanı davranışını kanıtlamaz.
- Ana sayfa ve bildirim merkezi kareleri mevcut; bu son küçük akış/metin düzeltmelerinden önce kaydedildiler. ADB yeniden başlatmasında cihaz listesi boş olduğundan bu APK için yeni ekran karesi alınamadı.
- Bu dilimde test takımı çalıştırılmadı. Screenshot kanıtı gerçek emülatör karesidir; dinamik push bildirimi kanıtı değildir.

## Ruflo koordinasyonu

- 15 Voltavia rolü ve bu iş diliminin inceleme görevleri Ruflo'da kayıtlıdır; görev deposunda önceki işlerden bekleyen ve başarısız kayıtlar da bulunuyor.
- `voltavia_product_lead` için `agent_execute` denendi; yapılandırılmış LLM sağlayıcısı/API anahtarı olmadığı için reddedildi. 15 Ruflo ajanından yanıt alındığı iddia edilmiyor.
- Gerçek inceleme çıktıları bu dilimde üç yerel uzman alt ajanın salt-okunur Home, navigation ve feature-flow denetimleridir.
- Push sunucusu/teslimatı prototipe bağlı değildir; ekran yalnızca uygulama içi durum merkezidir.
