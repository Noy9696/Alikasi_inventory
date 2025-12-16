package com.example.inventory;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import org.json.*;

public class SettingsActivity extends AppCompatActivity {

    EditText etNik, etUsername, etPassword, etPhone, etEmail, etAddress;
    Button btnSave;

    String URL_UPDATE = "http://103.67.244.169/api/update_user.php"; // Ganti dengan URL kamu

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        etNik = findViewById(R.id.etNik);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etAddress = findViewById(R.id.etAddress);
        btnSave = findViewById(R.id.btnSave);

        // 🔹 Ambil data user dari SharedPreferences
        SharedPreferences prefs = getSharedPreferences("InventoryWarungPrefs", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);
        String username = prefs.getString("username", "");
        String email = prefs.getString("email", "");

        if (userId == -1) {
            Toast.makeText(this, "User belum login!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Bisa isi otomatis beberapa field
        etUsername.setText(username);
        etEmail.setText(email);

        btnSave.setOnClickListener(v -> updateUser(userId));
    }

    private void updateUser(int userId) {
        JSONObject data = new JSONObject();
        try {
            data.put("id", userId);
            data.put("nik", etNik.getText().toString().trim());
            data.put("username", etUsername.getText().toString().trim());
            data.put("password", etPassword.getText().toString().trim());
            data.put("phone", etPhone.getText().toString().trim());
            data.put("email", etEmail.getText().toString().trim());
            data.put("address", etAddress.getText().toString().trim());
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, URL_UPDATE, data,
                response -> {
                    try {
                        boolean success = response.getBoolean("success");
                        String message = response.getString("message");

                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

                        if (success) {
                            // misal tutup activity atau refresh data
                            finish();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Respon server tidak sesuai format", Toast.LENGTH_SHORT).show();
                    }

                },
                error -> Toast.makeText(this, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
        );

        Volley.newRequestQueue(this).add(request);
    }
}
