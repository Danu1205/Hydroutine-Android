package com.danush.hydroutine;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TimePicker;
import android.widget.Toast;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText inputUsername, inputPassword, inputConfirm;
    private Spinner genderSpinner, weightSpinner;
    private TimePicker wakePicker, bedPicker;
    private Button btnCreate;

    private FirebaseAuth auth;

    ProgressDialog loading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();

        inputUsername = findViewById(R.id.input_username);
        inputPassword = findViewById(R.id.input_password);
        inputConfirm = findViewById(R.id.input_confirm);

        genderSpinner = findViewById(R.id.spinner_gender);
        weightSpinner = findViewById(R.id.spinner_weight);

        wakePicker = findViewById(R.id.time_wake);
        bedPicker = findViewById(R.id.time_bed);

        btnCreate = findViewById(R.id.btn_create);

        // Spinner adapters
        ArrayAdapter<CharSequence> genAdapter = ArrayAdapter.createFromResource(
                this, R.array.gender_options, android.R.layout.simple_spinner_item);
        genAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genderSpinner.setAdapter(genAdapter);

        ArrayAdapter<CharSequence> wAdapter = ArrayAdapter.createFromResource(
                this, R.array.weight_options, android.R.layout.simple_spinner_item);
        wAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        weightSpinner.setAdapter(wAdapter);

        loading = new ProgressDialog(this);
        loading.setCancelable(false);
        loading.setMessage("Creating account...");

        btnCreate.setOnClickListener(v -> registerUser());
    }

    // ---------------------------------------------------------
    // REGISTER USER
    // ---------------------------------------------------------
    private void registerUser() {

        String email = inputUsername.getText().toString().trim();
        String pass = inputPassword.getText().toString().trim();
        String confirm = inputConfirm.getText().toString().trim();

        if (TextUtils.isEmpty(email) ||
                TextUtils.isEmpty(pass) ||
                TextUtils.isEmpty(confirm)) {

            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!pass.equals(confirm)) {
            Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
            return;
        }

        loading.show();

        auth.createUserWithEmailAndPassword(email, pass)
                .addOnCompleteListener(this::handleRegister);
    }

    // ---------------------------------------------------------
    // HANDLE REGISTRATION RESPONSE
    // ---------------------------------------------------------
    private void handleRegister(@NonNull Task<AuthResult> task) {
        if (!task.isSuccessful()) {
            loading.dismiss();
            Toast.makeText(this,
                    "Failed: " + task.getException().getMessage(),
                    Toast.LENGTH_LONG).show();
            return;
        }

        // Firebase created user
        saveUserProfileToFirestore();
    }

    // ---------------------------------------------------------
    // SAVE USER PROFILE TO FIRESTORE + LOCAL
    // ---------------------------------------------------------
    private void saveUserProfileToFirestore() {

        String email = inputUsername.getText().toString().trim();

        String gender = genderSpinner.getSelectedItem().toString();
        String weight = weightSpinner.getSelectedItem().toString();

        String wakeTime = String.format("%02d:%02d",
                wakePicker.getHour(), wakePicker.getMinute());

        String bedTime = String.format("%02d:%02d",
                bedPicker.getHour(), bedPicker.getMinute());

        Map<String, Object> profile = new HashMap<>();
        profile.put("email", email);
        profile.put("gender", gender);
        profile.put("weight", weight);
        profile.put("wake_time", wakeTime);
        profile.put("bed_time", bedTime);
        profile.put("daily_target_ml", 2000);
        profile.put("unit", "ml");
        profile.put("reminder_interval", 60);
        profile.put("further_reminder", false);

        new FirebaseHelper(this).saveUserData(profile, () -> {
            // Save offline copy locally
            saveLocalUserProfile(email);

            loading.dismiss();
            Toast.makeText(this, "Account created!", Toast.LENGTH_SHORT).show();

            // Go to login screen
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    // ---------------------------------------------------------
    // SAVE TO SHARED PREFERENCES FOR OFFLINE LOGIN
    // ---------------------------------------------------------
    private void saveLocalUserProfile(String email) {

        SharedPreferences prefs =
                getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);

        prefs.edit()
                .putString("user_email", email)
                .putString("user_password", inputPassword.getText().toString())
                .putString("gender", genderSpinner.getSelectedItem().toString())
                .putString("weight", weightSpinner.getSelectedItem().toString())
                .putString("wake_time", String.format("%02d:%02d",
                        wakePicker.getHour(), wakePicker.getMinute()))
                .putString("bed_time", String.format("%02d:%02d",
                        bedPicker.getHour(), bedPicker.getMinute()))
                .putInt("daily_target_ml", 2000)
                .putString("unit", "ml")
                .putInt("reminder_interval", 60)
                .putBoolean("further_reminder", false)
                .apply();
    }
}
