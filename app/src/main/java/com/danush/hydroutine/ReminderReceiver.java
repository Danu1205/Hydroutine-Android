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

public class ReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "hydroutine_daily_channel";

    @Override
    public void onReceive(Context context, Intent intent) {

        SharedPreferences prefs =
                context.getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);

        int target = prefs.getInt("daily_target_ml", 2000);

        createChannel(context);

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pi = PendingIntent.getActivity(
                context,
                100,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String title = "💧 Good Morning!";
        String msg = "Your daily goal is " + target + " ml. Stay hydrated today!";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(msg)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setColor(Color.BLUE)
                .setVibrate(new long[]{0, 200, 150, 200});

        NotificationManager nm =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (nm != null) {
            nm.notify((int) System.currentTimeMillis(), builder.build());
        }

        // Play the water sound (if enabled)
        if (prefs.getBoolean("sound_enabled", true)) {
            SoundHelper.playNotificationSound(context);
        }
    }

    // -------------------------------------------------------------
    // CREATE NOTIFICATION CHANNEL
    // -------------------------------------------------------------
    private void createChannel(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Hydroutine Daily Reminder",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("Morning reminders to drink water");
            channel.enableLights(true);
            channel.setLightColor(Color.BLUE);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 200, 150, 200});

            NotificationManager nm =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

            if (nm != null) nm.createNotificationChannel(channel);
        }
    }
}
