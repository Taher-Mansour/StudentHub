
package com.example.gestioncomptes;

import android.content.Intent;
import android.os.Bundle;
import android.content.res.ColorStateList;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestioncomptes.models.Subject;
import com.example.gestioncomptes.models.Task;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

public class TasksActivity extends AppCompatActivity {

    private RecyclerView rvTasks;
    private TextView tvEmptyTasks;

    private TextView tvCountTodo;
    private TextView tvCountInProgress;
    private TextView tvCountCompleted;

    private Button btnAddTask;

    private ChipGroup chipStatusFilter;
    private ChipGroup chipSubjectFilter;

    private DatabaseHelper databaseHelper;
    private TaskAdapter taskAdapter;

    private int userId;

    private ArrayList<Task> allTasks;
    private ArrayList<Subject> subjects;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);
        BottomNavigation.configure(this, BottomNavigation.TAB_TASKS);

        userId = getIntent().getIntExtra("USER_ID", -1);

        databaseHelper = new DatabaseHelper(this);

        rvTasks = findViewById(R.id.rvTasks);
        tvEmptyTasks = findViewById(R.id.tvEmptyTasks);

        tvCountTodo = findViewById(R.id.tvCountTodo);
        tvCountInProgress = findViewById(R.id.tvCountInProgress);
        tvCountCompleted = findViewById(R.id.tvCountCompleted);

        btnAddTask = findViewById(R.id.btnAddTask);

        chipStatusFilter = findViewById(R.id.chipStatusFilter);
        chipSubjectFilter = findViewById(R.id.chipSubjectFilter);

        rvTasks.setLayoutManager(new LinearLayoutManager(this));

        configurerFiltreStatut();

        if (userId != -1) {
            configurerFiltreMatiere();
        }

        btnAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(
                    TasksActivity.this,
                    AddTaskActivity.class
            );

            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && rvTasks != null) {
            afficherTaches();
        }
    }

    private void configurerFiltreStatut() {
        String[] filterOptions = {
                getString(R.string.filter_all),
                getString(R.string.status_todo),
                getString(R.string.status_in_progress),
                getString(R.string.status_completed)
        };

        for (int i = 0; i < filterOptions.length; i++) {
            Chip chip = creerChipFiltre(filterOptions[i], i);
            chipStatusFilter.addView(chip);
            if (i == 0) chipStatusFilter.check(chip.getId());
        }
        chipStatusFilter.setOnCheckedStateChangeListener(
                (group, checkedIds) -> filtrerTaches()
        );
    }

    private void configurerFiltreMatiere() {
        subjects = databaseHelper.getSubjectsByUserId(userId);
        if (subjects == null) subjects = new ArrayList<>();

        Chip toutesLesMatieres = creerChipFiltre(
                getString(R.string.filter_all_subjects), 0
        );
        chipSubjectFilter.addView(toutesLesMatieres);
        chipSubjectFilter.check(toutesLesMatieres.getId());

        for (int i = 0; i < subjects.size(); i++) {
            Chip chip = creerChipFiltre(subjects.get(i).getName(), i + 1);
            chipSubjectFilter.addView(chip);
        }
        chipSubjectFilter.setOnCheckedStateChangeListener(
                (group, checkedIds) -> filtrerTaches()
        );
    }

    private Chip creerChipFiltre(String texte, int option) {
        Chip chip = new Chip(this);
        chip.setId(View.generateViewId());
        chip.setText(texte);
        chip.setTag(option);
        chip.setCheckable(true);
        chip.setClickable(true);
        chip.setEnsureMinTouchTargetSize(false);
        chip.setChipMinHeight(dp(38));
        chip.setChipCornerRadius(dp(22));
        chip.setChipStrokeWidth(dp(1));
        chip.setTextSize(13);

        int[][] states = {
                new int[]{android.R.attr.state_checked},
                new int[]{}
        };
        chip.setChipBackgroundColor(new ColorStateList(states, new int[]{
                getColor(R.color.brand_primary), getColor(R.color.surface)
        }));
        chip.setTextColor(new ColorStateList(states, new int[]{
                getColor(R.color.white), getColor(R.color.text_secondary)
        }));
        chip.setChipStrokeColor(new ColorStateList(states, new int[]{
                getColor(R.color.brand_primary), getColor(R.color.outline)
        }));
        return chip;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void afficherTaches() {

        if (userId == -1) {
            rvTasks.setVisibility(View.GONE);
            tvEmptyTasks.setVisibility(View.VISIBLE);
            tvEmptyTasks.setText(R.string.user_not_found);
            return;
        }

        allTasks = databaseHelper.getTasksByUserId(userId);

        calculerCompteurs();

        filtrerTaches();
    }

    // Calculer les compteurs à partir de toutes les tâches
    private void calculerCompteurs() {

        int todo = 0;
        int inProgress = 0;
        int completed = 0;

        for (Task task : allTasks) {

            String status = task.getStatus();

            if (getString(R.string.status_todo).equals(status)) {
                todo++;

            } else if (getString(R.string.status_in_progress).equals(status)) {
                inProgress++;

            } else if (getString(R.string.status_completed).equals(status)) {
                completed++;
            }
        }

        tvCountTodo.setText(String.valueOf(todo));
        tvCountInProgress.setText(String.valueOf(inProgress));
        tvCountCompleted.setText(String.valueOf(completed));
    }

    private void filtrerTaches() {

        if (allTasks == null || chipStatusFilter == null
                || chipSubjectFilter == null) {
            return;
        }

        if (allTasks.isEmpty()) {
            rvTasks.setVisibility(View.GONE);
            tvEmptyTasks.setVisibility(View.VISIBLE);
            tvEmptyTasks.setText(R.string.no_tasks_registered);
            return;
        }

        Chip selectedStatus = chipStatusFilter.findViewById(
                chipStatusFilter.getCheckedChipId()
        );
        Chip selectedSubject = chipSubjectFilter.findViewById(
                chipSubjectFilter.getCheckedChipId()
        );
        int statusPosition = selectedStatus == null ? 0 : (int) selectedStatus.getTag();
        int subjectPosition = selectedSubject == null ? 0 : (int) selectedSubject.getTag();

        ArrayList<Task> filteredTasks = new ArrayList<>();

        for (Task task : allTasks) {

            boolean matchesStatus = false;
            boolean matchesSubject = false;

            String status = task.getStatus();

            // Filtre par statut
            switch (statusPosition) {

                case 0:
                    matchesStatus = true;
                    break;

                case 1:
                    matchesStatus = getString(R.string.status_todo)
                            .equals(status);
                    break;

                case 2:
                    matchesStatus = getString(R.string.status_in_progress)
                            .equals(status);
                    break;

                case 3:
                    matchesStatus = getString(R.string.status_completed)
                            .equals(status);
                    break;
            }

            // Filtre par matière
            if (subjectPosition == 0) {

                matchesSubject = true;

            } else if (subjectPosition > 0
                    && subjectPosition <= subjects.size()) {

                int selectedSubjectId =
                        subjects.get(subjectPosition - 1).getId();

                matchesSubject =
                        task.getSubjectId() == selectedSubjectId;
            }

            if (matchesStatus && matchesSubject) {
                filteredTasks.add(task);
            }
        }

        // Tri par date limite croissante
        Collections.sort(filteredTasks, (task1, task2) -> {

            SimpleDateFormat format =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);

            format.setLenient(false);

            try {
                Date date1 = format.parse(task1.getDueDate());
                Date date2 = format.parse(task2.getDueDate());

                if (date1 == null && date2 == null) {
                    return 0;
                }

                if (date1 == null) {
                    return 1;
                }

                if (date2 == null) {
                    return -1;
                }

                return date1.compareTo(date2);

            } catch (ParseException e) {
                return 0;
            }
        });

        // Affichage des résultats
        if (filteredTasks.isEmpty()) {

            rvTasks.setVisibility(View.GONE);
            tvEmptyTasks.setVisibility(View.VISIBLE);
            tvEmptyTasks.setText(R.string.no_tasks_for_filter);

        } else {

            rvTasks.setVisibility(View.VISIBLE);
            tvEmptyTasks.setVisibility(View.GONE);

            taskAdapter = new TaskAdapter(filteredTasks, userId);
            rvTasks.setAdapter(taskAdapter);
        }
    }
}
