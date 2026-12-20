package otobusrezervasyon;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

// QR KODUN İÇİNE KONAN BİLET LİNKİ (2. ÖĞRENCİ)
//
// QR OKUTULUNCA TELEFONDA GITHUB PAGES'TEKİ BİLET SAYFASI (docs/bilet/index.html) AÇILIR.
// SAYFANIN VERİTABANI YOK: BİLET BİLGİLERİ LİNKİN İÇİNDE TAŞINIR, SAYFA ONLARI OKUYUP BİLETİ ÇİZER.
// ÖRNEK: https://elkunlo.github.io/Big-O-Overlords/bilet/?n=B12&s=421&k=Malatya&v=İstanbul&t=12.03.2027&h=14:00&o=6&y=Ahmet+Y.&f=2000&d=7F3K-21Q9
//
// LİNKE TC, TELEFON VE E-POSTA KONMAZ: QR'I OKUTAN HERKES LİNKİ GÖREBİLİR. SOYAD DA KISALTILIR (Ahmet Y.).
// PARAMETRE ADLARI KISA TUTULUR, LİNK NE KADAR KISA OLURSA QR O KADAR SADE OLUR VE KOLAY OKUNUR.

public class BiletLinki {

	public static final String VARSAYILAN_ADRES = "https://elkunlo.github.io/Big-O-Overlords/bilet/";

	static String sayfaAdresi() { // bilet_ayarlari.properties İÇİNDE bilet.sayfasi YAZILIYSA O KULLANILIR (ÖRN. ADRES DEĞİŞİRSE)
		Properties p = AyarDosyasi.oku("bilet_ayarlari.properties");
		String adres = (p == null) ? null : p.getProperty("bilet.sayfasi");
		return (adres == null || adres.isBlank()) ? VARSAYILAN_ADRES : adres.trim();
	}

	public static String linkUret(Sefer sefer, Bilet bilet) {
		return sayfaAdresi()
				+ "?n=" + kodla(bilet.getBiletNo())
				+ "&s=" + sefer.seferNo
				+ "&k=" + kodla(sefer.kalkis)
				+ "&v=" + kodla(sefer.varis)
				+ "&t=" + kodla(sefer.ekranTarihi())
				+ "&h=" + kodla(sefer.saat)
				+ "&o=" + (bilet.getKoltukNo() + 1) // KULLANICININ GÖRDÜĞÜ KOLTUK NO (1'DEN BAŞLAR)
				+ "&y=" + kodla(bilet.getYolcu().kisaAd())
				+ "&f=" + fiyatYazisi(sefer.fiyat)
				+ "&d=" + kodla(BiletDogrulama.kodUret(sefer, bilet));
	}

	private static String kodla(String deger) { // TÜRKÇE KARAKTER VE BOŞLUKLAR LİNKTE GÜVENLE TAŞINSIN (UTF-8, ÖRN. İ -> %C4%B0)
		return URLEncoder.encode(deger, StandardCharsets.UTF_8);
	}

	private static String fiyatYazisi(double fiyat) { // 2000.0 -> "2000", 1500.5 -> "1500.5"
		return fiyat == Math.floor(fiyat) ? String.valueOf((long) fiyat) : String.valueOf(fiyat);
	}

	// QR'DAN OKUNAN LİNK "BİLET DOĞRULA" PENCERESİNE YAPIŞTIRILIRSA BİLET NO VE KODU İÇİNDEN ÇIKARIR.
	// LİNK DEĞİLSE VEYA İÇİNDE n VE d YOKSA null DÖNER.
	public static String[] linktenBiletNoVeKod(String metin) {
		if (metin == null || !metin.contains("?")) {
			return null;
		}
		String biletNo = null, kod = null;
		for (String parca : metin.substring(metin.indexOf('?') + 1).split("&")) {
			int esittir = parca.indexOf('=');
			if (esittir <= 0) {
				continue;
			}
			String ad = parca.substring(0, esittir);
			String deger = URLDecoder.decode(parca.substring(esittir + 1), StandardCharsets.UTF_8);
			if (ad.equals("n")) {
				biletNo = deger;
			} else if (ad.equals("d")) {
				kod = deger;
			}
		}
		return (biletNo == null || kod == null) ? null : new String[] { biletNo, kod };
	}
}
