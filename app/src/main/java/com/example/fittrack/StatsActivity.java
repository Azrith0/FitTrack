package com.example.fittrack;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.List;

public class StatsActivity extends AppCompatActivity {

    // ── UI ─────────────────────────────────────────────────────────
    private TextView   tvTotalWorkouts, tvTotalCalories, tvTotalMinutes, tvAvgDuration;
    private TableLayout tableBreakdown;
    private Button      btnBack;

    // ── Data ───────────────────────────────────────────────────────
    private DatabaseHelper dbHelper;

    // ══════════════════════════════════════════════════════════════
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        dbHelper = new DatabaseHelper(this);

        bindViews();
        loadStats();
        buildBreakdownTable();

        btnBack.setOnClickListener(v -> finish());
    }

    private void bindViews() {
        tvTotalWorkouts  = findViewById(R.id.tvTotalWorkouts);
        tvTotalCalories  = findViewById(R.id.tvTotalCalories);
        tvTotalMinutes   = findViewById(R.id.tvTotalMinutes);
        tvAvgDuration    = findViewById(R.id.tvAvgDuration);
        tableBreakdown   = findViewById(R.id.tableBreakdown);
        btnBack          = findViewById(R.id.btnBackStats);
    }

    // ── Summary stats ──────────────────────────────────────────────
    private void loadStats() {
        int total    = dbHelper.getTotalWorkouts();
        int calories = dbHelper.getTotalCalories();
        int minutes  = dbHelper.getTotalMinutes();
        int avg      = total > 0 ? minutes / total : 0;

        tvTotalWorkouts.setText(String.valueOf(total));
        tvTotalCalories.setText(calories + " kcal");
        tvTotalMinutes .setText(minutes  + " min");
        tvAvgDuration  .setText(avg      + " min");
    }

    // ── Breakdown table (per workout type) ─────────────────────────
    private void buildBreakdownTable() {
        List<Workout> all = dbHelper.getAllWorkouts();

        String[] types = {"Running","Cycling","Swimming","Yoga","Strength","HIIT","Walking","Other"};

        for (String type : types) {
            int count = 0, cal = 0, dur = 0;
            for (Workout w : all) {
                if (type.equalsIgnoreCase(w.getType())) {
                    count++;
                    cal += w.getCalories();
                    dur += w.getDuration();
                }
            }
            if (count == 0) continue;   // skip empty types

            TableRow row = new TableRow(this);
            row.setPadding(0, 12, 0, 12);

            row.addView(makeCell(type,            0.40f));
            row.addView(makeCell(count + " sessions", 0.20f));
            row.addView(makeCell(cal + " kcal",   0.20f));
            row.addView(makeCell(dur + " min",    0.20f));

            tableBreakdown.addView(row);
        }

        if (all.isEmpty()) {
            TableRow row = new TableRow(this);
            TextView tv  = new TextView(this);
            tv.setText("No workouts logged yet.");
            tv.setPadding(16, 16, 16, 16);
            tv.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            row.addView(tv);
            tableBreakdown.addView(row);
        }
    }

    private TextView makeCell(String text, float weight) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        tv.setTextSize(13f);
        tv.setPadding(8, 0, 8, 0);
        TableRow.LayoutParams lp = new TableRow.LayoutParams(0,
                TableRow.LayoutParams.WRAP_CONTENT, weight);
        tv.setLayoutParams(lp);
        return tv;
    }
}
