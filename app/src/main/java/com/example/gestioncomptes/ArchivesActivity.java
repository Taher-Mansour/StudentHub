
package com.example.gestioncomptes;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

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
        BottomNavigation.configure(this, BottomNavigation.TAB_ARCHIVES);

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

            LinearLayout informations = new LinearLayout(this);
            informations.setOrientation(LinearLayout.VERTICAL);
            TextView name = creerTexte(subject.getName());
            informations.addView(name);

            String code = subject.getCode();
            String teacher = subject.getTeacher();
            StringBuilder details = new StringBuilder();
            if (code != null && !code.trim().isEmpty()) details.append(code.trim());
            if (teacher != null && !teacher.trim().isEmpty()) {
                if (details.length() > 0) details.append(" · ");
                details.append(teacher.trim());
            }
            if (details.length() > 0) {
                TextView subtitle = creerSousTexte(details.toString());
                LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                subtitleParams.topMargin = dp(4);
                informations.addView(subtitle, subtitleParams);
            }

            Button restoreButton = creerBouton(
                    getString(R.string.restore)
            );

            restoreButton.setOnClickListener(v -> restaurerMatiere(subject));

            item.addView(informations, new LinearLayout.LayoutParams(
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
            String dueDate = task.getDueDate();
            if (dueDate == null || dueDate.trim().isEmpty()) {
                date.setVisibility(View.GONE);
            } else {
                date.setText(getString(R.string.task_date_label, dueDate));
                date.setTextColor(getColor(R.color.brand_primary));
                date.setTextSize(12);
                LinearLayout.LayoutParams dateParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                dateParams.topMargin = dp(5);
                date.setLayoutParams(dateParams);
            }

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
        item.setPadding(dp(14), dp(13), dp(12), dp(13));

        GradientDrawable background = new GradientDrawable();
        background.setColor(getColor(R.color.surface));
        background.setCornerRadius(dp(16));
        background.setStroke(dp(1), getColor(R.color.outline));
        item.setBackground(background);
        item.setClipToOutline(true);
        item.setElevation(dp(2));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(dp(2), dp(8), dp(2), dp(4));
        item.setLayoutParams(params);
        return item;
    }

    private TextView creerTexte(String value) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(getColor(R.color.text_primary));
        text.setTextSize(15);
        text.setTypeface(null, Typeface.BOLD);
        return text;
    }

    private TextView creerSousTexte(String value) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(getColor(R.color.text_secondary));
        text.setTextSize(12);
        return text;
    }

    private Button creerBouton(String value) {
        MaterialButton button = new MaterialButton(this);
        button.setText(value);
        button.setAllCaps(false);
        button.setTextSize(13);
        button.setTypeface(null, Typeface.BOLD);
        button.setTextColor(getColor(R.color.brand_primary));
        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(getColor(R.color.brand_primary_light))
        );
        button.setCornerRadius(dp(12));
        button.setInsetTop(0);
        button.setInsetBottom(0);
        button.setMinHeight(dp(40));
        button.setPadding(dp(14), 0, dp(14), 0);
        return button;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

}
