package com.example.inventory;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.navigation.NavigationView;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private MaterialToolbar toolbar;

    // Dashboard TextViews
    private TextView tvUserName, tvUserRole;
    private TextView tvTotalBarang, tvStokMenipis, tvTransaksiHariIni, tvPendapatanHariIni;

    // Quick Action Cards
    private MaterialCardView cardTambahBarang, cardTambahTransaksi, cardLihatLaporan;

    // SharedPreferences untuk menyimpan data user
    private SharedPreferences sharedPreferences;
    private ApiService apiService;

    private final android.os.Handler refreshHandler = new android.os.Handler();
    private final int REFRESH_INTERVAL = 5000; // 5 detik

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("InventoryWarungPrefs", MODE_PRIVATE);

        // Initialize ApiService
        apiService = new ApiService(this);

        // Initialize Views
        initializeViews();

        // Setup Toolbar
        setSupportActionBar(toolbar);

        // Setup Navigation Drawer
        setupNavigationDrawer();

        // Load User Data
        loadUserData();

        // Load Dashboard Data
        loadDashboardData();

        // Setup Click Listeners
        setupClickListeners();

        // Handle Back Press dengan OnBackPressedDispatcher
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    // Biarkan sistem handle back press (keluar dari activity)
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }
    private final Runnable refreshRunnable = new Runnable() {
        @Override
        public void run() {
            loadDashboardData(); // panggil ulang API
            refreshHandler.postDelayed(this, REFRESH_INTERVAL); // jadwalkan lagi
        }
    };
    @Override
    protected void onResume() {
        super.onResume();
        refreshHandler.post(refreshRunnable); // mulai auto-refresh
    }

    @Override
    protected void onPause() {
        super.onPause();
        refreshHandler.removeCallbacks(refreshRunnable); // hentikan refresh saat activity pause
    }

    private void initializeViews() {
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        toolbar = findViewById(R.id.toolbar);

        // Dashboard TextViews
        tvUserName = findViewById(R.id.tv_user_name);
        tvUserRole = findViewById(R.id.tv_user_role);
        tvTotalBarang = findViewById(R.id.tv_total_barang);
        tvStokMenipis = findViewById(R.id.tv_stok_menipis);
        tvTransaksiHariIni = findViewById(R.id.tv_transaksi_hari_ini);
        tvPendapatanHariIni = findViewById(R.id.tv_pendapatan_hari_ini);

        // Quick Action Cards
        cardTambahBarang = findViewById(R.id.card_tambah_barang);
        cardTambahTransaksi = findViewById(R.id.card_tambah_transaksi);
        cardLihatLaporan = findViewById(R.id.card_lihat_laporan);
    }

    private void setupNavigationDrawer() {
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        // Update Navigation Header
        View headerView = navigationView.getHeaderView(0);
        TextView navUserName = headerView.findViewById(R.id.nav_user_name);
        TextView navUserRole = headerView.findViewById(R.id.nav_user_role);

        String username = sharedPreferences.getString("username", "Nama Pengguna");
        navUserName.setText(username);
        navUserRole.setText("Pemilik Warung");
    }

    private void loadUserData() {
        String username = sharedPreferences.getString("username", "Pengguna");
        tvUserName.setText(username);
        tvUserRole.setText("Pemilik Warung");
    }

    private void loadDashboardData() {
        // Get user ID from SharedPreferences
        int userId = sharedPreferences.getInt("user_id", 0);

        if (userId == 0) {
            Toast.makeText(this, "User tidak ditemukan. Silakan login kembali.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Call API to get dashboard data
        apiService.getDashboardData(userId, new ApiService.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);

                    if (jsonResponse.getBoolean("success")) {
                        JSONObject data = jsonResponse.getJSONObject("data");

                        // Update UI dengan data dari server
                        int totalBarang = data.getInt("total_barang");
                        int stok_menipis = data.getInt("stok_menipis");
                        int transaksi_hari_ini = data.getInt("transaksi_hari_ini");
                        double pendapatan_hari_ini = data.getDouble("pendapatan_hari_ini");

                        runOnUiThread(() -> {
                            tvTotalBarang.setText(String.valueOf(totalBarang));
                            tvStokMenipis.setText(String.valueOf(stok_menipis));
                            tvTransaksiHariIni.setText(String.valueOf(transaksi_hari_ini));
                            tvPendapatanHariIni.setText(formatRupiah(pendapatan_hari_ini));
                        });
                    } else {
                        String message = jsonResponse.getString("message");
                        showToast(message);
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                    showToast("Error parsing data");
                }
            }

            @Override
            public void onError(String error) {
                showToast("Gagal memuat data: " + error);
            }
        });
    }

    private void setupClickListeners() {
        cardTambahBarang.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, TambahBarangActivity.class);
            startActivity(intent);
        });

        cardTambahTransaksi.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, TambahTransaksiActivity.class);
            startActivity(intent);
        });

        cardLihatLaporan.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, LaporanActivity.class);
            startActivity(intent);
        });
    }


    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_dashboard) {
            // Already on dashboard
        } else if (id == R.id.nav_data_barang) {
            startActivity(new Intent(this, DataBarangActivity.class));
        }
        else if (id == R.id.nav_kategori) {
            Intent intent = new Intent(this, DataKategoriActivity.class);
            startActivity(intent);
        }
        else if (id == R.id.nav_transaksi) {
            startActivity(new Intent(this, DataTransaksiActivity.class));
        }
        else if (id == R.id.nav_laporan) {
            Toast.makeText(this, "Laporan", Toast.LENGTH_SHORT).show();
            // TODO: Navigate to Laporan Activity
        } else if (id == R.id.nav_pelanggan) {
            Toast.makeText(this, "Pelanggan", Toast.LENGTH_SHORT).show();
            // TODO: Navigate to Pelanggan Activity
        } else if (id == R.id.nav_pengaturan) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        }

        else if (id == R.id.nav_logout) {
            handleLogout();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void handleLogout() {
        // Clear SharedPreferences
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        // Navigate to Login Activity
        Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private String formatRupiah(double amount) {
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        return formatRupiah.format(amount);
    }

    private void showToast(String message) {
        runOnUiThread(() -> Toast.makeText(DashboardActivity.this, message, Toast.LENGTH_SHORT).show());
    }

    // ❌ HAPUS METHOD INI - sudah diganti dengan OnBackPressedCallback di onCreate()
    // @Override
    // public void onBackPressed() {
    //     if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
    //         drawerLayout.closeDrawer(GravityCompat.START);
    //     } else {
    //         super.onBackPressed();
    //     }
    // }
}