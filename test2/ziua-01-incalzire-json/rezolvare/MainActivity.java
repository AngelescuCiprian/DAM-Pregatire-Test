package ro.ase.filmeonline;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;          // FIX: androidx, nu android.app
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Comparator;

public class MainActivity extends AppCompatActivity {

    private static final String URL_FILME = "https://jsonkeeper.com/b/LQ5PD";
    private final ArrayList<Film> listaFilme = new ArrayList<>();   // ce se afișează
    private final ArrayList<Film> clonaFilme = new ArrayList<>();   // sursa completă
    private ArrayAdapter<Film> adapter;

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
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaFilme);
        listView.setAdapter(adapter);

        new Thread(() -> {
            try {                                                       // FIX G: fără internet → fără crash
                String json = new HttpsManager(URL_FILME).procesare();
                Log.d("JSON BRUT", json);
                ArrayList<Film> parsate = FilmeParser.parsareJSON(json); // FIX: parsez O SINGURĂ dată
                runOnUiThread(() -> {
                    listaFilme.addAll(parsate);
                    clonaFilme.addAll(parsate);          // ACELEAȘI obiecte în ambele liste → remove() le găsește
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "S-au încărcat " + listaFilme.size() + " filme", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Eroare de rețea", Toast.LENGTH_SHORT).show());
            }
        }).start();

        listView.setOnItemClickListener((p, v, pos, id) -> {
            Film f = listaFilme.get(pos);
            Toast.makeText(this, getString(R.string.RegizorRating, f.getNumeRegizor(), f.getRating()),
                    Toast.LENGTH_SHORT).show();
        });

        listView.setOnItemLongClickListener((p, v, position, id) -> {
            Film f = listaFilme.get(position);
            new AlertDialog.Builder(this)
                    .setTitle("Ștergere film")
                    .setMessage("Dorești să ștergi filmul " + f.getTitlu() + "?")
                    .setPositiveButton("Da", (dialog, which) -> {
                        Film sters = listaFilme.remove(position);
                        clonaFilme.remove(sters);        // FIX: șterg și din lista completă
                        adapter.notifyDataSetChanged();
                    })
                    .setNegativeButton("Nu", null)
                    .show();
            return true;
        });

        Button btnTopRating = findViewById(R.id.btnSortareDesc);
        Button btnNetflix = findViewById(R.id.btnNetflix);
        Button btnToate = findViewById(R.id.btnToate);

        btnTopRating.setOnClickListener(v -> {
            listaFilme.sort(Comparator.comparingDouble(Film::getRating).reversed());
            adapter.notifyDataSetChanged();
        });

        btnNetflix.setOnClickListener(v -> {
            listaFilme.clear();
            for (Film f : clonaFilme) {                  // varianta cu for: ușor de scris la test
                if (f.isNetflix()) listaFilme.add(f);
            }
            adapter.notifyDataSetChanged();
        });

        btnToate.setOnClickListener(v -> {
            listaFilme.clear();
            listaFilme.addAll(clonaFilme);
            adapter.notifyDataSetChanged();
        });
    }
}
