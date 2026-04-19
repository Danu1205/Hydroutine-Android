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
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingEvent;

import java.util.List;

public class GeofenceBroadcastReceiver extends BroadcastReceiver {

    private static final String TAG = "HydroutineGeofence";
    private static final String CHANNEL_ID = "hydroutine_geofence_channel";

    @Override
    public void onReceive(Context context, Intent intent) {

        GeofencingEvent event = GeofencingEvent.fromIntent(intent);
        if (event == null) {
            Log.e(TAG, "Geofence event is null");
            return;
        }

        if (event.hasError()) {
            Log.e(TAG, "Geofence error: " + event.getErrorCode());
            return;
        }

        int transition = event.getGeofenceTransition();
        List<Geofence> geofences = event.getTriggeringGeofences();

        if (geofences == null || geofences.isEmpty()) {
            Log.e(TAG, "No geofences triggered");
            return;
        }

        for (Geofence g : geofences) {

            String id = g.getRequestId();   // Example: "hydroutine_geofence_home"

            // Remove prefix
            String locationName = id.replace("hydroutine_geofence_", "");
            locationName = locationName.substring(0, 1).toUpperCase() + locationName.substring(1);

            if (transition == Geofence.GEOFENCE_TRANSITION_ENTER) {
                sendNotification(
                        context,
                        "🏠 Arrived at " + locationName,
                        "You're now at " + locationName + ". Stay hydrated! 💧"
                );

            } else if (transition == Geofence.GEOFENCE_TRANSITION_EXIT) {
                sendNotification(
                        context,
                        "🚶 Leaving " + locationName,
                        "Don't forget to carry your water bottle! 💧"
                );
            }
        }

        // Sync to Firebase silently
        new FirebaseHelper(context).syncToFirebase();
    }


    // ---------------------------------------------------------
    // SEND NOTIFICATION
    // ---------------------------------------------------------
    private void sendNotification(Context context, String title, String message) {

        createChannel(context);

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pi = PendingIntent.getActivity(
                context,
                (int) System.currentTimeMillis(),
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle(title)
                        .setContentText(message)
                        .setAutoCancel(true)
                        .setContentIntent(pi)
                        .setColor(Color.parseColor("#1E88E5"))
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setVibrate(new long[]{0, 200, 150, 200});

        NotificationManager nm =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (nm != null) {
            nm.notify((int) System.currentTimeMillis(), builder.build());
        }

        // Play water sound
        SharedPreferences prefs =
                context.getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);

        if (prefs.getBoolean("sound_enabled", true)) {
            SoundHelper.playNotificationSound(context);
        }
    }


    // ---------------------------------------------------------
    // CREATE CHANNEL
    // ---------------------------------------------------------
    private void createChannel(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Hydroutine Location Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("Notifications for geofence entry and exit");
            channel.enableVibration(true);
            channel.enableLights(true);
            channel.setLightColor(Color.BLUE);
            channel.setVibrationPattern(new long[]{0, 200, 150, 200});

            NotificationManager nm =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

            if (nm != null) nm.createNotificationChannel(channel);
        }
    }
}
