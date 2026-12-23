package otobusrezervasyon;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

// verilerin projeye ozel .bus uzantili metin dosyasinda saklanmasi
//
// dosya bicimi (her satir ';' ile ayrilir):
//   SEFER;seferNo;kalkis;varis;tarih;saat;fiyat;koltukSayisi
//   BILET;biletNo;koltukNo;tcNo;ad;soyad;telefon      <- ustundeki son SEFER satirina aittir
// BILET satirinin geri kalani Bilet.dosyaSatiri() ile yazilir, Bilet.satirdanOlustur() ile okunur (2. ogrenci)
//
// sartname: program acilirken dosyadaki TUM veriler toplu olarak veri yapisina (bagli liste + koltuk dizileri) yuklenir.
// degisiklikler veri yapisi uzerinde yapilir, kaydederken veri yapisinin TAMAMI dosyaya bastan yazilir.

public class DosyaYoneticisi {

    public static final String VARSAYILAN_DOSYA = "sistem_verileri.bus";
    private static final String ORNEK_VERILER = "ornek_veriler.bus";   // src icindeki ornek veri dosyasi (3. ogrenci)

    private final String DOSYA_ADI;
    private String sonMesaj = "";
    private int uyariSayisi = 0;

    public DosyaYoneticisi() {
        this(VARSAYILAN_DOSYA);
    }

    public DosyaYoneticisi(String dosyaAdi) {
        this.DOSYA_ADI = dosyaAdi;
    }

    public String getDosyaAdi() {
        return DOSYA_ADI;
    }

    public String getSonMesaj() {
        return sonMesaj;
    }

    public int getUyariSayisi() {   // son yuklemede atlanan (bozuk) satir sayisi
        return uyariSayisi;
    }

    // ---------------- OKUMA ----------------

    public SeferListesi verileriYukle() {
        File dosya = new File(DOSYA_ADI);

        if (dosya.exists()) {
            try (BufferedReader oku = new BufferedReader(new InputStreamReader(new FileInputStream(dosya), StandardCharsets.UTF_8))) {
                SeferListesi liste = satirlariOku(oku);
                sonMesaj = DOSYA_ADI + " dosyasindan " + sonMesaj;
                System.out.println(sonMesaj);
                return liste;
            } catch (IOException e) {
                sonMesaj = "dosya okunamadi: " + e.getMessage() + ", bos sistem basliyor.";
                System.out.println(sonMesaj);
                return new SeferListesi();
            }
        }

        // ilk acilis: veri dosyasi yoksa ornek veriler yuklenir (sonraki kayitta veri dosyasi olusur)
        InputStream ornek = DosyaYoneticisi.class.getResourceAsStream(ORNEK_VERILER);
        if (ornek != null) {
            try (BufferedReader oku = new BufferedReader(new InputStreamReader(ornek, StandardCharsets.UTF_8))) {
                SeferListesi liste = satirlariOku(oku);
                sonMesaj = "veri dosyasi yok, ornek veriler yuklendi: " + sonMesaj;
                System.out.println(sonMesaj);
                return liste;
            } catch (IOException e) {
                // asagida bos sistemle devam edilir
            }
        }

        sonMesaj = "dosya yok, bos sistem basliyor.";
        System.out.println(sonMesaj);
        return new SeferListesi();
    }

    private SeferListesi satirlariOku(BufferedReader oku) throws IOException {
        SeferListesi liste = new SeferListesi();
        Sefer sonSefer = null;   // BILET satirlari bu sefere eklenir
        int seferSayisi = 0, biletSayisi = 0, satirNo = 0;
        uyariSayisi = 0;

        String satir;
        while ((satir = oku.readLine()) != null) {
            satirNo++;
            satir = satir.replace("\uFEFF", "").trim();   // bazi editorlerin dosya basina ekledigi gorunmez isaret
            if (satir.isEmpty() || satir.startsWith("#")) {   // bos satirlar ve aciklamalar atlanir
                continue;
            }

            String[] parca = satir.split(";", 2);   // satir tipi ve geri kalani
            if (parca[0].equals("SEFER")) {
                String[] p = satir.split(";", -1);
                sonSefer = null;
                if (p.length != 8) {
                    uyari(satirNo, "sefer satirinda 8 alan olmali");
                    continue;
                }
                try {
                    Sefer sefer = new Sefer(Integer.parseInt(p[1].trim()), p[2].trim(), p[3].trim(), p[4].trim(), p[5].trim(),
                            Double.parseDouble(p[6].trim()), Integer.parseInt(p[7].trim()));
                    if (liste.seferEkle(sefer)) {
                        sonSefer = sefer;
                        seferSayisi++;
                    } else {
                        uyari(satirNo, "ayni sefer numarasi tekrar ediyor");
                    }
                } catch (IllegalArgumentException e) {   // sayi olmayan alanlar ve Sefer'in reddettigi bilgiler (NumberFormatException da bunun alt sinifi)
                    uyari(satirNo, e.getMessage());
                }

            } else if (parca[0].equals("BILET") && parca.length == 2) {
                if (sonSefer == null) {
                    uyari(satirNo, "biletin ait oldugu sefer yok");
                    continue;
                }
                Bilet bilet = Bilet.satirdanOlustur(parca[1]);
                if (bilet == null) {
                    uyari(satirNo, "bilet satiri bozuk");
                    continue;
                }
                Yolcu y = bilet.getYolcu();
                String yolcuHatasi = Yolcu.hataBul(y.getTcNo(), y.getAd(), y.getSoyad(), y.getTelefon());
                int k = bilet.getKoltukNo();
                if (yolcuHatasi != null) {
                    uyari(satirNo, yolcuHatasi);
                } else if (k < 0 || k >= sonSefer.koltuklar.length) {
                    uyari(satirNo, "koltuk numarasi seferin koltuk sayisi disinda");
                } else if (sonSefer.koltuklar[k] != null) {
                    uyari(satirNo, "koltuk zaten dolu");
                } else {
                    sonSefer.koltuklar[k] = bilet;   // dizi indeksine dogrudan yerlestirme, O(1)
                    biletSayisi++;
                }

            } else {
                uyari(satirNo, "satir anlasilamadi");
            }
        }

        sonMesaj = seferSayisi + " sefer ve " + biletSayisi + " bilet yuklendi" + (uyariSayisi > 0 ? " (" + uyariSayisi + " bozuk satir atlandi)" : "");
        return liste;
    }

    private void uyari(int satirNo, String sebep) {
        uyariSayisi++;
        System.out.println("uyari: satir " + satirNo + " atlandi - " + sebep);
    }

    // ---------------- YAZMA ----------------

    // veri yapisindaki tum veriler dosyaya bastan (toplu olarak) yazilir. basariliysa true
    public boolean verileriKaydet(SeferListesi liste) {
        File dosya = new File(DOSYA_ADI);
        File gecici = new File(DOSYA_ADI + ".tmp");   // once gecici dosyaya yazilir, yazma yarida kesilirse eski veriler bozulmaz

        try (BufferedWriter yaz = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(gecici), StandardCharsets.UTF_8))) {
            yaz.write("# Otobus Rezervasyon Sistemi veri dosyasi - program tarafindan yazilir, elle degistirmeyin");
            yaz.newLine();
            int seferSayisi = 0, biletSayisi = 0;
            for (Sefer s = liste.head; s != null; s = s.next) {   // bagli liste bastan sona gezilir
                yaz.write("SEFER;" + s.seferNo + ";" + s.kalkis + ";" + s.varis + ";" + s.tarih + ";" + s.saat + ";" + s.fiyat + ";" + s.koltuklar.length);
                yaz.newLine();
                seferSayisi++;
                for (int k = 0; k < s.koltuklar.length; k++) {   // seferin koltuk dizisindeki dolu koltuklar
                    if (s.koltuklar[k] != null) {
                        yaz.write("BILET;" + s.koltuklar[k].dosyaSatiri());
                        yaz.newLine();
                        biletSayisi++;
                    }
                }
            }
            yaz.close();
            Files.move(gecici.toPath(), dosya.toPath(), StandardCopyOption.REPLACE_EXISTING);   // gecici dosya asil dosyanin yerine gecer
            sonMesaj = seferSayisi + " sefer ve " + biletSayisi + " bilet " + DOSYA_ADI + " dosyasina kaydedildi";
            System.out.println(sonMesaj);
            return true;
        } catch (IOException e) {
            sonMesaj = "kaydederken hata: " + e.getMessage();
            System.out.println(sonMesaj);
            gecici.delete();
            return false;
        }
    }

    // TEST
    public static void main(String[] args) throws IOException {
        DosyaYoneticisi dy = new DosyaYoneticisi("test_verileri.bus");

        System.out.println("-----ILK ACILIS (dosya yok, ornek veriler)------");
        SeferListesi liste = dy.verileriYukle();
        liste.seferleriGoruntule();

        System.out.println("-----KAYDET VE GERI YUKLE------");
        new BiletYoneticisi().biletKes(liste.seferBul(426), new Bilet(4, new Yolcu("13579246801", "Deniz", "Yurt", "5551112233")));
        dy.verileriKaydet(liste);
        SeferListesi yuklenen = dy.verileriYukle();
        System.out.println("426 seferinin 5. koltugu: " + yuklenen.seferBul(426).koltuklar[4].getYolcu());   // Deniz Yurt bekleniyor
        Bilet yeni = new Bilet(0, new Yolcu("11122233344", "Ali", "Veli", "5550000000"));
        System.out.println("yuklemeden sonra yeni bilet no: " + yeni.getBiletNo());   // dosyadaki en buyuk numaranin bir fazlasi

        System.out.println("-----BOZUK SATIRLAR------");
        Files.writeString(new File("test_verileri.bus").toPath(), String.join("\n",
                "SEFER;500;Van;Rize;1/1/2027;10:00;100.0;10",
                "BILET;B900;3;11122233344;Ali;Veli;5550000000",
                "BILET;B901;3;22233344455;Ayse;Kaya;5551112222",      // ayni koltuk: atlanmali
                "BILET;B902;99;33344455566;Can;Ak;5552223333",        // koltuk sayisi disinda: atlanmali
                "SEFER;501;Van;Rize;31/2/2027;10:00;100.0;10",             // gecersiz tarih: atlanmali
                "BILET;B903;1;44455566677;Ece;Su;5553334444",          // sefer yok: atlanmali
                "SEFER;502;Mus;Ordu;2/2/2027;abc;100.0;10",                // gecersiz saat: atlanmali
                "rastgele bir satir"), StandardCharsets.UTF_8);
        dy.verileriYukle();
        System.out.println("atlanan satir sayisi: " + dy.getUyariSayisi());   // 6 bekleniyor

        new File("test_verileri.bus").delete();
    }
}
