package otobusrezervasyon;

import java.util.Locale;

public class SiralamaArama {

	// ---------------- SIRALAMA (SELECTION SORT) ----------------
	// HER ADIMDA LİSTENİN KALAN KISMINDAKİ EN KÜÇÜK (AZALANDA EN BÜYÜK) ELEMAN BULUNUR VE O ANKİ DÜĞÜMLE YER DEĞİŞTİRİR.
	// KARMAŞIKLIK: O(n²). DÜĞÜMLERİN next BAĞLANTILARI DEĞİŞMEZ, SADECE İÇLERİNDEKİ VERİLER TAKAS EDİLİR (head VE tail BOZULMAZ).

	public static final int FIYAT = 0;      // BİLET FİYATI
	public static final int SAAT = 1;       // SADECE KALKIŞ SAATİ
	public static final int TARIH_SAAT = 2; // ÖNCE TARİH, AYNI GÜNDEKİLER İÇİN SAAT
	public static final int DOLULUK = 3;    // SATILAN BİLET ORANI

	public static final String[] KRITER_ADLARI = { "Fiyat", "Kalkış saati", "Tarih ve saat", "Doluluk oranı" }; // ARAYÜZDEKİ SEÇENEKLER İÇİN

	private final BiletYoneticisi biletYoneticisi = new BiletYoneticisi(); // DOLULUK ORANINI 2. ÖĞRENCİNİN SINIFI HESAPLAR

	public void sirala(SeferListesi liste, int kriter, boolean artan) {
		for (Sefer i = liste.head; i != null; i = i.next) {
			Sefer secilen = i; // ARTANDA EN KÜÇÜK, AZALANDA EN BÜYÜK
			for (Sefer j = i.next; j != null; j = j.next) {
				int fark = karsilastir(j, secilen, kriter);
				if (artan ? fark < 0 : fark > 0) {
					secilen = j;
				}
			}
			if (secilen != i) {
				takasEt(i, secilen);
			}
		}
	}

	// ESKİ METOTLAR AYNEN ÇALIŞMAYA DEVAM EDER (ARTAN SIRA)
	public void fiyataGoreSirala(SeferListesi liste) {
		sirala(liste, FIYAT, true);
	}

	public void saateGoreSirala(SeferListesi liste) {
		sirala(liste, SAAT, true);
	}

	// a, b'DEN KÜÇÜKSE NEGATİF, EŞİTSE 0, BÜYÜKSE POZİTİF
	private int karsilastir(Sefer a, Sefer b, int kriter) {
		switch (kriter) {
			case FIYAT:
				return Double.compare(a.fiyat, b.fiyat);
			case SAAT:
				return Integer.compare(dakikaya(a.saat), dakikaya(b.saat));
			case TARIH_SAAT:
				int gunFarki = Integer.compare(gune(a.tarih), gune(b.tarih));
				return gunFarki != 0 ? gunFarki : Integer.compare(dakikaya(a.saat), dakikaya(b.saat));
			case DOLULUK:
				return Double.compare(biletYoneticisi.dolulukOrani(a), biletYoneticisi.dolulukOrani(b));
			default:
				return 0;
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

	private int gune(String tarih) { // "12/3/2027" -> 20270312. BÖYLECE TARİHLER SAYI OLARAK KARŞILAŞTIRILABİLİR
		try {
			String[] p = tarih.split("/");
			return Integer.parseInt(p[2].trim()) * 10000 + Integer.parseInt(p[1].trim()) * 100 + Integer.parseInt(p[0].trim());
		} catch (Exception e) {
			return Integer.MAX_VALUE; // HATALI TARİH YAZILMIŞSA LİSTENİN SONUNA GİDER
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
		return adSoyad.contains(arananSade); // "ahmet", "yilmaz" VEYA "ahmet yilmaz" HEPSİ BULUR
	}

	public Sefer biletinSeferi(SeferListesi liste, Bilet bilet) { // BİLETİN HANGİ SEFERİN KOLTUK DİZİSİNDE OLDUĞUNU BULUR (ARAMA SONUÇLARINDA SEFERİ GÖSTERMEK İÇİN)
		for (Sefer s = liste.head; s != null; s = s.next) {
			for (int k = 0; k < s.koltuklar.length; k++) {
				if (s.koltuklar[k] == bilet) {
					return s;
				}
			}
		}
		return null;
	}

	// ---------------- SORGULAMA ----------------

	public Sefer[] seferSorgula(SeferListesi liste, String kalkis, String varis) { // GÜZERGAHA UYAN SEFERLER. BOŞ BIRAKILAN ALAN "HER YER" DEMEKTİR
		String k = (kalkis == null) ? "" : sadelestir(kalkis.trim());
		String v = (varis == null) ? "" : sadelestir(varis.trim());

		int sayi = 0; // 1. TUR: UYGUN SEFERLERİ SAY
		for (Sefer s = liste.head; s != null; s = s.next) {
			if (guzergahUyuyor(s, k, v)) {
				sayi++;
			}
		}
		Sefer[] sonuc = new Sefer[sayi]; // 2. TUR: DİZİYİ DOLDUR
		int i = 0;
		for (Sefer s = liste.head; s != null; s = s.next) {
			if (guzergahUyuyor(s, k, v)) {
				sonuc[i++] = s;
			}
		}
		System.out.println((k.isEmpty() ? "(her yer)" : kalkis) + " -> " + (v.isEmpty() ? "(her yer)" : varis) + ": " + sayi + " sefer bulundu.");
		return sonuc;
	}

	private boolean guzergahUyuyor(Sefer s, String kalkisSade, String varisSade) {
		boolean kalkisUyuyor = kalkisSade.isEmpty() || sadelestir(s.kalkis).contains(kalkisSade); // "ist" YAZINCA "İstanbul" DA BULUNUR
		boolean varisUyuyor = varisSade.isEmpty() || sadelestir(s.varis).contains(varisSade);
		return kalkisUyuyor && varisUyuyor;
	}

	public String[] sehirler(SeferListesi liste) { // SEFERLERDE GEÇEN BÜTÜN ŞEHİRLER, TEKRARSIZ (ARAYÜZDEKİ ŞEHİR SEÇME KUTULARI İÇİN)
		String[] gecici = new String[liste.seferSayisi() * 2]; // EN FAZLA HER SEFERDEN 2 ŞEHİR
		int sayi = 0;
		for (Sefer s = liste.head; s != null; s = s.next) {
			String[] ikili = { s.kalkis, s.varis };
			for (String sehir : ikili) {
				boolean varMi = false;
				for (int i = 0; i < sayi; i++) { // DAHA ÖNCE EKLENDİ Mİ? (DOĞRUSAL ARAMA)
					if (sadelestir(gecici[i]).equals(sadelestir(sehir))) {
						varMi = true;
						break;
					}
				}
				if (!varMi) {
					gecici[sayi++] = sehir;
				}
			}
		}
		String[] sonuc = new String[sayi]; // TAM BOYUTLU DİZİYE KOPYALA
		for (int i = 0; i < sayi; i++) {
			sonuc[i] = gecici[i];
		}
		return sonuc;
	}

	// "AYŞE", "Ayşe", "ayse" GİBİ YAZIMLAR AYNI KABUL EDİLSİN DİYE HARFLERİ KÜÇÜLTÜP TÜRKÇE KARAKTERLERİ SADELEŞTİRİR.
	// Locale.ROOT: TÜRKÇE BİLGİSAYARDA toLowerCase() "I" HARFİNİ "ı" YAPIYOR, ARAMA BOZULMASIN DİYE DİL KURALI KULLANILMAZ.
	// "̇": "İ" KÜÇÜLTÜLÜNCE OLUŞAN GÖRÜNMEZ NOKTA İŞARETİ, SİLİNİR.
	static String sadelestir(String metin) {
		return metin.toLowerCase(Locale.ROOT).replace("̇", "").replace('ı', 'i').replace('ş', 's').replace('ğ', 'g')
				.replace('ü', 'u').replace('ö', 'o').replace('ç', 'c');
	}

	private String biletBilgisi(Sefer s, Bilet b) {
		return "Bilet " + b.getBiletNo() + " | Sefer " + s.seferNo + " (" + s.kalkis + " -> " + s.varis + ", " + s.tarih + " " + s.saat
				+ ") | Koltuk " + (b.getKoltukNo() + 1) + " | Yolcu: " + b.getYolcu();
	}

	// TEST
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

		System.out.println("\n===== SIRALAMA =====");
		sa.fiyataGoreSirala(liste);
		liste.seferleriGoruntule(); // 423, 424, 421, 422 BEKLENİYOR
		sa.saateGoreSirala(liste);
		liste.seferleriGoruntule(); // 424, 423, 421, 422 BEKLENİYOR
		System.out.println("423 koltuk 0: " + liste.seferBul(423).koltuklar[0].getYolcu()); // SIRALAMADAN SONRA HÂLÂ AYŞE

		sa.sirala(liste, FIYAT, false);
		liste.seferleriGoruntule(); // AZALAN FİYAT: 422, 421, 424, 423 BEKLENİYOR
		sa.sirala(liste, TARIH_SAAT, true);
		liste.seferleriGoruntule(); // TARİH: 421 (12/3), 424 (13/3), 423 (1/4), 422 (23/6) BEKLENİYOR
		sa.sirala(liste, DOLULUK, false);
		System.out.println("En dolu sefer: " + liste.head.seferNo); // 423 (1/40) BEKLENİYOR, 421 1/46 DAHA AZ DOLU
		System.out.println("tail hâlâ listenin sonunda mı: " + (liste.tail.next == null)); // true

		Yolcu ahmet2 = new Yolcu("66644499911", "Ahmet", "Kaya", "5554592144");
		by.biletKes(liste.seferBul(422), new Bilet(3, ahmet2)); // B3 (AYNI İSİMLİ İKİNCİ YOLCU, ARAMA TESTİ İÇİN)

		System.out.println("\n===== BİLET NO İLE ARAMA =====");
		sa.biletNoIleAra(liste, "B1"); // 421, KOLTUK 6 BEKLENİYOR
		sa.biletNoIleAra(liste, "b2"); // BÜYÜK/KÜÇÜK HARF FARK ETMEZ, 423 BEKLENİYOR
		sa.biletNoIleAra(liste, "B99"); // BULUNAMADI BEKLENİYOR
		sa.biletNoIleAra(liste, ""); // BOŞ ARAMA HATASI BEKLENİYOR
		System.out.println("B2'nin seferi: " + sa.biletinSeferi(liste, sa.biletNoIleAra(liste, "B2")).seferNo); // 423

		System.out.println("\n===== YOLCU ADI İLE ARAMA =====");
		System.out.println("'ahmet' sonuç sayısı: " + sa.yolcuAdiIleAra(liste, "ahmet").length); // 2 (AHMET YILMAZ VE AHMET KAYA)
		System.out.println("'ayse' sonuç sayısı: " + sa.yolcuAdiIleAra(liste, "ayse").length); // 1 (TÜRKÇE KARAKTERSİZ YAZIM DA BULUR)
		System.out.println("'YILMAZ' sonuç sayısı: " + sa.yolcuAdiIleAra(liste, "YILMAZ").length); // 1 (SOYADLA DA BULUR)
		System.out.println("'Zeynep' sonuç sayısı: " + sa.yolcuAdiIleAra(liste, "Zeynep").length); // 0

		System.out.println("\n===== SEFER SORGULAMA =====");
		System.out.println(sa.seferSorgula(liste, "malatya", "istanbul").length); // 2 (Istanbul VE İstanbul)
		System.out.println(sa.seferSorgula(liste, "", "Bursa").length); // 1 (KALKIŞ BOŞ = HER YER)
		System.out.println(sa.seferSorgula(liste, "ist", "").length); // 0 (İSTANBUL'DAN KALKAN SEFER YOK)
		System.out.println(sa.seferSorgula(liste, "Van", "Ankara").length); // 0
		String[] sehirler = sa.sehirler(liste);
		System.out.println("Şehirler (" + sehirler.length + "): " + String.join(", ", sehirler)); // Istanbul VE İstanbul TEK SAYILIR: 5 ŞEHİR
	}
}
