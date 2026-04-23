package com.example.fittrack;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class AddWorkoutActivity extends AppCompatActivity {

    // ── UI ─────────────────────────────────────────────────────────
    private EditText etName, etDuration, etCalories, etNotes;
    private Spinner  spinnerType;
    private TextView tvDate;
    private Button   btnSave, btnPickDate, btnCancel;

    // ── Data ───────────────────────────────────────────────────────
    private DatabaseHelper dbHelper;
    private String selectedDate = "";

    // ══════════════════════════════════════════════════════════════
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_workout);

        dbHelper = new DatabaseHelper(this);

        bindViews();
        setupSpinner();
        setupDatePicker();
        setupButtons();
    }

    // ── Binding ────────────────────────────────────────────────────
    private void bindViews() {
        etName      = findViewById(R.id.etWorkoutName);
        etDuration  = findViewById(R.id.etDuration);
        etCalories  = findViewById(R.id.etCalories);
        etNotes     = findViewById(R.id.etNotes);
        spinnerType = findViewById(R.id.spinnerType);
        tvDate      = findViewById(R.id.tvSelectedDate);
        btnSave     = findViewById(R.id.btnSave);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnCancel   = findViewById(R.id.btnCancel);
    }

    // ── Workout type spinner ───────────────────────────────────────
    private void setupSpinner() {
        String[] types = {"Running", "Cycling", "Swimming", "Yoga",
                          "Strength", "HIIT", "Walking", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, types);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(adapter);
    }

    // ── Date picker ────────────────────────────────────────────────
    private void setupDatePicker() {
        // Default to today
        Calendar cal = Calendar.getInstance();
        int y = cal.get(Calendar.YEAR);
        int m = cal.get(Calendar.MONTH);
        int d = cal.get(Calendar.DAY_OF_MONTH);
        selectedDate = y + "-" + String.format("%02d", m + 1) + "-" + String.format("%02d", d);
        tvDate.setText(selectedDate);

        btnPickDate.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                selectedDate = year + "-" + String.format("%02d", month + 1)
                             + "-" + String.format("%02d", day);
                tvDate.setText(selectedDate);
            }, now.get(Calendar.YEAR),
               now.get(Calendar.MONTH),
               now.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    // ── Buttons ────────────────────────────────────────────────────
    private void setupButtons() {
        btnSave.setOnClickListener(v -> saveWorkout());
        btnCancel.setOnClickListener(v -> {
            Toast.makeText(this, "Cancelled", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    // ── Validation & save ──────────────────────────────────────────
    private void saveWorkout() {
        String name     = etName.getText().toString().trim();
        String durStr   = etDuration.getText().toString().trim();
        String calStr   = etCalories.getText().toString().trim();
        String notes    = etNotes.getText().toString().trim();
        String type     = spinnerType.getSelectedItem().toString();

        // ── Validation ──────────────────────────────────────────
        if (name.isEmpty()) {
            etName.setError("Workout name is required");
            etName.requestFocus();
            return;
        }
        if (durStr.isEmpty()) {
            etDuration.setError("Duration is required");
            etDuration.requestFocus();
            return;
        }
        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            return;
        }

        int duration = Integer.parseInt(durStr);
        int calories = calStr.isEmpty() ? 0 : Integer.parseInt(calStr);

        // ── Build & insert ──────────────────────────────────────
        Workout workout = new Workout();
        workout.setName    (name);
        workout.setType    (type);
        workout.setDuration(duration);
        workout.setCalories(calories);
        workout.setDate    (selectedDate);
        workout.setNotes   (notes);

        long id = dbHelper.insertWorkout(workout);
        if (id != -1) {
            // Pass data back to MainActivity via Intent
            workout.setId((int) id);
            Intent resultIntent = new Intent();
            resultIntent.putExtra("new_workout", workout);
            setResult(RESULT_OK, resultIntent);
            Toast.makeText(this, "Workout added successfully! 🎉", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error saving workout. Try again.", Toast.LENGTH_SHORT).show();
        }
    }
}
