# Yazılım Gereksinim Belirtimi (SRS)
## Otopark Yönetim Sistemi

| | |
|---|---|
| **Ders** | YBS203 Nesneye Yönelik Programlama — Dönem Proje Ödevi |
| **Öğrenci** | Nurasıl Utepbergen |
| **Üniversite** | 29 Mayıs Üniversitesi |
| **Programlama dili** | Java 21+ (Java 25 ile test edildi) |
| **Sürüm / Tarih** | 1.0 — Aralık 2026 |

---

## İçindekiler
1. Giriş
2. Genel Tanım
3. Fonksiyonel Gereksinimler (FR)
4. Fonksiyonel Olmayan Gereksinimler (NFR)
5. Use Case Modeli
6. Nesneye Dayalı Analiz (Domain Modeli)
7. Tasarım: Mimari, OOP Kavramları ve Tasarım Kalıpları
8. Test Stratejisi ve İzlenebilirlik
9. Kurulum ve Çalıştırma

---

## 1. Giriş

### 1.1 Amaç
Bu doküman, çok katlı bir otoparkta araç giriş-çıkış, park yeri atama, ücretlendirme ve ödeme
işlemlerini yöneten **Otopark Yönetim Sistemi**'nin gereksinimlerini tanımlar. Doküman; geliştirici,
ders sorumlusu ve test eden kişiler için sistemin **ne yapması gerektiğini** (analiz) ve **nasıl
gerçekleştirildiğini** (tasarım) açıklar.

### 1.2 Kapsam
Sistem, otopark görevlisinin konsol arayüzü üzerinden:
- araç girişinde araca uygun boyutta boş yer atamasını ve bilet kesmesini,
- araç çıkışında park süresine ve seçilen tarifeye göre ücret hesaplamasını,
- nakit veya kredi kartı (harici POS cihazı) ile ödeme almasını,
- doluluk durumunu, işlem kayıtlarını ve gelir raporunu görmesini sağlar.

**Kapsam dışı:** plaka tanıma kamerası, bariyer donanımı, veritabanı kalıcılığı, web/mobil arayüz,
gerçek banka entegrasyonu (banka POS'u simülasyonla temsil edilmiştir).

### 1.3 Tanımlar ve Kısaltmalar

| Terim | Açıklama |
|---|---|
| Park yeri | Tek bir aracın park edebildiği alan. Boyutu KÜÇÜK, ORTA veya BÜYÜK olabilir. |
| Kat | Otoparkın, park yerlerini içeren katı. |
| Bilet | Araç girişinde oluşturulan; araç, park yeri ve giriş zamanını tutan kayıt. |
| Tarife | Ücret hesaplama yöntemi (Saatlik, Günlük, Abone). |
| Ek hizmet | Girişte talep edilen yıkama veya vale hizmeti. |
| FR / NFR | Fonksiyonel / Fonksiyonel olmayan gereksinim |
| UC | Use case (kullanım durumu) |
| UT / AT | Birim testi (Unit Test) / Kabul testi (Acceptance Test) |
| POS | Kredi kartı ödeme cihazı |

---

## 2. Genel Tanım

### 2.1 Müşterinin Tarifi
Şehir merkezinde iki katlı bir otopark işletilmektedir. Otoparka **motosiklet, otomobil ve kamyonet**
girebilir. Her katta küçük, orta ve büyük boyutlu park yerleri vardır. Motosiklet her yere sığar;
otomobil orta veya büyük yere; kamyonet yalnızca büyük yere park edebilir. Büyük yerlerin boşa
harcanmaması için araca her zaman **uygun olan en küçük** yer verilmelidir.

Araç girişinde görevli plakayı ve araç tipini girer, sürücü isterse **yıkama** veya **vale** hizmeti
talep eder. Sistem bir **bilet** keser. Çıkışta park süresine göre ücret hesaplanır: ilk 15 dakika
ücretsizdir; standart tarife saatlik 40 TL'dir (başlayan saat tam sayılır). Motosiklet %50,
kamyonet %150 oranında ücretlendirilir. Yönetici tarifeyi **günlük** (başlayan 24 saat için 300 TL)
veya **abone** (%50 indirimli) olarak değiştirebilir. Ödeme nakit ya da bankanın POS cihazıyla
alınır; ödeme reddedilirse araç çıkış yapamaz. Girişteki tabelada boş yer sayısı her işlemde
güncellenmeli, tüm işlemler kayıt altına alınmalıdır.

### 2.2 Aktörler

| Aktör | Açıklama |
|---|---|
| **Otopark Görevlisi** | Araç giriş/çıkış işlemlerini yapar, ödeme alır, doluluk ve araç sorgular. (Birincil aktör) |
| **Yönetici** | Tarifeyi değiştirir, işlem kayıtlarını ve gelir raporunu görüntüler. |
| **Banka POS Sistemi** | Kredi kartı ödemesini onaylayan/reddeden harici sistem. (İkincil aktör) |
| **Bilgi Tabelası** | Boş yer sayısını gösteren ekran; sistem tarafından otomatik güncellenir. |

### 2.3 Varsayımlar ve Kısıtlar
- Bir plaka aynı anda otoparkta yalnızca bir kez bulunabilir.
- Veriler bellekte tutulur; program kapanınca silinir (Repository arayüzü sayesinde ileride
  dosya/veritabanı eklenebilir).
- Zaman, test kolaylığı için uygulama içinde **simülasyon saati** ile ilerletilebilir.
- Banka POS cihazı 10.000 TL üzerindeki çekimleri reddeder (simülasyon kuralı).

---

## 3. Fonksiyonel Gereksinimler (FR)

| ID | Gereksinim | Öncelik |
|---|---|---|
| FR-01 | Görevli, plaka ve araç tipi (motosiklet/otomobil/kamyonet) girerek araç girişi yapabilmelidir. | Yüksek |
| FR-02 | Sistem araca, tüm katlar içinde **uygun en küçük boş** park yerini otomatik atamalıdır. | Yüksek |
| FR-03 | Girişte bilet (bilet no, araç, yer, giriş zamanı, ek hizmetler) oluşturulmalıdır. | Yüksek |
| FR-04 | Uygun boş yer yoksa giriş reddedilmeli ve kullanıcıya bildirilmelidir. | Yüksek |
| FR-05 | Otoparkta bulunan bir plaka ikinci kez giriş yapamamalıdır. | Orta |
| FR-06 | Çıkışta park süresi ve geçerli tarifeye göre ücret hesaplanmalıdır (ilk 15 dk ücretsiz). | Yüksek |
| FR-07 | Ücret araç tipine göre katsayı ile çarpılmalıdır (motosiklet 0,5 – otomobil 1,0 – kamyonet 1,5). | Yüksek |
| FR-08 | Yönetici tarifeyi çalışma zamanında Saatlik, Günlük veya Abone olarak değiştirebilmelidir. | Orta |
| FR-09 | Sürücü girişte yıkama ve/veya vale hizmeti isteyebilmeli; ücretleri park ücretine eklenmelidir. | Orta |
| FR-10 | Ödeme nakit veya kredi kartı (harici POS) ile alınabilmelidir. | Yüksek |
| FR-11 | Ödeme reddedilirse araç çıkışı yapılmamalı, bilet açık kalmalıdır. | Yüksek |
| FR-12 | Başarılı çıkışta park yeri boşaltılmalı ve fiş yazdırılmalıdır. | Yüksek |
| FR-13 | Her giriş/çıkışta bilgi tabelası boş yer sayısını otomatik güncellemelidir. | Orta |
| FR-14 | Tüm giriş/çıkış işlemleri zaman damgasıyla kayıt altına alınmalıdır. | Orta |
| FR-15 | Görevli, katlara göre doluluk durumunu ve plakaya göre araç bilgisini sorgulayabilmelidir. | Orta |
| FR-16 | Yönetici toplam gelir raporunu görüntüleyebilmelidir. | Düşük |

---

## 4. Fonksiyonel Olmayan Gereksinimler (NFR)

| ID | Tür | Gereksinim |
|---|---|---|
| NFR-01 | Performans | Giriş ve çıkış işlemleri normal koşullarda 1 saniyenin altında tamamlanmalıdır. |
| NFR-02 | Bütünlük | Aynı park yeri aynı anda iki araca verilememeli; kapanmış bilet tekrar kapatılamamalıdır. |
| NFR-03 | Güvenilirlik | Hatalı girişler (boş plaka, geçersiz seçim, negatif süre) programı çökertmemeli; anlaşılır hata mesajı verilmelidir. |
| NFR-04 | Kullanılabilirlik | Konsol menüsü numaralı ve sade olmalı; her işlemden sonra menüye dönülmelidir. |
| NFR-05 | Bakım yapılabilirlik | İş kuralları kullanıcı arayüzü kodundan (Main) ayrı paketlerde bulunmalıdır. |
| NFR-06 | Genişletilebilirlik | Yeni araç tipi, tarife, ek hizmet veya ödeme yöntemi mevcut sınıfları değiştirmeden yeni sınıf eklenerek desteklenebilmelidir (Open/Closed). |
| NFR-07 | Taşınabilirlik | Uygulama yalnızca JDK ile, harici kütüphane gerektirmeden derlenip çalışabilmelidir. |
| NFR-08 | Test edilebilirlik | Ücret hesaplama ve iş kuralları otomatik testlerle doğrulanabilmelidir. |

---

## 5. Use Case Modeli

Use case diyagramı için bkz. **[UML.md → 1. Use Case Diyagramı](UML.md#1-use-case-diyagramı)**.

| UC | Ad | Aktör | İlgili FR |
|---|---|---|---|
| UC-01 | Araç Girişi Yap | Görevli | FR-01..05, FR-09, FR-13, FR-14 |
| UC-02 | Araç Çıkışı Yap | Görevli | FR-06, FR-07, FR-11..14 |
| UC-03 | Ücret Hesapla *(UC-02 tarafından «include»)* | — | FR-06, FR-07, FR-09 |
| UC-04 | Ödeme Al *(UC-02 tarafından «include»)* | Görevli, Banka POS | FR-10, FR-11 |
| UC-05 | Ek Hizmet Seç *(UC-01'i «extend» eder)* | Görevli | FR-09 |
| UC-06 | Doluluk Durumunu Görüntüle | Görevli | FR-15 |
| UC-07 | Araç Sorgula | Görevli | FR-15 |
| UC-08 | Tarife Değiştir | Yönetici | FR-08 |
| UC-09 | Rapor Görüntüle | Yönetici | FR-14, FR-16 |

### 5.1 UC-01 — Araç Girişi Yap
- **Birincil aktör:** Otopark Görevlisi
- **Ön koşul:** Otopark açık; araç otoparkta değil.
- **Tetikleyici:** Araç giriş bariyerine gelir.
- **Ana akış:**
  1. Görevli plakayı ve araç tipini girer.
  2. Görevli (isteğe bağlı) ek hizmetleri seçer → *UC-05*.
  3. Sistem araç nesnesini oluşturur (Factory).
  4. Sistem katları sırayla dolaşır ve araca uygun en küçük boş yeri bulur.
  5. Sistem aracı yere park eder ve bilet keser.
  6. Sistem tabelayı ve işlem kaydını günceller (Observer).
  7. Sistem bilet numarasını ve park yerini gösterir.
- **Alternatif akışlar:**
  - 3a. Plaka boşsa → "Plaka boş olamaz" hatası, işlem iptal.
  - 4a. Uygun boş yer yoksa → `OtoparkDoluException`, "… için boş yer yok" mesajı.
  - 4b. Plaka zaten otoparktaysa → "… zaten otoparkta" hatası.
- **Son koşul:** Park yeri dolu, açık bilet depoda kayıtlı, boş yer sayısı bir azalmış.

### 5.2 UC-02 — Araç Çıkışı Yap
- **Birincil aktör:** Otopark Görevlisi; **ikincil:** Banka POS Sistemi
- **Ön koşul:** Aracın açık bileti var.
- **Ana akış:**
  1. Görevli plakayı girer.
  2. Sistem açık bileti bulur.
  3. Sistem ücreti hesaplar → *UC-03* (tarife + ek hizmetler).
  4. Sistem tutarı gösterir; görevli ödeme yöntemini seçer.
  5. Sistem ödemeyi alır → *UC-04*.
  6. Sistem bileti kapatır, park yerini boşaltır, bileti geçmişe taşır.
  7. Sistem tabelayı ve kaydı günceller, fişi yazdırır.
- **Alternatif akışlar:**
  - 2a. Plaka otoparkta değilse → `AracBulunamadiException`.
  - 3a. Süre ≤ 15 dk ise ücret 0 TL; ödeme adımı atlanır ("Ücretsiz").
  - 5a. POS ödemeyi reddederse → `OdemeBasarisizException`; araç otoparkta kalır, bilet açık kalır.
- **Son koşul:** Bilet kapalı, ücret kayıtlı, park yeri boş.

### 5.3 UC-08 — Tarife Değiştir
- **Aktör:** Yönetici
- **Ana akış:** Yönetici Saatlik/Günlük/Abone seçeneklerinden birini seçer; sistem ücret stratejisini
  değiştirir ve yeni tarifeyi gösterir. Sonraki tüm çıkışlar yeni tarife ile hesaplanır.
- **Alternatif:** Geçersiz seçim → hata mesajı, tarife değişmez.

---

## 6. Nesneye Dayalı Analiz (Domain Modeli)

Müşteri tarifindeki isimlerden **sınıflar**, fiillerden **metotlar**, sıfat/özelliklerden
**nitelikler** çıkarılmıştır:

| Kavram (tariften) | Sınıf | Önemli nitelikler | Önemli davranışlar |
|---|---|---|---|
| Araç (motosiklet, otomobil, kamyonet) | `Arac` (abstract) → `Motosiklet`, `Otomobil`, `Kamyonet` | plaka | `gerekenYerBoyutu()`, `ucretKatsayisi()` |
| Kat | `Kat` | numara, park yerleri | `uygunYerBul()`, `bosYerSayisi()` |
| Park yeri | `ParkYeri` | kod, boyut, araç | `uygunMu()`, `aracPark()`, `bosalt()` |
| Bilet | `Bilet` | no, giriş/çıkış zamanı, ücret, ek hizmetler | `sure()`, `kapat()` |
| Tarife | `UcretStratejisi` (interface) | — | `hesapla()` |
| Ödeme | `OdemeYontemi` (interface) | — | `ode()` |
| Otopark | `Otopark` | ad, katlar, tarife | `aracGirisi()`, `cikisTamamla()` |
| Tabela, kayıt defteri | `BilgiEkrani`, `IslemKaydedici` | — | `aracGirdi()`, `aracCikti()` |

**İlişkiler ve çokluklar:**
- Otopark 1 — * Kat (composition), Kat 1 — * ParkYeri (composition)
- ParkYeri 0..1 — 0..1 Arac (o an park eden araç)
- Bilet * — 1 Arac, Bilet * — 1 ParkYeri (bir yerin zaman içinde birçok bileti olabilir)

Sınıf diyagramı: **[UML.md → 2. Sınıf Diyagramı](UML.md#2-sınıf-diyagramı)**.

---

## 7. Tasarım

### 7.1 Katmanlı Mimari ve Paketler
Ders 12. haftada anlatılan katmanlı yaklaşım kullanılmıştır. Bağımlılık yönü yukarıdan aşağıya doğrudur;
iş kuralları arayüz kodundan bağımsızdır (NFR-05).

| Katman | Paket | Sınıflar |
|---|---|---|
| Sunum (UI) | `otopark` | `Main` (konsol menüsü) |
| Uygulama / Servis | `otopark.servis` | `OtoparkFacade`, `Otopark` |
| Domain | `otopark.model` | `Arac`, `Motosiklet`, `Otomobil`, `Kamyonet`, `Kat`, `ParkYeri`, `Bilet`, enum'lar |
| Domain politikaları | `otopark.ucret`, `otopark.fabrika` | Ücret stratejileri ve dekoratörleri, `AracFabrikasi` |
| Altyapı | `otopark.depo`, `otopark.odeme`, `otopark.gozlemci` | `BellekBiletDeposu`, `PosAdapter`, `HariciPosCihazi`, `BilgiEkrani` … |
| Hata yönetimi | `otopark.istisna` | `OtoparkDoluException`, `AracBulunamadiException`, `OdemeBasarisizException` |

Paket diyagramı: **[UML.md → 5. Paket Diyagramı](UML.md#5-paket-diyagramı-katmanlı-mimari)**.

### 7.2 Kullanılan OOP Kavramları

| Kavram (Hafta) | Projedeki karşılığı |
|---|---|
| Sınıf ve nesne (1–3) | Tüm domain sınıfları; `new Kat(...)`, `new Bilet(...)` |
| **Kapsülleme** (4) | Tüm alanlar `private`; `ParkYeri` durumu yalnızca `aracPark()` / `bosalt()` ile değişir. `Bilet.kapat()` geçersiz durumları reddeder. Koleksiyonlar dışarıya `unmodifiableList` ile verilir. |
| **Kalıtım** (5) | `Motosiklet`, `Otomobil`, `Kamyonet` → `Arac`; `YikamaHizmeti`, `ValeHizmeti` → `UcretDecorator`; istisnalar → `Exception` |
| **Çok biçimlilik** (6) | `arac.ucretKatsayisi()` ve `arac.gerekenYerBoyutu()` çalışma zamanında alt sınıfa göre farklı çalışır (method overriding). `UcretStratejisi` ve `OdemeYontemi` referansları farklı nesneleri tutar. |
| **Soyutlama** (7) | `abstract class Arac`, `abstract class UcretDecorator` |
| **Arayüz (Interface)** (8) | `UcretStratejisi`, `OdemeYontemi`, `OtoparkGozlemcisi`, `BiletDeposu`, `Iterable<ParkYeri>` |
| **Hata yönetimi** (9) | Kendi checked istisna sınıflarımız; kurucuda parametre doğrulama (`IllegalArgumentException`); `try/catch` ile menünün çökmemesi |
| Enum | `AracTipi`, `YerBoyutu`, `EkHizmet` |
| Composition | `Otopark` ◆ `Kat` ◆ `ParkYeri`; `AboneUcretStratejisi` içinde `SaatlikUcretStratejisi` |

### 7.3 Kullanılan Tasarım Kalıpları (Design Patterns)

| Kalıp | Tür | Sınıflar | Hangi problemi çözüyor? |
|---|---|---|---|
| **Singleton** | Oluşturucu | `Otopark.getInstance()` | Sistemde tek bir otopark nesnesi olmalı; tüm ekranlar aynı doluluk bilgisini görmeli. `private` kurucu + `synchronized getInstance()`. |
| **Factory** | Oluşturucu | `AracFabrikasi.olustur(tip, plaka)` | Arayüz katmanı hangi somut araç sınıfının üretileceğini bilmez; yeni araç tipi tek noktadan eklenir. |
| **Strategy** | Davranışsal | `UcretStratejisi` ← `Saatlik`, `Gunluk`, `Abone` | Ücret algoritması çalışma zamanında değişebilmeli (FR-08). `Otopark` *Context* rolündedir. Yeni tarife = yeni sınıf (OCP). |
| **Decorator** | Yapısal | `UcretDecorator` ← `YikamaHizmeti`, `ValeHizmeti` | Ek hizmetler herhangi bir tarifenin üzerine, alt sınıf patlaması olmadan eklenir: `new ValeHizmeti(new YikamaHizmeti(new Saatlik()))`. |
| **Observer** | Davranışsal | `OtoparkGozlemcisi` ← `BilgiEkrani`, `IslemKaydedici` | Giriş/çıkışta tabela ve kayıt otomatik güncellenir; `Otopark` gözlemcilerin somut sınıfını bilmez (FR-13, FR-14). |
| **Adapter** | Yapısal | `PosAdapter` → `HariciPosCihazi` | Bankanın POS kütüphanesi kuruş ister ve sayısal kod döndürür; kodunu değiştiremeyiz. Adapter onu sistemin `OdemeYontemi` arayüzüne uyarlar. |
| **Facade** | Yapısal | `OtoparkFacade` | Giriş/çıkış; fabrika, otopark, ücret, ödeme ve depo alt sistemlerini kullanır. Arayüz yalnızca `aracGirisi()` / `aracCikisi()` çağırır. |
| **Repository** | (Ders 12) | `BiletDeposu` ← `BellekBiletDeposu` | Biletlerin nerede saklandığı iş mantığından gizlenir; ileride veritabanı eklenebilir (DIP). |
| **Iterator** | Davranışsal | `Kat implements Iterable<ParkYeri>` | Katın iç listesi gizlenir; `for (ParkYeri y : kat)` ile dolaşılır. |

### 7.4 SOLID Prensiplerine Uyum

| İlke | Projedeki karşılığı |
|---|---|
| **S** — Single Responsibility | Ücret hesabı `ucret` paketinde, ödeme `odeme` paketinde, saklama `depo` paketinde, ekran çıktısı `Main`'de. `Bilet` ücreti hesaplamaz, yalnızca saklar. |
| **O** — Open/Closed | Yeni tarife, ek hizmet, ödeme yöntemi veya gözlemci → yeni sınıf; mevcut kod değişmez. |
| **L** — Liskov Substitution | Her `Arac` alt sınıfı, `Arac` beklenen her yerde (ücret, yer atama) sorunsuz kullanılır. |
| **I** — Interface Segregation | Küçük, amaca yönelik arayüzler: `OdemeYontemi` (2 metot), `UcretStratejisi` (2 metot), `OtoparkGozlemcisi` (2 metot). |
| **D** — Dependency Inversion | `Otopark` somut `BellekBiletDeposu`'na değil `BiletDeposu` arayüzüne; `OtoparkFacade` somut ödeme sınıfına değil `OdemeYontemi`'ne bağlıdır. |

### 7.5 Davranış Tasarımı
- Araç girişi sequence diyagramı: **[UML.md → 3.1](UML.md#31-araç-girişi-uc-01)**
- Araç çıkışı sequence diyagramı: **[UML.md → 3.2](UML.md#32-araç-çıkışı-uc-02)**
- Park yeri ve bilet durum diyagramları: **[UML.md → 4](UML.md#4-durum-state-diyagramları)**

### 7.6 Ücret Hesaplama Kuralları (özet)

| Tarife | Kural | Örnek (otomobil) |
|---|---|---|
| Saatlik | İlk 15 dk ücretsiz; sonra başlayan her saat 40 TL × katsayı | 2 sa 30 dk → 3 × 40 = **120 TL** |
| Günlük | Başlayan her 24 saat 300 TL × katsayı | 25 saat → 2 × 300 = **600 TL** |
| Abone | Saatlik ücretin %50'si | 2 saat → 80 / 2 = **40 TL** |
| + Yıkama | +150 TL × katsayı | |
| + Vale | +100 TL (sabit) | |

---

## 8. Test Stratejisi ve İzlenebilirlik

Testler `test/otopark/OtoparkTestleri.java` dosyasındadır ve harici kütüphane gerektirmez.
Son çalıştırma sonucu: **22 test geçti, 0 kaldı.**

### 8.1 Birim Testleri (UT)
| ID | Test |
|---|---|
| UT-01 | Factory doğru alt sınıfı üretir |
| UT-02 | Boş plaka reddedilir |
| UT-03 | Plaka büyük harfe çevrilir |
| UT-04 | Kamyonet orta yere sığmaz, motosiklet büyük yere sığar |
| UT-05 | Kat uygun en küçük yeri seçer |
| UT-06 | Saatlik: ilk 15 dk ücretsiz |
| UT-07 | Saatlik: başlayan saat yukarı yuvarlanır |
| UT-08 | Araç tipi katsayısı (polimorfizm) |
| UT-09 | Günlük: 25 saat = 2 gün |
| UT-10 | Abone: %50 indirim |
| UT-11 | Decorator: yıkama + vale eklenir |
| UT-12 | Adapter: TL kuruşa çevrilir ve onaylanır |
| UT-13 | Adapter: limit üstü çekim reddedilir |
| UT-14 | Kapalı bilet tekrar kapatılamaz |
| UT-15 | Singleton: hep aynı nesne döner |

### 8.2 Kabul Testleri (AT) — Facade üzerinden uçtan uca
| ID | Test |
|---|---|
| AT-01 | Araç girişi bilet keser ve yeri doldurur |
| AT-02 | Aynı plaka ikinci kez giremez |
| AT-03 | Uygun yer yoksa `OtoparkDoluException` |
| AT-04 | Çıkışta ücret hesaplanır, ödeme alınır, yer boşalır |
| AT-05 | Otoparkta olmayan plaka için `AracBulunamadiException` |
| AT-06 | Ödeme reddedilirse araç otoparkta kalır |
| AT-07 | Gelir raporu kapanan biletlerin toplamıdır |

### 8.3 İzlenebilirlik Matrisi (Gereksinim → Use Case → Tasarım → Test)

| Gereksinim | Use Case | Tasarım öğesi | Test |
|---|---|---|---|
| FR-01 Araç girişi | UC-01 | `OtoparkFacade.aracGirisi()`, `AracFabrikasi` | AT-01, UT-01, UT-02 |
| FR-02 En küçük uygun yer | UC-01 | `Kat.uygunYerBul()`, `ParkYeri.uygunMu()` | UT-04, UT-05 |
| FR-03 Bilet | UC-01 | `Bilet` | AT-01 |
| FR-04 Otopark dolu | UC-01 | `OtoparkDoluException` | AT-03 |
| FR-05 Tekrar giriş yok | UC-01 | `Otopark.aracGirisi()`, `BiletDeposu` | AT-02 |
| FR-06 Ücret hesaplama | UC-03 | `UcretStratejisi`, `SaatlikUcretStratejisi` | UT-06, UT-07, AT-04 |
| FR-07 Araç katsayısı | UC-03 | `Arac.ucretKatsayisi()` (polimorfizm) | UT-08 |
| FR-08 Tarife değiştirme | UC-08 | Strategy: `Otopark.ucretStratejisiDegistir()` | UT-09, UT-10 |
| FR-09 Ek hizmet | UC-05 | Decorator: `YikamaHizmeti`, `ValeHizmeti` | UT-11 |
| FR-10 Ödeme | UC-04 | Adapter: `PosAdapter`, `NakitOdeme` | UT-12, AT-04 |
| FR-11 Ödeme reddi | UC-04 | `OdemeBasarisizException` | UT-13, AT-06 |
| FR-12 Yer boşaltma, fiş | UC-02 | `Otopark.cikisTamamla()` | AT-04 |
| FR-13 Tabela | UC-01, UC-02 | Observer: `BilgiEkrani` | (demo çıktısı) |
| FR-14 İşlem kaydı | UC-09 | Observer: `IslemKaydedici` | (demo çıktısı) |
| FR-15 Sorgular | UC-06, UC-07 | `Kat` (Iterator), `Otopark.aktifBilet()` | AT-05 |
| FR-16 Gelir raporu | UC-09 | `Otopark.toplamGelir()`, Repository | AT-07 |
| NFR-02 Bütünlük | — | `ParkYeri.aracPark()`, `Bilet.kapat()` | UT-14 |

---

## 9. Kurulum ve Çalıştırma

Gereksinim: JDK 21 veya üzeri. Komutlar `OtoparkProjesi` klasöründe çalıştırılır.

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src, test).FullName
```

```powershell
java -cp out otopark.Main
```

```powershell
java -cp out otopark.Main --demo
```

```powershell
java -cp out otopark.OtoparkTestleri
```
