package otobusrezervasyon;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;
import javafx.util.Duration;

// 4. ogrenci - ANA PENCERE
// solda yan menu, ustte sayfa basligi, ortada secilen ekran, altta durum cubugu, sag ustte bildirimler.
// ekranlar (1, 2, 3. ogrencilerin) ayni VeriMerkezi'ni paylasir: biri veriyi degistirince digerleri de yenilenir.

public class Uygulama extends Application {

    // Material Design ikonlarinin cizim yollari (24x24)
    static final String OZET_IKONU = "M3 13h8V3H3v10zm0 8h8v-6H3v6zm10 0h8V11h-8v10zm0-18v6h8V3h-8z";
    static final String SEFER_IKONU = "M17 12h-5v5h5v-5zM16 1v2H8V1H6v2H5c-1.11 0-1.99.9-1.99 2L3 19c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2h-1V1h-2zm3 18H5V8h14v11z";
    static final String BILET_IKONU = "M22 10V6c0-1.11-.9-2-2-2H4c-1.1 0-1.99.89-1.99 2v4c1.1 0 1.99.9 1.99 2s-.89 2-2 2v4c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2v-4c-1.1 0-2-.9-2-2s.9-2 2-2zm-9 7.5h-2v-2h2v2zm0-4.5h-2v-2h2v2zm0-4.5h-2v-2h2v2z";
    static final String ARAMA_IKONU = "M15.5 14h-.79l-.28-.27C15.41 12.59 16 11.11 16 9.5 16 5.91 13.09 3 9.5 3S3 5.91 3 9.5 5.91 16 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z";
    static final String OTOBUS_IKONU = "M4 16c0 .88.39 1.67 1 2.22V20c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h8v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1.78c.61-.55 1-1.34 1-2.22V6c0-3.5-3.58-4-8-4s-8 .5-8 4v10zm3.5 1c-.83 0-1.5-.67-1.5-1.5S6.67 14 7.5 14s1.5.67 1.5 1.5S8.33 17 7.5 17zm9 0c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zm1.5-6H6V6h12v5z";
    static final String DOLULUK_IKONU = "M11 2v20c-5.07-.5-9-4.79-9-10s3.93-9.5 9-10zm2.03 0v8.99H22c-.47-4.74-4.24-8.52-8.97-8.99zm0 11.01V22c4.74-.47 8.5-4.25 8.97-8.99h-8.97z";
    static final String PARA_IKONU = "M11.8 10.9c-2.27-.59-3-1.2-3-2.15 0-1.09 1.01-1.85 2.7-1.85 1.78 0 2.44.85 2.5 2.1h2.21c-.07-1.72-1.12-3.3-3.21-3.81V3h-3v2.16c-1.94.42-3.5 1.68-3.5 3.61 0 2.31 1.91 3.46 4.7 4.13 2.5.6 3 1.48 3 2.41 0 .69-.49 1.79-2.7 1.79-2.06 0-2.87-.92-2.98-2.1h-2.2c.12 2.19 1.76 3.42 3.68 3.83V21h3v-2.15c1.95-.37 3.5-1.5 3.5-3.55 0-2.84-2.43-3.81-4.7-4.4z";

    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    private VeriMerkezi veri;
    private Node[] sayfalar;
    private String[] basliklar;
    private String[] aciklamalar;
    private ToggleButton[] menuButonlari;

    private final BorderPane icerik = new BorderPane();
    private final Label lblBaslik = new Label();
    private final Label lblAciklama = new Label();
    private final Label lblDurum = new Label();
    private final Circle durumNoktasi = new Circle(4);
    private final Label lblOzet = new Label();
    private final VBox bildirimler = new VBox(10);

    @Override
    public void start(Stage sahne) {
        veri = new VeriMerkezi();   // acilista dosyadaki tum veriler veri yapisina yuklenir

        sayfalar = new Node[] { new OzetEkrani(veri), new SeferEkrani(veri), new BiletEkrani(veri), new AramaEkrani(veri) };
        basliklar = new String[] { "Genel Bakış", "Sefer Yönetimi", "Bilet İşlemleri", "Arama ve Sıralama" };
        aciklamalar = new String[] {
                "Seferlerin, satışların ve doluluğun özeti",
                "Sefer ekleyin, güncelleyin veya silin (bağlı liste)",
                "Koltuk krokisinden bilet satın, iptal edin, yolcu ve koltuk değiştirin (koltuk dizisi)",
                "Bilet ve yolcu arayın, güzergah sorgulayın, seferleri sıralayın (doğrusal arama, selection sort)" };

        veri.dinleyiciEkle(new VeriMerkezi.Dinleyici() {
            @Override
            public void verilerDegisti() {
                ozetiGuncelle();
            }

            @Override
            public void seferSecildi(Sefer sefer, int koltukNo) {
                sayfaGoster(2);   // bilet islemleri ekrani o seferi zaten secti
            }

            @Override
            public void durumMesaji(String mesaj, boolean hata) {
                durumGoster(mesaj, hata);
            }
        });

        BorderPane kok = new BorderPane();
        kok.getStyleClass().add("kok");
        kok.setLeft(yanMenu());
        VBox orta = new VBox(ustBaslik(), icerik);
        VBox.setVgrow(icerik, Priority.ALWAYS);
        kok.setCenter(orta);
        kok.setBottom(durumCubugu());

        bildirimler.setAlignment(Pos.TOP_RIGHT);
        bildirimler.setPadding(new Insets(18, 22, 0, 0));
        bildirimler.setPickOnBounds(false);   // bos alan tiklamalari alttaki ekrana gecsin
        StackPane sahneKoku = new StackPane(kok, bildirimler);
        StackPane.setAlignment(bildirimler, Pos.TOP_RIGHT);

        Scene scene = new Scene(sahneKoku, 1340, 830);
        URL css = Uygulama.class.getResource("tema.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        KeyCode[] tuslar = { KeyCode.DIGIT1, KeyCode.DIGIT2, KeyCode.DIGIT3, KeyCode.DIGIT4 };
        for (int i = 0; i < tuslar.length; i++) {   // Ctrl+1..4 ile sayfalar arasi gecis
            int sayfa = i;
            scene.getAccelerators().put(new KeyCodeCombination(tuslar[i], KeyCombination.SHORTCUT_DOWN), () -> sayfaGoster(sayfa));
        }

        sahne.setTitle("Big-O Overlords · Otobüs Sefer ve Bilet Rezervasyon Sistemi");
        sahne.setMinWidth(1150);
        sahne.setMinHeight(720);
        sahne.setScene(scene);
        sahne.setOnCloseRequest(e -> veri.getDosyaYoneticisi().verileriKaydet(veri.getListe()));   // cikarken son durum yazilir

        sayfaGoster(0);
        ozetiGuncelle();
        durumGoster(veri.getDosyaYoneticisi().getSonMesaj(), veri.getDosyaYoneticisi().getUyariSayisi() > 0);
        sahne.show();
    }

    // ---------------- YAN MENU ----------------

    private VBox yanMenu() {
        StackPane logo = new StackPane(ikon(OTOBUS_IKONU, 24));
        logo.getStyleClass().add("marka-ikon");
        Label marka = new Label("Big-O Turizm");
        marka.getStyleClass().add("marka-baslik");
        Label markaAlt = new Label("Sefer ve Bilet Rezervasyonu");
        markaAlt.getStyleClass().add("marka-alt");
        HBox markaKutusu = new HBox(12, logo, new VBox(2, marka, markaAlt));
        markaKutusu.setAlignment(Pos.CENTER_LEFT);

        Label menuBaslik = new Label("MENÜ");
        menuBaslik.getStyleClass().add("menu-baslik");

        ToggleGroup grup = new ToggleGroup();
        String[] ikonlar = { OZET_IKONU, SEFER_IKONU, BILET_IKONU, ARAMA_IKONU };
        String[] adlar = { "Genel Bakış", "Seferler", "Bilet İşlemleri", "Arama & Sıralama" };
        menuButonlari = new ToggleButton[adlar.length];
        VBox menu = new VBox(4);
        for (int i = 0; i < adlar.length; i++) {
            Label kisayol = new Label("Ctrl+" + (i + 1));
            kisayol.getStyleClass().add("kisayol");
            Region bosluk = new Region();
            HBox.setHgrow(bosluk, Priority.ALWAYS);
            Label yazi = new Label(adlar[i]);
            yazi.getStyleClass().add("menu-yazi");
            yazi.setMinWidth(Region.USE_PREF_SIZE);   // yazi kisaltilmasin ("Arama ..." olmasin)
            HBox grafik = new HBox(12, ikon(ikonlar[i], 20), yazi, bosluk, kisayol);
            grafik.setAlignment(Pos.CENTER_LEFT);

            ToggleButton b = new ToggleButton();
            b.setGraphic(grafik);
            b.getStyleClass().add("menu-butonu");
            b.setMaxWidth(Double.MAX_VALUE);
            b.setToggleGroup(grup);
            int sayfa = i;
            b.setOnAction(e -> sayfaGoster(sayfa));
            menuButonlari[i] = b;
            menu.getChildren().add(b);
        }

        Region esneyen = new Region();
        VBox.setVgrow(esneyen, Priority.ALWAYS);

        Label dosyaBaslik = new Label("Veri dosyası");
        dosyaBaslik.getStyleClass().add("menu-alt-baslik");
        Label dosyaAdi = new Label(veri.getDosyaYoneticisi().getDosyaAdi());
        dosyaAdi.getStyleClass().add("menu-alt-deger");
        lblOzet.getStyleClass().add("menu-alt-baslik");
        VBox altKutu = new VBox(dosyaBaslik, dosyaAdi, lblOzet);
        altKutu.getStyleClass().add("menu-alt-kutu");

        VBox yan = new VBox(markaKutusu, menuBaslik, menu, esneyen, altKutu);
        yan.getStyleClass().add("yan-menu");
        return yan;
    }

    // ---------------- UST BASLIK VE DURUM CUBUGU ----------------

    private HBox ustBaslik() {
        lblBaslik.getStyleClass().add("sayfa-baslik");
        lblAciklama.getStyleClass().add("sayfa-alt");
        VBox yazilar = new VBox(2, lblBaslik, lblAciklama);
        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);
        Label tarih = new Label(LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", TR)));
        tarih.getStyleClass().add("tarih-rozeti");
        HBox ust = new HBox(16, yazilar, bosluk, tarih);
        ust.setAlignment(Pos.CENTER_LEFT);
        ust.getStyleClass().add("ust-baslik");
        return ust;
    }

    private HBox durumCubugu() {
        lblDurum.getStyleClass().add("durum-yazi");
        Label surum = new Label("Big-O Overlords · VY-012");
        surum.getStyleClass().add("durum-yazi");
        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);
        HBox cubuk = new HBox(10, durumNoktasi, lblDurum, bosluk, surum);
        cubuk.setAlignment(Pos.CENTER_LEFT);
        cubuk.getStyleClass().add("durum-cubugu");
        return cubuk;
    }

    // ---------------- DAVRANIS ----------------

    private void sayfaGoster(int i) {
        icerik.setCenter(sayfalar[i]);
        lblBaslik.setText(basliklar[i]);
        lblAciklama.setText(aciklamalar[i]);
        menuButonlari[i].setSelected(true);
    }

    private void ozetiGuncelle() {
        lblOzet.setText(veri.getListe().seferSayisi() + " sefer · " + veri.toplamBiletSayisi() + " bilet");
    }

    private void durumGoster(String mesaj, boolean hata) {
        if (mesaj == null || mesaj.isBlank()) {
            return;
        }
        lblDurum.setText(mesaj);
        durumNoktasi.setFill(Color.web(hata ? "#ef4444" : "#22c55e"));
        bildirimGoster(mesaj, hata);
    }

    private void bildirimGoster(String mesaj, boolean hata) {   // sag ustte birkac saniye gorunen bildirim
        Label yazi = new Label((hata ? "⚠  " : "✓  ") + mesaj);
        yazi.setWrapText(true);
        StackPane kutu = new StackPane(yazi);
        kutu.getStyleClass().add("bildirim");
        if (hata) {
            kutu.getStyleClass().add("bildirim-hata");
        }
        kutu.setMaxWidth(460);
        kutu.setMaxHeight(Region.USE_PREF_SIZE);
        if (bildirimler.getChildren().size() >= 3) {
            bildirimler.getChildren().remove(0);
        }
        bildirimler.getChildren().add(kutu);

        FadeTransition gir = new FadeTransition(Duration.millis(180), kutu);
        gir.setFromValue(0);
        gir.setToValue(1);
        gir.play();
        PauseTransition bekle = new PauseTransition(Duration.seconds(hata ? 5 : 3));
        bekle.setOnFinished(e -> {
            FadeTransition cik = new FadeTransition(Duration.millis(300), kutu);
            cik.setToValue(0);
            cik.setOnFinished(ev -> bildirimler.getChildren().remove(kutu));
            cik.play();
        });
        bekle.play();
    }

    // SVG cizim yolundan istenen boyutta ikon (Group, olceklenmis ikonun gercek boyutunu yerlesime bildirir)
    static Node ikon(String yol, double boyut) {
        SVGPath p = new SVGPath();
        p.setContent(yol);
        p.getStyleClass().add("ikon");
        p.setScaleX(boyut / 24);
        p.setScaleY(boyut / 24);
        return new Group(p);
    }
}