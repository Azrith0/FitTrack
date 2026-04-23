package com.example.fittrack;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    // ── Database meta ──────────────────────────────────────────────
    private static final String DATABASE_NAME    = "fittrack.db";
    private static final int    DATABASE_VERSION = 1;

    // ── Table / column names ───────────────────────────────────────
    public static final String TABLE_WORKOUTS = "workouts";
    public static final String COL_ID         = "id";
    public static final String COL_NAME       = "name";
    public static final String COL_TYPE       = "type";
    public static final String COL_DURATION   = "duration";
    public static final String COL_CALORIES   = "calories";
    public static final String COL_DATE       = "date";
    public static final String COL_NOTES      = "notes";

    // ── CREATE statement ───────────────────────────────────────────
    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_WORKOUTS + " (" +
            COL_ID       + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_NAME     + " TEXT NOT NULL, "                     +
            COL_TYPE     + " TEXT, "                              +
            COL_DURATION + " INTEGER DEFAULT 0, "                 +
            COL_CALORIES + " INTEGER DEFAULT 0, "                 +
            COL_DATE     + " TEXT, "                              +
            COL_NOTES    + " TEXT)";

    // ── Constructor ────────────────────────────────────────────────
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WORKOUTS);
        onCreate(db);
    }

    // ══════════════════════════════════════════════════════════════
    //  INSERT
    // ══════════════════════════════════════════════════════════════
    public long insertWorkout(Workout workout) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = buildContentValues(workout);
        long result = db.insert(TABLE_WORKOUTS, null, cv);
        db.close();
        return result;      // -1 = failure, else new row id
    }

    // ══════════════════════════════════════════════════════════════
    //  SELECT ALL
    // ══════════════════════════════════════════════════════════════
    public List<Workout> getAllWorkouts() {
        List<Workout> list = new ArrayList<>();
        SQLiteDatabase db  = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_WORKOUTS + " ORDER BY " + COL_ID + " DESC", null);
        populateListFromCursor(cursor, list);
        db.close();
        return list;
    }

    // ══════════════════════════════════════════════════════════════
    //  SEARCH  (by name OR type)
    // ══════════════════════════════════════════════════════════════
    public List<Workout> searchWorkouts(String query) {
        List<Workout> list = new ArrayList<>();
        SQLiteDatabase db  = this.getReadableDatabase();
        String like  = "%" + query + "%";
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_WORKOUTS +
                " WHERE " + COL_NAME + " LIKE ? OR " + COL_TYPE + " LIKE ?" +
                " ORDER BY " + COL_ID + " DESC",
                new String[]{like, like});
        populateListFromCursor(cursor, list);
        db.close();
        return list;
    }

    // ══════════════════════════════════════════════════════════════
    //  DELETE
    // ══════════════════════════════════════════════════════════════
    public boolean deleteWorkout(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_WORKOUTS, COL_ID + "=?",
                             new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    // ══════════════════════════════════════════════════════════════
    //  UPDATE
    // ══════════════════════════════════════════════════════════════
    public boolean updateWorkout(Workout workout) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv  = buildContentValues(workout);
        int rows = db.update(TABLE_WORKOUTS, cv,
                             COL_ID + "=?",
                             new String[]{String.valueOf(workout.getId())});
        db.close();
        return rows > 0;
    }

    // ══════════════════════════════════════════════════════════════
    //  STATS  (used by StatsActivity)
    // ══════════════════════════════════════════════════════════════
    public int getTotalWorkouts() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_WORKOUTS, null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close(); db.close();
        return count;
    }

    public int getTotalCalories() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(" + COL_CALORIES + ") FROM " + TABLE_WORKOUTS, null);
        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);
        c.close(); db.close();
        return total;
    }

    public int getTotalMinutes() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(" + COL_DURATION + ") FROM " + TABLE_WORKOUTS, null);
        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);
        c.close(); db.close();
        return total;
    }

    // ── helpers ────────────────────────────────────────────────────
    private ContentValues buildContentValues(Workout w) {
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME,     w.getName());
        cv.put(COL_TYPE,     w.getType());
        cv.put(COL_DURATION, w.getDuration());
        cv.put(COL_CALORIES, w.getCalories());
        cv.put(COL_DATE,     w.getDate());
        cv.put(COL_NOTES,    w.getNotes());
        return cv;
    }

    private void populateListFromCursor(Cursor cursor, List<Workout> list) {
        if (cursor.moveToFirst()) {
            do {
                Workout w = new Workout();
                w.setId      (cursor.getInt   (cursor.getColumnIndexOrThrow(COL_ID)));
                w.setName    (cursor.getString (cursor.getColumnIndexOrThrow(COL_NAME)));
                w.setType    (cursor.getString (cursor.getColumnIndexOrThrow(COL_TYPE)));
                w.setDuration(cursor.getInt   (cursor.getColumnIndexOrThrow(COL_DURATION)));
                w.setCalories(cursor.getInt   (cursor.getColumnIndexOrThrow(COL_CALORIES)));
                w.setDate    (cursor.getString (cursor.getColumnIndexOrThrow(COL_DATE)));
                w.setNotes   (cursor.getString (cursor.getColumnIndexOrThrow(COL_NOTES)));
                list.add(w);
            } while (cursor.moveToNext());
        }
        cursor.close();
    }
}
