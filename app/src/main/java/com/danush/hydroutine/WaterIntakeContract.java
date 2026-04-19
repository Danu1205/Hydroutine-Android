package com.danush.hydroutine;

import android.net.Uri;
import android.provider.BaseColumns;

public final class WaterIntakeContract {

    private WaterIntakeContract() {}

    // Authority must match manifest provider authority
    public static final String AUTHORITY = "com.danush.hydroutine.provider";

    // Content URI
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY);

    // -------------------------------------------------------------
    // TABLE: water_intake
    // -------------------------------------------------------------
    public static final class IntakeEntry implements BaseColumns {

        public static final String TABLE_NAME = "water_intake";

        // Columns
        public static final String COLUMN_AMOUNT = "amount_ml";
        public static final String COLUMN_TIMESTAMP = "timestamp";

        // URI: content://authority/water_intake
        public static final Uri CONTENT_URI =
                Uri.withAppendedPath(WaterIntakeContract.CONTENT_URI, TABLE_NAME);

        // MIME types
        public static final String CONTENT_TYPE =
                "vnd.android.cursor.dir/vnd." + AUTHORITY + "." + TABLE_NAME;

        public static final String CONTENT_ITEM_TYPE =
                "vnd.android.cursor.item/vnd." + AUTHORITY + "." + TABLE_NAME;
    }
}
