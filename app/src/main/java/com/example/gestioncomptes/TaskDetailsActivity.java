
package com.example.gestioncomptes;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gestioncomptes.models.Subject;
import com.example.gestioncomptes.models.Task;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class TaskDetailsActivity extends AppCompatActivity {

    private EditText etTaskTitle;
    private EditText etTaskDescription;
    private TextView tvTaskDueDate;

    private Spinner spTaskPriority;
    private Spinner spTaskSubject;
    private Spinner spTaskStatus;

    private Button btnUpdateTask;
    private Button btnArchiveTask;
    private Button btnBackTask;

    private DatabaseHelper databaseHelper;

    private int userId;
    private int taskId;
    private String dueDate;

    private Task task;
    private ArrayList<Subject> subjects;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);
        BottomNavigation.configure(this, BottomNavigation.TAB_TASKS);

        initialiserComposants();

        userId = getIntent().getIntExtra("USER_ID", -1);
        taskId = getIntent().getIntExtra("TASK_ID", -1);

        databaseHelper = new DatabaseHelper(this);

        if (userId == -1 || taskId == -1) {
            Toast.makeText(
                    this,
                    R.string.invalid_task_information,
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        chargerPriorites();
        chargerStatuts();
        chargerMatieres();
        chargerTache();

        if (task == null) {
            return;
        }

        configurerDate();
        configurerBoutons();
    }

    private void initialiserComposants() {

        etTaskTitle = findViewById(R.id.etTaskTitle);
        etTaskDescription = findViewById(R.id.etTaskDescription);
        tvTaskDueDate = findViewById(R.id.tvTaskDueDate);

        spTaskPriority = findViewById(R.id.spTaskPriority);
        spTaskSubject = findViewById(R.id.spTaskSubject);
        spTaskStatus = findViewById(R.id.spTaskStatus);

        btnUpdateTask = findViewById(R.id.btnUpdateTask);
        btnArchiveTask = findViewById(R.id.btnArchiveTask);
        btnBackTask = findViewById(R.id.btnBackTask);
    }

    private void chargerPriorites() {

        String[] priorities = {
                getString(R.string.priority_low),
                getString(R.string.priority_medium),
                getString(R.string.priority_high)
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                priorities
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spTaskPriority.setAdapter(adapter);
    }

    private void chargerStatuts() {

        String[] statuts = {
                getString(R.string.status_todo),
                getString(R.string.status_in_progress),
                getString(R.string.status_completed)
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statuts
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spTaskStatus.setAdapter(adapter);
    }

    private void chargerMatieres() {

        subjects = databaseHelper.getSubjectsByUserId(userId);

        ArrayList<String> noms = new ArrayList<>();

        for (Subject subject : subjects) {
            noms.add(subject.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                noms
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spTaskSubject.setAdapter(adapter);
    }

    private void chargerTache() {

        task = databaseHelper.getTaskByIdAndUserId(taskId, userId);

        if (task == null) {
            Toast.makeText(
                    this,
                    R.string.task_not_found,
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        etTaskTitle.setText(task.getTitle());
        etTaskDescription.setText(task.getDescription());

        dueDate = task.getDueDate();
        tvTaskDueDate.setText(dueDate);

        selectionnerPriorite(task.getPriority());
        selectionnerStatut(task.getStatus());
        selectionnerMatiere(task.getSubjectId());
    }

    private void selectionnerPriorite(String priority) {
        String displayPriority = TaskValues.priorityForDisplay(this, priority);
        for (int i = 0; i < spTaskPriority.getCount(); i++) {
            if (spTaskPriority.getItemAtPosition(i)
                    .toString().equals(displayPriority)) {

                spTaskPriority.setSelection(i);
                return;
            }
        }
    }

    private void selectionnerStatut(String status) {
        String displayStatus = TaskValues.statusForDisplay(this, status);
        for (int i = 0; i < spTaskStatus.getCount(); i++) {
            if (spTaskStatus.getItemAtPosition(i)
                    .toString().equals(displayStatus)) {

                spTaskStatus.setSelection(i);
                return;
            }
        }
    }

    private void selectionnerMatiere(int subjectId) {

        for (int i = 0; i < subjects.size(); i++) {

            if (subjects.get(i).getId() == subjectId) {
                spTaskSubject.setSelection(i);
                return;
            }
        }
    }

    private void configurerDate() {
        tvTaskDueDate.setOnClickListener(v -> afficherDatePicker());
    }

    private void afficherDatePicker() {

        Calendar calendar = Calendar.getInstance();

        try {
            String[] parts = dueDate.split("-");

            calendar.set(
                    Integer.parseInt(parts[0]),
                    Integer.parseInt(parts[1]) - 1,
                    Integer.parseInt(parts[2])
            );

        } catch (Exception ignored) {
            // Utiliser la date actuelle si la date est invalide.
        }

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    dueDate = String.format(
                            Locale.ROOT,
                            "%04d-%02d-%02d",
                            year,
                            month + 1,
                            day
                    );

                    tvTaskDueDate.setText(dueDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    private void configurerBoutons() {

        btnUpdateTask.setOnClickListener(v -> modifierTache());

        btnArchiveTask.setOnClickListener(v -> confirmerArchivage());

        btnBackTask.setOnClickListener(v -> finish());
    }

    private void confirmerArchivage() {

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.archive_task_title)
                .setMessage(R.string.archive_task_message)
                .setNegativeButton(R.string.cancel, (dialogInterface, which) ->
                        dialogInterface.dismiss())
                .setPositiveButton(R.string.archive, (dialogInterface, which) -> {

                    boolean resultat = databaseHelper.archiverTache(
                            taskId,
                            userId
                    );

                    if (resultat) {

                        Toast.makeText(
                                this,
                                R.string.task_archived,
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();

                    } else {

                        Toast.makeText(
                                this,
                                R.string.task_archive_error,
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .create();

        dialog.setOnShowListener(dialogInterface -> {

            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(
                        R.drawable.bg_dialog_subject
                );
            }

            int titleId = getResources().getIdentifier(
                    "alertTitle",
                    "id",
                    "android"
            );

            TextView title = dialog.findViewById(titleId);

            if (title != null) {
                title.setTextColor(getColor(R.color.text_primary));
                title.setTextSize(20);
            }

            int messageId = getResources().getIdentifier(
                    "message",
                    "id",
                    "android"
            );

            TextView message = dialog.findViewById(messageId);

            if (message != null) {
                message.setTextColor(getColor(R.color.text_secondary));
                message.setTextSize(15);
            }

            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                    .setTextColor(getColor(R.color.brand_primary));

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setTextColor(getColor(R.color.warning));
        });

        dialog.show();
    }

    private void modifierTache() {
        String title = etTaskTitle.getText().toString().trim();
        String description = etTaskDescription.getText().toString().trim();

        if (title.isEmpty()) {
            etTaskTitle.setError(getString(R.string.task_title_required));
            etTaskTitle.requestFocus();
            return;
        }

        if (dueDate == null || dueDate.isEmpty()) {
            Toast.makeText(this, R.string.select_date, Toast.LENGTH_SHORT).show();
            return;
        }

        if (subjects == null || subjects.isEmpty()) {
            Toast.makeText(this, R.string.no_subjects_available, Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedSubjectPosition = spTaskSubject.getSelectedItemPosition();
        if (selectedSubjectPosition < 0 || selectedSubjectPosition >= subjects.size()) {
            Toast.makeText(this, R.string.select_subject, Toast.LENGTH_SHORT).show();
            return;
        }

        Subject subject = subjects.get(selectedSubjectPosition);
        String priority = spTaskPriority.getSelectedItem().toString();
        String newStatus = spTaskStatus.getSelectedItem().toString();

        if (estRetourEnArriere(task.getStatus(), newStatus)) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.task_status_reversal_title)
                    .setMessage(getString(R.string.task_status_reversal_message, newStatus))
                    .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                    .setPositiveButton(R.string.confirm, (dialog, which) ->
                            enregistrerModifications(title, description, subject, priority, newStatus))
                    .show();
            return;
        }

        enregistrerModifications(title, description, subject, priority, newStatus);
    }

    private boolean estRetourEnArriere(String ancienStatut, String nouveauStatut) {
        int ancienOrdre = ordreStatut(ancienStatut);
        int nouvelOrdre = ordreStatut(nouveauStatut);
        return ancienOrdre >= 0 && nouvelOrdre >= 0 && nouvelOrdre < ancienOrdre;
    }

    private int ordreStatut(String status) {
        return TaskValues.statusOrder(status);
    }

    private void enregistrerModifications(
            String title,
            String description,
            Subject subject,
            String priority,
            String status
    ) {
        String ancienStatut = task.getStatus();
        task.setTitle(title);
        task.setDescription(description);
        task.setDueDate(dueDate);
        task.setPriority(priority);
        task.setStatus(status);
        task.setSubjectId(subject.getId());

        boolean success = databaseHelper.modifierTache(task);
        if (success) {
            Toast.makeText(this, R.string.task_updated, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            task.setStatus(ancienStatut);
            Toast.makeText(this, R.string.task_update_error, Toast.LENGTH_SHORT).show();
        }
    }

}
