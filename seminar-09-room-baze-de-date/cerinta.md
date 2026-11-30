# Seminar 9: Exercițiu: CartiDB

**Țintă: 60 de minute.** Proiect nou, Empty Views Activity, `findViewById`, layout în **XML** (cum știi).

## Partea 1: reproduci seminarul (20 min)
1. **Gradle:** `room-runtime` + `annotationProcessor(room-compiler)`, versiunea 2.8.5 → **Sync**.
2. **`Carte`** (`@Entity`): `id` (`Long`, autoGenerate), `titlu`, `autor`, `pret` (double). Constructor **fără id** + getteri și setteri pentru toate câmpurile.
3. **`CarteDAO`** (`@Dao`): `@Insert insertCarte`, `@Query("SELECT * FROM carti") getCarti()`.
4. **`CarteDB`** (`@Database`, version 1): singleton cu `allowMainThreadQueries()` + `fallbackToDestructiveMigration(true)`.
5. **MainActivity:** inserezi 2 cărți fixe în cod → le citești cu `getCarti()` → ListView cu adaptor generic.
6. **Rulezi de 2 ori.** A doua oară vezi **4 cărți**, cu id 1–4, pentru că datele au rămas salvate.

## Partea 2: formular (15 min)
7. Deasupra listei: EditText pentru titlu, autor, preț + butonul „Salvează”. Scoate insert-urile fixe.
8. Salvează → validare → `insertCarte` → **reîncarci lista din DB** (`clear` + `addAll(getCarti())` + `notify`).
9. Închizi aplicația complet, o redeschizi → cărțile sunt tot acolo.

## Partea 3: taskul de la seminar (15 min)
10. Adaugi un atribut numeric nou în `Carte`: `nrPagini` (int), plus constructor, getter și setter actualizate, și un EditText în formular.
11. **Rulează fără să schimbi `version`** → citește eroarea. Apoi `version = 2` → rulează (datele vechi se șterg, din cauza `fallbackToDestructiveMigration`).
12. În DAO:
    ```java
    @Query("SELECT SUM(nrPagini) FROM carti")  int getTotalPagini();
    @Query("SELECT AVG(pret) FROM carti")      double getMediePret();
    ```
13. Butoanele „Total pagini” și „Preț mediu” → Toast cu rezultatul.

## Bonus (10 min)
14. Long click pe o carte → AlertDialog „Ștergi?” → `@Delete deleteCarte(carte)` → reîncarci lista.
15. `@Query("SELECT * FROM carti WHERE pret > :pretMinim")` + buton „Peste 50 lei” care afișează doar acele cărți.
16. `@Query("SELECT * FROM carti ORDER BY titlu")` pentru sortare.

## Verificare
- [ ] Datele rămân după ce închizi și redeschizi aplicația.
- [ ] Ai văzut eroarea de schemă și ai rezolvat-o crescând `version`.
- [ ] Totalul și media sunt corecte (verifică de mână).
