# Exercițiu combinat: JSON + Room → GameStore

**Țintă: 60 de minute.** Combină Seminarul 7 (rețea + JSON) cu Seminarul 9 (Room).

## Ce face aplicația

```
          [ Internet ]                      [ Telefon ]
JSON pe jsonkeeper  ──descarcă──►  parsare  ──insert──►  Baza de date (Room)
                                                               │
                                                          SELECT * │
                                                               ▼
                                                           ListView
```
- **Prima pornire:** baza de date e goală, deci descarcă JSON-ul, îl salvează în baza de date și îl afișează.
- **Pornirile următoare:** citește **direct din baza de date**, fără rețea, deci merge și în mod avion.
- **Butonul „Sincronizează”:** golește baza de date, descarcă din nou și salvează.

## Pasul 0: JSON-ul (5 min)
Pe jsonkeeper.com creezi un array cu 5 jocuri:
```json
[
  { "titlu": "Counter-Strike 2", "gen": "Shooter", "an": 2023, "pret": 0.0, "multiplayer": true },
  { "titlu": "EA FC 27", "gen": "Sport", "an": 2026, "pret": 299.99, "multiplayer": true },
  ...
]
```
Copiezi linkul care, deschis în browser, arată **doar JSON-ul**.

## Pasul 1: setup (5 min)
1. Proiect nou, Empty Views Activity.
2. **Gradle (`:app`):** `room-runtime` + `annotationProcessor(room-compiler)`, versiunea 2.8.5 → **Sync**.
3. **Manifest:** `<uses-permission android:name="android.permission.INTERNET" />`
4. Copiezi **`HttpsManager`** din Seminarul 7 (schimbi doar `package`).

## Pasul 2: `Joc`, aceeași clasă pentru JSON ȘI pentru tabel (5 min)
- `@Entity(tableName = "jocuri")`
- `@PrimaryKey(autoGenerate = true) private Long id;`
- `titlu`, `gen` (String), `an` (int), `pret` (double), `multiplayer` (boolean)
- constructor **fără id** + getteri și setteri pentru **toate** câmpurile (`Alt+Insert`) + `toString()`

**Ideea-cheie:** JSON-ul **nu** are `id`. Parserul creează obiecte cu `id = null`, iar baza de date le dă id la insert.

## Pasul 3: `JocParser` (5 min), din Seminarul 7
`public static List<Joc> parsareJSON(String json)`: `JSONArray` → `for` → `getJSONObject(i)` → `getString` / `getInt` / `getDouble` / `getBoolean` → `new Joc(...)`. În `catch` doar `Log.e`, fără `throw`.

## Pasul 4: `JocDAO` (5 min)
```java
@Dao
public interface JocDAO {
    @Insert
    void insertJocuri(List<Joc> jocuri);          // NOU: @Insert merge și pe o LISTĂ întreagă

    @Query("SELECT * FROM jocuri")
    List<Joc> getJocuri();

    @Query("DELETE FROM jocuri")                  // NOU: golește tabelul
    void deleteAll();

    @Query("SELECT COUNT(*) FROM jocuri")         // câte rânduri sunt
    int getNrJocuri();
}
```

## Pasul 5: `JocDB` (3 min), din Seminarul 9
`@Database(entities = {Joc.class}, version = 1, exportSchema = false)`, singleton cu `allowMainThreadQueries()` + `fallbackToDestructiveMigration(true)`, numele `"jocuri.db"`, plus `public abstract JocDAO getJocDAO();`.

## Pasul 6: layout (5 min)
LinearLayout vertical (`id main`) cu:
- un LinearLayout orizontal cu 2 butoane egale (`0dp` + `weight 1`): `btnSincronizeaza` („Sincronizează”) și `btnSterge` („Șterge tot”);
- `lvJocuri`, un ListView.

## Pasul 7: MainActivity, logica (20 min)

**7.1. Câmpuri:**
```java
private static final String URL_JOCURI = "https://www.jsonkeeper.com/b/....";
private final List<Joc> jocuri = new ArrayList<>();
private ArrayAdapter<Joc> adapter;
private JocDAO dao;
```

**7.2. `onCreate`, după blocul generat:**
- `dao = JocDB.getInstance(getApplicationContext()).getJocDAO();`
- `findViewById` + adaptorul generic pe `jocuri` + `setAdapter`;
- `incarcaDinDB();`
- **decizia:** `if (dao.getNrJocuri() == 0) { descarcaSiSalveaza(); }`
- `btnSincronizeaza` → `descarcaSiSalveaza()`;
- `btnSterge` → `dao.deleteAll()` + `incarcaDinDB()` + Toast.

**7.3. `incarcaDinDB()`.** Ecranul se încarcă **mereu din baza de date**, niciodată direct din JSON:
```java
private void incarcaDinDB() {
    jocuri.clear();
    jocuri.addAll(dao.getJocuri());
    adapter.notifyDataSetChanged();
}
```

**7.4. `descarcaSiSalveaza()`.** Aici se leagă cele două seminarii:
```java
private void descarcaSiSalveaza() {
    new Thread(() -> {                                   // FIR SECUNDAR
        try {
            String json = new HttpsManager(URL_JOCURI).procesare();      // 1. descarc (Sem 7)
            List<Joc> descarcate = JocParser.parsareJSON(json);          // 2. parsez (Sem 7)
            dao.deleteAll();                                             // 3. golesc DB (Sem 9)
            dao.insertJocuri(descarcate);                                // 4. salvez în DB (Sem 9)
            runOnUiThread(() -> {                        // FIR PRINCIPAL
                incarcaDinDB();                                          // 5. afișez DIN DB
                Toast.makeText(this, "Sincronizat: " + descarcate.size() + " jocuri", Toast.LENGTH_SHORT).show();
            });
        } catch (Exception e) {                          // fără internet → nu crapă
            runOnUiThread(() ->
                    Toast.makeText(this, "Eroare de rețea", Toast.LENGTH_SHORT).show());
        }
    }).start();
}
```
Pașii 3 și 4 (baza de date) stau **pe firul secundar**: e locul corect pentru ei, chiar dacă `allowMainThreadQueries()` ne-ar permite și altfel.

## Pasul 8: testele care demonstrează că funcționează
1. **Prima rulare:** apare Toast-ul „Sincronizat: 5 jocuri”, iar lista are 5 jocuri.
2. **Închizi și redeschizi:** lista apare imediat, **fără** Toast. A venit din baza de date.
3. **Modifici un preț pe jsonkeeper, apoi redeschizi aplicația:** vezi tot **prețul vechi** (baza de date nu știe de schimbare). Apeși „Sincronizează” și apare prețul nou.
4. **Mod avion + redeschizi:** lista e tot acolo. Apeși „Sincronizează” și primești „Eroare de rețea”, fără crash.
5. **„Șterge tot”:** lista se golește. Redeschizi aplicația: baza de date e goală, deci descarcă singură din nou.

## Bonus (SQL din Seminarul 9)
- Meniu „Sortează după preț” → `@Query("SELECT * FROM jocuri ORDER BY pret")`
- „Doar multiplayer” → `@Query("SELECT * FROM jocuri WHERE multiplayer = 1")` (în SQLite, boolean = 1/0)
- „Preț mediu” → `@Query("SELECT AVG(pret) FROM jocuri")` → Toast cu 2 zecimale
