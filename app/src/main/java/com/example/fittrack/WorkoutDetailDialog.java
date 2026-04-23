package com.example.fittrack;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

public class WorkoutDetailDialog extends DialogFragment {

    private static final String ARG_WORKOUT = "workout";

    // ── Factory ────────────────────────────────────────────────────
    public static WorkoutDetailDialog newInstance(Workout workout) {
        WorkoutDetailDialog dialog = new WorkoutDetailDialog();
        Bundle args = new Bundle();
        args.putSerializable(ARG_WORKOUT, workout);
        dialog.setArguments(args);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        assert getArguments() != null;
        Workout workout = (Workout) getArguments().getSerializable(ARG_WORKOUT);

        View view = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_workout_detail, null);

        if (workout != null) {
            ((TextView) view.findViewById(R.id.tvDialogName))
                    .setText(workout.getName());
            ((TextView) view.findViewById(R.id.tvDialogType))
                    .setText("Type: " + workout.getType());
            ((TextView) view.findViewById(R.id.tvDialogDuration))
                    .setText("Duration: " + workout.getDuration() + " minutes");
            ((TextView) view.findViewById(R.id.tvDialogCalories))
                    .setText("Calories burned: " + workout.getCalories() + " kcal");
            ((TextView) view.findViewById(R.id.tvDialogDate))
                    .setText("Date: " + workout.getDate());
            ((TextView) view.findViewById(R.id.tvDialogNotes))
                    .setText(workout.getNotes() != null && !workout.getNotes().isEmpty()
                             ? workout.getNotes() : "No notes added.");
        }

        AlertDialog dialog = new AlertDialog.Builder(requireContext(), R.style.CustomDialog)
                .setView(view)
                .setNegativeButton("Close", null)
                .setPositiveButton("Full Details", null)   // handled below to prevent auto-dismiss
                .create();

        dialog.setOnShowListener(d -> {
            Button btn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btn.setOnClickListener(v -> {
                // Navigate to WorkoutDetailActivity
                Intent intent = new Intent(getContext(), WorkoutDetailActivity.class);
                intent.putExtra(WorkoutDetailActivity.EXTRA_WORKOUT, workout);
                startActivity(intent);
                dismiss();
            });
        });

        return dialog;
    }
}
