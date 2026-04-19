package com.danush.hydroutine;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.io.IOException;

public class PeriodicNotificationWorker extends Worker {
    private static final String TAG = "PeriodicNotification";
    private static final String CHANNEL_ID = "hydroutine_periodic";
    private static final int NOTIFICATION_ID = 2001;

    public PeriodicNotificationWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            Context context = getApplicationContext();
            SharedPreferences prefs = context.getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);
            
            // Check if notifications are enabled
            boolean notificationsEnabled = prefs.getBoolean("notifications_enabled", true);
            if (!notificationsEnabled) {
                return Result.success();
            }

            int target = prefs.getInt("daily_target_ml", 2000);
            int today = prefs.getInt("today_intake_ml", 0);
            int percent = Math.min(100, (int) ((today * 100f) / Math.max(1, target)));
            
            String title = "💧 Time to Hydrate!";
            String text;
            
            if (percent >= 100) {
                text = "🎉 Goal achieved! Keep hydrating throughout the day!";
            } else if (percent < 30) {
                text = "🚨 You're behind! Only " + percent + "% - Drink water now!";
            } else if (percent < 70) {
                text = "💧 Stay hydrated! You're at " + percent + "% of your goal.";
            } else {
                text = "👍 Almost there! " + percent + "% complete - Keep going!";
            }
            
            createChannel(context);
            
            Intent openIntent = new Intent(context, MainActivity.class);
            openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            PendingIntent pi = PendingIntent.getActivity(context, 0, openIntent, 
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            
            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(text)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setVibrate(new long[]{0, 300, 100, 300, 100, 300})
                .setSound(getNotificationSound(context));
            
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                nm.notify(NOTIFICATION_ID, builder.build());
                
                // Play sound if enabled
                if (prefs.getBoolean("sound_enabled", true)) {
                    playNotificationSound(context);
                }
            }
            
            return Result.success();
        } catch (Exception e) {
            Log.e(TAG, "Error in periodic notification", e);
            return Result.retry();
        }
    }

    private void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, 
                "Periodic Water Reminders", 
                NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Regular water intake reminders");
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 300, 100, 300, 100, 300});
            channel.enableLights(true);
            channel.setLightColor(android.graphics.Color.BLUE);
            channel.setShowBadge(true);
            channel.setSound(getNotificationSound(context), new AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build());
            
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.createNotificationChannel(channel);
        }
    }

    private Uri getNotificationSound(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);
        String soundUri = prefs.getString("notification_sound_uri", null);
        if (soundUri != null) {
            return Uri.parse(soundUri);
        }
        return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
    }

    private void playNotificationSound(Context context) {
        try {
            Uri soundUri = getNotificationSound(context);
            MediaPlayer mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioStreamType(AudioManager.STREAM_NOTIFICATION);
            mediaPlayer.setDataSource(context, soundUri);
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build());
            mediaPlayer.prepare();
            mediaPlayer.start();
            mediaPlayer.setOnCompletionListener(MediaPlayer::release);
        } catch (IOException e) {
            Log.e(TAG, "Error playing notification sound", e);
        } catch (Exception e) {
            Log.e(TAG, "Error setting up notification sound", e);
        }
    }
}






