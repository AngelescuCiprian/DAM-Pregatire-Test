package ro.ase.cartidb;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// version = 2: am adăugat nrPagini → structura tabelului s-a schimbat
@Database(entities = {Carte.class}, version = 2, exportSchema = false)
public abstract class CarteDB extends RoomDatabase {
    private static CarteDB instance;
    public static final String databaseName = "carti.db";

    // FIX: scos getInstance() fără parametri — putea întoarce null dacă era apelat primul
    public static CarteDB getInstance(Context context) {
        if (instance == null) {                       // singleton
            instance = Room.databaseBuilder(context, CarteDB.class, databaseName)
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration(true)
                    .build();
        }
        return instance;
    }

    public abstract CarteDAO getCarteDAO();
}
