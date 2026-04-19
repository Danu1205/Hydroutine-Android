package com.danush.hydroutine;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        String action = intent.getAction();
        Log.d("BootReceiver", "Received: " + action);

        if (Intent.ACTION_BOOT_COMPLETED.equals(action) ||
                Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {

            // -------------------------------------------------------
            // 1. Restore daily reminders
            // -------------------------------------------------------
            ReminderScheduler.schedule(context);

            // -------------------------------------------------------
            // 2. Restore hourly reminders
            // -------------------------------------------------------
            NotificationHelper.scheduleHourlyReminders(context);

            // -------------------------------------------------------
            // 3. Restore geofences
            // -------------------------------------------------------
            new GeofenceManager(context).setupDefaultGeofences();

            // -------------------------------------------------------
            // 4. Sync Firestore (offline cache → Firebase)
            // -------------------------------------------------------
            new FirebaseHelper(context).syncToFirebase();

            Log.d("BootReceiver", "Hydroutine restored after reboot.");
        }
    }
}



