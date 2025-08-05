package com.example.appd;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ProductsActivity extends AppCompatActivity {

    private RecyclerView rvProducts;
    private Button btnAddProduct;
    private ProductAdapter adapter;
    private List<Product> productList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        // Configurar Toolbar
        setSupportActionBar(findViewById(R.id.toolbar));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Botón de regreso

        // Inicializar componentes
        rvProducts = findViewById(R.id.rvProducts);
        btnAddProduct = findViewById(R.id.btnAddProduct);

        // Configurar RecyclerView
        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        productList = new ArrayList<>(); // Lista para almacenar los productos
        adapter = new ProductAdapter(productList, this::onProductAction);
        rvProducts.setAdapter(adapter);

        // Cargar productos desde el servidor
        new FetchProductsTask().execute("http://192.168.1.92/Abarr/get_products.php"); // Reemplaza con tu IP local

        // Evento para agregar producto
        btnAddProduct.setOnClickListener(v -> {
            // Redirigir a la pantalla de agregar producto
            Intent intent = new Intent(ProductsActivity.this, AddEditProductActivity.class);
            startActivity(intent);
        });
    }

    // Método para manejar acciones en los productos (eliminar, editar)
    private void onProductAction(String action, Product product) {
        switch (action) {
            case "delete":
                // Eliminar el producto seleccionado
                new DeleteProductTask().execute(product.getNombre());
                break;
            case "edit":
                // Editar el producto seleccionado
                Intent intent = new Intent(this, AddEditProductActivity.class);
                intent.putExtra("PRODUCT", product); // Pasar el producto como extra
                startActivity(intent);
                break;
        }
    }

    // Clase interna para obtener los productos desde el servidor
    private class FetchProductsTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... urls) {
            String result = "";
            try {
                URL url = new URL(urls[0]);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                reader.close();
                result = sb.toString();

                if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    return "Error: " + conn.getResponseCode();
                }
            } catch (Exception e) {
                e.printStackTrace();
                return "Error de red: " + e.getMessage();
            }
            return result;
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONArray jsonArray = new JSONArray(result);
                productList.clear();

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject productJson = jsonArray.getJSONObject(i);
                    String nombre = productJson.getString("nombre");
                    int stock = productJson.getInt("stock");
                    double precio = productJson.getDouble("precio");

                    productList.add(new Product(nombre, stock, precio));
                }

                adapter.notifyDataSetChanged();
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(ProductsActivity.this, "Error al procesar los datos", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Clase interna para eliminar un producto
    private class DeleteProductTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String nombre = params[0];
            String result = "";

            try {
                URL url = new URL("http://192.168.1.92/Abarr/delete_product.php"); // Reemplaza con tu IP local
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                String postData = "nombre=" + nombre;
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    result = "Producto eliminado";
                } else {
                    result = "Error al eliminar el producto";
                }
            } catch (Exception e) {
                e.printStackTrace();
                result = "Error de red: " + e.getMessage();
            }
            return result;
        }

        @Override
        protected void onPostExecute(String result) {
            Toast.makeText(ProductsActivity.this, result, Toast.LENGTH_SHORT).show();
            new FetchProductsTask().execute("http://192.168.1.92/Abarr/get_products.php"); // Recargar productos
        }
    }
}