package com.danush.hydroutine;

import android.content.Context;
import android.media.MediaPlayer;
import android.util.Log;

public class SoundHelper {

    private static MediaPlayer player;

    // -------------------------------------------------------------
    // PLAY WATER NOTIFICATION SOUND
    // -------------------------------------------------------------
    public static void playNotificationSound(Context context) {

        try {
            stopIfPlaying(); // Avoid overlapping sounds

            player = MediaPlayer.create(context, R.raw.water_sound);
            if (player != null) {
                player.setOnCompletionListener(mp -> stopIfPlaying());
                player.start();
            }

        } catch (Exception e) {
            Log.e("SoundHelper", "Error playing sound: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------
    // STOP SOUND IF PLAYING
    // -------------------------------------------------------------
    private static void stopIfPlaying() {
        if (player != null) {
            try {
                if (player.isPlaying()) player.stop();
                player.release();
            } catch (Exception ignored) {}
            player = null;
        }
    }
}



