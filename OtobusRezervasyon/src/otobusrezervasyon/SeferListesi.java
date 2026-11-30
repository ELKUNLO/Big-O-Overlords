package otobusrezervasyon;

public class SeferListesi {

    Sefer head;   // listenin basi
    Sefer tail;   // listenin sonu (O(1) ekleme icin)

    public SeferListesi() {
        this.head = null;
        this.tail = null;
    }

    public boolean seferEkle(Sefer yeniSefer) {
        if (yeniSefer == null) {
            System.out.println("Hata: bos sefer eklenemez");
            return false;
        }
        if (seferBul(yeniSefer.seferNo) != null) {
            System.out.println("Hata: " + yeniSefer.seferNo + " numarali sefer zaten var!");
            return false;
        }

        if (head == null) {
            head = yeniSefer;
            tail = yeniSefer;
        } else {
            tail.next = yeniSefer;
            tail = yeniSefer;
        }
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

    public boolean seferGuncelle(int seferNo, String kalkis, String varis, String tarih, String saat, double fiyat) {
        Sefer bulunan = seferBul(seferNo);
        if (bulunan == null) {
            System.out.println("Hata: " + seferNo + " numarali sefer bulunamadi");
            return false;
        }
        if (fiyat <= 0 || kalkis == null || kalkis.trim().isEmpty() || varis == null || varis.trim().isEmpty()) {
            System.out.println("Hata: girilen sefer bilgileri gecersiz!");
            return false;
        }

        bulunan.kalkis = kalkis;
        bulunan.varis = varis;
        bulunan.tarih = tarih;
        bulunan.saat = saat;
        bulunan.fiyat = fiyat;
        System.out.println(seferNo + " numarali sefer guncellendi");
        return true;
    }

    public boolean seferSil(int seferNo) {
        if (head == null) {
            System.out.println("Hata... : sefer listesi bos, silinecek sefer yok");
            return false;
        }

        BiletYoneticisi by = new BiletYoneticisi();

        if (head.seferNo == seferNo) {
            if (by.doluKoltukSayisi(head) > 0) {
                System.out.println("Hata: " + seferNo + " numarali seferde satilmis biletler var, silinemez");
                return false;
            }
            head = head.next;
            if (head == null) {
                tail = null;
            }
            System.out.println(seferNo + " numarali sefer basariyla silindi");
            return true;
        }

        Sefer temp = head;
        while (temp.next != null && temp.next.seferNo != seferNo) {
            temp = temp.next;
        }
        
        if (temp.next == null) {
            System.out.println("Hata : " + seferNo + " numarali sefer bulunamadi");
            return false;
        }
        
        if (by.doluKoltukSayisi(temp.next) > 0) {
            System.out.println("Hata: " + seferNo + " numarali seferde satilmis biletler var, silinemez!");
            return false;
        }

        if (temp.next == tail) {
            tail = temp;
        }
        
        temp.next = temp.next.next;
        System.out.println(seferNo + " numarali sefer basariyla silindi");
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

    // TEST
    public static void main(String[] args) {
        SeferListesi liste = new SeferListesi();

        Sefer sefer_1 = new Sefer(421, "Malatya", "Istanbul", "12/3/2027", "14:00", 2000, 46);
        Sefer sefer_2 = new Sefer(422, "Malatya", "Bursa", "23/6/2027", "18:30", 2200, 27);

        liste.seferEkle(sefer_1);
        liste.seferEkle(sefer_2);
        liste.seferEkle(new Sefer(421, "Malatya", "Ankara", "15/3/2027", "10:00", 1500, 30)); // ayni seferNo hatasi vermeli

        System.out.println("-----GUNCELLEME TESTI------");
        liste.seferGuncelle(422, "Malatya", "Izmir", "25/6/2027", "19:00", 2400);
        liste.seferleriGoruntule();

        System.out.println("-----BILETLI SEFER SILME TESTI------");
        BiletYoneticisi by = new BiletYoneticisi();
        Yolcu y1 = new Yolcu("11122233344", "Ahmet", "Yilmaz", "5551234567");
        by.biletKes(sefer_1, new Bilet(5, y1));
        liste.seferSil(421); // bilet oldugu icin silmemeli

        System.out.println("-----BILETSIZ SEFER SILME TESTI------");
        liste.seferSil(422); // biletsiz oldugu icin silmeli
        liste.seferleriGoruntule();
    }
}