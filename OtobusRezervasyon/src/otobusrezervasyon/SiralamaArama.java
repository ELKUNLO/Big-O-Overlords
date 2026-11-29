package otobusrezervasyon;

import java.util.Locale;

public class SiralamaArama {
public void fiyataGoreSirala(SeferListesi liste) {
		for (Sefer i = liste.head; i != null; i = i.next) {
			Sefer enKucuk = i;
			for (Sefer j = i.next; j != null; j = j.next) {
				if (j.fiyat < enKucuk.fiyat) {
					enKucuk = j;
				}
			}
			if (enKucuk != i) {
				takasEt(i, enKucuk);
			}
		}
	}

	public void saateGoreSirala(SeferListesi liste) {
		for (Sefer i = liste.head; i != null; i = i.next) {
			Sefer enErken = i;
			for (Sefer j = i.next; j != null; j = j.next) {
				if (dakikaya(j.saat) < dakikaya(enErken.saat)) {
					enErken = j;
				}
			}
			if (enErken != i) {
				takasEt(i, enErken);
			}
		}
	}

	private int dakikaya(String saat) { // "9:05" GİBİ SAATLER DE DOĞRU SIRALANSIN DİYE SAATİ DAKİKAYA ÇEVİRİR
		try {
			String[] parca = saat.split(":");
			return Integer.parseInt(parca[0].trim()) * 60 + Integer.parseInt(parca[1].trim());
		} catch (Exception e) {
			return Integer.MAX_VALUE; // HATALI SAAT YAZILMIŞSA LİSTENİN SONUNA GİDER
		}
	}

	private void takasEt(Sefer a, Sefer b) { // İKİ DÜĞÜMÜN VERİLERİNİ DEĞİŞTİRİR, next REFERANSLARINA DOKUNMAZ
		int seferNo = a.seferNo;		a.seferNo = b.seferNo;		b.seferNo = seferNo;
		String kalkis = a.kalkis;		a.kalkis = b.kalkis;		b.kalkis = kalkis;
		String varis = a.varis;			a.varis = b.varis;			b.varis = varis;
		String tarih = a.tarih;			a.tarih = b.tarih;			b.tarih = tarih;
		String saat = a.saat;			a.saat = b.saat;			b.saat = saat;
		double fiyat = a.fiyat;			a.fiyat = b.fiyat;			b.fiyat = fiyat;
		Bilet[] koltuklar = a.koltuklar; a.koltuklar = b.koltuklar;	b.koltuklar = koltuklar;
	}

	// ---------------- ARAMA (DOĞRUSAL ARAMA) ----------------
	// BAĞLI LİSTEDE İNDEKSLE DOĞRUDAN ERİŞİM OLMADIĞI İÇİN SEFERLER BAŞTAN SONA GEZİLİR
	// HER SEFERİN KOLTUK DİZİSİ DE TEK TEK TARANIR

	public Bilet biletNoIleAra(SeferListesi liste, String biletNo) { // BULURSA BİLETİ, BULAMAZSA null DÖNDÜRÜR
		if (biletNo == null || biletNo.trim().isEmpty()) {
			System.out.println("Hata: Aranacak bilet numarası boş!");
			return null;
		}
		for (Sefer s = liste.head; s != null; s = s.next) { //  BAĞLI LİSTEDEKİ SEFERLER
			for (int k = 0; k < s.koltuklar.length; k++) { //  SEFERİN KOLTUK DİZİSİ
				Bilet b = s.koltuklar[k];
				if (b != null && b.getBiletNo().equalsIgnoreCase(biletNo.trim())) { // "b3" İLE "B3" AYNI KABUL EDİLİR
					System.out.println("Bulundu -> " + biletBilgisi(s, b));
					return b; // BİLET NUMARASI BENZERSİZ OLDUĞU İÇİN İLK BULUNANDA DURULUR
				}
			}
		}
		System.out.println(biletNo + " numaralı bilet bulunamadı.");
		return null;
	}

	public Bilet[] yolcuAdiIleAra(SeferListesi liste, String aranan) { // AD VEYA SOYADIN İÇİNDE GEÇİYORSA BULUR, BULUNAN BİLETLERİ DİZİ OLARAK DÖNDÜRÜR
		if (aranan == null || aranan.trim().isEmpty()) {
			System.out.println("Hata: Aranacak isim boş!");
			return new Bilet[0];
		}
		String arananSade = sadelestir(aranan.trim());

		// AYNI İSİMDE BİRDEN FAZLA YOLCU OLABİLİR. KAÇ SONUÇ OLDUĞU ÖNCEDEN BİLİNMEDİĞİ İÇİN
		// 1. TURDA SONUÇLAR SAYILIR, 2. TURDA O BOYUTTA DİZİ AÇILIP DOLDURULUR (HAZIR ArrayList KULLANILMADAN)
		int sayi = 0;
		for (Sefer s = liste.head; s != null; s = s.next) {
			for (int k = 0; k < s.koltuklar.length; k++) {
				if (yolcuEslesiyor(s.koltuklar[k], arananSade)) {
					sayi++;
				}
			}
		}
		Bilet[] sonuc = new Bilet[sayi];
		int i = 0;
		for (Sefer s = liste.head; s != null; s = s.next) {
			for (int k = 0; k < s.koltuklar.length; k++) {
				if (yolcuEslesiyor(s.koltuklar[k], arananSade)) {
					sonuc[i++] = s.koltuklar[k];
					System.out.println("Bulundu -> " + biletBilgisi(s, s.koltuklar[k]));
				}
			}
		}
		if (sayi == 0) {
			System.out.println("\"" + aranan + "\" adına kayıtlı bilet bulunamadı.");
		}
		return sonuc;
	}

	private boolean yolcuEslesiyor(Bilet b, String arananSade) {
		if (b == null || b.getYolcu() == null) {
			return false;
		}
		String adSoyad = sadelestir(b.getYolcu().getAd() + " " + b.getYolcu().getSoyad());
		return adSoyad.contains(arananSade); // 
	}

	// "AYŞE", "Ayşe", "ayse" GİBİ YAZIMLAR AYNI KABUL EDİLSİN DİYE HARFLERİ KÜÇÜLTÜP TÜRKÇE KARAKTERLERİ SADELEŞTİRİR.
	// Locale.ROOT: TÜRKÇE BİLGİSAYARDA toLowerCase() "I" HARFİNİ "ı" YAPIYOR, ARAMA BOZULMASIN DİYE DİL KURALI KULLANILMAZ.
	static String sadelestir(String metin) {
		return metin.toLowerCase(Locale.ROOT).replace("̇", "").replace('ı', 'i').replace('ş', 's').replace('ğ', 'g')
				.replace('ü', 'u').replace('ö', 'o').replace('ç', 'c');
	}

	private String biletBilgisi(Sefer s, Bilet b) {
		return "Bilet " + b.getBiletNo() + " | Sefer " + s.seferNo + " (" + s.kalkis + " -> " + s.varis + ", " + s.tarih + " " + s.saat
				+ ") | Koltuk " + b.getKoltukNo() + " | Yolcu: " + b.getYolcu();
	}

public static void main(String[] args) {
		SeferListesi liste = new SeferListesi();
		liste.seferEkle(new Sefer(421, "Malatya", "Istanbul", "12/3/2027", "14:00", 2000, 46));
		liste.seferEkle(new Sefer(422, "Malatya", "Bursa", "23/6/2027", "18:30", 2200, 27));
		liste.seferEkle(new Sefer(423, "Ankara", "Izmir", "1/4/2027", "9:15", 1500, 40));
		liste.seferEkle(new Sefer(424, "Malatya", "İstanbul", "13/3/2027", "07:45", 1800, 30));

		BiletYoneticisi by = new BiletYoneticisi();
		Yolcu ahmet = new Yolcu("11122233344", "Ahmet", "Yılmaz", "5551234567");
		Yolcu ayse = new Yolcu("55566677788", "Ayşe", "Demir", "5559876543");
		by.biletKes(liste.seferBul(421), new Bilet(5, ahmet)); // B1
		by.biletKes(liste.seferBul(423), new Bilet(0, ayse)); // B2

		SiralamaArama sa = new SiralamaArama();

		sa.fiyataGoreSirala(liste);
		liste.seferleriGoruntule(); // 423, 424, 421, 422 BEKLENİYOR
		sa.saateGoreSirala(liste);
		liste.seferleriGoruntule(); // 424, 423, 421, 422 BEKLENİYOR
		System.out.println("423 koltuk 0: " + liste.seferBul(423).koltuklar[0].getYolcu()); // SIRALAMADAN SONRA HÂLÂ AYŞE

		Yolcu ahmet2 = new Yolcu("66644499911", "Ahmet", "Kaya", "5554592144");
		by.biletKes(liste.seferBul(422), new Bilet(3, ahmet2)); // B3 (AYNI İSİMLİ İKİNCİ YOLCU, ARAMA TESTİ İÇİN)

		System.out.println("\n===== BİLET NO İLE ARAMA =====");
		sa.biletNoIleAra(liste, "B1"); // 421, KOLTUK 5 BEKLENİYOR
		sa.biletNoIleAra(liste, "b2"); // BÜYÜK/KÜÇÜK HARF FARK ETMEZ, 423 BEKLENİYOR
		sa.biletNoIleAra(liste, "B99"); // BULUNAMADI BEKLENİYOR
		sa.biletNoIleAra(liste, ""); // BOŞ ARAMA HATASI BEKLENİYOR

		System.out.println("\n===== YOLCU ADI İLE ARAMA =====");
		System.out.println("'ahmet' sonuç sayısı: " + sa.yolcuAdiIleAra(liste, "ahmet").length); // 2 (AHMET YILMAZ VE AHMET KAYA)
		System.out.println("'ayse' sonuç sayısı: " + sa.yolcuAdiIleAra(liste, "ayse").length); // 1 (TÜRKÇE KARAKTERSİZ YAZIM DA BULUR)
		System.out.println("'YILMAZ' sonuç sayısı: " + sa.yolcuAdiIleAra(liste, "YILMAZ").length); // 1 (SOYADLA DA BULUR)
		System.out.println("'Zeynep' sonuç sayısı: " + sa.yolcuAdiIleAra(liste, "Zeynep").length); // 0
    }
}