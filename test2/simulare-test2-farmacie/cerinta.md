# Simulare Test 2: FarmacieApp

**Timp: 100 de minute · 9p + 1p din oficiu** · `findViewById`, butoane simple (fără meniu), ListView cu **adaptor generic**.
Cerințele sunt **independente**: dacă te blochezi la una, treci la următoarea.

---

**1. (1.5p) Clasă + activitate nouă + launcher**
- Clasa `Medicament`:
  - `denumire` (String), `producator` (String), `categorie` (Antibiotic / Analgezic / Vitamine), `pret` (double), `stoc` (int), `compensat` (boolean);
  - `toString()`.
- Activitatea `AddMedicamentActivity`:
  - EditText pentru denumire, producător, preț și stoc, **Spinner** pentru categorie, **CheckBox** „Compensat”, buton „Salvează”;
  - validare: câmpuri goale, prețul mai mare decât 0 (altfel Toast).
- Se deschide din `MainActivity` cu **`launcher.launch()`** și întoarce obiectul cu `setResult`.
- `Log.d` în callback cu medicamentul primit.

**2. (1.5p) JSON**
- Pe **jsonkeeper**, 5 medicamente, fiecare cu obiect imbricat:
  ```json
  { "denumire": "Paracetamol", "categorie": "Analgezic", "pret": 12.5, "stoc": 20, "compensat": true,
    "producator": { "nume": "Zentiva", "tara": "Romania" } }
  ```
- Butonul „Import JSON”: descarcă, parsează (`producator` = numele din obiectul imbricat) și afișează în ListView + Toast „Importate X medicamente”.
- Fără internet, aplicația nu crapă.

**3. (3p) Room** (`@Entity` + `@Dao` + `@Database`)
- **a. (0.5p) INSERT:** medicamentele importate din JSON (punctul 2) și cele adăugate din formular (punctul 1) se salvează în DB. La pornire, lista se încarcă **din DB**.
- **b. (0.5p) SELECT cu parametru:** un Spinner `spFiltru` pe ecranul principal + butonul „Filtrează” → doar categoria aleasă. Butonul „Toate” → toate medicamentele.
- **c. (0.5p) UPDATE cu parametri:** **click** pe medicament → AlertDialog „Vinzi o bucată?”:
  - „Da” → `stoc - 1` în DB;
  - dacă stocul e deja 0 → Toast „Stoc epuizat!”.
- **d. (0.5p) UPDATE fără parametri:** butonul „Scumpire 5%” → toate prețurile cresc cu 5%.
- **e. (0.5p) DELETE cu obiect:** **long click** → AlertDialog „Ștergi?” → `@Delete`.
- **f. (0.5p) DELETE cu condiție:** butonul „Șterge epuizate” → șterge medicamentele cu `stoc = 0`.

**4. (1p) Fișier txt + a doua activitate cu `startActivity`**
- Butonul „Raport” scrie **toate medicamentele din DB** în `raport.txt` (o linie per medicament), apoi deschide `RaportActivity` cu **`startActivity()`**.
- `RaportActivity` **citește fișierul** și afișează conținutul într-un TextView.

**5. (1p) SharedPreferences**
- Pe ecranul principal: EditText „Farmacist de serviciu” + butonul „Salvează” → salvezi numele în prefs.
- La pornire, TextView-ul `tvSalut` afișează „Farmacist de serviciu: X”.
- `RaportActivity` citește numele din **aceleași** prefs și îl afișează deasupra raportului („Raport întocmit de: X”).

**6. (1p) Operații pe listă + Log/Toast**
- Butonul „Sortează după preț” → crescător (SQL `ORDER BY` sau `lista.sort`).
- Butonul „Valoare stoc” → Toast cu `SUM(pret * stoc)`, cu 2 zecimale.

---

## Ordinea recomandată (strânge întâi punctele sigure)
1. **Setup** (2 min): Manifest `INTERNET` · Gradle Room (2 linii) → Sync · copiezi `HttpsManager` · scoți nimic din temă (n-ai meniu).
2. **3a + Room** (Entity / DAO / DB → `Ctrl+F9`) + ecranul principal cu ListView și încărcare din DB.
3. **1** (formular + launcher), pentru că îți dă și date în DB, ca să poți testa restul.
4. **3b–3f**, câte un buton pe rând. Rulezi după fiecare.
5. **5** (prefs): 10 minute, puncte ușoare.
6. **4** (fișier + RaportActivity).
7. **2** (JSON) și **6**.

## Cele 3 reflexe
1. Thread de rețea în **`try/catch`**.
2. **`androidx.appcompat.app.AlertDialog`**.
3. **Nu adaugi manual în listă:** `insert` → `afiseaza(dao.getAll())`. `onCreate` doar **citește** din DB.

## Hint-uri (doar dacă te blochezi peste 5 min)
- Obiectul primit din launcher → `dao.insert(m)` → `afiseaza(dao.getAll())`.
- JSON → DB: `dao.insertAll(listaParsata)` în thread, apoi `runOnUiThread(() -> afiseaza(dao.getAll()))`.
- Valoarea stocului: `@Query("SELECT SUM(pret * stoc) FROM medicamente") double getValoareStoc();`
- Raport: `for (Medicament m : dao.getAll()) writer.write(m.writeInFile() + "\n");`
- Citirea în `RaportActivity`: `StringBuilder sb` → `sb.append(linie).append("\n")` → `tv.setText(sb.toString())`.
- Prefs în a doua activitate: `getSharedPreferences(MainActivity.NUME_PREFS, MODE_PRIVATE).getString(MainActivity.CHEIE_FARMACIST, "-")`.
