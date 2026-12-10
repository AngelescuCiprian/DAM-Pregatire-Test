package ro.ase.produsedb;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private final List<Produs> listaProduse = new ArrayList<>();
    private ArrayAdapter<Produs> adapter;
    private ProdusDAO dao;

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

        // ---------- 1. view-uri ----------
        EditText etDenumire = findViewById(R.id.etDenumire);
        EditText etPret = findViewById(R.id.etPret);
        EditText etStoc = findViewById(R.id.etStoc);
        Spinner spCategorie = findViewById(R.id.spCategorie);
        Button btnAdauga = findViewById(R.id.btnAdauga);
        Button btnFiltreaza = findViewById(R.id.btnFiltreaza);
        Button btnToate = findViewById(R.id.btnToate);
        Button btnReducere = findViewById(R.id.btnReducere);
        Button btnStergeIeftine = findViewById(R.id.btnStergeIeftine);
        ListView lvProduse = findViewById(R.id.lvProduse);

        // ---------- 2. DAO + adaptor ----------
        dao = ProdusDB.getInstance(getApplicationContext()).getProdusDAO();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaProduse);
        lvProduse.setAdapter(adapter);

        // a) SELECT fără parametri — la pornire
        afiseaza(dao.getProduse());

        // b) INSERT
        btnAdauga.setOnClickListener(v -> {
            String denumire = etDenumire.getText().toString().trim();
            String pretStr = etPret.getText().toString().trim();
            String stocStr = etStoc.getText().toString().trim();
            if (denumire.isEmpty() || pretStr.isEmpty() || stocStr.isEmpty()) {
                Toast.makeText(this, "Completează toate câmpurile!", Toast.LENGTH_SHORT).show();
                return;
            }
            double pret = Double.parseDouble(pretStr);
            int stoc = Integer.parseInt(stocStr);
            String categorie = spCategorie.getSelectedItem().toString();

            dao.insertProdus(new Produs(denumire, categorie, pret, stoc));
            afiseaza(dao.getProduse());            // ⚠️ reîncarc DIN DB → produsul vine cu id-ul real

            etDenumire.setText("");
            etPret.setText("");
            etStoc.setText("");
        });

        // c) SELECT cu parametru — categoria din Spinner
        btnFiltreaza.setOnClickListener(v ->
                afiseaza(dao.getByCategorie(spCategorie.getSelectedItem().toString())));

        // d) SELECT fără parametri
        btnToate.setOnClickListener(v -> afiseaza(dao.getProduse()));

        // e) UPDATE fără parametri
        btnReducere.setOnClickListener(v -> {
            dao.reducereToate();
            afiseaza(dao.getProduse());
        });

        // f) UPDATE cu parametri — click: stoc + 1
        lvProduse.setOnItemClickListener((parent, view, position, id) -> {
            Produs p = listaProduse.get(position);
            dao.updateStoc(p.getId(), p.getStoc() + 1);
            afiseaza(dao.getProduse());
        });

        // g) DELETE cu obiect — long click + AlertDialog
        lvProduse.setOnItemLongClickListener((parent, view, position, id) -> {
            Produs p = listaProduse.get(position);
            new AlertDialog.Builder(this)
                    .setTitle("Ștergere")
                    .setMessage("Ștergi " + p.getDenumire() + "?")
                    .setPositiveButton("Da", (dialog, which) -> {
                        dao.deleteProdus(p);
                        afiseaza(dao.getProduse());
                    })
                    .setNegativeButton("Nu", null)
                    .show();
            return true;
        });

        // h) DELETE cu parametru
        btnStergeIeftine.setOnClickListener(v -> {
            dao.deleteSubPret(10);
            afiseaza(dao.getProduse());
        });
    }

    // Helper: orice listă venită din DB → pe ecran + i) Toast cu COUNT(*)
    private void afiseaza(List<Produs> date) {
        listaProduse.clear();
        listaProduse.addAll(date);
        adapter.notifyDataSetChanged();
        Toast.makeText(this, "Produse în DB: " + dao.getNrProduse(), Toast.LENGTH_SHORT).show();
    }
}
