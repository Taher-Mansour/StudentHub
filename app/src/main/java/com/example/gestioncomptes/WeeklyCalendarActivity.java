package com.example.gestioncomptes;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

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

public class WeeklyCalendarActivity extends AppCompatActivity {

    private TextView tvWeekRange;
    private TextView tvCalendarEmptyWeek;
    private LinearLayout layoutCalendarDays;
    private Button btnAddCalendarTask;

    private DatabaseHelper databaseHelper;
    private int userId;
    private Calendar selectedDate;
    private final ArrayList<CardView> dayCards = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weekly_calendar);
        BottomNavigation.configure(this, -1);

        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, R.string.user_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        databaseHelper = new DatabaseHelper(this);
        tvWeekRange = findViewById(R.id.tvWeekRange);
        tvCalendarEmptyWeek = findViewById(R.id.tvCalendarEmptyWeek);
        layoutCalendarDays = findViewById(R.id.layoutCalendarDays);
        btnAddCalendarTask = findViewById(R.id.btnAddCalendarTask);

        selectedDate = debutJour(Calendar.getInstance());
        configurerCommandes();
    }

    private void configurerCommandes() {
        findViewById(R.id.btnPreviousWeek).setOnClickListener(v -> {
            selectedDate.add(Calendar.WEEK_OF_YEAR, -1);
            afficherSemaine();
        });
        findViewById(R.id.btnNextWeek).setOnClickListener(v -> {
            selectedDate.add(Calendar.WEEK_OF_YEAR, 1);
            afficherSemaine();
        });
        findViewById(R.id.btnToday).setOnClickListener(v -> {
            selectedDate = debutJour(Calendar.getInstance());
            afficherSemaine();
        });
        btnAddCalendarTask.setOnClickListener(v -> ouvrirAjoutTache());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (databaseHelper != null && layoutCalendarDays != null) {
            afficherSemaine();
        }
    }

    private void afficherSemaine() {
        Calendar monday = debutSemaine(selectedDate);
        Calendar sunday = (Calendar) monday.clone();
        sunday.add(Calendar.DAY_OF_MONTH, 6);

        SimpleDateFormat rangeFormat = new SimpleDateFormat("d MMM yyyy", getLocale());
        tvWeekRange.setText(getString(
                R.string.calendar_week_range,
                rangeFormat.format(monday.getTime()),
                rangeFormat.format(sunday.getTime())
        ));
        mettreAJourTexteAjout();

        ArrayList<Task> tasks = databaseHelper.getTasksByUserId(userId);
        if (tasks == null) tasks = new ArrayList<>();
        Map<Integer, String> subjectNames = chargerNomsMatieres();
        Map<String, ArrayList<Task>> tasksByDate = regrouperTaches(tasks, monday, sunday);

        int weekTaskCount = 0;
        for (ArrayList<Task> dayTasks : tasksByDate.values()) {
            weekTaskCount += dayTasks.size();
        }
        tvCalendarEmptyWeek.setVisibility(
                weekTaskCount == 0 ? View.VISIBLE : View.GONE
        );

        layoutCalendarDays.removeAllViews();
        dayCards.clear();
        LayoutInflater inflater = LayoutInflater.from(this);
        Calendar day = (Calendar) monday.clone();
        for (int i = 0; i < 7; i++) {
            ajouterJour(inflater, day, tasksByDate.getOrDefault(cleDate(day), new ArrayList<>()), subjectNames);
            day.add(Calendar.DAY_OF_MONTH, 1);
        }
        mettreAJourSelectionJour();
    }

    private Map<Integer, String> chargerNomsMatieres() {
        Map<Integer, String> names = new HashMap<>();
        ArrayList<Subject> subjects = databaseHelper.getSubjectsByUserId(userId);
        if (subjects != null) {
            for (Subject subject : subjects) {
                names.put(subject.getId(), subject.getName());
            }
        }
        return names;
    }

    private void ajouterJour(
            LayoutInflater inflater,
            Calendar date,
            ArrayList<Task> tasks,
            Map<Integer, String> subjectNames
    ) {
        View dayView = inflater.inflate(R.layout.item_calendar_day, layoutCalendarDays, false);
        CardView card = dayView.findViewById(R.id.calendarDayCard);
        View header = dayView.findViewById(R.id.layoutCalendarDayHeader);
        TextView dayName = dayView.findViewById(R.id.tvCalendarDayName);
        TextView dayDate = dayView.findViewById(R.id.tvCalendarDayDate);
        TextView todayBadge = dayView.findViewById(R.id.tvCalendarTodayBadge);
        TextView selectedBadge = dayView.findViewById(R.id.tvCalendarSelectedBadge);
        TextView emptyDay = dayView.findViewById(R.id.tvCalendarEmptyDay);
        LinearLayout taskContainer = dayView.findViewById(R.id.layoutCalendarTasks);

        SimpleDateFormat nameFormat = new SimpleDateFormat("EEEE", getLocale());
        SimpleDateFormat dateFormat = new SimpleDateFormat("d MMMM yyyy", getLocale());
        dayName.setText(capitaliser(nameFormat.format(date.getTime())));
        dayDate.setText(dateFormat.format(date.getTime()));
        todayBadge.setVisibility(memeJour(date, Calendar.getInstance()) ? View.VISIBLE : View.GONE);
        card.setTag((Calendar) date.clone());
        header.setOnClickListener(v -> {
            selectedDate = (Calendar) card.getTag();
            mettreAJourSelectionJour();
            mettreAJourTexteAjout();
        });

        if (tasks.isEmpty()) {
            emptyDay.setVisibility(View.VISIBLE);
        } else {
            emptyDay.setVisibility(View.GONE);
            for (Task task : tasks) {
                View taskView = inflater.inflate(R.layout.item_calendar_task, taskContainer, false);
                remplirTache(taskView, task, subjectNames);
                taskView.setOnClickListener(v -> ouvrirDetailsTache(task));
                taskContainer.addView(taskView);
            }
        }

        dayCards.add(card);
        layoutCalendarDays.addView(dayView);
    }

    private void remplirTache(View item, Task task, Map<Integer, String> subjectNames) {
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
        priority.setText(TaskValues.priorityForDisplay(this, task.getPriority()));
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
            appliquerBadge(status, R.color.brand_primary_light, R.color.brand_primary);
        }

        Calendar dueDate = parserDate(task.getDueDate());
        Calendar today = debutJour(Calendar.getInstance());
        boolean isOverdue = dueDate != null
                && dueDate.before(today)
                && !TaskValues.STATUS_COMPLETED.equals(storedStatus);
        overdue.setVisibility(isOverdue ? View.VISIBLE : View.GONE);
        if (isOverdue) {
            appliquerBadge(overdue, R.color.error_surface, R.color.subject_delete);
        }
    }

    private void appliquerBadge(TextView badge, int backgroundColor, int textColor) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(getColor(backgroundColor));
        shape.setCornerRadius(dp(20));
        badge.setBackground(shape);
        badge.setTextColor(getColor(textColor));
    }

    private void mettreAJourSelectionJour() {
        for (CardView card : dayCards) {
            Calendar date = (Calendar) card.getTag();
            boolean selected = memeJour(date, selectedDate);
            card.setCardBackgroundColor(getColor(
                    selected ? R.color.brand_primary_light : R.color.surface
            ));
            View header = ((android.view.ViewGroup) card.getChildAt(0))
                    .findViewById(R.id.layoutCalendarDayHeader);
            TextView selectedBadge = header.findViewById(R.id.tvCalendarSelectedBadge);
            selectedBadge.setVisibility(selected ? View.VISIBLE : View.GONE);
        }
        Calendar today = debutJour(Calendar.getInstance());
        Calendar selected = debutJour(selectedDate);
        btnAddCalendarTask.setEnabled(!selected.before(today));
        btnAddCalendarTask.setAlpha(selected.before(today) ? 0.5f : 1f);
    }

    private void mettreAJourTexteAjout() {
        SimpleDateFormat selectedFormat = new SimpleDateFormat("EEEE d MMMM", getLocale());
        String date = capitaliser(selectedFormat.format(selectedDate.getTime()));
        btnAddCalendarTask.setText(getString(R.string.calendar_add_for_day, date));
    }

    private void ouvrirAjoutTache() {
        Intent intent = new Intent(this, AddTaskActivity.class);
        intent.putExtra("USER_ID", userId);
        intent.putExtra(AddTaskActivity.EXTRA_DUE_DATE, cleDate(selectedDate));
        startActivity(intent);
    }

    private void ouvrirDetailsTache(Task task) {
        Intent intent = new Intent(this, TaskDetailsActivity.class);
        intent.putExtra("TASK_ID", task.getId());
        intent.putExtra("USER_ID", userId);
        startActivity(intent);
    }

    private Map<String, ArrayList<Task>> regrouperTaches(
            ArrayList<Task> tasks,
            Calendar monday,
            Calendar sunday
    ) {
        Map<String, ArrayList<Task>> grouped = new HashMap<>();
        for (Task task : tasks) {
            Calendar dueDate = parserDate(task.getDueDate());
            if (dueDate == null || dueDate.before(monday) || dueDate.after(sunday)) continue;
            grouped.computeIfAbsent(cleDate(dueDate), ignored -> new ArrayList<>()).add(task);
        }
        Comparator<Task> comparator = (first, second) -> {
            int priorityComparison = Integer.compare(
                    ordrePriorite(first.getPriority()), ordrePriorite(second.getPriority())
            );
            if (priorityComparison != 0) return priorityComparison;
            String title1 = first.getTitle() == null ? "" : first.getTitle();
            String title2 = second.getTitle() == null ? "" : second.getTitle();
            int titleComparison = String.CASE_INSENSITIVE_ORDER.compare(title1, title2);
            return titleComparison != 0 ? titleComparison : Integer.compare(first.getId(), second.getId());
        };
        for (ArrayList<Task> dayTasks : grouped.values()) Collections.sort(dayTasks, comparator);
        return grouped;
    }

    private int ordrePriorite(String priority) {
        String value = TaskValues.priorityForStorage(priority);
        if (TaskValues.PRIORITY_HIGH.equals(value)) return 0;
        if (TaskValues.PRIORITY_MEDIUM.equals(value)) return 1;
        return 2;
    }

    private Calendar debutSemaine(Calendar value) {
        Calendar monday = debutJour(value);
        int offset = (monday.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        monday.add(Calendar.DAY_OF_MONTH, -offset);
        return monday;
    }

    private Calendar debutJour(Calendar value) {
        Calendar day = (Calendar) value.clone();
        day.set(Calendar.HOUR_OF_DAY, 0);
        day.set(Calendar.MINUTE, 0);
        day.set(Calendar.SECOND, 0);
        day.set(Calendar.MILLISECOND, 0);
        return day;
    }

    private Calendar parserDate(String value) {
        if (value == null || !value.matches("\\d{4}-\\d{2}-\\d{2}")) return null;
        try {
            int year = Integer.parseInt(value.substring(0, 4));
            int month = Integer.parseInt(value.substring(5, 7));
            int day = Integer.parseInt(value.substring(8, 10));
            Calendar result = Calendar.getInstance();
            result.clear();
            result.setLenient(false);
            result.set(year, month - 1, day, 0, 0, 0);
            result.set(Calendar.MILLISECOND, 0);
            result.getTimeInMillis();
            return result;
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private String cleDate(Calendar value) {
        return String.format(Locale.ROOT, "%04d-%02d-%02d",
                value.get(Calendar.YEAR),
                value.get(Calendar.MONTH) + 1,
                value.get(Calendar.DAY_OF_MONTH));
    }

    private boolean memeJour(Calendar first, Calendar second) {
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
