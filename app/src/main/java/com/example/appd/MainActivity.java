package com.example.appd;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private EditText etNombre, etApellidos, etDomicilio, etTelefono, etCorreo, etPassword;
    private Button btnRegistrar, btnVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        // Inicializar componentes
        etNombre = findViewById(R.id.etNombre);
        etApellidos = findViewById(R.id.etApellidos);
        etDomicilio = findViewById(R.id.etDomicilio);
        etTelefono = findViewById(R.id.etTelefono);
        etCorreo = findViewById(R.id.etCorreo);
        etPassword = findViewById(R.id.etPassword);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        btnVolver = findViewById(R.id.btnVolver); // Referencia al botón "Volver"

        // Manejar evento del botón "Registrar"
        btnRegistrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Obtener valores de los campos
                String nombre = etNombre.getText().toString().trim();
                String apellidos = etApellidos.getText().toString().trim();
                String domicilio = etDomicilio.getText().toString().trim();
                String telefono = etTelefono.getText().toString().trim();
                String correo = etCorreo.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                // Validar que todos los campos estén completos
                if (nombre.isEmpty() || apellidos.isEmpty() || domicilio.isEmpty() ||
                        telefono.isEmpty() || correo.isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Enviar los datos al servidor
                new SendRequest().execute(nombre, apellidos, domicilio, telefono, correo, password);
            }
        });

        // Manejar evento del botón "Volver"
        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Redirigir al usuario a la actividad de inicio de sesión (LoginActivity)
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);

                // Opcional: Finalizar la actividad actual (MainActivity)
                finish();
            }
        });
    }

    // Clase interna para manejar la solicitud HTTP
    private class SendRequest extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String nombre = params[0];
            String apellidos = params[1];
            String domicilio = params[2];
            String telefono = params[3];
            String correo = params[4];
            String password = params[5];

            try {
                // URL del script PHP
                URL url = new URL("http://192.168.1.92/Abarr/register.php"); // Reemplaza con tu IP local
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; utf-8");
                conn.setRequestProperty("Accept", "application/json");
                conn.setDoOutput(true);

                // Crear el JSON con los datos
                String jsonInputString = String.format(
                        "{\"nombre\":\"%s\",\"apellidos\":\"%s\",\"domicilio\":\"%s\",\"telefono\":\"%s\",\"correo\":\"%s\",\"password\":\"%s\"}",
                        nombre, apellidos, domicilio, telefono, correo, password
                );

                // Enviar los datos
                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = jsonInputString.getBytes("utf-8");
                    os.write(input, 0, input.length);
                }

                // Leer la respuesta del servidor
                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    return "Registro exitoso";
                } else {
                    return "Error al registrar";
                }
            } catch (Exception e) {
                e.printStackTrace();
                return "Error de red: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            // Mostrar el resultado al usuario
            Toast.makeText(MainActivity.this, result, Toast.LENGTH_SHORT).show();

            // Verificar si el registro fue exitoso
            if (result.equals("Registro exitoso")) {
                // Limpiar los campos de texto
                etNombre.setText("");
                etApellidos.setText("");
                etDomicilio.setText("");
                etTelefono.setText("");
                etCorreo.setText("");
                etPassword.setText("");

                // Redirigir al usuario a la actividad de inicio de sesión (LoginActivity)
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);

                // Opcional: Finalizar la actividad actual (MainActivity)
                finish();
            }
        }
    }
}