package otobusrezervasyon;

public class Sefer {

    int seferNo;
    String kalkis;
    String varis;
    String tarih;
    String saat;
    double fiyat;
    
    Bilet[] koltuklar;   //boyutu otobusun koltuk sayisi kadar, koltuk sayisi = koltuklar.length

    Sefer next;

    public Sefer(int seferNo, String kalkis, String varis, String tarih, String saat, double fiyat, int koltukSayisi){
        if (seferNo <= 0) {
            throw new IllegalArgumentException("Sefer numarasi 0'dan buyuk olmali: " + seferNo);
        }
        if (koltukSayisi <= 0) {
            throw new IllegalArgumentException("Koltuk sayisi 0'dan buyuk olmali: " + koltukSayisi);
        }
        if (fiyat <= 0) {
            throw new IllegalArgumentException("Fiyat 0'dan buyuk olmali: " + fiyat);
        }
        if (kalkis == null || kalkis.trim().isEmpty() || varis == null || varis.trim().isEmpty()) {
            throw new IllegalArgumentException("Kalkis ve varis yeri bos olamaz!");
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
}
