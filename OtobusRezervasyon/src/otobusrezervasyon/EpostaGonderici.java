package otobusrezervasyon;

import java.io.UnsupportedEncodingException;
import java.util.Locale;
import java.util.Properties;

import jakarta.activation.DataHandler;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;

// BİLETİ VE QR KODU YOLCUNUN E-POSTA ADRESİNE GÖNDERİR (2. ÖĞRENCİ) - Jakarta Mail kütüphanesi (lib/ klasöründeki 3 jar)
//
// AYARLAR eposta.properties DOSYASINDAN OKUNUR (SUNUCU, KULLANICI, UYGULAMA ŞİFRESİ). BU DOSYA .gitignore'DADIR,
// ŞİFRE KODA YAZILMAZ VE GITHUB'A GİTMEZ. DOSYA YOKSA PROGRAM ÇALIŞMAYA DEVAM EDER, SADECE E-POSTA GÖNDERİLMEZ.
//
// GÖNDERİM İKİ ADIMDA YAPILIR:
//  1. hazirla(): BİLET BİLGİLERİNDEN MAİLİN İÇERİĞİ OLUŞTURULUR (ARAYÜZ İŞ PARÇACIĞINDA, VERİ O ANKİ HALİYLE ALINIR)
//  2. gonder() : MAİL SUNUCUYA GÖNDERİLİR (AYRI İŞ PARÇACIĞINDA, 1-3 SANİYE SÜREBİLİR, ARAYÜZ DONMAZ)
//
// MAİL "related" YAPISINDADIR: HTML BİLET TASARIMI + İÇİNE GÖMÜLÜ QR RESMİ (cid:qr) + HTML GÖSTERMEYEN PROGRAMLAR İÇİN DÜZ METİN.

public class EpostaGonderici {

	private static final String AYAR_DOSYASI = "eposta.properties";

	private final String sunucu;
	private final int port;
	private final String guvenlik; // starttls (587), ssl (465) VEYA yok (SADECE TEST İÇİN)
	private final String kullanici;
	private final String sifre;
	private final String gonderenAd;

	private EpostaGonderici(String sunucu, int port, String guvenlik, String kullanici, String sifre, String gonderenAd) {
		this.sunucu = sunucu;
		this.port = port;
		this.guvenlik = guvenlik;
		this.kullanici = kullanici;
		this.sifre = sifre;
		this.gonderenAd = gonderenAd;
	}

	// AYAR DOSYASI EKSİKSİZSE GÖNDERİCİ OLUŞTURUR, YOKSA null. SEBEBİ ayarDurumu() SÖYLER
	public static EpostaGonderici ayarlardanOlustur() {
		Properties p = AyarDosyasi.oku(AYAR_DOSYASI);
		if (p == null) {
			return null;
		}
		String sunucu = p.getProperty("smtp.sunucu", "").trim();
		String kullanici = p.getProperty("kullanici", "").trim();
		String sifre = p.getProperty("sifre", "").replace(" ", ""); // GOOGLE UYGULAMA ŞİFRESİ BOŞLUKLU YAZILABİLİR
		if (sunucu.isEmpty() || kullanici.isEmpty() || sifre.isEmpty()) {
			return null;
		}
		int port;
		try {
			port = Integer.parseInt(p.getProperty("smtp.port", "587").trim());
		} catch (NumberFormatException e) {
			return null;
		}
		String guvenlik = p.getProperty("smtp.guvenlik", port == 465 ? "ssl" : "starttls").trim().toLowerCase(Locale.ROOT);
		return new EpostaGonderici(sunucu, port, guvenlik, kullanici, sifre, p.getProperty("gonderen.ad", "Big-O Turizm").trim());
	}

	public static String ayarDurumu() { // ARAYÜZDE GÖSTERİLECEK AÇIKLAMA
		if (AyarDosyasi.bul(AYAR_DOSYASI) == null) {
			return AYAR_DOSYASI + " bulunamadı (örnek: eposta.properties.ornek)";
		}
		return ayarlardanOlustur() == null ? AYAR_DOSYASI + " eksik: smtp.sunucu, kullanici ve sifre dolu olmalı" : "hazır";
	}

	// ---------------- 1. ADIM: İÇERİK ----------------

	public static class Mesaj { // GÖNDERİLECEK MAİLİN HAZIR İÇERİĞİ (GÖNDERİM SIRASINDA BİLET DEĞİŞSE BİLE ETKİLENMEZ)
		public final String alici;
		public final String konu;
		final String html;
		final String duzMetin;
		final byte[] qrPng;

		Mesaj(String alici, String konu, String html, String duzMetin, byte[] qrPng) {
			this.alici = alici;
			this.konu = konu;
			this.html = html;
			this.duzMetin = duzMetin;
			this.qrPng = qrPng;
		}
	}

	public static Mesaj hazirla(Sefer s, Bilet b) {
		Yolcu y = b.getYolcu();
		if (!y.emailVarMi()) {
			throw new IllegalArgumentException(b.getBiletNo() + " numaralı biletin e-posta adresi yok");
		}
		String link = BiletLinki.linkUret(s, b);
		String kod = BiletDogrulama.kodUret(s, b);
		String ucret = String.format(Locale.forLanguageTag("tr-TR"), "%,.2f ₺", s.fiyat);
		String koltuk = String.valueOf(b.getKoltukNo() + 1);
		String konu = "Biletiniz: " + s.kalkis + " → " + s.varis + " · " + s.ekranTarihi() + " " + s.saat + " · " + b.getBiletNo();

		String duz = "Sayın " + y.getAd() + " " + y.getSoyad() + ",\n\n"
				+ "Big-O Turizm biletiniz oluşturuldu.\n\n"
				+ "Bilet No   : " + b.getBiletNo() + "\n"
				+ "Güzergah   : " + s.kalkis + " → " + s.varis + "\n"
				+ "Tarih/Saat : " + s.ekranTarihi() + " " + s.saat + "\n"
				+ "Sefer      : " + s.seferNo + "\n"
				+ "Koltuk     : " + koltuk + "\n"
				+ "Ücret      : " + ucret + "\n"
				+ "Doğrulama  : " + kod + "\n\n"
				+ "Biletinizi görüntülemek için: " + link + "\n\n"
				+ "Kalkıştan en az 15 dakika önce peronda olunuz. İyi yolculuklar!\nBig-O Turizm";

		String html = "<!DOCTYPE html><html lang=\"tr\"><head><meta charset=\"UTF-8\"></head>"
				+ "<body style=\"margin:0;padding:0;background:#eef2f7;font-family:Segoe UI,Arial,sans-serif;color:#0f172a\">"
				+ "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"background:#eef2f7;padding:24px 12px\"><tr><td align=\"center\">"
				+ "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"max-width:460px;background:#ffffff;border-radius:18px;overflow:hidden\">"
				// ÜST: GÜZERGAH
				+ "<tr><td style=\"background:#4f46e5;background-image:linear-gradient(135deg,#4f46e5,#7c3aed);padding:20px 24px;color:#ffffff\">"
				+ "<div style=\"font-size:12px;font-weight:700;letter-spacing:1px;opacity:.85\">BIG-O TURİZM · OTOBÜS BİLETİ</div>"
				+ "<div style=\"font-size:24px;font-weight:800;margin-top:12px\">" + html(s.kalkis) + " &rarr; " + html(s.varis) + "</div>"
				+ "<div style=\"font-size:14px;margin-top:6px;opacity:.9\">" + html(s.ekranTarihi()) + " &middot; Kalkış " + html(s.saat)
				+ " &middot; Sefer " + s.seferNo + "</div></td></tr>"
				// SELAM VE BİLGİLER
				+ "<tr><td style=\"padding:20px 24px 8px\">"
				+ "<p style=\"margin:0 0 14px;font-size:15px\">Sayın <b>" + html(y.getAd() + " " + y.getSoyad()) + "</b>, biletiniz oluşturuldu.</p>"
				+ "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"font-size:14px\">"
				+ satir("Bilet No", b.getBiletNo()) + satir("Koltuk", koltuk) + satir("Ücret", ucret)
				+ "</table></td></tr>"
				// KOÇAN: QR VE DOĞRULAMA KODU
				+ "<tr><td style=\"padding:8px 24px 4px\"><div style=\"border-top:2px dashed #e2e8f0\"></div></td></tr>"
				+ "<tr><td align=\"center\" style=\"padding:14px 24px 6px\">"
				+ "<img src=\"cid:qr\" width=\"180\" height=\"180\" alt=\"Bilet QR kodu\" style=\"display:block;border:0\">"
				+ "<div style=\"font-size:11px;color:#64748b;font-weight:700;letter-spacing:1px;margin-top:10px\">DOĞRULAMA KODU</div>"
				+ "<div style=\"font-family:Consolas,Courier New,monospace;font-size:22px;font-weight:800;color:#4f46e5;letter-spacing:2px\">"
				+ html(kod) + "</div></td></tr>"
				// BUTON
				+ "<tr><td align=\"center\" style=\"padding:14px 24px 22px\">"
				+ "<a href=\"" + html(link) + "\" style=\"display:inline-block;background:#4f46e5;color:#ffffff;text-decoration:none;"
				+ "font-weight:700;padding:12px 22px;border-radius:10px\">Biletinizi görüntüleyin</a>"
				+ "<p style=\"font-size:12px;color:#64748b;margin:14px 0 0\">QR kodu okutarak da biletinizi açabilirsiniz. "
				+ "Kalkıştan en az 15 dakika önce peronda olunuz.</p></td></tr>"
				+ "</table>"
				+ "<p style=\"font-size:11px;color:#94a3b8;margin:14px 0 0\">Bu e-posta Big-O Overlords otobüs rezervasyon sistemi tarafından gönderildi.</p>"
				+ "</td></tr></table></body></html>";

		return new Mesaj(y.getEmail(), konu, html, duz, QrUretici.png(link, 8));
	}

	private static String satir(String ad, String deger) {
		return "<tr><td style=\"padding:6px 0;color:#64748b;border-bottom:1px dashed #e2e8f0\">" + html(ad) + "</td>"
				+ "<td align=\"right\" style=\"padding:6px 0;font-weight:700;border-bottom:1px dashed #e2e8f0\">" + html(deger) + "</td></tr>";
	}

	private static String html(String metin) { // YOLCU ADI GİBİ DEĞERLER HTML OLARAK YORUMLANMASIN (<, >, &, " KAÇIŞLANIR)
		return metin.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}

	// ---------------- 2. ADIM: GÖNDERİM ----------------

	public void gonder(Mesaj m) throws MessagingException, UnsupportedEncodingException {
		Properties ozellikler = new Properties();
		ozellikler.put("mail.smtp.host", sunucu);
		ozellikler.put("mail.smtp.port", String.valueOf(port));
		ozellikler.put("mail.smtp.auth", "true");
		if (guvenlik.equals("ssl")) {
			ozellikler.put("mail.smtp.ssl.enable", "true"); // 465: BAĞLANTI BAŞTAN ŞİFRELİ
		} else if (guvenlik.equals("starttls")) {
			ozellikler.put("mail.smtp.starttls.enable", "true"); // 587: BAĞLANTI KURULUNCA ŞİFRELİYE GEÇİLİR
			ozellikler.put("mail.smtp.starttls.required", "true"); // ŞİFRELİYE GEÇİLEMEZSE ŞİFRE GÖNDERİLMEZ
		}
		ozellikler.put("mail.smtp.connectiontimeout", "15000"); // İNTERNET YOKSA SONSUZA KADAR BEKLEMESİN
		ozellikler.put("mail.smtp.timeout", "15000");
		ozellikler.put("mail.smtp.writetimeout", "15000");

		Session oturum = Session.getInstance(ozellikler, new jakarta.mail.Authenticator() {
			@Override
			protected PasswordAuthentication getPasswordAuthentication() {
				return new PasswordAuthentication(kullanici, sifre);
			}
		});

		MimeMessage mail = new MimeMessage(oturum);
		mail.setFrom(new InternetAddress(kullanici, gonderenAd, "UTF-8"));
		mail.setRecipient(Message.RecipientType.TO, new InternetAddress(m.alici));
		mail.setSubject(m.konu, "UTF-8");

		MimeBodyPart duzKisim = new MimeBodyPart();
		duzKisim.setText(m.duzMetin, "UTF-8");
		MimeBodyPart htmlKisim = new MimeBodyPart();
		htmlKisim.setText(m.html, "UTF-8", "html");
		MimeMultipart secenekler = new MimeMultipart("alternative"); // PROGRAM HANGİSİNİ GÖSTEREBİLİYORSA (ÖNCE DÜZ, SONRA HTML)
		secenekler.addBodyPart(duzKisim);
		secenekler.addBodyPart(htmlKisim);
		MimeBodyPart metinKismi = new MimeBodyPart();
		metinKismi.setContent(secenekler);

		MimeBodyPart qrKismi = new MimeBodyPart();
		qrKismi.setDataHandler(new DataHandler(new ByteArrayDataSource(m.qrPng, "image/png")));
		qrKismi.setContentID("<qr>"); // HTML'DEKİ cid:qr BU RESMİ GÖSTERİR
		qrKismi.setDisposition(MimeBodyPart.INLINE);
		qrKismi.setFileName("bilet-qr.png");

		MimeMultipart govde = new MimeMultipart("related"); // METİN VE İÇİNDE GÖSTERİLEN RESİM BİRBİRİNE BAĞLI
		govde.addBodyPart(metinKismi);
		govde.addBodyPart(qrKismi);
		mail.setContent(govde);

		Transport.send(mail);
	}
}
