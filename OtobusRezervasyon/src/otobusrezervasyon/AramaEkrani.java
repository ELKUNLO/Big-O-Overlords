package otobusrezervasyon;

import java.net.URL;
import java.util.Locale;

import javafx.application.Application;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// 3. ÖĞRENCİ - ARAMA, SORGULAMA VE SIRALAMA EKRANI
// ARAMALAR SiralamaArama'NIN DOĞRUSAL ARAMA METOTLARINI, SIRALAMA SELECTION SORT METODUNU KULLANIR.
// SIRALAMA BAĞLI LİSTENİN SIRASINI GERÇEKTEN DEĞİŞTİRİR; YENİ SIRA DOSYAYA DA YAZILIR VE DİĞER EKRANLARDA GÖRÜNÜR.

public class AramaEkrani extends BorderPane implements VeriMerkezi.Dinleyici {

	private static final Locale TR = Locale.forLanguageTag("tr-TR");

	private final VeriMerkezi veri;
	private final SiralamaArama sa;

	// BİLET / YOLCU ARAMA
	private final ToggleGroup aramaTuru = new ToggleGroup();
	private final ToggleButton tbYolcu = new ToggleButton("Yolcu adı / soyadı");
	private final ToggleButton tbBiletNo = new ToggleButton("Bilet no");
	private final TextField txtArama = new TextField();
	private final TableView<Bilet> biletTablosu = new TableView<>();
	private final Label lblBiletSonuc = new Label();

	// SEFER SORGULAMA
	private final ComboBox<String> cmbKalkis = new ComboBox<>();
	private final ComboBox<String> cmbVaris = new ComboBox<>();
	private final TableView<Sefer> sorguTablosu = new TableView<>();
	private final Label lblSorguSonuc = new Label();

	// SIRALAMA
	private final ComboBox<String> cmbKriter = new ComboBox<>();
	private final ToggleGroup yonGrubu = new ToggleGroup();
	private final ToggleButton tbArtan = new ToggleButton("Artan  ↑");
	private final ToggleButton tbAzalan = new ToggleButton("Azalan  ↓");
	private final TableView<Sefer> siraTablosu = new TableView<>();

	public AramaEkrani(VeriMerkezi veri) {
		this.veri = veri;
		this.sa = veri.getSiralamaArama();
		getStyleClass().add("sayfa");
		setPadding(new Insets(24));

		TabPane sekmeler = new TabPane(new Tab("Bilet / Yolcu Ara", biletAramaSekmesi()), new Tab("Sefer Sorgula", sorguSekmesi()),
				new Tab("Sıralama", siralamaSekmesi()));
		sekmeler.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
		sekmeler.getStyleClass().add("kart-sekmeler");
		setCenter(sekmeler);

		veri.dinleyiciEkle(this);
		verilerDegisti();
	}

	// ---------------- 1. SEKME: BİLET / YOLCU ARAMA (DOĞRUSAL ARAMA) ----------------

	private VBox biletAramaSekmesi() {
		tbYolcu.setToggleGroup(aramaTuru);
		tbBiletNo.setToggleGroup(aramaTuru);
		tbYolcu.getStyleClass().add("segment");
		tbBiletNo.getStyleClass().add("segment");
		tbYolcu.setSelected(true);
		aramaTuru.selectedToggleProperty().addListener((o, eski, yeni) -> {
			if (yeni == null) {
				eski.setSelected(true); // HER ZAMAN BİRİ SEÇİLİ KALSIN
			}
			txtArama.setPromptText(tbBiletNo.isSelected() ? "Bilet numarası (örn. B12)" : "Ad veya soyad (örn. ayse, YILMAZ)");
			biletAra();
		});

		txtArama.setPromptText("Ad veya soyad (örn. ayse, YILMAZ)");
		txtArama.getStyleClass().add("arama-kutusu");
		txtArama.textProperty().addListener((o, eski, yeni) -> biletAra()); // YAZDIKÇA ARAR
		HBox.setHgrow(txtArama, Priority.ALWAYS);

		HBox ust = new HBox(12, new HBox(6, tbYolcu, tbBiletNo), txtArama);
		ust.setAlignment(Pos.CENTER_LEFT);

		biletTablosu.getColumns().add(sutun("Bilet", 70, b -> b.getBiletNo()));
		biletTablosu.getColumns().add(sutun("Yolcu", 160, b -> b.getYolcu().getAd() + " " + b.getYolcu().getSoyad()));
		biletTablosu.getColumns().add(sutun("TC No", 115, b -> b.getYolcu().getTcNo()));
		biletTablosu.getColumns().add(sutun("Telefon", 110, b -> b.getYolcu().getTelefon()));
		biletTablosu.getColumns().add(sutun("Sefer", 60, b -> String.valueOf(seferi(b).seferNo)));
		biletTablosu.getColumns().add(sutun("Güzergah", 180, b -> seferi(b).kalkis + " → " + seferi(b).varis));
		biletTablosu.getColumns().add(sutun("Tarih / Saat", 120, b -> seferi(b).ekranTarihi() + "  " + seferi(b).saat));
		biletTablosu.getColumns().add(sutun("Koltuk", 60, b -> String.valueOf(b.getKoltukNo() + 1)));
		biletTablosu.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
		biletTablosu.setPlaceholder(new Label("Aramak için yukarıya yazın"));
		biletTablosu.setRowFactory(t -> {
			TableRow<Bilet> satir = new TableRow<>();
			satir.setOnMouseClicked(e -> { // ÇİFT TIKLAMA: BİLETİN KOLTUĞUNA GİT
				if (e.getClickCount() == 2 && !satir.isEmpty()) {
					Bilet b = satir.getItem();
					veri.seferSec(seferi(b), b.getKoltukNo());
				}
			});
			return satir;
		});
		VBox.setVgrow(biletTablosu, Priority.ALWAYS);

		lblBiletSonuc.getStyleClass().add("kart-alt");
		return sekmeIcerigi(ust, biletTablosu, lblBiletSonuc,
				"Büyük/küçük harf ve Türkçe karakter farkı gözetilmez. Sonuca çift tıklayınca biletin koltuğu açılır.");
	}

	private void biletAra() {
		String aranan = txtArama.getText().trim();
		if (aranan.isEmpty()) {
			biletTablosu.getItems().clear();
			lblBiletSonuc.setText("");
			return;
		}
		Bilet[] sonuc;
		if (tbBiletNo.isSelected()) {
			Bilet b = sa.biletNoIleAra(veri.getListe(), aranan); // BULUNCA DURUR (BİLET NO BENZERSİZ)
			sonuc = (b == null) ? new Bilet[0] : new Bilet[] { b };
		} else {
			sonuc = sa.yolcuAdiIleAra(veri.getListe(), aranan); // TÜM LİSTE TARANIR (AYNI İSİMDE BİRDEN FAZLA YOLCU OLABİLİR)
		}
		biletTablosu.setItems(FXCollections.observableArrayList(sonuc));
		lblBiletSonuc.setText("\"" + aranan + "\" için " + sonuc.length + " bilet bulundu");
	}

	private Sefer seferi(Bilet b) {
		return sa.biletinSeferi(veri.getListe(), b);
	}

	// ---------------- 2. SEKME: SEFER SORGULAMA ----------------

	private VBox sorguSekmesi() {
		cmbKalkis.setEditable(true);
		cmbVaris.setEditable(true);
		cmbKalkis.setPromptText("Kalkış (boş = her yer)");
		cmbVaris.setPromptText("Varış (boş = her yer)");
		cmbKalkis.setPrefWidth(220);
		cmbVaris.setPrefWidth(220);
		cmbKalkis.getEditor().textProperty().addListener((o, eski, yeni) -> sorgula());
		cmbVaris.getEditor().textProperty().addListener((o, eski, yeni) -> sorgula());
		cmbKalkis.valueProperty().addListener((o, eski, yeni) -> sorgula());
		cmbVaris.valueProperty().addListener((o, eski, yeni) -> sorgula());

		Button degistir = new Button("⇄");
		degistir.getStyleClass().add("ikincil");
		degistir.setOnAction(e -> { // KALKIŞ VE VARIŞI YER DEĞİŞTİR (DÖNÜŞ SEFERLERİ)
			String k = cmbKalkis.getEditor().getText();
			cmbKalkis.getEditor().setText(cmbVaris.getEditor().getText());
			cmbVaris.getEditor().setText(k);
		});
		Button temizle = new Button("Temizle");
		temizle.getStyleClass().add("ikincil");
		temizle.setOnAction(e -> {
			cmbKalkis.getEditor().clear();
			cmbVaris.getEditor().clear();
		});

		HBox ust = new HBox(10, cmbKalkis, degistir, cmbVaris, temizle);
		ust.setAlignment(Pos.CENTER_LEFT);

		seferSutunlari(sorguTablosu, false);
		sorguTablosu.setPlaceholder(new Label("Bu güzergahta sefer yok"));
		seferCiftTiklama(sorguTablosu);
		VBox.setVgrow(sorguTablosu, Priority.ALWAYS);
		lblSorguSonuc.getStyleClass().add("kart-alt");

		return sekmeIcerigi(ust, sorguTablosu, lblSorguSonuc,
				"Şehir adının bir kısmını yazmak yeter (\"ist\" → İstanbul). Sefere çift tıklayınca koltuk krokisi açılır.");
	}

	private void sorgula() {
		String k = cmbKalkis.getEditor().getText();
		String v = cmbVaris.getEditor().getText();
		Sefer[] sonuc = sa.seferSorgula(veri.getListe(), k, v);
		sorguTablosu.setItems(FXCollections.observableArrayList(sonuc));
		lblSorguSonuc.setText((k.isBlank() ? "Her yer" : k.trim()) + " → " + (v.isBlank() ? "her yer" : v.trim()) + ": " + sonuc.length + " sefer");
	}

	// ---------------- 3. SEKME: SIRALAMA (SELECTION SORT) ----------------

	private VBox siralamaSekmesi() {
		cmbKriter.getItems().setAll(SiralamaArama.KRITER_ADLARI);
		cmbKriter.getSelectionModel().select(SiralamaArama.TARIH_SAAT);
		tbArtan.setToggleGroup(yonGrubu);
		tbAzalan.setToggleGroup(yonGrubu);
		tbArtan.getStyleClass().add("segment");
		tbAzalan.getStyleClass().add("segment");
		tbArtan.setSelected(true);
		yonGrubu.selectedToggleProperty().addListener((o, eski, yeni) -> {
			if (yeni == null) {
				eski.setSelected(true);
			}
		});

		Button sirala = new Button("Sırala");
		sirala.getStyleClass().add("birincil");
		sirala.setOnAction(e -> {
			int kriter = cmbKriter.getSelectionModel().getSelectedIndex();
			boolean artan = tbArtan.isSelected();
			sa.sirala(veri.getListe(), kriter, artan); // BAĞLI LİSTE YERİNDE SIRALANIR
			veri.kaydet("Seferler " + SiralamaArama.KRITER_ADLARI[kriter].toLowerCase(TR) + " ölçütüne göre "
					+ (artan ? "artan" : "azalan") + " sıralandı (Selection Sort)");
		});

		HBox ust = new HBox(10, etiket("Ölçüt"), cmbKriter, new HBox(6, tbArtan, tbAzalan), bosluk(), sirala);
		ust.setAlignment(Pos.CENTER_LEFT);

		seferSutunlari(siraTablosu, true);
		siraTablosu.setPlaceholder(new Label("Henüz sefer yok"));
		siraTablosu.setSortPolicy(t -> false); // TABLO BAŞLIĞINA TIKLAYARAK HAZIR SIRALAMA YAPILMASIN, SIRALAMAYI BİZİM ALGORİTMAMIZ YAPAR
		seferCiftTiklama(siraTablosu);
		VBox.setVgrow(siraTablosu, Priority.ALWAYS);

		Label bilgi = new Label("Tablo bağlı listenin şu anki sırasını gösterir. Sıralama listenin kendisini değiştirir ve dosyaya kaydedilir.");
		bilgi.getStyleClass().add("kart-alt");
		return sekmeIcerigi(ust, siraTablosu, bilgi, "Selection Sort: her adımda kalan seferlerin en küçüğü (azalanda en büyüğü) öne alınır, O(n²).");
	}

	// ---------------- ORTAK TABLO YARDIMCILARI ----------------

	private interface Metin<T> {
		String al(T nesne);
	}

	private static <T> TableColumn<T, String> sutun(String baslik, double genislik, Metin<T> metin) {
		TableColumn<T, String> c = new TableColumn<>(baslik);
		c.setCellValueFactory(h -> new SimpleStringProperty(metin.al(h.getValue())));
		c.setPrefWidth(genislik);
		return c;
	}

	private void seferSutunlari(TableView<Sefer> tablo, boolean siraNo) {
		if (siraNo) {
			TableColumn<Sefer, Number> sira = new TableColumn<>("#");
			sira.setCellValueFactory(h -> new SimpleObjectProperty<>(tablo.getItems().indexOf(h.getValue()) + 1));
			sira.setPrefWidth(40);
			tablo.getColumns().add(sira);
		}
		BiletYoneticisi by = veri.getBiletYoneticisi();
		tablo.getColumns().add(sutun("Sefer", 60, s -> String.valueOf(s.seferNo)));
		tablo.getColumns().add(sutun("Güzergah", 200, s -> s.kalkis + " → " + s.varis));
		tablo.getColumns().add(sutun("Tarih", 95, s -> s.ekranTarihi()));
		tablo.getColumns().add(sutun("Saat", 60, s -> s.saat));
		tablo.getColumns().add(sutun("Fiyat", 100, s -> String.format(TR, "%,.2f ₺", s.fiyat)));
		tablo.getColumns().add(sutun("Doluluk", 110, s -> by.doluKoltukSayisi(s) + " / " + s.koltuklar.length + "  (%"
				+ Math.round(by.dolulukOrani(s) * 100) + ")"));
		tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
	}

	private void seferCiftTiklama(TableView<Sefer> tablo) {
		tablo.setRowFactory(t -> {
			TableRow<Sefer> satir = new TableRow<>();
			satir.setOnMouseClicked(e -> {
				if (e.getClickCount() == 2 && !satir.isEmpty()) {
					veri.seferSec(satir.getItem(), -1);
				}
			});
			return satir;
		});
	}

	private static VBox sekmeIcerigi(HBox ust, TableView<?> tablo, Label sonuc, String ipucu) {
		Label ip = new Label(ipucu);
		ip.getStyleClass().add("kart-alt");
		ip.setWrapText(true);
		VBox v = new VBox(14, ust, tablo, sonuc, ip);
		v.getStyleClass().add("kart");
		v.setPadding(new Insets(18));
		return v;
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

	// ---------------- VeriMerkezi.Dinleyici ----------------

	@Override
	public void verilerDegisti() {
		String[] sehirler = sa.sehirler(veri.getListe());
		String k = cmbKalkis.getEditor().getText();
		String v = cmbVaris.getEditor().getText();
		cmbKalkis.getItems().setAll(sehirler);
		cmbVaris.getItems().setAll(sehirler);
		cmbKalkis.getEditor().setText(k);
		cmbVaris.getEditor().setText(v);

		siraTablosu.setItems(FXCollections.observableArrayList(veri.getListe().seferleriDiziyeAktar()));
		siraTablosu.refresh();
		biletAra(); // SONUÇLAR GÜNCEL KALSIN (ÖRN. BİLET İPTAL EDİLDİYSE LİSTEDEN DÜŞSÜN)
		sorgula();
	}

	// ---------------- ÖNİZLEME ----------------
	// ANA PENCERE (4. ÖĞRENCİ) HAZIR OLMADAN BU EKRANI TEK BAŞINA DENEMEK İÇİN: AramaEkrani'NI ÇALIŞTIRIN

	public static void main(String[] args) {
		Application.launch(Onizleme.class, args);
	}

	public static class Onizleme extends Application {
		@Override
		public void start(Stage sahne) {
			Scene scene = new Scene(new AramaEkrani(new VeriMerkezi()), 1150, 680);
			URL css = AramaEkrani.class.getResource("tema.css");
			if (css != null) {
				scene.getStylesheets().add(css.toExternalForm());
			}
			sahne.setTitle("Arama Ekranı - önizleme");
			sahne.setScene(scene);
			sahne.show();
		}
	}
}
