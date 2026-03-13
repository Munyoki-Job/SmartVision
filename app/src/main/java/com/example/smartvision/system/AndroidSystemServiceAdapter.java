package com.example.smartvision.system;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.view.WindowManager;

import androidx.core.app.NotificationCompat;

import com.example.smartvision.R;

public class AndroidSystemServiceAdapter {

    private static final String CHANNEL_ID = "smartvision_channel";
    private static final String CHANNEL_NAME = "SmartVision Alerts";

    public AndroidSystemServiceAdapter(Context context) {
        createNotificationChannel(context);
    }

    // Adjust screen brightness for current Activity (0 - 255)
    public void applyBrightness(Activity activity, int level) {

        if (level < 0) level = 0;
        if (level > 255) level = 255;

        WindowManager.LayoutParams params = activity.getWindow().getAttributes();
        params.screenBrightness = level / 255f; // 0.0 - 1.0
        activity.getWindow().setAttributes(params);
    }

    // Send a break reminder / alert notification
    public void sendNotification(Context context, String title, String message) {

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_launcher_foreground)
                        .setContentTitle(title)
                        .setContentText(message)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (manager != null) {
            manager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }

    // Required for Android 8+ notifications
    private void createNotificationChannel(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );

            NotificationManager manager =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}