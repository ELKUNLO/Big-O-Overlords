package otobusrezervasyon;

import java.util.Scanner;

import javafx.application.Application;

// programin giris noktasi.
// varsayilan olarak JavaFX arayuzunu (Uygulama) acar. "--konsol" parametresiyle eski konsol menusu calisir.
// Not: Main Application'dan turemedigi icin JavaFX jar'larini sadece classpath'e eklemek yeterli olur
// (Application'dan tureyen sinif dogrudan calistirilirsa "JavaFX runtime components are missing" hatasi alinir).

public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--konsol")) {
            konsolMenusu();
        } else {
            Application.launch(Uygulama.class, args);
        }
    }

    private static void konsolMenusu() {
        Scanner girdi = new Scanner(System.in);
        VeriMerkezi veri = new VeriMerkezi();   // acilista dosyadaki tum veriler yuklenir

        boolean devam = true;

        System.out.println("=====================================");
        System.out.println(" vy-012 otobus sefer ve bilet sistemi ");
        System.out.println("=====================================");

        while (devam) {
            System.out.println("\n Bir islem sec:");
            System.out.println("1. seferleri goster");
            System.out.println("2. koltuk durumu (sefer no ile)");
            System.out.println("3. yolcu adi ile bilet ara");
            System.out.println("4. kaydet ve cik");
            System.out.print("secim: ");

            if (!girdi.hasNextLine()) {   // giris kapandiysa veri kaybolmasin
                veri.kaydet("cikista kaydedildi");
                break;
            }
            String secim = girdi.nextLine().trim();   // nextInt yerine: harf girilirse program cokmesin

            switch (secim) {
                case "1" -> veri.getListe().seferleriGoruntule();
                case "2" -> {
                    System.out.print("sefer no: ");
                    try {
                        int no = Integer.parseInt(girdi.nextLine().trim());
                        veri.getBiletYoneticisi().koltuklariGoster(veri.getListe().seferBul(no));
                    } catch (NumberFormatException e) {
                        System.out.println("sefer no sayi olmali.");
                    }
                }
                case "3" -> {
                    System.out.print("ad veya soyad: ");
                    veri.getSiralamaArama().yolcuAdiIleAra(veri.getListe(), girdi.nextLine());
                }
                case "4" -> {
                    System.out.println("kaydediliyor..");
                    veri.kaydet("kaydedildi");
                    System.out.println("kaydedildi.");
                    devam = false;
                }
                default -> System.out.println("yanlis secim, 1 ile 4 arasi gir.");
            }
        }

        girdi.close();
    }
}