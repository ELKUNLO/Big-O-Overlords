package otobusrezervasyon;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

import javafx.application.Application;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

// 1. OGRENCI - SEFER YONETIMI EKRANI
// solda seferler tablosu (bagli listenin dizi kopyasi), sagda sefer ekleme / guncelleme / silme formu.
// tum islemler SeferListesi metotlari ile veri yapisi uzerinde yapilir, sonra VeriMerkezi.kaydet() dosyayi bastan yazar.

public class SeferEkrani extends BorderPane implements VeriMerkezi.Dinleyici {

    private static final DateTimeFormatter VERI_TARIHI = DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);   // dosyadaki bicim
    private static final DateTimeFormatter EKRAN_TARIHI = DateTimeFormatter.ofPattern("dd.MM.yyyy");   // kullaniciya gosterilen bicim
    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    private final VeriMerkezi veri;

    // tablo
    private final TableView<Sefer> tablo = new TableView<>();
    private final TextField txtFiltre = new TextField();
    private final Label lblSayac = new Label();

    // form
    private final Label lblFormBaslik = new Label();
    private final Label lblFormAlt = new Label();
    private final TextField txtNo = new TextField();
    private final ComboBox<String> cmbKalkis = new ComboBox<>();
    private final ComboBox<String> cmbVaris = new ComboBox<>();
    private final DatePicker dpTarih = new DatePicker();
    private final TextField txtSaat = new TextField();
    private final TextField txtFiyat = new TextField();
    private final Spinner<Integer> spKoltuk = new Spinner<>(1, Sefer.EN_FAZLA_KOLTUK, 40);
    private final Label lblHata = new Label();
    private final Button btnKaydet = new Button();
    private final Button btnSil = new Button("Sil");
    private final Button btnKoltuklar = new Button("Koltukları Gör");

    // null ise form "yeni sefer" modunda. siralama dugumlerin ICINDEKI verileri takas ettigi icin
    // secili sefer nesne olarak degil, numarasiyla hatirlanir ve her yenilemede seferBul ile tekrar bulunur
    private Sefer duzenlenen = null;
    private int duzenlenenNo = -1;

    public SeferEkrani(VeriMerkezi veri) {
        this.veri = veri;
        getStyleClass().add("sayfa");
        setPadding(new Insets(24));

        setCenter(tabloKarti());
        VBox form = formKarti();
        setRight(form);
        BorderPane.setMargin(form, new Insets(0, 0, 0, 20));

        veri.dinleyiciEkle(this);
        verilerDegisti();
        yeniSeferModu();
    }

    // ---------------- TABLO ----------------

    private VBox tabloKarti() {
        Label baslik = new Label("Seferler");
        baslik.getStyleClass().add("kart-baslik");
        lblSayac.getStyleClass().add("rozet");

        txtFiltre.setPromptText("Sefer no, şehir veya tarih ile filtrele…");
        txtFiltre.getStyleClass().add("arama-kutusu");
        txtFiltre.textProperty().addListener((o, eski, yeni) -> tabloyuDoldur());
        HBox.setHgrow(txtFiltre, Priority.ALWAYS);

        Button btnYeni = new Button("+ Yeni Sefer");
        btnYeni.getStyleClass().add("birincil");
        btnYeni.setOnAction(e -> yeniSeferModu());

        HBox ust = new HBox(12, baslik, lblSayac, bosluk(), txtFiltre, btnYeni);
        ust.setAlignment(Pos.CENTER_LEFT);

        TableColumn<Sefer, Number> colNo = new TableColumn<>("No");
        colNo.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().seferNo));
        colNo.setPrefWidth(60);

        TableColumn<Sefer, String> colGuzergah = new TableColumn<>("Güzergah");
        colGuzergah.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().kalkis + "  →  " + c.getValue().varis));
        colGuzergah.setPrefWidth(200);

        TableColumn<Sefer, String> colTarih = new TableColumn<>("Tarih");
        colTarih.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().ekranTarihi()));
        colTarih.setPrefWidth(95);

        TableColumn<Sefer, String> colSaat = new TableColumn<>("Saat");
        colSaat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().saat));
        colSaat.setPrefWidth(60);

        TableColumn<Sefer, String> colFiyat = new TableColumn<>("Fiyat");
        colFiyat.setCellValueFactory(c -> new SimpleStringProperty(String.format(TR, "%,.2f ₺", c.getValue().fiyat)));
        colFiyat.setPrefWidth(100);
        colFiyat.setStyle("-fx-alignment: CENTER-RIGHT;");

        TableColumn<Sefer, Sefer> colDoluluk = new TableColumn<>("Doluluk");
        colDoluluk.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue()));
        colDoluluk.setPrefWidth(170);
        colDoluluk.setCellFactory(k -> new TableCell<>() {   // ilerleme cubugu + "12 / 46"
            private final ProgressBar cubuk = new ProgressBar();
            private final Label yazi = new Label();
            private final HBox kutu = new HBox(8, cubuk, yazi);
            {
                cubuk.setPrefWidth(90);
                kutu.setAlignment(Pos.CENTER_LEFT);
            }

            @Override
            protected void updateItem(Sefer s, boolean bos) {
                super.updateItem(s, bos);
                if (bos || s == null) {
                    setGraphic(null);
                    return;
                }
                BiletYoneticisi by = veri.getBiletYoneticisi();
                double oran = by.dolulukOrani(s);
                cubuk.setProgress(oran);
                cubuk.getStyleClass().removeAll("doluluk-dusuk", "doluluk-orta", "doluluk-yuksek");
                cubuk.getStyleClass().add(oran >= 0.8 ? "doluluk-yuksek" : oran >= 0.4 ? "doluluk-orta" : "doluluk-dusuk");
                yazi.setText(by.doluKoltukSayisi(s) + " / " + s.koltuklar.length);
                setGraphic(kutu);
            }
        });

        tablo.getColumns().add(colNo);
        tablo.getColumns().add(colGuzergah);
        tablo.getColumns().add(colTarih);
        tablo.getColumns().add(colSaat);
        tablo.getColumns().add(colFiyat);
        tablo.getColumns().add(colDoluluk);
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tablo.setPlaceholder(new Label("Gösterilecek sefer yok"));
        VBox.setVgrow(tablo, Priority.ALWAYS);

        tablo.getSelectionModel().selectedItemProperty().addListener((o, eski, yeni) -> {
            if (yeni != null) {
                duzenlemeModu(yeni);
            }
        });
        tablo.setRowFactory(t -> {   // cift tiklama: o seferin koltuklarina git
            TableRow<Sefer> satir = new TableRow<>();
            satir.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !satir.isEmpty()) {
                    veri.seferSec(satir.getItem(), -1);
                }
            });
            return satir;
        });

        Label ipucu = new Label("İpucu: bir sefere çift tıklayınca koltuk krokisi açılır.");
        ipucu.getStyleClass().add("kart-alt");

        VBox kart = new VBox(14, ust, tablo, ipucu);
        kart.getStyleClass().add("kart");
        kart.setPadding(new Insets(18));
        return kart;
    }

    private void tabloyuDoldur() {
        Sefer[] hepsi = veri.getListe().seferleriDiziyeAktar();   // bagli liste -> dizi (tablo sirasi = liste sirasi)
        String filtre = SiralamaArama.sadelestir(txtFiltre.getText().trim());

        int sayi = 0;   // filtreye uyanlari say, sonra o boyutta dizi ac
        for (Sefer s : hepsi) {
            if (filtreyeUyuyor(s, filtre)) {
                sayi++;
            }
        }
        Sefer[] gosterilecek = new Sefer[sayi];
        int i = 0;
        for (Sefer s : hepsi) {
            if (filtreyeUyuyor(s, filtre)) {
                gosterilecek[i++] = s;
            }
        }

        Sefer secili = duzenlenenNo < 0 ? null : veri.getListe().seferBul(duzenlenenNo);
        tablo.setItems(FXCollections.observableArrayList(gosterilecek));
        tablo.refresh();
        if (secili != null) {
            tablo.getSelectionModel().select(secili);
        }
        lblSayac.setText(filtre.isEmpty() ? hepsi.length + " sefer" : sayi + " / " + hepsi.length + " sefer");
    }

    private boolean filtreyeUyuyor(Sefer s, String filtre) {
        if (filtre.isEmpty()) {
            return true;
        }
        String metin = SiralamaArama.sadelestir(s.seferNo + " " + s.kalkis + " " + s.varis + " " + s.tarih + " " + s.ekranTarihi());
        return metin.contains(filtre);
    }

    // ---------------- FORM ----------------

    private VBox formKarti() {
        lblFormBaslik.getStyleClass().add("kart-baslik");
        lblFormAlt.getStyleClass().add("kart-alt");
        lblFormAlt.setWrapText(true);

        cmbKalkis.setEditable(true);
        cmbVaris.setEditable(true);
        cmbKalkis.setPromptText("örn. Malatya");
        cmbVaris.setPromptText("örn. İstanbul");
        cmbKalkis.setMaxWidth(Double.MAX_VALUE);
        cmbVaris.setMaxWidth(Double.MAX_VALUE);

        dpTarih.setPromptText("gg.aa.yyyy");
        dpTarih.setMaxWidth(Double.MAX_VALUE);
        dpTarih.setConverter(new StringConverter<LocalDate>() {   // takvimde Turkiye bicimi: 12.03.2027
            @Override
            public String toString(LocalDate t) {
                return t == null ? "" : t.format(EKRAN_TARIHI);
            }

            @Override
            public LocalDate fromString(String s) {
                try {
                    return (s == null || s.isBlank()) ? null : LocalDate.parse(s.trim(), EKRAN_TARIHI);
                } catch (Exception e) {
                    return null;
                }
            }
        });

        txtSaat.setPromptText("ss:dd  (örn. 14:30)");
        txtFiyat.setPromptText("örn. 1500 veya 1500,50");
        spKoltuk.setEditable(true);
        spKoltuk.setMaxWidth(Double.MAX_VALUE);

        GridPane alanlar = new GridPane();
        alanlar.setHgap(12);
        alanlar.setVgap(6);
        int satir = 0;
        satir = alanEkle(alanlar, satir, "Sefer No", txtNo, "Koltuk Sayısı", spKoltuk);
        satir = alanEkle(alanlar, satir, "Kalkış", cmbKalkis, "Varış", cmbVaris);
        satir = alanEkle(alanlar, satir, "Tarih", dpTarih, "Saat", txtSaat);
        alanlar.add(etiket("Bilet Fiyatı (₺)"), 0, satir++, 2, 1);
        alanlar.add(txtFiyat, 0, satir, 2, 1);

        lblHata.getStyleClass().add("form-hata");
        lblHata.setWrapText(true);
        lblHata.setManaged(false);
        lblHata.setVisible(false);

        btnKaydet.getStyleClass().add("birincil");
        btnKaydet.setMaxWidth(Double.MAX_VALUE);
        btnKaydet.setDefaultButton(true);
        btnKaydet.setOnAction(e -> kaydet());

        btnSil.getStyleClass().add("tehlike");
        btnSil.setOnAction(e -> sil());
        btnKoltuklar.getStyleClass().add("ikincil");
        btnKoltuklar.setOnAction(e -> {
            if (duzenlenen != null) {
                veri.seferSec(duzenlenen, -1);
            }
        });
        HBox altButonlar = new HBox(10, btnKoltuklar, bosluk(), btnSil);

        VBox kart = new VBox(14, lblFormBaslik, lblFormAlt, alanlar, lblHata, btnKaydet, altButonlar);
        kart.getStyleClass().add("kart");
        kart.setPadding(new Insets(20));
        kart.setPrefWidth(360);
        kart.setMinWidth(330);
        return kart;
    }

    private int alanEkle(GridPane g, int satir, String etiket1, Region alan1, String etiket2, Region alan2) {
        g.add(etiket(etiket1), 0, satir);
        g.add(etiket(etiket2), 1, satir);
        g.add(alan1, 0, satir + 1);
        g.add(alan2, 1, satir + 1);
        GridPane.setHgrow(alan1, Priority.ALWAYS);
        GridPane.setHgrow(alan2, Priority.ALWAYS);
        return satir + 2;
    }

    private void yeniSeferModu() {
        duzenlenen = null;
        duzenlenenNo = -1;
        tablo.getSelectionModel().clearSelection();
        lblFormBaslik.setText("Yeni Sefer");
        lblFormAlt.setText("Bilgileri girip \"Seferi Ekle\"ye basın. Sefer listenin sonuna eklenir.");
        txtNo.setText(String.valueOf(veri.getListe().yeniSeferNo()));
        txtNo.setDisable(false);
        cmbKalkis.getEditor().clear();
        cmbVaris.getEditor().clear();
        cmbKalkis.setValue(null);
        cmbVaris.setValue(null);
        dpTarih.setValue(null);
        txtSaat.clear();
        txtFiyat.clear();
        spKoltuk.getValueFactory().setValue(40);
        btnKaydet.setText("Seferi Ekle");
        btnSil.setDisable(true);
        btnKoltuklar.setDisable(true);
        hataGoster(null);
    }

    private void duzenlemeModu(Sefer s) {
        duzenlenen = s;
        duzenlenenNo = s.seferNo;
        BiletYoneticisi by = veri.getBiletYoneticisi();
        lblFormBaslik.setText("Sefer " + s.seferNo);
        lblFormAlt.setText(by.doluKoltukSayisi(s) + " bilet satılmış. Sefer numarası değiştirilemez; koltuk sayısı, dolu koltukların altına düşürülemez.");
        txtNo.setText(String.valueOf(s.seferNo));
        txtNo.setDisable(true);
        cmbKalkis.setValue(s.kalkis);
        cmbKalkis.getEditor().setText(s.kalkis);
        cmbVaris.setValue(s.varis);
        cmbVaris.getEditor().setText(s.varis);
        dpTarih.setValue(LocalDate.parse(s.tarih, VERI_TARIHI));
        txtSaat.setText(s.saat);
        txtFiyat.setText(String.valueOf(s.fiyat));
        spKoltuk.getValueFactory().setValue(s.koltuklar.length);
        btnKaydet.setText("Değişiklikleri Kaydet");
        btnSil.setDisable(false);
        btnKoltuklar.setDisable(false);
        hataGoster(null);
    }

    private void kaydet() {
        // formdaki bilgiler okunur, kurallari Sefer.hataBul kontrol eder (1. ogrenci, Part 1)
        int no;
        try {
            no = Integer.parseInt(txtNo.getText().trim());
        } catch (NumberFormatException e) {
            hataGoster("Sefer numarası tam sayı olmalı.");
            return;
        }
        String kalkis = cmbKalkis.getEditor().getText().trim();
        String varis = cmbVaris.getEditor().getText().trim();
        LocalDate secilenTarih = dpTarih.getValue();
        if (secilenTarih == null) {
            secilenTarih = dpTarih.getConverter().fromString(dpTarih.getEditor().getText());   // elle yazilan tarih
        }
        String tarih = secilenTarih == null ? "" : secilenTarih.format(DateTimeFormatter.ofPattern("d/M/yyyy"));
        String saat = txtSaat.getText().trim();
        if (saat.matches("\\d:\\d\\d")) {
            saat = "0" + saat;   // 9:15 -> 09:15
        }
        double fiyat;
        try {
            fiyat = Double.parseDouble(txtFiyat.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            hataGoster("Fiyat sayı olmalı (örn. 1500 veya 1500,50).");
            return;
        }
        int koltukSayisi;
        try {
            koltukSayisi = Integer.parseInt(spKoltuk.getEditor().getText().trim());
        } catch (NumberFormatException e) {
            hataGoster("Koltuk sayısı tam sayı olmalı.");
            return;
        }

        String hata = Sefer.hataBul(no, kalkis, varis, tarih, saat, fiyat, koltukSayisi);
        if (hata != null) {
            hataGoster(hata);
            return;
        }
        // gecmis tarih sadece YENI seferde veya tarihi DEGISTIRILEN seferde reddedilir (eski kayitlar yine duzenlenebilir)
        if (Sefer.gecmisTarihMi(tarih) && (duzenlenen == null || !tarih.equals(duzenlenen.tarih))) {
            hataGoster("Geçmiş bir tarihe sefer eklenemez. Bugün veya sonraki bir gün seçin.");
            return;
        }

        SeferListesi liste = veri.getListe();
        if (duzenlenen == null) {
            Sefer yeni = new Sefer(no, kalkis, varis, tarih, saat, fiyat, koltukSayisi);
            if (!liste.seferEkle(yeni)) {   // ayni sefer numarasi varsa SeferListesi reddeder
                hataGoster(temizle(liste.getSonMesaj()));
                return;
            }
            duzenlenen = yeni;
            veri.kaydet(no + " numaralı sefer eklendi (" + kalkis + " → " + varis + ")");
        } else {
            if (!liste.seferGuncelle(no, kalkis, varis, tarih, saat, fiyat, koltukSayisi)) {
                hataGoster(temizle(liste.getSonMesaj()));
                return;
            }
            veri.kaydet(no + " numaralı sefer güncellendi");
        }
        hataGoster(null);
        duzenlemeModu(duzenlenen);
    }

    private void sil() {
        if (duzenlenen == null) {
            return;
        }
        Sefer s = duzenlenen;
        int dolu = veri.getBiletYoneticisi().doluKoltukSayisi(s);
        if (dolu > 0) {
            hataGoster(s.seferNo + " numaralı seferde " + dolu + " satılmış bilet var. Önce biletler iptal edilmeli.");
            return;
        }
        if (!onay("Sefer silinsin mi?", s.seferNo + " numaralı sefer (" + s.kalkis + " → " + s.varis + ", " + s.ekranTarihi()
                + ") kalıcı olarak silinecek.")) {
            return;
        }
        if (veri.getListe().seferSil(s.seferNo)) {
            yeniSeferModu();
            veri.kaydet(s.seferNo + " numaralı sefer silindi");
        } else {
            hataGoster(temizle(veri.getListe().getSonMesaj()));
        }
    }

    // ---------------- VeriMerkezi.Dinleyici ----------------

    @Override
    public void verilerDegisti() {
        String[] sehirler = veri.getSiralamaArama().sehirler(veri.getListe());   // 3. ogrencinin metodu
        String kalkis = cmbKalkis.getEditor().getText();
        String varis = cmbVaris.getEditor().getText();
        cmbKalkis.getItems().setAll(sehirler);
        cmbVaris.getItems().setAll(sehirler);
        cmbKalkis.getEditor().setText(kalkis);
        cmbVaris.getEditor().setText(varis);

        if (duzenlenenNo >= 0) {
            Sefer guncel = veri.getListe().seferBul(duzenlenenNo);
            if (guncel == null) {
                yeniSeferModu();   // duzenlenen sefer silinmis
            } else {
                duzenlemeModu(guncel);   // siralamadan sonra ayni numarali seferin guncel dugumu
            }
        }
        tabloyuDoldur();
    }

    // ---------------- YARDIMCILAR ----------------

    private void hataGoster(String mesaj) {
        boolean var = mesaj != null;
        lblHata.setText(var ? mesaj : "");
        lblHata.setVisible(var);
        lblHata.setManaged(var);
    }

    private static String temizle(String mesaj) {   // "Hata: ..." on ekini kaldirir
        return mesaj.startsWith("Hata: ") ? mesaj.substring(6) : mesaj;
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

    private boolean onay(String baslik, String metin) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, metin, ButtonType.OK, ButtonType.CANCEL);
        a.setTitle("Onay");
        a.setHeaderText(baslik);
        if (getScene() != null) {
            a.initOwner(getScene().getWindow());
            a.getDialogPane().getStylesheets().addAll(getScene().getStylesheets());
        }
        return a.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    // ---------------- ONIZLEME ----------------
    // ana pencere (4. ogrenci) hazir olmadan bu ekrani tek basina denemek icin: SeferEkrani'ni calistirin

    public static void main(String[] args) {
        Application.launch(Onizleme.class, args);
    }

    public static class Onizleme extends Application {
        @Override
        public void start(Stage sahne) {
            Scene scene = new Scene(new SeferEkrani(new VeriMerkezi()), 1150, 680);
            URL css = SeferEkrani.class.getResource("tema.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }
            sahne.setTitle("Sefer Ekranı - önizleme");
            sahne.setScene(scene);
            sahne.show();
        }
    }
}
