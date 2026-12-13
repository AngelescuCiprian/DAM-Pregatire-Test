package ro.ase.farmacieapp;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

public class RaportActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_raport);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 5. aceleași prefs ca în MainActivity
        String nume = getSharedPreferences(MainActivity.NUME_PREFS, MODE_PRIVATE)
                .getString(MainActivity.CHEIE_FARMACIST, "necunoscut");
        ((TextView) findViewById(R.id.tvRaportIntocmitDe)).setText("Raport întocmit de: " + nume);

        // 4. citire fișier — doar afișăm liniile, nu e nevoie să reconstruim obiectele
        StringBuilder sb = new StringBuilder();
        try (FileInputStream fis = openFileInput(MainActivity.NUME_FISIER);
             BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {
            String linie;
            while ((linie = reader.readLine()) != null) {
                sb.append(linie).append("\n");                 // FIX: "\n" → o linie per medicament
            }
        } catch (IOException e) {
            sb.append("Raportul nu există.");
        }
        ((TextView) findViewById(R.id.tvRaport)).setText(sb.toString());
        // NOTĂ: dacă reconstruiești obiecte, boolean-ul se citește cu Boolean.parseBoolean(parti[5]),
        // NU cu Boolean.getBoolean(...) (aia citește o proprietate de sistem și dă mereu false!)
    }
}
