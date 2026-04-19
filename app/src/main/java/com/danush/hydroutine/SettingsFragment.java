package com.danush.hydroutine;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.location.Location;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class SettingsFragment extends Fragment {

    private Spinner unitSpinner;
    private EditText inputTarget, inputInterval;
    private Switch switchSound, switchFurtherReminder;
    private TextView textGender, textWeight, textWake, textBed;

    private GeofenceManager geofenceManager;
    private FragmentCommunicationListener listener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof FragmentCommunicationListener)
            listener = (FragmentCommunicationListener) context;
        geofenceManager = new GeofenceManager(context);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_setting, container, false);

        initViews(view);
        loadSettings();
        setupListeners(view);

        return view;
    }

    // -----------------------------------------------------
    // INITIALIZE UI ELEMENTS
    // -----------------------------------------------------
    private void initViews(View view) {

        unitSpinner = view.findViewById(R.id.spinner_unit);
        inputTarget = view.findViewById(R.id.input_target);
        inputInterval = view.findViewById(R.id.input_interval);

        switchSound = new Switch(requireContext());
        switchSound.setText("Enable Sound");

        switchFurtherReminder = view.findViewById(R.id.switch_further_reminder);

        textGender = view.findViewById(R.id.text_gender);
        textWeight = view.findViewById(R.id.text_weight);
        textWake = view.findViewById(R.id.text_wake);
        textBed = view.findViewById(R.id.text_bed);
    }

    // -----------------------------------------------------
    // LOAD SETTINGS FROM PREFS
    // -----------------------------------------------------
    private void loadSettings() {

        SharedPreferences prefs = requireContext()
                .getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);

        inputTarget.setText(String.valueOf(
                prefs.getInt("daily_target_ml", 2000)
        ));

        inputInterval.setText(String.valueOf(
                prefs.getInt("reminder_interval", 60)
        ));

        switchFurtherReminder.setChecked(
                prefs.getBoolean("further_reminder", true)
        );

        // Units
        int unitIndex = prefs.getInt("unit_index", 0);
        unitSpinner.setSelection(unitIndex);

        // Sound
        boolean soundEnabled = prefs.getBoolean("sound_enabled", true);
        switchSound.setChecked(soundEnabled);

        textGender.setText(prefs.getString("gender", "Male"));
        textWeight.setText(prefs.getString("weight", "70 kg"));
        textWake.setText(prefs.getString("wake_time", "06:00"));
        textBed.setText(prefs.getString("bed_time", "22:00"));
    }

    // -----------------------------------------------------
    // SAVE SETTINGS
    // -----------------------------------------------------
    private void saveSettings() {

        SharedPreferences prefs = requireContext()
                .getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);

        SharedPreferences.Editor ed = prefs.edit();

        // Daily Target
        String t = inputTarget.getText().toString();
        if (!TextUtils.isEmpty(t)) ed.putInt("daily_target_ml", Integer.parseInt(t));

        // Reminder interval
        String interval = inputInterval.getText().toString();
        if (!TextUtils.isEmpty(interval))
            ed.putInt("reminder_interval", Integer.parseInt(interval));

        ed.putBoolean("further_reminder", switchFurtherReminder.isChecked());

        ed.putInt("unit_index", unitSpinner.getSelectedItemPosition());
        ed.putBoolean("sound_enabled", switchSound.isChecked());

        ed.putString("gender", textGender.getText().toString());
        ed.putString("weight", textWeight.getText().toString());
        ed.putString("wake_time", textWake.getText().toString());
        ed.putString("bed_time", textBed.getText().toString());

        ed.apply();

        Toast.makeText(requireContext(), "Settings saved", Toast.LENGTH_SHORT).show();

        if (listener != null) listener.onDataChanged();

        // Optional Firestore sync
        // FirebaseHelper.syncSettings();
    }

    // -----------------------------------------------------
    // BUTTON & ACTION LISTENERS
    // -----------------------------------------------------
    private void setupListeners(View view) {

        // SAVE BUTTON
        Button btnSave = view.findViewById(R.id.btn_save);
        btnSave.setOnClickListener(v -> saveSettings());

        // LOGOUT (optional if you have auth)
        Button btnLogout = view.findViewById(R.id.btn_logout);
        btnLogout.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Logout pressed", Toast.LENGTH_SHORT).show()
        );

        // -------------------------------------------------
        // GEOFENCE SETUP BUTTONS (HOME / GYM / OFFICE / COLLEGE)
        // -------------------------------------------------
        addGeofenceSetupButton(view, R.id.btn_set_home, "Home");
        addGeofenceSetupButton(view, R.id.btn_set_gym, "Gym");
        addGeofenceSetupButton(view, R.id.btn_set_office, "Office");
        addGeofenceSetupButton(view, R.id.btn_set_college, "College");
    }

    // -----------------------------------------------------
    // ADD ONE GEOFENCE BUTTON HANDLER
    // -----------------------------------------------------
    private void addGeofenceSetupButton(View view, int buttonId, String label) {

        Button btn = view.findViewById(buttonId);
        if (btn == null) return;

        btn.setOnClickListener(v -> {

            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setTitle("Set " + label + " Location");
            builder.setMessage("Use your current location as \"" + label + "\" geofence?");

            builder.setPositiveButton("Yes", (dialog, which) -> {

                LocationFetcher.getCurrentLocation(requireContext(), loc -> {
                    if (loc == null) {
                        Toast.makeText(requireContext(),
                                "Could not get location", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    geofenceManager.addGeofence(
                            label,
                            loc.getLatitude(),
                            loc.getLongitude(),
                            200f // radius in meters
                    );

                    Toast.makeText(requireContext(),
                            label + " geofence saved!", Toast.LENGTH_SHORT).show();
                });

            });

            builder.setNegativeButton("Cancel", null);
            builder.show();
        });
    }
}
