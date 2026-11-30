package yenipkg;

import java.util.Scanner;

public class AnaSinif {

    String name;
    int number;
    String color;

    public AnaSinif() {
        this.name = "Belirsiz";
        this.number = 0;
        this.color = "Belirsiz";
    }

    public AnaSinif(String name, int number, String color) {
        this.name = name;
        this.number = number;
        this.color = color;
    }

    public static void yazdir() {

        int sayi = 10;
        System.out.println("sayi = " + sayi);
    }

    public void ikinciSinifDegerYazdir(IkinciSinif iks) {
        System.out.println(iks.getSifre());
        System.out.println(iks.getKullaniciAdi());
        System.out.println(iks.getParaMiktari());
    }

    public IkinciSinif ikinciSinifaDegerAta(int sifreDeger, String kullaniciAdiDeger, int paraMiktari) {

        IkinciSinif ik = new IkinciSinif();
        ik.setSifre(sifreDeger);
        ik.setKullaniciAdi(kullaniciAdiDeger);
        ik.setParaMiktari(paraMiktari);
        return ik;
    }

    public static void main(String[] args) {
        Scanner girdi = new Scanner(System.in);
        AnaSinif as = new AnaSinif();
        IkinciSinif iks = new IkinciSinif();
        IkinciSinif[] isdizi = new IkinciSinif[10];

        for (int i = 0; i < 10; i++) {
            isdizi[i] = new IkinciSinif();
        }

        for (int i = 0; i < 10; i++) {
            System.out.println("lutfen sifreyi giriniz : ");
            int s = girdi.nextInt();

            System.out.println("lutfen kullanici adini giriniz : ");
            String a = girdi.next();

            System.out.println("lutfen para miktarini giriniz : ");
            int n = girdi.nextInt();

            isdizi[i] = as.ikinciSinifaDegerAta(s, a, i);
        }

        for (int i = 0; i < 10; i++) {
            as.ikinciSinifDegerYazdir(isdizi[i]);
        }

        yazdir();
        as.ikinciSinifDegerYazdir(iks);
    }
}
