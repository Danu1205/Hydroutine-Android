package com.danush.hydroutine;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;

public class HydroutineApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // ---------------------------------------------------------
        // 1. Initialize Firebase
        // ---------------------------------------------------------
        FirebaseApp.initializeApp(this);

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true) // enable offline mode
                .build();

        firestore.setFirestoreSettings(settings);

        // ---------------------------------------------------------
        // 2. Create main notification channels
        // ---------------------------------------------------------
        createMainNotificationChannels();

        // ---------------------------------------------------------
        // 3. Auto-setup geofencing environment
        // ---------------------------------------------------------
        try {
            new GeofenceManager(this).setupDefaultGeofences();
        } catch (Exception ignored) {
            // Avoid crash during first launch
        }
    }

    // ---------------------------------------------------------
    // Create all major Notification Channels (Android 8+)
    // ---------------------------------------------------------
    private void createMainNotificationChannels() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationManager nm =
                    (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

            if (nm == null) return;

            // DAILY reminder
            NotificationChannel daily = new NotificationChannel(
                    "hydroutine_daily_channel",
                    "Hydroutine Daily Reminder",
                    NotificationManager.IMPORTANCE_HIGH
            );
            daily.setDescription("Daily hydration notification");

            // HOURLY reminder
            NotificationChannel hourly = new NotificationChannel(
                    "hydroutine_hourly_channel",
                    "Hydroutine Hourly Reminder",
                    NotificationManager.IMPORTANCE_HIGH
            );
            hourly.setDescription("Hourly hydration notification");

            // GEOFENCE alerts
            NotificationChannel geofence = new NotificationChannel(
                    "hydroutine_geofence_channel",
                    "Hydroutine Geofence Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            geofence.setDescription("Arrived/Left location notifications");

            nm.createNotificationChannel(daily);
            nm.createNotificationChannel(hourly);
            nm.createNotificationChannel(geofence);
        }
    }
}
