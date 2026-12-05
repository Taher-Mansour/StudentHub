
package com.example.gestioncomptes;

import android.app.DatePickerDialog;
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

public class AddTaskActivity extends AppCompatActivity {

    public static final String EXTRA_DUE_DATE = "DUE_DATE";

    private EditText etTitle, etDescription;
    private TextView tvDueDate;
    private Spinner spPriority, spSubject;
    private Button btnSave, btnCancel;

    private DatabaseHelper databaseHelper;

    private int userId;
    private String dueDate = "";

    private ArrayList<Subject> subjects;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);
        BottomNavigation.configure(this, BottomNavigation.TAB_TASKS);

        userId = getIntent().getIntExtra("USER_ID", -1);
        String prefilledDate = getIntent().getStringExtra(EXTRA_DUE_DATE);
        if (parseIsoDate(prefilledDate) != null) dueDate = prefilledDate;

        databaseHelper = new DatabaseHelper(this);

        initialiserComposants();

        if (userId == -1) {
            Toast.makeText(
                    this,
                    R.string.user_not_found,
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        configurerPriorites();
        chargerMatieres();
        configurerDate();
        configurerBoutons();
    }

    private void initialiserComposants() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        tvDueDate = findViewById(R.id.tvDueDate);

        spPriority = findViewById(R.id.spPriority);
        spSubject = findViewById(R.id.spSubject);

        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void configurerPriorites() {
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

        spPriority.setAdapter(adapter);
    }

    private void chargerMatieres() {
        subjects = databaseHelper.getSubjectsByUserId(userId);

        ArrayList<String> nomsMatieres = new ArrayList<>();

        for (Subject subject : subjects) {
            nomsMatieres.add(subject.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                nomsMatieres
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spSubject.setAdapter(adapter);

        if (subjects.isEmpty()) {
            btnSave.setEnabled(false);

            Toast.makeText(
                    this,
                    R.string.add_subject_first,
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void configurerDate() {
        tvDueDate.setOnClickListener(v -> afficherDatePicker());
    }

    private void afficherDatePicker() {
        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    dueDate = String.format(
                            Locale.ROOT,
                            "%04d-%02d-%02d",
                            selectedYear,
                            selectedMonth + 1,
                            selectedDay
                    );

                    tvDueDate.setText(dueDate);
                },
                year,
                month,
                day
        );

        dialog.getDatePicker().setMinDate(
                System.currentTimeMillis() - 1000
        );

        dialog.show();
    }

    private Calendar parseIsoDate(String value) {
        if (value == null || value.length() != 10
                || value.charAt(4) != '-' || value.charAt(7) != '-') return null;
        try {
            Calendar date = Calendar.getInstance();
            date.clear();
            date.setLenient(false);
            date.set(Integer.parseInt(value.substring(0, 4)),
                    Integer.parseInt(value.substring(5, 7)) - 1,
                    Integer.parseInt(value.substring(8, 10)), 0, 0, 0);
            date.getTimeInMillis();
            return date;
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private void configurerBoutons() {
        btnSave.setOnClickListener(v -> enregistrerTache());

        btnCancel.setOnClickListener(v -> finish());
    }

    private void enregistrerTache() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (userId == -1) {
            Toast.makeText(
                    this,
                    R.string.user_not_found,
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (title.isEmpty()) {
            etTitle.setError(
                    getString(R.string.task_title_required)
            );
            etTitle.requestFocus();
            return;
        }

        if (dueDate.isEmpty()) {
            Toast.makeText(
                    this,
                    R.string.task_date_required,
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (subjects == null || subjects.isEmpty()) {
            Toast.makeText(
                    this,
                    R.string.no_subject_available,
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Subject selectedSubject =
                subjects.get(spSubject.getSelectedItemPosition());

        String priority =
                spPriority.getSelectedItem().toString();

        Task task = new Task();

        task.setTitle(title);
        task.setDescription(description);
        task.setDueDate(dueDate);
        task.setPriority(priority);
        task.setStatus(getString(R.string.status_todo));
        task.setSubjectId(selectedSubject.getId());
        task.setUserId(userId);

        boolean success = databaseHelper.ajouterTache(task);

        if (success) {
            Toast.makeText(
                    this,
                    R.string.task_added,
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        } else {
            Toast.makeText(
                    this,
                    R.string.task_add_error,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
