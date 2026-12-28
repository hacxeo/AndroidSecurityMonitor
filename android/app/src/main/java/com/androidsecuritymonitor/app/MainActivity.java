package com.androidsecuritymonitor.app;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.pm.PackageManager;
import android.location.*;
import android.widget.*;
import android.graphics.Color;
import android.text.InputType;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;
import java.io.InputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    TextView status;
    EditText apiKey;
    LocationManager manager;
    ExecutorService executor = Executors.newSingleThreadExecutor();

    final String SERVER =
        "http://192.168.1.6:5000/api/location";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 40, 25, 25);
        layout.setBackgroundColor(Color.rgb(15, 23, 42));

        TextView title = new TextView(this);
        title.setText("Android Security Monitor");
        title.setTextSize(24);
        title.setTextColor(Color.WHITE);

        status = new TextView(this);
        status.setTextColor(Color.rgb(134, 239, 172));
        status.setTextSize(18);
        status.setText("Security Dashboard Ready");

        apiKey = new EditText(this);
        apiKey.setHint("Enter your API Key");
        apiKey.setSingleLine(true);
        apiKey.setInputType(
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        );
        apiKey.setTextColor(Color.WHITE);
        apiKey.setHintTextColor(Color.GRAY);

        Button sendButton = new Button(this);
        sendButton.setText("CHECK & SEND MY LOCATION");
        sendButton.setOnClickListener(v -> checkLocation());

        layout.addView(title);
        layout.addView(status);
        layout.addView(apiKey);
        layout.addView(sendButton);

        setContentView(layout);

        manager = (LocationManager)
            getSystemService(LOCATION_SERVICE);
    }

    private void checkLocation() {

        if (checkSelfPermission(
            Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(
            Manifest.permission.ACCESS_COARSE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            }, 100);
            return;
        }

        String key = apiKey.getText().toString().trim();

        if (key.isEmpty()) {
            status.setText("Please enter your API Key.");
            return;
        }

        try {
            String provider = manager.isProviderEnabled(
                LocationManager.GPS_PROVIDER)
                ? LocationManager.GPS_PROVIDER
                : LocationManager.NETWORK_PROVIDER;

            status.setText("Getting GPS location...");

            LocationListener listener =
                new LocationListener() {
                    @Override
                    public void onLocationChanged(Location location) {
                        manager.removeUpdates(this);

                        status.setText(
                            "Location received:\nLatitude: " +
                            location.getLatitude() +
                            "\nLongitude: " +
                            location.getLongitude() +
                            "\nSending to server..."
                        );

                        sendLocation(
                            location.getLatitude(),
                            location.getLongitude(),
                            key
                        );
                    }
                };

            manager.requestLocationUpdates(
                provider, 1000, 0, listener
            );

        } catch (SecurityException e) {
            status.setText("Location permission required.");
        } catch (Exception e) {
            status.setText("Location error: " + e.getMessage());
        }
    }

    private void sendLocation(
        double latitude,
        double longitude,
        String key
    ) {
        status.setText("Sending location to server...");

        executor.execute(() -> {
            HttpURLConnection connection = null;

            try {
                URL url = new URL(SERVER);
                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setDoOutput(true);

                connection.setRequestProperty(
                    "Content-Type", "application/json; charset=UTF-8"
                );
                connection.setRequestProperty("X-API-Key", key);

                String json = "{\"latitude\":" + latitude
                    + ",\"longitude\":" + longitude + "}";

                try (OutputStream output = connection.getOutputStream()) {
                    output.write(json.getBytes(StandardCharsets.UTF_8));
                    output.flush();
                }

                int response = connection.getResponseCode();

                InputStream stream = response >= 200 && response < 400
                    ? connection.getInputStream()
                    : connection.getErrorStream();

                StringBuilder body = new StringBuilder();

                if (stream != null) {
                    try (BufferedReader reader =
                        new BufferedReader(new InputStreamReader(stream))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            body.append(line);
                        }
                    }
                }

                String result = body.toString();
                int code = response;

                runOnUiThread(() -> {
                    if (code >= 200 && code < 300) {
                        status.setText("Location uploaded successfully!");
                    } else {
                        status.setText("Server error HTTP " + code);
                    }
                });

            } catch (Exception e) {
                String error = e.getClass().getSimpleName()
                    + ": " + e.getMessage();

                runOnUiThread(() ->
                    status.setText("Upload failed: " + error)
                );
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode,
        String[] permissions,
        int[] results
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, results
        );

        if (requestCode == 100 &&
            results.length > 0 &&
            results[0] == PackageManager.PERMISSION_GRANTED) {
            status.setText(
                "Permission granted. Press the button again."
            );
        } else if (requestCode == 100) {
            status.setText("Location permission denied.");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
