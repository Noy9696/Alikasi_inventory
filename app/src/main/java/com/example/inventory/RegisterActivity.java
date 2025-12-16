package com.example.inventory;

import androidx.appcompat.app.AppCompatActivity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    // URL API Backend di VPS
    private static final String URL_REGISTER = "http://103.67.244.169/api/register.php";

    // Deklarasi UI Components
    private EditText etNIK, etUsername, etPassword, etConfirmPassword;
    private EditText etPhone, etEmail, etAddress;
    private Button btnRegister;
    private TextView tvLogin;
    private ProgressDialog progressDialog;
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Inisialisasi Volley
        requestQueue = Volley.newRequestQueue(this);

        // Inisialisasi ProgressDialog
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Mendaftarkan akun...");
        progressDialog.setCancelable(false);

        // Inisialisasi Views
        initializeViews();

        // Set Click Listeners
        setupListeners();
    }

    private void initializeViews() {
        etNIK = findViewById(R.id.etNIK);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etAddress = findViewById(R.id.etAddress);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
    }

    private void setupListeners() {
        // Tombol Daftar
        btnRegister.setOnClickListener(v -> {
            if (validateInputs()) {
                registerUser();
            }
        });

        // Link ke Login
        tvLogin.setOnClickListener(v -> {
            finish(); // Kembali ke LoginActivity
        });
    }

    private boolean validateInputs() {
        String nik = etNIK.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        // Validasi NIK
        if (nik.isEmpty()) {
            etNIK.setError("NIK tidak boleh kosong");
            etNIK.requestFocus();
            return false;
        }
        if (nik.length() != 16) {
            etNIK.setError("NIK harus 16 digit");
            etNIK.requestFocus();
            return false;
        }

        // Validasi Username
        if (username.isEmpty()) {
            etUsername.setError("Username tidak boleh kosong");
            etUsername.requestFocus();
            return false;
        }
        if (username.length() < 4) {
            etUsername.setError("Username minimal 4 karakter");
            etUsername.requestFocus();
            return false;
        }

        // Validasi Password
        if (password.isEmpty()) {
            etPassword.setError("Password tidak boleh kosong");
            etPassword.requestFocus();
            return false;
        }
        if (password.length() < 6) {
            etPassword.setError("Password minimal 6 karakter");
            etPassword.requestFocus();
            return false;
        }

        // Validasi Konfirmasi Password
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Password tidak cocok");
            etConfirmPassword.requestFocus();
            return false;
        }

        // Validasi No. HP
        if (phone.isEmpty()) {
            etPhone.setError("No. HP tidak boleh kosong");
            etPhone.requestFocus();
            return false;
        }
        if (phone.length() < 10 || phone.length() > 13) {
            etPhone.setError("No. HP tidak valid");
            etPhone.requestFocus();
            return false;
        }
        if (!phone.startsWith("08")) {
            etPhone.setError("No. HP harus diawali 08");
            etPhone.requestFocus();
            return false;
        }

        // Validasi Email
        if (email.isEmpty()) {
            etEmail.setError("Email tidak boleh kosong");
            etEmail.requestFocus();
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Format email tidak valid");
            etEmail.requestFocus();
            return false;
        }

        return true;
    }

    private void registerUser() {
        // Tampilkan loading
        progressDialog.show();

        // Ambil data dari input
        final String nik = etNIK.getText().toString().trim();
        final String username = etUsername.getText().toString().trim();
        final String password = etPassword.getText().toString();
        final String phone = etPhone.getText().toString().trim();
        final String email = etEmail.getText().toString().trim();
        final String address = etAddress.getText().toString().trim();

        // Buat request ke server
        StringRequest stringRequest = new StringRequest(
                Request.Method.POST,
                URL_REGISTER,
                response -> {
                    progressDialog.dismiss();
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        boolean success = jsonObject.getBoolean("success");
                        String message = jsonObject.getString("message");

                        if (success) {
                            Toast.makeText(RegisterActivity.this,
                                    message, Toast.LENGTH_LONG).show();

                            // Kembali ke LoginActivity
                            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(RegisterActivity.this,
                                    message, Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(RegisterActivity.this,
                                "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    progressDialog.dismiss();
                    String errorMessage = "Koneksi gagal!";
                    if (error.networkResponse != null) {
                        errorMessage += " (Code: " + error.networkResponse.statusCode + ")";
                    }
                    Toast.makeText(RegisterActivity.this,
                            errorMessage, Toast.LENGTH_LONG).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("nik", nik);
                params.put("username", username);
                params.put("password", password);
                params.put("phone", phone);
                params.put("email", email);
                params.put("address", address);
                return params;
            }
        };

        // Tambahkan request ke queue
        requestQueue.add(stringRequest);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cancel semua request saat activity dihancurkan
        if (requestQueue != null) {
            requestQueue.cancelAll(this);
        }
    }
}