package otobusrezervasyon;

public class Yolcu {

	private  final String tcNo;  // TC KİMLİK NUMARASI KİŞİYE AİTDİR DEĞİŞEMEZ O YÜZDEN FİNAL VE SET METODU BULUNMUYOR.
	private String ad; //KİŞİSEL BİLGİLER PRİVATE SAKLANIR
	private String soyad;//KİŞİSEL BİLGİLER PRİVATE SAKLANIR
	private String telefon;//KİŞİSEL BİLGİLER PRİVATE SAKLANIR
	private String email; // BİLETİN VE QR KODUN GÖNDERİLECEĞİ ADRES. ESKİ KAYITLARDA BOŞ ("") OLABİLİR

	public Yolcu(String tcNo, String ad, String soyad, String telefon, String email) { 	//YAPICI (CONSTRUCTOR).
		this.tcNo = tcNo;
		this.ad = ad;
		this.soyad = soyad;
		this.telefon = telefon;
		this.email = (email == null) ? "" : email.trim();
	}

	public Yolcu(String tcNo, String ad, String soyad, String telefon) { // E-POSTASIZ YAPICI: ESKİ KODLAR VE ESKİ DOSYA KAYITLARI İÇİN
		this(tcNo, ad, soyad, telefon, "");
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

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = (email == null) ? "" : email.trim();
	}

	public boolean emailVarMi() {
		return !email.isEmpty();
	}

	@Override
	public String toString() { // EKRANDA GÖSTERMEK İÇİN OKUNAKLI METİN
		return ad + " " + soyad + " (TC: " + tcNo + ", Tel: " + telefon + (emailVarMi() ? ", E-posta: " + email : "") + ")";
	}

	public String kisaAd() { // QR VE BİLET SAYFASI İÇİN: "Ahmet Yılmaz" -> "Ahmet Y." (SOYADIN TAMAMI GÖSTERİLMEZ)
		return ad + " " + (soyad.isEmpty() ? "" : soyad.substring(0, 1) + ".");
	}

	public String dosyaSatiri() { // YOLCU BİLGİLERİNİ DOSYAYA YAZMAK İÇİN ALANLARI ';' İLE AYIRIR: tcNo;ad;soyad;telefon;email
		return tcNo + ";" + ad + ";" + soyad + ";" + telefon + ";" + email;
	}

	public static Yolcu satirdanOlustur(String satir) { // dosyaSatiri() İLE YAZILAN SATIRI GERİ YOLCU NESNESİNE ÇEVİRİR. BİÇİM BOZUKSA null
		if (satir == null) {
			return null;
		}
		String[] p = satir.split(";", -1); // -1: SONDAKİ BOŞ ALANLAR DA SAYILSIN
		if (p.length == 4) { // ESKİ BİÇİM (E-POSTASIZ). ESKİ DOSYALAR BOZULMADAN OKUNUR
			return new Yolcu(p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim());
		}
		if (p.length == 5) { // YENİ BİÇİM
			return new Yolcu(p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim(), p[4].trim());
		}
		return null;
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

	public static boolean isimGecerliMi(String isim) { // 2-30 KARAKTER, SADECE HARF VE BOŞLUK (TÜRKÇE HARFLER DAHİL, ÖRN. "Ayşe Nur")
		if (isim == null || isim.trim().length() < 2 || isim.trim().length() > 30) { // TEK HARF VEYA ÇOK UZUN İSİM KABUL EDİLMEZ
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
			return "Ad 2-30 harf olmalı, rakam ve işaret içeremez.";
		}
		if (!isimGecerliMi(soyad)) {
			return "Soyad 2-30 harf olmalı, rakam ve işaret içeremez.";
		}
		if (!telefonGecerliMi(telefon)) {
			return "Telefon 5XXXXXXXXX biçiminde 10 haneli olmalı (başında 0 olabilir).";
		}
		return null;
	}

	// E-POSTALI KONTROL. E-POSTA BOŞSA GEÇERLİ SAYILIR (ESKİ KAYITLAR), DOLUYSA BİÇİMİ KONTROL EDİLİR.
	// YENİ BİLET SATIŞINDA E-POSTANIN ZORUNLU OLMASINI ARAYÜZ (BiletEkrani) AYRICA KONTROL EDER.
	public static String hataBul(String tcNo, String ad, String soyad, String telefon, String email) {
		String hata = hataBul(tcNo, ad, soyad, telefon);
		if (hata != null) {
			return hata;
		}
		if (email != null && !email.trim().isEmpty() && !emailGecerliMi(email)) {
			return "E-posta adresi geçerli değil (örn. ad.soyad@gmail.com).";
		}
		return null;
	}

	// BASİT E-POSTA KONTROLÜ: TEK BİR '@', ÖNCESİ BOŞ DEĞİL, SONRASINDA NOKTALI BİR ALAN ADI, BOŞLUK VE ';' YOK.
	// GERÇEKTEN VAR OLAN BİR ADRES OLUP OLMADIĞI ANCAK MAİL GÖNDERİLİNCE ANLAŞILIR.
	public static boolean emailGecerliMi(String email) {
		if (email == null) {
			return false;
		}
		String e = email.trim();
		if (e.length() < 6 || e.length() > 100 || e.contains(" ") || e.contains(";")) {
			return false;
		}
		int at = e.indexOf('@');
		if (at <= 0 || at != e.lastIndexOf('@')) { // '@' TAM OLARAK BİR KEZ VE BAŞTA DEĞİL
			return false;
		}
		String alan = e.substring(at + 1); // ALAN ADI, ÖRN. gmail.com
		int nokta = alan.lastIndexOf('.');
		return nokta > 0 && nokta < alan.length() - 2 && !alan.startsWith(".") && !alan.contains("..");
	}
}
