package otobusrezervasyon;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

// 4. ogrenci - GENEL BAKIS (OZET) EKRANI
// ust kisimda istatistik kartlari, altta seferlerin doluluk durumu ve yaklasan seferler.
// bu ekran veri yapisini DEGISTIRMEZ: siralama bagli listenin bir dizi kopyasi uzerinde yapilir.

public class OzetEkrani extends ScrollPane implements VeriMerkezi.Dinleyici {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");
    private static final DateTimeFormatter VERI_TARIHI = DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final VeriMerkezi veri;

    private final Label lblSefer = new Label(), lblSeferAlt = new Label();
    private final Label lblBilet = new Label(), lblBiletAlt = new Label();
    private final Label lblDoluluk = new Label();
    private final ProgressBar pbDoluluk = new ProgressBar(0);
    private final Label lblGelir = new Label(), lblGelirAlt = new Label();

    private final VBox dolulukListesi = new VBox(2);
    private final VBox yaklasanListesi = new VBox(2);

    public OzetEkrani(VeriMerkezi veri) {
        this.veri = veri;
        getStyleClass().addAll("sayfa", "seffaf-kaydirma");
        setFitToWidth(true);

        pbDoluluk.setMaxWidth(Double.MAX_VALUE);
        HBox kartlar = new HBox(18,
                ozetKarti(Uygulama.SEFER_IKONU, "ikon-indigo", lblSefer, "Toplam sefer", lblSeferAlt),
                ozetKarti(Uygulama.BILET_IKONU, "ikon-yesil", lblBilet, "Satılan bilet", lblBiletAlt),
                ozetKarti(Uygulama.DOLULUK_IKONU, "ikon-turuncu", lblDoluluk, "Genel doluluk", pbDoluluk),
                ozetKarti(Uygulama.PARA_IKONU, "ikon-pembe", lblGelir, "Toplam bilet geliri", lblGelirAlt));

        VBox dolulukKarti = listeKarti("Doluluk Durumu", "En dolu seferler üstte. Bir sefere tıklayınca koltuk krokisi açılır.", dolulukListesi);
        VBox yaklasanKarti = listeKarti("Yaklaşan Seferler", "Tarih ve saate göre ilk 6 sefer.", yaklasanListesi);
        HBox.setHgrow(dolulukKarti, Priority.ALWAYS);
        yaklasanKarti.setPrefWidth(360);
        yaklasanKarti.setMinWidth(320);
        HBox alt = new HBox(18, dolulukKarti, yaklasanKarti);

        VBox icerik = new VBox(20, kartlar, alt);
        icerik.setPadding(new Insets(24));
        setContent(icerik);

        veri.dinleyiciEkle(this);
        verilerDegisti();
    }

    // ---------------- YAPI ----------------

    private static HBox ozetKarti(String ikonYolu, String renk, Label deger, String etiket, Region alt) {
        StackPane ikon = new StackPane(Uygulama.ikon(ikonYolu, 22));
        ikon.getStyleClass().addAll("ozet-ikon", renk);
        deger.getStyleClass().add("ozet-deger");
        Label e = new Label(etiket);
        e.getStyleClass().add("ozet-etiket");
        alt.getStyleClass().add("kart-alt");
        VBox yazilar = new VBox(2, e, deger, alt);
        HBox.setHgrow(yazilar, Priority.ALWAYS);
        HBox kart = new HBox(14, ikon, yazilar);
        kart.setAlignment(Pos.TOP_LEFT);
        kart.getStyleClass().add("kart");
        kart.setPadding(new Insets(18));
        kart.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(kart, Priority.ALWAYS);
        return kart;
    }

    private static VBox listeKarti(String baslik, String aciklama, VBox liste) {
        Label b = new Label(baslik);
        b.getStyleClass().add("kart-baslik");
        Label a = new Label(aciklama);
        a.getStyleClass().add("kart-alt");
        VBox kart = new VBox(6, b, a, liste);
        VBox.setMargin(liste, new Insets(8, 0, 0, 0));
        kart.getStyleClass().add("kart");
        kart.setPadding(new Insets(18));
        return kart;
    }

    // ---------------- VERILER ----------------

    @Override
    public void verilerDegisti() {
        SeferListesi liste = veri.getListe();
        BiletYoneticisi by = veri.getBiletYoneticisi();
        int seferSayisi = liste.seferSayisi();
        int bilet = veri.toplamBiletSayisi();
        int koltuk = veri.toplamKoltukSayisi();
        double gelir = veri.toplamGelir();

        lblSefer.setText(String.valueOf(seferSayisi));
        lblSeferAlt.setText(veri.getSiralamaArama().sehirler(liste).length + " farklı şehir");
        lblBilet.setText(String.valueOf(bilet));
        lblBiletAlt.setText((koltuk - bilet) + " boş koltuk");
        double oran = koltuk == 0 ? 0 : (double) bilet / koltuk;
        lblDoluluk.setText("%" + Math.round(oran * 100));
        pbDoluluk.setProgress(oran);
        lblGelir.setText(String.format(TR, "%,.0f ₺", gelir));
        lblGelirAlt.setText(bilet == 0 ? "henüz satış yok" : String.format(TR, "bilet başı ortalama %,.0f ₺", gelir / bilet));

        // DOLULUK: en dolu seferler ustte
        Sefer[] dolulugaGore = liste.seferleriDiziyeAktar();   // bagli listenin kopyasi, liste sirasi bozulmaz
        diziSirala(dolulugaGore, (a, b) -> Double.compare(by.dolulukOrani(b), by.dolulukOrani(a)));
        dolulukListesi.getChildren().clear();
        for (Sefer s : dolulugaGore) {
            dolulukListesi.getChildren().add(dolulukSatiri(s, by));
        }
        if (dolulugaGore.length == 0) {
            dolulukListesi.getChildren().add(bosYazi("Henüz sefer yok. Seferler ekranından ekleyebilirsiniz."));
        }

        // YAKLASAN: tarih ve saate gore ilk 6
        Sefer[] tariheGore = liste.seferleriDiziyeAktar();
        diziSirala(tariheGore, (a, b) -> Long.compare(zamanAnahtari(a), zamanAnahtari(b)));
        yaklasanListesi.getChildren().clear();
        for (int i = 0; i < tariheGore.length && i < 6; i++) {
            yaklasanListesi.getChildren().add(yaklasanSatiri(tariheGore[i], by));
        }
        if (tariheGore.length == 0) {
            yaklasanListesi.getChildren().add(bosYazi("Yaklaşan sefer yok."));
        }
    }

    private HBox dolulukSatiri(Sefer s, BiletYoneticisi by) {
        Label guzergah = new Label(s.kalkis + "  →  " + s.varis);
        guzergah.getStyleClass().add("satir-baslik");
        Label bilgi = new Label("Sefer " + s.seferNo + "  ·  " + s.ekranTarihi() + "  " + s.saat);
        bilgi.getStyleClass().add("satir-alt");
        VBox sol = new VBox(2, guzergah, bilgi);
        HBox.setHgrow(sol, Priority.ALWAYS);

        double oran = by.dolulukOrani(s);
        ProgressBar pb = new ProgressBar(oran);
        pb.setPrefWidth(170);
        pb.getStyleClass().add(oran >= 0.8 ? "doluluk-yuksek" : oran >= 0.4 ? "doluluk-orta" : "doluluk-dusuk");
        Label sayi = new Label(by.doluKoltukSayisi(s) + " / " + s.koltuklar.length);
        sayi.getStyleClass().add("satir-alt");
        sayi.setMinWidth(54);
        Label yuzde = new Label("%" + Math.round(oran * 100));
        yuzde.getStyleClass().add("satir-baslik");
        yuzde.setMinWidth(42);

        HBox satir = new HBox(14, sol, pb, sayi, yuzde);
        satir.setAlignment(Pos.CENTER_LEFT);
        satir.getStyleClass().add("sefer-satiri");
        int no = s.seferNo;
        satir.setOnMouseClicked(e -> veri.seferSec(veri.getListe().seferBul(no), -1));
        return satir;
    }

    private HBox yaklasanSatiri(Sefer s, BiletYoneticisi by) {
        LocalDate tarih = tarih(s.tarih);
        Label gun = new Label(tarih == null ? "?" : String.valueOf(tarih.getDayOfMonth()));
        gun.getStyleClass().add("takvim-gun");
        Label ay = new Label(tarih == null ? "" : tarih.format(DateTimeFormatter.ofPattern("MMM", TR)).toUpperCase(TR));
        ay.getStyleClass().add("takvim-ay");
        VBox takvim = new VBox(0, gun, ay);
        takvim.setAlignment(Pos.CENTER);
        takvim.getStyleClass().add("takvim");

        Label guzergah = new Label(s.kalkis + " → " + s.varis);
        guzergah.getStyleClass().add("satir-baslik");
        Label bilgi = new Label(s.saat + "  ·  " + by.bosKoltukSayisi(s) + " boş koltuk");
        bilgi.getStyleClass().add("satir-alt");
        VBox orta = new VBox(2, guzergah, bilgi);
        HBox.setHgrow(orta, Priority.ALWAYS);

        Label fiyat = new Label(String.format(TR, "%,.0f ₺", s.fiyat));
        fiyat.getStyleClass().add("rozet");

        HBox satir = new HBox(12, takvim, orta, fiyat);
        satir.setAlignment(Pos.CENTER_LEFT);
        satir.getStyleClass().add("sefer-satiri");
        int no = s.seferNo;
        satir.setOnMouseClicked(e -> veri.seferSec(veri.getListe().seferBul(no), -1));
        return satir;
    }

    // ---------------- YARDIMCILAR ----------------

    private interface Karsilastirici {
        int karsilastir(Sefer a, Sefer b);
    }

    private static void diziSirala(Sefer[] d, Karsilastirici k) {   // dizi kopyasi uzerinde selection sort
        for (int i = 0; i < d.length - 1; i++) {
            int enKucuk = i;
            for (int j = i + 1; j < d.length; j++) {
                if (k.karsilastir(d[j], d[enKucuk]) < 0) {
                    enKucuk = j;
                }
            }
            Sefer gecici = d[i];
            d[i] = d[enKucuk];
            d[enKucuk] = gecici;
        }
    }

    private static long zamanAnahtari(Sefer s) {   // 12/3/2027 14:00 -> 202703121400
        LocalDate t = tarih(s.tarih);
        if (t == null) {
            return Long.MAX_VALUE;
        }
        try {
            String[] p = s.saat.split(":");
            return (t.getYear() * 10000L + t.getMonthValue() * 100 + t.getDayOfMonth()) * 10000L
                    + Integer.parseInt(p[0].trim()) * 100 + Integer.parseInt(p[1].trim());
        } catch (Exception e) {
            return Long.MAX_VALUE;
        }
    }

    private static LocalDate tarih(String metin) {
        try {
            return LocalDate.parse(metin, VERI_TARIHI);
        } catch (Exception e) {
            return null;
        }
    }

    private static Label bosYazi(String metin) {
        Label l = new Label(metin);
        l.getStyleClass().add("kart-alt");
        return l;
    }
}