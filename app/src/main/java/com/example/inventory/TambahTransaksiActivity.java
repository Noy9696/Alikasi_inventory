package com.example.inventory;

import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;

public class TambahTransaksiActivity extends AppCompatActivity {

    private Spinner spinnerBarang;
    private EditText etJumlah, etPembayaran;
    private Button btnTambahItem, btnSimpanTransaksi;
    private LinearLayout listItemContainer;
    private TextView tvTotal;
    private ProgressDialog progressDialog;
    private SharedPreferences sharedPreferences;

    private List<Map<String, Object>> listBarang = new ArrayList<>();
    private List<Map<String, Object>> keranjang = new ArrayList<>();

    private static final String URL_GET_BARANG = "http://103.67.244.169/api/get_barang.php";
    private static final String URL_TAMBAH_TRANSAKSI = "http://103.67.244.169/api/tambah_transaksi.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_transaksi);

        spinnerBarang = findViewById(R.id.spinnerBarang);
        etJumlah = findViewById(R.id.etJumlah);
        etPembayaran = findViewById(R.id.etPembayaran);
        btnTambahItem = findViewById(R.id.btnTambahItem);
        btnSimpanTransaksi = findViewById(R.id.btnSimpanTransaksi);
        listItemContainer = findViewById(R.id.listItemContainer);
        tvTotal = findViewById(R.id.tvTotal);
        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        sharedPreferences = getSharedPreferences("InventoryWarungPrefs", MODE_PRIVATE);

        loadBarang();

        btnTambahItem.setOnClickListener(v -> tambahItem());
        btnSimpanTransaksi.setOnClickListener(v -> simpanTransaksi());
    }

    private void loadBarang() {
        int userId = sharedPreferences.getInt("user_id", 0);
        progressDialog.setMessage("Memuat data barang...");
        progressDialog.show();

        StringRequest request = new StringRequest(Request.Method.GET, URL_GET_BARANG + "?user_id=" + userId,
                response -> {
                    progressDialog.dismiss();
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (obj.getBoolean("success")) {
                            JSONArray data = obj.getJSONArray("data");
                            List<String> namaBarangList = new ArrayList<>();
                            for (int i = 0; i < data.length(); i++) {
                                JSONObject item = data.getJSONObject(i);
                                Map<String, Object> barang = new HashMap<>();
                                barang.put("id", item.getInt("id"));
                                barang.put("nama_barang", item.getString("nama_barang"));
                                barang.put("harga_jual", item.getDouble("harga_jual"));
                                barang.put("stok", item.getInt("stok"));
                                listBarang.add(barang);
                                namaBarangList.add(item.getString("nama_barang"));
                            }
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, namaBarangList);
                            spinnerBarang.setAdapter(adapter);
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Error parsing data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Gagal memuat barang", Toast.LENGTH_SHORT).show();
                });
        Volley.newRequestQueue(this).add(request);
    }

    private void tambahItem() {
        int pos = spinnerBarang.getSelectedItemPosition();
        if (pos < 0 || etJumlah.getText().toString().isEmpty()) return;

        Map<String, Object> barang = listBarang.get(pos);
        int jumlah = Integer.parseInt(etJumlah.getText().toString());
        double harga = (double) barang.get("harga_jual");
        double subtotal = harga * jumlah;

        Map<String, Object> item = new HashMap<>();
        item.put("barang_id", barang.get("id"));
        item.put("nama_barang", barang.get("nama_barang"));
        item.put("harga", harga);
        item.put("jumlah", jumlah);
        item.put("subtotal", subtotal);

        keranjang.add(item);

        TextView tvItem = new TextView(this);
        tvItem.setText(barang.get("nama_barang") + " x " + jumlah + " = Rp" + subtotal);
        listItemContainer.addView(tvItem);

        updateTotal();
        etJumlah.setText("");
    }

    private void updateTotal() {
        final double total;
        {
            double tempTotal = 0;
            for (Map<String, Object> i : keranjang) tempTotal += (double) i.get("subtotal");
            total = tempTotal;
        }
        tvTotal.setText("Total: Rp" + total);
    }

    private void simpanTransaksi() {
        if (keranjang.isEmpty()) {
            Toast.makeText(this, "Keranjang kosong!", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog.setMessage("Menyimpan transaksi...");
        progressDialog.show();

        int userId = sharedPreferences.getInt("user_id", 0);

        double tempTotal = 0;
        for (Map<String, Object> i : keranjang) tempTotal += (double) i.get("subtotal");
        final double total = tempTotal;

        double pembayaran = Double.parseDouble(etPembayaran.getText().toString());
        double kembalian = pembayaran - total;

        JSONArray itemsArray = new JSONArray(keranjang);

        StringRequest request = new StringRequest(Request.Method.POST, URL_TAMBAH_TRANSAKSI,
                response -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Transaksi berhasil disimpan!", Toast.LENGTH_LONG).show();
                    finish();
                },
                error -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Gagal simpan transaksi", Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", String.valueOf(userId));
                params.put("total", String.valueOf(total));
                params.put("diskon", "0");
                params.put("grand_total", String.valueOf(total));
                params.put("pembayaran", String.valueOf(pembayaran));
                params.put("kembalian", String.valueOf(kembalian));
                params.put("items", itemsArray.toString());
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

}
