package otobusrezervasyon;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class Sefer {

    public static final int EN_FAZLA_KOLTUK = 60;   // bir otobuste olabilecek en fazla koltuk (giris kontrolu icin)
    public static final double EN_YUKSEK_FIYAT = 100000;   // bilet fiyati icin ust sinir (yanlislikla fazla sifir yazilmasin)

    int seferNo;
    String kalkis;
    String varis;
    String tarih;
    String saat;
    double fiyat;
    
    Bilet[] koltuklar;   //boyutu otobusun koltuk sayisi kadar, koltuk sayisi = koltuklar.length

    Sefer next;

    public Sefer(int seferNo, String kalkis, String varis, String tarih, String saat, double fiyat, int koltukSayisi){
        String hata = hataBul(seferNo, kalkis, varis, tarih, saat, fiyat, koltukSayisi);   // hatali sefer hic olusmasin
        if (hata != null) {
            throw new IllegalArgumentException(hata);
        }
        this.seferNo = seferNo;
        this.kalkis = kalkis;
        this.varis = varis;
        this.tarih = tarih;
        this.saat = saat;
        this.fiyat = fiyat;

        this.koltuklar = new Bilet[koltukSayisi];   //her otobusun koltuk sayisi farkli olabilir

        this.next = null;
    }

    public String ekranTarihi() {   // dosyadaki 2/3/2027 bicimini ekranda 02.03.2027 olarak gostermek icin
        String[] p = tarih.split("/");
        if (p.length != 3) {
            return tarih;
        }
        return (p[0].length() == 1 ? "0" : "") + p[0] + "." + (p[1].length() == 1 ? "0" : "") + p[1] + "." + p[2];
    }

    // ---------------- DOGRULAMA ----------------
    // statik metotlar: sefer nesnesi olusturulmadan once girilen bilgileri kontrol etmek icin
    // (arayuz, dosyadan yukleme ve seferGuncelle ayni kurallari kullanir)

    public static boolean tarihGecerliMi(String tarih) {   // gg/aa/yyyy, takvimde olan bir gun olmali (31/2/2027 gecersiz)
        if (tarih == null) {
            return false;
        }
        try {
            LocalDate.parse(tarih.trim(), DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean saatGecerliMi(String saat) {   // ss:dd, 00:00 - 23:59 arasi ("9:15" de olur)
        return saat != null && saat.trim().matches("([01]?\\d|2[0-3]):[0-5]\\d");
    }

    public static boolean yerAdiGecerliMi(String yer) {   // 2-30 karakter, sadece harf ve bosluk ("123", "Ank4ra", "!!!" gecersiz)
        if (yer == null) {
            return false;
        }
        String y = yer.trim();
        if (y.length() < 2 || y.length() > 30) {
            return false;
        }
        for (int i = 0; i < y.length(); i++) {
            char c = y.charAt(i);
            if (!Character.isLetter(c) && c != ' ') {   // rakam, ';' ve diger isaretler reddedilir
                return false;
            }
        }
        return true;
    }

    public static boolean gecmisTarihMi(String tarih) {   // bugunden onceki bir gun mu? (yeni sefer eklerken kullanilir)
        if (!tarihGecerliMi(tarih)) {
            return false;
        }
        LocalDate gun = LocalDate.parse(tarih.trim(), DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT));
        return gun.isBefore(LocalDate.now());
    }

    // tum alanlari kontrol eder: hata yoksa null, varsa ilk hatanin aciklamasi
    public static String hataBul(int seferNo, String kalkis, String varis, String tarih, String saat, double fiyat, int koltukSayisi) {
        if (seferNo <= 0) {
            return "Sefer numarasi 0'dan buyuk olmali.";
        }
        if (kalkis == null || kalkis.trim().isEmpty() || varis == null || varis.trim().isEmpty()) {
            return "Kalkis ve varis yeri bos olamaz.";
        }
        if (!yerAdiGecerliMi(kalkis) || !yerAdiGecerliMi(varis)) {
            return "Kalkis ve varis yeri 2-30 harf olmali, rakam ve isaret iceremez (orn. Malatya).";
        }
        if (kalkis.trim().equalsIgnoreCase(varis.trim())) {
            return "Kalkis ve varis yeri ayni olamaz.";
        }
        if (!tarihGecerliMi(tarih)) {
            return "Tarih gg/aa/yyyy biciminde ve gecerli bir gun olmali (orn. 12/3/2027).";
        }
        if (!saatGecerliMi(saat)) {
            return "Saat ss:dd biciminde olmali (orn. 14:00).";
        }
        if (Double.isNaN(fiyat) || fiyat <= 0 || fiyat > EN_YUKSEK_FIYAT) {   // NaN: "NaN" yazilirsa parseDouble kabul ediyor
            return "Fiyat 0 ile " + (int) EN_YUKSEK_FIYAT + " TL arasinda olmali.";
        }
        if (koltukSayisi <= 0 || koltukSayisi > EN_FAZLA_KOLTUK) {
            return "Koltuk sayisi 1 ile " + EN_FAZLA_KOLTUK + " arasinda olmali.";
        }
        return null;
    }
}
