package com.danush.hydroutine;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class FirebaseHelper {

    private final Context context;
    private final FirebaseFirestore db;
    private final FirebaseAuth auth;

    private static final String TAG = "FirebaseHelper";

    public FirebaseHelper(Context context) {
        this.context = context;
        this.db = FirebaseFirestore.getInstance();
        this.auth = FirebaseAuth.getInstance();
    }

    // ------------------------------------------------------------
    // SAVE USER DATA TO FIRESTORE
    // ------------------------------------------------------------
    public void saveUserData(Map<String, Object> data, Runnable onSuccess) {

        if (auth.getCurrentUser() == null) {
            Log.e(TAG, "Cannot save. User null.");
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(uid)
                .set(data)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Data saved to Firebase");
                    onSuccess.run();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Save failed: " + e.getMessage());
                });
    }

    // ------------------------------------------------------------
    // SYNC LOCAL PREFS → FIREBASE
    // ------------------------------------------------------------
    public void syncToFirebase() {

        if (auth.getCurrentUser() == null) {
            Log.e(TAG, "No logged in user.");
            return;
        }

        SharedPreferences prefs =
                context.getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);

        Map<String, Object> data = new HashMap<>();

        data.put("email", prefs.getString("user_email", ""));
        data.put("gender", prefs.getString("gender", ""));
        data.put("weight", prefs.getString("weight", ""));

        data.put("wake_time", prefs.getString("wake_time", "06:00"));
        data.put("bed_time", prefs.getString("bed_time", "22:00"));

        data.put("daily_target_ml", prefs.getInt("daily_target_ml", 2000));
        data.put("unit", prefs.getString("unit", "ml"));

        data.put("reminder_interval", prefs.getInt("reminder_interval", 60));
        data.put("further_reminder", prefs.getBoolean("further_reminder", false));

        data.put("today_intake_ml", prefs.getInt("today_intake_ml", 0));
        data.put("history_csv", prefs.getString("history_csv", "0,0,0,0,0,0,0"));

        data.put("current_streak", prefs.getInt("current_streak", 0));
        data.put("goal_achieved_today", prefs.getBoolean("goal_achieved_today", false));

        data.put("geofences", prefs.getString("geofences", ""));

        // Final Firestore write
        String uid = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(uid)
                .set(data)
                .addOnSuccessListener(aVoid ->
                        Log.d(TAG, "Local → Firebase sync complete"))
                .addOnFailureListener(e ->
                        Log.e(TAG, "Sync error: " + e.getMessage()));
    }

    // ------------------------------------------------------------
    // LOAD FIREBASE → LOCAL PREFS (OFFLINE SUPPORTED)
    // ------------------------------------------------------------
    public void loadFromFirebase(Runnable onComplete) {

        if (auth.getCurrentUser() == null) {
            onComplete.run();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        DocumentReference doc = db.collection("users").document(uid);

        doc.get().addOnSuccessListener(snapshot -> {

            if (snapshot.exists()) {

                SharedPreferences prefs =
                        context.getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);

                SharedPreferences.Editor edit = prefs.edit();

                if (snapshot.contains("email"))
                    edit.putString("user_email", snapshot.getString("email"));

                if (snapshot.contains("gender"))
                    edit.putString("gender", snapshot.getString("gender"));

                if (snapshot.contains("weight"))
                    edit.putString("weight", snapshot.getString("weight"));

                if (snapshot.contains("wake_time"))
                    edit.putString("wake_time", snapshot.getString("wake_time"));

                if (snapshot.contains("bed_time"))
                    edit.putString("bed_time", snapshot.getString("bed_time"));

                if (snapshot.contains("daily_target_ml"))
                    edit.putInt("daily_target_ml",
                            snapshot.getLong("daily_target_ml").intValue());

                if (snapshot.contains("unit"))
                    edit.putString("unit", snapshot.getString("unit"));

                if (snapshot.contains("reminder_interval"))
                    edit.putInt("reminder_interval",
                            snapshot.getLong("reminder_interval").intValue());

                if (snapshot.contains("further_reminder"))
                    edit.putBoolean("further_reminder",
                            snapshot.getBoolean("further_reminder"));

                if (snapshot.contains("today_intake_ml"))
                    edit.putInt("today_intake_ml",
                            snapshot.getLong("today_intake_ml").intValue());

                if (snapshot.contains("history_csv"))
                    edit.putString("history_csv",
                            snapshot.getString("history_csv"));

                if (snapshot.contains("current_streak"))
                    edit.putInt("current_streak",
                            snapshot.getLong("current_streak").intValue());

                if (snapshot.contains("goal_achieved_today"))
                    edit.putBoolean("goal_achieved_today",
                            snapshot.getBoolean("goal_achieved_today"));

                if (snapshot.contains("geofences"))
                    edit.putString("geofences",
                            snapshot.getString("geofences"));

                edit.apply();
            }

            onComplete.run();

        }).addOnFailureListener(e -> {
            Log.e(TAG, "Failed to load from Firebase: " + e.getMessage());
            onComplete.run();
        });
    }
}
