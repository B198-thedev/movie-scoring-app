package com.example.odevim;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// Veritabaninin kendisi--/The database itself
// entities: bu veritabaninda hangi tablolar var--/entities: which tables exist in this database
// version: sema (kolon/tablo yapisi) her degistiginde bu sayiyi arttirmalisin
//          --/version: bump this number every time you change the schema (columns/tables)
@Database(entities = {PuanEntity.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    // Room, bu metodun gercek kodunu kendisi olusturur--/Room generates the real code for this method itself
    public abstract PuanDao puanDao();

    // Singleton: uygulama boyunca tek bir veritabani baglantisi kullaniyoruz
    // --/Singleton: we use a single database connection for the whole app
    private static volatile AppDatabase instance;

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "cinescore.db")
                            // Odev/gelistirme asamasinda sema (Entity) degistirirsen
                            // Room eski veritabanini silip yeniden olusturur, cokme yasanmaz.
                            // --/While developing, if you change the schema (Entity),
                            // Room deletes and recreates the old database instead of crashing.
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
