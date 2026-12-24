# Bağımlılığım V2 (`2.0.0`, kod `3`) — Fiziksel Cihaz ve Çoklu Hesap Kabul Tutanağı

Bu tutanak, **S25 FE**, **2 gerçek arkadaş Google hesabı** ve **3. yetkisiz Google hesabı** ile kullanıcı tarafından elle yapılacak V2 kabul testi içindir. Bu maddeler bizzat çalıştırılıp işaretlenmeden V2 *"doğrulandı"* veya *"yayımlandı"* olarak raporlanmaz.

## Test Ortamı Bilgileri

- **Tarih / Saat:** `____-__-__ __:__`
- **Cihaz:** Samsung Galaxy S25 FE · Android / One UI sürümü: `____________`
- **Uygulama paketi / sürüm:** `com.bagimliligim.app` · `2.0.0` (kod `3`)
- **Kurulum kaynağı:** `[ ] Play dahili test` · `[ ] Bağlı imzalı APK` (SHA-256: `________________`)
- **Yüklü uygulama sürümleri:**
  - YouTube: `____________`
  - Instagram: `____________`
  - TikTok: `____________`
- **Test hesapları (yalnızca kod/rumuz yaz; e-posta veya token yazma):**
  - Hesap A (kendi cihazın): `____________`
  - Hesap B (arkadaş): `____________`
  - Hesap C (3. yetkisiz hesap): `____________`

---

## 1. Yükseltme ve Room `1→2` Veri Koruma

- [ ] V1 (`1.0.1`, kod `2`) üzerine güncelleme yapıldı (uygulama kaldırılmadan).
- [ ] V1'deki geçmiş kaydırma sayıları ve günlük bütçe ayarları eksiksiz korundu.
- [ ] Sigara ekranı açıldı; eski kayıtlar bozulmadı ve uygulama çökmeden çalıştı.

## 2. Erişilebilirlik Onayı ve Kısa Video Sayım Testi

- [ ] İlk açılışta `DisclosureSheet` göründü; onay kutusu işaretlenmeden ayarlara geçiş kapalı kaldı.
- [ ] "Şimdilik takip olmadan devam et" seçildiğinde takip başlamadı; Ayarlar'dan sonradan açıldı.
- [ ] **YouTube Shorts:** 20 yavaş ileri/geri geçiş → Beklenen: ~20 (ilk indeksli olay başlangıçtır). Gözlenen: `___`
- [ ] **YouTube Shorts (ret testleri):** 20 yorum kaydırması (`___`), normal ana sayfa (`___`), yatay hareket (`___`) → Yanlış sayım `0` olmalı.
- [ ] **Instagram Reels:** 20 yavaş ileri/geri geçiş → Gözlenen: `___`
- [ ] **Instagram Reels (ret testleri):** 20 yorum kaydırması (`___`), DM/sohbet (`___`), arama (`___`), yatay galeri (`___`) → Yanlış sayım `0` olmalı.
- [ ] **TikTok:** 20 yavaş ileri/geri geçiş → Gözlenen: `___`
- [ ] **TikTok (ret testleri):** 20 yorum kaydırması (`___`), mesajlar (`___`), yatay hareket (`___`) → Yanlış sayım `0` olmalı.

## 3. Toplu Kayıt ve Ana Ekran Bileşenleri (Widget)

- [ ] 9 kaydırmadan sonra uygulamadan çıkıp ana ekrana dönüldü / ekran kapatıldı: sayı kaydedildi ve widget güncellendi.
- [ ] 10. kaydırmada otomatik toplu kayıt tetiklendi.
- [ ] 4×2 ve 2×2 widget eklendi; **Instagram** adı iki boyutta da tam yazılıyor (kısaltılmıyor).
- [ ] İki widget boyutunda **Yenile** düğmesi, yeniden boyutlandırma ve dokunarak uygulamayı açma çalışıyor.

## 4. Sigara Harcaması, Sabit Hassasiyet ve Tarihsel Fiyat Kilidi

- [ ] Eski tarihli sigara kaydı (ör. 3 adet, belirli paket fiyatı) oluşturuldu; tutar doğru kuruş hassasiyetiyle göründü.
- [ ] Sonraki bir tarih için daha yüksek yeni paket fiyatı girildi → **önceki kaydın maliyeti değişmedi**.
- [ ] Kayıt **Geri al** çalışıyor ve **İçmedim** (sıfır tüketimli gün) kaydı ayrı davranıyor.
- [ ] Marka/seri araması ve özel marka ekleme çalışıyor.

## 5. İsteğe Bağlı Fiyat Güncelleme (Opt-in & Bayat Fiyat Koruması)

- [ ] Fiyat güncellemesi varsayılan olarak **kapalı**; kapalıyken yerel kayıt kesintisiz çalışıyor.
- [ ] Açık onay verilerek fiyat güncellemesi açıldığında kaynak adı ve kontrol tarihi görünüyor.
- [ ] 24 saatten eski veya ulaşılamayan ürün fiyatları karşılaştırmada **kullanılmıyor**; çevrimdışı/hata durumunda dürüst uyarı mesajı gösteriliyor.

## 6. Google ile Giriş ve Çevrem (A + B + Yetkisiz C)

- [ ] Çevrem ekranında Google girişi onay kutusu işaretlenmeden pasif; onaylanıp dokunulduğunda hesap seçici açılıyor.
- [ ] Hesap seçimini **İptal** etmek sessizce geri dönüyor, oturum açılmıyor.
- [ ] Hesap A ve Hesap B ile Google girişi başarılı; başlangıçta iki paylaşım seçeneği de **kapalı**.
- [ ] Hesap A'nın 12 haneli koduyla Hesap B istek gönderdi → kabul edilmeden önce iki taraf da karşı tarafın özetlerini göremiyor.
- [ ] Hesap A isteği kabul etti; **yalnızca** kullanıcının seçip *Paylaş* düğmesine bastığı özetler (son 14 gün) görünüyor. Seçilmeyen ölçüm gizli kalıyor.
- [ ] **Hesap C (3. yetkisiz hesap):** Hesap A ve B'nin verilerine erişemiyor.
- [ ] Marka filtresi ile Azalma / Harcama / Kaydırma sıralamaları tutarlı; eksik gün sıfır sayılmıyor.
- [ ] Hesap A bir paylaşım seçeneğini kapatıp kaydettiğinde ilgili sunucu özeti hemen silindi (Hesap B'de gizli oldu).
- [ ] **Engelleme:** Hesap A Hesap B'yi engellediğinde Hesap B'nin erişimi kesildi ve yeni istek gönderilemedi.
- [ ] **Çevrimdışı çıkış:** İnternet kapalıyken `Çıkış yap` yerel oturumu temizledi (sunucudaki verileri silmedi).
- [ ] **Kalıcı hesap silme:** `Çevrem → Hesabımı sil → Hesabımı kalıcı sil` çalıştırıldı; sunucu hesabı/bağlantıları/özetleri silindi, **cihazdaki yerel kayıtlar korundu**.

## 7. Dış Yayın Kapıları (Play Console / GitHub / Google Cloud)

- [x] GitHub Secrets'a `BAGIMLILIGIM_SERVICE_ROLE_KEY` eklendi ve `catalog.yml` zamanlaması aktif/başarılı (24 Aralık 2026 — run `51522055242`, `2026-12-24T05:56:42Z`, `BAGIMLILIGIM_CATALOG_ENABLED=true`).
- [x] `docs/legal/` sayfaları kişisel e-posta ifşa etmeden (Google Play Geliştirici İletişimi + GitHub Issues yönlendirmesiyle) canlı HTTPS URL'lerde yayımlandı ve `200 OK` doğrulandı (24 Aralık 2026): `https://emir-gemici.github.io/Bagimliligim/legal/` ve `https://emir-gemici.github.io/Bagimliligim/legal/hesap-silme.html`.
- [ ] Google Cloud OAuth marka doğrulaması / consent ekranı kontrol edildi.
- [ ] Play Console'da `docs/PLAY-DATA-SAFETY.md` doğrultusunda Gizlilik Politikası URL, Hesap Silme URL, Veri Güvenliği ve Erişilebilirlik beyanları güncellendi.
- [ ] Onay sonrası bağlı imzalı AAB (`scripts/build-connected-release-windows.ps1`) üretilip Play Console dahili test taslağına yüklendi ve 26 kişilik listeye açıldı.

## Sonuç ve Karar

- **Kabul sonucu:** `[ ] Geçti` · `[ ] Sorun bulundu (V2 beklet)`
- **Bulunan sorunlar / notlar:**

```text
(Varsa sürüm, ekran, yeniden üretim adımı ve gözlenen sayısal sonuçları buraya yaz.)
```
