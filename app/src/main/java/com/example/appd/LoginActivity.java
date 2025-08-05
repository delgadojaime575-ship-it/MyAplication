package com.example.appd;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton; // ⬅️ Importar MaterialButton

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class LoginActivity extends AppCompatActivity {

    private EditText etCorreoLogin, etPasswordLogin;
    private Button btnIniciarSesion, btnOtroLogin;
    private TextView tvRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inicializar componentes
        etCorreoLogin = findViewById(R.id.etCorreoLogin);
        etPasswordLogin = findViewById(R.id.etPasswordLogin);
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion);
        tvRegister = findViewById(R.id.tvRegister); // Obtener referencia del TextView
        btnOtroLogin = findViewById(R.id.btnOtroLogin);

        // Manejar evento del botón "Iniciar Sesión"
        btnIniciarSesion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Obtener valores de los campos
                String correo = etCorreoLogin.getText().toString().trim();
                String password = etPasswordLogin.getText().toString().trim();

                // Validar que los campos no estén vacíos
                if (correo.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Enviar los datos al servidor para validar el inicio de sesión
                new LoginTask().execute(correo, password);
            }
        });

        // Manejar evento del texto "Regístrate"
        tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Redirigir a la pantalla de registro (MainActivity)
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });

        // ⬇️ NUEVO: Agregar funcionalidad al botón btnOtroLogin ⬇️

        btnOtroLogin.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, loginadmin.class);
            startActivity(intent);
        });
        // ⬆️ Hasta aquí va el nuevo código ⬆️
    }

    // Clase interna para manejar la solicitud HTTP POST
    private class LoginTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String correo = params[0];
            String password = params[1];

            try {
                // URL del script PHP para validar el inicio de sesión
                URL url = new URL("http://192.168.1.92/Abarr/login.php"); // Reemplaza con tu IP local
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; utf-8");
                conn.setRequestProperty("Accept", "application/json");
                conn.setDoOutput(true);

                // Crear el JSON con los datos
                String jsonInputString = String.format(
                        "{\"correo\":\"%s\",\"password\":\"%s\"}",
                        correo, password
                );

                // Enviar los datos
                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = jsonInputString.getBytes("utf-8");
                    os.write(input, 0, input.length);
                }

                // Leer la respuesta del servidor
                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    return "Inicio de sesión exitoso";
                } else {
                    return "Credenciales incorrectas";
                }
            } catch (Exception e) {
                e.printStackTrace();
                return "Error de red: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            // Mostrar el resultado al usuario
            Toast.makeText(LoginActivity.this, result, Toast.LENGTH_SHORT).show();
        }
    }
}