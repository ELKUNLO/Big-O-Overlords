package otobusrezervasyon;

public class BiletYoneticisi {

	// KOLTUK DİZİSİ HER SEFERİN İÇİNDE (Sefer.koltuklar). METOTLAR HANGİ SEFER ÜZERİNDE ÇALIŞACAKLARINI PARAMETRE OLARAK ALIYOR.

	public boolean biletKes(Sefer sefer, Bilet bilet) { // SEÇİLEN SEFERDEKİ BOŞ KOLTUĞA BİLET KESME / KAYDETME METODU
		if (sefer == null) { // SEFERİN BULUNUP BULUNMADIĞINI KONTROL EDEN İF BLOĞU
			System.out.println("Hata: Sefer bulunamadı!");
			return false;
		}
		if (bilet == null) { // BOŞ (NULL) BİLETİN KOLTUĞA YAZILIP BAŞARILI SAYILMASINI ENGELLEYEN İF BLOĞU
			System.out.println("Hata: Bilet bilgisi boş!");
			return false;
		}
		if (bilet.getYolcu() == null) { // YOLCUSUZ BİLET KOLTUĞA YAZILIRSA koltuklariGoster VE ARAMALAR NullPointerException VERİR
			System.out.println("Hata: Biletin yolcu bilgisi boş!");
			return false;
		}
		Yolcu y = bilet.getYolcu();
		String yolcuHatasi = Yolcu.hataBul(y.getTcNo(), y.getAd(), y.getSoyad(), y.getTelefon()); // HATALI BİLGİLİ YOLCU KOLTUĞA YAZILMASIN
		if (yolcuHatasi != null) {
			System.out.println("Hata: Yolcu bilgisi geçersiz! " + yolcuHatasi);
			return false;
		}
		int koltukNo = bilet.getKoltukNo(); // KOLTUK NUMARASI BİLETİN İÇİNDEN ALINIR, BÖYLECE BİLET VE DİZİ İNDEKSİ HEP AYNI KALIR
		Bilet[] koltuklar = sefer.koltuklar;
		if (koltukNo < 0 || koltukNo >= koltuklar.length) { // DİZİ SINIRLARI DIŞINDAKİ VEYA 0 DAN KÜÇÜK KOLTUK NUMARASINI DENETLEYEN İF BLOĞU
			System.out.println("Geçersiz koltuk numarası! (0-" + (koltuklar.length - 1) + " arasında olmalıdır)");
			return false;
		}
		if (koltuklar[koltukNo] != null) { // KOLTUĞUN DOLU OLUP OLMADIĞINI KONTROL EDEN İF BLOĞU
			System.out.println("Hata: Bu koltuk zaten dolu!");
			return false;
		}
		String tcNo = bilet.getYolcu().getTcNo();
		for (int i = 0; i < koltuklar.length; i++) { // AYNI TC İLE AYNI SEFERDE İKİNCİ KOLTUK ALINMASIN DİYE DİZİYİ BAŞTAN SONA TARAR - O(n)
			if (koltuklar[i] != null && koltuklar[i].getYolcu().getTcNo().equals(tcNo)) {
				System.out.println("Hata: " + tcNo + " TC numaralı yolcunun bu seferde zaten bileti var! (Koltuk " + i + ", Bilet No: "
						+ koltuklar[i].getBiletNo() + ")");
				return false;
			}
		}
		koltuklar[koltukNo] = bilet; // MÜSAİT OLAN KOLTUĞA BİLETİN KESİLME İŞLEMİ
		System.out.println(sefer.seferNo + " numaralı seferde " + koltukNo + " numaralı koltuğa bilet başarıyla kesildi. (Bilet No: "
				+ bilet.getBiletNo() + ")");
		return true;
	}

	public boolean biletIptal(Sefer sefer, int koltukNo) { // BİLET İPTAL EDİLDİĞİNDE SEÇİLEN SEFERDEKİ KOLTUĞU BOŞALTAN METOD
		if (sefer == null) { // SEFERİN BULUNUP BULUNMADIĞINI KONTROL EDEN İF BLOĞU
			System.out.println("Hata: Sefer bulunamadı!");
			return false;
		}
		Bilet[] koltuklar = sefer.koltuklar;
		if (koltukNo < 0 || koltukNo >= koltuklar.length) { // DİZİ SINIRLARI DIŞINDAKİ VEYA 0 DAN KÜÇÜK KOLTUK NUMARASINI DENETLEYEN İF BLOĞU
			System.out.println("Geçersiz koltuk numarası! (0-" + (koltuklar.length - 1) + " arasında olmalıdır)");
			return false;
		}
		if (koltuklar[koltukNo] == null) { // KOLTUĞUN BOŞ OLUP OLMADIĞINI KONTROL EDEN İF BLOĞU
			System.out.println("Hata: Bu koltuk zaten boş!");
			return false;
		}
		koltuklar[koltukNo] = null; // KOLTUĞU BOŞALT
		System.out.println(sefer.seferNo + " numaralı seferde " + koltukNo + " numaralı koltuk iptal edildi ve boşaltıldı.");
		return true;
	}

	public boolean yolcuGuncelle(Sefer sefer, int koltukNo, String ad, String soyad, String telefon) { // DOLU KOLTUKTAKİ YOLCUNUN AD, SOYAD VE TELEFONUNU GÜNCELLER (TC NO DEĞİŞMEZ)
		if (sefer == null) { // SEFERİN BULUNUP BULUNMADIĞINI KONTROL EDEN İF BLOĞU
			System.out.println("Hata: Sefer bulunamadı!");
			return false;
		}
		Bilet[] koltuklar = sefer.koltuklar;
		if (koltukNo < 0 || koltukNo >= koltuklar.length) { // DİZİ SINIRLARI DIŞINDAKİ VEYA 0 DAN KÜÇÜK KOLTUK NUMARASINI DENETLEYEN İF BLOĞU
			System.out.println("Geçersiz koltuk numarası! (0-" + (koltuklar.length - 1) + " arasında olmalıdır)");
			return false;
		}
		if (koltuklar[koltukNo] == null) { // BOŞ KOLTUKTA GÜNCELLENECEK YOLCU YOK
			System.out.println("Hata: Bu koltuk boş, güncellenecek yolcu yok!");
			return false;
		}
		Yolcu yolcu = koltuklar[koltukNo].getYolcu(); // GÜNCELLEME DİZİDEKİ BİLETİN YOLCUSU ÜZERİNDE YAPILIR, O(1)
		String yolcuHatasi = Yolcu.hataBul(yolcu.getTcNo(), ad, soyad, telefon); // TC AYNI KALIR, YENİ BİLGİLER Yolcu'NUN KURALLARIYLA KONTROL EDİLİR
		if (yolcuHatasi != null) {
			System.out.println("Hata: Güncelleme yapılmadı! " + yolcuHatasi);
			return false;
		}
		yolcu.setAd(ad.trim());
		yolcu.setSoyad(soyad.trim());
		yolcu.setTelefon(telefon.trim());
		System.out.println(sefer.seferNo + " numaralı seferde " + koltukNo + " numaralı koltuktaki yolcu güncellendi: " + yolcu);
		return true;
	}

	public boolean koltukDegistir(Sefer sefer, int eskiKoltukNo, int yeniKoltukNo) { // BİLETİ AYNI SEFERDEKİ BOŞ BİR KOLTUĞA TAŞIR
		if (sefer == null) { // SEFERİN BULUNUP BULUNMADIĞINI KONTROL EDEN İF BLOĞU
			System.out.println("Hata: Sefer bulunamadı!");
			return false;
		}
		Bilet[] koltuklar = sefer.koltuklar;
		if (eskiKoltukNo < 0 || eskiKoltukNo >= koltuklar.length || yeniKoltukNo < 0 || yeniKoltukNo >= koltuklar.length) { // İKİ KOLTUK DA DİZİ SINIRLARI İÇİNDE OLMALI
			System.out.println("Geçersiz koltuk numarası! (0-" + (koltuklar.length - 1) + " arasında olmalıdır)");
			return false;
		}
		if (eskiKoltukNo == yeniKoltukNo) {
			System.out.println("Hata: Eski ve yeni koltuk aynı!");
			return false;
		}
		if (koltuklar[eskiKoltukNo] == null) { // TAŞINACAK BİLET OLMALI
			System.out.println("Hata: " + eskiKoltukNo + " numaralı koltuk boş, taşınacak bilet yok!");
			return false;
		}
		if (koltuklar[yeniKoltukNo] != null) { // GİDİLECEK KOLTUK BOŞ OLMALI
			System.out.println("Hata: " + yeniKoltukNo + " numaralı koltuk dolu!");
			return false;
		}
		Bilet bilet = koltuklar[eskiKoltukNo];
		koltuklar[yeniKoltukNo] = bilet; // BİLETİ YENİ YERİNE YAZ
		koltuklar[eskiKoltukNo] = null; // ESKİ KOLTUĞU BOŞALT
		bilet.setKoltukNo(yeniKoltukNo); // BİLETİN İÇİNDEKİ KOLTUK NO İLE DİZİDEKİ YERİ AYNI KALSIN
		System.out.println(sefer.seferNo + " numaralı seferde " + bilet.getBiletNo() + " numaralı bilet " + eskiKoltukNo + " numaralı koltuktan "
				+ yeniKoltukNo + " numaralı koltuğa taşındı.");
		return true;
	}

	public void koltuklariGoster(Sefer sefer) { // SEÇİLEN SEFERİN BOŞ/DOLU KOLTUKLARINI GÖSTEREN METODUMUZ
		if (sefer == null) { // SEFERİN BULUNUP BULUNMADIĞINI KONTROL EDEN İF BLOĞU
			System.out.println("Hata: Sefer bulunamadı!");
			return;
		}
		Bilet[] koltuklar = sefer.koltuklar;
		System.out.println("--- " + sefer.seferNo + " Numaralı Sefer (" + sefer.kalkis + " -> " + sefer.varis
				+ ") Koltuk ve Bilet Durumları ---");
		for (int i = 0; i < koltuklar.length; i++) { // KOLTUKLAR İSİMLİ DİZİYİ BAŞTAN SONA GEZİYOR BOŞ OLUP OLMADIĞINI
														// KONTROL EDİYOR
			if (koltuklar[i] == null) {
				System.out.println("Koltuk " + i + ": [BOŞ]");
			} else {
				System.out.println("Koltuk " + i + ": [DOLU] - Yolcu: " + koltuklar[i].getYolcu().getAd() + " "
						+ koltuklar[i].getYolcu().getSoyad() + " (Bilet No: " + koltuklar[i].getBiletNo() + ")");
			}
		}
	}

	public int doluKoltukSayisi(Sefer sefer) { // SEFERDE SATILMIŞ BİLET SAYISINI DÖNDÜRÜR (AKTİF BİLETİ OLAN SEFER SİLİNMESİN DİYE seferSil İÇİN)
		if (sefer == null) {
			return 0;
		}
		int sayi = 0;
		for (int i = 0; i < sefer.koltuklar.length; i++) { // DİZİYİ GEZİP NULL OLMAYAN (DOLU) KOLTUKLARI SAYIYOR
			if (sefer.koltuklar[i] != null) {
				sayi++;
			}
		}
		return sayi;
	}

	// TEST
	public static void main(String[] args) {
		SeferListesi liste = new SeferListesi();
		liste.seferEkle(new Sefer(421, "Malatya", "Istanbul", "12/3/2027", "14:00", 2000, 10)); // 10 KOLTUKLU OTOBÜS (0-9)
		liste.seferEkle(new Sefer(422, "Malatya", "Bursa", "23/6/2027", "18:30", 2200, 12)); // 12 KOLTUKLU OTOBÜS (0-11)

		BiletYoneticisi yonetici = new BiletYoneticisi();

		Yolcu yolcu1 = new Yolcu("11122233344", "Ahmet", "Yılmaz", "5551234567");
		Yolcu yolcu2 = new Yolcu("55566677788", "Ayşe", "Demir", "5559876543");
		Yolcu yolcu3 = new Yolcu("66644499911", "Mehmet", "Kul", "5554592144");
		Yolcu yolcu4 = new Yolcu("22233344455", "Zeynep", "Kaya", "5321112233");

		Sefer istanbul = liste.seferBul(421);
		Sefer bursa = liste.seferBul(422);

		System.out.println("===== BİLET KESME =====");
		yonetici.biletKes(istanbul, new Bilet(5, yolcu1)); // BİLET NO OTOMATİK: B1
		yonetici.biletKes(bursa, new Bilet(5, yolcu2)); // AYNI KOLTUK NO FARKLI SEFERDE BOŞ OLMALI, BİLET NO: B2
		yonetici.biletKes(istanbul, new Bilet(5, yolcu2)); // DOLU KOLTUK HATASI BEKLENİYOR
		yonetici.biletKes(istanbul, new Bilet(10, yolcu2)); // 421 10 KOLTUKLU (0-9), GEÇERSİZ KOLTUK HATASI BEKLENİYOR
		yonetici.biletKes(bursa, new Bilet(10, yolcu3)); // AYNI KOLTUK 12 KOLTUKLU 422'DE GEÇERLİ, BİLET KESİLMELİ
		yonetici.biletKes(liste.seferBul(999), new Bilet(1, yolcu2)); // OLMAYAN SEFER HATASI BEKLENİYOR
		yonetici.biletKes(istanbul, null); // BOŞ BİLET HATASI BEKLENİYOR
		yonetici.biletKes(istanbul, new Bilet(3, null)); // YOLCUSU BOŞ BİLET HATASI BEKLENİYOR
		yonetici.biletKes(istanbul, new Bilet(3, new Yolcu("123", "Can", "Er", "5551234567"))); // GEÇERSİZ TC HATASI BEKLENİYOR, KOLTUĞA YAZILMAMALI
		yonetici.biletKes(bursa, new Bilet(11, yolcu2)); // AYŞE 422'DE ZATEN 5. KOLTUKTA, AYNI TC HATASI BEKLENİYOR
		yonetici.biletKes(istanbul, new Bilet(6, yolcu2)); // AYŞE FARKLI SEFERDE (421) BİLET ALABİLİR, BİLET KESİLMELİ

		Bilet dosyadanGelen = new Bilet("B20", 7, yolcu4); // DOSYADAN YÜKLENMİŞ GİBİ, SONRAKİ YENİ BİLET B21 OLMALI
		yonetici.biletKes(bursa, dosyadanGelen);
		yonetici.biletKes(bursa, new Bilet(8, yolcu1));

		yonetici.koltuklariGoster(istanbul);
		yonetici.koltuklariGoster(bursa);
		System.out.println("421 dolu koltuk sayısı: " + yonetici.doluKoltukSayisi(istanbul)); // 2 BEKLENİYOR
		System.out.println("422 dolu koltuk sayısı: " + yonetici.doluKoltukSayisi(bursa)); // 4 BEKLENİYOR

		System.out.println("===== YOLCU GÜNCELLEME =====");
		yonetici.yolcuGuncelle(bursa, 5, "Ayşe", "Yıldız", "5551112233"); // SOYAD VE TELEFON DEĞİŞMELİ, TC AYNI KALMALI
		yonetici.yolcuGuncelle(bursa, 0, "Ali", "Can", "5550000000"); // BOŞ KOLTUK HATASI BEKLENİYOR
		yonetici.yolcuGuncelle(bursa, 5, "", "Yıldız", "5551112233"); // BOŞ AD HATASI BEKLENİYOR
		yonetici.yolcuGuncelle(bursa, 5, "Ayşe", "Yıldız", "123"); // GEÇERSİZ TELEFON HATASI BEKLENİYOR, YOLCU DEĞİŞMEMELİ
		yonetici.yolcuGuncelle(bursa, 12, "Ali", "Can", "5550000000"); // GEÇERSİZ KOLTUK HATASI BEKLENİYOR

		System.out.println("===== YOLCU DOĞRULAMA =====");
		System.out.println("TC 11122233344: " + Yolcu.tcGecerliMi("11122233344")); // true
		System.out.println("TC 01122233344 (0 ile başlıyor): " + Yolcu.tcGecerliMi("01122233344")); // false
		System.out.println("TC 1112223334 (10 hane): " + Yolcu.tcGecerliMi("1112223334")); // false
		System.out.println("TC 1112223334A (harf var): " + Yolcu.tcGecerliMi("1112223334A")); // false
		System.out.println("İsim \"Ayşe Nur\": " + Yolcu.isimGecerliMi("Ayşe Nur")); // true (TÜRKÇE HARF VE BOŞLUK OLUR)
		System.out.println("İsim \"Ali2\": " + Yolcu.isimGecerliMi("Ali2")); // false
		System.out.println("İsim \"Ali;Veli\": " + Yolcu.isimGecerliMi("Ali;Veli")); // false (';' DOSYA BİÇİMİNİ BOZAR)
		System.out.println("Telefon 5551234567: " + Yolcu.telefonGecerliMi("5551234567")); // true
		System.out.println("Telefon 05551234567: " + Yolcu.telefonGecerliMi("05551234567")); // true
		System.out.println("Telefon 4551234567 (5 ile başlamıyor): " + Yolcu.telefonGecerliMi("4551234567")); // false
		System.out.println("hataBul (hepsi doğru): " + Yolcu.hataBul("11122233344", "Ahmet", "Yılmaz", "5551234567")); // null
		System.out.println("hataBul (soyad boş): " + Yolcu.hataBul("11122233344", "Ahmet", " ", "5551234567")); // SOYAD HATASI

		System.out.println("===== KOLTUK DEĞİŞTİRME =====");
		yonetici.koltukDegistir(bursa, 10, 11); // MEHMET 10'DAN 11'E TAŞINMALI
		System.out.println("Taşınan biletin içindeki koltuk no: " + bursa.koltuklar[11].getKoltukNo()); // 11 BEKLENİYOR
		yonetici.koltukDegistir(bursa, 10, 0); // 10 ARTIK BOŞ, TAŞINACAK BİLET YOK HATASI BEKLENİYOR
		yonetici.koltukDegistir(bursa, 5, 7); // 7 DOLU HATASI BEKLENİYOR
		yonetici.koltukDegistir(bursa, 5, 12); // GEÇERSİZ KOLTUK HATASI BEKLENİYOR
		yonetici.koltukDegistir(bursa, 5, 5); // AYNI KOLTUK HATASI BEKLENİYOR
		yonetici.koltuklariGoster(bursa); // 5 AYŞE YILDIZ, 7 ZEYNEP, 8 AHMET, 11 MEHMET BEKLENİYOR

		System.out.println("===== BİLET İPTAL =====");
		yonetici.biletIptal(istanbul, 5);
		yonetici.biletIptal(istanbul, 5); // ZATEN BOŞ HATASI BEKLENİYOR
		System.out.println("421 dolu koltuk sayısı: " + yonetici.doluKoltukSayisi(istanbul)); // 1 BEKLENİYOR (AYŞE 6. KOLTUKTA)

		System.out.println("Bilet sahibi: " + yolcu1);
		System.out.println("Bilet sahibi: " + yolcu2);
		System.out.println("Bilet sahibi: " + yolcu3);
		System.out.println("Bilet sahibi: " + yolcu4);
	}

}
