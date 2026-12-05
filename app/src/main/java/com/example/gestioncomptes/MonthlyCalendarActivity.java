package com.example.gestioncomptes;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gestioncomptes.models.Subject;
import com.example.gestioncomptes.models.Task;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MonthlyCalendarActivity extends AppCompatActivity {

    private TextView tvMonthYear;
    private TextView tvSelectedDate;
    private TextView tvNoTasksSelectedDate;
    private LinearLayout layoutWeekdayHeaders;
    private LinearLayout layoutSelectedDateTasks;
    private GridLayout monthCalendarGrid;
    private Button btnAddTaskForSelectedDate;

    private DatabaseHelper databaseHelper;
    private int userId;
    private Calendar selectedDate;
    private Calendar displayedMonth;
    private Map<String, ArrayList<Task>> tasksByDate = new HashMap<>();
    private Map<Integer, String> subjectNames = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_monthly_calendar);
        BottomNavigation.configure(this, BottomNavigation.TAB_CALENDAR);

        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, R.string.user_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        databaseHelper = new DatabaseHelper(this);
        tvMonthYear = findViewById(R.id.tvMonthYear);
        tvSelectedDate = findViewById(R.id.tvSelectedCalendarDate);
        tvNoTasksSelectedDate = findViewById(R.id.tvNoTasksSelectedDate);
        layoutWeekdayHeaders = findViewById(R.id.layoutWeekdayHeaders);
        layoutSelectedDateTasks = findViewById(R.id.layoutSelectedDateTasks);
        monthCalendarGrid = findViewById(R.id.monthCalendarGrid);
        btnAddTaskForSelectedDate = findViewById(R.id.btnAddTaskForSelectedDate);

        selectedDate = startOfDay(Calendar.getInstance());
        displayedMonth = firstOfMonth(selectedDate);
        creerEnTetesJours();
        configurerNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (databaseHelper != null && monthCalendarGrid != null) {
            actualiserCalendrier();
        }
    }

    private void configurerNavigation() {
        findViewById(R.id.btnPreviousMonth).setOnClickListener(v -> changerMois(-1));
        findViewById(R.id.btnNextMonth).setOnClickListener(v -> changerMois(1));
        findViewById(R.id.btnToday).setOnClickListener(v -> {
            selectedDate = startOfDay(Calendar.getInstance());
            displayedMonth = firstOfMonth(selectedDate);
            actualiserCalendrier();
        });
        btnAddTaskForSelectedDate.setOnClickListener(v -> ouvrirAjoutTache());
    }

    private void changerMois(int delta) {
        int preferredDay = selectedDate.get(Calendar.DAY_OF_MONTH);
        Calendar targetMonth = firstOfMonth(displayedMonth);
        targetMonth.add(Calendar.MONTH, delta);
        selectedDate = (Calendar) targetMonth.clone();
        selectedDate.set(Calendar.DAY_OF_MONTH, Math.min(
                preferredDay, targetMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
        ));
        displayedMonth = targetMonth;
        actualiserCalendrier();
    }

    private void actualiserCalendrier() {
        chargerDonnees();
        afficherMois();
        afficherTachesDateSelectionnee();
        mettreAJourAjoutDate();
    }

    private void chargerDonnees() {
        tasksByDate.clear();
        subjectNames.clear();

        ArrayList<Subject> subjects = databaseHelper.getSubjectsByUserId(userId);
        if (subjects != null) {
            for (Subject subject : subjects) {
                subjectNames.put(subject.getId(), subject.getName());
            }
        }

        ArrayList<Task> tasks = databaseHelper.getTasksByUserId(userId);
        if (tasks == null) return;
        for (Task task : tasks) {
            Calendar dueDate = parseIsoDate(task.getDueDate());
            if (dueDate == null) continue;
            tasksByDate.computeIfAbsent(dateKey(dueDate), ignored -> new ArrayList<>()).add(task);
        }

        Comparator<Task> order = (first, second) -> {
            int priorityOrder = Integer.compare(priorityRank(first), priorityRank(second));
            if (priorityOrder != 0) return priorityOrder;
            String firstTitle = first.getTitle() == null ? "" : first.getTitle();
            String secondTitle = second.getTitle() == null ? "" : second.getTitle();
            int titleOrder = String.CASE_INSENSITIVE_ORDER.compare(firstTitle, secondTitle);
            return titleOrder != 0 ? titleOrder : Integer.compare(first.getId(), second.getId());
        };
        for (ArrayList<Task> dayTasks : tasksByDate.values()) {
            Collections.sort(dayTasks, order);
        }
    }

    private void afficherMois() {
        SimpleDateFormat monthFormat = new SimpleDateFormat("MMMM yyyy", getLocale());
        tvMonthYear.setText(capitaliser(monthFormat.format(displayedMonth.getTime())));

        ArrayList<Calendar> gridDates = MonthlyCalendarUtils.getMonthGridDays(
                displayedMonth.get(Calendar.YEAR), displayedMonth.get(Calendar.MONTH) + 1
        );
        int rowCount = gridDates.size() / 7;
        monthCalendarGrid.removeAllViews();
        monthCalendarGrid.setRowCount(rowCount);

        LayoutInflater inflater = LayoutInflater.from(this);
        Calendar today = startOfDay(Calendar.getInstance());
        for (int index = 0; index < gridDates.size(); index++) {
            Calendar date = gridDates.get(index);
            View cell = inflater.inflate(R.layout.item_calendar_cell, monthCalendarGrid, false);
            remplirCellule(cell, date, today);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(index / 7),
                    GridLayout.spec(index % 7, 1f)
            );
            params.width = 0;
            params.height = dp(68);
            params.setMargins(dp(1), dp(1), dp(1), dp(1));
            monthCalendarGrid.addView(cell, params);
        }
    }

    private void creerEnTetesJours() {
        layoutWeekdayHeaders.removeAllViews();
        Calendar monday = Calendar.getInstance();
        monday.clear();
        monday.set(2024, Calendar.JANUARY, 1); // Monday, used only to obtain localized weekday labels.
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", getLocale());
        for (int i = 0; i < 7; i++) {
            TextView label = new TextView(this);
            label.setLayoutParams(new LinearLayout.LayoutParams(0, dp(30), 1f));
            label.setGravity(android.view.Gravity.CENTER);
            label.setText(capitaliser(dayFormat.format(monday.getTime())));
            label.setTextColor(getColor(R.color.text_secondary));
            label.setTextSize(10);
            label.setTypeface(null, android.graphics.Typeface.BOLD);
            layoutWeekdayHeaders.addView(label);
            monday.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    private void remplirCellule(View cell, Calendar date, Calendar today) {
        TextView number = cell.findViewById(R.id.tvCalendarCellDayNumber);
        LinearLayout indicators = cell.findViewById(R.id.layoutCalendarCellIndicators);
        TextView more = cell.findViewById(R.id.tvCalendarCellMore);
        boolean inDisplayedMonth = date.get(Calendar.MONTH) == displayedMonth.get(Calendar.MONTH)
                && date.get(Calendar.YEAR) == displayedMonth.get(Calendar.YEAR);
        boolean selected = sameDay(date, selectedDate);
        boolean isToday = sameDay(date, today);

        number.setText(String.valueOf(date.get(Calendar.DAY_OF_MONTH)));
        number.setTextColor(getColor(inDisplayedMonth
                ? R.color.text_primary
                : R.color.text_muted));
        number.setTypeface(null, selected || isToday
                ? android.graphics.Typeface.BOLD
                : android.graphics.Typeface.NORMAL);
        appliquerStyleCellule(cell, number, selected, isToday);

        ArrayList<Task> tasks = tasksByDate.getOrDefault(dateKey(date), new ArrayList<>());
        indicators.removeAllViews();
        int visibleIndicators = Math.min(3, tasks.size());
        for (int i = 0; i < visibleIndicators; i++) {
            View dot = new View(this);
            LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dp(6), dp(6));
            dotParams.setMargins(dp(2), 0, dp(2), 0);
            dot.setLayoutParams(dotParams);
            GradientDrawable dotShape = new GradientDrawable();
            dotShape.setShape(GradientDrawable.OVAL);
            dotShape.setColor(taskColor(tasks.get(i), today));
            dot.setBackground(dotShape);
            indicators.addView(dot);
        }
        int remainingCount = tasks.size() - visibleIndicators;
        if (remainingCount > 0) {
            more.setText(getString(R.string.calendar_more_tasks, remainingCount));
            more.setVisibility(View.VISIBLE);
        } else {
            more.setVisibility(View.GONE);
        }

        cell.setContentDescription(descriptionCell(date, tasks.size(), selected, isToday));
        cell.setOnClickListener(v -> selectionnerDate(date));
    }

    private void appliquerStyleCellule(View cell, TextView number, boolean selected, boolean today) {
        GradientDrawable cellShape = new GradientDrawable();
        cellShape.setCornerRadius(dp(9));
        if (selected) {
            cellShape.setColor(getColor(R.color.brand_primary_light));
            cellShape.setStroke(dp(1), getColor(R.color.brand_primary));
            GradientDrawable numberShape = new GradientDrawable();
            numberShape.setShape(GradientDrawable.OVAL);
            numberShape.setColor(getColor(R.color.brand_primary));
            number.setBackground(numberShape);
            number.setTextColor(getColor(R.color.white));
        } else if (today) {
            cellShape.setColor(getColor(R.color.surface));
            cellShape.setStroke(dp(1), getColor(R.color.brand_primary));
            GradientDrawable numberShape = new GradientDrawable();
            numberShape.setShape(GradientDrawable.OVAL);
            numberShape.setColor(getColor(R.color.brand_primary_light));
            number.setBackground(numberShape);
            number.setTextColor(getColor(R.color.brand_primary));
        } else {
            cellShape.setColor(getColor(R.color.surface));
            cellShape.setStroke(dp(1), getColor(R.color.outline));
            number.setBackground(null);
        }
        cell.setBackground(cellShape);
    }

    private void afficherTachesDateSelectionnee() {
        SimpleDateFormat selectedFormat = new SimpleDateFormat("EEEE d MMMM yyyy", getLocale());
        tvSelectedDate.setText(capitaliser(selectedFormat.format(selectedDate.getTime())));
        btnAddTaskForSelectedDate.setText(getString(
                R.string.calendar_add_for_selected_date,
                new SimpleDateFormat("d MMM", getLocale()).format(selectedDate.getTime())
        ));

        layoutSelectedDateTasks.removeAllViews();
        ArrayList<Task> tasks = tasksByDate.getOrDefault(dateKey(selectedDate), new ArrayList<>());
        if (tasks.isEmpty()) {
            tvNoTasksSelectedDate.setVisibility(View.VISIBLE);
            return;
        }
        tvNoTasksSelectedDate.setVisibility(View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        Calendar today = startOfDay(Calendar.getInstance());
        for (Task task : tasks) {
            View item = inflater.inflate(R.layout.item_calendar_task, layoutSelectedDateTasks, false);
            remplirTache(item, task, today);
            item.setOnClickListener(v -> ouvrirDetailsTache(task));
            layoutSelectedDateTasks.addView(item);
        }
    }

    private void mettreAJourAjoutDate() {
        Calendar today = startOfDay(Calendar.getInstance());
        boolean canCreate = !selectedDate.before(today);
        btnAddTaskForSelectedDate.setEnabled(canCreate);
        btnAddTaskForSelectedDate.setAlpha(canCreate ? 1f : 0.5f);
    }

    private void remplirTache(View item, Task task, Calendar today) {
        TextView title = item.findViewById(R.id.tvCalendarTaskTitle);
        TextView subject = item.findViewById(R.id.tvCalendarTaskSubject);
        TextView priority = item.findViewById(R.id.tvCalendarTaskPriority);
        TextView status = item.findViewById(R.id.tvCalendarTaskStatus);
        TextView overdue = item.findViewById(R.id.tvCalendarTaskOverdue);

        title.setText(task.getTitle());
        String subjectName = subjectNames.get(task.getSubjectId());
        subject.setText(subjectName == null || subjectName.trim().isEmpty()
                ? getString(R.string.calendar_unknown_subject)
                : subjectName);

        String storedPriority = TaskValues.priorityForStorage(task.getPriority());
        priority.setText(getString(R.string.task_priority_label,
                TaskValues.priorityForDisplay(this, task.getPriority())));
        if (TaskValues.PRIORITY_HIGH.equals(storedPriority)) {
            appliquerBadge(priority, R.color.error_surface, R.color.subject_delete);
        } else if (TaskValues.PRIORITY_MEDIUM.equals(storedPriority)) {
            appliquerBadge(priority, R.color.warning_surface, R.color.warning);
        } else {
            appliquerBadge(priority, R.color.success_surface, R.color.success);
        }

        String storedStatus = TaskValues.statusForStorage(task.getStatus());
        status.setText(TaskValues.statusForDisplay(this, task.getStatus()));
        if (TaskValues.STATUS_COMPLETED.equals(storedStatus)) {
            appliquerBadge(status, R.color.success_surface, R.color.success);
        } else if (TaskValues.STATUS_IN_PROGRESS.equals(storedStatus)) {
            appliquerBadge(status, R.color.warning_surface, R.color.warning);
        } else {
            appliquerBadge(status, R.color.calendar_todo_surface, R.color.calendar_todo_blue);
        }

        Calendar dueDate = parseIsoDate(task.getDueDate());
        boolean taskIsOverdue = dueDate != null && dueDate.before(today)
                && !TaskValues.STATUS_COMPLETED.equals(storedStatus);
        overdue.setVisibility(taskIsOverdue ? View.VISIBLE : View.GONE);
        if (taskIsOverdue) appliquerBadge(overdue, R.color.error_surface, R.color.subject_delete);
        item.setOnClickListener(v -> ouvrirDetailsTache(task));
    }

    private void appliquerBadge(TextView badge, int backgroundColor, int textColor) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(getColor(backgroundColor));
        shape.setCornerRadius(dp(20));
        badge.setBackground(shape);
        badge.setTextColor(getColor(textColor));
    }

    private int taskColor(Task task, Calendar today) {
        Calendar dueDate = parseIsoDate(task.getDueDate());
        String status = TaskValues.statusForStorage(task.getStatus());
        if (dueDate != null && dueDate.before(today)
                && !TaskValues.STATUS_COMPLETED.equals(status)) {
            return getColor(R.color.subject_delete);
        }
        if (TaskValues.STATUS_COMPLETED.equals(status)) return getColor(R.color.success);
        if (TaskValues.STATUS_IN_PROGRESS.equals(status)) return getColor(R.color.warning);
        return getColor(R.color.calendar_todo_blue);
    }

    private String descriptionCell(Calendar date, int taskCount, boolean selected, boolean today) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE d MMMM yyyy", getLocale());
        StringBuilder description = new StringBuilder(capitaliser(dateFormat.format(date.getTime())));
        if (today) description.append(", ").append(getString(R.string.calendar_today));
        if (selected) description.append(", ").append(getString(R.string.calendar_selected));
        description.append(", ").append(taskCount).append(' ')
                .append(getString(taskCount == 1
                        ? R.string.calendar_accessibility_one_task
                        : R.string.calendar_accessibility_many_tasks));
        return description.toString();
    }

    private void selectionnerDate(Calendar date) {
        selectedDate = startOfDay(date);
        displayedMonth = firstOfMonth(date);
        actualiserCalendrier();
    }

    private void ouvrirAjoutTache() {
        Intent intent = new Intent(this, AddTaskActivity.class);
        intent.putExtra("USER_ID", userId);
        intent.putExtra(AddTaskActivity.EXTRA_DUE_DATE, dateKey(selectedDate));
        startActivity(intent);
    }

    private void ouvrirDetailsTache(Task task) {
        Intent intent = new Intent(this, TaskDetailsActivity.class);
        intent.putExtra("TASK_ID", task.getId());
        intent.putExtra("USER_ID", userId);
        startActivity(intent);
    }

    private int priorityRank(Task task) {
        String priority = TaskValues.priorityForStorage(task.getPriority());
        if (TaskValues.PRIORITY_HIGH.equals(priority)) return 0;
        if (TaskValues.PRIORITY_MEDIUM.equals(priority)) return 1;
        return 2;
    }

    private Calendar parseIsoDate(String value) {
        if (value == null || !value.matches("\\d{4}-\\d{2}-\\d{2}")) return null;
        try {
            int year = Integer.parseInt(value.substring(0, 4));
            int month = Integer.parseInt(value.substring(5, 7));
            int day = Integer.parseInt(value.substring(8, 10));
            Calendar date = Calendar.getInstance();
            date.clear();
            date.setLenient(false);
            date.set(year, month - 1, day, 0, 0, 0);
            date.set(Calendar.MILLISECOND, 0);
            date.getTimeInMillis();
            return date;
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private Calendar firstOfMonth(Calendar value) {
        Calendar month = startOfDay(value);
        month.set(Calendar.DAY_OF_MONTH, 1);
        return month;
    }

    private Calendar startOfDay(Calendar value) {
        Calendar day = (Calendar) value.clone();
        day.set(Calendar.HOUR_OF_DAY, 0);
        day.set(Calendar.MINUTE, 0);
        day.set(Calendar.SECOND, 0);
        day.set(Calendar.MILLISECOND, 0);
        return day;
    }

    private String dateKey(Calendar date) {
        return String.format(Locale.ROOT, "%04d-%02d-%02d",
                date.get(Calendar.YEAR), date.get(Calendar.MONTH) + 1,
                date.get(Calendar.DAY_OF_MONTH));
    }

    private boolean sameDay(Calendar first, Calendar second) {
        return first.get(Calendar.YEAR) == second.get(Calendar.YEAR)
                && first.get(Calendar.DAY_OF_YEAR) == second.get(Calendar.DAY_OF_YEAR);
    }

    private String capitaliser(String value) {
        if (value == null || value.isEmpty()) return value;
        return value.substring(0, 1).toUpperCase(getLocale()) + value.substring(1);
    }

    private Locale getLocale() {
        return getResources().getConfiguration().getLocales().get(0);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
