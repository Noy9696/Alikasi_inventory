package com.example.inventory;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TambahKategoriActivity extends AppCompatActivity {

    private EditText etNamaKategori, etDeskripsi;
    private Button btnSimpan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_kategori);

        etNamaKategori = findViewById(R.id.et_nama_kategori);
        etDeskripsi = findViewById(R.id.et_deskripsi);
        btnSimpan = findViewById(R.id.btn_simpan);

        btnSimpan.setOnClickListener(v -> {
            String nama = etNamaKategori.getText().toString().trim();
            String deskripsi = etDeskripsi.getText().toString().trim();

            if (nama.isEmpty()) {
                Toast.makeText(this, "Nama kategori wajib diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            // TODO: Simpan ke API nanti
            Toast.makeText(this, "Kategori '" + nama + "' disimpan", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
