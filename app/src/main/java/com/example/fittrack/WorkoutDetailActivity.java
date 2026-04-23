package com.example.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class WorkoutDetailActivity extends AppCompatActivity {

    public static final String EXTRA_WORKOUT = "extra_workout";

    // ── UI ─────────────────────────────────────────────────────────
    private TextView tvName, tvType, tvDuration, tvCalories, tvDate, tvNotes, tvIcon;
    private Button   btnBack, btnDelete;

    // ── Data ───────────────────────────────────────────────────────
    private Workout        workout;
    private DatabaseHelper dbHelper;

    // ══════════════════════════════════════════════════════════════
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout_detail);

        dbHelper = new DatabaseHelper(this);

        // Receive Workout object via Intent (data passing between activities)
        workout = (Workout) getIntent().getSerializableExtra(EXTRA_WORKOUT);

        if (workout == null) {
            Toast.makeText(this, "Error loading workout", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bindViews();
        populateData();
        setupButtons();
    }

    private void bindViews() {
        tvName     = findViewById(R.id.tvDetailName);
        tvType     = findViewById(R.id.tvDetailType);
        tvDuration = findViewById(R.id.tvDetailDuration);
        tvCalories = findViewById(R.id.tvDetailCalories);
        tvDate     = findViewById(R.id.tvDetailDate);
        tvNotes    = findViewById(R.id.tvDetailNotes);
        tvIcon     = findViewById(R.id.tvDetailIcon);
        btnBack    = findViewById(R.id.btnBackDetail);
        btnDelete  = findViewById(R.id.btnDeleteDetail);
    }

    private void populateData() {
        tvName.setText(workout.getName());
        tvType.setText(workout.getType());
        tvDuration.setText(workout.getDuration() + " minutes");
        tvCalories.setText(workout.getCalories() + " kcal");
        tvDate.setText(workout.getDate());
        tvNotes.setText(workout.getNotes() != null && !workout.getNotes().isEmpty()
                        ? workout.getNotes() : "No notes added.");

        // Emoji icon based on type
        String type = workout.getType() != null ? workout.getType().toLowerCase() : "";
        String icon;
        switch (type) {
            case "running":  icon = "🏃"; break;
            case "cycling":  icon = "🚴"; break;
            case "swimming": icon = "🏊"; break;
            case "yoga":     icon = "🧘"; break;
            case "strength": icon = "🏋️"; break;
            case "hiit":     icon = "⚡"; break;
            case "walking":  icon = "🚶"; break;
            default:         icon = "💪"; break;
        }
        tvIcon.setText(icon);
    }

    private void setupButtons() {
        btnBack.setOnClickListener(v -> finish());

        btnDelete.setOnClickListener(v -> {
            // Show delete confirmation dialog
            DeleteConfirmDialog dialog = DeleteConfirmDialog.newInstance(
                    workout.getId(),
                    workout.getName(),
                    -1,                          // no adapter position needed here
                    (id, pos) -> {
                        boolean deleted = dbHelper.deleteWorkout(id);
                        if (deleted) {
                            Toast.makeText(this, "Workout deleted", Toast.LENGTH_SHORT).show();
                            // Return to MainActivity with delete result
                            Intent result = new Intent();
                            result.putExtra("deleted_id", id);
                            setResult(RESULT_OK, result);
                            finish();
                        } else {
                            Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
                        }
                    });
            dialog.show(getSupportFragmentManager(), "delete_detail");
        });
    }
}
