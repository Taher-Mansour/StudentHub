
package com.example.gestioncomptes;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gestioncomptes.models.Subject;

public class SubjectDetailsActivity extends AppCompatActivity {

    private TextView tvDetailName;
    private TextView tvDetailCode;
    private TextView tvDetailTeacher;
    private TextView tvDetailDescription;

    private Button btnEditSubject;
    private Button btnArchiveSubject;

    private DatabaseHelper databaseHelper;

    private int subjectId;
    private int userId;

    private Subject subject;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_details);
        BottomNavigation.configure(this, BottomNavigation.TAB_SUBJECTS);

        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailCode = findViewById(R.id.tvDetailCode);
        tvDetailTeacher = findViewById(R.id.tvDetailTeacher);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);

        btnEditSubject = findViewById(R.id.btnEditSubject);
        btnArchiveSubject = findViewById(R.id.btnArchiveSubject);

        databaseHelper = new DatabaseHelper(this);

        subjectId = getIntent().getIntExtra("SUBJECT_ID", -1);
        userId = getIntent().getIntExtra("USER_ID", -1);

        if (subjectId == -1 || userId == -1) {
            Toast.makeText(
                    this,
                    R.string.missing_information,
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        chargerDetails();

        btnEditSubject.setOnClickListener(v -> modifierMatiere());
        btnArchiveSubject.setOnClickListener(v -> confirmerArchivage());
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && subjectId != -1 && userId != -1) {
            chargerDetails();
        }
    }

    private void chargerDetails() {

        subject = databaseHelper.getSubjectByIdAndUserId(
                subjectId,
                userId
        );

        if (subject == null) {
            Toast.makeText(
                    this,
                    R.string.subject_not_found,
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        tvDetailName.setText(subject.getName());
        tvDetailCode.setText(subject.getCode());

        String teacher = subject.getTeacher();

        if (teacher == null || teacher.trim().isEmpty()) {
            teacher = getString(R.string.not_specified);
        }

        tvDetailTeacher.setText(teacher);

        String description = subject.getDescription();

        if (description == null || description.trim().isEmpty()) {
            description = getString(R.string.no_description);
        }

        tvDetailDescription.setText(description);
    }

    private void confirmerArchivage() {

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.archive_subject_title)
                .setMessage(R.string.archive_subject_message)
                .setNegativeButton(R.string.cancel, (dialogInterface, which) -> {
                    dialogInterface.dismiss();
                })
                .setPositiveButton(R.string.archive, (dialogInterface, which) -> {

                    boolean resultat = databaseHelper.archiverMatiere(
                            subjectId,
                            userId
                    );

                    if (resultat) {
                        Toast.makeText(
                                this,
                                R.string.subject_archived,
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();

                    } else {
                        Toast.makeText(
                                this,
                                R.string.subject_archive_error,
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

    private void modifierMatiere() {

        Intent intent = new Intent(
                SubjectDetailsActivity.this,
                AddSubjectActivity.class
        );

        intent.putExtra("USER_ID", userId);
        intent.putExtra("SUBJECT_ID", subjectId);

        startActivity(intent);
    }
}
