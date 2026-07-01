package com.example.odevim;

//ben bunu eklemeden yapamadım 1 saat uğraştım yapay zeka en sonunda bunu
//yapmamı söyledi tek yapay zeka burada
import java.util.ArrayList;

public class Film {

    // degiskenleri tanimladik
    String isim;
    ArrayList<Integer> puanlar;

    // kurucu metot
    public Film(String isim) {
        this.isim = isim;
        this.puanlar = new ArrayList<>();
    }

    // listeye puan ekliyoruz
    public void puanEkle(int puan) {
        puanlar.add(puan);
    }

    // ortalamayi buluruz
    public double ortalamaHesapla() {
        // hic puan yoksa sifir dondur
        if (puanlar.size() == 0) {
            return 0;
        }

        // toplami bul
        double toplam = 0;
        for (int i = 0; i < puanlar.size(); i++) {
            toplam = toplam + puanlar.get(i);
        }

        // toplami sayiya bolup ortalama ver
        return toplam / puanlar.size();
    }

    // en yuksek puani verir
    public int enYuksekPuanBul() {
        // puan yoksa sifir
        if (puanlar.size() == 0) {
            return 0;
        }

        // ilkini en buyuk saydik
        int enBuyuk = puanlar.get(0);

        // donguyle digerlerine baktik
        for (int i = 1; i < puanlar.size(); i++) {
            if (puanlar.get(i) > enBuyuk) {
                enBuyuk = puanlar.get(i);
            }
        }

        return enBuyuk;
    }
}