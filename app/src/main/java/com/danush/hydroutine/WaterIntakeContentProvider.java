package com.danush.hydroutine;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;

public class WaterIntakeContentProvider extends ContentProvider {

    private static final int INTAKE = 100;
    private static final int INTAKE_ID = 101;

    private static final UriMatcher matcher = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        matcher.addURI(WaterIntakeContract.AUTHORITY,
                WaterIntakeContract.IntakeEntry.TABLE_NAME,
                INTAKE);

        matcher.addURI(WaterIntakeContract.AUTHORITY,
                WaterIntakeContract.IntakeEntry.TABLE_NAME + "/#",
                INTAKE_ID);
    }

    private DBHelper dbHelper;

    // -----------------------------------------------------------
    // CREATE DATABASE HELPER
    // -----------------------------------------------------------
    private static class DBHelper extends SQLiteOpenHelper {

        public static final String DB_NAME = "hydroutine.db";
        public static final int DB_VERSION = 1;

        public DBHelper(Context context) {
            super(context, DB_NAME, null, DB_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {

            String SQL = "CREATE TABLE " + WaterIntakeContract.IntakeEntry.TABLE_NAME + " ("
                    + WaterIntakeContract.IntakeEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + WaterIntakeContract.IntakeEntry.COLUMN_AMOUNT + " INTEGER NOT NULL, "
                    + WaterIntakeContract.IntakeEntry.COLUMN_TIMESTAMP + " INTEGER NOT NULL );";

            db.execSQL(SQL);
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
            db.execSQL("DROP TABLE IF EXISTS " + WaterIntakeContract.IntakeEntry.TABLE_NAME);
            onCreate(db);
        }
    }

    // -----------------------------------------------------------
    // PROVIDER INITIALIZE
    // -----------------------------------------------------------
    @Override
    public boolean onCreate() {
        dbHelper = new DBHelper(getContext());
        return true;
    }

    // -----------------------------------------------------------
    // QUERY OPERATION
    // -----------------------------------------------------------
    @Override
    public Cursor query(Uri uri, String[] projection,
                        String selection, String[] selectionArgs,
                        String sortOrder) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;

        int match = matcher.match(uri);

        switch (match) {
            case INTAKE:
                cursor = db.query(
                        WaterIntakeContract.IntakeEntry.TABLE_NAME,
                        projection, selection, selectionArgs,
                        null, null,
                        sortOrder
                );
                break;

            case INTAKE_ID:
                selection = WaterIntakeContract.IntakeEntry._ID + "=?";
                selectionArgs = new String[]{String.valueOf(ContentUris.parseId(uri))};

                cursor = db.query(
                        WaterIntakeContract.IntakeEntry.TABLE_NAME,
                        projection, selection, selectionArgs,
                        null, null, sortOrder
                );
                break;

            default:
                throw new IllegalArgumentException("Unknown URI " + uri);
        }

        cursor.setNotificationUri(
                getContext().getContentResolver(), uri
        );

        return cursor;
    }

    // -----------------------------------------------------------
    // INSERT OPERATION
    // -----------------------------------------------------------
    @Override
    public Uri insert(Uri uri, ContentValues values) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        int match = matcher.match(uri);
        if (match != INTAKE)
            throw new IllegalArgumentException("Invalid insert URI: " + uri);

        long id = db.insert(WaterIntakeContract.IntakeEntry.TABLE_NAME, null, values);

        if (id == -1)
            return null;

        Uri newUri = ContentUris.withAppendedId(
                WaterIntakeContract.IntakeEntry.CONTENT_URI, id);

        getContext().getContentResolver().notifyChange(uri, null);

        return newUri;
    }

    // -----------------------------------------------------------
    // DELETE OPERATION (used to clear dummy history)
    // -----------------------------------------------------------
    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int match = matcher.match(uri);

        int rowsDeleted;

        switch (match) {
            case INTAKE:
                rowsDeleted = db.delete(
                        WaterIntakeContract.IntakeEntry.TABLE_NAME,
                        selection, selectionArgs
                );
                break;

            case INTAKE_ID:
                selection = WaterIntakeContract.IntakeEntry._ID + "=?";
                selectionArgs = new String[]{
                        String.valueOf(ContentUris.parseId(uri))
                };

                rowsDeleted = db.delete(
                        WaterIntakeContract.IntakeEntry.TABLE_NAME,
                        selection, selectionArgs
                );
                break;

            default:
                throw new IllegalArgumentException("Invalid delete URI: " + uri);
        }

        if (rowsDeleted > 0)
            getContext().getContentResolver().notifyChange(uri, null);

        return rowsDeleted;
    }

    // -----------------------------------------------------------
    // UPDATE (not required but implemented for completeness)
    // -----------------------------------------------------------
    @Override
    public int update(Uri uri, ContentValues values,
                      String selection, String[] selectionArgs) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int match = matcher.match(uri);

        int rowsUpdated;

        switch (match) {
            case INTAKE:
                rowsUpdated = db.update(
                        WaterIntakeContract.IntakeEntry.TABLE_NAME,
                        values, selection, selectionArgs
                );
                break;

            case INTAKE_ID:
                selection = WaterIntakeContract.IntakeEntry._ID + "=?";
                selectionArgs = new String[]{
                        String.valueOf(ContentUris.parseId(uri))
                };

                rowsUpdated = db.update(
                        WaterIntakeContract.IntakeEntry.TABLE_NAME,
                        values, selection, selectionArgs
                );
                break;

            default:
                throw new IllegalArgumentException("Invalid update URI: " + uri);
        }

        if (rowsUpdated > 0)
            getContext().getContentResolver().notifyChange(uri, null);

        return rowsUpdated;
    }

    @Override
    public String getType(Uri uri) {
        int match = matcher.match(uri);

        switch (match) {
            case INTAKE:
                return WaterIntakeContract.IntakeEntry.CONTENT_TYPE;

            case INTAKE_ID:
                return WaterIntakeContract.IntakeEntry.CONTENT_ITEM_TYPE;

            default:
                throw new IllegalArgumentException("Unknown URI " + uri);
        }
    }
}
