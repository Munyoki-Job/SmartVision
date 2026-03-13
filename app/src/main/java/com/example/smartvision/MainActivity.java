package com.example.smartvision;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import android.graphics.Color;
import android.widget.Button;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.appcompat.app.AppCompatActivity;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.smartvision.data.DatabaseHelper;
import com.example.smartvision.engine.DecisionEngine;
import com.example.smartvision.model.DecisionResult;
import com.example.smartvision.model.SensorData;
import com.example.smartvision.model.UserPreferences;
import com.example.smartvision.sensor.SensorController;
import com.example.smartvision.system.AndroidSystemServiceAdapter;

public class MainActivity extends AppCompatActivity {
    private static final int REQ_POST_NOTIFICATIONS = 1001;
    private SensorController sensorController;
    private DecisionEngine decisionEngine;
    private DatabaseHelper dbHelper;
    private AndroidSystemServiceAdapter systemAdapter;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView statusText;
    private TextView recommendationText;
    private TextView healthStatusText;
    private TextView logHistoryText;
    private Button startButton;
    private Button stopButton;

    // Demo screen time counter (we will replace with real UsageStats later)
    private int screenTimeMinutes = 0;

    private final Runnable loopTask = new Runnable() {
        @Override
        public void run() {

            // 1) Load preferences
            UserPreferences prefs = dbHelper.getPreferences();
            if (prefs == null) {
                prefs = new UserPreferences();
            }

            // 2) Collect sensor snapshot
            SensorData data = sensorController.collectSensorData(screenTimeMinutes);

            // 3) Analyze
            DecisionResult result = decisionEngine.analyze(data, prefs);
            dbHelper.insertSensorLog(
                    data.getAmbientLight(),
                    data.getProximity(),
                    data.getScreenTimeMinutes(),
                    data.getTimestamp()
            );

            dbHelper.insertAnalyticsResult(
                    result.getEyeStrainScore(),
                    result.getRecommendedBrightness(),
                    result.isSendBreakReminder(),
                    result.getAlertMessage(),
                    System.currentTimeMillis()
            );
            updateLogHistory();
            // 4) Apply actions
            if (result.getRecommendedBrightness() > 0) {
                systemAdapter.applyBrightness(MainActivity.this, result.getRecommendedBrightness());
            }

            if (result.isSendBreakReminder()) {
                systemAdapter.sendNotification(
                        MainActivity.this,
                        "SmartVision Reminder",
                        result.getAlertMessage()
                );
            }

            // 5) Update UI
            statusText.setText(
                    "Ambient Light: " + data.getAmbientLight() + " lux\n" +
                            "Proximity: " + data.getProximity() + "\n" +
                            "Screen Time: " + screenTimeMinutes + " min\n" +
                            "Strain Score: " + result.getEyeStrainScore()
            );
            recommendationText.setText(
                    "Recommended Brightness: " + result.getRecommendedBrightness() +
                            "\nBreak Reminder: " + (result.isSendBreakReminder() ? "YES" : "NO")
            );
            if (result.getEyeStrainScore() >= 2) {
                recommendationText.setTextColor(Color.RED);
            } else {
                recommendationText.setTextColor(Color.GREEN);
            }
            if (result.getEyeStrainScore() >= 2) {
                healthStatusText.setText("Status: HIGH EYE STRAIN");
                healthStatusText.setTextColor(Color.RED);
            } else {
                healthStatusText.setText("Status: SAFE");
                healthStatusText.setTextColor(Color.GREEN);
            }

            // Increase demo screen time
            screenTimeMinutes++;

            // Repeat every 10 seconds (demo)
            handler.postDelayed(this, 10_000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        requestNotificationPermissionIfNeeded();

        statusText = findViewById(R.id.statusText);
        recommendationText = findViewById(R.id.recommendationText);
        healthStatusText = findViewById(R.id.healthStatusText);
        logHistoryText = findViewById(R.id.logHistoryText);
        startButton = findViewById(R.id.startButton);
        stopButton = findViewById(R.id.stopButton);
        sensorController = new SensorController(this);
        decisionEngine = new DecisionEngine();
        dbHelper = new DatabaseHelper(this);
        systemAdapter = new AndroidSystemServiceAdapter(this);
        startButton.setOnClickListener(v -> {
            sensorController.start();
            handler.post(loopTask);
        });

        stopButton.setOnClickListener(v -> {
            sensorController.stop();
            handler.removeCallbacks(loopTask);
        });

        sensorController = new SensorController(this);
        decisionEngine = new DecisionEngine();
        dbHelper = new DatabaseHelper(this);
        systemAdapter = new AndroidSystemServiceAdapter(this);

        // Save default prefs once (only if none exist)
        UserPreferences prefs = dbHelper.getPreferences();
        if (prefs == null) {
            dbHelper.savePreferences(new UserPreferences());
        }
    }
    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQ_POST_NOTIFICATIONS
                );
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorController.stop();
        handler.removeCallbacks(loopTask);
    }
    private void updateLogHistory() {

        StringBuilder logText = new StringBuilder("Recent Logs:\n");

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT ambient_light, proximity, screen_time_min FROM SensorLog ORDER BY log_id DESC LIMIT 5",
                null
        );

        while (cursor.moveToNext()) {

            float light = cursor.getFloat(0);
            float proximity = cursor.getFloat(1);
            int screenTime = cursor.getInt(2);

            logText.append("Light: ")
                    .append(light)
                    .append(" | Proximity: ")
                    .append(proximity)
                    .append(" | Screen: ")
                    .append(screenTime)
                    .append("\n");
        }

        cursor.close();

        logHistoryText.setText(logText.toString());
    }
}