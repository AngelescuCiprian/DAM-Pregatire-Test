# Pregătire Test 2 (luni, 14 decembrie)

## Lista profesorului (doar asta intră)
- loguri și toast-uri
- componente vizuale: butoane, TextView, EditText, Spinner, CheckBox (**fără meniuri**)
- preluare date de la tastatură și afișare vizuală
- operații cu liste de obiecte (afișare, populare, sortare, filtrare, adăugare, ștergere, update)
- Logcat și debugger
- intent explicit, `launcher.launch()` vs `startActivity()`
- AlertDialog, click / long click
- ListView (view + click / long click), **adaptor generic**
- crearea unei activități
- **creare (pe jsonkeeper) și parsare JSON**
- **SELECT, UPDATE, DELETE, INSERT (cu / fără parametri) cu Room**
- **scriere și citire în / din fișiere txt**
- **SharedPreferences**

Cerințele de la test sunt **independente**: poți lua punctaj pe JSON chiar dacă nu-ți iese partea de DB, și invers.

## Plan
| Zi | Ce | Status |
|---|---|---|
| Mar 8 | [Încălzire JSON](ziua-01-incalzire-json/), din memorie | ✅ |
| Joi 10 | [Room complet](ziua-02-room-crud/): INSERT / SELECT / UPDATE / DELETE, cu și fără parametri · [**TUTORIAL**](ziua-02-room-crud/TUTORIAL.md) | ✅ |
| Vin 11 | Refacere ProduseDB ✅ · [„Scuturare” JSON + Room](ziua-03-json-room-scuturare/) (cu checklist de setup) | ✅ |
| Vin 11 (seara) | [Test scurt ConcerteApp](ziua-03b-test-scurt-concerte/): JSON + Room, cerințe independente (~8.5/10) | ✅ |
| Sâm 12 | Seminar 11: [fișiere txt](ziua-04-fisiere-txt/) ✅ + [SharedPreferences](ziua-05-sharedpreferences/) ✅ | ✅ |
| Lun 14 (dimineața) | [Subiect fulger CafeneaApp](fulger-cafenea/), 35 min | 🔄 |
| Dum 13 | [Simulare Test 2: FarmacieApp](simulare-test2-farmacie/), 100 min, + corectare (~7/10) | ✅ |

## ⚠️ Cele 3 reflexe pentru luni (greșelile care s-au repetat)
1. **Thread de rețea = `try { ... } catch (Exception e) { runOnUiThread(Toast eroare) }`.** Ai uitat-o de 3 ori.
2. **`AlertDialog` → `androidx.appcompat.app.AlertDialog`**, nu `android.app`. Tot de 3 ori.
3. **DB: nu adaugi manual în listă.** `insert` → `afiseaza(dao.getAll())`. Datele de test nu le inserezi în `onCreate` la fiecare pornire.
