package com.androidsecuritymonitor.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            SharedPreferences prefs =
                context.getSharedPreferences("security", Context.MODE_PRIVATE);

            prefs.edit()
                .putBoolean("boot_detected", true)
                .putLong("boot_time", System.currentTimeMillis())
                .apply();
        }
    }
}
