# Test 2 · Ziua 5: SharedPreferences (Seminarul 11)

## Ideea
Un **dicționar cheie → valoare**, salvat permanent în telefon. E făcut pentru **valori mici, simple**: numele utilizatorului, o setare, un CheckBox bifat, un contor.
- **Nu** e pentru liste de obiecte: pentru alea ai Room sau fișiere.
- Fără Gradle, fără Manifest. Se salvează într-un XML: `data/data/<pachet>/shared_prefs/setari.xml`.

## SCRIERE: „get → edit → put → apply”
```java
SharedPreferences prefs = getSharedPreferences(NUME_PREFS, MODE_PRIVATE);  // deschid „dicționarul”
SharedPreferences.Editor editor = prefs.edit();                           // intru în modul de editare
editor.putString(CHEIE_NUME, "Ciprian");                                  // pun valori
editor.putInt(CHEIE_BUGET, 2000);
editor.putBoolean(CHEIE_NOTIFICARI, true);
editor.apply();                                                           // SALVEZ (fără asta nu se salvează nimic!)
```
Varianta scurtă, înlănțuită:
```java
getSharedPreferences(NUME_PREFS, MODE_PRIVATE).edit()
        .putString(CHEIE_NUME, "Ciprian")
        .putInt(CHEIE_BUGET, 2000)
        .apply();
```

## CITIRE: „get → getX(cheie, valoare implicită)”
```java
SharedPreferences prefs = getSharedPreferences(NUME_PREFS, MODE_PRIVATE);
String nume = prefs.getString(CHEIE_NUME, "necunoscut");    // a doua valoare = ce primești dacă cheia NU există
int buget = prefs.getInt(CHEIE_BUGET, 0);
boolean notif = prefs.getBoolean(CHEIE_NOTIFICARI, false);
```

## Constantele (stilul profesorului)
```java
public static final String NUME_PREFS = "setari";
public static final String CHEIE_NUME = "nume";
public static final String CHEIE_BUGET = "buget";
```
Le declari `public static` în `MainActivity`, iar din **altă activitate** le folosești ca `MainActivity.NUME_PREFS`. Același nume de „dicționar” înseamnă **aceleași date în orice activitate**.

## Ce trebuie să știi

| | |
|---|---|
| tipuri | `putString` / `putInt` / `putBoolean` / `putFloat` / `putLong` (**nu există `putDouble`** → `putFloat` sau String) |
| `apply()` vs `commit()` | `apply()` salvează în fundal (folosește-l pe ăsta); `commit()` e sincron și întoarce `boolean` |
| ștergere | `prefs.edit().remove(CHEIE).apply()` pentru o cheie · `prefs.edit().clear().apply()` pentru tot |
| verificare | `prefs.contains(CHEIE)` |

## Capcane
- **Ai uitat `apply()`** → nu se salvează nimic.
- **Ai salvat cu `putInt` și citești cu `getString`** → `ClassCastException`.
- **Ai scris cheia diferit** („Nume” vs „nume”) → primești valoarea implicită. De aceea folosești constante.
- **Nume diferit la `getSharedPreferences`** în cele două activități → „dicționare” diferite.

## Când folosești ce (întrebare de test)

| | SharedPreferences | Fișier txt | Room |
|---|---|---|---|
| Ce salvezi | valori simple, setări | text / liste simple | liste de obiecte, cu interogări |
| Format | cheie → valoare | linii `a,b,c` | tabele SQL |
| Exemplu | numele user-ului, tema, buget | jurnal, export | produse, studenți |
