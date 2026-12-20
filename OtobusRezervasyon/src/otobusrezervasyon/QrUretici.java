package otobusrezervasyon;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Map;

import javax.imageio.ImageIO;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;

// QR KOD ÜRETİMİ (2. ÖĞRENCİ) - Google'ın ZXing kütüphanesi (lib/zxing-core-3.5.3.jar, Apache 2.0 lisansı)
//
// ZXing METNİ QR KODUN SİYAH/BEYAZ KARELERİNE (MODÜL) ÇEVİRİR VE BİR BitMatrix VERİR.
// BİZ BU MATRİSİ İKİ ŞEKİLDE RESME ÇİZERİZ:
//  - fxResmi : JavaFX EKRANINDA (BİLET KARTINDA) GÖSTERMEK İÇİN
//  - png     : DOSYAYA KAYDETMEK VE E-POSTAYA EKLEMEK İÇİN

public class QrUretici {

	// HATA DÜZELTME SEVİYESİ M: QR'IN YAKLAŞIK %15'İ KİRLENSE / KAPANSA BİLE OKUNUR.
	// UTF-8: LİNKTEKİ TÜRKÇE KARAKTERLER DOĞRU KODLANSIN. KENAR BOŞLUĞU 2 MODÜL: TELEFON KAMERASI KENARI AYIRT ETSİN.
	// (Map, ZXing'in ayarları alma biçimi; projenin kendi veri yapısı değildir.)
	private static final Map<EncodeHintType, Object> AYARLAR = Map.of(
			EncodeHintType.CHARACTER_SET, "UTF-8",
			EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M,
			EncodeHintType.MARGIN, 2);

	public static BitMatrix matris(String metin) {
		try {
			return new QRCodeWriter().encode(metin, BarcodeFormat.QR_CODE, 0, 0, AYARLAR); // 0,0: EN KÜÇÜK BOYUT, BÜYÜTMEYİ BİZ YAPARIZ
		} catch (WriterException e) {
			throw new IllegalArgumentException("QR kod üretilemedi: " + e.getMessage(), e);
		}
	}

	// HER MODÜL olcek x olcek PİKSEL OLARAK ÇİZİLİR. KESKİN KÖŞELER İÇİN BULANIKLAŞTIRMA YAPILMAZ
	public static WritableImage fxResmi(String metin, int olcek) {
		BitMatrix m = matris(metin);
		WritableImage resim = new WritableImage(m.getWidth() * olcek, m.getHeight() * olcek);
		PixelWriter kalem = resim.getPixelWriter();
		for (int y = 0; y < m.getHeight(); y++) {
			for (int x = 0; x < m.getWidth(); x++) {
				int renk = m.get(x, y) ? 0xFF0F172A : 0xFFFFFFFF; // KOYU LACİVERT / BEYAZ
				for (int dy = 0; dy < olcek; dy++) {
					for (int dx = 0; dx < olcek; dx++) {
						kalem.setArgb(x * olcek + dx, y * olcek + dy, renk);
					}
				}
			}
		}
		return resim;
	}

	public static BufferedImage resim(String metin, int olcek) {
		BitMatrix m = matris(metin);
		BufferedImage resim = new BufferedImage(m.getWidth() * olcek, m.getHeight() * olcek, BufferedImage.TYPE_INT_RGB);
		for (int y = 0; y < resim.getHeight(); y++) {
			for (int x = 0; x < resim.getWidth(); x++) {
				resim.setRGB(x, y, m.get(x / olcek, y / olcek) ? 0x0F172A : 0xFFFFFF);
			}
		}
		return resim;
	}

	public static byte[] png(String metin, int olcek) {
		ByteArrayOutputStream cikti = new ByteArrayOutputStream();
		try {
			ImageIO.write(resim(metin, olcek), "png", cikti);
		} catch (IOException e) {
			throw new IllegalStateException("PNG yazılamadı", e); // BELLEĞE YAZARKEN PRATİKTE OLMAZ
		}
		return cikti.toByteArray();
	}

	public static void pngKaydet(String metin, int olcek, File dosya) throws IOException {
		ImageIO.write(resim(metin, olcek), "png", dosya);
	}
}
