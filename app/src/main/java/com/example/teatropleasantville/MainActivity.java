package com.example.teatropleasantville;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ObraAdapter adapter;
    private List<Obra> listaObras;
    private ProgressBar progressBar;
    private RequestQueue requestQueue;

    // Si usas emulador: http://10.0.2.2/teatro-web/api/obras.php
    // Si usas dispositi: http:// 192.168.0.113/teatro-web/api/obras.php
    private static final String URL_OBRAS = "http://10.0.2.2/teatro-web/api/obras.php";
    //Si es por celular en fisico:
    //private static final String URL_OBRAS = "http://192.168.0.113/teatro-web/api/obras.php";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Permitir HTTP para desarrollo
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            try {
                java.lang.reflect.Method method = android.os.StrictMode.class.getMethod("disableDeathOnCleartextTraffic");
                method.invoke(null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        Button btnObras = findViewById(R.id.btn_obras);
        Button btnMiembros = findViewById(R.id.btn_miembros);

        // Configurar RecyclerView (Lazy List)
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        listaObras = new ArrayList<>();
        adapter = new ObraAdapter(listaObras);
        recyclerView.setAdapter(adapter);

        requestQueue = Volley.newRequestQueue(this);

        // Cargar obras al iniciar
        cargarObras();

        // Botones
        btnObras.setOnClickListener(v -> cargarObras());
        btnMiembros.setOnClickListener(v -> {
            Toast.makeText(this, "Módulo de miembros en desarrollo", Toast.LENGTH_SHORT).show();
        });
    }//onCreate

    private void cargarObras() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                URL_OBRAS,
                null,
                response -> {
                    try {
                        if (response.getBoolean("ok")) {
                            JSONArray data = response.getJSONArray("data");
                            listaObras.clear();

                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                Obra obra = new Obra(
                                        obj.getInt("id_obra"),
                                        obj.getString("titulo"),
                                        obj.getString("autor"),
                                        obj.getString("tipo"),
                                        obj.getInt("numero_actos")
                                );
                                listaObras.add(obra);
                            }//for

                            adapter.notifyDataSetChanged();
                            progressBar.setVisibility(View.GONE);
                            recyclerView.setVisibility(View.VISIBLE);
                        }//cargarObras
                    } catch (Exception e) {
                        Toast.makeText(this, "Error al procesar datos", Toast.LENGTH_SHORT).show();
                    }//Catch
                },
                error -> {
                    Toast.makeText(this, "Error de conexión: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    progressBar.setVisibility(View.GONE);
                }//Error
        );

        requestQueue.add(request);
    }//cargarObras
}//MainActivity