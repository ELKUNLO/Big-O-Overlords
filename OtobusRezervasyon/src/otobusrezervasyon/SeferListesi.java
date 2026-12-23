package otobusrezervasyon;

public class SeferListesi {

    Sefer head;   // listenin basi
    Sefer tail;   // listenin sonu (O(1) ekleme icin)

    private String sonMesaj = "";   // son islemin sonucu (arayuz kullaniciya bu mesaji gosterir)

    public SeferListesi() {
        this.head = null;
        this.tail = null;
    }

    public String getSonMesaj() {
        return sonMesaj;
    }

    private void mesaj(String metin) {   // mesaji hem konsola yazar hem de arayuz icin saklar
        sonMesaj = metin;
        System.out.println(metin);
    }

    public boolean seferEkle(Sefer yeniSefer) {
        if (yeniSefer == null) {
            mesaj("Hata: bos sefer eklenemez");
            return false;
        }
        if (seferBul(yeniSefer.seferNo) != null) {
            mesaj("Hata: " + yeniSefer.seferNo + " numarali sefer zaten var!");
            return false;
        }

        if (head == null) {
            head = yeniSefer;
            tail = yeniSefer;
        } else {
            tail.next = yeniSefer;
            tail = yeniSefer;
        }
        sonMesaj = yeniSefer.seferNo + " numarali sefer eklendi";
        return true;
    }

    public void seferleriGoruntule() {
        if (head == null) {
            System.out.println("sefer bulunmamaktadir");
            return;
        }

        Sefer temp = head;
        System.out.println("\n --- MEVCUT SEFERLER ---");
        while (temp != null) {
            System.out.println("Sefer No : " + temp.seferNo
                    + " |Guzergah : " + temp.kalkis + " -> " + temp.varis
                    + " |Tarih : " + temp.tarih
                    + " |Saat : " + temp.saat
                    + " |Fiyat : " + temp.fiyat + " TL"
                    + " |Koltuk Sayisi : " + temp.koltuklar.length);
            temp = temp.next;
        }
        System.out.println(" --------------------------\n");
    }

    public Sefer seferBul(int seferNo) {   // sefer numarasina gore listeyi bastan sona gezer, bulamazsa null doner
        Sefer temp = head;
        while (temp != null) {
            if (temp.seferNo == seferNo) {
                return temp;
            }
            temp = temp.next;
        }
        return null;
    }

    // koltuk sayisi degismeden guncelleme
    public boolean seferGuncelle(int seferNo, String kalkis, String varis, String tarih, String saat, double fiyat) {
        Sefer bulunan = seferBul(seferNo);
        if (bulunan == null) {
            mesaj("Hata: " + seferNo + " numarali sefer bulunamadi");
            return false;
        }
        return seferGuncelle(seferNo, kalkis, varis, tarih, saat, fiyat, bulunan.koltuklar.length);
    }

    // koltuk sayisi da degistirilebilir. sefer numarasi listedeki anahtar oldugu icin degismez
    public boolean seferGuncelle(int seferNo, String kalkis, String varis, String tarih, String saat, double fiyat, int koltukSayisi) {
        Sefer bulunan = seferBul(seferNo);
        if (bulunan == null) {
            mesaj("Hata: " + seferNo + " numarali sefer bulunamadi");
            return false;
        }
        String hata = Sefer.hataBul(seferNo, kalkis, varis, tarih, saat, fiyat, koltukSayisi);   // yeni sefer eklerken kullanilan kurallarin aynisi
        if (hata != null) {
            mesaj("Hata: " + hata);
            return false;
        }

        // koltuk sayisi kuculuyorsa, disarida kalacak koltuklarda yolcu olmamali
        for (int k = koltukSayisi; k < bulunan.koltuklar.length; k++) {
            if (bulunan.koltuklar[k] != null) {
                mesaj("Hata: koltuk sayisi " + koltukSayisi + " yapilamaz, " + (k + 1) + ". koltuk dolu ("
                        + bulunan.koltuklar[k].getBiletNo() + ")");
                return false;
            }
        }

        bulunan.kalkis = kalkis.trim();
        bulunan.varis = varis.trim();
        bulunan.tarih = tarih.trim();
        bulunan.saat = saat.trim();
        bulunan.fiyat = fiyat;

        if (koltukSayisi != bulunan.koltuklar.length) {
            // dizinin boyutu sonradan degismez: yeni boyutta dizi acilir, biletler ayni koltuk numaralarina kopyalanir
            Bilet[] yeniKoltuklar = new Bilet[koltukSayisi];
            for (int k = 0; k < Math.min(koltukSayisi, bulunan.koltuklar.length); k++) {
                yeniKoltuklar[k] = bulunan.koltuklar[k];
            }
            bulunan.koltuklar = yeniKoltuklar;
        }
        mesaj(seferNo + " numarali sefer guncellendi");
        return true;
    }

    public boolean seferSil(int seferNo) {
        if (head == null) {
            mesaj("Hata: sefer listesi bos, silinecek sefer yok");
            return false;
        }

        BiletYoneticisi by = new BiletYoneticisi();

        if (head.seferNo == seferNo) {
            if (by.doluKoltukSayisi(head) > 0) {
                mesaj("Hata: " + seferNo + " numarali seferde satilmis biletler var, silinemez");
                return false;
            }
            head = head.next;
            if (head == null) {
                tail = null;
            }
            mesaj(seferNo + " numarali sefer basariyla silindi");
            return true;
        }

        Sefer temp = head;
        while (temp.next != null && temp.next.seferNo != seferNo) {
            temp = temp.next;
        }

        if (temp.next == null) {
            mesaj("Hata: " + seferNo + " numarali sefer bulunamadi");
            return false;
        }

        if (by.doluKoltukSayisi(temp.next) > 0) {
            mesaj("Hata: " + seferNo + " numarali seferde satilmis biletler var, silinemez!");
            return false;
        }

        if (temp.next == tail) {
            tail = temp;
        }

        temp.next = temp.next.next;
        mesaj(seferNo + " numarali sefer basariyla silindi");
        return true;
    }

    // Arayuz (GUI) tablosu icin yardimci metotlar
    public int seferSayisi() {
        int sayac = 0;
        Sefer temp = head;
        while (temp != null) {
            sayac++;
            temp = temp.next;
        }
        return sayac;
    }

    public Sefer[] seferleriDiziyeAktar() {
        Sefer[] dizi = new Sefer[seferSayisi()];
        Sefer temp = head;
        int i = 0;
        while (temp != null) {
            dizi[i] = temp;
            i++;
            temp = temp.next;
        }
        return dizi;
    }

    public int yeniSeferNo() {   // listedeki en buyuk sefer numarasinin bir fazlasi (arayuzde yeni sefer icin oneri)
        int enBuyuk = 0;
        for (Sefer temp = head; temp != null; temp = temp.next) {
            if (temp.seferNo > enBuyuk) {
                enBuyuk = temp.seferNo;
            }
        }
        return enBuyuk + 1;
    }

    // TEST
    public static void main(String[] args) {
        SeferListesi liste = new SeferListesi();

        Sefer sefer_1 = new Sefer(421, "Malatya", "Istanbul", "12/3/2027", "14:00", 2000, 46);
        Sefer sefer_2 = new Sefer(422, "Malatya", "Bursa", "23/6/2027", "18:30", 2200, 27);

        liste.seferEkle(sefer_1);
        liste.seferEkle(sefer_2);
        liste.seferEkle(new Sefer(421, "Malatya", "Ankara", "15/3/2027", "10:00", 1500, 30)); // ayni seferNo hatasi vermeli
        System.out.println("Yeni sefer icin onerilen no: " + liste.yeniSeferNo()); // 423 bekleniyor

        System.out.println("-----DOGRULAMA TESTI------");
        System.out.println(Sefer.hataBul(430, "Van", "Van", "1/1/2027", "10:00", 500, 40));   // ayni sehir hatasi
        System.out.println(Sefer.hataBul(430, "Van", "Ankara", "31/2/2027", "10:00", 500, 40));   // gecersiz tarih hatasi
        System.out.println(Sefer.hataBul(430, "Van", "Ankara", "1/1/2027", "25:00", 500, 40));   // gecersiz saat hatasi
        System.out.println(Sefer.hataBul(430, "Van", "Ankara", "1/1/2027", "9:15", 500, 40));   // null (hata yok)
        System.out.println(Sefer.hataBul(430, "123", "Ankara", "1/1/2027", "10:00", 500, 40));   // sehir yerine rakam hatasi
        System.out.println(Sefer.hataBul(430, "Ank4ra", "Van", "1/1/2027", "10:00", 500, 40));   // sehirde rakam hatasi
        System.out.println(Sefer.hataBul(430, "Van", "Ankara", "1/1/2027", "10:00", Double.NaN, 40));   // fiyat NaN hatasi
        System.out.println(Sefer.hataBul(430, "Van", "Ankara", "1/1/2027", "10:00", 1500000, 40));   // fiyat ust sinir hatasi
        System.out.println("12/3/2020 gecmis mi: " + Sefer.gecmisTarihMi("12/3/2020") + ", 12/3/2099 gecmis mi: " + Sefer.gecmisTarihMi("12/3/2099"));   // true, false
        try {
            new Sefer(430, "Van", "Ankara", "1/1/2027", "10:00", 500, 0);   // 0 koltuk: sefer olusmamali
        } catch (IllegalArgumentException e) {
            System.out.println("Sefer olusmadi: " + e.getMessage());
        }

        System.out.println("-----GUNCELLEME TESTI------");
        liste.seferGuncelle(422, "Malatya", "Izmir", "25/6/2027", "19:00", 2400);
        liste.seferGuncelle(422, "Malatya", "Izmir", "25/6/2027", "99:00", 2400);   // gecersiz saat, guncellenmemeli
        System.out.println("Arayuzun gosterecegi mesaj: " + liste.getSonMesaj());
        liste.seferleriGoruntule();

        System.out.println("-----BILETLI SEFER SILME TESTI------");
        BiletYoneticisi by = new BiletYoneticisi();
        Yolcu y1 = new Yolcu("11122233344", "Ahmet", "Yilmaz", "5551234567");
        by.biletKes(sefer_1, new Bilet(5, y1));
        liste.seferSil(421); // bilet oldugu icin silmemeli

        System.out.println("-----KOLTUK SAYISI GUNCELLEME TESTI------");
        liste.seferGuncelle(421, "Malatya", "Istanbul", "12/3/2027", "14:00", 2000, 3);   // 6. koltuk dolu, 3'e dusurulemez
        liste.seferGuncelle(421, "Malatya", "Istanbul", "12/3/2027", "14:00", 2000, 20);   // 46 -> 20 olmali
        System.out.println("421 koltuk sayisi: " + sefer_1.koltuklar.length + ", 6. koltuk hala: " + sefer_1.koltuklar[5].getYolcu());

        System.out.println("-----BILETSIZ SEFER SILME TESTI------");
        liste.seferSil(422); // biletsiz oldugu icin silmeli
        liste.seferleriGoruntule();
    }
}
