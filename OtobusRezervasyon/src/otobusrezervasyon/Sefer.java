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
        if (koltukSayisi <= 0) {
            throw new IllegalArgumentException("Koltuk sayisi 0'dan buyuk olmali: " + koltukSayisi);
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
