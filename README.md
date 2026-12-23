# ilkKod
Benim adım Nurasıl (Nurasyl).
Ben 29 Mayıs Üniversitesinde her şeyi yeniden öğrenen bir öğrenciyim.
Githubı kullanmayı öğreniyorum.
Bu dosyayı Nesneye Yönelik Programlama dersinen yazıyorum

---

## Dönem Proje Ödevi: Otopark Yönetim Sistemi

YBS203 Nesneye Yönelik Programlama dersi dönem projesi. Proje `OtoparkProjesi/` klasöründedir.

| Teslim kalemi | Dosya |
|---|---|
| Uygulama kodu (Java) | [OtoparkProjesi/src](OtoparkProjesi/src/otopark) |
| Testler | [OtoparkProjesi/test](OtoparkProjesi/test/otopark/OtoparkTestleri.java) |
| SRS dokümanı | [OtoparkProjesi/docs/SRS.md](OtoparkProjesi/docs/SRS.md) |
| UML diyagramları | [OtoparkProjesi/docs/UML.md](OtoparkProjesi/docs/UML.md) (tarayıcıda: `docs/UML.html`) |

**OOP kavramları:** kapsülleme, kalıtım, çok biçimlilik, soyutlama, arayüz, hata yönetimi.
**Tasarım kalıpları:** Singleton, Factory, Strategy, Decorator, Observer, Adapter, Facade, Repository, Iterator.

### Çalıştırma (OtoparkProjesi klasöründe, JDK 21+)

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src, test).FullName
```

```powershell
java -cp out otopark.Main
```

Hazır demo senaryosu için `java -cp out otopark.Main --demo`, testler için `java -cp out otopark.OtoparkTestleri`.
