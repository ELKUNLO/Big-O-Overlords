package otobusrezervasyon;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

// GITHUB'A GÖNDERİLMEYEN AYAR DOSYALARINI OKUR (GİZLİ ANAHTAR, E-POSTA ŞİFRESİ GİBİ).
// BU DOSYALAR .gitignore'DA OLDUĞU İÇİN HER BİLGİSAYARDA AYRI DURUR, KODUN İÇİNE ŞİFRE YAZILMAZ.
//
// PROGRAM NETBEANS'TE OtobusRezervasyon KLASÖRÜNDEN, VS CODE / ECLIPSE / INTELLIJ'DE DEPONUN ANA KLASÖRÜNDEN ÇALIŞIR.
// BU YÜZDEN DOSYA ÖNCE ÇALIŞMA KLASÖRÜNDE, BULUNAMAZSA BİR ÜST KLASÖRDE ARANIR.

public class AyarDosyasi {

	public static File bul(String dosyaAdi) { // DOSYAYI BULURSA DÖNDÜRÜR, BULAMAZSA null
		File burada = new File(dosyaAdi).getAbsoluteFile();
		if (burada.isFile()) {
			return burada;
		}
		File ust = burada.getParentFile() == null ? null : burada.getParentFile().getParentFile();
		if (ust != null) {
			File ustte = new File(ust, dosyaAdi);
			if (ustte.isFile()) {
				return ustte;
			}
		}
		return null;
	}

	public static Properties oku(String dosyaAdi) { // DOSYA YOKSA VEYA OKUNAMAZSA null
		File dosya = bul(dosyaAdi);
		if (dosya == null) {
			return null;
		}
		Properties p = new Properties();
		try (InputStreamReader okuyucu = new InputStreamReader(new FileInputStream(dosya), StandardCharsets.UTF_8)) {
			p.load(okuyucu);
			return p;
		} catch (IOException e) {
			System.out.println("Uyarı: " + dosya + " okunamadı: " + e.getMessage());
			return null;
		}
	}
}
