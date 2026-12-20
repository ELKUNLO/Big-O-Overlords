package otobusrezervasyon;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import java.util.Properties;

// BİLET DOĞRULAMA KODU (2. ÖĞRENCİ)
//
// HER BİLETİN KENDİ BİLGİLERİNDEN ÜRETİLEN 8 KARAKTERLİK BİR KODU VARDIR, ÖRN. 7F3K-21Q9.
// KOD; BİLET NO, SEFER NO, TARİH, SAAT, KOLTUK, YOLCUNUN TC'Sİ VE GİZLİ BİR ANAHTARDAN SHA-256 İLE HESAPLANIR.
//  - SHA-256 TEK YÖNLÜDÜR: KODDAN TC VEYA DİĞER BİLGİLER GERİ ÇIKARILAMAZ.
//  - GİZLİ ANAHTAR BİLİNMEDEN DOĞRU KOD ÜRETİLEMEZ, YANİ SAHTE BİLET YAPILAMAZ.
//  - BİLETİN BİR BİLGİSİ DEĞİŞİRSE (ÖRN. KOLTUK) KOD DA DEĞİŞİR, ESKİ BİLET GEÇERSİZ OLUR.
// DOĞRULAMADA BİLET, BAĞLI LİSTE VE KOLTUK DİZİLERİNDE DOĞRUSAL ARAMAYLA BULUNUP KOD YENİDEN HESAPLANIR.

public class BiletDogrulama {

	public static final int GECERLI = 0; // BİLET VAR, KOD TUTUYOR
	public static final int KOD_YANLIS = 1; // BİLET VAR AMA KOD TUTMUYOR: SAHTE VEYA ESKİ (DEĞİŞMİŞ) BİLET
	public static final int BILET_YOK = 2; // BU NUMARADA BİLET YOK: YANLIŞ NUMARA VEYA İPTAL EDİLMİŞ BİLET

	private static final String AYAR_DOSYASI = "bilet_ayarlari.properties";
	private static final String GELISTIRME_ANAHTARI = "BigO-gelistirme-anahtari"; // AYAR DOSYASI YOKSA KULLANILIR (SADECE DENEME İÇİN)
	private static final String KOD_HARFLERI = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // 32 KARAKTER. KARIŞAN 0/O VE 1/I YOK

	private static String anahtar = null;

	static String gizliAnahtar() { // BİR KEZ OKUNUR, SONRA HATIRLANIR
		if (anahtar == null) {
			Properties p = AyarDosyasi.oku(AYAR_DOSYASI);
			String a = (p == null) ? null : p.getProperty("gizli.anahtar");
			if (a == null || a.isBlank()) {
				System.out.println("Uyarı: " + AYAR_DOSYASI + " bulunamadı veya gizli.anahtar boş, geliştirme anahtarı kullanılıyor.");
				anahtar = GELISTIRME_ANAHTARI;
			} else {
				anahtar = a.trim();
			}
		}
		return anahtar;
	}

	public static boolean gercekAnahtarVarMi() { // ARAYÜZDE "GELİŞTİRME ANAHTARI KULLANILIYOR" UYARISI İÇİN
		return !gizliAnahtar().equals(GELISTIRME_ANAHTARI);
	}

	public static String kodUret(Sefer sefer, Bilet bilet) {
		String girdi = bilet.getBiletNo() + "|" + sefer.seferNo + "|" + sefer.tarih + "|" + sefer.saat + "|" + bilet.getKoltukNo() + "|"
				+ bilet.getYolcu().getTcNo() + "|" + gizliAnahtar();
		byte[] ozet;
		try {
			ozet = MessageDigest.getInstance("SHA-256").digest(girdi.getBytes(StandardCharsets.UTF_8)); // 32 BAYTLIK ÖZET
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 bu Java sürümünde yok", e); // HER JAVA'DA BULUNUR, PRATİKTE OLMAZ
		}
		StringBuilder kod = new StringBuilder();
		for (int i = 0; i < 8; i++) { // İLK 8 BAYTIN HER BİRİ 32 HARFTEN BİRİNE ÇEVRİLİR (256 / 32 = 8, HER HARF EŞİT OLASILIKLI)
			kod.append(KOD_HARFLERI.charAt((ozet[i] & 0xFF) % KOD_HARFLERI.length()));
			if (i == 3) {
				kod.append('-'); // OKUMASI KOLAY OLSUN: 7F3K-21Q9
			}
		}
		return kod.toString();
	}

	static String sadelestir(String kod) { // "7f3k 21q9", "7F3K-21Q9" -> "7F3K21Q9"
		StringBuilder s = new StringBuilder();
		for (char c : kod.toUpperCase(Locale.ROOT).toCharArray()) {
			if (Character.isLetterOrDigit(c)) {
				s.append(c);
			}
		}
		return s.toString();
	}

	// DOĞRULAMA SONUCU: DURUM VE (VARSA) BULUNAN BİLET İLE SEFERİ
	public static class Sonuc {
		public final int durum;
		public final Bilet bilet;
		public final Sefer sefer;

		Sonuc(int durum, Bilet bilet, Sefer sefer) {
			this.durum = durum;
			this.bilet = bilet;
			this.sefer = sefer;
		}
	}

	public static Sonuc dogrula(SeferListesi liste, String biletNo, String kod) {
		if (biletNo == null || biletNo.isBlank() || kod == null || kod.isBlank()) {
			return new Sonuc(BILET_YOK, null, null);
		}
		SiralamaArama sa = new SiralamaArama();
		Bilet bilet = sa.biletNoIleAra(liste, biletNo.trim()); // BAĞLI LİSTEDE VE KOLTUK DİZİLERİNDE DOĞRUSAL ARAMA (3. ÖĞRENCİ)
		if (bilet == null) {
			return new Sonuc(BILET_YOK, null, null);
		}
		Sefer sefer = sa.biletinSeferi(liste, bilet);
		boolean tutuyor = sadelestir(kodUret(sefer, bilet)).equals(sadelestir(kod)); // KOD BİLETİN GÜNCEL BİLGİLERİNDEN YENİDEN HESAPLANIR
		return new Sonuc(tutuyor ? GECERLI : KOD_YANLIS, bilet, sefer);
	}

	// TEST
	public static void main(String[] args) {
		SeferListesi liste = new SeferListesi();
		liste.seferEkle(new Sefer(421, "Malatya", "İstanbul", "12/3/2027", "14:00", 2000, 46));
		liste.seferEkle(new Sefer(422, "Malatya", "Bursa", "23/6/2027", "18:30", 2200, 27));
		BiletYoneticisi by = new BiletYoneticisi();
		Bilet b1 = new Bilet(5, new Yolcu("11122233344", "Ahmet", "Yılmaz", "5551234567", "ahmet@gmail.com"));
		Bilet b2 = new Bilet(5, new Yolcu("55566677788", "Ayşe", "Demir", "5559876543", "ayse@gmail.com"));
		by.biletKes(liste.seferBul(421), b1);
		by.biletKes(liste.seferBul(422), b2);

		String kod1 = kodUret(liste.seferBul(421), b1);
		String kod2 = kodUret(liste.seferBul(422), b2);
		System.out.println("\n===== KOD ÜRETME =====");
		System.out.println(b1.getBiletNo() + " kodu: " + kod1 + " | " + b2.getBiletNo() + " kodu: " + kod2); // FARKLI KODLAR
		System.out.println("Tekrar üretince aynı mı: " + kod1.equals(kodUret(liste.seferBul(421), b1))); // true

		System.out.println("\n===== DOĞRULAMA (0=GEÇERLİ, 1=KOD YANLIŞ, 2=BİLET YOK) =====");
		System.out.println("Doğru kod: " + dogrula(liste, b1.getBiletNo(), kod1).durum); // 0
		System.out.println("Küçük harf, tiresiz: " + dogrula(liste, b1.getBiletNo().toLowerCase(), kod1.toLowerCase().replace("-", "")).durum); // 0
		System.out.println("Başka biletin kodu: " + dogrula(liste, b1.getBiletNo(), kod2).durum); // 1
		String bozuk = (kod1.charAt(0) == 'A' ? "B" : "A") + kod1.substring(1);
		System.out.println("Bir harfi değişmiş kod: " + dogrula(liste, b1.getBiletNo(), bozuk).durum); // 1
		System.out.println("Olmayan bilet: " + dogrula(liste, "B999", kod1).durum); // 2

		System.out.println("\n===== BİLET DEĞİŞİNCE =====");
		by.koltukDegistir(liste.seferBul(421), 5, 10);
		System.out.println("Koltuk değişti, eski kod: " + dogrula(liste, b1.getBiletNo(), kod1).durum); // 1 (ESKİ BİLET GEÇERSİZ)
		System.out.println("Yeni kod: " + kodUret(liste.seferBul(421), b1) + " -> " + dogrula(liste, b1.getBiletNo(), kodUret(liste.seferBul(421), b1)).durum); // 0
		by.biletIptal(liste.seferBul(422), 5);
		System.out.println("İptal edilen bilet: " + dogrula(liste, b2.getBiletNo(), kod2).durum); // 2
		System.out.println("Gerçek anahtar var mı: " + gercekAnahtarVarMi()); // AYAR DOSYASI YOKSA false
	}
}
