# Exercițiu: SharedPreferences în CheltuieliApp (~25 min)

Continui în **CheltuieliApp** (lângă fișiere): ai așa și combinația „fișier + prefs”.

**1. Constante în `MainActivity`:**
```java
public static final String NUME_PREFS = "setari";
public static final String CHEIE_NUME = "nume";
public static final String CHEIE_BUGET = "buget";
public static final String CHEIE_LEI = "afisareLei";
```

**2. Layout (sus):** `etNume`, `etBuget` (`number`), CheckBox `cbLei` („Afișează în lei”), `btnSalveazaSetari`, `btnProfil`, `tvSalut`.

**3. Salvare:** „Salvează setări” → validare → `putString` (nume) + `putInt` (buget) + `putBoolean` (`cbLei.isChecked()`) → **`apply()`** → Toast.

**4. Citire la pornire (`onCreate`):**
- precompletezi `etNume`, `etBuget`, `cbLei` din prefs;
- `tvSalut`: „Bun venit, Ciprian! Buget: 2000 lei”. Dacă nu există nume salvat → „Bun venit! Setează-ți numele.”

**5. A doua activitate, `ProfilActivity`** (Empty Views Activity), deschisă cu **`startActivity`**: citește **aceleași** prefs (`MainActivity.NUME_PREFS`) și afișează într-un TextView numele, bugetul și setarea de afișare. Exact ca în seminar.

**6. Legătura cu fișierul:** butonul „Verifică bugetul” → suma cheltuielilor din listă vs bugetul din prefs → Toast „Mai ai X lei” / „Ai depășit bugetul cu X lei!”.

## Bonus
7. **Contor de deschideri:** în `onCreate` citești `deschideri` (int, implicit 0), îl crești cu 1, îl salvezi și îl afișezi în `tvSalut`.
8. Butonul **„Resetează setările”** → `edit().clear().apply()` + golești câmpurile.

## Verificare
- [ ] Salvezi setările → închizi complet aplicația → la redeschidere câmpurile sunt completate și salutul e corect.
- [ ] `ProfilActivity` arată aceleași valori.
- [ ] Contorul crește la fiecare deschidere.
- [ ] *(Device Explorer)* `shared_prefs/setari.xml` conține valorile tale.
