# Big-O-Overlords — Otobüs Sefer ve Bilet Rezervasyon Sistemi

## Proje Tanımı

Bir otobüs firmasının seferlerini ve bilet satışlarını yöneten, **JavaFX arayüzlü** bir Java uygulamasıdır. Kullanıcı seferleri listeleyebilir, yeni sefer ekleyip güncelleyebilir ve silebilir; otobüs krokisi üzerinden boş bir koltuğa bilet satabilir, bileti iptal edebilir, yolcu bilgilerini güncelleyebilir veya bileti başka bir koltuğa taşıyabilir. Seferler fiyata, kalkış saatine, tarihe veya doluluğa göre artan/azalan sıralanabilir; bilet numarası veya yolcu adına göre arama, güzergaha göre sefer sorgulama yapılabilir. Genel bakış ekranı satış ve doluluk özetini gösterir.

Satılan her bilet, yolcunun **e-posta adresine QR kodlu olarak gönderilir**. QR kod telefonla okutulduğunda gerçek bir otobüs bileti görünümündeki bilet sayfası açılır; biletin gerçek olup olmadığı programdaki **Bilet Doğrula** penceresinden doğrulama koduyla kontrol edilebilir.

Program açılırken veri dosyasındaki **tüm veriler** veri yapılarına (bağlı liste + koltuk dizileri) yüklenir. Her işlem veri yapısı üzerinde yapılır ve ardından veri yapısının tamamı dosyaya **baştan** yazılır.

## Kullanılan Teknolojiler

| Alan | Seçim |
|---|---|
| Dil | Java 25 |
| Arayüz | JavaFX 25 (OpenJFX SDK), görünüm `tema.css` ile |
| QR kod | ZXing core 3.5.3 (`lib/zxing-core-3.5.3.jar`) |
| E-posta | Jakarta Mail 2.0.3 (Eclipse Angus), Gmail SMTP |
| Bilet sayfası | GitHub Pages (`docs/bilet/index.html`) |
| Veri saklama | Projeye özel `.bus` uzantılı metin dosyası (`sistem_verileri.bus`) |
| IDE | NetBeans, Eclipse, VS Code, IntelliJ IDEA |
| Sürüm kontrolü | Git & GitHub |

## Ekip Üyeleri ve İş Bölümü

| # | Üye | GitHub | Sorumluluk | Veri yapısı / konu |
|---|---|---|---|---|
| 1 | Omar (Takım Lideri) | [@ELKUNLO](https://github.com/ELKUNLO) | Sefer Yönetimi | Tek yönlü bağlı liste |
| 2 | Arda | [@ardaxyz](https://github.com/ardaxyz) | Koltuk ve Yolcu/Bilet Yönetimi | Dizi (koltuk sayısı kadar) |
| 3 | Abdullah Seraceddin Akkam | [@seraceddinakkam-max](https://github.com/seraceddinakkam-max) | Sıralama, Arama ve Dokümantasyon | Selection Sort, doğrusal arama |
| 4 | HASAN Alhusen | [@hasaneng2007](https://github.com/hasaneng2007) | Dosya İşlemleri ve Ana Pencere | Dosya okuma/yazma |

### 1. Öğrenci (Takım Lideri) — Sefer Yönetimi
- [x] `Sefer` sınıfı (Sefer No, Kalkış, Varış, Tarih, Saat, Bilet Fiyatı, Koltuk Sayısı) ve doğrulaması (`Sefer.hataBul`)
- [x] Seferleri birbirine bağlayan bağlı liste yapısı (`SeferListesi`, `head` + `tail`)
- [x] Sefer ekleme, listeleme, güncelleme (koltuk sayısı dahil) ve biletsiz seferi silme
- [x] **Arayüz:** Sefer Yönetimi ekranı (`SeferEkrani`) — tablo, filtreleme, sefer formu

### 2. Öğrenci — Koltuk ve Yolcu/Bilet Yönetimi
- [x] `Yolcu` (Ad, Soyad, TC No, İletişim) ve `Bilet` (Bilet No, Koltuk No, Yolcu) sınıfları, dosya satırı metotları
- [x] Her otobüsün kendi koltuk sayısı kadar oluşturulan koltuk dizisinin (`Bilet[] koltuklar`) yönetimi
- [x] Bilet kesme, iptal, yolcu güncelleme (`yolcuGuncelle`), koltuk değiştirme (`koltukDegistir`), doluluk oranı
- [x] Kontroller: yolcu doğrulaması (`Yolcu.hataBul`), aynı TC aynı seferde ikinci koltuğu alamaz
- [x] **Arayüz:** Bilet İşlemleri ekranı (`BiletEkrani`) — otobüs şeklinde koltuk krokisi, bilet kartı
- [x] Yolcu e-posta adresi ve doğrulaması (`Yolcu.emailGecerliMi`)
- [x] QR kodlu bilet (`QrUretici`, `BiletLinki`), bilet doğrulama kodu (`BiletDogrulama`), bilet sayfası (`docs/bilet/index.html`)
- [x] Biletin QR koduyla birlikte yolcuya e-postayla gönderilmesi (`EpostaGonderici`, `AyarDosyasi`)

### 3. Öğrenci — Sıralama, Arama ve Dokümantasyon
- [x] Seferleri fiyata, kalkış saatine, tarih+saate veya doluluğa göre artan/azalan sıralama (Selection Sort)
- [x] Bilet numarasına veya yolcu adına göre arama, güzergaha göre sefer sorgulama (doğrusal arama)
- [x] README ve örnek veriler (`ornek_veriler.bus`)
- [x] **Arayüz:** Arama ve Sıralama ekranı (`AramaEkrani`)

### 4. Öğrenci — Dosya İşlemleri ve Ana Pencere
- [x] Açılışta dosyadaki tüm verileri bağlı listeye ve koltuk dizilerine yükleme, bozuk satırları atlama (`DosyaYoneticisi`)
- [x] Her değişiklikten sonra veri yapısının tamamını dosyaya baştan yazma (`VeriMerkezi.kaydet`)
- [x] **Arayüz:** ana pencere (`Uygulama`) — yan menü, genel bakış ekranı (`OzetEkrani`), bildirimler, tema (`tema.css`)
- [x] Konsol menüsü (`Main --konsol`)

## Temel İşlevler ve Kullanılan Veri Yapıları

| İşlev | Veri yapısı | Neden tercih edildi? |
|---|---|---|
| Seferleri saklama, ekleme, silme, listeleme | **Tek yönlü bağlı liste** (`SeferListesi`, düğüm: `Sefer`) | Sefer sayısı önceden belli değildir ve sürekli değişir. Bağlı liste ihtiyaç kadar büyür, ortadan sefer silerken elemanları kaydırmak gerekmez; yalnızca bağlantılar güncellenir. `tail` referansı sayesinde sona ekleme O(1)'dir. |
| Bir seferin koltuklarını yönetme | **Dizi** (`Bilet[koltukSayisi]`) | Her otobüsün koltuk sayısı farklıdır; dizi, sefer oluşturulurken o otobüsün koltuk sayısı kadar açılır. Koltuk numarası doğrudan dizi indeksi olduğu için bilet kesme, iptal, yolcu güncelleme ve koltuk taşıma O(1)'dir. Boş koltuk `null` ile gösterilir. Aynı TC kontrolü diziyi taradığı için O(n)'dir. |
| Seferleri sıralama | **Selection Sort** | Sefer sayısı küçük olduğu için O(n²) maliyet sorun yaratmaz. Ek bellek gerektirmez. Düğümlerin bağlantıları değil verileri takas edildiği için `head` ve `tail` bozulmaz. |
| Bilet no / yolcu adı arama, sefer sorgulama | **Doğrusal arama** | Bağlı listede indeksle erişim olmadığından liste baştan sona gezilir; her seferin koltuk dizisi de taranır. Çok sonuçlu aramalarda sonuçlar önce sayılır, sonra tam boyutta dizi açılır (hazır liste yapısı kullanılmaz). |
| Verileri kalıcı saklama | **Metin dosyası** | Bağlı liste ve diziler her açılışta dosyadan yeniden oluşturulur; her değişiklikten sonra dosya baştan yazılır. |

## Veri Dosyası Biçimi (`sistem_verileri.bus`)

```
SEFER;seferNo;kalkis;varis;tarih;saat;fiyat;koltukSayisi
BILET;biletNo;koltukNo;tcNo;ad;soyad;telefon;email      <- üstündeki son SEFER satırına aittir
```

Örnek:

```
SEFER;421;Malatya;İstanbul;12/3/2027;14:00;2000.0;46
BILET;B1;0;11122233344;Ahmet;Yılmaz;5551234567;ahmet.yilmaz@ornek.com
```

E-posta alanı sonradan eklendiği için e-postasız (7 alanlı) eski satırlar da okunur.

Koltuk numaraları dosyada 0'dan başlar (dizi indeksi), ekranda 1'den gösterilir. Veri dosyası yoksa program `ornek_veriler.bus` içindeki örnek verilerle açılır. `sistem_verileri.bus` herkesin kendi verisi olduğu için `.gitignore`'dadır.

## E-posta, QR Kod ve Bilet Doğrulama

```
Bilet satılır ──> doğrulama kodu üretilir ──> bilet linki + QR kod ──> yolcuya e-posta
                                                                          │
           Bilet Doğrula penceresi <── bilet no + kod <── QR okutulur, bilet sayfası açılır
```

1. **Bilet satışı:** Yolcunun e-posta adresi zorunludur. Bilet koltuk dizisine yazılır ve dosya kaydedilir.
2. **Doğrulama kodu (`BiletDogrulama`):** Bilet no, sefer no, tarih, saat, koltuk, TC ve gizli anahtar birleştirilip SHA-256 ile özetlenir. Özetin ilk 8 karakteri `XXXX-XXXX` biçiminde kod olarak kullanılır. Kod, karışabilecek karakterleri (`0/O`, `1/I`) içermez. Gizli anahtar bilinmeden geçerli kod üretilemez. Bilet başka koltuğa taşınırsa kod değişir, iptal edilen biletin kodu artık geçmez.
3. **Bilet linki ve QR (`BiletLinki`, `QrUretici`):** Bilet sayfasının adresine bilet bilgileri parametre olarak eklenir ve ZXing ile QR koda çevrilir. **TC ve telefon linkte yer almaz**, yolcu adı kısaltılır (`Ahmet Y.`).
4. **Bilet sayfası (`docs/bilet/index.html`):** GitHub Pages üzerinde çalışan tek sayfalık bilet görünümü. Sunucu veya veritabanı kullanmaz, bilgileri linkten okur ve yalnızca metin olarak yazar.
5. **E-posta (`EpostaGonderici`):** Bilet bilgileri, QR kod (resim olarak mailin içinde) ve bilet sayfası butonu içeren HTML e-posta Gmail SMTP ile gönderilir. Gönderim arka planda yapılır, arayüz donmaz. Bilet kartındaki **Bileti E-postayla Gönder** butonuyla tekrar gönderilebilir.
6. **Doğrulama:** Programdaki **Bilet Doğrula** penceresine bilet no ve kod (veya QR'dan okunan link) girilir. Sonuç: *geçerli*, *kod tutmuyor* veya *bilet yok/iptal*.

**Güvenlik:** Gmail uygulama şifresi ve gizli anahtar koda yazılmaz. `eposta.properties` ve `bilet_ayarlari.properties` dosyaları `.gitignore`'dadır; depoda yalnızca şifresiz `.ornek` dosyaları bulunur.

## Sınıf Diyagramı (UML)

```mermaid
classDiagram
    direction LR

    class Sefer {
        ~int seferNo
        ~String kalkis
        ~String varis
        ~String tarih
        ~String saat
        ~double fiyat
        ~Bilet[] koltuklar
        ~Sefer next
        +Sefer(seferNo, kalkis, varis, tarih, saat, fiyat, koltukSayisi)
        +ekranTarihi() String
        +hataBul(...)$ String
    }

    class SeferListesi {
        ~Sefer head
        ~Sefer tail
        +seferEkle(Sefer yeniSefer) boolean
        +seferBul(int seferNo) Sefer
        +seferGuncelle(no, kalkis, varis, tarih, saat, fiyat, koltukSayisi) boolean
        +seferSil(int seferNo) boolean
        +seferleriDiziyeAktar() Sefer[]
        +getSonMesaj() String
    }

    class Yolcu {
        -String tcNo
        -String ad
        -String soyad
        -String telefon
        -String email
        +dosyaSatiri() String
        +satirdanOlustur(String satir)$ Yolcu
        +hataBul(tcNo, ad, soyad, telefon, email)$ String
        +emailGecerliMi(String email)$ boolean
        +kisaAd() String
    }

    class Bilet {
        -String biletNo
        -int koltukNo
        -Yolcu yolcu
        -int sayac$
        +dosyaSatiri() String
        +satirdanOlustur(String satir)$ Bilet
    }

    class BiletYoneticisi {
        +biletKes(Sefer sefer, Bilet bilet) boolean
        +biletIptal(Sefer sefer, int koltukNo) boolean
        +yolcuGuncelle(sefer, koltukNo, ad, soyad, telefon, email) boolean
        +koltukDegistir(sefer, eskiKoltukNo, yeniKoltukNo) boolean
        +doluKoltukSayisi(Sefer sefer) int
        +dolulukOrani(Sefer sefer) double
        +getSonMesaj() String
    }

    class SiralamaArama {
        +sirala(SeferListesi liste, int kriter, boolean artan) void
        +biletNoIleAra(SeferListesi liste, String biletNo) Bilet
        +yolcuAdiIleAra(SeferListesi liste, String ad) Bilet[]
        +seferSorgula(SeferListesi liste, String kalkis, String varis) Sefer[]
    }

    class DosyaYoneticisi {
        +verileriYukle() SeferListesi
        +verileriKaydet(SeferListesi liste) boolean
    }

    class VeriMerkezi {
        +kaydet(String mesaj) boolean
        +seferSec(Sefer sefer, int koltukNo) void
        +dinleyiciEkle(Dinleyici d) void
    }

    class BiletDogrulama {
        +kodUret(Sefer sefer, Bilet bilet)$ String
        +dogrula(SeferListesi liste, String biletNo, String kod)$ Sonuc
    }

    class BiletLinki {
        +linkUret(Sefer sefer, Bilet bilet)$ String
        +linktenBiletNoVeKod(String metin)$ String[]
    }

    class QrUretici {
        +fxResmi(String metin, int olcek)$ WritableImage
        +png(String metin, int olcek)$ byte[]
        +pngKaydet(String metin, int olcek, File dosya)$ void
    }

    class EpostaGonderici {
        +ayarlardanOlustur()$ EpostaGonderici
        +hazirla(Sefer s, Bilet b)$ Mesaj
        +gonder(Mesaj m) void
    }

    class AyarDosyasi {
        +oku(String dosyaAdi)$ Properties
    }

    class Uygulama {
        +start(Stage sahne) void
    }

    SeferListesi --> Sefer : head / tail
    Sefer --> Sefer : next
    Sefer *-- Bilet : koltuklar[]
    Bilet --> Yolcu
    BiletYoneticisi ..> Sefer
    SiralamaArama ..> SeferListesi
    DosyaYoneticisi ..> SeferListesi
    VeriMerkezi --> SeferListesi
    VeriMerkezi --> DosyaYoneticisi
    Uygulama --> VeriMerkezi
    Uygulama --> SeferEkrani
    Uygulama --> BiletEkrani
    Uygulama --> AramaEkrani
    Uygulama --> OzetEkrani
    BiletEkrani ..> BiletDogrulama
    BiletEkrani ..> QrUretici
    BiletEkrani ..> EpostaGonderici
    BiletLinki ..> BiletDogrulama
    EpostaGonderici ..> BiletLinki
    EpostaGonderici ..> QrUretici
    EpostaGonderici ..> AyarDosyasi
    BiletDogrulama ..> AyarDosyasi
```

## Kurulum ve Çalıştırma

JavaFX, JDK 11'den beri JDK'nın içinde gelmez; **OpenJFX SDK 25** ayrıca indirilip projeye eklenmelidir.

1. [gluonhq.com/products/javafx](https://gluonhq.com/products/javafx/) adresinden **JavaFX 25, Windows x64, SDK** indirilir ve örneğin `C:\javafx\javafx-sdk-25.0.4` klasörüne açılır.
2. IDE ayarı:
   - **NetBeans:** *Tools → Libraries → New Library* ile adı tam olarak **`JavaFX`** olan bir kütüphane oluşturulur ve `javafx-sdk-25.0.4\lib` içindeki tüm `.jar` dosyaları eklenir. Proje bu kütüphaneyi kullanacak şekilde ayarlıdır.
   - **Eclipse:** *Project → Properties → Java Build Path → Libraries → Classpath → Add External JARs* ile `lib` içindeki tüm `.jar` dosyaları eklenir.
   - **VS Code:** *Java Projects → Referenced Libraries → +* ile `lib` içindeki tüm `.jar` dosyaları eklenir.
   - **IntelliJ IDEA:** *File → Project Structure → Libraries → + → Java* ile `lib` klasörü eklenir; `OtobusRezervasyon/src` klasörü *Sources* olarak işaretli olmalıdır.
3. **QR ve e-posta kütüphaneleri** depoda `OtobusRezervasyon/lib/` klasöründedir, ayrıca indirilmez: `zxing-core-3.5.3.jar`, `jakarta.mail-2.0.3.jar`, `jakarta.activation-api-2.1.3.jar`, `angus-activation-2.0.2.jar`.
   - **NetBeans:** proje ayarında tanımlıdır, bir şey yapmaya gerek yoktur.
   - **Eclipse / VS Code / IntelliJ IDEA:** JavaFX jarlarını eklerken kullanılan yerden bu 4 jar da eklenir.
4. **E-posta ayarı (isteğe bağlı):** Depo kök klasöründeki `eposta.properties.ornek` dosyası `eposta.properties` adıyla kopyalanır ve Gmail adresi ile **uygulama şifresi** yazılır (Google Hesabı → Güvenlik → 2 Adımlı Doğrulama açılır → Uygulama şifreleri). Bu dosya yoksa program çalışır, yalnızca e-posta gönderilmez.
5. **Doğrulama anahtarı (isteğe bağlı):** `bilet_ayarlari.properties.ornek` dosyası `bilet_ayarlari.properties` adıyla kopyalanıp `gizli.anahtar` değeri yazılır. Yoksa geliştirme anahtarı kullanılır. Ekipteki herkes **aynı** anahtarı kullanmalıdır, aksi halde birinin ürettiği kod diğerinde geçmez.
6. Çalıştırılacak sınıf: **`otobusrezervasyon.Main`** (konsol menüsü için `--konsol` parametresi).

Komut satırından (proje klasöründe):

```bash
javac -encoding UTF-8 -cp "C:\javafx\javafx-sdk-25.0.4\lib\*;OtobusRezervasyon\lib\*" -d out OtobusRezervasyon\src\otobusrezervasyon\*.java
copy OtobusRezervasyon\src\otobusrezervasyon\*.css out\otobusrezervasyon\
copy OtobusRezervasyon\src\otobusrezervasyon\*.bus out\otobusrezervasyon\
java -cp "out;C:\javafx\javafx-sdk-25.0.4\lib\*;OtobusRezervasyon\lib\*" otobusrezervasyon.Main
```

Her sınıfın kendi `main` metodunda testleri vardır (`SeferListesi`, `BiletYoneticisi`, `SiralamaArama`, `DosyaYoneticisi`, `BiletDogrulama`). Ekran sınıfları (`SeferEkrani`, `BiletEkrani`, `AramaEkrani`) da tek başına çalıştırılıp önizlenebilir.
