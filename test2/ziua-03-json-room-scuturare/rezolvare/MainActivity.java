package ro.ase.fotbaldb;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;                // FIX: androidx
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String URL_JSON = "https://jsonkeeper.com/b/ZN4XZ";
    private final List<Jucator> listaJucatori = new ArrayList<>();
    private ArrayAdapter<Jucator> adapter;
    private JucatoriDAO dao;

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
        Button btnImportaJSON = findViewById(R.id.btnImportaJSON);
        Button btnGoluri = findViewById(R.id.btnGoluri);
        Button btnToate = findViewById(R.id.btnToate);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaJucatori);
        listView.setAdapter(adapter);
        dao = JucatorDB.getInstance(getApplicationContext()).getJucatorDAO();

        // la pornire: ce e deja în DB
        afiseaza(dao.getJucatori());

        btnImportaJSON.setOnClickListener(v -> new Thread(() -> {
            try {                                                        // FIX: fără internet → fără crash
                String json = new HttpsManager(URL_JSON).procesare();
                List<Jucator> parsati = JucatorParser.parsareJson(json);
                dao.deleteAll();
                dao.insertJucatori(parsati);
                runOnUiThread(() -> {
                    afiseaza(dao.getJucatori());
                    Toast.makeText(this, "Importați " + parsati.size() + " jucători",
                            Toast.LENGTH_SHORT).show();                  // FIX: Toast cerut
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Eroare de rețea", Toast.LENGTH_SHORT).show());
            }
        }).start());

        btnGoluri.setOnClickListener(v -> afiseaza(dao.getGolgheteri(5)));   // SELECT cu parametru
        btnToate.setOnClickListener(v -> afiseaza(dao.getJucatori()));        // SELECT fără parametri

        listView.setOnItemClickListener((p, v, pos, id) -> {                  // UPDATE cu parametri
            Jucator j = listaJucatori.get(pos);
            dao.updateGoluri(j.getId(), j.getGoluri() + 1);
            afiseaza(dao.getJucatori());
        });

        listView.setOnItemLongClickListener((p, v, pos, id) -> {              // DELETE cu obiect
            Jucator j = listaJucatori.get(pos);
            new AlertDialog.Builder(this)
                    .setTitle("Ștergere")
                    .setMessage("Ștergi " + j.getNume() + "?")                // FIX: setMessage, nu a doua oară setTitle
                    .setPositiveButton("Da", (d, w) -> {
                        dao.deleteJucator(j);
                        afiseaza(dao.getJucatori());
                    })
                    .setNegativeButton("Nu", null)
                    .show();
            return true;
        });

        // FIX: scos blocul de test „Kante” — se insera la FIECARE pornire (dubluri)
    }

    private void afiseaza(List<Jucator> date) {
        listaJucatori.clear();
        listaJucatori.addAll(date);
        adapter.notifyDataSetChanged();
        Toast.makeText(this, "Total goluri: " + dao.getTotalGoluri(), Toast.LENGTH_SHORT).show();   // FIX: SUM folosit
    }
}
