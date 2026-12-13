package otobusrezervasyon;

public class Bilet {

	private static int sayac = 0; // OLUŞTURULAN EN BÜYÜK BİLET NUMARASI. TÜM BİLETLER İÇİN ORTAK (STATİC) OLDUĞU İÇİN AYNI NUMARA İKİ KEZ VERİLMEZ.

	private String biletNo;
	private int koltukNo;
	private Yolcu yolcu;

	public Bilet(int koltukNo, Yolcu yolcu) {	//YENİ BİLET İÇİN YAPILANDIRICI. BİLET NUMARASI OTOMATİK VERİLİR (B1, B2, B3...)
		this("B" + (sayac + 1), koltukNo, yolcu);
	}

	public Bilet(String biletNo, int koltukNo, Yolcu yolcu) {	//BİLET NUMARASI BELLİ OLAN BİLET İÇİN (ÖRN. DOSYADAN YÜKLERKEN)
		this.biletNo = biletNo;
		this.koltukNo = koltukNo;
		this.yolcu = yolcu;
		sayacGuncelle(biletNo);
	}

	private static void sayacGuncelle(String biletNo) { // DOSYADAN B7 GİBİ BİR BİLET YÜKLENİRSE SONRAKİ YENİ BİLET B8 DEN DEVAM ETSİN DİYE SAYACI İLERLETİR
		if (biletNo == null || !biletNo.startsWith("B")) {
			return;
		}
		try {
			int numara = Integer.parseInt(biletNo.substring(1));
			if (numara > sayac) {
				sayac = numara;
			}
		} catch (NumberFormatException e) {
			// B İLE BAŞLAYIP SAYI İLE DEVAM ETMEYEN NUMARALAR SAYACI ETKİLEMEZ
		}
	}

	public String getBiletNo() {
		return biletNo;
	}

	public int getKoltukNo() {
		return koltukNo;
	}

	void setKoltukNo(int koltukNo) { // PUBLIC DEĞİL: KOLTUK NO SADECE DİZİDEKİ YERİ DEĞİŞİNCE DEĞİŞMELİ, BUNU DA SADECE BiletYoneticisi.koltukDegistir YAPAR
		this.koltukNo = koltukNo;
	}

	public Yolcu getYolcu() {
		return yolcu;
	}

	// ---------------- DOSYA SATIRI ----------------
	// BİÇİM: biletNo;koltukNo;tcNo;ad;soyad;telefon   (ÖRN. B3;12;11122233344;Ahmet;Yılmaz;5551234567)
	// DosyaYoneticisi BİLETİ HANGİ SEFERİN ALTINA YAZACAĞINI KENDİSİ BİLİR, BU SATIR SADECE BİLETİN KENDİ BİLGİLERİNİ TAŞIR.

	public String dosyaSatiri() {
		return biletNo + ";" + koltukNo + ";" + yolcu.dosyaSatiri(); // YOLCU KISMINI Yolcu SINIFI KENDİSİ YAZAR
	}

	public static Bilet satirdanOlustur(String satir) { // dosyaSatiri() İLE YAZILAN SATIRI GERİ BİLETE ÇEVİRİR. BİÇİM BOZUKSA null
		if (satir == null) {
			return null;
		}
		String[] p = satir.split(";", 3); // EN FAZLA 3 PARÇA: biletNo, koltukNo VE GERİSİ (YOLCU SATIRI)
		if (p.length != 3) {
			return null;
		}
		try {
			int koltukNo = Integer.parseInt(p[1].trim());
			Yolcu yolcu = Yolcu.satirdanOlustur(p[2]);
			if (yolcu == null) {
				return null;
			}
			return new Bilet(p[0].trim(), koltukNo, yolcu); // BİLET NO KORUNUR, SAYAÇ İLERİ ALINIR (sayacGuncelle)
		} catch (NumberFormatException e) {
			return null;
		}
	}

}
