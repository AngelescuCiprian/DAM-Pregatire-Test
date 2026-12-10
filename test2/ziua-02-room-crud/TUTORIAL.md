# Tutorial pas cu pas: ProduseDB (Room CRUD)

Urmezi pașii **în ordine**. După pașii marcați cu ▶️ **rulezi**, ca să știi exact unde e problema dacă ceva nu merge.

> **Cronometru:** prima dată, cu tutorialul în față, ~45 min. A doua oară, din memorie, ținta e 30 min.

---

## Pasul 1: Proiectul (2 min)
1. **File → New → New Project → Empty Views Activity → Next**
2. Name: `ProduseDB` · Package: `ro.ase.produsedb` · Language: **Java** → **Finish**
3. Aștepți să termine Gradle (bara de jos).

## Pasul 2: Dependențele Room (3 min)
1. În stânga: **Gradle Scripts → `build.gradle.kts (Module :app)`** (cel cu **:app**, nu cel de proiect).
2. Cauți blocul `dependencies { ... }` de la final și adaugi **în interiorul lui**:
```kotlin
implementation("androidx.room:room-runtime:2.8.5")
annotationProcessor("androidx.room:room-compiler:2.8.5")
```
3. Apeși **Sync Now** (bara galbenă de sus) și aștepți să se termine.

> `room-runtime` = biblioteca. `room-compiler` = generatorul care scrie codul din adnotări. **Fără al doilea**, apare eroarea `ProdusDB_Impl does not exist`.
> Dacă Android Studio subliniază liniile și-ți propune să le muți în `libs.versions.toml`, poți ignora: merg și așa.

## Pasul 3: `strings.xml`, array-ul pentru Spinner (1 min)
`app → res → values → strings.xml`:
```xml
<resources>
    <string name="app_name">ProduseDB</string>
    <string-array name="categorii">
        <item>Alimente</item>
        <item>Electronice</item>
        <item>Haine</item>
    </string-array>
</resources>
```

## Pasul 4: Layout-ul (8 min)
`app → res → layout → activity_main.xml` → comuți pe **Code** (dreapta sus) și înlocuiești tot:
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp"
    tools:context=".MainActivity">

    <EditText
        android:id="@+id/etDenumire"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Denumire"
        android:inputType="text" />

    <EditText
        android:id="@+id/etPret"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Preț"
        android:inputType="numberDecimal" />

    <EditText
        android:id="@+id/etStoc"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Stoc"
        android:inputType="number" />

    <Spinner
        android:id="@+id/spCategorie"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:entries="@array/categorii" />

    <Button
        android:id="@+id/btnAdauga"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Adaugă" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal">

        <Button
            android:id="@+id/btnFiltreaza"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:text="Doar categoria" />

        <Button
            android:id="@+id/btnToate"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:text="Toate" />
    </LinearLayout>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal">

        <Button
            android:id="@+id/btnReducere"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:text="−10% la toate" />

        <Button
            android:id="@+id/btnStergeIeftine"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:text="Șterge &lt; 10 lei" />
    </LinearLayout>

    <ListView
        android:id="@+id/lvProduse"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1" />
</LinearLayout>
```
Ce să reții de aici:
- rădăcina păstrează `android:id="@+id/main"`;
- butoanele egale de pe un rând au `layout_width="0dp"` + `layout_weight="1"`;
- **ListView-ul** are `layout_height="0dp"` + `layout_weight="1"`, adică ocupă restul ecranului, sub butoane;
- prețul are `inputType="numberDecimal"`, ca să poți scrie zecimale;
- `&lt;` în XML înseamnă caracterul `<`.

## Pasul 5: Clasa `Produs`, TABELUL (5 min)
Click dreapta pe pachetul `ro.ase.produsedb` → **New → Java Class** → `Produs`.

1. Scrii adnotarea și câmpurile.
2. `Alt+Insert` → **Constructor** → selectezi **toate câmpurile, în afară de `id`**.
3. `Alt+Insert` → **Getter and Setter** → selectezi **tot**.
4. `Alt+Insert` → **toString()**, apoi îl modifici ca mai jos.

**Importuri** (`Alt+Enter` pe fiecare cuvânt roșu): `androidx.room.Entity`, `androidx.room.PrimaryKey`, `androidx.annotation.NonNull`
```java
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
```

## Pasul 6: Interfața `ProdusDAO`, OPERAȚIILE (5 min)
Click dreapta pe pachet → **New → Java Class** → `ProdusDAO` → în listă alegi **Interface** (nu Class).

**Importuri:** `androidx.room.Dao`, `Insert`, `Query`, `Delete`, `java.util.List`
```java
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
```
**Regula:** `:cat` din SQL = parametrul `cat` al metodei. Fără ghilimele în jurul lui.

## Pasul 7: Clasa `ProdusDB`, BAZA DE DATE (3 min)
Click dreapta pe pachet → **New → Java Class** → `ProdusDB`.

**Importuri:** `android.content.Context`, `androidx.room.Database`, `Room`, `RoomDatabase`
```java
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
```
> ⚠️ **Un singur `getInstance`, cel cu `Context`.** Dacă IDE-ul îți generează și unul fără parametri, șterge-l: întoarce `null`.

▶️ **Build → Make Project** (`Ctrl+F9`). Dacă iese fără erori, Room a generat codul: DAO-ul și baza de date sunt corecte.

## Pasul 8: `MainActivity`, LOGICA (15 min)
Scrii codul **sub** blocul generat (`EdgeToEdge` / `setContentView` / `ViewCompat`).

**Importuri noi** (`Alt+Enter`): `ArrayAdapter`, `Button`, `EditText`, `ListView`, `Spinner`, `Toast`, **`androidx.appcompat.app.AlertDialog`** (alegi varianta **androidx**, nu `android.app`), `java.util.ArrayList`, `java.util.List`
```java
package ro.ase.produsedb;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private final List<Produs> listaProduse = new ArrayList<>();
    private ArrayAdapter<Produs> adapter;
    private ProdusDAO dao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // ---------- 1. view-uri ----------
        EditText etDenumire = findViewById(R.id.etDenumire);
        EditText etPret = findViewById(R.id.etPret);
        EditText etStoc = findViewById(R.id.etStoc);
        Spinner spCategorie = findViewById(R.id.spCategorie);
        Button btnAdauga = findViewById(R.id.btnAdauga);
        Button btnFiltreaza = findViewById(R.id.btnFiltreaza);
        Button btnToate = findViewById(R.id.btnToate);
        Button btnReducere = findViewById(R.id.btnReducere);
        Button btnStergeIeftine = findViewById(R.id.btnStergeIeftine);
        ListView lvProduse = findViewById(R.id.lvProduse);

        // ---------- 2. DAO + adaptor ----------
        dao = ProdusDB.getInstance(getApplicationContext()).getProdusDAO();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaProduse);
        lvProduse.setAdapter(adapter);

        // a) SELECT fără parametri — la pornire
        afiseaza(dao.getProduse());

        // b) INSERT
        btnAdauga.setOnClickListener(v -> {
            String denumire = etDenumire.getText().toString().trim();
            String pretStr = etPret.getText().toString().trim();
            String stocStr = etStoc.getText().toString().trim();
            if (denumire.isEmpty() || pretStr.isEmpty() || stocStr.isEmpty()) {
                Toast.makeText(this, "Completează toate câmpurile!", Toast.LENGTH_SHORT).show();
                return;
            }
            double pret = Double.parseDouble(pretStr);
            int stoc = Integer.parseInt(stocStr);
            String categorie = spCategorie.getSelectedItem().toString();

            dao.insertProdus(new Produs(denumire, categorie, pret, stoc));
            afiseaza(dao.getProduse());            // ⚠️ reîncarc DIN DB → produsul vine cu id-ul real

            etDenumire.setText("");
            etPret.setText("");
            etStoc.setText("");
        });

        // c) SELECT cu parametru — categoria din Spinner
        btnFiltreaza.setOnClickListener(v ->
                afiseaza(dao.getByCategorie(spCategorie.getSelectedItem().toString())));

        // d) SELECT fără parametri
        btnToate.setOnClickListener(v -> afiseaza(dao.getProduse()));

        // e) UPDATE fără parametri
        btnReducere.setOnClickListener(v -> {
            dao.reducereToate();
            afiseaza(dao.getProduse());
        });

        // f) UPDATE cu parametri — click: stoc + 1
        lvProduse.setOnItemClickListener((parent, view, position, id) -> {
            Produs p = listaProduse.get(position);
            dao.updateStoc(p.getId(), p.getStoc() + 1);
            afiseaza(dao.getProduse());
        });

        // g) DELETE cu obiect — long click + AlertDialog
        lvProduse.setOnItemLongClickListener((parent, view, position, id) -> {
            Produs p = listaProduse.get(position);
            new AlertDialog.Builder(this)
                    .setTitle("Ștergere")
                    .setMessage("Ștergi " + p.getDenumire() + "?")
                    .setPositiveButton("Da", (dialog, which) -> {
                        dao.deleteProdus(p);
                        afiseaza(dao.getProduse());
                    })
                    .setNegativeButton("Nu", null)
                    .show();
            return true;
        });

        // h) DELETE cu parametru
        btnStergeIeftine.setOnClickListener(v -> {
            dao.deleteSubPret(10);
            afiseaza(dao.getProduse());
        });
    }

    // Helper: orice listă venită din DB → pe ecran + i) Toast cu COUNT(*)
    private void afiseaza(List<Produs> date) {
        listaProduse.clear();
        listaProduse.addAll(date);
        adapter.notifyDataSetChanged();
        Toast.makeText(this, "Produse în DB: " + dao.getNrProduse(), Toast.LENGTH_SHORT).show();
    }
}
```

### Ordinea în care îl scrii
1. Câmpurile: `listaProduse`, `adapter`, `dao`.
2. Metoda `afiseaza(List<Produs> date)`, **prima**, pentru că o folosesc toate butoanele.
3. În `onCreate`: `findViewById` pe toate view-urile → `dao = ...` → adaptorul → `afiseaza(dao.getProduse())`.
   ▶️ **Rulează**: aplicația pornește cu lista goală și Toast-ul „Produse în DB: 0”.
4. „Adaugă”. ▶️ **Rulează**, adaugă 3 produse, unul sub 10 lei.
5. Restul butoanelor, unul câte unul. ▶️ Rulezi după fiecare.

## Pasul 9: Testele finale
- [ ] Adaugi 3 produse, **închizi complet aplicația și o redeschizi** → produsele sunt acolo.
- [ ] „Doar categoria” → doar categoria aleasă în Spinner. „Toate” → toate.
- [ ] Click pe un produs → stocul crește cu 1 și **rămâne** după repornire.
- [ ] „−10%” de 2 ori: 100 → 90 → 81.
- [ ] Long click → „Da” → produsul dispare.
- [ ] „Șterge < 10 lei” → dispar cele ieftine.

---

## ⚠️ Bugul tău de joi: de ce ți se părea că „nu merge”
```java
Produs p = new Produs(denumire, categorie, pret, stoc);
listaProduse.add(p);                  // ← obiectul ăsta are id = 0!
dao.insertProdus(p);                  //   baza de date i-a dat id 5, dar obiectul din listă are tot 0
```
După asta, **click** (`updateStoc(0, ...)`) și **long click** (`@Delete` cu id 0) **nu găsesc rândul** în baza de date, deci nu se întâmplă nimic.

**Regula de aur:** nu adaugi niciodată manual în listă. **Inserezi în DB, apoi reîncarci lista din DB:**
```java
dao.insertProdus(new Produs(...));
afiseaza(dao.getProduse());           // obiectele vin din DB, cu id-ul real
```

## Erori frecvente
| Eroare | Cauza |
|---|---|
| `Room`, `@Entity` sunt roșii | n-ai dat **Sync Now** după dependențe |
| `ProdusDB_Impl does not exist` | lipsește `annotationProcessor(room-compiler)` |
| Eroare de build pe un `@Query` | coloană scrisă greșit în SQL |
| `Cannot find setter for field` | lipsește un setter în `Produs` |
| `Room cannot verify the data integrity` | ai schimbat câmpurile din `Produs` → `version = 2` sau dezinstalezi aplicația |
| `NumberFormatException` | lipsește validarea câmpurilor goale |
| Click / ștergere nu fac nimic | ai adăugat manual în listă (vezi bugul de mai sus) |
