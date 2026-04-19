package com.danush.hydroutine;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.Calendar;

public class ReminderScheduler {

    private static final int DAILY_REQUEST_CODE = 999;

    // -------------------------------------------------------------
    // SCHEDULE DAILY REMINDER (uses wake-up time from user settings)
    // -------------------------------------------------------------
    public static void schedule(Context context) {

        SharedPreferences prefs =
                context.getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);

        // Default 08:00 AM if user hasn't set wake time
        String wake = prefs.getString("wake_time", "08:00");

        int hour = Integer.parseInt(wake.split(":")[0]);
        int minute = Integer.parseInt(wake.split(":")[1]);

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        // If the time has already passed today, schedule for tomorrow
        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        Intent intent = new Intent(context, ReminderReceiver.class);

        PendingIntent pi = PendingIntent.getBroadcast(
                context,
                DAILY_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (alarmManager != null) {
            alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    AlarmManager.INTERVAL_DAY,
                    pi
            );
        }
    }

    // -------------------------------------------------------------
    // CANCEL DAILY REMINDER
    // -------------------------------------------------------------
    public static void cancel(Context context) {

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        Intent intent = new Intent(context, ReminderReceiver.class);

        PendingIntent pi = PendingIntent.getBroadcast(
                context,
                DAILY_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (alarmManager != null) {
            alarmManager.cancel(pi);
        }
    }
}
