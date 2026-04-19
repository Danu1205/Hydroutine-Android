package com.danush.hydroutine;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity
        implements FragmentCommunicationListener {

    private DashboardFragment dashboardFragment;
    private HistoryFragment historyFragment;
    private SettingsFragment settingsFragment;

    private GeofenceManager geofenceManager;

    // ----------------------------------------------
    // Launcher for AddDrinkActivity (modern method)
    // ----------------------------------------------
    private final ActivityResultLauncher<Intent> addDrinkLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        // When AddDrinkActivity returns → refresh both fragments
                        if (dashboardFragment != null) dashboardFragment.refreshUI();
                        if (historyFragment != null) historyFragment.refreshData();

                        // Optional Firestore sync
                        // FirebaseHelper.syncAll();
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initFragments();
        initGeofencing();
        initBottomNav();

        // Load Dashboard first
        loadFragment(dashboardFragment);
    }

    // ----------------------------------------------
    // INITIALIZE FRAGMENTS
    // ----------------------------------------------
    private void initFragments() {
        dashboardFragment = new DashboardFragment();
        historyFragment = new HistoryFragment();
        settingsFragment = new SettingsFragment();
    }

    // ----------------------------------------------
    // INITIALIZE GEOFENCES
    // ----------------------------------------------
    private void initGeofencing() {
        geofenceManager = new GeofenceManager(this);

        // Auto-restore saved geofences
        try {
            geofenceManager.setupDefaultGeofences();
        } catch (Exception e) {
            Toast.makeText(this, "Geofence init failed", Toast.LENGTH_SHORT).show();
        }
    }

    // ----------------------------------------------
    // BOTTOM NAVIGATION SETUP
    // ----------------------------------------------
    private void initBottomNav() {
        BottomNavigationView nav = findViewById(R.id.bottom_nav);

        nav.setOnItemSelectedListener(item -> {
            Fragment selected;

            if (item.getItemId() == R.id.nav_dashboard) {
                selected = dashboardFragment;
            } else if (item.getItemId() == R.id.nav_history) {
                selected = historyFragment;
                historyFragment.refreshData();
            } else {
                selected = settingsFragment;
            }

            loadFragment(selected);
            return true;
        });
    }

    // ----------------------------------------------
    // LOAD FRAGMENT SMOOTHLY
    // ----------------------------------------------
    private void loadFragment(@NonNull Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    // ----------------------------------------------
    // Public method called by DashboardFragment
    // ----------------------------------------------
    @Override
    public void onDataChanged() {
        if (historyFragment != null) historyFragment.refreshData();
    }

    @Override
    public void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onGoalAchieved() {
        Toast.makeText(this, "🔥 Daily Goal Achieved!", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onStreakUpdated(int newStreak) {
        Toast.makeText(this, "🔥 Streak: " + newStreak + " days", Toast.LENGTH_SHORT).show();
    }

    // ----------------------------------------------
    // Called by Dashboard "Add Drink" button
    // ----------------------------------------------
    public void startAddDrinkActivity() {
        Intent i = new Intent(this, AddDrinkActivity.class);
        addDrinkLauncher.launch(i);
    }
}
