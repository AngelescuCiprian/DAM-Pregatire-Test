package ro.ase.cartidb;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class MainActivity extends AppCompatActivity {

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

        EditText etAutor=findViewById(R.id.etAutor);
        EditText etTitlu=findViewById(R.id.etTitlu);
        EditText etPret=findViewById(R.id.etPret);
        Button btnSalveaza=findViewById(R.id.btnSalveaza);

        CarteDB dbInstance=CarteDB.getInstance(getApplicationContext());

        // lista se incarca din DB la pornire, ca sa ramana cartile si dupa redeschiderea aplicatiei
        ListView listView=findViewById(R.id.listView);
        List<Carte> listaCarti=dbInstance.getCarteDAO().getCarti();
        ArrayAdapter<Carte> adapter=new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,listaCarti);
        listView.setAdapter(adapter);


        EditText etNrPagini=findViewById(R.id.etNrPagini);
        btnSalveaza.setOnClickListener((v)->
        {
            String titlu=etTitlu.getText().toString().trim();
            String autor=etAutor.getText().toString().trim();
            String pretText=etPret.getText().toString().trim();
            String nrPaginiText=etNrPagini.getText().toString().trim();
            if(titlu.isEmpty() || autor.isEmpty() || pretText.isEmpty() || nrPaginiText.isEmpty())
            {
                Toast.makeText(this, "Completeaza toate campurile", Toast.LENGTH_SHORT).show();
                return;
            }
            double pret;
            try
            {
                pret=Double.parseDouble(pretText);
            }
            catch (NumberFormatException e)
            {
                Toast.makeText(this, "Pret invalid", Toast.LENGTH_SHORT).show();
                return;
            }
            if(pret<=0)
            {
                Toast.makeText(this, "Pretul trebuie sa fie pozitiv", Toast.LENGTH_SHORT).show();
                return;
            }

            int nrPagini;
            try
            {
                nrPagini=Integer.parseInt(nrPaginiText);
            }
            catch (NumberFormatException e)
            {
                Toast.makeText(this, "Nr. pagini invalid", Toast.LENGTH_SHORT).show();
                return;
            }
            if(nrPagini<=0)
            {
                Toast.makeText(this, "Nr. pagini trebuie sa fie pozitiv", Toast.LENGTH_SHORT).show();
                return;
            }

            Carte c=new Carte(titlu,autor,pret,nrPagini);
            dbInstance.getCarteDAO().insertCarte(c);
            listaCarti.clear();
            listaCarti.addAll(dbInstance.getCarteDAO().getCarti());
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "S-a adaugat cartea " +c.getTitlu(), Toast.LENGTH_SHORT).show();
        });

        Button btnTotalPagini=findViewById(R.id.btnTotalPagini);
        Button btnMediePret=findViewById(R.id.btnMediePret);
        btnTotalPagini.setOnClickListener((v)->
        {
            String totalNrPagini="Total pagini "+ String.valueOf(dbInstance.getCarteDAO().getTotalPagini());
            Toast.makeText(this, totalNrPagini, Toast.LENGTH_SHORT).show();
        });

        btnMediePret.setOnClickListener((v)->
        {
            // FIX: 2 zecimale
            String mediePret="Medie pret "+ String.format("%.2f", dbInstance.getCarteDAO().getMediePret());
            Toast.makeText(this, mediePret, Toast.LENGTH_SHORT).show();
        });




    }
}