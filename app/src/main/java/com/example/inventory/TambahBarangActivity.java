package com.example.inventory;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;

import android.app.ProgressDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.HashMap;
import java.util.Map;

public class TambahBarangActivity extends AppCompatActivity {

    private EditText etKodeBarang, etNamaBarang, etDeskripsi, etHargaBeli, etHargaJual, etStok, etSatuan;
    private Button btnSimpan;
    private ProgressDialog progressDialog;

    private static final String URL_TAMBAH_BARANG = "http://103.67.244.169/api/tambah_barang.php";
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_barang);

        initViews();

        btnSimpan.setOnClickListener(v -> {
            if (validateInputs()) {
                tambahBarang();
            }
        });
    }

    private void initViews() {
        etKodeBarang = findViewById(R.id.etKodeBarang);
        etNamaBarang = findViewById(R.id.etNamaBarang);
        etDeskripsi = findViewById(R.id.etDeskripsi);
        etHargaBeli = findViewById(R.id.etHargaBeli);
        etHargaJual = findViewById(R.id.etHargaJual);
        etStok = findViewById(R.id.etStok);
        etSatuan = findViewById(R.id.etSatuan);
        btnSimpan = findViewById(R.id.btnSimpan);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Menyimpan data...");
        progressDialog.setCancelable(false);

        sharedPreferences = getSharedPreferences("InventoryWarungPrefs", MODE_PRIVATE);
    }

    private boolean validateInputs() {
        if (etKodeBarang.getText().toString().isEmpty()) {
            etKodeBarang.setError("Kode barang wajib diisi");
            return false;
        }
        if (etNamaBarang.getText().toString().isEmpty()) {
            etNamaBarang.setError("Nama barang wajib diisi");
            return false;
        }
        if (etHargaBeli.getText().toString().isEmpty()) {
            etHargaBeli.setError("Harga beli wajib diisi");
            return false;
        }
        if (etHargaJual.getText().toString().isEmpty()) {
            etHargaJual.setError("Harga jual wajib diisi");
            return false;
        }
        if (etStok.getText().toString().isEmpty()) {
            etStok.setError("Stok wajib diisi");
            return false;
        }
        return true;
    }

    private void tambahBarang() {
        progressDialog.show();

        StringRequest request = new StringRequest(Request.Method.POST, URL_TAMBAH_BARANG,
                response -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Barang berhasil ditambahkan!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent();
                    intent.putExtra("refresh_needed", true);
                    setResult(RESULT_OK, intent);
                    finish();
                    finish();
                },
                error -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Gagal menambah barang: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();

                int userId = sharedPreferences.getInt("user_id", 0);
                params.put("user_id", String.valueOf(userId));
                params.put("kategori_id", "1"); // sementara default 1
                params.put("kode_barang", etKodeBarang.getText().toString());
                params.put("nama_barang", etNamaBarang.getText().toString());
                params.put("deskripsi", etDeskripsi.getText().toString());
                params.put("harga_beli", etHargaBeli.getText().toString());
                params.put("harga_jual", etHargaJual.getText().toString());
                params.put("stok", etStok.getText().toString());
                params.put("satuan", etSatuan.getText().toString());
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}
