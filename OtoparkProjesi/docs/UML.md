# Otopark Yönetim Sistemi — UML Tasarım Diyagramları

Diyagramlar **Mermaid** (UML notasyonu) ile yazılmıştır. GitHub ve VS Code Markdown önizlemesi
bunları doğrudan çizer. Çevrimdışı görüntülemek, PDF olarak yazdırmak veya resim almak için
`UML.html` dosyasını tarayıcıda açın.

İçerik:
1. Use Case Diyagramı
2. Sınıf Diyagramı (tam) + Tasarım Kalıpları Görünümü
3. Sequence Diyagramları (Araç Girişi, Araç Çıkışı)
4. Durum (State) Diyagramları
5. Paket Diyagramı (Katmanlı Mimari)
6. Aktivite Diyagramı (Araç Çıkışı)

---

## 1. Use Case Diyagramı

```mermaid
flowchart LR
    gorevli(["👤 Otopark Görevlisi"])
    yonetici(["👤 Yönetici"])
    pos(["🖥️ Banka POS Sistemi"])

    subgraph SISTEM["Otopark Yönetim Sistemi"]
        direction TB
        UC1(["UC-01<br/>Araç Girişi Yap"])
        UC5(["UC-05<br/>Ek Hizmet Seç"])
        UC2(["UC-02<br/>Araç Çıkışı Yap"])
        UC3(["UC-03<br/>Ücret Hesapla"])
        UC4(["UC-04<br/>Ödeme Al"])
        UC6(["UC-06<br/>Doluluk Görüntüle"])
        UC7(["UC-07<br/>Araç Sorgula"])
        UC8(["UC-08<br/>Tarife Değiştir"])
        UC9(["UC-09<br/>Rapor Görüntüle"])
    end

    gorevli --- UC1
    gorevli --- UC2
    gorevli --- UC6
    gorevli --- UC7
    yonetici --- UC8
    yonetici --- UC9
    UC4 --- pos

    UC5 -. "«extend»" .-> UC1
    UC2 -. "«include»" .-> UC3
    UC2 -. "«include»" .-> UC4
```

> Yönetici, görevlinin yapabildiği her şeyi de yapabilir (aktör genelleştirmesi: Yönetici → Görevli).

---

## 2. Sınıf Diyagramı

```mermaid
classDiagram
    direction TB

    %% ---------- Domain ----------
    class Arac {
        <<abstract>>
        -String plaka
        #Arac(String plaka)
        +getPlaka() String
        +getTip()* AracTipi
        +gerekenYerBoyutu()* YerBoyutu
        +ucretKatsayisi()* double
    }
    class Motosiklet {
        +getTip() AracTipi
        +gerekenYerBoyutu() YerBoyutu
        +ucretKatsayisi() double
    }
    class Otomobil {
        +getTip() AracTipi
        +gerekenYerBoyutu() YerBoyutu
        +ucretKatsayisi() double
    }
    class Kamyonet {
        +getTip() AracTipi
        +gerekenYerBoyutu() YerBoyutu
        +ucretKatsayisi() double
    }
    Arac <|-- Motosiklet
    Arac <|-- Otomobil
    Arac <|-- Kamyonet

    class AracTipi {
        <<enumeration>>
        MOTOSIKLET
        OTOMOBIL
        KAMYONET
    }
    class YerBoyutu {
        <<enumeration>>
        KUCUK
        ORTA
        BUYUK
    }
    class EkHizmet {
        <<enumeration>>
        YIKAMA
        VALE
    }

    class ParkYeri {
        -String kod
        -YerBoyutu boyut
        -Arac arac
        +bosMu() boolean
        +uygunMu(Arac a) boolean
        +aracPark(Arac a) void
        +bosalt() Arac
    }
    class Kat {
        -int numara
        -List~ParkYeri~ yerler
        +uygunYerBul(Arac a) Optional~ParkYeri~
        +bosYerSayisi() long
        +iterator() Iterator~ParkYeri~
    }
    class Bilet {
        -int biletNo
        -LocalDateTime girisZamani
        -LocalDateTime cikisZamani
        -double ucret
        -Set~EkHizmet~ ekHizmetler
        +sure(LocalDateTime an) Duration
        +kapat(LocalDateTime cikis, double ucret) void
        +acikMi() boolean
    }
    Kat "1" *-- "*" ParkYeri
    ParkYeri "0..1" o-- "0..1" Arac : park eden
    Bilet "*" --> "1" Arac
    Bilet "*" --> "1" ParkYeri
    Bilet --> EkHizmet
    ParkYeri --> YerBoyutu
    Arac ..> AracTipi

    %% ---------- Servis ----------
    class Otopark {
        <<Singleton>>
        -Otopark instance$
        -List~Kat~ katlar
        -List~OtoparkGozlemcisi~ gozlemciler
        -BiletDeposu depo
        -UcretStratejisi ucretStratejisi
        -Otopark(String ad, BiletDeposu depo)
        +getInstance()$ Otopark
        +aracGirisi(Arac, Set~EkHizmet~, LocalDateTime) Bilet
        +aktifBilet(String plaka) Bilet
        +ucretHesapla(Bilet, LocalDateTime) double
        +cikisTamamla(Bilet, LocalDateTime, double) void
        +ucretStratejisiDegistir(UcretStratejisi) void
        +gozlemciEkle(OtoparkGozlemcisi) void
        +toplamBosYer() long
        +toplamGelir() double
    }
    class OtoparkFacade {
        <<Facade>>
        -Otopark otopark
        +aracGirisi(String plaka, AracTipi tip, Set~EkHizmet~, LocalDateTime) Bilet
        +aracCikisi(String plaka, OdemeYontemi odeme, LocalDateTime) Bilet
        +ucretSorgula(String plaka, LocalDateTime) double
    }
    class AracFabrikasi {
        <<Factory>>
        +olustur(AracTipi tip, String plaka)$ Arac
    }
    Otopark "1" *-- "*" Kat
    OtoparkFacade --> Otopark
    OtoparkFacade ..> AracFabrikasi
    AracFabrikasi ..> Arac : «create»

    %% ---------- Strategy + Decorator ----------
    class UcretStratejisi {
        <<interface>>
        +hesapla(Arac arac, Duration sure) double
        +ad() String
    }
    class SaatlikUcretStratejisi
    class GunlukUcretStratejisi
    class AboneUcretStratejisi {
        -UcretStratejisi temel
    }
    class UcretDecorator {
        <<abstract>>
        #UcretStratejisi sarilan
    }
    class YikamaHizmeti
    class ValeHizmeti
    UcretStratejisi <|.. SaatlikUcretStratejisi
    UcretStratejisi <|.. GunlukUcretStratejisi
    UcretStratejisi <|.. AboneUcretStratejisi
    UcretStratejisi <|.. UcretDecorator
    UcretDecorator o-- UcretStratejisi : sarar
    UcretDecorator <|-- YikamaHizmeti
    UcretDecorator <|-- ValeHizmeti
    Otopark --> UcretStratejisi

    %% ---------- Observer ----------
    class OtoparkGozlemcisi {
        <<interface>>
        +aracGirdi(Bilet b, long bosYer) void
        +aracCikti(Bilet b, long bosYer) void
    }
    class BilgiEkrani
    class IslemKaydedici {
        -List~String~ kayitlar
    }
    OtoparkGozlemcisi <|.. BilgiEkrani
    OtoparkGozlemcisi <|.. IslemKaydedici
    Otopark o-- "*" OtoparkGozlemcisi

    %% ---------- Adapter ----------
    class OdemeYontemi {
        <<interface>>
        +ode(double tutarTL) boolean
        +ad() String
    }
    class NakitOdeme
    class PosAdapter {
        <<Adapter>>
        -HariciPosCihazi pos
    }
    class HariciPosCihazi {
        <<Adaptee>>
        +cekimYap(long kurus, String aciklama) int
    }
    OdemeYontemi <|.. NakitOdeme
    OdemeYontemi <|.. PosAdapter
    PosAdapter --> HariciPosCihazi
    OtoparkFacade ..> OdemeYontemi

    %% ---------- Repository ----------
    class BiletDeposu {
        <<interface>>
        +aktifKaydet(Bilet) void
        +aktifBul(String plaka) Optional~Bilet~
        +kapanmisaTasi(Bilet) void
        +gecmis() List~Bilet~
    }
    class BellekBiletDeposu {
        -Map~String,Bilet~ aktifler
        -List~Bilet~ kapananlar
    }
    BiletDeposu <|.. BellekBiletDeposu
    Otopark --> BiletDeposu
```

### 2.1 Tasarım Kalıpları Görünümü (sadeleştirilmiş)

Her kalıbın **rolleri** (ders slaytlarındaki adlarıyla) aşağıda gösterilmiştir.

```mermaid
classDiagram
    direction LR
    class Otopark {
        <<Singleton · Context · Subject>>
    }
    class UcretStratejisi {
        <<interface · Strategy>>
    }
    class SaatlikUcretStratejisi {
        <<ConcreteStrategy>>
    }
    class UcretDecorator {
        <<abstract · Decorator>>
    }
    class YikamaHizmeti {
        <<ConcreteDecorator>>
    }
    class OtoparkGozlemcisi {
        <<interface · Observer>>
    }
    class BilgiEkrani {
        <<ConcreteObserver>>
    }
    class OdemeYontemi {
        <<interface · Target>>
    }
    class PosAdapter {
        <<Adapter>>
    }
    class HariciPosCihazi {
        <<Adaptee>>
    }
    class OtoparkFacade {
        <<Facade>>
    }
    class AracFabrikasi {
        <<Factory>>
    }
    class Arac {
        <<abstract · Product>>
    }
    class BiletDeposu {
        <<interface · Repository>>
    }
    class Kat {
        <<Iterable · Aggregate>>
    }

    OtoparkFacade --> Otopark
    OtoparkFacade --> AracFabrikasi
    OtoparkFacade --> OdemeYontemi
    AracFabrikasi ..> Arac : create
    Otopark --> UcretStratejisi
    Otopark --> OtoparkGozlemcisi : notify
    Otopark --> BiletDeposu
    Otopark *-- Kat
    UcretStratejisi <|.. SaatlikUcretStratejisi
    UcretStratejisi <|.. UcretDecorator
    UcretDecorator o-- UcretStratejisi
    UcretDecorator <|-- YikamaHizmeti
    OtoparkGozlemcisi <|.. BilgiEkrani
    OdemeYontemi <|.. PosAdapter
    PosAdapter --> HariciPosCihazi
```

---

## 3. Sequence Diyagramları

### 3.1 Araç Girişi (UC-01)

```mermaid
sequenceDiagram
    actor G as Görevli
    participant UI as Main (UI)
    participant F as OtoparkFacade
    participant AF as AracFabrikasi
    participant O as Otopark
    participant K as Kat
    participant Y as ParkYeri
    participant D as BiletDeposu
    participant T as BilgiEkrani
    participant L as IslemKaydedici

    G->>UI: plaka, tip, ek hizmet
    UI->>F: aracGirisi(plaka, tip, hizmetler, zaman)
    F->>AF: olustur(tip, plaka)
    AF-->>F: arac : Otomobil
    F->>O: aracGirisi(arac, hizmetler, zaman)
    O->>D: aktifBul(plaka)
    D-->>O: Optional.empty
    loop her kat için (yer bulunana kadar)
        O->>K: uygunYerBul(arac)
        K-->>O: Optional<ParkYeri>
    end
    alt uygun yer yok
        O-->>F: throw OtoparkDoluException
        F-->>UI: OtoparkDoluException
        UI-->>G: "UYARI: ... için boş yer yok"
    else yer bulundu
        O->>Y: aracPark(arac)
        O->>O: new Bilet(arac, yer, zaman, hizmetler)
        O->>D: aktifKaydet(bilet)
        par Observer bildirimi
            O->>T: aracGirdi(bilet, bosYer)
            T-->>G: [TABELA] BOŞ YER: n
        and
            O->>L: aracGirdi(bilet, bosYer)
        end
        O-->>F: bilet
        F-->>UI: bilet
        UI-->>G: "Bilet #1001 kesildi → K1-03"
    end
```

### 3.2 Araç Çıkışı (UC-02)

```mermaid
sequenceDiagram
    actor G as Görevli
    participant UI as Main (UI)
    participant F as OtoparkFacade
    participant O as Otopark
    participant D as BiletDeposu
    participant S as UcretStratejisi (+Decorator)
    participant P as PosAdapter
    participant B as HariciPosCihazi
    participant Y as ParkYeri
    participant T as Gözlemciler

    G->>UI: plaka, ödeme yöntemi = Kredi Kartı
    UI->>F: aracCikisi(plaka, odeme, zaman)
    F->>O: aktifBilet(plaka)
    O->>D: aktifBul(plaka)
    alt bilet yok
        D-->>O: empty
        O-->>UI: throw AracBulunamadiException
    else bilet var
        D-->>O: bilet
        O-->>F: bilet
        F->>O: ucretHesapla(bilet, zaman)
        O->>O: biletIcinStrateji(bilet)<br/>Saatlik → YikamaHizmeti → ValeHizmeti
        O->>S: hesapla(arac, sure)
        S-->>O: ucret
        O-->>F: ucret
        F->>P: ode(ucret)
        P->>B: cekimYap(kurus, "Otopark ucreti")
        B-->>P: 0 (ONAY) / 51 (RED)
        alt ödeme reddedildi
            P-->>F: false
            F-->>UI: throw OdemeBasarisizException
            UI-->>G: "Ödeme reddedildi, araç çıkış yapamaz"
        else ödeme onaylandı
            P-->>F: true
            F->>O: cikisTamamla(bilet, zaman, ucret)
            O->>O: bilet.kapat(zaman, ucret)
            O->>Y: bosalt()
            O->>D: kapanmisaTasi(bilet)
            O->>T: aracCikti(bilet, bosYer)
            F-->>UI: bilet
            UI-->>G: FİŞ yazdırılır
        end
    end
```

---

## 4. Durum (State) Diyagramları

### 4.1 ParkYeri

```mermaid
stateDiagram-v2
    [*] --> BOS
    BOS --> DOLU : aracPark(arac)\n[uygunMu(arac)]
    DOLU --> BOS : bosalt()
    DOLU --> DOLU : aracPark() / IllegalStateException
```

### 4.2 Bilet

```mermaid
stateDiagram-v2
    [*] --> ACIK : araç girişi
    ACIK --> ACIK : ödeme reddedildi
    ACIK --> KAPALI : kapat(cikis, ucret)\n[ödeme alındı veya ücret = 0]
    KAPALI --> KAPALI : kapat() / IllegalStateException
    KAPALI --> [*]
```

---

## 5. Paket Diyagramı (Katmanlı Mimari)

```mermaid
flowchart TB
    subgraph SUNUM["Sunum Katmanı"]
        main["otopark<br/>Main"]
    end
    subgraph SERVIS["Uygulama / Servis Katmanı"]
        servis["otopark.servis<br/>OtoparkFacade, Otopark"]
    end
    subgraph DOMAIN["Domain Katmanı"]
        model["otopark.model<br/>Arac, Kat, ParkYeri, Bilet"]
        ucret["otopark.ucret<br/>Strategy + Decorator"]
        fabrika["otopark.fabrika<br/>AracFabrikasi"]
    end
    subgraph ALTYAPI["Altyapı Katmanı"]
        depo["otopark.depo<br/>BiletDeposu"]
        odeme["otopark.odeme<br/>OdemeYontemi, PosAdapter"]
        gozlemci["otopark.gozlemci<br/>BilgiEkrani, IslemKaydedici"]
    end
    istisna["otopark.istisna<br/>Exception sınıfları"]

    main --> servis
    main --> odeme
    servis --> model
    servis --> ucret
    servis --> fabrika
    servis --> depo
    servis --> gozlemci
    ucret --> model
    fabrika --> model
    depo --> model
    gozlemci --> model
    servis --> istisna
```

---

## 6. Aktivite Diyagramı — Araç Çıkışı

```mermaid
flowchart TD
    A([Başla]) --> B[/Plaka gir/]
    B --> C{Aktif bilet var mı?}
    C -- Hayır --> X[Hata: Araç otoparkta değil] --> Z([Bitir])
    C -- Evet --> D[Süreyi hesapla]
    D --> E[Tarife + ek hizmetlere göre ücreti hesapla]
    E --> F{Ücret > 0?}
    F -- Hayır --> J[Ödeme: Ücretsiz]
    F -- Evet --> G[/Ödeme yöntemi seç: Nakit / Kart/]
    G --> H{Ödeme onaylandı mı?}
    H -- Hayır --> Y[Hata: Ödeme reddedildi<br/>araç otoparkta kalır] --> Z
    H -- Evet --> J
    J --> K[Bileti kapat]
    K --> L[Park yerini boşalt]
    L --> M[Gözlemcileri bilgilendir<br/>tabela + kayıt]
    M --> N[/Fiş yazdır/]
    N --> Z
```
