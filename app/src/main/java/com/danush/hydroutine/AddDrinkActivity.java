package com.danush.hydroutine;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddDrinkActivity extends AppCompatActivity {

    private EditText input;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_drink);

        input = findViewById(R.id.input_ml);
        Button add = findViewById(R.id.btn_add);

        add.setOnClickListener(v -> addWater());
    }

    // -------------------------------------------------------------
    // ADD WATER LOGIC (SQLite + Sound + Firestore Sync ready)
    // -------------------------------------------------------------
    private void addWater() {

        String text = input.getText().toString().trim();

        if (TextUtils.isEmpty(text)) {
            toast("Enter amount in ml");
            return;
        }

        int ml;
        try {
            ml = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            toast("Please enter a valid number");
            return;
        }

        if (ml <= 0) {
            toast("Invalid amount");
            return;
        }

        // ---------------------------------------------------------
        // 1️⃣ Insert into SQLite via ContentProvider
        // ---------------------------------------------------------
        ContentValues values = new ContentValues();
        values.put(WaterIntakeContract.IntakeEntry.COLUMN_AMOUNT, ml);
        values.put(WaterIntakeContract.IntakeEntry.COLUMN_TIMESTAMP, System.currentTimeMillis());

        Uri resultUri = getContentResolver().insert(
                WaterIntakeContract.IntakeEntry.CONTENT_URI,
                values
        );

        if (resultUri == null) {
            toast("Failed to add water");
            return;
        }

        // ---------------------------------------------------------
        // 2️⃣ Play water sound
        // ---------------------------------------------------------
        SharedPreferences prefs = getSharedPreferences("hydroutine_prefs", MODE_PRIVATE);
        if (prefs.getBoolean("sound_enabled", true)) {
            SoundHelper.playNotificationSound(this);
        }

        // ---------------------------------------------------------
        // 3️⃣ OPTIONAL: Sync with Firestore (if implemented)
        // ---------------------------------------------------------
        // FirebaseHelper.syncWaterEntry(ml);

        // ---------------------------------------------------------
        // 4️⃣ Notify user + close activity
        // ---------------------------------------------------------
        toast("Added " + ml + " ml of water!");
        setResult(RESULT_OK, new Intent());
        finish();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
