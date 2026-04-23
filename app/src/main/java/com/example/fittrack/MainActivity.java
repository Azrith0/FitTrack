package com.example.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity
        implements WorkoutAdapter.OnItemClickListener,
                   WorkoutAdapter.OnDeleteClickListener,
                   DeleteConfirmDialog.DeleteConfirmListener {

    // ── UI ─────────────────────────────────────────────────────────
    private RecyclerView            recyclerView;
    private WorkoutAdapter          adapter;
    private EditText                etSearch;
    private TextView                tvEmptyState;
    private FloatingActionButton    fabAdd;

    // ── Data ───────────────────────────────────────────────────────
    private DatabaseHelper          dbHelper;
    private List<Workout>           workoutList;

    // ── Request codes ──────────────────────────────────────────────
    public static final int REQUEST_ADD_WORKOUT = 100;

    // ══════════════════════════════════════════════════════════════
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        bindViews();
        setupRecyclerView();
        setupSearch();
        setupFab();
        loadWorkouts();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh after returning from AddWorkout / Detail
        loadWorkouts();
    }

    // ── Binding ────────────────────────────────────────────────────
    private void bindViews() {
        recyclerView = findViewById(R.id.recyclerView);
        etSearch     = findViewById(R.id.etSearch);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        fabAdd       = findViewById(R.id.fabAdd);

        // Stats button
        findViewById(R.id.btnStats).setOnClickListener(v ->
                startActivity(new Intent(this, StatsActivity.class)));
    }

    // ── RecyclerView setup ─────────────────────────────────────────
    private void setupRecyclerView() {
        workoutList = dbHelper.getAllWorkouts();
        adapter = new WorkoutAdapter(this, workoutList, this, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    // ── Load / refresh ─────────────────────────────────────────────
    private void loadWorkouts() {
        String query = etSearch.getText().toString().trim();
        if (query.isEmpty()) {
            workoutList = dbHelper.getAllWorkouts();
        } else {
            workoutList = dbHelper.searchWorkouts(query);
        }
        adapter.updateList(workoutList);
        toggleEmptyState();
    }

    private void toggleEmptyState() {
        if (workoutList == null || workoutList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    // ── Live search ────────────────────────────────────────────────
    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { loadWorkouts(); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    // ── FAB → AddWorkoutActivity ───────────────────────────────────
    private void setupFab() {
        fabAdd.setOnClickListener(v ->
                startActivityForResult(
                        new Intent(this, AddWorkoutActivity.class),
                        REQUEST_ADD_WORKOUT));
    }

    // ── WorkoutAdapter callbacks ───────────────────────────────────
    @Override
    public void onItemClick(Workout workout) {
        // Show quick-details dialog
        WorkoutDetailDialog dialog = WorkoutDetailDialog.newInstance(workout);
        dialog.show(getSupportFragmentManager(), "workout_detail");
    }

    @Override
    public void onDeleteClick(Workout workout, int position) {
        // Show confirmation dialog before deleting
        DeleteConfirmDialog dialog = DeleteConfirmDialog.newInstance(
                workout.getId(), workout.getName(), position, this);
        dialog.show(getSupportFragmentManager(), "delete_confirm");
    }

    // ── DeleteConfirmDialog callback ───────────────────────────────
    @Override
    public void onConfirmDelete(int workoutId, int adapterPosition) {
        boolean deleted = dbHelper.deleteWorkout(workoutId);
        if (deleted) {
            adapter.removeItem(adapterPosition);
            toggleEmptyState();
            Toast.makeText(this, "Workout deleted ✓", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Delete failed. Try again.", Toast.LENGTH_SHORT).show();
        }
    }

    // ── Result from AddWorkoutActivity ─────────────────────────────
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_ADD_WORKOUT && resultCode == RESULT_OK) {
            Toast.makeText(this, "Workout saved! 💪", Toast.LENGTH_SHORT).show();
            loadWorkouts();
        }
    }
}
