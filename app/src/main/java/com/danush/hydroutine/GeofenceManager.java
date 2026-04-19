package com.danush.hydroutine;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class GeofenceManager {

    private static final String TAG = "GeofenceManager";

    private final Context context;
    private final GeofenceService geofenceService;

    public GeofenceManager(Context context) {
        this.context = context;
        this.geofenceService = new GeofenceService(context);
    }

    // -------------------------------------------------------------
    // Setup default geofences when app opens
    // -------------------------------------------------------------
    public void setupDefaultGeofences() {

        SharedPreferences prefs =
                context.getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);

        String saved = prefs.getString("geofences", "");

        if (saved == null || saved.trim().isEmpty()) {
            Log.d(TAG, "No geofences saved. Creating defaults...");

            addDefaultGeofences();

        } else {
            restoreSavedGeofences(saved);
        }
    }

    // -------------------------------------------------------------
    // Create default Home/Gym/Office/College geofences
    // -------------------------------------------------------------
    private void addDefaultGeofences() {

        // You MUST replace these lat/lng coordinates with YOUR actual places.
        // These are dummy placeholders.

        geofenceService.addGeofence(12.9716, 77.5946, 150, "home");       // Replace with YOUR home
        geofenceService.addGeofence(12.9352, 77.6245, 150, "gym");        // Replace with YOUR gym
        geofenceService.addGeofence(12.9500, 77.6400, 150, "office");     // Replace with YOUR office
        geofenceService.addGeofence(12.9840, 80.1650, 150, "college");    // Replace with YOUR college

        Log.d(TAG, "Default geofences added.");
    }

    // -------------------------------------------------------------
    // Restore previously saved geofences from SharedPreferences
    // -------------------------------------------------------------
    private void restoreSavedGeofences(String saved) {

        try {
            String[] entries = saved.split(",");

            for (String e : entries) {
                if (!e.contains(":")) continue;

                String[] parts = e.split(":");

                String name = parts[0];
                double lat = Double.parseDouble(parts[1]);
                double lng = Double.parseDouble(parts[2]);

                geofenceService.addGeofence(lat, lng, 150, name);
                Log.d(TAG, "Restored geofence: " + name);
            }

        } catch (Exception ex) {
            Log.e(TAG, "Failed to restore saved geofences: " + ex.getMessage());
        }
    }
}
