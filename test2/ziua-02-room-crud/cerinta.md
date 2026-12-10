# Test 2 · Ziua 2: Room complet: INSERT / SELECT / UPDATE / DELETE (ProduseDB)

## Room în 4 mișcări (scurtătura de memorat)
```
1. Gradle   → implementation("androidx.room:room-runtime:2.8.5")
              annotationProcessor("androidx.room:room-compiler:2.8.5")   → Sync
2. @Entity  → clasa = tabel: @PrimaryKey(autoGenerate = true) Long id; constructor FĂRĂ id; getteri + setteri
3. @Dao     → interfață cu operațiile (tabelul de mai jos)
4. @Database→ abstract class ... extends RoomDatabase: singleton getInstance + abstract getDAO()
```

## Cele 4 operații, cu și fără parametri

| Operație | Fără parametri | Cu parametri |
|---|---|---|
| **INSERT** | — | `@Insert void insert(Produs p);` |
| **SELECT** | `@Query("SELECT * FROM produse") List<Produs> getAll();` | `@Query("SELECT * FROM produse WHERE categorie = :cat") List<Produs> getByCategorie(String cat);` |
| **UPDATE** | `@Query("UPDATE produse SET pret = pret * 0.9") void reducereToate();` | `@Query("UPDATE produse SET stoc = :stocNou WHERE id = :id") void updateStoc(long id, int stocNou);` · sau `@Update void update(Produs p);` |
| **DELETE** | `@Query("DELETE FROM produse") void deleteAll();` | `@Query("DELETE FROM produse WHERE pret < :max") void deleteSubPret(double max);` · sau `@Delete void delete(Produs p);` |

**Regula parametrilor:** `:nume` din SQL = parametrul `nume` al metodei. **Fără ghilimele** în jurul lui `:nume`, nici când e String.

`@Update` / `@Delete` primesc **obiectul** și găsesc rândul după **id**. Obiectul trebuie să vină din DB, ca să aibă id.

## Tips
- **Un helper pentru reîncărcare,** ca fiecare buton să fie o singură linie:
  ```java
  private void afiseaza(List<Produs> date) {
      lista.clear();
      lista.addAll(date);
      adapter.notifyDataSetChanged();
  }
  // afiseaza(dao.getAll());   afiseaza(dao.getByCategorie("Electronice"));
  ```
- După **orice** INSERT / UPDATE / DELETE → `afiseaza(dao.getAll())`.
- Agregări: `SELECT COUNT(*)` → `int`, `SELECT SUM(x)` → `double` / `int`, `SELECT AVG(x)` → `double`.
- Sortare: `ORDER BY pret DESC`. Căutare: `WHERE denumire LIKE '%' || :text || '%'`. Boolean în SQL: `= 1` / `= 0`.
- Ai schimbat câmpurile din `@Entity`? → `version++`, altfel crash. Sau dezinstalezi aplicația.
- Eroare la build pe un `@Query` → SQL sau nume de coloană greșit (Room verifică la compilare).

---

## Exercițiu: ProduseDB (~60 min)

**1. Setup + `Produs`**
- `@Entity(tableName = "produse")`
- câmpurile `id` (Long, autoGenerate), `denumire`, `categorie` (String), `pret` (double), `stoc` (int)
- constructor fără id, getteri + setteri, `toString()` („3. Laptop · Electronice · 3500.0 lei · stoc 4”)

**2. `ProdusDAO`** (toate metodele din tabelul de mai sus) + **`ProdusDB`** (singleton, `allowMainThreadQueries()`).

**3. Layout:**
- `etDenumire`, `etPret` (`numberDecimal`), `etStoc` (`number`);
- `spCategorie` (Alimente / Electronice / Haine);
- `btnAdauga`;
- pe un rând: `btnFiltreaza` („Doar categoria aleasă”) și `btnToate`;
- pe un rând: `btnReducere` („−10% la toate”) și `btnStergeIeftine` („Șterge < 10 lei”);
- `lvProduse`.

**4. Cerințe (fiecare = o operație SQL):**

| # | Acțiune | Operație |
|---|---|---|
| a | La pornire, lista din DB | SELECT fără parametri |
| b | „Adaugă” → validare → produs nou | INSERT |
| c | „Doar categoria aleasă” → produsele din categoria selectată în Spinner | SELECT **cu** parametru |
| d | „Toate” | SELECT fără parametri |
| e | „−10% la toate” → toate prețurile scad cu 10% | UPDATE fără parametri |
| f | **Click** pe produs → stocul crește cu 1 | UPDATE **cu** parametri (`updateStoc(p.getId(), p.getStoc() + 1)`) |
| g | **Long click** → AlertDialog „Ștergi?” | DELETE cu obiect (`@Delete`) |
| h | „Șterge < 10 lei” | DELETE **cu** parametru (`deleteSubPret(10)`) |
| i | Toast cu numărul de produse după fiecare operație | `SELECT COUNT(*)` |

**Bonus:**
- un EditText de căutare + buton „Caută” → `LIKE`;
- „Sortează după preț” → `ORDER BY pret DESC`;
- „Valoare stoc” → `SELECT SUM(pret * stoc)` → Toast.

## Verificare
- [ ] Închizi și redeschizi aplicația → produsele sunt tot acolo.
- [ ] Click pe un produs → stocul crește **și rămâne așa** după repornire.
- [ ] „−10%” aplicat de 2 ori → prețurile scad corect (100 → 90 → 81).
