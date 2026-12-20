package otobusrezervasyon;

// arayuzdeki tum ekranlarin ortak kullandigi veri merkezi
//
// - program acilirken dosyadaki veriler BIR KEZ yuklenir (bagli liste + koltuk dizileri)
// - ekranlar degisiklikleri bu veri yapisi uzerinde yapar, sonra kaydet() cagirir
// - kaydet() veri yapisinin tamamini dosyaya bastan yazar ve tum ekranlara "veriler degisti" haber verir,
//   boylece bir ekranda satilan bilet digerlerinde de hemen gorunur

public class VeriMerkezi {

    // ekranlarin haber almak icin uyguladigi arayuz (interface)
    public interface Dinleyici {
        void verilerDegisti();   // sefer / bilet eklendi, silindi, guncellendi veya siralandi

        default void seferSecildi(Sefer sefer, int koltukNo) {   // baska bir ekranda bir sefer (ve istenirse koltuk) secildi
        }

        default void durumMesaji(String mesaj, boolean hata) {   // alt durum cubugunda gosterilecek mesaj
        }
    }

    private final DosyaYoneticisi dosyaYoneticisi;
    private final SeferListesi liste;
    private final BiletYoneticisi biletYoneticisi = new BiletYoneticisi();
    private final SiralamaArama siralamaArama = new SiralamaArama();

    private Dinleyici[] dinleyiciler = new Dinleyici[0];   // hazir liste yerine buyuyen dizi

    public VeriMerkezi() {
        this(new DosyaYoneticisi());
    }

    public VeriMerkezi(DosyaYoneticisi dosyaYoneticisi) {
        this.dosyaYoneticisi = dosyaYoneticisi;
        this.liste = dosyaYoneticisi.verileriYukle();   // dosya -> veri yapisi (toplu yukleme)
    }

    public SeferListesi getListe() {
        return liste;
    }

    public BiletYoneticisi getBiletYoneticisi() {
        return biletYoneticisi;
    }

    public SiralamaArama getSiralamaArama() {
        return siralamaArama;
    }

    public DosyaYoneticisi getDosyaYoneticisi() {
        return dosyaYoneticisi;
    }

    public void dinleyiciEkle(Dinleyici d) {
        Dinleyici[] yeni = new Dinleyici[dinleyiciler.length + 1];
        for (int i = 0; i < dinleyiciler.length; i++) {
            yeni[i] = dinleyiciler[i];
        }
        yeni[dinleyiciler.length] = d;
        dinleyiciler = yeni;
    }

    // veri yapisi degistikten sonra cagrilir: veri yapisi -> dosya (toplu yazma), sonra tum ekranlar yenilenir
    public boolean kaydet(String islemMesaji) {
        boolean kaydedildi = dosyaYoneticisi.verileriKaydet(liste);
        for (Dinleyici d : dinleyiciler) {
            d.verilerDegisti();
        }
        if (kaydedildi) {
            durum(islemMesaji, false);
        } else {
            durum(islemMesaji + " - ama dosyaya kaydedilemedi! (" + dosyaYoneticisi.getSonMesaj() + ")", true);
        }
        return kaydedildi;
    }

    public void seferSec(Sefer sefer, int koltukNo) {   // koltukNo: secilecek koltuk indeksi, yoksa -1
        for (Dinleyici d : dinleyiciler) {
            d.seferSecildi(sefer, koltukNo);
        }
    }

    public void durum(String mesaj, boolean hata) {
        for (Dinleyici d : dinleyiciler) {
            d.durumMesaji(mesaj, hata);
        }
    }

    // ---------------- OZET BILGILER (ana ekrandaki kartlar icin) ----------------

    public int toplamBiletSayisi() {
        int toplam = 0;
        for (Sefer s = liste.head; s != null; s = s.next) {
            toplam += biletYoneticisi.doluKoltukSayisi(s);
        }
        return toplam;
    }

    public int toplamKoltukSayisi() {
        int toplam = 0;
        for (Sefer s = liste.head; s != null; s = s.next) {
            toplam += s.koltuklar.length;
        }
        return toplam;
    }

    public double toplamGelir() {   // satilan biletlerin fiyatlari toplami
        double toplam = 0;
        for (Sefer s = liste.head; s != null; s = s.next) {
            toplam += biletYoneticisi.doluKoltukSayisi(s) * s.fiyat;
        }
        return toplam;
    }
}