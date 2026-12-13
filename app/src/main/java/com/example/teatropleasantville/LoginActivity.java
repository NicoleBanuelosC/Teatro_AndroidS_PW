package com.example.teatropleasantville;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {

    // se usa la misma que en la web, osea, la del awardspace
    private static final String URL_LOGIN =
            "http://teatro-pleasantville.atwebpages.com/api/login.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText edtEmail = findViewById(R.id.edtEmail);
        EditText edtPassword = findViewById(R.id.edtPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        ProgressBar progress = findViewById(R.id.progressLogin);

        btnLogin.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "⚠️ Completa correo y contraseña", Toast.LENGTH_SHORT).show();
                return;
            }//if

            progress.setVisibility(View.VISIBLE);
            btnLogin.setEnabled(false);

            JSONObject body = new JSONObject();
            try {
                body.put("email", email);
                body.put("password", password);
            } catch (Exception e) { /* nada */ }

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, URL_LOGIN, body,
                    response -> {
                        progress.setVisibility(View.GONE);
                        btnLogin.setEnabled(true);
                        try {
                            if (response.getBoolean("ok")) {
                                String token = response.optString("token", "ok");
                                String nombre = "Usuario";
                                if (response.has("user")) {
                                    JSONObject u = response.getJSONObject("user");
                                    nombre = u.optString("nombre", "Usuario");
                                }//if

                                // guardar sesion
                                SharedPreferences sp = getSharedPreferences("teatro", MODE_PRIVATE);
                                sp.edit()
                                        .putString("token", token)
                                        .putString("nombre", nombre)
                                        .apply();

                                Toast.makeText(this, "✅ Bienvenido/a " + nombre, Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(this, MainActivity.class));
                                finish();
                            } else {
                                String msg = response.optString("msg", "Credenciales incorrectas");
                                Toast.makeText(this, "❌ " + msg, Toast.LENGTH_LONG).show();
                            }//else
                        } catch (Exception e) {
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }//catch
                    },
                    error -> {
                        progress.setVisibility(View.GONE);
                        btnLogin.setEnabled(true);
                        Toast.makeText(this, "❌ Sin conexión: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }//error
            ) {
                @Override
                public String getBodyContentType() {
                    return "application/json; charset=utf-8";
                }//doycontent
            };
            Volley.newRequestQueue(this).add(request);
        });
    }//oncreate
}//login