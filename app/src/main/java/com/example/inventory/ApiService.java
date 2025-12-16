package com.example.inventory;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.json.JSONObject;

public class ApiService {

    // Base URL API - Ganti dengan IP VPS Anda
    private static final String BASE_URL = "http://103.67.244.169/api/";

    private final ExecutorService executorService;
    private final Handler mainHandler;

    public ApiService(Context context) {
        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    // Interface untuk callback
    public interface ApiCallback {
        void onSuccess(String response);
        void onError(String error);
    }

    // ====================== LOGIN ======================
    public void login(String username, String password, ApiCallback callback) {
        executorService.execute(() -> {
            try {
                URL url = new URL(BASE_URL + "login.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                // Create JSON request body
                JSONObject jsonRequest = new JSONObject();
                jsonRequest.put("username", username);
                jsonRequest.put("password", password);

                // Send request
                OutputStream os = conn.getOutputStream();
                os.write(jsonRequest.toString().getBytes());
                os.flush();
                os.close();

                // Get response
                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String inputLine;
                    StringBuilder response = new StringBuilder();

                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    mainHandler.post(() -> callback.onSuccess(response.toString()));
                } else {
                    mainHandler.post(() -> callback.onError("Error: " + responseCode));
                }

                conn.disconnect();

            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    // ====================== REGISTER ======================
    public void register(String nik, String username, String password, String phone,
                         String email, String address, ApiCallback callback) {
        executorService.execute(() -> {
            try {
                URL url = new URL(BASE_URL + "register.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                // Create JSON request body
                JSONObject jsonRequest = new JSONObject();
                jsonRequest.put("nik", nik);
                jsonRequest.put("username", username);
                jsonRequest.put("password", password);
                jsonRequest.put("phone", phone);
                jsonRequest.put("email", email);
                jsonRequest.put("address", address);

                // Send request
                OutputStream os = conn.getOutputStream();
                os.write(jsonRequest.toString().getBytes());
                os.flush();
                os.close();

                // Get response
                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String inputLine;
                    StringBuilder response = new StringBuilder();

                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    mainHandler.post(() -> callback.onSuccess(response.toString()));
                } else {
                    mainHandler.post(() -> callback.onError("Error: " + responseCode));
                }

                conn.disconnect();

            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    // ====================== DASHBOARD ======================
    public void getDashboardData(int userId, ApiCallback callback) {
        executorService.execute(() -> {
            try {
                URL url = new URL(BASE_URL + "dashboard.php?user_id=" + userId);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Content-Type", "application/json");

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String inputLine;
                    StringBuilder response = new StringBuilder();

                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    mainHandler.post(() -> callback.onSuccess(response.toString()));
                } else {
                    mainHandler.post(() -> callback.onError("Error: " + responseCode));
                }

                conn.disconnect();

            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    // ====================== PROFILE ======================
    public void getUserProfile(int userId, ApiCallback callback) {
        executorService.execute(() -> {
            try {
                URL url = new URL(BASE_URL + "profile.php?user_id=" + userId);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Content-Type", "application/json");

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String inputLine;
                    StringBuilder response = new StringBuilder();

                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    mainHandler.post(() -> callback.onSuccess(response.toString()));
                } else {
                    mainHandler.post(() -> callback.onError("Error: " + responseCode));
                }

                conn.disconnect();

            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    // ====================== UPDATE PROFILE ======================
    public void updateProfile(int userId, String phone, String email, String address, ApiCallback callback) {
        executorService.execute(() -> {
            try {
                URL url = new URL(BASE_URL + "update_profile.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject jsonRequest = new JSONObject();
                jsonRequest.put("user_id", userId);
                jsonRequest.put("phone", phone);
                jsonRequest.put("email", email);
                jsonRequest.put("address", address);

                OutputStream os = conn.getOutputStream();
                os.write(jsonRequest.toString().getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String inputLine;
                    StringBuilder response = new StringBuilder();

                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    mainHandler.post(() -> callback.onSuccess(response.toString()));
                } else {
                    mainHandler.post(() -> callback.onError("Error: " + responseCode));
                }

                conn.disconnect();

            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    // ====================== BARANG LIST ======================
    public void getBarangList(int userId, ApiCallback callback) {
        String url = BASE_URL + "data_barang.php?user_id=" + userId;
        makeGetRequest(url, callback);
    }
    public void getKategoriList(int userId, ApiCallback callback) {
        String url = BASE_URL + "get_kategori.php?user_id=" + userId;
        makeGetRequest(url, callback);
    }

    // Ambil daftar transaksi dari server
    public void getTransaksiList(int userId, ApiCallback callback) {
        String url = BASE_URL + "get_transaksi.php?user_id=" + userId;
        makeGetRequest(url, callback);
    }

    // Ambil laporan transaksi
    public void getLaporan(int userId, String startDate, String endDate, ApiCallback callback) {
        String url = BASE_URL + "get_laporan.php?user_id=" + userId;

        if (startDate != null && endDate != null) {
            url += "&start_date=" + startDate + "&end_date=" + endDate;
        }

        makeGetRequest(url, callback);
    }

    // ====================== GENERIC GET REQUEST ======================
    public void makeGetRequest(String urlString, ApiCallback callback) {
        executorService.execute(() -> {
            try {
                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Content-Type", "application/json");

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String inputLine;
                    StringBuilder response = new StringBuilder();

                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    mainHandler.post(() -> callback.onSuccess(response.toString()));
                } else {
                    mainHandler.post(() -> callback.onError("Error: " + responseCode));
                }

                conn.disconnect();

            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }
}
