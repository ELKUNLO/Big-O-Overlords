# Big-O-Overlords — Otobüs Sefer ve Bilet Rezervasyon Sistemi

## Proje Tanımı

Bir otobüs firmasının seferlerini ve bilet satışlarını yöneten, **JavaFX arayüzlü** bir Java uygulamasıdır. Kullanıcı seferleri listeleyebilir, yeni sefer ekleyip güncelleyebilir ve silebilir; otobüs krokisi üzerinden boş bir koltuğa bilet satabilir, bileti iptal edebilir, yolcu bilgilerini güncelleyebilir veya bileti başka bir koltuğa taşıyabilir. Seferler fiyata, kalkış saatine, tarihe veya doluluğa göre artan/azalan sıralanabilir; bilet numarası veya yolcu adına göre arama, güzergaha göre sefer sorgulama yapılabilir. Genel bakış ekranı satış ve doluluk özetini gösterir.

Program açılırken veri dosyasındaki **tüm veriler** veri yapılarına (bağlı liste + koltuk dizileri) yüklenir. Her işlem veri yapısı üzerinde yapılır ve ardından veri yapısının tamamı dosyaya **baştan** yazılır.

## Kullanılan Teknolojiler

| Alan | Seçim |
|---|---|
| Dil | Java 25 |
| Arayüz | JavaFX 25 (OpenJFX SDK), görünüm `tema.css` ile |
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
BILET;biletNo;koltukNo;tcNo;ad;soyad;telefon      <- üstündeki son SEFER satırına aittir
```

Örnek:

```
SEFER;421;Malatya;İstanbul;12/3/2027;14:00;2000.0;46
BILET;B1;0;11122233344;Ahmet;Yılmaz;5551234567
```

Koltuk numaraları dosyada 0'dan başlar (dizi indeksi), ekranda 1'den gösterilir. Veri dosyası yoksa program `ornek_veriler.bus` içindeki örnek verilerle açılır. `sistem_verileri.bus` herkesin kendi verisi olduğu için `.gitignore`'dadır.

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
        +dosyaSatiri() String
        +satirdanOlustur(String satir)$ Yolcu
        +hataBul(tcNo, ad, soyad, telefon)$ String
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
        +yolcuGuncelle(sefer, koltukNo, ad, soyad, telefon) boolean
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
```

## Kurulum ve Çalıştırma

JavaFX, JDK 11'den beri JDK'nın içinde gelmez; **OpenJFX SDK 25** ayrıca indirilip projeye eklenmelidir.

1. [gluonhq.com/products/javafx](https://gluonhq.com/products/javafx/) adresinden **JavaFX 25, Windows x64, SDK** indirilir ve örneğin `C:\javafx\javafx-sdk-25.0.4` klasörüne açılır.
2. IDE ayarı:
   - **NetBeans:** *Tools → Libraries → New Library* ile adı tam olarak **`JavaFX`** olan bir kütüphane oluşturulur ve `javafx-sdk-25.0.4\lib` içindeki tüm `.jar` dosyaları eklenir. Proje bu kütüphaneyi kullanacak şekilde ayarlıdır.
   - **Eclipse:** *Project → Properties → Java Build Path → Libraries → Classpath → Add External JARs* ile `lib` içindeki tüm `.jar` dosyaları eklenir.
   - **VS Code:** *Java Projects → Referenced Libraries → +* ile `lib` içindeki tüm `.jar` dosyaları eklenir.
   - **IntelliJ IDEA:** *File → Project Structure → Libraries → + → Java* ile `lib` klasörü eklenir; `OtobusRezervasyon/src` klasörü *Sources* olarak işaretli olmalıdır.
3. Çalıştırılacak sınıf: **`otobusrezervasyon.Main`** (konsol menüsü için `--konsol` parametresi).

Komut satırından (proje klasöründe):

```bash
javac -encoding UTF-8 -cp "C:\javafx\javafx-sdk-25.0.4\lib\*" -d out OtobusRezervasyon\src\otobusrezervasyon\*.java
copy OtobusRezervasyon\src\otobusrezervasyon\*.css out\otobusrezervasyon\
copy OtobusRezervasyon\src\otobusrezervasyon\*.bus out\otobusrezervasyon\
java -cp "out;C:\javafx\javafx-sdk-25.0.4\lib\*" otobusrezervasyon.Main
```

Her sınıfın kendi `main` metodunda testleri vardır (`SeferListesi`, `BiletYoneticisi`, `SiralamaArama`, `DosyaYoneticisi`). Ekran sınıfları (`SeferEkrani`, `BiletEkrani`, `AramaEkrani`) da tek başına çalıştırılıp önizlenebilir.
