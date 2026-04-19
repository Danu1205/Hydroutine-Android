package com.danush.hydroutine;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

public class NotificationHelper {

    // ---------------------------------------------------------
    // SCHEDULE HOURLY REMINDERS
    // ---------------------------------------------------------
    public static void scheduleHourlyReminders(Context context) {

        long interval = 60 * 60 * 1000;  // 1 hour

        long startTime = System.currentTimeMillis() + 5000; // start after 5 seconds

        Intent intent = new Intent(context, HourlyReminderReceiver.class);

        PendingIntent pi = PendingIntent.getBroadcast(
                context,
                600,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        if (alarmManager != null) {
            alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    startTime,
                    interval,
                    pi
            );
        }
    }

    // ---------------------------------------------------------
    // CANCEL HOURLY REMINDERS
    // ---------------------------------------------------------
    public static void cancelHourlyReminders(Context context) {

        Intent intent = new Intent(context, HourlyReminderReceiver.class);

        PendingIntent pi = PendingIntent.getBroadcast(
                context,
                600,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        if (alarmManager != null) {
            alarmManager.cancel(pi);
        }
    }
}
