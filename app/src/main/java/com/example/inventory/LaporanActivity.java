package com.example.inventory;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.inventory.adapter.LaporanAdapter;
import com.example.inventory.model.TransaksiModel;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LaporanActivity extends AppCompatActivity {

    private Spinner spinnerPeriode;
    private RecyclerView recyclerLaporan;
    private TextView tvTotalPendapatan, tvJumlahTransaksi, tvRataRata;
    private List<TransaksiModel> transaksiList = new ArrayList<>();
    private LaporanAdapter adapter;

    private int userId; // pindahkan deklarasi di sini, tanpa inisialisasi dulu
    private final String BASE_URL = "http://103.67.244.169/api/lihat_laporan.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_laporan);

        // ✅ SharedPreferences HARUS diinisialisasi di dalam onCreate
        SharedPreferences prefs = getSharedPreferences("InventoryWarungPrefs", MODE_PRIVATE);
        userId = prefs.getInt("user_id", 0);


        spinnerPeriode = findViewById(R.id.spinner_periode);
        recyclerLaporan = findViewById(R.id.recycler_laporan);
        tvTotalPendapatan = findViewById(R.id.tv_total_pendapatan);
        tvJumlahTransaksi = findViewById(R.id.tv_jumlah_transaksi);
        tvRataRata = findViewById(R.id.tv_rata_rata);

        recyclerLaporan.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LaporanAdapter(transaksiList);
        recyclerLaporan.setAdapter(adapter);

        setupSpinner();
        loadLaporan("hari"); // default
    }

    private void setupSpinner() {
        String[] periodeList = {"hari", "minggu", "bulan", "semua"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                periodeList
        );
        spinnerPeriode.setAdapter(spinnerAdapter);

        spinnerPeriode.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                loadLaporan(periodeList[position]);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
    }

    private void loadLaporan(String periode) {
        transaksiList.clear();
        String url = BASE_URL + "?user_id=" + userId + "&period=" + periode;

        StringRequest request = new StringRequest(Request.Method.GET, url, response -> {
            try {
                JSONObject json = new JSONObject(response);
                if (json.getBoolean("success")) {
                    JSONObject data = json.getJSONObject("data");

                    double totalPendapatan = data.getDouble("total_pendapatan");
                    int jumlahTransaksi = data.getInt("jumlah_transaksi");
                    double rataRata = data.getDouble("rata_rata_transaksi");

                    tvTotalPendapatan.setText("Total Pendapatan: " + formatRupiah(totalPendapatan));
                    tvJumlahTransaksi.setText("Jumlah Transaksi: " + jumlahTransaksi);
                    tvRataRata.setText("Rata-rata Transaksi: " + formatRupiah(rataRata));

                    JSONArray transaksiArray = data.getJSONArray("transaksi");
                    for (int i = 0; i < transaksiArray.length(); i++) {
                        JSONObject t = transaksiArray.getJSONObject(i);

                        // Pastikan key ini sesuai dengan JSON dari server
                        String noTransaksi = t.optString("no_transaksi", "-");
                        String tanggal = t.optString("tanggal", "-");
                        String namaPelanggan = t.optString("nama_pelanggan", "Umum");
                        double total = t.optDouble("grand_total", 0);

                        TransaksiModel trx = new TransaksiModel(noTransaksi, tanggal, namaPelanggan, total);
                        transaksiList.add(trx);
                    }

                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(this, json.optString("message", "Gagal ambil data"), Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Parsing error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }, error -> Toast.makeText(this, "Gagal koneksi ke server", Toast.LENGTH_SHORT).show());

        Volley.newRequestQueue(this).add(request);
    }

    private String formatRupiah(double amount) {
        return NumberFormat.getCurrencyInstance(new Locale("id", "ID")).format(amount);
    }
}
