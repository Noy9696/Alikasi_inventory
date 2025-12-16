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

public class DataTransaksiActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private FloatingActionButton fabTambah;
    private SharedPreferences sharedPreferences;
    private ApiService apiService;
    private TransaksiAdapter adapter;
    private List<TransaksiModel> transaksiList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_transaksi);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recycler_transaksi);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh);
        fabTambah = findViewById(R.id.fab_tambah_transaksi);

        sharedPreferences = getSharedPreferences("InventoryWarungPrefs", MODE_PRIVATE);
        apiService = new ApiService(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransaksiAdapter(transaksiList);
        recyclerView.setAdapter(adapter);

        swipeRefreshLayout.setOnRefreshListener(this::loadTransaksiData);

        fabTambah.setOnClickListener(v ->
                startActivity(new Intent(this, TambahTransaksiActivity.class))
        );

        loadTransaksiData();
    }

    private void loadTransaksiData() {
        swipeRefreshLayout.setRefreshing(true);
        int userId = sharedPreferences.getInt("user_id", 1); // sementara

        apiService.getTransaksiList(userId, new ApiService.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> swipeRefreshLayout.setRefreshing(false));
                try {
                    JSONObject json = new JSONObject(response);
                    if (json.getBoolean("success")) {
                        JSONArray dataArray = json.getJSONArray("data");
                        transaksiList.clear();

                        for (int i = 0; i < dataArray.length(); i++) {
                            JSONObject obj = dataArray.getJSONObject(i);
                            transaksiList.add(new TransaksiModel(
                                    obj.getInt("id"),
                                    obj.getString("no_transaksi"),
                                    obj.optString("tanggal", "-"),
                                    obj.optDouble("grand_total", 0),
                                    obj.optString("status", "selesai"),
                                    obj.optString("metode_pembayaran", "-")
                            ));
                        }

                        runOnUiThread(() -> adapter.notifyDataSetChanged());
                    } else {
                        showToast(json.getString("message"));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    showToast("Gagal parsing data transaksi");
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
