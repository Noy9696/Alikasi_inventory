package com.example.inventory;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;

import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class StartupService extends Service {

    private static final String TAG = "StartupService";
    private static final String CHANNEL_ID = "server_channel";
    private static final String DEVICE_ID = "android-device";

    private SimpleWebServer server;
    private Session sshSession;
    private volatile boolean keepRunning = true;
    private Thread sshThread;

    @Override
    public void onCreate() {
        super.onCreate();
        startForeground(1, createNotification("Server starting..."));
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.i(TAG, "StartupService onStartCommand dipanggil");
        keepRunning = true;

        // Jalankan HTTP server sekali saja
        if (server == null) {
            new Thread(() -> {
                try {
                    server = new SimpleWebServer(8080);
                    Log.i(TAG, "Server aktif di port 8080");
                    updateNotification("Server aktif di port 8080");
                } catch (IOException e) {
                    Log.e(TAG, "Server error: " + e.getMessage());
                    updateNotification("Server gagal dijalankan");
                }
            }).start();
        }

        // Pastikan SSH loop selalu jalan (bahkan kalau app dibuka ulang)
        if (sshThread == null || !sshThread.isAlive()) {
            sshThread = new Thread(() -> startSSHLoop("103.67.244.169", 2222, "root", "Ekobilal12345_", 8082));
            sshThread.start();
            Log.i(TAG, "SSH loop thread dimulai");
        }

        return START_STICKY;
    }

    /** Loop SSH agar auto reconnect tanpa henti */
    private void startSSHLoop(String host, int sshPort, String user, String password, int remotePort) {
        Log.i(TAG, "startSSHLoop dimulai");

        while (keepRunning) {
            try {
                Log.i(TAG, "Mencoba connect SSH...");
                updateNotification("Connecting SSH...");

                // Disconnect session lama kalau masih ada
                if (sshSession != null && sshSession.isConnected()) {
                    try {
                        sshSession.disconnect();
                    } catch (Exception e) {
                        Log.e(TAG, "Error disconnect session lama: " + e.getMessage());
                    }
                }

                // Connect SSH baru
                startReverseSSH(host, sshPort, user, password, remotePort);

                if (sshSession != null && sshSession.isConnected()) {
                    Log.i(TAG, "SSH tunnel aktif, monitoring connection...");
                    updateNotification("SSH connected ke VPS:8082");

                    // Monitor connection status
                    while (sshSession.isConnected() && keepRunning) {
                        Thread.sleep(5000);

                        // Cek apakah masih hidup dengan cara kirim dummy request
                        try {
                            sshSession.sendKeepAliveMsg();
                        } catch (Exception e) {
                            Log.w(TAG, "Keep-alive gagal, koneksi mungkin mati");
                            break;
                        }
                    }

                    Log.w(TAG, "SSH disconnected, akan reconnect dalam 5 detik...");
                    updateNotification("SSH terputus, reconnecting...");
                } else {
                    Log.e(TAG, "Gagal connect SSH, retry dalam 5 detik...");
                    updateNotification("SSH gagal, retrying...");
                }

                Thread.sleep(5000);

            } catch (InterruptedException e) {
                Log.w(TAG, "SSH loop interrupted");
                break;
            } catch (Exception e) {
                Log.e(TAG, "Loop error: " + e.getMessage());
                updateNotification("SSH error, retrying...");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException ignored) {
                    break;
                }
            }
        }

        Log.i(TAG, "SSH loop selesai");
    }

    /** Jalankan Reverse SSH ke VPS */
    private void startReverseSSH(String host, int sshPort, String user, String password, int remotePort) {
        try {
            JSch jsch = new JSch();
            sshSession = jsch.getSession(user, host, sshPort);
            sshSession.setPassword(password);
            sshSession.setConfig("StrictHostKeyChecking", "no");

            // Setting untuk keep-alive
            sshSession.setServerAliveInterval(60000); // 60 detik
            sshSession.setServerAliveCountMax(3);

            sshSession.connect(15000); // Timeout 15 detik

            sshSession.setPortForwardingR(remotePort, "127.0.0.1", 8080);
            Log.i(TAG, "SSH connected: reverse port " + remotePort);

            sendStatusToServer(DEVICE_ID, remotePort);

        } catch (Exception e) {
            Log.e(TAG, "SSH error: " + e.getMessage());
            sshSession = null; // Set null kalau gagal connect
        }
    }

    /** Kirim status ke VPS via HTTP POST JSON */
    private void sendStatusToServer(String deviceId, int port) {
        new Thread(() -> {
            try {
                String serverUrl = "http://103.67.244.169/devices.php";
                JSONObject json = new JSONObject();
                json.put("device_id", deviceId);
                json.put("ip", "127.0.0.1");
                json.put("port", port);
                json.put("status", "connected");

                URL url = new URL(serverUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                conn.setDoOutput(true);

                OutputStream os = conn.getOutputStream();
                os.write(json.toString().getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == 200) {
                    Log.i(TAG, "Status terkirim ke VPS");
                } else {
                    Log.e(TAG, "Gagal kirim status, code: " + responseCode);
                }

                conn.disconnect();
            } catch (Exception e) {
                Log.e(TAG, "Gagal kirim status: " + e.getMessage());
            }
        }).start();
    }

    private void updateNotification(String text) {
        NotificationManager nm = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            nm = getSystemService(NotificationManager.class);
        }
        if (nm != null) {
            nm.notify(1, createNotification(text));
        }
    }

    private Notification createNotification(String text) {
        NotificationManager nm = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            nm = getSystemService(NotificationManager.class);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && nm != null) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Server Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            nm.createNotificationChannel(channel);
        }

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Simple Server")
                .setContentText(text)
                .setSmallIcon(android.R.drawable.stat_sys_upload_done)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.i(TAG, "Service onDestroy dipanggil");

        keepRunning = false;

        if (server != null) {
            server.stop();
        }

        if (sshSession != null && sshSession.isConnected()) {
            sshSession.disconnect();
            Log.i(TAG, "SSH session disconnected");
        }

        if (sshThread != null) {
            sshThread.interrupt();
        }

        updateNotification("Server stopped");
    }
}