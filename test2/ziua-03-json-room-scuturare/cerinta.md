# Test 2 · Ziua 3: „Scuturare” JSON + Room (FotbalDB)

## Checklist de setup: ce pui ÎNAINTE de cod

| Topic | Unde | Ce scrii | De memorat? |
|---|---|---|---|
| **JSON** | `AndroidManifest.xml`, deasupra lui `<application>` | `<uses-permission android:name="android.permission.INTERNET" />` | ✅ da |
| **JSON** | pachetul tău | copiezi `HttpsManager` (îl primești la test) | — |
| **Room** | `build.gradle.kts (Module :app)` → `dependencies { }` | `implementation("androidx.room:room-runtime:2.8.5")`<br>`annotationProcessor("androidx.room:room-compiler:2.8.5")` → **Sync Now** | ✅ da |

- **JSON nu are nevoie de nimic în Gradle**: `org.json` vine deja cu Android.
- **Importurile din Java (`import ...`) NU se memorează**: le adaugi cu `Alt+Enter` pe cuvântul roșu. Atenție doar la `AlertDialog`, unde alegi **`androidx.appcompat.app.AlertDialog`**.
- **Setare care-ți scrie importurile singură:** *File → Settings → Editor → General → Auto Import* → bifezi **„Add unambiguous imports on the fly”** și **„Optimize imports on the fly”**.

## Tips: scriere rapidă

| Ce | Cum |
|---|---|
| constructor / getteri+setteri / `toString` | `Alt+Insert` |
| interfață nouă (DAO) | New → Java Class → alegi **Interface** |
| variabilă din expresie | scrii `dao.getJucatori()` + **`.var`** + Enter → `List<Jucator> jucatori = dao.getJucatori();` |
| for-each | `lista.for` + Enter, sau `iter` + Tab |
| try/catch în jurul unui bloc | selectezi codul → `Ctrl+Alt+T` → try/catch |
| Toast / Log | `Toast` + Tab / `logd` + Tab |
| verifici dacă Room e corect configurat | `Ctrl+F9` (Make Project) |
| termini linia (`;` și acolade) | `Ctrl+Shift+Enter` |

---

## Exercițiu: FotbalDB (~40 min)

```
jsonkeeper ──descarcă──► parsare ──insert──► Room ──SELECT──► ListView
```

**Pasul 0: JSON** pe jsonkeeper, cu 6 jucători:
```json
[
  { "nume": "Messi", "echipa": "Inter Miami", "goluri": 12, "rating": 9.1, "titular": true },
  ...
]
```

**Pasul 1: setup:** checklist-ul de mai sus (Manifest + Gradle + `HttpsManager`).

**Pasul 2: `Jucator`**, o singură clasă pentru JSON **și** pentru tabel:
- `@Entity(tableName = "jucatori")`, `@PrimaryKey(autoGenerate = true) private long id;`
- `nume`, `echipa` (String), `goluri` (int), `rating` (double), `titular` (boolean)
- constructor **fără id**, getteri + setteri pentru tot, `toString()`

**Pasul 3: `JucatorParser`:** `JSONArray` → `for` → `getJSONObject(i)` → `getString` / `getInt` / `getDouble` / `getBoolean` → `new Jucator(...)`.

**Pasul 4: `JucatorDAO`:**
```java
@Insert void insertJucatori(List<Jucator> jucatori);                          // INSERT o listă
@Query("SELECT * FROM jucatori") List<Jucator> getJucatori();                 // SELECT fără parametri
@Query("SELECT * FROM jucatori WHERE goluri >= :min ORDER BY goluri DESC")
List<Jucator> getGolgheteri(int min);                                         // SELECT cu parametru
@Query("UPDATE jucatori SET goluri = :goluri WHERE id = :id")
void updateGoluri(long id, int goluri);                                       // UPDATE cu parametri
@Query("DELETE FROM jucatori") void deleteAll();                              // DELETE fără parametri
@Delete void deleteJucator(Jucator j);                                        // DELETE cu obiect
@Query("SELECT SUM(goluri) FROM jucatori") int getTotalGoluri();              // agregare
```

**Pasul 5: `JucatorDB`:** singleton cu `allowMainThreadQueries()`, numele `"fotbal.db"`.

**Pasul 6: Layout:**
- pe un rând: `btnImport` („Importă JSON”), `btnGolgheteri` („≥ 5 goluri”), `btnToate`;
- `lvJucatori` (`height 0dp` + `weight 1`).

**Pasul 7: MainActivity:**

| Acțiune | Ce face |
|---|---|
| pornire | `afiseaza(dao.getJucatori())` |
| **„Importă JSON”** | `new Thread` → descarcă → parsează → `deleteAll()` → `insertJucatori(lista)` → `runOnUiThread` → `afiseaza(dao.getJucatori())` + Toast „Importați X jucători” · totul în `try/catch` |
| „≥ 5 goluri” | `afiseaza(dao.getGolgheteri(5))` |
| „Toate” | `afiseaza(dao.getJucatori())` |
| **click** | gol marcat: `updateGoluri(j.getId(), j.getGoluri() + 1)` → reîncarci |
| **long click** | AlertDialog → `deleteJucator(j)` → reîncarci |
| helper `afiseaza(List<Jucator>)` | `clear` + `addAll` + `notify` + Toast „Total goluri: X” |

## Verificare
- [ ] „Importă JSON” → apar cei 6 jucători. **Repornești aplicația** → sunt tot acolo, fără să mai importi.
- [ ] „Importă JSON” de 2 ori → tot 6, nu 12 (de aceea `deleteAll()` vine înainte de insert).
- [ ] Click pe un jucător → golurile cresc și rămân după repornire.
- [ ] Mod avion + „Importă JSON” → Toast de eroare, fără crash, iar lista veche rămâne.
