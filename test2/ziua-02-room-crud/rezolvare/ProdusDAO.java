package ro.ase.produsedb;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao                                        // OPERAȚIILE pe tabel (Room scrie codul)
public interface ProdusDAO {

    // ===== INSERT =====
    @Insert
    void insertProdus(Produs p);

    // ===== SELECT fără parametri =====
    @Query("SELECT * FROM produse")
    List<Produs> getProduse();

    @Query("SELECT COUNT(*) FROM produse")
    int getNrProduse();

    // ===== SELECT cu parametru  (:cat = parametrul cat) =====
    @Query("SELECT * FROM produse WHERE categorie = :cat")
    List<Produs> getByCategorie(String cat);

    // ===== UPDATE fără parametri =====
    @Query("UPDATE produse SET pret = pret * 0.9")
    void reducereToate();

    // ===== UPDATE cu parametri =====
    @Query("UPDATE produse SET stoc = :stocNou WHERE id = :id")
    void updateStoc(long id, int stocNou);

    // ===== DELETE fără parametri =====
    @Query("DELETE FROM produse")
    void deleteAll();

    // ===== DELETE cu parametru =====
    @Query("DELETE FROM produse WHERE pret < :max")
    void deleteSubPret(double max);

    // ===== DELETE cu obiect (caută rândul după id) =====
    @Delete
    void deleteProdus(Produs p);
}
