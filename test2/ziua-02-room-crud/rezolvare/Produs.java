package ro.ase.produsedb;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "produse")              // clasa = TABELUL "produse"
public class Produs {

    @PrimaryKey(autoGenerate = true)        // id dat automat de baza de date (1, 2, 3...)
    private long id;                        // long: 0 = "încă nu are id" → Room îl generează
    private String denumire;                // fiecare câmp = o COLOANĂ
    private String categorie;
    private double pret;
    private int stoc;

    // constructor FĂRĂ id (Alt+Insert → Constructor → bifezi tot în afară de id)
    public Produs(String denumire, String categorie, double pret, int stoc) {
        this.denumire = denumire;
        this.categorie = categorie;
        this.pret = pret;
        this.stoc = stoc;
    }

    // getteri + setteri pentru TOATE câmpurile (Alt+Insert → Getter and Setter → selectezi tot)
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getDenumire() { return denumire; }
    public void setDenumire(String denumire) { this.denumire = denumire; }
    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
    public double getPret() { return pret; }
    public void setPret(double pret) { this.pret = pret; }
    public int getStoc() { return stoc; }
    public void setStoc(int stoc) { this.stoc = stoc; }

    @NonNull
    @Override
    public String toString() {              // asta afișează ArrayAdapter-ul generic
        return id + ". " + denumire + " · " + categorie + " · "
                + String.format("%.2f", pret) + " lei · stoc " + stoc;
    }
}
