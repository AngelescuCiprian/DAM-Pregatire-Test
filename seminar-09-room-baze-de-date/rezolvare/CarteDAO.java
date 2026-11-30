package ro.ase.cartidb;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao                                          // OPERAȚIILE
public interface CarteDAO {
    @Insert
    void insertCarte(Carte c);

    @Delete                                   // bonus: ștergere (după id)
    void deleteCarte(Carte c);

    @Query("SELECT * FROM carti")
    List<Carte> getCarti();

    @Query("SELECT SUM(nrPagini) FROM carti")
    int getTotalPagini();

    @Query("SELECT AVG(pret) FROM carti")
    double getMediePret();

    @Query("SELECT * FROM carti WHERE pret > :pretMinim")   // bonus: :pretMinim = parametrul metodei
    List<Carte> getCartiPestePret(double pretMinim);

    @Query("SELECT * FROM carti ORDER BY titlu")             // bonus: sortare
    List<Carte> getCartiSortate();
}
