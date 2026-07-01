package com.example.odevim;


import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    // Ekrandaki Elemanları Tanıttık--/We Introduced The Screen Widgets

    EditText filmAdiGirdisi;
    EditText puanGirdisi;
    Button puanEkleButonu;
    Button hesaplaButonu;
    TextView sonucEkrani;

    // Veritabani ve arka planda calisacak islemler icin--/For the database and running work in the background
    // Room, ana thread'de sorgu calistirmaya izin vermez (uygulama donmasin diye)
    // --/Room doesn't allow queries on the main thread (so the app doesn't freeze)
    AppDatabase db;
    ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // İdleri Eşleştirdik--/We Matched The id's
        filmAdiGirdisi = findViewById(R.id.filmAdiGirdisi);
        puanGirdisi = findViewById(R.id.puanGirdisi);
        puanEkleButonu = findViewById(R.id.puanEkleButonu);
        hesaplaButonu = findViewById(R.id.hesaplaButonu);
        sonucEkrani = findViewById(R.id.sonucEkrani);

        // Veritabani baglantisini olusturduk--/We created the database connection
        db = AppDatabase.getInstance(this);

        // Puan Ekle Tuşuna Basinca Çalışır--/Whenever Clicked On Button Called "Puan Ekle" Its Going To Work
        puanEkleButonu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Kutuda Kullanıcı Tarafından Girilen Yazıları Aldık--/ Getting The Informations That User İnputted
                String filmAdi = filmAdiGirdisi.getText().toString().trim();
                String puanMetni = puanGirdisi.getText().toString().trim();

                // Boş Mu? Yoksa Değil Mi? Kontrol Ediyoruz--/Check If It's Empty Or Not
                if (filmAdi.isEmpty() || puanMetni.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Alanlar bos bırakılamaz!", Toast.LENGTH_SHORT).show();
                } else {
                    try {
                        // Yazıyı Sayıya Çeviriyoruz --/ Turning String İnput To Integer İnput
                        int girilenPuan = Integer.parseInt(puanMetni);

                        // 0 İle 100 Arası Mı Değil Mi Diye Kontrol Ediliyor --/ Checking If Its Between 0 and 100
                        if (girilenPuan < 0 || girilenPuan > 100) {
                            Toast.makeText(MainActivity.this, "Hatalı puan girdiniz", Toast.LENGTH_SHORT).show();
                        } else {
                            // Puanı veritabanına kaydediyoruz (arka planda, ana thread'i kilitlemesin diye)
                            // --/ We save the score to the database (in the background, so it doesn't block the main thread)
                            executor.execute(() -> {
                                db.puanDao().puanEkle(new PuanEntity(filmAdi, girilenPuan));
                                runOnUiThread(() ->
                                        Toast.makeText(MainActivity.this, "puan eklendi", Toast.LENGTH_SHORT).show());
                            });
                            // Girdilerden Sonra Girdi Kutularını Boşaltma --/ Emptying The Input Boxes
                            puanGirdisi.setText("");
                        }
                    } catch (NumberFormatException e) {
                        // Kullanıcı sayı olmayan bir şey girdiyse çökmemesi için yakalıyoruz
                        // --/ Catch this so the app doesn't crash if the user enters a non-numeric value
                        Toast.makeText(MainActivity.this, "Lütfen geçerli bir sayı giriniz", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });


        hesaplaButonu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Hesaplamadan önce güncel film adını kutudan okuyoruz
                // --/ We read the current film name from the box before calculating
                String filmAdi = filmAdiGirdisi.getText().toString().trim();

                if (filmAdi.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Önce film adı giriniz", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Veritabanından bu filme ait tüm puanları okuyoruz (arka planda)
                // --/ We read all scores for this film from the database (in the background)
                executor.execute(() -> {
                    List<PuanEntity> kayitlar = db.puanDao().filminPuanlariniGetir(filmAdi);

                    if (kayitlar.isEmpty()) {
                        runOnUiThread(() -> Toast.makeText(MainActivity.this,
                                "İlk önce puan ekleyiniz", Toast.LENGTH_SHORT).show());
                        return;
                    }

                    // Film sınıfının hesaplama mantığını (ortalama/en yüksek) tekrar kullanıyoruz
                    // --/ We reuse the Film class's calculation logic (average/highest)
                    Film film = new Film(filmAdi);
                    for (PuanEntity kayit : kayitlar) {
                        film.puanEkle(kayit.puan);
                    }

                    double ortalama = film.ortalamaHesapla();
                    int enYuksek = film.enYuksekPuanBul();

                    String sonucMetni = "Film Adı: " + film.isim + "\n";
                    sonucMetni = sonucMetni + "Ortalama Puan: " + ortalama + "\n";
                    sonucMetni = sonucMetni + "En Yüksek Puan: " + enYuksek;

                    // TextView güncellemesi ana thread'de yapılmalı--/TextView updates must happen on the main thread
                    String finalSonucMetni = sonucMetni;
                    runOnUiThread(() -> sonucEkrani.setText(finalSonucMetni));
                });
            }
        });
    }
}
