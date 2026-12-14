# Cheatsheet Test 2: JSON · Room · Fișiere · SharedPreferences

## 0. SETUP (primele 3 minute)
```xml
<!-- AndroidManifest.xml, deasupra <application> — pentru JSON -->
<uses-permission android:name="android.permission.INTERNET" />
```
```kotlin
// build.gradle.kts (Module :app) → dependencies { } → Sync Now — pentru Room
implementation("androidx.room:room-runtime:2.8.5")
annotationProcessor("androidx.room:room-compiler:2.8.5")
```
- Copiezi `HttpsManager` (îl primești).
- Importurile Java: `Alt+Enter`. **AlertDialog → `androidx.appcompat.app`**.

---

## 1. JSON
```java
// Parser: String → Listă
public static List<Produs> parsare(String json) {
    List<Produs> lista = new ArrayList<>();
    try {
        JSONArray array = new JSONArray(json);
        for (int i = 0; i < array.length(); i++) {
            JSONObject o = array.getJSONObject(i);
            lista.add(new Produs(
                o.getString("nume"),
                o.getDouble("pret"),
                o.getInt("stoc"),
                o.getBoolean("activ"),
                o.getJSONObject("producator").getString("nume")));   // obiect imbricat
        }
    } catch (JSONException e) { Log.e("Parser", "eroare", e); }
    return lista;
}
```
```java
// MainActivity: descărcare pe fir secundar → UI pe firul principal
new Thread(() -> {
    try {
        String json = new HttpsManager(URL).procesare();
        List<Produs> parsate = ProdusParser.parsare(json);
        dao.insertAll(parsate);                                   // dacă se cere salvare în DB
        runOnUiThread(() -> {
            afiseaza(dao.getAll());                               // sau afiseaza(parsate)
            Toast.makeText(this, "Importate " + parsate.size(), Toast.LENGTH_SHORT).show();
        });
    } catch (Exception e) {
        runOnUiThread(() -> Toast.makeText(this, "Eroare rețea", Toast.LENGTH_SHORT).show());
    }
}).start();
```

---

## 2. ROOM: 3 clase
```java
@Entity(tableName = "produse")
public class Produs {
    @PrimaryKey(autoGenerate = true) private long id;
    private String nume; private double pret; private int stoc;
    public Produs(String nume, double pret, int stoc) { ... }   // FĂRĂ id
    // Alt+Insert → Getter and Setter pentru TOATE (inclusiv id)
}
```
```java
@Dao
public interface ProdusDAO {                                     // New → Java Class → INTERFACE
    @Insert void insert(Produs p);
    @Insert void insertAll(List<Produs> lista);
    @Query("SELECT * FROM produse") List<Produs> getAll();
    @Query("SELECT * FROM produse WHERE pret < :max") List<Produs> getSub(double max);
    @Query("SELECT * FROM produse ORDER BY pret DESC") List<Produs> getSortate();
    @Query("SELECT COUNT(*) FROM produse") int count();
    @Query("SELECT SUM(pret * stoc) FROM produse") double valoare();
    @Query("UPDATE produse SET pret = pret * 1.1") void scumpire();                // fără parametri
    @Query("UPDATE produse SET stoc = :stoc WHERE id = :id") void updateStoc(long id, int stoc);   // cu parametri
    @Update void update(Produs p);
    @Query("DELETE FROM produse") void deleteAll();
    @Query("DELETE FROM produse WHERE stoc = 0") void deleteEpuizate();
    @Delete void delete(Produs p);
}
```
```java
@Database(entities = {Produs.class}, version = 1, exportSchema = false)
public abstract class ProdusDB extends RoomDatabase {
    private static ProdusDB instance;
    public static ProdusDB getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context, ProdusDB.class, "produse.db")
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration(true)
                    .build();
        }
        return instance;
    }
    public abstract ProdusDAO getDAO();
}
```
**`Ctrl+F9`**: dacă build-ul trece, Room e configurat corect.

```java
// MainActivity
dao = ProdusDB.getInstance(getApplicationContext()).getDAO();
afiseaza(dao.getAll());                                          // onCreate DOAR citește

private void afiseaza(List<Produs> date) {
    lista.clear(); lista.addAll(date); adapter.notifyDataSetChanged();
}
// după ORICE insert / update / delete:
dao.insert(p);  afiseaza(dao.getAll());                          // NICIODATĂ lista.add(p)
```
```java
// click → UPDATE cu parametri · long click → DELETE
listView.setOnItemClickListener((parent, view, pos, id) -> {
    Produs p = lista.get(pos);
    dao.updateStoc(p.getId(), p.getStoc() + 1);
    afiseaza(dao.getAll());
});
listView.setOnItemLongClickListener((parent, view, pos, id) -> {
    Produs p = lista.get(pos);
    new AlertDialog.Builder(this).setTitle("Ștergere").setMessage("Ștergi " + p.getNume() + "?")
        .setPositiveButton("Da", (d, w) -> { dao.delete(p); afiseaza(dao.getAll()); })
        .setNegativeButton("Nu", null).show();
    return true;
});
```
Ai schimbat câmpurile din `@Entity`? → `version = 2` sau dezinstalezi aplicația.

---

## 3. FIȘIERE TXT
```java
// în clasă
public String writeInFile() { return nume + "," + pret + "," + stoc; }
```
```java
// SCRIERE: Out → Out → write
try (FileOutputStream fos = openFileOutput("produse.txt", MODE_PRIVATE);   // MODE_APPEND = adaugă
     OutputStreamWriter writer = new OutputStreamWriter(fos)) {
    for (Produs p : dao.getAll()) writer.write(p.writeInFile() + "\n");
} catch (IOException e) { Toast.makeText(this, "Eroare scriere", Toast.LENGTH_SHORT).show(); }
```
```java
// CITIRE: In → In → Buffered → readLine
List<Produs> citite = new ArrayList<>();
try (FileInputStream fis = openFileInput("produse.txt");
     BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {
    String linie;
    while ((linie = reader.readLine()) != null) {
        String[] p = linie.split(",");
        citite.add(new Produs(p[0], Double.parseDouble(p[1]), Integer.parseInt(p[2])));
        // boolean: Boolean.parseBoolean(p[3])   ← NU Boolean.getBoolean!
    }
} catch (IOException e) { Toast.makeText(this, "Fișierul nu există", Toast.LENGTH_SHORT).show(); }
```
Doar afișezi textul? `sb.append(linie).append("\n")` → `tv.setText(sb.toString())`.

---

## 4. SHAREDPREFERENCES
```java
public static final String NUME_PREFS = "setari";               // în MainActivity
public static final String CHEIE_NUME = "nume";
```
```java
// SCRIERE: get → edit → put → apply
getSharedPreferences(NUME_PREFS, MODE_PRIVATE).edit()
        .putString(CHEIE_NUME, "Ion")
        .putInt("buget", 100)
        .putBoolean("activ", true)
        .apply();                                                // fără apply NU se salvează
```
```java
// CITIRE: get → getX(cheie, implicit)
SharedPreferences prefs = getSharedPreferences(NUME_PREFS, MODE_PRIVATE);
String nume = prefs.getString(CHEIE_NUME, "");
int buget = prefs.getInt("buget", 0);
// din ALTĂ activitate: getSharedPreferences(MainActivity.NUME_PREFS, MODE_PRIVATE)
```
Nu există `putDouble` (folosești `putFloat`). Tipul la `put` trebuie să fie același cu tipul la `get`.

---

## 5. Bonus din Test 1 (pot apărea)
```java
// launcher (aștept rezultat) — registerForActivityResult în onCreate
launcher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), r -> {
    if (r.getResultCode() == RESULT_OK && r.getData() != null) {
        Produs p = (Produs) r.getData().getSerializableExtra("produs");
        dao.insert(p); afiseaza(dao.getAll());
    }
});
launcher.launch(new Intent(this, AddActivity.class));
// AddActivity: Intent d = new Intent(); d.putExtra("produs", p); setResult(RESULT_OK, d); finish();
// startActivity (nu aștept nimic): startActivity(new Intent(this, Detalii.class));
```
Clasa trimisă prin Intent → `implements Serializable`.

---

## ⚠️ ÎNAINTE SĂ PREDAI (3 reflexe)
1. Thread de rețea în **`try/catch`**.
2. **`androidx.appcompat.app.AlertDialog`**.
3. **Nimic adăugat manual în listă**: `insert` → `afiseaza(dao.getAll())`.

## Strategia pentru 1 oră
Setup → Room + formular → SQL cu parametri → prefs → fișier → JSON. **Rulezi după fiecare bloc. Blocat peste 3–5 minute → treci mai departe.**
