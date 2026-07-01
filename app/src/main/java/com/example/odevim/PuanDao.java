package com.example.odevim;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

// DAO = Data Access Object. Veritabanina hangi sorgularin yapilabilecegini tanimlar
// DAO = Data Access Object. Defines which queries can be run on the database
// Room, bu arayuzun gercek kodunu derleme sirasinda kendisi yazar--/Room writes the real implementation of this interface at compile time
@Dao
public interface PuanDao {

    // Yeni bir puan satiri ekler--/Inserts a new score row
    @Insert
    void puanEkle(PuanEntity puan);

    // Belirli bir filme ait TUM puanlari getirir--/Fetches ALL scores belonging to a specific film
    @Query("SELECT * FROM puanlar WHERE film_adi = :filmAdi")
    List<PuanEntity> filminPuanlariniGetir(String filmAdi);
}
