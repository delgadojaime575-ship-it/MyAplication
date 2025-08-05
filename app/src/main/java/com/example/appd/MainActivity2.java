package com.example.appd;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.io.FileNotFoundException;
import java.io.IOException;

public class MainActivity2 extends AppCompatActivity implements View.OnClickListener {

    private EditText etNombre, etDescripcion, etStock, etPrecio, etCodigo, etIdCategoria;
    private Button btnGuardar;
    private ImageView imgView;
    private AlertDialog progressDialog;

    private Bitmap bitmap;
    private static final int PICK_IMAGE_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        // Referencia vistas
        etNombre = findViewById(R.id.et_nombre);
        etDescripcion = findViewById(R.id.et_descripcion);
        etStock = findViewById(R.id.et_stock);
        etPrecio = findViewById(R.id.et_precio);
        etCodigo = findViewById(R.id.et_codigo);
        etIdCategoria = findViewById(R.id.et_id_categoria);

        btnGuardar = findViewById(R.id.btn_Guardar);
        Button btn_Img = findViewById(R.id.btn_Img);
        imgView = findViewById(R.id.imgUser);

        // Listeners
        btnGuardar.setOnClickListener(this);
        btn_Img.setOnClickListener(v -> abrirSelectorImagen());
    }

    // Abrir selector de imágenes
    private void abrirSelectorImagen() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Selecciona imagen"), PICK_IMAGE_REQUEST);
    }

    // Resultado selector de imagen
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri filePath = data.getData();
            try {
                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), filePath);
                imgView.setImageBitmap(bitmap);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error: Archivo no encontrado", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error al cargar la imagen", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Convierte Bitmap a String base64 para enviar
    private String convertirBitmapAString(Bitmap bmp) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.JPEG, 100, baos);
        byte[] imagenBytes = baos.toByteArray();
        return Base64.encodeToString(imagenBytes, Base64.DEFAULT);
    }

    private void registrarProducto() {
        final String image = (bitmap != null) ? convertirBitmapAString(bitmap) : "";
        final String nombre = etNombre.getText().toString().trim();
        final String descripcion = etDescripcion.getText().toString().trim();
        final String stock = etStock.getText().toString().trim();
        final String precio = etPrecio.getText().toString().trim();
        final String codigo = etCodigo.getText().toString().trim();
        final String idCategoria = etIdCategoria.getText().toString().trim();

        if (nombre.isEmpty() || descripcion.isEmpty() || stock.isEmpty() ||
                precio.isEmpty() || codigo.isEmpty() || idCategoria.isEmpty() || image.isEmpty()) {
            Toast.makeText(this, "Por favor llena todos los campos y selecciona una imagen", Toast.LENGTH_SHORT).show();
            return;
        }

        showProgressDialog("Guardando producto...");

        new Thread(() -> {
            try {
                URL url = new URL(Constantes.URL_REGISTRO_PRODUCTO);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                // Parámetros codificados
                String postParams = "nombre=" + URLEncoder.encode(nombre, "UTF-8") +
                        "&descripcion=" + URLEncoder.encode(descripcion, "UTF-8") +
                        "&stock=" + URLEncoder.encode(stock, "UTF-8") +
                        "&precio=" + URLEncoder.encode(precio, "UTF-8") +
                        "&codigo=" + URLEncoder.encode(codigo, "UTF-8") +
                        "&id_categoria=" + URLEncoder.encode(idCategoria, "UTF-8") +
                        "&imagen=" + URLEncoder.encode(image, "UTF-8");

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                writer.write(postParams);
                writer.flush();
                writer.close();
                os.close();

                int responseCode = conn.getResponseCode();

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = in.readLine()) != null) {
                        response.append(line);
                    }
                    in.close();

                    String result = response.toString();
                    runOnUiThread(() -> {
                        hideProgressDialog();
                        if (result.contains("Datos insertados")) {
                            Toast.makeText(MainActivity2.this, "Producto guardado", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(MainActivity2.this, "Error: " + result, Toast.LENGTH_LONG).show();
                        }
                    });
                } else {
                    runOnUiThread(() -> {
                        hideProgressDialog();
                        Toast.makeText(MainActivity2.this, "Error de conexión: " + responseCode, Toast.LENGTH_SHORT).show();
                    });
                }

            } catch (Exception e) {
                runOnUiThread(() -> {
                    hideProgressDialog();
                    Toast.makeText(MainActivity2.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    // Diálogo de progreso moderno
    private void showProgressDialog(String message) {
        if (progressDialog == null) {
            progressDialog = new AlertDialog.Builder(this)
                    .setTitle("Procesando...")
                    .setMessage(message)
                    .setCancelable(false)
                    .create();
        }
        progressDialog.show();
    }

    private void hideProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    @Override
    public void onClick(View v) {
        if (v == btnGuardar) {
            registrarProducto();
        }
    }
}