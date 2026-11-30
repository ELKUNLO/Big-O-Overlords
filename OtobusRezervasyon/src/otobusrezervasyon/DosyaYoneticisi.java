package otobusrezervasyon;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class DosyaYoneticisi {

    private final String DOSYA_ADI = "sistem_verileri.bus";
    
    public void verileriYukle() {
        //  program açılırken dosyadaki verileri bağlı listeye ve koltuk dizilerine yükle
        File dosya = new File(DOSYA_ADI);

        // dosya yoksa devam etme
        if (!dosya.exists()){
            System.out.println("dosya yok, bos sistem basliyor.");
            return;
        }

        try {
            Scanner oku = new Scanner(dosya);

            while (oku.hasNextLine()){
                String satir = oku.nextLine();
                String[] parca = satir.split(",");

                if (parca.length >= 5){
                    int seferNo = Integer.parseInt(parca[0]);
                    String kalkis = parca[1];
                    String varis = parca[2];
                    double fiyat = Double.parseDouble(parca[3]);
                    String tarih = parca[4];

                }
            }

            oku.close();
            System.out.println("veriler yuklendi.");

        } catch (FileNotFoundException e){
            System.out.println("dosya okunamadi: " + e.getMessage());
        }
    }

    // dosyaya yazma (eski veriyi siler)
    public void verileriKaydet() {
        //  veri yapısındaki tüm verileri dosyaya baştan yaz
        try {
            FileWriter yaz = new FileWriter(DOSYA_ADI);

            // test icin, sonra silinecek
            yaz.write("101,Malatya,Ankara,500.0,12-11-2026\n");

            yaz.close();

        } catch (IOException e){
            System.out.println("kaydederken hata: " + e.getMessage());
        }
    }
}