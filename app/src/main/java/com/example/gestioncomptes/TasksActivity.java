
package com.example.gestioncomptes;

import android.content.Intent;
import android.os.Bundle;
import android.content.res.ColorStateList;
import android.view.View;
import android.widget.Button;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestioncomptes.models.Subject;
import com.example.gestioncomptes.models.Task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class TasksActivity extends AppCompatActivity {

    private RecyclerView rvTasks;
    private TextView tvEmptyTasks;

    private TextView tvCountTodo;
    private TextView tvCountInProgress;
    private TextView tvCountCompleted;

    private Button btnAddTask;
    private Button btnToggleFilters;
    private View filterOptions;

    private ChipGroup chipStatusFilter;
    private AutoCompleteTextView dropdownSubjectFilter;
    private int selectedSubjectId = 0;
    private ChipGroup chipSortOrder;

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
        btnToggleFilters = findViewById(R.id.btnToggleFilters);
        filterOptions = findViewById(R.id.filterOptions);

        chipStatusFilter = findViewById(R.id.chipStatusFilter);
        dropdownSubjectFilter = findViewById(R.id.dropdownSubjectFilter);
        chipSortOrder = findViewById(R.id.chipSortOrder);

        rvTasks.setLayoutManager(new LinearLayoutManager(this));

        btnToggleFilters.setOnClickListener(v -> {
            boolean show = filterOptions.getVisibility() != View.VISIBLE;
            filterOptions.setVisibility(show ? View.VISIBLE : View.GONE);
            btnToggleFilters.setText(show
                    ? R.string.hide_filters
                    : R.string.show_filters);
        });

        configurerFiltreStatut();
        configurerTri();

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

    private void configurerTri() {
        int[] labels = {
                R.string.task_sort_added,
                R.string.task_sort_chronological,
                R.string.task_sort_due_date
        };

        for (int i = 0; i < labels.length; i++) {
            Chip chip = creerChipFiltre(getString(labels[i]), i);
            chipSortOrder.addView(chip);
            if (i == 0) chipSortOrder.check(chip.getId());
        }
        chipSortOrder.setOnCheckedStateChangeListener(
                (group, checkedIds) -> filtrerTaches()
        );
    }

    private void configurerFiltreMatiere() {
        subjects = databaseHelper.getSubjectsByUserId(userId);
        if (subjects == null) subjects = new ArrayList<>();

        ArrayList<String> subjectNames = new ArrayList<>();
        Map<String, Integer> subjectIdsByLabel = new HashMap<>();
        String allSubjectsLabel = getString(R.string.filter_all_subjects);
        subjectNames.add(allSubjectsLabel);
        subjectIdsByLabel.put(allSubjectsLabel, 0);

        for (Subject subject : subjects) {
            String label = subject.getName();
            if (subjectIdsByLabel.containsKey(label)) {
                label += " (" + subject.getCode() + ")";
            }
            subjectNames.add(label);
            subjectIdsByLabel.put(label, subject.getId());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, subjectNames
        );
        dropdownSubjectFilter.setAdapter(adapter);
        dropdownSubjectFilter.setThreshold(0);
        dropdownSubjectFilter.setText(subjectNames.get(0), false);
        dropdownSubjectFilter.setOnClickListener(v ->
                dropdownSubjectFilter.showDropDown()
        );
        dropdownSubjectFilter.setOnItemClickListener((parent, view, position, id) -> {
            String selectedLabel = (String) parent.getItemAtPosition(position);
            Integer subjectId = subjectIdsByLabel.get(selectedLabel);
            selectedSubjectId = subjectId == null ? 0 : subjectId;
            filtrerTaches();
        });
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

            String status = TaskValues.statusForStorage(task.getStatus());

            if (TaskValues.STATUS_TODO.equals(status)) {
                todo++;

            } else if (TaskValues.STATUS_IN_PROGRESS.equals(status)) {
                inProgress++;

            } else if (TaskValues.STATUS_COMPLETED.equals(status)) {
                completed++;
            }
        }

        tvCountTodo.setText(String.valueOf(todo));
        tvCountInProgress.setText(String.valueOf(inProgress));
        tvCountCompleted.setText(String.valueOf(completed));
    }

    private void filtrerTaches() {

        if (allTasks == null || chipStatusFilter == null
                || dropdownSubjectFilter == null || chipSortOrder == null) {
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
        int statusPosition = selectedStatus == null
                ? 0
                : (int) selectedStatus.getTag();
        int subjectIdFilter = selectedSubjectId;
        Chip selectedSort = chipSortOrder.findViewById(
                chipSortOrder.getCheckedChipId()
        );
        int sortPosition = selectedSort == null ? 0 : (int) selectedSort.getTag();

        ArrayList<Task> filteredTasks = new ArrayList<>();

        for (Task task : allTasks) {

            boolean matchesStatus = false;
            boolean matchesSubject = false;

            String status = TaskValues.statusForStorage(task.getStatus());

            // Filtre par statut
            switch (statusPosition) {

                case 0:
                    matchesStatus = true;
                    break;

                case 1:
                    matchesStatus = TaskValues.STATUS_TODO.equals(status);
                    break;

                case 2:
                    matchesStatus = TaskValues.STATUS_IN_PROGRESS.equals(status);
                    break;

                case 3:
                    matchesStatus = TaskValues.STATUS_COMPLETED.equals(status);
                    break;
            }

            // Filtre par matière
            matchesSubject = subjectIdFilter == 0
                    || task.getSubjectId() == subjectIdFilter;

            if (matchesStatus && matchesSubject) {
                filteredTasks.add(task);
            }
        }

        Collections.sort(filteredTasks,
                (task1, task2) -> comparerTaches(task1, task2, sortPosition));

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

    private int comparerTaches(Task first, Task second, int sortPosition) {
        if (sortPosition == 0) {
            return Integer.compare(second.getId(), first.getId());
        }
        if (sortPosition == 1) {
            return Integer.compare(first.getId(), second.getId());
        }

        String date1 = first.getDueDate();
        String date2 = second.getDueDate();
        boolean hasDate1 = date1 != null && !date1.trim().isEmpty();
        boolean hasDate2 = date2 != null && !date2.trim().isEmpty();
        if (!hasDate1 && !hasDate2) {
            return Integer.compare(second.getId(), first.getId());
        }
        if (!hasDate1) return 1;
        if (!hasDate2) return -1;

        int dateComparison = date1.compareTo(date2);
        return dateComparison != 0
                ? dateComparison
                : Integer.compare(second.getId(), first.getId());
    }
}
