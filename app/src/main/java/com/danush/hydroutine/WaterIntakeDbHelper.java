package com.danush.hydroutine;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class WaterIntakeDbHelper extends SQLiteOpenHelper {

    // Database file name
    private static final String DB_NAME = "hydroutine.db";

    // Version (update only if schema changes)
    private static final int DB_VERSION = 1;

    public WaterIntakeDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // Create water intake table
        String createTable = "CREATE TABLE " + WaterIntakeContract.TABLE_NAME + " ("
                + WaterIntakeContract.IntakeEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + WaterIntakeContract.IntakeEntry.COLUMN_AMOUNT + " INTEGER NOT NULL, "
                + WaterIntakeContract.IntakeEntry.COLUMN_TIMESTAMP + " INTEGER NOT NULL"
                + ");";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Not needed for now (only version 1)
    }
}
