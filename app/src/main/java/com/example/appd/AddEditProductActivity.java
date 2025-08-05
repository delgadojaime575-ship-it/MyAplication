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

public class AddEditProductActivity extends AppCompatActivity {

    private EditText etNombre, etStock, etPrecio;
    private Button btnGuardar, btnCancelar;

    private boolean isEditMode = false; // Indica si estamos editando un producto existente
    private Product productToEdit;     // Producto a editar (si es edición)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_product);

        // Inicializar vistas
        etNombre = findViewById(R.id.etNombre);
        etStock = findViewById(R.id.etStock);
        etPrecio = findViewById(R.id.etPrecio);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnCancelar = findViewById(R.id.btnCancelar);

        // Verificar si estamos en modo edición
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("PRODUCT")) {
            isEditMode = true;
            productToEdit = (Product) intent.getSerializableExtra("PRODUCT");
            etNombre.setText(productToEdit.getNombre());
            etStock.setText(String.valueOf(productToEdit.getStock()));
            etPrecio.setText(String.valueOf(productToEdit.getPrecio()));
        }

        // Botón Guardar
        btnGuardar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String stockStr = etStock.getText().toString().trim();
            String precioStr = etPrecio.getText().toString().trim();

            if (nombre.isEmpty() || stockStr.isEmpty() || precioStr.isEmpty()) {
                Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            int stock = Integer.parseInt(stockStr);
            double precio = Double.parseDouble(precioStr);

            if (isEditMode) {
                // Actualizar producto existente
                new UpdateProductTask().execute(nombre, String.valueOf(stock), String.valueOf(precio));
            } else {
                // Crear nuevo producto
                new InsertProductTask().execute(nombre, String.valueOf(stock), String.valueOf(precio));
            }
        });

        // Botón Cancelar
        btnCancelar.setOnClickListener(v -> finish());
    }

    // Clase interna para insertar un nuevo producto
    private class InsertProductTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String nombre = params[0];
            String stock = params[1];
            String precio = params[2];

            try {
                URL url = new URL("http://192.168.1.92/Abarr/insert_product.php"); // Reemplaza con tu IP local
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                String postData = "nombre=" + nombre + "&stock=" + stock + "&precio=" + precio;
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    return "Producto agregado";
                } else {
                    return "Error al agregar el producto";
                }
            } catch (Exception e) {
                e.printStackTrace();
                return "Error de red: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            Toast.makeText(AddEditProductActivity.this, result, Toast.LENGTH_SHORT).show();
            finish(); // Cerrar la actividad después de agregar el producto
        }
    }

    // Clase interna para actualizar un producto existente
    private class UpdateProductTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String nombre = params[0];
            String stock = params[1];
            String precio = params[2];

            try {
                URL url = new URL("http://192.168.1.92/Abarr/update_product.php"); // Reemplaza con tu IP local
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                String postData = "nombre=" + nombre + "&stock=" + stock + "&precio=" + precio;
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    return "Producto actualizado";
                } else {
                    return "Error al actualizar el producto";
                }
            } catch (Exception e) {
                e.printStackTrace();
                return "Error de red: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            Toast.makeText(AddEditProductActivity.this, result, Toast.LENGTH_SHORT).show();
            finish(); // Cerrar la actividad después de actualizar el producto
        }
    }
}