# Seminar 9: Baze de date locale cu Room

**Scop:** datele **rămân salvate în telefon** după ce închizi aplicația. Un `ArrayList` se pierde la închidere, o bază de date nu.

**Room** = bibliotecă Google peste **SQLite** (baza de date din telefon). Tu scrii clase Java cu adnotări (`@Entity`, `@Dao`...), iar Room generează singur codul SQL de legătură.

## Cele 3 piese (+ activitatea care le folosește)

```
Biblioteca.java      @Entity    = TABELUL        (o clasă = un tabel, un obiect = un rând)
BibliotecaDAO.java   @Dao       = OPERAȚIILE     (insert, select, update, delete)
BibliotecaDB.java    @Database  = BAZA DE DATE   (leagă tabelele de DAO-uri, o singură instanță)
MainActivity.java               = FOLOSIREA      (getInstance → getDAO → insert / select → ListView)
```

## 0. Gradle: fără asta nimic nu compilează

`build.gradle.kts (Module :app)` → `dependencies { }`:
```kotlin
implementation("androidx.room:room-runtime:2.8.5")
annotationProcessor("androidx.room:room-compiler:2.8.5")   // generează codul din adnotări
```
Apoi **Sync Now**. (Profesorul a pus aceleași lucruri prin `libs.versions.toml`. E echivalent.)

## 1. Entitatea (tabelul)

```java
@Entity(tableName = "Biblioteca")          // numele tabelului
public class Biblioteca {
    @PrimaryKey(autoGenerate = true)       // id generat automat: 1, 2, 3...
    private Long id;                       // Long (nu long) → null = "generează-l tu"
    private String denumire;               // fiecare câmp = o COLOANĂ
    private String adresa;
    private int capacitate;

    public Biblioteca(int capacitate, String adresa, String denumire) { ... }   // FĂRĂ id
    // getteri + setteri pentru TOATE câmpurile (inclusiv setId) — Room are nevoie de ei
}
```
- Constructorul **nu** primește `id`, pentru că baza de date îl dă la insert.
- Room are nevoie de **getteri și setteri** pentru câmpurile `private`. Le generezi cu `Alt+Insert` → *Getter and Setter* → selectezi tot.
- Un câmp pe care **nu** vrei să-l salvezi primește `@Ignore`.

## 2. DAO (operațiile)

```java
@Dao
public interface BibliotecaDAO {          // interfață: doar semnături, Room scrie corpul
    @Insert
    void insertBiblioteca(Biblioteca b);

    @Update
    void updateBiblioteca(Biblioteca b);  // caută după id și modifică rândul

    @Delete
    void deleteBiblioteca(Biblioteca b);  // caută după id și șterge rândul

    @Query("SELECT * FROM biblioteca")
    List<Biblioteca> getBiblioteci();
}
```
- `@Insert`, `@Update` și `@Delete` sunt gata făcute, nu scrii SQL.
- Pentru tot restul folosești **`@Query("...SQL...")`**. Room verifică SQL-ul **la compilare**, deci o greșeală de scriere apare ca eroare de build.

## 3. Baza de date (singleton)

```java
@Database(entities = {Biblioteca.class}, version = 1, exportSchema = false)
public abstract class BibliotecaDB extends RoomDatabase {
    private static BibliotecaDB instance;

    public static BibliotecaDB getInstance(Context context) {
        if (instance == null) {                         // creez o singură dată (singleton)
            instance = Room.databaseBuilder(context, BibliotecaDB.class, "biblioteci.db")
                    .allowMainThreadQueries()           // permit DB pe firul principal (doar la laborator!)
                    .fallbackToDestructiveMigration(true) // schimb structura → șterge și recreează DB
                    .build();
        }
        return instance;
    }

    public abstract BibliotecaDAO getBibliotecaDAO();   // Room implementează metoda
}
```

| Element | Ce înseamnă |
|---|---|
| `entities = {...}` | ce tabele are baza |
| `version = 1` | versiunea **structurii**: **crește-o când adaugi sau modifici câmpuri** în entitate |
| `abstract class` + `abstract getDAO()` | Room generează implementarea |
| singleton (`if instance == null`) | o singură conexiune la baza de date în toată aplicația |
| `allowMainThreadQueries()` | normal, DB-ul se accesează pe un fir secundar (ca rețeaua); asta e scurtătura de laborator |
| `fallbackToDestructiveMigration(true)` | la schimbarea versiunii, **șterge datele** și recreează tabelele |

## 4. Folosirea (MainActivity)

```java
BibliotecaDB db = BibliotecaDB.getInstance(getApplicationContext());
db.getBibliotecaDAO().insertBiblioteca(new Biblioteca(200, "Unirii", "Biblioteca Centrala"));
List<Biblioteca> lista = db.getBibliotecaDAO().getBiblioteci();
ArrayAdapter<Biblioteca> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lista);
listView.setAdapter(adapter);
```
Observație: la **fiecare** pornire se mai inserează o „Biblioteca Centrala”, cu id 1, 2, 3... Asta dovedește că datele **rămân** între rulări.

**După un insert/update/delete, lista din ListView NU se schimbă singură.** Recitești din DB și reîncarci:
```java
lista.clear();
lista.addAll(dao.getBiblioteci());
adapter.notifyDataSetChanged();
```

## 5. SQL de știut

```sql
SELECT * FROM biblioteca                              -- toate
SELECT * FROM biblioteca ORDER BY capacitate DESC     -- sortate
SELECT * FROM biblioteca WHERE capacitate > :min      -- filtrare cu parametru
SELECT COUNT(*) FROM biblioteca                       -- câte rânduri
SELECT SUM(capacitate) FROM biblioteca                -- total
SELECT AVG(capacitate) FROM biblioteca                -- medie
DELETE FROM biblioteca                                -- golește tabelul
```
**Parametrul** `:min` din SQL = parametrul `min` al metodei:
```java
@Query("SELECT * FROM biblioteca WHERE capacitate > :min")
List<Biblioteca> getPesteCapacitate(int min);

@Query("SELECT SUM(capacitate) FROM biblioteca")
int getTotalCapacitate();

@Query("SELECT AVG(capacitate) FROM biblioteca")
double getMedieCapacitate();
```

## Erori frecvente

| Eroare | Cauza |
|---|---|
| `cannot find symbol: Room` / `@Entity` roșu | lipsesc dependențele sau n-ai dat Sync |
| `BibliotecaDB_Impl does not exist` | lipsește `annotationProcessor(room-compiler)` |
| `Room cannot verify the data integrity... schema has changed` | ai adăugat un câmp, dar **n-ai crescut `version`** |
| `Cannot access database on the main thread` | lipsește `allowMainThreadQueries()` |
| Eroare de build pe un `@Query` | SQL greșit sau nume de coloană greșit: Room verifică la compilare |
| `Cannot find setter for field` | lipsesc setterii din entitate |
| Lista nu se actualizează după insert | n-ai recitit din DB + `notifyDataSetChanged()` |
| Vrei să pornești de la zero | dezinstalezi aplicația de pe emulator (șterge DB-ul) |
