package otobusrezervasyon;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.Locale;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

// 2. ÖĞRENCİ - BİLET İŞLEMLERİ EKRANI
// SEÇİLEN SEFERİN KOLTUK DİZİSİ (Sefer.koltuklar) OTOBÜS KROKİSİ OLARAK ÇİZİLİR: HER BUTON BİR DİZİ ELEMANI.
// BİLET SATMA, İPTAL, YOLCU GÜNCELLEME VE KOLTUK DEĞİŞTİRME BiletYoneticisi METOTLARIYLA DİZİ ÜZERİNDE YAPILIR.
// KULLANICI KOLTUKLARI 1'DEN BAŞLAYARAK GÖRÜR, DİZİ İNDEKSİ 0'DAN BAŞLAR (ekranNo METODU).

public class BiletEkrani extends BorderPane implements VeriMerkezi.Dinleyici {

	private static final Locale TR = Locale.forLanguageTag("tr-TR");

	private final VeriMerkezi veri;
	private final BiletYoneticisi biletYoneticisi;

	// ÜST ŞERİT
	private final ComboBox<Sefer> cmbSefer = new ComboBox<>();
	private final ProgressBar pbDoluluk = new ProgressBar(0);
	private final Label lblDoluluk = new Label();
	private final Label lblFiyat = new Label();

	// OTOBÜS KROKİSİ
	private final GridPane koltukIzgarasi = new GridPane();
	private Button[] koltukButonlari = new Button[0]; // i. BUTON = koltuklar[i]
	private final Label lblModBilgi = new Label();

	// SAĞ PANEL
	private final VBox sagPanel = new VBox(14);
	private final TextField txtTc = alan("11 haneli TC kimlik no");
	private final TextField txtAd = alan("Ad");
	private final TextField txtSoyad = alan("Soyad");
	private final TextField txtTelefon = alan("5XX XXX XX XX");
	private final TextField txtEmail = alan("ornek@gmail.com");
	private final TextField txtYeniAd = alan("Ad");
	private final TextField txtYeniSoyad = alan("Soyad");
	private final TextField txtYeniTelefon = alan("Telefon");
	private final TextField txtYeniEmail = alan("E-posta");
	private final Label lblHata = new Label();

	// DURUM. SIRALAMA DÜĞÜMLERİN İÇİNDEKİ VERİLERİ TAKAS ETTİĞİ İÇİN SEFER NUMARASIYLA HATIRLANIR
	private int seciliSeferNo = -1;
	private int seciliKoltuk = -1; // DİZİ İNDEKSİ, SEÇİLİ YOKSA -1
	private boolean degistirmeModu = false; // "KOLTUK DEĞİŞTİR" İÇİN HEDEF KOLTUK BEKLENİYOR

	public BiletEkrani(VeriMerkezi veri) {
		this.veri = veri;
		this.biletYoneticisi = veri.getBiletYoneticisi();
		getStyleClass().add("sayfa");
		setPadding(new Insets(24));

		lblHata.getStyleClass().add("form-hata");
		lblHata.setWrapText(true);
		lblHata.visibleProperty().bind(lblHata.textProperty().isNotEmpty()); // HATA YOKKEN YER KAPLAMASIN
		lblHata.managedProperty().bind(lblHata.visibleProperty());

		setTop(ustSerit());
		BorderPane.setMargin(getTop(), new Insets(0, 0, 20, 0));
		setCenter(otobusKarti());
		sagPanel.getStyleClass().add("kart");
		sagPanel.setPadding(new Insets(20));
		sagPanel.setPrefWidth(370);
		sagPanel.setMinWidth(340);
		ScrollPane sagKaydirma = new ScrollPane(sagPanel); // BİLET KARTI VE FORM UZUN OLDUĞUNDA KÜÇÜK EKRANLARDA AŞAĞI KAYDIRILIR
		sagKaydirma.setFitToWidth(true);
		sagKaydirma.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
		sagKaydirma.getStyleClass().add("seffaf-kaydirma");
		sagKaydirma.setPrefWidth(388);
		sagKaydirma.setMinWidth(358);
		setRight(sagKaydirma);
		BorderPane.setMargin(sagKaydirma, new Insets(0, 0, 0, 20));

		veri.dinleyiciEkle(this);
		verilerDegisti();
	}

	// ---------------- ÜST ŞERİT: SEFER SEÇİMİ ----------------

	private HBox ustSerit() {
		Label baslik = etiket("Sefer");
		cmbSefer.setPrefWidth(420);
		cmbSefer.setCellFactory(l -> new SeferHucresi());
		cmbSefer.setButtonCell(new SeferHucresi());
		cmbSefer.setOnAction(e -> {
			Sefer s = cmbSefer.getValue();
			if (s != null && s.seferNo != seciliSeferNo) {
				seciliSeferNo = s.seferNo;
				seciliKoltuk = -1;
				degistirmeModu = false;
				ekraniYenile();
			}
		});

		pbDoluluk.setPrefWidth(160);
		lblDoluluk.getStyleClass().add("kart-alt");
		lblFiyat.getStyleClass().add("rozet");
		VBox doluluk = new VBox(4, etiket("Doluluk"), new HBox(10, pbDoluluk, lblDoluluk));

		Button dogrula = new Button("Bilet Doğrula");
		dogrula.getStyleClass().add("ikincil");
		dogrula.setOnAction(e -> dogrulamaPenceresi());

		HBox serit = new HBox(16, new VBox(4, baslik, cmbSefer), dogrula, bosluk(), doluluk, new VBox(4, etiket("Bilet fiyatı"), lblFiyat));
		serit.setAlignment(Pos.BOTTOM_LEFT);
		serit.getStyleClass().add("kart");
		serit.setPadding(new Insets(16, 20, 16, 20));
		return serit;
	}

	// ---------------- BİLET DOĞRULAMA PENCERESİ ----------------
	// MUAVİNİN YAPTIĞI KONTROL: BİLET NO VE KOD GİRİLİR, BiletDogrulama BİLETİ BULUP KODU YENİDEN HESAPLAR

	private void dogrulamaPenceresi() {
		TextField txtNo = alan("örn. B12");
		TextField txtKod = alan("örn. 7F3K-21Q9");
		VBox sonucKutusu = new VBox(6);
		sonucKutusu.setVisible(false);
		sonucKutusu.setManaged(false);

		Dialog<Void> pencere = new Dialog<>();
		Button dogrula = new Button("Doğrula");
		dogrula.getStyleClass().add("birincil");
		dogrula.setDefaultButton(true);
		dogrula.setOnAction(e -> {
			String[] linktekiler = BiletLinki.linktenBiletNoVeKod(txtNo.getText()); // QR'DAN OKUNAN LİNK YAPIŞTIRILDIYSA İÇİNDEN AL
			if (linktekiler != null) {
				txtNo.setText(linktekiler[0]);
				txtKod.setText(linktekiler[1]);
			}
			BiletDogrulama.Sonuc sonuc = BiletDogrulama.dogrula(veri.getListe(), txtNo.getText(), txtKod.getText());
			dogrulamaSonucunuGoster(sonucKutusu, sonuc, pencere);
		});

		Label aciklama = new Label("Yolcunun bilet numarasını ve biletindeki doğrulama kodunu girin (QR'dan okunan linki Bilet No alanına "
				+ "yapıştırmak da olur). Kod biletin güncel bilgilerinden yeniden hesaplanır; tutmuyorsa bilet sahte veya değiştirilmiş demektir.");
		aciklama.getStyleClass().add("kart-alt");
		aciklama.setWrapText(true);
		aciklama.setMinHeight(Region.USE_PREF_SIZE); // UZUN YAZI "..." İLE KESİLMESİN
		VBox icerik = new VBox(14, aciklama, ikili("Bilet No", txtNo, "Doğrulama Kodu", txtKod), dogrula, sonucKutusu);
		if (!BiletDogrulama.gercekAnahtarVarMi()) {
			Label uyari = new Label("Not: bilet_ayarlari.properties bulunamadı, geliştirme anahtarı kullanılıyor.");
			uyari.getStyleClass().add("kart-alt");
			icerik.getChildren().add(uyari);
		}
		icerik.setPrefWidth(480);
		icerik.setPadding(new Insets(6, 4, 0, 4));

		pencere.setTitle("Bilet Doğrula");
		pencere.setHeaderText("Bilet Doğrulama");
		pencere.getDialogPane().setContent(icerik);
		pencere.getDialogPane().getButtonTypes().add(KAPAT);
		if (getScene() != null) {
			pencere.initOwner(getScene().getWindow());
			pencere.getDialogPane().getStylesheets().addAll(getScene().getStylesheets());
		}
		pencere.showAndWait();
	}

	private void dogrulamaSonucunuGoster(VBox kutu, BiletDogrulama.Sonuc sonuc, Dialog<Void> pencere) {
		kutu.getChildren().clear();
		kutu.getStyleClass().setAll("dogrulama-sonuc", sonuc.durum == BiletDogrulama.GECERLI ? "dogrulama-gecerli" : "dogrulama-gecersiz");
		Label baslik = new Label();
		baslik.getStyleClass().add("dogrulama-baslik");
		Label detay = new Label();
		detay.getStyleClass().add("dogrulama-detay");
		detay.setWrapText(true);
		detay.setMinHeight(Region.USE_PREF_SIZE);
		kutu.getChildren().addAll(baslik, detay);

		if (sonuc.durum == BiletDogrulama.GECERLI) {
			Yolcu y = sonuc.bilet.getYolcu();
			baslik.setText("✓  GEÇERLİ BİLET");
			detay.setText(sonuc.bilet.getBiletNo() + "  ·  " + y.getAd() + " " + y.getSoyad() + "\n" + sonuc.sefer.kalkis + " → " + sonuc.sefer.varis
					+ "  ·  " + sonuc.sefer.ekranTarihi() + " " + sonuc.sefer.saat + "  ·  Koltuk " + ekranNo(sonuc.bilet.getKoltukNo()));
			Button git = new Button("Koltuğa git");
			git.getStyleClass().add("ikincil");
			int koltuk = sonuc.bilet.getKoltukNo();
			Sefer sefer = sonuc.sefer;
			git.setOnAction(e -> {
				pencere.close();
				veri.seferSec(sefer, koltuk);
			});
			kutu.getChildren().add(git);
		} else if (sonuc.durum == BiletDogrulama.KOD_YANLIS) {
			baslik.setText("✗  KOD TUTMUYOR");
			detay.setText(sonuc.bilet.getBiletNo() + " numaralı bilet var ama kod bu biletin kodu değil. Bilet sahte olabilir ya da bilgileri "
					+ "değiştikten sonra (örn. koltuk değişikliği) eski bilet kullanılıyor olabilir.");
		} else {
			baslik.setText("✗  BİLET BULUNAMADI");
			detay.setText("Bu numarada bir bilet yok. Numara yanlış yazılmış ya da bilet iptal edilmiş olabilir.");
		}
		kutu.setVisible(true);
		kutu.setManaged(true);
		if (pencere.getDialogPane().getScene() != null) {
			pencere.getDialogPane().getScene().getWindow().sizeToScene(); // SONUÇ KUTUSU SIĞSIN
		}
	}

	private static class SeferHucresi extends ListCell<Sefer> {
		@Override
		protected void updateItem(Sefer s, boolean bos) {
			super.updateItem(s, bos);
			setText(bos || s == null ? null : s.seferNo + "   ·   " + s.kalkis + " → " + s.varis + "   ·   " + s.ekranTarihi() + "  " + s.saat);
		}
	}

	// ---------------- OTOBÜS KROKİSİ ----------------

	private VBox otobusKarti() {
		Label baslik = new Label("Koltuk Krokisi");
		baslik.getStyleClass().add("kart-baslik");
		HBox lejant = new HBox(14, lejantKutusu("koltuk", "Boş"), lejantKutusu("koltuk-dolu", "Dolu"),
				lejantKutusu("koltuk-secili", "Seçili"));
		lejant.setAlignment(Pos.CENTER_LEFT);
		HBox ust = new HBox(12, baslik, bosluk(), lejant);
		ust.setAlignment(Pos.CENTER_LEFT);

		lblModBilgi.getStyleClass().add("bilgi-seridi");
		lblModBilgi.setMaxWidth(Double.MAX_VALUE);
		lblModBilgi.setWrapText(true);
		lblModBilgi.setMinHeight(Region.USE_PREF_SIZE); // UZUN YAZI "..." İLE KESİLMESİN, ALT SATIRA GEÇSİN
		lblModBilgi.setVisible(false);
		lblModBilgi.setManaged(false);

		// OTOBÜSÜN ÖN KISMI: DİREKSİYON VE KAPI
		StackPane direksiyon = new StackPane(cember(13, 3), cember(4, 2), new Line(-11, 0, 11, 0));
		Label on = new Label("ÖN");
		on.getStyleClass().add("otobus-yazi");
		Label kapi = new Label("KAPI");
		kapi.getStyleClass().add("otobus-kapi");
		HBox onKisim = new HBox(10, direksiyon, on, bosluk(), kapi);
		onKisim.setAlignment(Pos.CENTER_LEFT);

		koltukIzgarasi.setHgap(8);
		koltukIzgarasi.setVgap(8);
		koltukIzgarasi.setAlignment(Pos.TOP_CENTER);

		Label arka = new Label("ARKA");
		arka.getStyleClass().add("otobus-yazi");
		VBox govde = new VBox(12, onKisim, new Separator(), koltukIzgarasi, arka);
		govde.setAlignment(Pos.TOP_CENTER);
		govde.getStyleClass().add("otobus-govde");
		govde.setPadding(new Insets(18, 22, 18, 22));
		govde.setMaxWidth(Region.USE_PREF_SIZE);

		StackPane ortala = new StackPane(govde);
		ortala.setAlignment(Pos.TOP_CENTER);
		ortala.setPadding(new Insets(6));
		ScrollPane kaydirma = new ScrollPane(ortala);
		kaydirma.setFitToWidth(true);
		kaydirma.getStyleClass().add("seffaf-kaydirma");
		VBox.setVgrow(kaydirma, Priority.ALWAYS);

		VBox kart = new VBox(14, ust, lblModBilgi, kaydirma);
		kart.getStyleClass().add("kart");
		kart.setPadding(new Insets(18));
		return kart;
	}

	// KOLTUK DİZİSİNİN UZUNLUĞU KADAR BUTON ÇİZER. HER SIRADA 2 KOLTUK + KORİDOR + 1 KOLTUK (2+1 DÜZEN)
	private void koltuklariCiz(Sefer s) {
		koltukIzgarasi.getChildren().clear();
		koltukButonlari = new Button[s.koltuklar.length];
		for (int i = 0; i < s.koltuklar.length; i++) {
			int sira = i / 3;
			int sutun = i % 3 == 2 ? 3 : i % 3; // 3. KOLTUK KORİDORUN ÖBÜR TARAFINDA
			Button b = new Button(String.valueOf(ekranNo(i)));
			b.getStyleClass().add("koltuk");
			b.setFocusTraversable(false);
			int indeks = i;
			b.setOnAction(e -> koltugaTiklandi(indeks));
			koltukButonlari[i] = b;
			koltukIzgarasi.add(b, sutun, sira);
		}
		Region koridor = new Region();
		koridor.setPrefWidth(26);
		koltukIzgarasi.add(koridor, 2, 0);
	}

	private void koltukRenkleriniGuncelle(Sefer s) {
		for (int i = 0; i < koltukButonlari.length; i++) {
			Button b = koltukButonlari[i];
			Bilet bilet = s.koltuklar[i];
			b.getStyleClass().removeAll("koltuk-dolu", "koltuk-secili", "koltuk-hedef");
			if (i == seciliKoltuk) {
				b.getStyleClass().add("koltuk-secili");
			} else if (bilet != null) {
				b.getStyleClass().add("koltuk-dolu");
			} else if (degistirmeModu) {
				b.getStyleClass().add("koltuk-hedef"); // TAŞINABİLECEK BOŞ KOLTUKLAR
			}
			b.setTooltip(new Tooltip(bilet == null ? "Koltuk " + ekranNo(i) + " — boş"
					: "Koltuk " + ekranNo(i) + " — " + bilet.getYolcu().getAd() + " " + bilet.getYolcu().getSoyad() + " (" + bilet.getBiletNo() + ")"));
		}
	}

	private void koltugaTiklandi(int indeks) {
		Sefer s = seciliSefer();
		if (s == null) {
			return;
		}
		if (degistirmeModu) {
			if (indeks == seciliKoltuk) {
				degistirmeModu = false; // AYNI KOLTUĞA TIKLAMAK VAZGEÇMEK DEMEK
			} else if (s.koltuklar[indeks] != null) {
				veri.durum("Koltuk " + ekranNo(indeks) + " dolu, boş (yeşil çerçeveli) bir koltuk seçin.", true);
				return;
			} else {
				int eski = seciliKoltuk;
				String biletNo = s.koltuklar[eski].getBiletNo();
				if (biletYoneticisi.koltukDegistir(s, eski, indeks)) { // DİZİDE O(1) TAŞIMA
					degistirmeModu = false;
					seciliKoltuk = indeks;
					veri.kaydet(biletNo + " numaralı bilet " + ekranNo(eski) + ". koltuktan " + ekranNo(indeks) + ". koltuğa taşındı");
					return;
				}
				veri.durum(temizle(biletYoneticisi.getSonMesaj()), true);
				return;
			}
		} else {
			seciliKoltuk = indeks;
		}
		ekraniYenile();
	}

	// ---------------- SAĞ PANEL ----------------

	private void sagPaneliDoldur(Sefer s) {
		sagPanel.getChildren().clear();
		lblHata.setText("");

		if (s == null) {
			sagPanel.getChildren().add(bosDurum("Henüz sefer yok", "Önce Seferler ekranından bir sefer ekleyin."));
			return;
		}
		if (seciliKoltuk < 0 || seciliKoltuk >= s.koltuklar.length) {
			Button ilkBos = new Button("İlk boş koltuğu seç");
			ilkBos.getStyleClass().add("birincil");
			ilkBos.setMaxWidth(Double.MAX_VALUE);
			int bos = biletYoneticisi.ilkBosKoltuk(s);
			ilkBos.setDisable(bos < 0);
			ilkBos.setOnAction(e -> {
				seciliKoltuk = biletYoneticisi.ilkBosKoltuk(s);
				ekraniYenile();
			});
			sagPanel.getChildren().addAll(bosDurum("Koltuk seçin", bos < 0 ? "Bu seferde boş koltuk kalmadı."
					: "Bilet satmak için boş (yeşil) bir koltuğa, bilet bilgisi için dolu (kırmızı) bir koltuğa tıklayın."), ilkBos);
			return;
		}

		Bilet bilet = s.koltuklar[seciliKoltuk];
		Label baslik = new Label("Koltuk " + ekranNo(seciliKoltuk));
		baslik.getStyleClass().add("kart-baslik");
		Label durum = new Label(bilet == null ? "Boş" : "Dolu");
		durum.getStyleClass().addAll("rozet", bilet == null ? "rozet-yesil" : "rozet-kirmizi");
		HBox ust = new HBox(10, baslik, durum);
		ust.setAlignment(Pos.CENTER_LEFT);
		sagPanel.getChildren().add(ust);

		if (bilet == null) {
			satisFormu(s);
		} else {
			biletDetayi(s, bilet);
		}
	}

	private void satisFormu(Sefer s) {
		Label aciklama = new Label("Yolcu bilgilerini girin. Bilet ve QR kodu e-posta adresine gönderilir. Aynı TC ile bu seferde ikinci bilet alınamaz.");
		aciklama.getStyleClass().add("kart-alt");
		aciklama.setWrapText(true);

		Button sat = new Button("Bilet Sat  ·  " + String.format(TR, "%,.2f ₺", s.fiyat));
		sat.getStyleClass().add("birincil");
		sat.setMaxWidth(Double.MAX_VALUE);
		sat.setDefaultButton(true);
		sat.setOnAction(e -> biletSat(s));

		sagPanel.getChildren().addAll(aciklama, ikili("TC Kimlik No", txtTc, null, null), ikili("Ad", txtAd, "Soyad", txtSoyad),
				ikili("Telefon", txtTelefon, null, null), ikili("E-posta", txtEmail, null, null), lblHata, sat);
	}

	private void biletSat(Sefer s) {
		String tc = txtTc.getText().trim();
		String ad = txtAd.getText().trim();
		String soyad = txtSoyad.getText().trim();
		String telefon = txtTelefon.getText().replace(" ", "").trim();
		String email = txtEmail.getText().trim();

		if (email.isEmpty()) { // YENİ SATIŞTA E-POSTA ZORUNLU: BİLET VE QR KODU BU ADRESE GÖNDERİLİR
			lblHata.setText("E-posta boş bırakılamaz: bilet ve QR kodu bu adrese gönderilecek.");
			return;
		}
		String hata = Yolcu.hataBul(tc, ad, soyad, telefon, email); // KURALLAR Yolcu SINIFINDA
		if (hata != null) {
			lblHata.setText(hata);
			return;
		}
		// BİLET NUMARASI BOŞA HARCANMASIN DİYE BİLET, KONTROLLER GEÇİLDİKTEN SONRA OLUŞTURULUR
		Bilet bilet = new Bilet(seciliKoltuk, new Yolcu(tc, ad, soyad, telefon, email));
		if (!biletYoneticisi.biletKes(s, bilet)) { // ÖRN. AYNI TC BU SEFERDE VARSA
			lblHata.setText(temizle(biletYoneticisi.getSonMesaj()));
			return;
		}
		txtTc.clear();
		txtAd.clear();
		txtSoyad.clear();
		txtTelefon.clear();
		txtEmail.clear();
		veri.kaydet(bilet.getBiletNo() + " numaralı bilet satıldı: " + ad + " " + soyad + ", koltuk " + ekranNo(seciliKoltuk));

		// BİLET SATILDIKTAN SONRA E-POSTA GÖNDERİLİR. AYAR YOKSA SATIŞ YİNE GEÇERLİDİR, SADECE BİLGİ VERİLİR
		if (EpostaGonderici.ayarlardanOlustur() != null) {
			epostaGonder(s, bilet);
		} else {
			veri.durum("Not: e-posta ayarı yok, bilet e-postayla gönderilmedi (" + EpostaGonderici.ayarDurumu() + ")", false);
		}
	}

	// BİLETİ ARKA PLANDA E-POSTAYLA GÖNDERİR. SONUÇ SAĞ ÜSTTE BİLDİRİM OLARAK GÖRÜNÜR
	private void epostaGonder(Sefer s, Bilet bilet) {
		EpostaGonderici gonderici = EpostaGonderici.ayarlardanOlustur();
		if (gonderici == null) {
			veri.durum("E-posta gönderilemedi: " + EpostaGonderici.ayarDurumu(), true);
			return;
		}
		if (!bilet.getYolcu().emailVarMi()) {
			veri.durum(bilet.getBiletNo() + " numaralı biletin e-posta adresi yok", true);
			return;
		}
		EpostaGonderici.Mesaj mesaj = EpostaGonderici.hazirla(s, bilet); // İÇERİK ŞİMDİ HAZIRLANIR (BİLETİN O ANKİ HALİ)
		String biletNo = bilet.getBiletNo();
		veri.durum(biletNo + " numaralı bilet " + mesaj.alici + " adresine gönderiliyor…", false);
		Thread is = new Thread(() -> { // GÖNDERİM 1-3 SANİYE SÜRER, ARAYÜZ DONMASIN DİYE AYRI İŞ PARÇACIĞINDA
			try {
				gonderici.gonder(mesaj);
				Platform.runLater(() -> veri.durum(biletNo + " numaralı bilet " + mesaj.alici + " adresine gönderildi", false));
			} catch (Exception ex) {
				Platform.runLater(() -> veri.durum("E-posta gönderilemedi (" + biletNo + "): " + epostaHatasi(ex), true));
			}
		}, "eposta-gonderici");
		is.setDaemon(true); // PROGRAM KAPANIRKEN GÖNDERİMİ BEKLEMESİN
		is.start();
	}

	private static String epostaHatasi(Exception ex) { // KULLANICIYA ANLAŞILIR TÜRKÇE AÇIKLAMA
		String ad = ex.getClass().getSimpleName();
		if (ad.equals("AuthenticationFailedException")) {
			return "kullanıcı adı veya uygulama şifresi yanlış (eposta.properties)";
		}
		if (ad.equals("MailConnectException")) {
			return "mail sunucusuna bağlanılamadı, internet bağlantısını kontrol edin";
		}
		if (ad.equals("SendFailedException") || ad.equals("AddressException")) {
			return "alıcı adresi kabul edilmedi, e-posta adresini kontrol edin";
		}
		String mesaj = ex.getMessage() == null ? ad : ex.getMessage().split("\n")[0];
		return mesaj.length() > 120 ? mesaj.substring(0, 120) + "…" : mesaj;
	}

	private void biletDetayi(Sefer s, Bilet bilet) {
		Yolcu y = bilet.getYolcu();

		// BİLET KARTI
		Label lblBilet = new Label("BİLET");
		lblBilet.getStyleClass().add("bilet-etiket");
		Label lblNo = new Label(bilet.getBiletNo());
		lblNo.getStyleClass().add("bilet-no");
		Label lblGuzergah = new Label(s.kalkis + "  →  " + s.varis);
		lblGuzergah.getStyleClass().add("bilet-guzergah");
		GridPane bilgiler = new GridPane();
		bilgiler.setHgap(14);
		bilgiler.setVgap(6);
		bilgiSatiri(bilgiler, 0, "Yolcu", y.getAd() + " " + y.getSoyad());
		bilgiSatiri(bilgiler, 1, "TC No", y.getTcNo());
		bilgiSatiri(bilgiler, 2, "Telefon", y.getTelefon());
		bilgiSatiri(bilgiler, 3, "E-posta", y.emailVarMi() ? y.getEmail() : "— (eski kayıt)");
		bilgiSatiri(bilgiler, 4, "Tarih / Saat", s.ekranTarihi() + "  " + s.saat);
		bilgiSatiri(bilgiler, 5, "Sefer / Koltuk", s.seferNo + "  /  " + ekranNo(seciliKoltuk));
		bilgiSatiri(bilgiler, 6, "Ücret", String.format(TR, "%,.2f ₺", s.fiyat));

		// KOÇAN: QR KOD VE DOĞRULAMA KODU. QR'IN İÇİNDE BİLET SAYFASININ LİNKİ VAR
		String link = BiletLinki.linkUret(s, bilet);
		String kod = BiletDogrulama.kodUret(s, bilet);
		ImageView qr = new ImageView(QrUretici.fxResmi(link, 4));
		qr.setFitWidth(118);
		qr.setFitHeight(118);
		qr.setSmooth(false); // KARELER KESKİN KALSIN
		StackPane qrKutusu = new StackPane(qr);
		qrKutusu.getStyleClass().add("qr-kutusu");
		Label lblKodBaslik = new Label("DOĞRULAMA KODU");
		lblKodBaslik.getStyleClass().add("bilet-etiket");
		Label lblKod = new Label(kod);
		lblKod.getStyleClass().add("bilet-kod");
		Label lblKodAlt = new Label("QR'ı telefonla okutunca bilet sayfası açılır.");
		lblKodAlt.getStyleClass().add("bilet-alan");
		lblKodAlt.setWrapText(true);
		VBox kodYazilari = new VBox(4, lblKodBaslik, lblKod, lblKodAlt);
		kodYazilari.setAlignment(Pos.CENTER_LEFT);
		HBox.setHgrow(kodYazilari, Priority.ALWAYS);
		HBox kocan = new HBox(14, qrKutusu, kodYazilari);
		kocan.setAlignment(Pos.CENTER_LEFT);

		VBox kart = new VBox(6, new HBox(8, lblBilet, bosluk(), lblNo), lblGuzergah, new Separator(), bilgiler, new Separator(), kocan);
		kart.getStyleClass().add("bilet-karti");
		kart.setPadding(new Insets(14, 16, 14, 16));

		// QR / LİNK BUTONLARI
		Button kopyala = kucukButon("Linki Kopyala");
		kopyala.setOnAction(e -> {
			ClipboardContent icerik = new ClipboardContent();
			icerik.putString(link);
			Clipboard.getSystemClipboard().setContent(icerik);
			veri.durum(bilet.getBiletNo() + " numaralı biletin linki panoya kopyalandı", false);
		});
		Button kaydet = kucukButon("QR'ı Kaydet");
		kaydet.setOnAction(e -> qrKaydet(link, bilet.getBiletNo()));
		Button ac = kucukButon("Sayfada Aç");
		ac.setOnAction(e -> tarayicidaAc(link));
		HBox qrButonlari = new HBox(8, kopyala, kaydet, ac);
		Button eposta = new Button(y.emailVarMi() ? "Bileti E-postayla Gönder" : "E-posta adresi yok (aşağıdan ekleyin)");
		eposta.getStyleClass().add("birincil");
		eposta.setMaxWidth(Double.MAX_VALUE);
		eposta.setDisable(!y.emailVarMi());
		eposta.setOnAction(e -> epostaGonder(s, bilet));
		VBox biletButonlari = new VBox(8, qrButonlari, eposta);

		// YOLCU GÜNCELLEME
		txtYeniAd.setText(y.getAd());
		txtYeniSoyad.setText(y.getSoyad());
		txtYeniTelefon.setText(y.getTelefon());
		txtYeniEmail.setText(y.getEmail());
		Button guncelle = new Button("Yolcu Bilgilerini Güncelle");
		guncelle.getStyleClass().add("ikincil");
		guncelle.setMaxWidth(Double.MAX_VALUE);
		guncelle.setOnAction(e -> {
			String ad = txtYeniAd.getText().trim();
			String soyad = txtYeniSoyad.getText().trim();
			String telefon = txtYeniTelefon.getText().replace(" ", "").trim();
			String email = txtYeniEmail.getText().trim();
			if (biletYoneticisi.yolcuGuncelle(s, seciliKoltuk, ad, soyad, telefon, email)) { // TC DEĞİŞMEZ, KURALLAR yolcuGuncelle İÇİNDE
				veri.kaydet(bilet.getBiletNo() + " numaralı biletin yolcu bilgileri güncellendi");
			} else {
				lblHata.setText(temizle(biletYoneticisi.getSonMesaj()));
			}
		});

		Button degistir = new Button(degistirmeModu ? "Vazgeç" : "Koltuk Değiştir");
		degistir.getStyleClass().add("ikincil");
		degistir.setMaxWidth(Double.MAX_VALUE);
		degistir.setOnAction(e -> {
			degistirmeModu = !degistirmeModu;
			ekraniYenile();
		});
		Button iptal = new Button("Bileti İptal Et");
		iptal.getStyleClass().add("tehlike");
		iptal.setMaxWidth(Double.MAX_VALUE);
		iptal.setOnAction(e -> {
			if (onay("Bilet iptal edilsin mi?", bilet.getBiletNo() + " numaralı bilet (" + y.getAd() + " " + y.getSoyad() + ", koltuk "
					+ ekranNo(seciliKoltuk) + ") iptal edilecek ve koltuk boşaltılacak.")) {
				int koltuk = seciliKoltuk;
				if (biletYoneticisi.biletIptal(s, koltuk)) {
					veri.kaydet(bilet.getBiletNo() + " numaralı bilet iptal edildi, koltuk " + ekranNo(koltuk) + " boşaltıldı");
				} else {
					lblHata.setText(temizle(biletYoneticisi.getSonMesaj()));
				}
			}
		});
		HBox.setHgrow(degistir, Priority.ALWAYS);
		HBox.setHgrow(iptal, Priority.ALWAYS);

		Label guncelleBaslik = etiket("Yolcu bilgileri (TC değiştirilemez)");
		sagPanel.getChildren().addAll(kart, biletButonlari, guncelleBaslik, ikili("Ad", txtYeniAd, "Soyad", txtYeniSoyad),
				ikili("Telefon", txtYeniTelefon, null, null), ikili("E-posta", txtYeniEmail, null, null), guncelle, lblHata,
				new HBox(10, degistir, iptal));
	}

	// ---------------- YENİLEME ----------------

	private Sefer seciliSefer() {
		return seciliSeferNo < 0 ? null : veri.getListe().seferBul(seciliSeferNo);
	}

	private void ekraniYenile() {
		Sefer s = seciliSefer();
		if (s == null) {
			koltukIzgarasi.getChildren().clear();
			koltukButonlari = new Button[0];
			pbDoluluk.setProgress(0);
			lblDoluluk.setText("");
			lblFiyat.setText("—");
			sagPaneliDoldur(null);
			return;
		}
		if (koltukButonlari.length != s.koltuklar.length || koltukIzgarasi.getChildren().isEmpty()) {
			koltuklariCiz(s);
		}
		if (seciliKoltuk >= s.koltuklar.length) {
			seciliKoltuk = -1; // KOLTUK SAYISI AZALTILMIŞ
		}
		if (seciliKoltuk < 0 || s.koltuklar[seciliKoltuk] == null) {
			degistirmeModu = false; // TAŞINACAK BİLET KALMADI
		}
		koltukRenkleriniGuncelle(s);

		double oran = biletYoneticisi.dolulukOrani(s);
		pbDoluluk.setProgress(oran);
		pbDoluluk.getStyleClass().removeAll("doluluk-dusuk", "doluluk-orta", "doluluk-yuksek");
		pbDoluluk.getStyleClass().add(oran >= 0.8 ? "doluluk-yuksek" : oran >= 0.4 ? "doluluk-orta" : "doluluk-dusuk");
		lblDoluluk.setText(biletYoneticisi.doluKoltukSayisi(s) + " / " + s.koltuklar.length + " dolu  (%" + Math.round(oran * 100) + ")");
		lblFiyat.setText(String.format(TR, "%,.2f ₺", s.fiyat));

		lblModBilgi.setText("Koltuk değiştirme: bileti taşımak istediğiniz boş koltuğa tıklayın. Vazgeçmek için seçili koltuğa tekrar tıklayın.");
		lblModBilgi.setVisible(degistirmeModu);
		lblModBilgi.setManaged(degistirmeModu);

		sagPaneliDoldur(s);
	}

	@Override
	public void verilerDegisti() {
		Sefer[] seferler = veri.getListe().seferleriDiziyeAktar();
		if (seciliSeferNo < 0 || veri.getListe().seferBul(seciliSeferNo) == null) {
			seciliSeferNo = seferler.length > 0 ? seferler[0].seferNo : -1; // SEÇİLİ SEFER SİLİNMİŞSE İLKİNE GEÇ
			seciliKoltuk = -1;
		}
		cmbSefer.getItems().setAll(seferler);
		cmbSefer.setValue(seciliSefer());
		koltukIzgarasi.getChildren().clear(); // SIRALAMA SONRASI KOLTUK SAYISI AYNI OLSA DA YENİDEN ÇİZ
		ekraniYenile();
	}

	@Override
	public void seferSecildi(Sefer sefer, int koltukNo) { // BAŞKA EKRANDAN GELİNDİ (ÖRN. ARAMA SONUCUNA ÇİFT TIKLAMA)
		if (sefer == null) {
			return;
		}
		seciliSeferNo = sefer.seferNo;
		seciliKoltuk = koltukNo;
		degistirmeModu = false;
		cmbSefer.setValue(seciliSefer());
		koltukIzgarasi.getChildren().clear();
		ekraniYenile();
	}

	// ---------------- YARDIMCILAR ----------------

	private static int ekranNo(int indeks) { // DİZİ İNDEKSİ 0'DAN, KULLANICININ GÖRDÜĞÜ KOLTUK NO 1'DEN BAŞLAR
		return indeks + 1;
	}

	private static String temizle(String mesaj) { // "Hata: ..." ÖN EKİNİ KALDIRIR
		return mesaj.startsWith("Hata: ") ? mesaj.substring(6) : mesaj;
	}

	private static TextField alan(String ipucu) {
		TextField t = new TextField();
		t.setPromptText(ipucu);
		return t;
	}

	private void qrKaydet(String link, String biletNo) {
		FileChooser secici = new FileChooser();
		secici.setTitle("QR kodu kaydet");
		secici.setInitialFileName(biletNo + "_qr.png");
		secici.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG resmi", "*.png"));
		File dosya = secici.showSaveDialog(getScene() == null ? null : getScene().getWindow());
		if (dosya == null) {
			return; // KULLANICI VAZGEÇTİ
		}
		try {
			QrUretici.pngKaydet(link, 10, dosya);
			veri.durum("QR kod kaydedildi: " + dosya.getName(), false);
		} catch (IOException ex) {
			veri.durum("QR kod kaydedilemedi: " + ex.getMessage(), true);
		}
	}

	private void tarayicidaAc(String link) { // VARSAYILAN TARAYICIDA BİLET SAYFASINI AÇAR
		new Thread(() -> { // JAVAFX EKRANI DONMASIN DİYE AYRI İŞ PARÇACIĞINDA
			try {
				java.awt.Desktop.getDesktop().browse(new URI(link));
			} catch (Exception ex) {
				Platform.runLater(() -> veri.durum("Tarayıcı açılamadı: " + ex.getMessage(), true));
			}
		}).start();
	}

	private static Button kucukButon(String metin) {
		Button b = new Button(metin);
		b.getStyleClass().addAll("ikincil", "kucuk-buton");
		b.setMaxWidth(Double.MAX_VALUE);
		HBox.setHgrow(b, Priority.ALWAYS);
		return b;
	}

	private static Label etiket(String metin) {
		Label l = new Label(metin);
		l.getStyleClass().add("alan-etiket");
		return l;
	}

	private static Region bosluk() {
		Region r = new Region();
		HBox.setHgrow(r, Priority.ALWAYS);
		return r;
	}

	private static GridPane ikili(String etiket1, Node alan1, String etiket2, Node alan2) { // YAN YANA BİR VEYA İKİ ALAN
		GridPane g = new GridPane();
		g.setHgap(10);
		g.setVgap(4);
		g.add(etiket(etiket1), 0, 0);
		g.add(alan1, 0, 1);
		GridPane.setHgrow(alan1, Priority.ALWAYS);
		if (alan2 != null) {
			g.add(etiket(etiket2), 1, 0);
			g.add(alan2, 1, 1);
			GridPane.setHgrow(alan2, Priority.ALWAYS);
		}
		return g;
	}

	private static void bilgiSatiri(GridPane g, int satir, String ad, String deger) {
		Label a = new Label(ad);
		a.getStyleClass().add("bilet-alan");
		Label d = new Label(deger);
		d.getStyleClass().add("bilet-deger");
		g.add(a, 0, satir);
		g.add(d, 1, satir);
	}

	private static VBox bosDurum(String baslik, String metin) {
		Label b = new Label(baslik);
		b.getStyleClass().add("kart-baslik");
		Label m = new Label(metin);
		m.getStyleClass().add("kart-alt");
		m.setWrapText(true);
		VBox v = new VBox(8, b, m);
		v.getStyleClass().add("bos-durum");
		return v;
	}

	private static HBox lejantKutusu(String stil, String metin) {
		Region kutu = new Region();
		kutu.getStyleClass().addAll("lejant-kutu", stil);
		kutu.setPrefSize(16, 16);
		kutu.setMaxSize(16, 16);
		Label l = new Label(metin);
		l.getStyleClass().add("kart-alt");
		HBox h = new HBox(6, kutu, l);
		h.setAlignment(Pos.CENTER_LEFT);
		return h;
	}

	private static Circle cember(double yaricap, double kalinlik) {
		Circle c = new Circle(yaricap, Color.TRANSPARENT);
		c.setStroke(Color.web("#64748b"));
		c.setStrokeWidth(kalinlik);
		return c;
	}

	private static final ButtonType EVET = new ButtonType("Evet", ButtonBar.ButtonData.OK_DONE); // JAVAFX'İN HAZIR BUTONLARI İNGİLİZCE ("OK")
	private static final ButtonType VAZGEC = new ButtonType("Vazgeç", ButtonBar.ButtonData.CANCEL_CLOSE);
	private static final ButtonType KAPAT = new ButtonType("Kapat", ButtonBar.ButtonData.CANCEL_CLOSE);

	private boolean onay(String baslik, String metin) {
		Alert a = new Alert(Alert.AlertType.CONFIRMATION, metin, EVET, VAZGEC);
		a.setTitle("Onay");
		a.setHeaderText(baslik);
		if (getScene() != null) {
			a.initOwner(getScene().getWindow());
			a.getDialogPane().getStylesheets().addAll(getScene().getStylesheets());
		}
		return a.showAndWait().orElse(VAZGEC) == EVET;
	}

	// ---------------- ÖNİZLEME ----------------
	// ANA PENCERE (4. ÖĞRENCİ) HAZIR OLMADAN BU EKRANI TEK BAŞINA DENEMEK İÇİN: BiletEkrani'NI ÇALIŞTIRIN

	public static void main(String[] args) {
		Application.launch(Onizleme.class, args);
	}

	public static class Onizleme extends Application {
		@Override
		public void start(Stage sahne) {
			Scene scene = new Scene(new BiletEkrani(new VeriMerkezi()), 1150, 720);
			URL css = BiletEkrani.class.getResource("tema.css");
			if (css != null) {
				scene.getStylesheets().add(css.toExternalForm());
			}
			sahne.setTitle("Bilet Ekranı - önizleme");
			sahne.setScene(scene);
			sahne.show();
		}
	}
}
