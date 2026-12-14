# Subiect fulger: CafeneaApp (35 de minute)

**O singură activitate.** Cronometrul are un buget pe fiecare bloc: **dacă îl depășești, treci mai departe.**

**Clasa `Cafea`:** `denumire`, `pret` (double), `marime` (Spinner S / M / L), `cuLapte` (CheckBox).

| ⏱️ | Bloc | Puncte | Ce faci |
|---|---|---|---|
| 0–3 | **Setup** | — | `INTERNET` în Manifest · 2 linii Room în Gradle → Sync · copiezi `HttpsManager` |
| 3–12 | **Room + formular** | 3p | Entity / DAO / DB → `Ctrl+F9`. EditText denumire și preț + Spinner + CheckBox + „Adaugă” → **INSERT** → `afiseaza(dao.getAll())`. La pornire lista vine din DB. |
| 12–18 | **SQL cu parametri** | 2p | **click** → AlertDialog „Scumpești cu 1 leu?” → `UPDATE ... SET pret = :pretNou WHERE id = :id` · **long click** → AlertDialog → `@Delete` · buton „Sub 10 lei” → `SELECT ... WHERE pret < :max` |
| 18–22 | **SharedPreferences** | 1.5p | la „Adaugă” salvezi denumirea în prefs → la pornire `tvUltima`: „Ultima comandă: X” |
| 22–27 | **Fișier txt** | 1.5p | „Export” → scrie toate din DB în `cafele.txt` → îl citești imediat înapoi → Toast „Exportate X linii” |
| 27–35 | **JSON** | 1p | „Import” → jsonkeeper (3 cafele) → parsare → INSERT în DB → `afiseaza` · cu `try/catch`! |
| | Oficiu | 1p | |

## Regulile pentru testul de 1 oră
1. **Mergi pe blocuri și rulezi după fiecare.** O aplicație care pornește și face 4 blocuri bate una completă care nu compilează.
2. **Te-ai blocat peste 3–5 minute? Treci mai departe** și revii la final.
3. **Validările doar minimal** (câmp gol → `return`). Nu pierde timp pe ele.
4. **Șabloanele le scrii fără să gândești:** `afiseaza()`, thread-ul cu `try/catch`, `get → edit → put → apply`, `openFileOutput → write`.
5. **În ultimele 3 minute:** `androidx` AlertDialog? `try/catch` în thread? Nimic adăugat manual în listă?
