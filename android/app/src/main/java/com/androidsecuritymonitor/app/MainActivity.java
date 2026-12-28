package com.androidsecuritymonitor.app;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.pm.PackageManager;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationManager;
import android.location.LocationListener;
import android.widget.*;
import android.graphics.Color;
import java.util.Date;

public class MainActivity extends Activity {

    TextView status;
    LocationManager manager;
    LocationListener listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs =
            getSharedPreferences("security", MODE_PRIVATE);

        int launches = prefs.getInt("launches", 0) + 1;
        prefs.edit().putInt("launches", launches).apply();

        boolean boot = prefs.getBoolean("boot_detected", false);
        long bootTime = prefs.getLong("boot_time", 0);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 40, 25, 25);
        layout.setBackgroundColor(Color.rgb(15, 23, 42));

        TextView title = new TextView(this);
        title.setText("Android Security Monitor");
        title.setTextSize(24);
        title.setTextColor(Color.WHITE);

        status = new TextView(this);
        status.setTextSize(18);
        status.setTextColor(Color.rgb(134, 239, 172));

        status.setText(
            "\nSecurity Dashboard\n\nApp status: Active\n\n" +
            "App launches: " + launches +
            "\n\nRestart detection: " +
            (boot ? new Date(bootTime).toString() : "No boot recorded") +
            "\n\nLocation: Ready to check"
        );

        Button button = new Button(this);
        button.setText("Check My Location");
        button.setOnClickListener(v -> checkLocation());

        layout.addView(title);
        layout.addView(status);
        layout.addView(button);

        setContentView(layout);
    }

    private void checkLocation() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            }, 100);
            return;
        }

        manager = (LocationManager) getSystemService(LOCATION_SERVICE);

        try {
            String provider = manager.isProviderEnabled(
                LocationManager.GPS_PROVIDER)
                ? LocationManager.GPS_PROVIDER
                : LocationManager.NETWORK_PROVIDER;

            status.setText(status.getText() + "\n\nGetting location...");

            listener = new LocationListener() {
                @Override
                public void onLocationChanged(Location location) {
                    status.setText(
                        "Location received:\nLatitude: " +
                        location.getLatitude() +
                        "\nLongitude: " + location.getLongitude()
                    );
                    manager.removeUpdates(this);
                }
            };

            manager.requestLocationUpdates(provider, 1000, 0, listener);

        } catch (SecurityException e) {
            status.setText("Location permission required.");
        }
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 100 && results.length > 0) {
            checkLocation();
        }
    }
}
