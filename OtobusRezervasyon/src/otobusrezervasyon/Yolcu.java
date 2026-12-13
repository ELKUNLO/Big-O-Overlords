package otobusrezervasyon;

public class Yolcu {

	private  final String tcNo;  // TC KİMLİK NUMARASI KİŞİYE AİTDİR DEĞİŞEMEZ O YÜZDEN FİNAL VE SET METODU BULUNMUYOR.
	private String ad; //KİŞİSEL BİLGİLER PRİVATE SAKLANIR
	private String soyad;//KİŞİSEL BİLGİLER PRİVATE SAKLANIR
	private String telefon;//KİŞİSEL BİLGİLER PRİVATE SAKLANIR

	public Yolcu(String tcNo, String ad, String soyad, String telefon) { 	//YAPICI (CONSTRUCTOR).
		this.tcNo = tcNo;
		this.ad = ad;
		this.soyad = soyad;
		this.telefon = telefon;
	}

	public String getAd() {
		return ad;
	}

	public void setAd(String ad) {
		this.ad = ad;
	}

	public String getSoyad() {
		return soyad;
	}

	public void setSoyad(String soyad) {
		this.soyad = soyad;
	}

	public String getTelefon() {
		return telefon;
	}

	public void setTelefon(String telefon) {
		this.telefon = telefon;
	}

	public String getTcNo() {
		return tcNo;
	}

	@Override
	public String toString() { // EKRANDA GÖSTERMEK İÇİN OKUNAKLI METİN
		return ad + " " + soyad + " (TC: " + tcNo + ", Tel: " + telefon + ")";
	}

	public String dosyaSatiri() { // YOLCU BİLGİLERİNİ DOSYAYA YAZMAK İÇİN ALANLARI ';' İLE AYIRIR: tcNo;ad;soyad;telefon
		return tcNo + ";" + ad + ";" + soyad + ";" + telefon;
	}

	public static Yolcu satirdanOlustur(String satir) { // dosyaSatiri() İLE YAZILAN SATIRI GERİ YOLCU NESNESİNE ÇEVİRİR. BİÇİM BOZUKSA null
		if (satir == null) {
			return null;
		}
		String[] p = satir.split(";", -1); // -1: SONDAKİ BOŞ ALANLAR DA SAYILSIN
		if (p.length != 4) {
			return null;
		}
		return new Yolcu(p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim());
	}

	// ---------------- DOĞRULAMA ----------------
	// STATİK METOTLAR: NESNE OLUŞTURMADAN ÖNCE GİRİLEN BİLGİLERİ KONTROL ETMEK İÇİN (MENÜ, GUI, BiletYoneticisi AYNI KURALLARI KULLANIR)

	public static boolean tcGecerliMi(String tcNo) { // 11 HANELİ, SADECE RAKAM, 0 İLE BAŞLAMAZ
		if (tcNo == null || tcNo.length() != 11 || tcNo.charAt(0) == '0') {
			return false;
		}
		for (int i = 0; i < tcNo.length(); i++) {
			if (!Character.isDigit(tcNo.charAt(i))) {
				return false;
			}
		}
		return true;
	}

	public static boolean isimGecerliMi(String isim) { // BOŞ OLAMAZ, SADECE HARF VE BOŞLUK (TÜRKÇE HARFLER DAHİL, ÖRN. "Ayşe Nur")
		if (isim == null || isim.trim().isEmpty()) {
			return false;
		}
		for (int i = 0; i < isim.length(); i++) {
			char c = isim.charAt(i);
			if (!Character.isLetter(c) && c != ' ') { // RAKAM VE ';' GİBİ İŞARETLER DOSYA BİÇİMİNİ DE BOZACAĞI İÇİN REDDEDİLİR
				return false;
			}
		}
		return true;
	}

	public static boolean telefonGecerliMi(String telefon) { // 5XXXXXXXXX (10 HANE) VEYA 05XXXXXXXXX (11 HANE)
		if (telefon == null) {
			return false;
		}
		String numara = telefon.startsWith("0") ? telefon.substring(1) : telefon;
		if (numara.length() != 10 || numara.charAt(0) != '5') {
			return false;
		}
		for (int i = 0; i < numara.length(); i++) {
			if (!Character.isDigit(numara.charAt(i))) {
				return false;
			}
		}
		return true;
	}

	public static String hataBul(String tcNo, String ad, String soyad, String telefon) { // TÜM ALANLARI KONTROL EDER: HATA YOKSA null, VARSA İLK HATANIN AÇIKLAMASI
		if (!tcGecerliMi(tcNo)) {
			return "TC No 11 haneli olmalı, sadece rakam içermeli ve 0 ile başlamamalı.";
		}
		if (!isimGecerliMi(ad)) {
			return "Ad boş olamaz ve sadece harf içermeli.";
		}
		if (!isimGecerliMi(soyad)) {
			return "Soyad boş olamaz ve sadece harf içermeli.";
		}
		if (!telefonGecerliMi(telefon)) {
			return "Telefon 5XXXXXXXXX biçiminde 10 haneli olmalı (başında 0 olabilir).";
		}
		return null;
	}
}
