package com.example.odevim;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

// Bu sinif "puanlar" tablosundaki TEK BIR SATIRI temsil eder--/This class represents ONE ROW in the "puanlar" table
// Her @Insert cagrisinda bu tablodan yeni bir satir olusur
@Entity(tableName = "puanlar")
public class PuanEntity {

    // Room otomatik olarak artan bir id atar (1, 2, 3, ...)--/Room auto-generates an incrementing id
    @PrimaryKey(autoGenerate = true)
    public int id;

    // Puanin hangi filme ait oldugu--/Which film this score belongs to
    @ColumnInfo(name = "film_adi")
    public String filmAdi;

    // 0-100 arasi puan--/Score between 0-100
    @ColumnInfo(name = "puan")
    public int puan;

    public PuanEntity(String filmAdi, int puan) {
        this.filmAdi = filmAdi;
        this.puan = puan;
    }
}
