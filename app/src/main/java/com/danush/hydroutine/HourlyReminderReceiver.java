package com.danush.hydroutine;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;

import androidx.core.app.NotificationCompat;

public class HourlyReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "hydroutine_hourly_channel";

    @Override
    public void onReceive(Context context, Intent intent) {

        SharedPreferences prefs =
                context.getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);

        int target = prefs.getInt("daily_target_ml", 2000);
        int today = prefs.getInt("today_intake_ml", 0);

        int percent = Math.min(100, (int) ((today * 100f) / Math.max(1, target)));

        String title = "💧 Time to Hydrate!";
        String text;

        if (percent >= 100) {
            text = "🎉 Goal reached! Keep sipping water to stay healthy.";
        } else if (percent <= 30) {
            text = "🚨 You're at only " + percent + "% today! Drink some water.";
        } else if (percent <= 70) {
            text = "💧 You're at " + percent + "% of your daily goal.";
        } else {
            text = "👍 Almost there! " + percent + "% complete. Keep drinking.";
        }

        createChannel(context);

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pi = PendingIntent.getActivity(
                context,
                300,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setColor(Color.parseColor("#1E88E5"))
                .setAutoCancel(true)
                .setContentIntent(pi)
                .setVibrate(new long[]{0, 200, 120, 200});

        NotificationManager nm =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (nm != null) {
            nm.notify((int) System.currentTimeMillis(), builder.build());
        }

        // Play water sound if enabled
        if (prefs.getBoolean("sound_enabled", true)) {
            SoundHelper.playNotificationSound(context);
        }
    }

    // ---------------------------------------------------------
    // CREATE NOTIFICATION CHANNEL
    // ---------------------------------------------------------
    private void createChannel(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Hourly Hydration Reminder",
                            NotificationManager.IMPORTANCE_HIGH
                    );

            channel.setDescription("Reminds you every hour to drink water");
            channel.enableLights(true);
            channel.setLightColor(Color.BLUE);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 200, 120, 200});

            NotificationManager nm =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

            if (nm != null) nm.createNotificationChannel(channel);
        }
    }
}
