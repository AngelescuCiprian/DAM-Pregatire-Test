package ro.ase.gamestore;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String URL_JOCURI = "https://jsonkeeper.com/b/DARXD";
    private final List<Joc> jocuri = new ArrayList<>();
    private ArrayAdapter<Joc> adapter;
    private JocDAO dao;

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

        dao = JocDB.getInstance(getApplicationContext()).getJocDAO();
        ListView listView = findViewById(R.id.lvJocuri);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, jocuri);
        listView.setAdapter(adapter);
        Button btnSincronizeaza = findViewById(R.id.btnSincronizeaza);
        Button btnStergeTot = findViewById(R.id.btnStergeTot);

        // FIX 1: la pornire afișez ce e DEJA în DB (altfel la a 2-a pornire lista e goală)
        incarcaDinDB();

        // DB goală → abia atunci descarc
        if (dao.getNrJocuri() == 0) {
            descarcaSiSalveaza();
        }

        btnSincronizeaza.setOnClickListener(v -> descarcaSiSalveaza());

        btnStergeTot.setOnClickListener(v -> {
            dao.deleteAll();
            incarcaDinDB();
            Toast.makeText(this, "Baza de date a fost golită", Toast.LENGTH_SHORT).show();
        });
    }

    // Ecranul se încarcă MEREU din DB
    private void incarcaDinDB() {
        jocuri.clear();
        jocuri.addAll(dao.getJocuri());
        adapter.notifyDataSetChanged();
    }

    private void descarcaSiSalveaza() {
        new Thread(() -> {                                              // FIR SECUNDAR
            try {                                                       // FIX 2: fără internet → fără crash
                String json = new HttpsManager(URL_JOCURI).procesare(); // 1. descarc
                List<Joc> descarcate = JocParser.parsareJSON(json);     // 2. parsez
                dao.deleteAll();                                        // 3. golesc DB
                dao.insertJocuri(descarcate);                           // 4. salvez în DB
                double medie = dao.getPretMediu();                      // FIX 3: media DUPĂ salvare
                runOnUiThread(() -> {                                   // FIR PRINCIPAL
                    incarcaDinDB();                                     // 5. afișez din DB
                    Toast.makeText(this, "Sincronizat: " + descarcate.size()
                            + " jocuri, preț mediu " + String.format("%.2f", medie) + " lei",
                            Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Eroare de rețea", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}
