# Test 2 · Ziua 4: Fișiere txt (Seminarul 11)

## Ideea
Aplicația are un **folder privat** în telefon (`/data/data/<pachetul tău>/files/`). Scrii și citești acolo fișiere text.
- **Fără permisiuni, fără Gradle, fără Manifest.**
- Fișierul **rămâne** după închiderea aplicației (se șterge doar la dezinstalare).
- Doar aplicația ta îl vede (`MODE_PRIVATE`).

## Formatul: un obiect pe linie, câmpurile separate prin virgulă
```
Laptop,3500.0
Telefon,2200.0
```
În clasă pui o metodă care produce linia (profesorul o numește `writeInFile()`):
```java
public String writeInFile() {
    return denumire + "," + pret;
}
```

## SCRIERE: „Out → Out → write”
```java
try (FileOutputStream fos = openFileOutput(NUME_FISIER, Context.MODE_PRIVATE);   // deschide fișierul
     OutputStreamWriter writer = new OutputStreamWriter(fos)) {                  // scrie text
    for (Produs p : produse) {
        writer.write(p.writeInFile() + "\n");                                    // o linie / obiect
    }
    Toast.makeText(this, "Salvat", Toast.LENGTH_SHORT).show();
} catch (IOException e) {
    Toast.makeText(this, "Eroare la scriere", Toast.LENGTH_SHORT).show();
}
```

## CITIRE: „In → In → Buffered → readLine”
```java
List<Produs> produse = new ArrayList<>();
try (FileInputStream fis = openFileInput(NUME_FISIER);                           // deschide fișierul
     BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {   // citește linii
    String linie;
    while ((linie = reader.readLine()) != null) {                                // până la final
        String[] parti = linie.split(",");                                       // "Laptop,3500.0" → ["Laptop", "3500.0"]
        produse.add(new Produs(parti[0], Double.parseDouble(parti[1])));         // text → tipuri
    }
} catch (IOException e) {
    Toast.makeText(this, "Fișierul nu există", Toast.LENGTH_SHORT).show();
}
```
💡 **Bucla de citire e IDENTICĂ cu cea din `HttpsManager`** (`BufferedReader` + `while readLine != null`). Doar sursa diferă: fișier în loc de internet.

## Ce trebuie să știi

| Concept | Explicație |
|---|---|
| `openFileOutput(nume, MODE_PRIVATE)` | creează / **suprascrie** fișierul |
| `openFileOutput(nume, MODE_APPEND)` | **adaugă la final**, fără să șteargă ce era |
| `openFileInput(nume)` | deschide pentru citire; dacă nu există → `FileNotFoundException` (prinsă de `IOException`) |
| `try ( ... ) { }` | **try-with-resources**: închide singur fluxurile la final (nu mai scrii `close()`) |
| `"\n"` | sfârșitul liniei: fără el, totul ajunge pe un singur rând |
| `split(",")` | împarte linia în bucăți: `parti[0]`, `parti[1]`... în **ordinea din `writeInFile()`** |
| `Integer.parseInt` / `Double.parseDouble` / `Boolean.parseBoolean` | bucățile sunt String, deci le convertești |
| `deleteFile(nume)` | șterge fișierul |
| `Context.MODE_PRIVATE` | în activitate poți scrie direct `MODE_PRIVATE` |

## Best practices / capcane
- **Numele fișierului într-o constantă:** `public static final String NUME_FISIER = "produse.txt";`. Așa nu poți greși numele între scriere și citire.
- **Ordinea câmpurilor la scriere = ordinea la citire** (`parti[0]`, `parti[1]`...).
- **Virgula în text strică `split`** („Ion, Popescu” → 3 bucăți). Folosește alt separator (`;`) sau evită virgulele în date.
- `MODE_PRIVATE` **șterge tot ce era**. Dacă vrei să adaugi un singur obiect fără să rescrii lista, folosește `MODE_APPEND`.
- Ca să **vezi fișierul**: *View → Tool Windows → **Device Explorer*** → `data/data/<pachet>/files/produse.txt` → dublu click.
- Importurile le face `Alt+Enter`: `java.io.FileOutputStream`, `OutputStreamWriter`, `FileInputStream`, `InputStreamReader`, `BufferedReader`, `IOException`.

## Mnemotehnic
```
SCRIU:  openFileOutput → OutputStreamWriter → write(obiect.writeInFile() + "\n")
CITESC: openFileInput  → InputStreamReader  → BufferedReader → while readLine → split → new Obiect
```
