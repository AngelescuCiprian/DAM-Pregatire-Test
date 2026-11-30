package ro.ase.cartidb;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "carti")                 // TABELUL
public class Carte {
    @PrimaryKey(autoGenerate = true)         // id dat de baza de date
    private Long id;
    private String titlu;                    // fiecare câmp = o coloană
    private String autor;
    private double pret;
    private int nrPagini;                    // câmpul adăugat → version = 2 în CarteDB

    public Carte(String titlu, String autor, double pret, int nrPagini) {   // FĂRĂ id
        this.titlu = titlu;
        this.autor = autor;
        this.pret = pret;
        this.nrPagini = nrPagini;
    }

    // getteri + setteri pentru TOATE câmpurile (Room are nevoie de ei)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitlu() { return titlu; }
    public void setTitlu(String titlu) { this.titlu = titlu; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public double getPret() { return pret; }
    public void setPret(double pret) { this.pret = pret; }
    public int getNrPagini() { return nrPagini; }
    public void setNrPagini(int nrPagini) { this.nrPagini = nrPagini; }

    @NonNull
    @Override
    public String toString() {
        return id + ". " + titlu + " - " + autor + " (" + pret + " lei, " + nrPagini + " pag.)";
    }
}
