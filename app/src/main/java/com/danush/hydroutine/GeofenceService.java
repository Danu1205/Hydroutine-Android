package com.danush.hydroutine;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingClient;
import com.google.android.gms.location.GeofencingRequest;
import com.google.android.gms.location.LocationServices;

import java.util.ArrayList;
import java.util.List;

public class GeofenceService {
    private static final String TAG = "GeofenceService";
    private static final String GEOFENCE_ID_PREFIX = "hydroutine_geofence_";
    
    private Context context;
    private GeofencingClient geofencingClient;
    private PendingIntent geofencePendingIntent;

    public GeofenceService(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context cannot be null");
        }
        this.context = context;
        try {
            this.geofencingClient = LocationServices.getGeofencingClient(context);
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize GeofencingClient: " + e.getMessage());
            throw new RuntimeException("Failed to initialize GeofencingClient", e);
        }
    }

    public void addGeofence(double latitude, double longitude, float radius, String locationName) {
        if (locationName == null || locationName.trim().isEmpty()) {
            Log.e(TAG, "Location name cannot be null or empty");
            return;
        }
        if (geofencingClient == null) {
            Log.e(TAG, "GeofencingClient is not initialized");
            return;
        }
        try {
            Geofence geofence = new Geofence.Builder()
                .setRequestId(GEOFENCE_ID_PREFIX + locationName)
                .setCircularRegion(latitude, longitude, radius)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER | Geofence.GEOFENCE_TRANSITION_EXIT)
                .build();

            GeofencingRequest geofencingRequest = new GeofencingRequest.Builder()
                .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
                .addGeofence(geofence)
                .build();

            geofencingClient.addGeofences(geofencingRequest, getGeofencePendingIntent())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Geofence added successfully: " + locationName);
                    // Save geofence info
                    SharedPreferences prefs = context.getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);
                    String geofences = prefs.getString("geofences", "");
                    if (!geofences.contains(locationName)) {
                        geofences += (geofences.isEmpty() ? "" : ",") + locationName + ":" + latitude + ":" + longitude;
                        prefs.edit().putString("geofences", geofences).apply();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to add geofence: " + e.getMessage());
                });
        } catch (SecurityException e) {
            Log.e(TAG, "Security exception: " + e.getMessage());
        }
    }

    public void removeGeofence(String locationName) {
        List<String> geofenceIds = new ArrayList<>();
        geofenceIds.add(GEOFENCE_ID_PREFIX + locationName);
        
        geofencingClient.removeGeofences(geofenceIds)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Geofence removed: " + locationName);
                // Remove from preferences
                SharedPreferences prefs = context.getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);
                String geofences = prefs.getString("geofences", "");
                String[] entries = geofences.split(",");
                StringBuilder newGeofences = new StringBuilder();
                for (String entry : entries) {
                    if (!entry.startsWith(locationName + ":")) {
                        if (newGeofences.length() > 0) newGeofences.append(",");
                        newGeofences.append(entry);
                    }
                }
                prefs.edit().putString("geofences", newGeofences.toString()).apply();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to remove geofence: " + e.getMessage());
            });
    }

    public void removeAllGeofences() {
        geofencingClient.removeGeofences(getGeofencePendingIntent())
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "All geofences removed");
                SharedPreferences prefs = context.getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);
                prefs.edit().putString("geofences", "").apply();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to remove all geofences: " + e.getMessage());
            });
    }

    private PendingIntent getGeofencePendingIntent() {
        if (geofencePendingIntent != null) {
            return geofencePendingIntent;
        }
        Intent intent = new Intent(context, GeofenceBroadcastReceiver.class);
        geofencePendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        return geofencePendingIntent;
    }
}

