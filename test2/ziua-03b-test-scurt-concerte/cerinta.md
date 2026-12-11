# Test scurt: ConcerteApp (JSON + Room, cerințe independente)

**45 de minute · 9p + 1p din oficiu.** O singură activitate, butoane simple, ListView cu adaptor generic.

**Strategia de test:** blocurile **A (JSON)** și **B (Room)** sunt **independente**. Dacă JSON-ul nu-ți iese, sari direct la B și populezi baza de date cu butonul „Date de test”, ca să iei punctele de acolo.

## Setup (înainte de orice)
- Manifest: `<uses-permission android:name="android.permission.INTERNET" />`
- Gradle (`:app`): `room-runtime` + `annotationProcessor(room-compiler)` 2.8.5 → **Sync**
- Copiezi `HttpsManager`
- Layout: 2 rânduri a câte 2 butoane + „Date de test” + ListView (`0dp` + `weight 1`)

Butoane: `btnDescarca` („Descarcă JSON”), `btnSalveaza` („Salvează în DB”), `btnDinDB` („Din DB”), `btnIeftine` („Sub 200 lei”), `btnTest` („Date de test”)

---

## Bloc A: JSON (4p)
**A1 (1p)** Pe jsonkeeper, 5 concerte, cu obiectul imbricat `locatie`:
```json
[ { "artist": "Subcarpați", "pret": 150.0, "locuri": 3,
    "locatie": { "oras": "Cluj", "sala": "BT Arena" } }, ... ]
```

**A2 (2p)** Clasa `Concert` (`artist`, `oras`, `pret`, `locuri`) + parser + „Descarcă JSON” → ListView.
- `oras` se ia din obiectul imbricat: `obj.getJSONObject("locatie").getString("oras")`.

**A3 (1p)** `try/catch` în thread + Toast „Descărcate X concerte” / „Eroare de rețea”.

## Bloc B: Room (5p)
**B1 (1p)** `Concert` devine `@Entity(tableName = "concerte")` cu `long id` autoGenerate, plus `ConcertDAO` și `ConcertDB` (singleton).

**B2 (1p) INSERT:**
- „Salvează în DB” → `deleteAll()` + `insertConcerte(listaDescarcata)` → `afiseaza(dao.getConcerte())`;
- „Date de test” → inserezi 2 concerte scrise direct în cod (merge și fără JSON).

**B3 (1p) SELECT:**
- „Din DB” → `SELECT * FROM concerte` (fără parametri);
- „Sub 200 lei” → `SELECT * FROM concerte WHERE pret < :max` (cu parametru).

**B4 (1p) UPDATE cu parametri:** click pe concert = **rezervare**:
- dacă `locuri > 0` → `updateLocuri(c.getId(), c.getLocuri() - 1)` → reîncarci;
- altfel → Toast „Sold out!”.

**B5 (1p) DELETE:** long click → AlertDialog „Ștergi?” → `@Delete` → reîncarci.

---

## Tips
- Click și long click lucrează cu **obiecte din DB** (au id). De aceea, după „Salvează în DB”, lista afișată trebuie să vină **din DB**: `afiseaza(dao.getConcerte())`.
- Cele 3 reflexe: **`try/catch` în thread · `androidx` AlertDialog · nu adaugi manual în listă**.
- Ordinea de lucru, ca să strângi punctele: setup → B1 → „Date de test” (B2) → B3 → B4 → B5 → **abia apoi** A.
  Room e local, deci **nu depinde de internet**. Faci întâi ce e sigur.
- `Ctrl+F9` după B1: dacă trece build-ul, Room e corect configurat.

## Verificare
- [ ] „Date de test” → „Din DB” → apar cele 2 concerte, fără internet.
- [ ] „Descarcă JSON” → 5 concerte, cu orașul corect (din obiectul imbricat).
- [ ] „Salvează în DB” → repornești aplicația → „Din DB” → sunt tot acolo.
- [ ] Click de 3 ori pe un concert cu 3 locuri → a 4-a oară apare „Sold out!”.
- [ ] Mod avion → „Descarcă JSON” → fără crash.
