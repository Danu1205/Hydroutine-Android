package com.danush.hydroutine;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

public class NotificationScheduler {
    private static final String TAG = "NotificationScheduler";
    private static final String PERIODIC_WORK_NAME = "periodic_water_reminder";

    public static void schedulePeriodicNotifications(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);
            boolean notificationsEnabled = prefs.getBoolean("notifications_enabled", true);
            
            if (!notificationsEnabled) {
                cancelPeriodicNotifications(context);
                return;
            }

            // Get notification interval (default 1 minute for frequent reminders)
            int intervalMinutes = prefs.getInt("notification_interval_minutes", 1);
            
            // Always use AlarmManager for intervals less than 15 minutes (WorkManager minimum)
            // For 1 minute intervals, AlarmManager is more reliable
            if (intervalMinutes < 15) {
                scheduleAlarmManagerNotifications(context, prefs);
                Log.d(TAG, "AlarmManager notifications scheduled for every " + intervalMinutes + " minutes");
                return; // Don't use WorkManager for short intervals
            }
            
            // Use WorkManager for intervals 15 minutes or longer
            int workManagerInterval = intervalMinutes;
            if (workManagerInterval < 15) {
                workManagerInterval = 15; // WorkManager minimum is 15 minutes
            }

            Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .setRequiresBatteryNotLow(false)
                .setRequiresCharging(false)
                .setRequiresDeviceIdle(false)
                .build();

            PeriodicWorkRequest periodicWork = new PeriodicWorkRequest.Builder(
                PeriodicNotificationWorker.class,
                workManagerInterval,
                TimeUnit.MINUTES
            )
            .setConstraints(constraints)
            .addTag("water_reminder")
            .build();

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.REPLACE,
                periodicWork
            );

            Log.d(TAG, "WorkManager notifications scheduled for every " + workManagerInterval + " minutes");
        } catch (Exception e) {
            Log.e(TAG, "Error scheduling periodic notifications", e);
        }
    }

    public static void cancelPeriodicNotifications(Context context) {
        try {
            WorkManager.getInstance(context).cancelUniqueWork(PERIODIC_WORK_NAME);
            Log.d(TAG, "Periodic notifications cancelled");
        } catch (Exception e) {
            Log.e(TAG, "Error cancelling periodic notifications", e);
        }
    }

    public static void updateNotificationInterval(Context context, int minutes) {
        SharedPreferences prefs = context.getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);
        prefs.edit().putInt("notification_interval_minutes", minutes).apply();
        schedulePeriodicNotifications(context);
    }

    public static void scheduleAlarmManagerNotifications(Context context, SharedPreferences prefs) {
        try {
            int intervalMinutes = prefs.getInt("notification_interval_minutes", 1);
            
            // Ensure minimum 1 minute
            if (intervalMinutes < 1) {
                intervalMinutes = 1;
            }
            
            // Use AlarmManager for all intervals (more reliable for frequent notifications)
            android.app.AlarmManager alarmManager = (android.app.AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            android.content.Intent intent = new android.content.Intent(context, PeriodicNotificationReceiver.class);
            android.app.PendingIntent pendingIntent = android.app.PendingIntent.getBroadcast(
                context, 
                100, 
                intent, 
                android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE
            );
            
            if (alarmManager != null) {
                alarmManager.cancel(pendingIntent);
                long intervalMs = intervalMinutes * 60L * 1000L;
                long firstTrigger = System.currentTimeMillis() + intervalMs;
                
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        android.app.AlarmManager.RTC_WAKEUP, 
                        firstTrigger, 
                        pendingIntent
                    );
                } else {
                    alarmManager.setRepeating(
                        android.app.AlarmManager.RTC_WAKEUP, 
                        firstTrigger, 
                        intervalMs, 
                        pendingIntent
                    );
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error scheduling AlarmManager notifications", e);
        }
    }
}

