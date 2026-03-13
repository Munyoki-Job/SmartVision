package com.example.smartvision.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.smartvision.model.UserPreferences;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "smartvision.db";
    private static final int DATABASE_VERSION = 1;
    // Table: SensorLog
    private static final String TABLE_SENSOR_LOG = "SensorLog";
    private static final String COL_LOG_ID = "log_id";
    private static final String COL_LIGHT = "ambient_light";
    private static final String COL_PROXIMITY = "proximity";
    private static final String COL_SCREEN_TIME = "screen_time_min";
    private static final String COL_TIMESTAMP = "timestamp";

    // Table: AnalyticsResult
    private static final String TABLE_ANALYTICS = "AnalyticsResult";
    private static final String COL_RESULT_ID = "result_id";
    private static final String COL_STRAIN_SCORE = "strain_score";
    private static final String COL_REC_BRIGHTNESS = "recommended_brightness";
    private static final String COL_BREAK_REMINDER = "break_reminder";
    private static final String COL_ALERT = "alert_message";
    private static final String COL_RESULT_TIME = "timestamp";

    // Table: UserPreferences (store one row only for simplicity)
    private static final String TABLE_PREFS = "UserPreferences";
    private static final String COL_ID = "preference_id";
    private static final String COL_BMIN = "brightness_min";
    private static final String COL_BMAX = "brightness_max";
    private static final String COL_BREAK = "break_interval_min";
    private static final String COL_PROX = "proximity_threshold";
    private static final String COL_COLOR = "color_temp_mode";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_PREFS = "CREATE TABLE " + TABLE_PREFS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_BMIN + " INTEGER, " +
                COL_BMAX + " INTEGER, " +
                COL_BREAK + " INTEGER, " +
                COL_PROX + " REAL, " +
                COL_COLOR + " TEXT" +
                ")";
        db.execSQL(CREATE_PREFS);
        // Create SensorLog table
        String CREATE_SENSOR_LOG = "CREATE TABLE " + TABLE_SENSOR_LOG + " (" +
                COL_LOG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_LIGHT + " REAL, " +
                COL_PROXIMITY + " REAL, " +
                COL_SCREEN_TIME + " INTEGER, " +
                COL_TIMESTAMP + " INTEGER" +
                ")";
        db.execSQL(CREATE_SENSOR_LOG);

// Create AnalyticsResult table
        String CREATE_ANALYTICS = "CREATE TABLE " + TABLE_ANALYTICS + " (" +
                COL_RESULT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_STRAIN_SCORE + " REAL, " +
                COL_REC_BRIGHTNESS + " INTEGER, " +
                COL_BREAK_REMINDER + " INTEGER, " +
                COL_ALERT + " TEXT, " +
                COL_RESULT_TIME + " INTEGER" +
                ")";
        db.execSQL(CREATE_ANALYTICS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PREFS);
        onCreate(db);
    }

    // Save preferences (replace existing)
    public void savePreferences(UserPreferences prefs) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Clear old rows (store single configuration row)
        db.delete(TABLE_PREFS, null, null);

        ContentValues values = new ContentValues();
        values.put(COL_BMIN, prefs.getBrightnessMin());
        values.put(COL_BMAX, prefs.getBrightnessMax());
        values.put(COL_BREAK, prefs.getBreakIntervalMin());
        values.put(COL_PROX, prefs.getProximityThreshold());
        values.put(COL_COLOR, prefs.getColorTempMode());

        db.insert(TABLE_PREFS, null, values);
        db.close();
    }

    // Load preferences (return defaults if none found)
    public UserPreferences getPreferences() {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_PREFS, null,
                null, null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            UserPreferences prefs = new UserPreferences();

            prefs.setBrightnessMin(cursor.getInt(cursor.getColumnIndexOrThrow(COL_BMIN)));
            prefs.setBrightnessMax(cursor.getInt(cursor.getColumnIndexOrThrow(COL_BMAX)));
            prefs.setBreakIntervalMin(cursor.getInt(cursor.getColumnIndexOrThrow(COL_BREAK)));
            prefs.setProximityThreshold(cursor.getFloat(cursor.getColumnIndexOrThrow(COL_PROX)));
            prefs.setColorTempMode(cursor.getString(cursor.getColumnIndexOrThrow(COL_COLOR)));

            cursor.close();
            db.close();
            return prefs;
        }

        // No row found
        if (cursor != null) cursor.close();
        db.close();
        return null; // IMPORTANT: return null when table is empty
    }
    public void insertSensorLog(float light, float proximity, int screenTimeMin, long timestamp) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_LIGHT, light);
        values.put(COL_PROXIMITY, proximity);
        values.put(COL_SCREEN_TIME, screenTimeMin);
        values.put(COL_TIMESTAMP, timestamp);

        db.insert(TABLE_SENSOR_LOG, null, values);
        db.close();
    }

    public void insertAnalyticsResult(float strainScore, int recBrightness, boolean breakReminder,
                                      String alertMessage, long timestamp) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_STRAIN_SCORE, strainScore);
        values.put(COL_REC_BRIGHTNESS, recBrightness);
        values.put(COL_BREAK_REMINDER, breakReminder ? 1 : 0);
        values.put(COL_ALERT, alertMessage);
        values.put(COL_RESULT_TIME, timestamp);

        db.insert(TABLE_ANALYTICS, null, values);
        db.close();
    }
}