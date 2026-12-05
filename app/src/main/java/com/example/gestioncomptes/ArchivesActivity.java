
package com.example.gestioncomptes;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gestioncomptes.models.Subject;
import com.example.gestioncomptes.models.Task;

import java.util.ArrayList;

public class ArchivesActivity extends AppCompatActivity {

    private LinearLayout layoutArchivedSubjects;
    private LinearLayout layoutArchivedTasks;

    private TextView tvEmptyArchivedSubjects;
    private TextView tvEmptyArchivedTasks;

    private DatabaseHelper databaseHelper;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_archives);

        userId = getIntent().getIntExtra("USER_ID", -1);

        if (userId == -1) {
            Toast.makeText(
                    this,
                    R.string.user_not_found,
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        databaseHelper = new DatabaseHelper(this);

        layoutArchivedSubjects = findViewById(R.id.layoutArchivedSubjects);
        layoutArchivedTasks = findViewById(R.id.layoutArchivedTasks);

        tvEmptyArchivedSubjects =
                findViewById(R.id.tvEmptyArchivedSubjects);

        tvEmptyArchivedTasks =
                findViewById(R.id.tvEmptyArchivedTasks);

        afficherArchives();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && userId != -1) {
            afficherArchives();
        }
    }

    private void afficherArchives() {
        afficherMatieresArchivees();
        afficherTachesArchivees();
    }

    private void afficherMatieresArchivees() {

        layoutArchivedSubjects.removeAllViews();

        ArrayList<Subject> subjects =
                databaseHelper.getArchivedSubjectsByUserId(userId);

        if (subjects.isEmpty()) {
            tvEmptyArchivedSubjects.setVisibility(View.VISIBLE);
            return;
        }

        tvEmptyArchivedSubjects.setVisibility(View.GONE);

        for (Subject subject : subjects) {

            LinearLayout item = creerConteneur();

            TextView name = creerTexte(subject.getName());

            Button restoreButton = creerBouton(
                    getString(R.string.restore)
            );

            restoreButton.setOnClickListener(v -> restaurerMatiere(subject));

            item.addView(name, new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1
            ));

            item.addView(restoreButton);

            layoutArchivedSubjects.addView(item);
        }
    }

    private void afficherTachesArchivees() {

        layoutArchivedTasks.removeAllViews();

        ArrayList<Task> tasks =
                databaseHelper.getArchivedTasksByUserId(userId);

        if (tasks.isEmpty()) {
            tvEmptyArchivedTasks.setVisibility(View.VISIBLE);
            return;
        }

        tvEmptyArchivedTasks.setVisibility(View.GONE);

        for (Task task : tasks) {

            LinearLayout item = creerConteneur();

            LinearLayout informations = new LinearLayout(this);
            informations.setOrientation(LinearLayout.VERTICAL);

            TextView title = creerTexte(task.getTitle());

            TextView date = new TextView(this);
            date.setText(getString(
                    R.string.task_date_label,
                    task.getDueDate()
            ));
            date.setTextColor(0xFF64748B);
            date.setTextSize(13);

            informations.addView(title);
            informations.addView(date);

            Button restoreButton = creerBouton(
                    getString(R.string.restore)
            );

            restoreButton.setOnClickListener(v -> restaurerTache(task));

            item.addView(informations, new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1
            ));

            item.addView(restoreButton);

            layoutArchivedTasks.addView(item);
        }
    }

    private void restaurerMatiere(Subject subject) {

        boolean success = databaseHelper.restaurerMatiere(
                subject.getId(),
                userId
        );

        if (success) {
            Toast.makeText(
                    this,
                    R.string.subject_restored,
                    Toast.LENGTH_SHORT
            ).show();

            afficherArchives();

        } else {
            Toast.makeText(
                    this,
                    R.string.subject_restore_error,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void restaurerTache(Task task) {

        boolean success = databaseHelper.restaurerTache(
                task.getId(),
                userId
        );

        if (success) {
            Toast.makeText(
                    this,
                    R.string.task_restored,
                    Toast.LENGTH_SHORT
            ).show();

            afficherArchives();

        } else {
            Toast.makeText(
                    this,
                    R.string.task_restore_error,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private LinearLayout creerConteneur() {

        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(12, 12, 12, 12);
        item.setBackgroundColor(0xFFFFFFFF);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, 10);
        item.setLayoutParams(params);

        return item;
    }

    private TextView creerTexte(String value) {

        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(0xFF172B4D);
        text.setTextSize(15);
        text.setPadding(4, 4, 8, 4);

        return text;
    }

    private Button creerBouton(String value) {

        Button button = new Button(this);
        button.setText(value);
        button.setAllCaps(false);
        button.setTextColor(0xFFFFFFFF);
        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFF1565C0)
        );

        return button;
    }
}
