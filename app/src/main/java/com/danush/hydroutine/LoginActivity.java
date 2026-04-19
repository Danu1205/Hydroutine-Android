package com.danush.hydroutine;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private EditText inputUsername, inputPassword;
    private FirebaseAuth auth;

    private ProgressDialog loading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();

        inputUsername = findViewById(R.id.input_username);
        inputPassword = findViewById(R.id.input_password);

        Button loginBtn = findViewById(R.id.btn_login);

        loading = new ProgressDialog(this);
        loading.setCancelable(false);
        loading.setMessage("Logging in...");

        loginBtn.setOnClickListener(v -> loginUser());
    }

    // ---------------------------------------------------------
    // LOGIN USER
    // ---------------------------------------------------------
    private void loginUser() {

        String email = inputUsername.getText().toString().trim();
        String pass = inputPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(pass)) {
            Toast.makeText(this, "Enter credentials", Toast.LENGTH_SHORT).show();
            return;
        }

        loading.show();

        auth.signInWithEmailAndPassword(email, pass)
                .addOnCompleteListener(this::handleLogin);
    }

    // ---------------------------------------------------------
    // HANDLE LOGIN SUCCESS/FAILURE
    // ---------------------------------------------------------
    private void handleLogin(@NonNull Task<AuthResult> task) {
        loading.dismiss();

        if (task.isSuccessful()) {
            // Firebase logged in
            Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();

            // Load settings from Firestore → SharedPreferences
            new FirebaseHelper(this).loadFromFirebase(() -> {
                // After sync → open main activity
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
            });

        } else {
            // Firebase login failed → try offline login
            offlineLoginFallback();
        }
    }

    // ---------------------------------------------------------
    // OFFLINE LOGIN fallback
    // ---------------------------------------------------------
    private void offlineLoginFallback() {

        String email = inputUsername.getText().toString().trim();
        String pass = inputPassword.getText().toString().trim();

        SharedPreferences prefs =
                getSharedPreferences("hydroutine_prefs", Context.MODE_PRIVATE);

        String savedEmail = prefs.getString("user_email", null);
        String savedPass = prefs.getString("user_password", null);

        if (email.equals(savedEmail) && pass.equals(savedPass)) {
            Toast.makeText(this, "Offline mode login!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Login failed. No offline data.", Toast.LENGTH_LONG).show();
        }
    }
}
