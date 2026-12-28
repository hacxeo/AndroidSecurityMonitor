package com.androidsecuritymonitor.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.graphics.Color;
import android.view.Gravity;
import java.text.DateFormat;
import java.util.Date;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs =
            getSharedPreferences("security", MODE_PRIVATE);

        int launches = prefs.getInt("launches", 0) + 1;
        prefs.edit().putInt("launches", launches).apply();

        boolean bootDetected = prefs.getBoolean("boot_detected", false);
        long bootTime = prefs.getLong("boot_time", 0);

        String restartStatus = bootDetected
            ? "Boot detected: " +
              DateFormat.getDateTimeInstance().format(new Date(bootTime))
            : "No restart event recorded yet";

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 50, 30, 30);
        layout.setBackgroundColor(Color.rgb(15, 23, 42));

        TextView title = new TextView(this);
        title.setText("Android Security Monitor");
        title.setTextSize(25);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        TextView status = new TextView(this);
        status.setText(
            "\nSecurity Dashboard\n\n" +
            "App status: Active\n\n" +
            "App launches: " + launches +
            "\n\nRestart detection:\n" + restartStatus +
            "\n\nLocation: Not configured yet" +
            "\n\nCamera: Not active"
        );
        status.setTextSize(18);
        status.setTextColor(Color.rgb(134, 239, 172));

        layout.addView(title);
        layout.addView(status);
        setContentView(layout);
    }
}
