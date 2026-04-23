package com.example.fittrack;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

public class DeleteConfirmDialog extends DialogFragment {

    // ── Callback interface ─────────────────────────────────────────
    public interface DeleteConfirmListener {
        void onConfirmDelete(int workoutId, int adapterPosition);
    }

    private static final String ARG_WORKOUT_ID   = "workout_id";
    private static final String ARG_WORKOUT_NAME = "workout_name";
    private static final String ARG_POSITION     = "position";

    private DeleteConfirmListener listener;

    // ── Factory method ─────────────────────────────────────────────
    public static DeleteConfirmDialog newInstance(int workoutId,
                                                  String workoutName,
                                                  int position,
                                                  DeleteConfirmListener listener) {
        DeleteConfirmDialog dialog = new DeleteConfirmDialog();
        dialog.listener = listener;
        Bundle args = new Bundle();
        args.putInt   (ARG_WORKOUT_ID,   workoutId);
        args.putString(ARG_WORKOUT_NAME, workoutName);
        args.putInt   (ARG_POSITION,     position);
        dialog.setArguments(args);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        assert getArguments() != null;
        int    workoutId   = getArguments().getInt   (ARG_WORKOUT_ID);
        String workoutName = getArguments().getString(ARG_WORKOUT_NAME);
        int    position    = getArguments().getInt   (ARG_POSITION);

        View view = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_delete_confirm, null);

        TextView tvMessage = view.findViewById(R.id.tvDeleteMessage);
        tvMessage.setText("Are you sure you want to delete\n\"" + workoutName + "\"?");

        return new AlertDialog.Builder(requireContext(), R.style.CustomDialog)
                .setView(view)
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (listener != null) listener.onConfirmDelete(workoutId, position);
                })
                .setNegativeButton("Cancel", null)
                .create();
    }
}
