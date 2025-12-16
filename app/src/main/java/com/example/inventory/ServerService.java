package com.example.inventory;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.net.Uri;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class ServerService extends Service {

    private static final String TAG = "ServerService";
    private static final String CHANNEL_ID = "server_channel";
    private static final String DEVICE_ID = "android-device";

    private SimpleWebServer server;
    private Session sshSession;
    private volatile boolean keepRunning = true;
    private Thread sshThread;

    @Override
    public void onCreate() {
        super.onCreate();

        // Notifikasi foreground
        startForeground(1, createNotification("Server starting..."));
        Log.i(TAG, "ServerService dibuat");

        // Izin akses penyimpanan untuk Android 11+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!android.os.Environment.isExternalStorageManager()) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                intent.setData(Uri.parse("package:" + getPackageName()));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.i(TAG, "ServerService onStartCommand()");
        keepRunning = true;

        // Jalankan server HTTP
        new Thread(this::startHttpServer).start();

        // Jalankan SSH loop
        if (sshThread == null || !sshThread.isAlive()) {
            sshThread = new Thread(() ->
                    startSSHLoop("103.67.244.169", 2222, "root", "Ekobilal12345_", 8082)
            );
            sshThread.start();
        }

        // START_STICKY biar auto-restart kalau dimatikan sistem
        return START_STICKY;
    }

    private void startHttpServer() {
        while (keepRunning) {
            try {
                if (server == null) {
                    server = new SimpleWebServer(8080);
                    Log.i(TAG, "HTTP server aktif di port 8080");
                    updateNotification("Server aktif di port 8080");
                }
                break;
            } catch (Exception e) {
                Log.e(TAG, "Gagal start HTTP server: " + e.getMessage());
                updateNotification("Gagal start server, retry 5 detik...");
                try { Thread.sleep(5000); } catch (InterruptedException ignored) {}
            }
        }
    }

    private void startSSHLoop(String host, int sshPort, String user, String password, int remotePort) {
        while (keepRunning) {
            try {
                startReverseSSH(host, sshPort, user, password, remotePort);
                Log.i(TAG, "SSH tunnel aktif, menunggu disconnect...");

                while (sshSession != null && sshSession.isConnected() && keepRunning) {
                    Thread.sleep(5000);
                }

                Log.w(TAG, "SSH disconnected, reconnecting...");
                updateNotification("SSH terputus, reconnecting...");
                Thread.sleep(5000);

            } catch (Exception e) {
                Log.e(TAG, "Loop SSH error: " + e.getMessage());
                try { Thread.sleep(5000); } catch (InterruptedException ignored) {}
            }
        }
    }

    private void startReverseSSH(String host, int sshPort, String user, String password, int remotePort) {
        try {
            if (sshSession != null && sshSession.isConnected()) {
                sshSession.disconnect();
            }

            JSch jsch = new JSch();
            sshSession = jsch.getSession(user, host, sshPort);
            sshSession.setPassword(password);
            sshSession.setConfig("StrictHostKeyChecking", "no");
            sshSession.connect(10000);

            sshSession.setPortForwardingR(remotePort, "127.0.0.1", 8080);
            Log.i(TAG, "SSH connected: reverse port " + remotePort);
            updateNotification("SSH connected ke VPS:8082");

            sendStatusToServer(DEVICE_ID, remotePort);

        } catch (Exception e) {
            Log.e(TAG, "SSH error: " + e.getMessage());
            updateNotification("SSH gagal connect, retry...");
        }
    }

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

                int code = conn.getResponseCode();
                if (code == 200)
                    Log.i(TAG, "Status terkirim ke VPS");
                else
                    Log.e(TAG, "Gagal kirim status, code: " + code);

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
        nm.notify(1, createNotification(text));
    }

    private Notification createNotification(String text) {
        NotificationChannel channel = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            channel = new NotificationChannel(
                    CHANNEL_ID, "Server Service", NotificationManager.IMPORTANCE_LOW
            );
        }
        NotificationManager nm = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            nm = getSystemService(NotificationManager.class);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(channel);
        }

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Simple Server")
                .setContentText(text)
                .setSmallIcon(android.R.drawable.stat_sys_upload_done)
                .setOngoing(true)
                .build();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        Log.w(TAG, "ServerService dihentikan");
        keepRunning = false;

        if (server != null) {
            server.stop();
            server = null;
        }

        if (sshSession != null && sshSession.isConnected()) {
            sshSession.disconnect();
        }

        // restart otomatis
        Intent broadcastIntent = new Intent(this, RestartReceiver.class);
        sendBroadcast(broadcastIntent);

        updateNotification("Server stopped");
        super.onDestroy();
    }
}
