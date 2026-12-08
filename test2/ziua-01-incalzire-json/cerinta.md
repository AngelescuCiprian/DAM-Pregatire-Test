# Test 2 · Ziua 1: Încălzire JSON (FilmeOnline)

**Țintă: 40 de minute. Din memorie:** te uiți la Seminarul 7 doar dacă te blochezi mai mult de 3 minute. `HttpsManager` îl copiezi (îl primești și la test).

## JSON în 5 mișcări (scurtătura de memorat)
```
1. Manifest   → <uses-permission android:name="android.permission.INTERNET" />
2. Thread     → new Thread(() -> { json = new HttpsManager(URL).procesare(); runOnUiThread(() -> {...}); }).start();
3. Array      → JSONArray array = new JSONArray(json);
4. Obiecte    → for i → JSONObject o = array.getJSONObject(i) → o.getString / getInt / getDouble / getBoolean
5. Afișare    → lista.addAll(...) + adapter.notifyDataSetChanged()
```
Obiect în obiect: `o.getJSONObject("regizor").getString("nume")` · Array în obiect: `o.getJSONArray("actori")`

## Cerințe (independente, ca la test)
**A. (1p) JSON pe jsonkeeper:** 5 filme, cu `titlu`, `an` (int), `rating` (double), `netflix` (boolean) și un obiect imbricat `"regizor": { "nume": "...", "tara": "..." }`.

**B. (1p) Clasa `Film`:** `titlu`, `an`, `rating`, `netflix`, `numeRegizor`, cu `toString()`.

**C. (2p) Descărcare + parsare + afișare:** ListView cu adaptor generic, `Log.d` cu JSON-ul brut și Toast „S-au încărcat X filme”. `numeRegizor` se ia din obiectul imbricat.

**D. (1p) Click** → Toast cu regizorul și ratingul.

**E. (1p) Long click** → AlertDialog „Ștergi filmul?” → îl scoate din listă.

**F. (2p) Butoane (fără meniu!):**
- „Top rating”: sortare descrescătoare după rating;
- „Doar Netflix”: filtrare;
- „Toate”: anulează filtrul.

**G. (1p)** Fără internet, aplicația nu crapă: `try/catch` în thread + Toast „Eroare de rețea”.

## Verificare
- [ ] Lista apare cu filmele tale, iar numele regizorului vine din obiectul imbricat.
- [ ] Filtrezi pe Netflix, ștergi un film, apeși „Toate”: filmul șters **nu** reapare (2 liste sincronizate).
- [ ] Mod avion → fără crash.
