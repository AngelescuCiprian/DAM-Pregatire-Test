package ro.ase.produsedb;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Produs.class}, version = 1, exportSchema = false)
public abstract class ProdusDB extends RoomDatabase {      // BAZA DE DATE

    private static ProdusDB instance;                      // private: o singură instanță
    private static final String DB_NAME = "produse.db";

    public static ProdusDB getInstance(Context context) {  // singleton
        if (instance == null) {
            instance = Room.databaseBuilder(context, ProdusDB.class, DB_NAME)
                    .allowMainThreadQueries()               // DB pe firul principal (laborator)
                    .fallbackToDestructiveMigration(true)   // schimbi câmpurile → recreează DB
                    .build();
        }
        return instance;
    }

    public abstract ProdusDAO getProdusDAO();               // Room o implementează
}
