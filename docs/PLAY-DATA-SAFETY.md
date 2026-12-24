# Google Play Veri Güvenliği ve İzin Beyanı Matrisi (V2 — `2.0.0`, kod `3`)

Bu belge, Play Console'daki **Veri güvenliği (Data safety)**, **Gizlilik politikası**, **Hesap silme** ve **Erişilebilirlik servisi** formlarının V2 (`com.bagimliligim.app`, `2.0.0`, sürüm kodu `3`) gerçek davranışıyla %100 tutarlı biçimde doldurulması için hazırlanmıştır.

> **Önemli:** V1'e ait *"internet izni yok / hiçbir veri toplanmaz"* beyanı V2 için **geçersizdir**. V2 `INTERNET` izni, isteğe bağlı Google ile giriş ve isteğe bağlı arkadaş paylaşımı içerir.

## 1. Genel Veri Güvenliği Yanıtları

| Play Console Sorusu | V2 Yanıtı | Açıklama |
|---|---|---|
| Uygulama gerekli kullanıcı verisi türlerinden herhangi birini topluyor veya paylaşıyor mu? | **Evet (yalnızca isteğe bağlı)** | Çevrem özelliği kullanıldığında kimlik doğrulama ve kullanıcının elle seçip *Paylaş* ile gönderdiği sayısal özetler Supabase'e iletilir. Temel takip tamamen çevrimdışıdır. |
| Uygulama verileri üçüncü taraflarla reklam/analiz için paylaşıyor mu? | **Hayır** | Reklam ağı veya analiz SDK'sı yoktur. Arkadaş paylaşımı yalnızca kullanıcının karşılıklı kabul ettiği arkadaşlara ve kullanıcının açık seçimiyle yapılır. |
| Toplanan tüm veriler aktarım sırasında şifreleniyor mu? | **Evet** | Tüm bağlantılar HTTPS/TLS kullanır (`usesCleartextTraffic="false"`). |
| Kullanıcılar verilerinin silinmesini isteyebilir mi? | **Evet** | Uygulama içi: `Çevrem → Hesabımı sil → Hesabımı kalıcı sil` (anında, 0 gün ek saklama). Uygulama dışı URL: yayımlanacak `hesap-silme.html`. |
| Uygulama hesap oluşturmaya izin veriyor mu? | **Evet (isteğe bağlı Google ile giriş)** | Android Credential Manager üzerinden Google ID token + nonce doğrulaması. Uygulama hesapsız da tamamen çalışır. |

## 2. Veri Türleri Eşleme Tablosu

Tüm veri türleri **isteğe bağlıdır** (yalnızca kullanıcı Çevrem'de Google ile giriş yaptığında ve paylaşımı açıp *Paylaş* düğmesine bastığında toplanır):

| Kategori | Veri Türü | Toplanıyor mu? | Paylaşılıyor mu? (3. taraf reklam/analiz) | İsteğe bağlı mı? | Amaç |
|---|---|---|---|---|---|
| Kişisel bilgiler | **Ad** (kullanıcının Çevrem'de seçtiği görünen ad) | Evet (yalnızca Çevrem) | Hayır | Evet | Uygulama işlevselliği (arkadaş listesinde görünüm) |
| Kişisel bilgiler | **E-posta adresi** (Google OAuth `userinfo.email`) | Evet (yalnızca Google girişi) | Hayır | Evet | Hesap yönetimi / kimlik doğrulama |
| Kişisel bilgiler | **Kullanıcı kimlikleri** (`openid`, Supabase UUID, arkadaş kodu) | Evet (yalnızca Çevrem) | Hayır | Evet | Hesap yönetimi ve uygulama işlevselliği |
| Uygulama etkinliği / kullanıcı tarafından girilen veriler | **Diğer uygulama içi etkinlikler** (son 14 günlük kaydırma adedi, mesafe; sigara adedi, marka ve maliyet özetleri) | Evet (yalnızca opt-in + *Paylaş* sonrası) | Hayır | Evet | Uygulama işlevselliği (karşılıklı arkadaş karşılaştırması) |

**Toplanmayan / erişilmeyen veriler:** Konum, Rehber/Kişiler, SMS, Arama kaydı, Mikrofon, Kamera, Fotoğraflar/Videolar, Sağlık/Fitness tıbbi kayıtları, Ödeme/kart bilgileri, Reklam kimliği, Ham erişilebilirlik olayları, Ekran metinleri/mesajları/video içerikleri.

## 3. Erişilebilirlik Servisi Beyanı

Play Console → **Uygulama içeriği → Erişilebilirlik API'si**:

- `android:isAccessibilityTool`: **`false`** (yardımcı/engellilik aracı olarak ilan edilmez).
- **Görünür açıklama (Prominent Disclosure):** Uygulama ilk açılışta ve Ayarlar'dan erişilebilir `DisclosureSheet` sunar; onay kutusu işaretlenmeden servis etkinleştirilemez ve ayarlara yönlendirilmez.
- **Amaç:** Yalnızca Instagram Reels, TikTok ve YouTube Shorts akışlarındaki tam ekran dikey kaydırma geçişlerini tahmini olarak saymak, parmak mesafesini hesaplamak ve kullanıcının belirlediği günlük bütçede uyarı vermek.
- **Okunan/okunmayan veri:** Yalnızca kaydırma, sayfa seçimi, pencere değişimi olayları ve teknik öğe kimlikleri incelenir; uygulama geçişinde tamponu kaydetmek için paket adı geçici olarak kontrol edilir. Mesajlar, metinler, kullanıcı adları ve video içerikleri okunmaz, kaydedilmez veya sunucuya gönderilmez.
- **Eylem yapma:** `canPerformGestures="false"` — başka uygulamalarda tıklama veya kaydırma yapılmaz.

## 4. İzin Listesi (V2 Merged Manifest)

`:app:verifyPrivacyManifests` tarafından `debug`, `qa` ve `release` varyantlarının tamamında zorlanan izin listesi:

- `android.permission.INTERNET` (isteğe bağlı fiyat güncellemesi ve Çevrem)
- `android.permission.POST_NOTIFICATIONS` (isteğe bağlı %80 / %100 bütçe hatırlatması)
- `${applicationId}.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (AndroidX iç izin)

Transitif `USE_BIOMETRIC` ve `USE_FINGERPRINT` izinleri `tools:node="remove"` ile çıkarılmıştır.

## 5. Yasal Sayfaların Canlı HTTPS Yayını (Yayın Öncesi Kontrol)

Play Console **Gizlilik politikası** ve **Hesap silme URL'si** için `docs/legal/` sayfalarının canlı, herkese açık bir HTTPS adresinde yayımlanması gerekir (ör. GitHub Pages):

1. `docs/legal/index.html` ve `docs/legal/hesap-silme.html` içindeki `[DESTEK_EPOSTA_ADRESI]` yer tutucusunu Play Console geliştirici iletişim e-postasıyla değiştir.
2. Yalnızca kullanıcı onayından sonra ilgili dalı GitHub'a gönder ve GitHub Pages'te HTTPS ile yayımla (veya aynı iki dosyayı statik HTTPS barındırmada yayımla).
3. İki URL'nin giriş gerektirmeden `200 OK` döndüğünü ve Türkçe karakterlerin düzgün göründüğünü doğrula.
4. Play Console'a gir:
   - **Gizlilik politikası URL:** `https://<kullanici-veya-alan>/.../index.html`
   - **Hesap silme URL:** `https://<kullanici-veya-alan>/.../hesap-silme.html`
5. Veri güvenliği formunu yukarıdaki tabloya göre kaydet ve sürüm incelemesine göndermeden önce önizlemeyi kontrol et.
