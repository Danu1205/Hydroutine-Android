package com.danush.hydroutine;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class LandingActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_landing);

        // Seed dummy data on first run
        boolean seeded = getSharedPreferences("hydroutine_prefs", MODE_PRIVATE).getBoolean("seeded", false);
        if (!seeded) {
            getSharedPreferences("hydroutine_prefs", MODE_PRIVATE)
                    .edit()
                    .putString("history_csv", "1800,2000,1500,2200,1900,2050,1750")
                    .putInt("daily_target_ml", 2000)
                    .putInt("reminder_minutes", 120)
                    .putBoolean("seeded", true)
                    .apply();
        }

        Button login = findViewById(R.id.btn_go_login);
        Button register = findViewById(R.id.btn_go_register);
        login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LandingActivity.this, LoginActivity.class));
            }
        });
        register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LandingActivity.this, RegisterActivity.class));
            }
        });
    }
}


