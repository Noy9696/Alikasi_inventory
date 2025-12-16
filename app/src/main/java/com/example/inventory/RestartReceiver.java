package com.example.inventory;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class RestartReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.i("RestartReceiver", "Restarting ServerService...");

        Intent serviceIntent = new Intent(context, ServerService.class);
        try {
            context.startForegroundService(serviceIntent);
        } catch (Exception e) {
            Log.e("RestartReceiver", "Gagal restart service: " + e.getMessage());
        }
    }
}
