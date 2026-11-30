package arrayprocess;

public class ArrayProcess {

    public static void diziYaz(int[] dizi) {
        for (int i = 0; i < dizi.length; i++) {
            System.out.println(i + 1 + ". eleman = " + dizi[i]);
        }
    }

    public static int[] elemanEkle(int[] array, int yeniEleman) {
        int yeniDizi[] = new int[array.length + 1];
        for (int i = 0; i < array.length; i++) {
            yeniDizi[i] = array[i];
        }
        yeniDizi[yeniDizi.length - 1] = yeniEleman;

        return yeniDizi;
    }

    public static int[] ilkElemanSil(int[] array) {
        int yeniDizi[] = new int[array.length - 1];
        for (int i = 1; i < array.length; i++) {
            yeniDizi[i - 1] = array[i];
        }
        return yeniDizi;
    }

    public static int diziElemanSay(int[] dizi, int aranan) {
        int count = 0;
        for (int i = 0; i < dizi.length; i++) {
            if (dizi[i] == aranan) {
                count++;
            }
        }
        return count;
    }

    public static int[] diziArananElemanIndeks(int[] dizi, int aranan) {
        int boyut = diziElemanSay(dizi, aranan);
        int[] indexDizi = new int[boyut];
        
        int k = 0;
        for (int i = 0; i < dizi.length; i++) {
            if(dizi[i] == aranan){
                indexDizi[k] = i;
                k++;
            }
        }
        return indexDizi;
    }

    public static void main(String[] args) {

        int dizi[] ={2,3,6,3,7,3,2} ;
        diziYaz(dizi);
        
        
        dizi = elemanEkle(dizi, 8);
        dizi = ilkElemanSil(dizi);
        
        System.out.println("-------------------");
        diziYaz(dizi);
        
        System.out.println(diziElemanSay(dizi, 3) + " tane var");
        
        diziYaz(diziArananElemanIndeks(dizi, 3));
    }

}
