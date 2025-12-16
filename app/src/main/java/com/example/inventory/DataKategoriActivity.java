package com.example.inventory;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class DataKategoriActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private FloatingActionButton fabTambah;
    private SharedPreferences sharedPreferences;
    private ApiService apiService;
    private KategoriAdapter adapter;
    private List<KategoriModel> kategoriList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_kategori);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recycler_kategori);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh);
        fabTambah = findViewById(R.id.fab_tambah_kategori);

        sharedPreferences = getSharedPreferences("InventoryWarungPrefs", MODE_PRIVATE);
        apiService = new ApiService(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new KategoriAdapter(kategoriList);
        recyclerView.setAdapter(adapter);

        swipeRefreshLayout.setOnRefreshListener(this::loadKategoriData);

        fabTambah.setOnClickListener(v -> {
            startActivity(new Intent(this, TambahKategoriActivity.class));
        });

        loadKategoriData();
    }

    private void loadKategoriData() {
        swipeRefreshLayout.setRefreshing(true);
        int userId = sharedPreferences.getInt("user_id", 1); // sementara 1 buat test

        apiService.getKategoriList(userId, new ApiService.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> swipeRefreshLayout.setRefreshing(false));
                try {
                    JSONObject json = new JSONObject(response);
                    if (json.getBoolean("success")) {
                        JSONArray dataArray = json.getJSONArray("data");
                        kategoriList.clear();

                        for (int i = 0; i < dataArray.length(); i++) {
                            JSONObject obj = dataArray.getJSONObject(i);
                            kategoriList.add(new KategoriModel(
                                    obj.getInt("id"),
                                    obj.getString("nama_kategori"),
                                    obj.optString("deskripsi", "-"),
                                    obj.optString("created_at", "")
                            ));
                        }
                        runOnUiThread(() -> adapter.notifyDataSetChanged());
                    } else {
                        showToast(json.getString("message"));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    showToast("Gagal parsing data");
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> swipeRefreshLayout.setRefreshing(false));
                showToast("Gagal memuat data: " + error);
            }
        });
    }

    private void showToast(String msg) {
        runOnUiThread(() -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show());
    }
}
