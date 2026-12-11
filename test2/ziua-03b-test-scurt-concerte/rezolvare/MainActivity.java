package ro.ase.concerteapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;                      // FIX: androidx
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String JSON_URL = "https://api.npoint.io/4c83aa8a652a14aa2cba";
    private final List<Concert> listaConcerte = new ArrayList<>();     // ce se afișează
    private final List<Concert> listaDescarcata = new ArrayList<>();   // ultimul JSON descărcat
    private ArrayAdapter<Concert> adapter;
    private ConcertDAO dao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ListView listView = findViewById(R.id.listView);
        Button btnDescarca = findViewById(R.id.btnDescarca);
        Button btnSalveaza = findViewById(R.id.btnSalveaza);
        Button btnDinDB = findViewById(R.id.btnDinDB);
        Button btnIeftine = findViewById(R.id.btnIeftine);
        Button btnTest = findViewById(R.id.btnTest);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaConcerte);
        listView.setAdapter(adapter);
        dao = ConcertDB.getInstance(getApplicationContext()).getConcerteDAO();

        // FIX: la pornire DOAR citim din DB — fără insert-uri, fără adăugări manuale în listă
        afiseaza(dao.getConcerte());

        // ===== BLOC A: JSON =====
        btnDescarca.setOnClickListener(v -> new Thread(() -> {
            try {
                String json = new HttpsManager(JSON_URL).procesare();
                List<Concert> parsate = ConcertParser.parsareJSON(json);
                runOnUiThread(() -> {
                    listaDescarcata.clear();
                    listaDescarcata.addAll(parsate);
                    afiseaza(parsate);
                    Toast.makeText(this, "Descărcate " + parsate.size() + " concerte", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Eroare de rețea", Toast.LENGTH_SHORT).show());
            }
        }).start());

        // ===== BLOC B: Room =====
        // B2 INSERT: lista DESCĂRCATĂ → DB
        btnSalveaza.setOnClickListener(v -> {
            if (listaDescarcata.isEmpty()) {
                Toast.makeText(this, "Descarcă întâi JSON-ul", Toast.LENGTH_SHORT).show();
                return;
            }
            dao.deleteAll();
            dao.adaugaConcert(listaDescarcata);
            afiseaza(dao.getConcerte());                     // din DB → obiecte cu id
        });

        // B2 INSERT: date de test (merge și fără internet)
        btnTest.setOnClickListener(v -> {
            List<Concert> test = new ArrayList<>();
            test.add(new Concert("Phoenix", "Sibiu", 135.0, 4));
            test.add(new Concert("Byron", "Cluj", 90.0, 2));
            dao.adaugaConcert(test);
            afiseaza(dao.getConcerte());
        });

        // B3 SELECT fără / cu parametru
        btnDinDB.setOnClickListener(v -> afiseaza(dao.getConcerte()));
        btnIeftine.setOnClickListener(v -> afiseaza(dao.getConcerteIeftine(200)));

        // B4 UPDATE cu parametri — rezervare
        listView.setOnItemClickListener((p, v, pos, id) -> {
            Concert c = listaConcerte.get(pos);
            if (c.getLocuri() > 0) {
                dao.rezervaLoc(c.getId(), c.getLocuri() - 1);
                afiseaza(dao.getConcerte());
            } else {
                Toast.makeText(this, "Sold out!", Toast.LENGTH_SHORT).show();
            }
        });

        // B5 DELETE cu obiect
        listView.setOnItemLongClickListener((p, v, pos, id) -> {
            Concert c = listaConcerte.get(pos);
            new AlertDialog.Builder(this)
                    .setTitle("Ștergere")
                    .setMessage("Ștergi " + c.getArtist() + "?")
                    .setPositiveButton("Da", (d, w) -> {
                        dao.deleteConcert(c);
                        afiseaza(dao.getConcerte());
                    })
                    .setNegativeButton("Nu", null)
                    .show();
            return true;
        });
    }

    private void afiseaza(List<Concert> date) {
        listaConcerte.clear();
        listaConcerte.addAll(date);
        adapter.notifyDataSetChanged();
    }
}
