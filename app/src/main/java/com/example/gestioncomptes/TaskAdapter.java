
package com.example.gestioncomptes;

import android.content.res.ColorStateList;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestioncomptes.models.Task;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private final ArrayList<Task> tasks;
    private final int userId;

    public TaskAdapter(ArrayList<Task> tasks, int userId) {
        this.tasks = tasks;
        this.userId = userId;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);

        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull TaskViewHolder holder,
            int position
    ) {

        Task task = tasks.get(position);

        holder.tvTitle.setText(task.getTitle());

        String description = task.getDescription();

        if (description == null || description.trim().isEmpty()) {
            holder.tvDescription.setVisibility(View.GONE);
        } else {
            holder.tvDescription.setVisibility(View.VISIBLE);
            holder.tvDescription.setText(description);
        }

        String dueDate = task.getDueDate();

        holder.tvPriority.setText(
                holder.itemView.getContext().getString(
                        R.string.task_priority_label,
                        TaskValues.priorityForDisplay(
                                holder.itemView.getContext(), task.getPriority()
                        )
                )
        );

        holder.tvStatus.setText(TaskValues.statusForDisplay(
                holder.itemView.getContext(), task.getStatus()
        ));
        appliquerCouleurPriorite(holder.tvPriority, task.getPriority());
        appliquerCouleurStatut(holder.tvStatus, task.getStatus());

        boolean overdue = estEnRetard(task, holder.itemView);
        CardView taskCard = (CardView) holder.itemView;

        if (overdue) {
            holder.tvDate.setText(
                    holder.itemView.getContext().getString(
                            R.string.task_overdue_label,
                            dueDate
                    )
            );

            holder.tvDate.setTextColor(holder.itemView.getContext().getColor(R.color.subject_delete));

            taskCard.setCardBackgroundColor(holder.itemView.getContext().getColor(R.color.error_surface));

        } else {
            holder.tvDate.setText(
                    holder.itemView.getContext().getString(
                            R.string.task_date_label,
                            dueDate
                    )
            );

            holder.tvDate.setTextColor(holder.originalDateColor);

            taskCard.setCardBackgroundColor(holder.itemView.getContext().getColor(R.color.surface));
        }

        holder.itemView.setOnClickListener(v -> {

            Intent intent = new Intent(
                    v.getContext(),
                    TaskDetailsActivity.class
            );

            intent.putExtra("TASK_ID", task.getId());
            intent.putExtra("USER_ID", userId);

            v.getContext().startActivity(intent);
        });
    }

    private void appliquerCouleurPriorite(TextView badge, String priority) {
        String storedPriority = TaskValues.priorityForStorage(priority);
        int background;
        int foreground;

        if (TaskValues.PRIORITY_LOW.equals(storedPriority)) {
            background = R.color.success_surface;
            foreground = R.color.success;
        } else if (TaskValues.PRIORITY_MEDIUM.equals(storedPriority)) {
            background = R.color.warning_surface;
            foreground = R.color.warning;
        } else if (TaskValues.PRIORITY_HIGH.equals(storedPriority)) {
            background = R.color.error_surface;
            foreground = R.color.subject_delete;
        } else {
            background = R.color.outline;
            foreground = R.color.text_secondary;
        }
        appliquerBadge(badge, background, foreground);
    }

    private void appliquerCouleurStatut(TextView badge, String status) {
        String storedStatus = TaskValues.statusForStorage(status);
        int background;
        int foreground;

        if (TaskValues.STATUS_TODO.equals(storedStatus)) {
            background = R.color.brand_primary_light;
            foreground = R.color.brand_primary;
        } else if (TaskValues.STATUS_IN_PROGRESS.equals(storedStatus)) {
            background = R.color.warning_surface;
            foreground = R.color.warning;
        } else if (TaskValues.STATUS_COMPLETED.equals(storedStatus)) {
            background = R.color.success_surface;
            foreground = R.color.success;
        } else {
            background = R.color.outline;
            foreground = R.color.text_secondary;
        }
        appliquerBadge(badge, background, foreground);
    }

    private void appliquerBadge(TextView badge, int backgroundColor, int textColor) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(badge.getContext().getColor(backgroundColor));
        background.setCornerRadius(dp(badge, 22));
        badge.setBackground(background);
        badge.setTextColor(badge.getContext().getColor(textColor));
        int horizontal = dp(badge, 10);
        int vertical = dp(badge, 5);
        badge.setPadding(horizontal, vertical, horizontal, vertical);
    }

    private int dp(View view, int value) {
        return (int) (value * view.getResources().getDisplayMetrics().density + 0.5f);
    }

    private boolean estEnRetard(Task task, View view) {

        String status = task.getStatus();

        if (TaskValues.STATUS_COMPLETED.equals(TaskValues.statusForStorage(status))) {
            return false;
        }

        String dueDate = task.getDueDate();

        if (dueDate == null || dueDate.trim().isEmpty()) {
            return false;
        }

        SimpleDateFormat format =
                new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);

        format.setLenient(false);

        try {
            Date taskDate = format.parse(dueDate);
            Date today = format.parse(format.format(new Date()));

            return taskDate != null
                    && today != null
                    && taskDate.before(today);

        } catch (ParseException e) {
            return false;
        }
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle;
        TextView tvDescription;
        TextView tvDate;
        TextView tvPriority;
        TextView tvStatus;

        ColorStateList originalDateColor;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvDescription = itemView.findViewById(R.id.tvTaskDescription);
            tvDate = itemView.findViewById(R.id.tvTaskDate);
            tvPriority = itemView.findViewById(R.id.tvTaskPriority);
            tvStatus = itemView.findViewById(R.id.tvTaskStatus);

            originalDateColor = tvDate.getTextColors();
        }
    }
}
