
package com.example.gestioncomptes;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestioncomptes.models.Subject;

import java.util.ArrayList;

public class SubjectAdapter
        extends RecyclerView.Adapter<SubjectAdapter.SubjectViewHolder> {

    private ArrayList<Subject> subjects;
    private final OnSubjectClickListener listener;

    // Interface pour gérer le clic sur une matière
    public interface OnSubjectClickListener {
        void onSubjectClick(Subject subject);
    }

    public SubjectAdapter(
            ArrayList<Subject> subjects,
            OnSubjectClickListener listener) {

        this.subjects = subjects;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SubjectViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subject, parent, false);

        return new SubjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull SubjectViewHolder holder, int position) {

        Subject subject = subjects.get(position);

        holder.tvSubjectName.setText(subject.getName());

        holder.tvSubjectCode.setText(
                holder.itemView.getContext().getString(
                        R.string.subject_code_value,
                        subject.getCode()
                )
        );

        String teacher = subject.getTeacher();

        if (teacher == null || teacher.trim().isEmpty()) {
            teacher = holder.itemView.getContext()
                    .getString(R.string.subject_teacher_unknown);

            holder.tvSubjectTeacher.setText(teacher);

        } else {
            holder.tvSubjectTeacher.setText(
                    holder.itemView.getContext().getString(
                            R.string.subject_teacher_value,
                            teacher
                    )
            );
        }

        // Ouvrir les détails au clic sur la carte
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSubjectClick(subject);
            }
        });
    }

    @Override
    public int getItemCount() {
        return subjects.size();
    }

    // Actualiser la liste
    public void updateSubjects(ArrayList<Subject> newSubjects) {
        subjects.clear();
        subjects.addAll(newSubjects);
        notifyDataSetChanged();
    }

    // ViewHolder
    static class SubjectViewHolder extends RecyclerView.ViewHolder {

        TextView tvSubjectName;
        TextView tvSubjectCode;
        TextView tvSubjectTeacher;

        public SubjectViewHolder(@NonNull View itemView) {
            super(itemView);

            tvSubjectName = itemView.findViewById(R.id.tvSubjectName);
            tvSubjectCode = itemView.findViewById(R.id.tvSubjectCode);
            tvSubjectTeacher = itemView.findViewById(R.id.tvSubjectTeacher);
        }
    }
}
