package com.example.teatropleasantville;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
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
    private TextView txtContador;
    private RequestQueue requestQueue;
    private Button fabAgregar;

    // la misma que la web
    private static final String URL_BASE = "http://teatro-pleasantville.atwebpages.com/api/obras.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // verificacion de sesión: si no hay token, regresa al login
        SharedPreferences sp = getSharedPreferences("teatro", MODE_PRIVATE);
        String token = sp.getString("token", null);
        if (token == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }//If

        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        txtContador = findViewById(R.id.txtContador);
        fabAgregar = findViewById(R.id.fabAgregar);
        Button btnObras = findViewById(R.id.btn_obras);

        // saludo con el nombre de usuario que se logeo
        TextView txtSaludo = findViewById(R.id.txtSaludo);
        String nombreUsuario = sp.getString("nombre", "Usuario");
        txtSaludo.setText("Hola, " + nombreUsuario + " 👋");

        // cerrar sesión
        Button btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnCerrarSesion.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Cerrar sesión")
                    .setMessage("¿Seguro que quieres cerrar sesión?")
                    .setPositiveButton("Sí", (dialog, which) -> {
                        sp.edit().clear().apply();
                        startActivity(new Intent(this, LoginActivity.class));
                        finish();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        // Configurar lazy list
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        listaObras = new ArrayList<>();
        adapter = new ObraAdapter(listaObras);
        recyclerView.setAdapter(adapter);

        requestQueue = Volley.newRequestQueue(this);

        // CONSULTA (Read) - al iniciar
        cargarObras();
        btnObras.setOnClickListener(v -> cargarObras());

        // ALTA (Create) - botón flotante
        fabAgregar.setOnClickListener(v -> mostrarDialogoAlta());

        // CAMBIO y BAJA - clic largo en item
        adapter.setOnItemLongClickListener((obra, position) -> {
            mostrarMenuOpciones(obra, position);
            return true;
        });
    }//onCreate

    // ============================================
    // CONSULTA (Read) - GET
    // ============================================
    private void cargarObras() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, URL_BASE, null,
                response -> {
                    try {
                        if (response.getBoolean("ok")) {
                            JSONArray data = response.getJSONArray("data");
                            listaObras.clear();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                listaObras.add(new Obra(
                                        obj.getInt("id_obra"),
                                        obj.getString("titulo"),
                                        obj.getString("autor"),
                                        obj.getString("tipo"),
                                        obj.getInt("numero_actos")
                                ));
                            }//ifr
                            adapter.notifyDataSetChanged();
                            txtContador.setText(listaObras.size() + " obras");
                            progressBar.setVisibility(View.GONE);
                            recyclerView.setVisibility(View.VISIBLE);
                        }//if
                    } catch (Exception e) {
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        progressBar.setVisibility(View.GONE);
                    }//Catch
                },
                error -> {
                    Toast.makeText(this, "❌ Error de conexión", Toast.LENGTH_LONG).show();
                    progressBar.setVisibility(View.GONE);
                }//Erro
        );
        requestQueue.add(request);
    }//cargarObras

    // ============================================
    // ALTA (Create) - POST
    // ============================================
    private void mostrarDialogoAlta() {
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.dialog_obra_form, null);

        EditText edtTitulo = dialogView.findViewById(R.id.edtTitulo);
        EditText edtAutor = dialogView.findViewById(R.id.edtAutor);
        EditText edtTipo = dialogView.findViewById(R.id.edtTipo);
        EditText edtActos = dialogView.findViewById(R.id.edtActos);

        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("💾 Guardar", (dialog, which) -> {
                    String titulo = edtTitulo.getText().toString().trim();
                    String autor = edtAutor.getText().toString().trim();
                    String tipo = edtTipo.getText().toString().trim();
                    String actos = edtActos.getText().toString().trim();

                    if (titulo.isEmpty() || autor.isEmpty() || tipo.isEmpty() || actos.isEmpty()) {
                        Toast.makeText(this, "⚠️ Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
                        return;
                    }//if

                    enviarAlta(titulo, autor, tipo, Integer.parseInt(actos));
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }//mostrarDialogoalta

    private void enviarAlta(String titulo, String autor, String tipo, int actos) {
        try {
            JSONObject body = new JSONObject();
            body.put("titulo", titulo);
            body.put("autor", autor);
            body.put("tipo", tipo);
            body.put("numero_actos", actos);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, URL_BASE, body,
                    response -> {
                        try {
                            if (response.getBoolean("ok")) {
                                Toast.makeText(this, "✅ Obra creada exitosamente", Toast.LENGTH_SHORT).show();
                                cargarObras();
                            } else {
                                Toast.makeText(this, "❌ " + response.getString("msg"), Toast.LENGTH_LONG).show();
                                cargarObras();
                            }//Else
                        } catch (Exception e) {
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            cargarObras();
                        }//Catch
                    },
                    error -> {
                        Toast.makeText(this, "❌ Error al guardar: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        cargarObras();
                    }//Error
            ) {
                @Override
                public String getBodyContentType() {
                    return "application/json; charset=utf-8";
                }//bodyconten
            };
            requestQueue.add(request);
        } catch (Exception e) {
            Toast.makeText(this, "Error JSON: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }//Catch
    }//EnviarALta

    // ============================================
    // OPCIONES (Cambio / Baja)
    // ============================================
    private void mostrarMenuOpciones(Obra obra, int position) {
        String[] opciones = {"✏️ Editar obra", "🗑️ Eliminar obra"};

        new AlertDialog.Builder(this)
                .setTitle("Opciones: " + obra.getTitulo())
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) {
                        mostrarDialogoEdicion(obra);
                    } else {
                        confirmarBaja(obra);
                    }//Else
                })
                .show();
    }//menuOpciones

    // ============================================
    // CAMBIO (Update) - PUT
    // ============================================
    private void mostrarDialogoEdicion(Obra obra) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.dialog_obra_form, null);

        TextView txtTituloDialog = dialogView.findViewById(R.id.txtTituloDialog);
        EditText edtTitulo = dialogView.findViewById(R.id.edtTitulo);
        EditText edtAutor = dialogView.findViewById(R.id.edtAutor);
        EditText edtTipo = dialogView.findViewById(R.id.edtTipo);
        EditText edtActos = dialogView.findViewById(R.id.edtActos);

        txtTituloDialog.setText("✏️ Editar: " + obra.getTitulo());
        edtTitulo.setText(obra.getTitulo());
        edtAutor.setText(obra.getAutor());
        edtTipo.setText(obra.getTipo());
        edtActos.setText(String.valueOf(obra.getNumero_actos()));

        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("💾 Actualizar", (dialog, which) -> {
                    String titulo = edtTitulo.getText().toString().trim();
                    String autor = edtAutor.getText().toString().trim();
                    String tipo = edtTipo.getText().toString().trim();
                    String actos = edtActos.getText().toString().trim();

                    if (titulo.isEmpty() || autor.isEmpty() || tipo.isEmpty() || actos.isEmpty()) {
                        Toast.makeText(this, "⚠️ Campos vacíos", Toast.LENGTH_SHORT).show();
                        return;
                    }//if

                    enviarEdicion(obra.getId_obra(), titulo, autor, tipo, Integer.parseInt(actos));
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }//dialogo edicion

    private void enviarEdicion(int id, String titulo, String autor, String tipo, int actos) {
        android.util.Log.d("TEATRO_EDIT", "Enviando edición: id=" + id + ", titulo=" + titulo);

        try {
            JSONObject body = new JSONObject();
            body.put("action", "put");
            body.put("id_obra", id);
            body.put("titulo", titulo);
            body.put("autor", autor);
            body.put("tipo", tipo);
            body.put("numero_actos", actos);

            android.util.Log.d("TEATRO_EDIT", "Body JSON: " + body.toString());

            StringRequest stringRequest = new StringRequest(
                    Request.Method.POST,
                    URL_BASE,
                    response -> {
                        android.util.Log.d("TEATRO_EDIT", "Respuesta raw: " + response);
                        try {
                            JSONObject json = new JSONObject(response);
                            if (json.getBoolean("ok")) {
                                Toast.makeText(this, "✅ Obra actualizada", Toast.LENGTH_SHORT).show();
                                cargarObras();
                            } else {
                                String msg = json.optString("msg", "Error desconocido");
                                Toast.makeText(this, "❌ " + msg, Toast.LENGTH_LONG).show();
                                cargarObras();
                            }//Ekse
                        } catch (Exception e) {
                            android.util.Log.e("TEATRO_EDIT", "Error parseando: " + e.getMessage());
                            Toast.makeText(this, "❌ Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            cargarObras();
                        }//Catch
                    },
                    error -> {
                        String msg = "Error";
                        if (error.networkResponse != null) {
                            msg = "HTTP " + error.networkResponse.statusCode;
                            if (error.networkResponse.data != null) {
                                try {
                                    msg += " | " + new String(error.networkResponse.data, "UTF-8");
                                } catch (Exception ex) {}
                            }//if
                        } else if (error.getMessage() != null) {
                            msg += ": " + error.getMessage();
                        }//else if
                        android.util.Log.e("TEATRO_EDIT", "Error: " + msg);
                        Toast.makeText(this, "❌ " + msg, Toast.LENGTH_LONG).show();
                        cargarObras();
                    }//Error
            ) {
                @Override
                public String getBodyContentType() {
                    return "application/json; charset=utf-8";
                }//getBofy

                @Override
                public byte[] getBody() {
                    return body.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
                }//getBody
            };

            requestQueue.add(stringRequest);
        } catch (Exception e) {
            android.util.Log.e("TEATRO_EDIT", "Error creando JSON: " + e.getMessage());
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }//catch
    }//enviarEdicion

    // ============================================
    // BAJA (Delete) - DELETE
    // ============================================
    private void confirmarBaja(Obra obra) {
        new AlertDialog.Builder(this)
                .setTitle("🗑️ Eliminar Obra")
                .setMessage("¿Seguro que quieres eliminar '" + obra.getTitulo() + "'?\n\nEsta acción no se puede deshacer.")
                .setPositiveButton("Sí, eliminar", (dialog, which) -> enviarBaja(obra.getId_obra()))
                .setNegativeButton("Cancelar", null)
                .show();
    }//confirmarBaja

    private void enviarBaja(int id) {
        try {
            JSONObject body = new JSONObject();
            body.put("action", "delete");
            body.put("id_obra", id);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    URL_BASE,
                    body,
                    response -> {
                        try {
                            if (response.getBoolean("ok")) {
                                Toast.makeText(this, "✅ Obra eliminada", Toast.LENGTH_SHORT).show();
                                cargarObras();
                            } else {
                                Toast.makeText(this, "❌ " + response.getString("msg"), Toast.LENGTH_LONG).show();
                            }//else
                        } catch (Exception e) {
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }//Catch
                    },
                    error -> {
                        Toast.makeText(this, "❌ Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        cargarObras();
                    }//Eror
            ) {
                @Override
                public String getBodyContentType() {
                    return "application/json; charset=utf-8";
                }//get
            };
            requestQueue.add(request);
        } catch (Exception e) {
            Toast.makeText(this, "Error JSON: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }//Catch
    }//enviarBaja
}//Main