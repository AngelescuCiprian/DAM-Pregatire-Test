package ro.ase.farmacieapp;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface MedicamentDAO {
    @Insert void adaugaMedicamente(List<Medicament> lista);                          // INSERT listă (JSON)
    @Insert void adaugaMedicament(Medicament m);                                      // INSERT unul (formular)

    @Query("SELECT * FROM medicament") List<Medicament> getMedicamente();
    @Query("SELECT * FROM medicament WHERE categorie = :cat") List<Medicament> filtreazaCategorie(String cat);
    @Query("SELECT * FROM medicament ORDER BY pret") List<Medicament> getSortateDupaPret();   // FIX 6: sortare
    @Query("SELECT SUM(pret * stoc) FROM medicament") double getValoareStoc();                // FIX 6: SUM

    @Query("UPDATE medicament SET stoc = :stoc WHERE id = :id") void updateStoc(long id, int stoc);
    @Query("UPDATE medicament SET pret = pret * 1.05") void scumpire();

    @Delete void delete(Medicament m);
    @Query("DELETE FROM medicament WHERE stoc = 0") void deleteEpuizate();
}
