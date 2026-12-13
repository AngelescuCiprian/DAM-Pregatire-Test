package ro.ase.farmacieapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;                    // FIX reflex 2: androidx
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    public static final String NUME_PREFS = "farmacie";              // constante comune (folosite și în RaportActivity)
    public static final String CHEIE_FARMACIST = "farmacist";
    public static final String NUME_FISIER = "raport.txt";
    private static final String URL_JSON = "https://jsonkeeper.com/b/TDXWW";

    private final List<Medicament> listaMedicamente = new ArrayList<>();
    private ArrayAdapter<Medicament> adapter;
    private ActivityResultLauncher<Intent> launcher;
    private MedicamentDAO dao;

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

        // ---------- view-uri (în layout: adaugă spFiltru, tvSalut, btnSorteaza, btnValoare) ----------
        ListView listView = findViewById(R.id.listView);
        Spinner spFiltru = findViewById(R.id.spFiltru);                   // FIX 3b: Spinner pe ecranul principal
        TextView tvSalut = findViewById(R.id.tvSalut);                    // FIX 5: TextView separat
        EditText etFarmacist = findViewById(R.id.etFarmacist);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaMedicamente);
        listView.setAdapter(adapter);
        dao = MedicamentDB.getInstance(getApplicationContext()).getMedicamenteDAO();   // DAO ÎNAINTE de orice folosire
        afiseaza(dao.getMedicamente());                                   // onCreate doar CITEȘTE din DB

        // ---------- 1. launcher ----------
        launcher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                Medicament m = (Medicament) result.getData().getSerializableExtra("medicament");
                if (m != null) {
                    Log.d("MainActivity", "Medicament primit: " + m);    // FIX 1: Log.d cerut
                    dao.adaugaMedicament(m);
                    afiseaza(dao.getMedicamente());                       // FIX reflex 3: din DB, nu add manual
                }
            }
        });
        findViewById(R.id.btnAdaugaMedicament).setOnClickListener(v ->
                launcher.launch(new Intent(this, AddMedicamentActivity.class)));

        // ---------- 2. JSON ----------
        findViewById(R.id.btnParsareJSON).setOnClickListener(v -> new Thread(() -> {
            try {                                                          // FIX reflex 1: try/catch
                String json = new HttpsManager(URL_JSON).procesare();
                List<Medicament> parsate = MedicamentParser.parsareJSON(json);
                dao.adaugaMedicamente(parsate);
                runOnUiThread(() -> {
                    afiseaza(dao.getMedicamente());
                    Toast.makeText(this, "Importate " + parsate.size() + " medicamente", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Eroare de rețea", Toast.LENGTH_SHORT).show());
            }
        }).start());

        // ---------- 3. Room ----------
        findViewById(R.id.btnFiltreaza).setOnClickListener(v ->
                afiseaza(dao.filtreazaCategorie(spFiltru.getSelectedItem().toString())));   // FIX 3b
        findViewById(R.id.btnToate).setOnClickListener(v -> afiseaza(dao.getMedicamente()));

        listView.setOnItemClickListener((p, v, pos, id) -> {
            Medicament m = listaMedicamente.get(pos);
            if (m.getStoc() <= 0) {                                        // FIX 3c: verificare stoc
                Toast.makeText(this, "Stoc epuizat!", Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle("Vânzare")
                    .setMessage("Vinzi o bucată de " + m.getDenumire() + "?")
                    .setPositiveButton("Da", (d, w) -> {
                        dao.updateStoc(m.getId(), m.getStoc() - 1);
                        afiseaza(dao.getMedicamente());
                    })
                    .setNegativeButton("Nu", null)
                    .show();
        });

        findViewById(R.id.btnScumpire).setOnClickListener(v -> {
            dao.scumpire();
            afiseaza(dao.getMedicamente());
        });

        listView.setOnItemLongClickListener((p, v, pos, id) -> {
            Medicament m = listaMedicamente.get(pos);
            new AlertDialog.Builder(this)
                    .setTitle("Ștergere")
                    .setMessage("Ștergi " + m.getDenumire() + "?")
                    .setPositiveButton("Da", (d, w) -> {
                        dao.delete(m);
                        afiseaza(dao.getMedicamente());
                    })
                    .setNegativeButton("Nu", null)
                    .show();
            return true;
        });

        findViewById(R.id.btnEpuizate).setOnClickListener(v -> {
            dao.deleteEpuizate();
            afiseaza(dao.getMedicamente());
        });

        // ---------- 4. Fișier + startActivity ----------
        findViewById(R.id.btnScrieRaport).setOnClickListener(v -> {
            try (FileOutputStream fos = openFileOutput(NUME_FISIER, MODE_PRIVATE);
                 OutputStreamWriter writer = new OutputStreamWriter(fos)) {
                for (Medicament m : dao.getMedicamente()) {                // FIX 4: toate din DB, nu lista filtrată
                    writer.write(m.scriereFisier() + "\n");
                }
            } catch (IOException e) {
                Toast.makeText(this, "Eroare la scriere", Toast.LENGTH_SHORT).show();
                return;
            }
            startActivity(new Intent(this, RaportActivity.class));
        });

        // ---------- 5. SharedPreferences ----------
        SharedPreferences prefs = getSharedPreferences(NUME_PREFS, MODE_PRIVATE);
        String farmacist = prefs.getString(CHEIE_FARMACIST, "");
        etFarmacist.setText(farmacist);                                    // FIX 5: în EditText DOAR numele
        tvSalut.setText("Farmacist de serviciu: " + (farmacist.isEmpty() ? "-" : farmacist));

        findViewById(R.id.btnSalveazaFarmacitst).setOnClickListener(v -> {
            String nume = etFarmacist.getText().toString().trim();
            prefs.edit().putString(CHEIE_FARMACIST, nume).apply();
            tvSalut.setText("Farmacist de serviciu: " + nume);
            Toast.makeText(this, "Salvat", Toast.LENGTH_SHORT).show();
        });

        // ---------- 6. Sortare + SUM ----------
        findViewById(R.id.btnSorteaza).setOnClickListener(v -> afiseaza(dao.getSortateDupaPret()));
        findViewById(R.id.btnValoare).setOnClickListener(v ->
                Toast.makeText(this, "Valoare stoc: " + String.format("%.2f", dao.getValoareStoc()) + " lei",
                        Toast.LENGTH_SHORT).show());
    }

    private void afiseaza(List<Medicament> date) {
        listaMedicamente.clear();
        listaMedicamente.addAll(date);
        adapter.notifyDataSetChanged();
    }
}
