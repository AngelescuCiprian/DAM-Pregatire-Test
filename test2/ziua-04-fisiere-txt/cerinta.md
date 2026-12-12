# Exercițiu: CheltuieliApp (fișiere txt)

**Țintă: 40 de minute.** Proiect nou, Empty Views Activity, **fără nimic în Gradle sau Manifest**.

## Pașii

**1. Clasa `Cheltuiala`:**
- `descriere` (String), `suma` (double), `categorie` (String: Mâncare / Transport / Distracție);
- constructor, getteri, `toString()` („Pizza · 45.0 lei · Mâncare”);
- **`writeInFile()`** → `descriere + "," + suma + "," + categorie`.

**2. Layout:**
- `etDescriere`, `etSuma` (`numberDecimal`), `spCategorie`, `btnAdauga`;
- pe un rând: `btnSalveaza` („Salvează în fișier”) și `btnIncarca` („Încarcă din fișier”);
- `lvCheltuieli` (`0dp` + `weight 1`).

**3. MainActivity:**
- constanta `NUME_FISIER = "cheltuieli.txt"`, câmpurile `lista`, `adapter`;
- **„Adaugă”** → validare → `lista.add(...)` + `notify` (doar în memorie, încă);
- **„Salvează în fișier”** → metoda `scrieInFisier()`: **MODE_PRIVATE**, scrie toată lista, apoi Toast „Salvate X cheltuieli”;
- **„Încarcă din fișier”** → metoda `citesteDinFisier()`: citește, `split(",")`, reconstruiește obiectele → `lista.clear()` + `addAll` + `notify`.

**4. Testul de persistență:**
1. Adaugi 3 cheltuieli → „Salvează”.
2. **Închizi complet aplicația și o redeschizi** → lista e goală.
3. „Încarcă” → apar cele 3. ✅
4. Deschizi fișierul în **Device Explorer** și vezi liniile.

## Bonus
5. **Încărcare automată:** în `onCreate` apelezi `citesteDinFisier()`. La prima pornire, fișierul nu există → Toast, fără crash.
6. **Varianta APPEND:** „Adaugă” scrie **imediat** o linie cu `MODE_APPEND`, nu mai e nevoie de „Salvează”.
7. Butonul **„Total”**: citești fișierul și aduni sumele → Toast „Total: X lei”.
8. Butonul **„Șterge fișierul”** → `deleteFile(NUME_FISIER)` + golești lista.
9. **Long click** → AlertDialog → `remove` din listă + `scrieInFisier()`, ca fișierul să reflecte ștergerea.

## Verificare
- [ ] Datele rămân după închiderea aplicației (prin fișier).
- [ ] Ordinea câmpurilor e aceeași la scriere și la citire.
- [ ] „Încarcă” fără fișier → Toast, fără crash.
