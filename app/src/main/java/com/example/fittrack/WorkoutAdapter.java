package com.example.fittrack;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class WorkoutAdapter extends RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder> {

    // ── Callbacks ─────────────────────────────────────────────────
    public interface OnItemClickListener {
        void onItemClick(Workout workout);
    }
    public interface OnDeleteClickListener {
        void onDeleteClick(Workout workout, int position);
    }

    private final Context              context;
    private       List<Workout>        workoutList;
    private final OnItemClickListener  itemListener;
    private final OnDeleteClickListener deleteListener;

    // ── Constructor ───────────────────────────────────────────────
    public WorkoutAdapter(Context context,
                          List<Workout> workoutList,
                          OnItemClickListener itemListener,
                          OnDeleteClickListener deleteListener) {
        this.context        = context;
        this.workoutList    = workoutList;
        this.itemListener   = itemListener;
        this.deleteListener = deleteListener;
    }

    // ══════════════════════════════════════════════════════════════
    //  ViewHolder
    // ══════════════════════════════════════════════════════════════
    public static class WorkoutViewHolder extends RecyclerView.ViewHolder {
        TextView  tvWorkoutName;
        TextView  tvWorkoutType;
        TextView  tvDuration;
        TextView  tvCalories;
        TextView  tvDate;
        TextView  tvTypeIcon;
        ImageButton btnDelete;

        public WorkoutViewHolder(@NonNull View itemView) {
            super(itemView);
            tvWorkoutName = itemView.findViewById(R.id.tvWorkoutName);
            tvWorkoutType = itemView.findViewById(R.id.tvWorkoutType);
            tvDuration    = itemView.findViewById(R.id.tvDuration);
            tvCalories    = itemView.findViewById(R.id.tvCalories);
            tvDate        = itemView.findViewById(R.id.tvDate);
            tvTypeIcon    = itemView.findViewById(R.id.tvTypeIcon);
            btnDelete     = itemView.findViewById(R.id.btnDelete);
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  RecyclerView.Adapter overrides
    // ══════════════════════════════════════════════════════════════
    @NonNull
    @Override
    public WorkoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_workout, parent, false);
        return new WorkoutViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkoutViewHolder holder, int position) {
        Workout workout = workoutList.get(position);

        holder.tvWorkoutName.setText(workout.getName());
        holder.tvWorkoutType.setText(workout.getType());
        holder.tvDuration.setText(workout.getDuration() + " min");
        holder.tvCalories.setText(workout.getCalories() + " kcal");
        holder.tvDate.setText(workout.getDate());

        // Emoji icon based on workout type
        String type = workout.getType() != null ? workout.getType().toLowerCase() : "";
        String icon;
        switch (type) {
            case "running":   icon = "🏃"; break;
            case "cycling":   icon = "🚴"; break;
            case "swimming":  icon = "🏊"; break;
            case "yoga":      icon = "🧘"; break;
            case "strength":  icon = "🏋️"; break;
            case "hiit":      icon = "⚡"; break;
            case "walking":   icon = "🚶"; break;
            default:          icon = "💪"; break;
        }
        holder.tvTypeIcon.setText(icon);

        // Click → detail screen
        holder.itemView.setOnClickListener(v -> {
            if (itemListener != null) itemListener.onItemClick(workout);
        });

        // Delete button → confirmation dialog
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onDeleteClick(workout, holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() {
        return workoutList == null ? 0 : workoutList.size();
    }

    // ══════════════════════════════════════════════════════════════
    //  Public helpers
    // ══════════════════════════════════════════════════════════════
    public void updateList(List<Workout> newList) {
        this.workoutList = newList;
        notifyDataSetChanged();
    }

    public void removeItem(int position) {
        workoutList.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, workoutList.size());
    }
}
