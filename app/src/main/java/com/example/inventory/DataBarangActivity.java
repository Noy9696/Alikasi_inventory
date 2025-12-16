package com.example.inventory;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DataBarangActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private FloatingActionButton fabTambah;
    private SharedPreferences sharedPreferences;
    private ApiService apiService;
    private BarangAdapter adapter;
    private List<BarangModel> barangList = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_barang);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recycler_barang);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh);
        fabTambah = findViewById(R.id.fab_tambah_barang);

        sharedPreferences = getSharedPreferences("InventoryWarungPrefs", MODE_PRIVATE);
        apiService = new ApiService(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BarangAdapter(barangList);
        recyclerView.setAdapter(adapter);

        swipeRefreshLayout.setOnRefreshListener(this::loadBarangData);

        fabTambah.setOnClickListener(v -> {
            Intent intent = new Intent(DataBarangActivity.this, TambahBarangActivity.class);
            startActivity(intent);
        });

        loadBarangData();
    }

    private void loadBarangData() {
        swipeRefreshLayout.setRefreshing(true);
        int userId = sharedPreferences.getInt("user_id", 0);

        apiService.getBarangList(userId, new ApiService.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> swipeRefreshLayout.setRefreshing(false));
                try {
                    JSONObject json = new JSONObject(response);
                    if (json.getBoolean("success")) {
                        JSONArray dataArray = json.getJSONArray("data");
                        barangList.clear();

                        for (int i = 0; i < dataArray.length(); i++) {
                            JSONObject obj = dataArray.getJSONObject(i);
                            BarangModel barang = new BarangModel(
                                    obj.getInt("id"),
                                    obj.getString("nama_barang"),
                                    obj.optString("nama_kategori", "-"),
                                    obj.getDouble("harga_jual"),
                                    obj.getInt("stok"),
                                    obj.optString("satuan", "pcs")
                            );
                            barangList.add(barang);
                        }

                        runOnUiThread(() -> adapter.notifyDataSetChanged());
                    } else {
                        showToast(json.getString("message"));
                    }
                } catch (JSONException e) {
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
        runOnUiThread(() -> Toast.makeText(DataBarangActivity.this, msg, Toast.LENGTH_SHORT).show());
    }

    // Model Barang
    static class BarangModel {
        int id, stok;
        String nama, kategori, satuan;
        double harga;

        public BarangModel(int id, String nama, String kategori, double harga, int stok, String satuan) {
            this.id = id;
            this.nama = nama;
            this.kategori = kategori;
            this.harga = harga;
            this.stok = stok;
            this.satuan = satuan;
        }
    }

    // Adapter
    static class BarangAdapter extends RecyclerView.Adapter<BarangViewHolder> {
        private final List<BarangModel> list;
        private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

        BarangAdapter(List<BarangModel> list) {
            this.list = list;
        }

        @Override
        public BarangViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            android.view.View view = android.view.LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_barang, parent, false);
            return new BarangViewHolder(view);
        }

        @Override
        public void onBindViewHolder(BarangViewHolder holder, int position) {
            BarangModel item = list.get(position);
            holder.tvNama.setText(item.nama);
            holder.tvKategori.setText("Kategori: " + item.kategori);
            holder.tvHargaStok.setText("Harga: " + rupiah.format(item.harga) +
                    " | Stok: " + item.stok + " " + item.satuan);
        }

        @Override
        public int getItemCount() {
            return list.size();
        }
    }

    // ViewHolder
    static class BarangViewHolder extends RecyclerView.ViewHolder {
        android.widget.TextView tvNama, tvKategori, tvHargaStok;

        public BarangViewHolder(android.view.View itemView) {
            super(itemView);
            tvNama = itemView.findViewById(R.id.tv_nama_barang);
            tvKategori = itemView.findViewById(R.id.tv_kategori);
            tvHargaStok = itemView.findViewById(R.id.tv_harga_stok);
        }
    }
}
