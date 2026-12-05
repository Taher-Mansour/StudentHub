
package com.example.gestioncomptes;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gestioncomptes.models.Subject;

public class AddSubjectActivity extends AppCompatActivity {

    public static final String EXTRA_USER_ID = "USER_ID";
    public static final String EXTRA_SUBJECT_ID = "SUBJECT_ID";

    private EditText etSubjectName;
    private EditText etSubjectCode;
    private EditText etSubjectTeacher;
    private EditText etSubjectDescription;
    private Button btnSaveSubject;

    private DatabaseHelper databaseHelper;

    private int userId;
    private int subjectId = -1;
    private boolean modeModification = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_subject);
        BottomNavigation.configure(this, BottomNavigation.TAB_SUBJECTS);

        databaseHelper = new DatabaseHelper(this);

        initialiserVues();
        recupererParametres();

        if (userId == -1) {
            Toast.makeText(
                    this,
                    R.string.user_not_found,
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        if (modeModification) {
            chargerMatiere();
        }

        btnSaveSubject.setOnClickListener(v -> enregistrerMatiere());
    }

    private void initialiserVues() {
        etSubjectName = findViewById(R.id.etSubjectName);
        etSubjectCode = findViewById(R.id.etSubjectCode);
        etSubjectTeacher = findViewById(R.id.etSubjectTeacher);
        etSubjectDescription = findViewById(R.id.etSubjectDescription);
        btnSaveSubject = findViewById(R.id.btnSaveSubject);
    }

    private void recupererParametres() {
        userId = getIntent().getIntExtra(EXTRA_USER_ID, -1);

        if (getIntent().hasExtra(EXTRA_SUBJECT_ID)) {
            subjectId = getIntent().getIntExtra(EXTRA_SUBJECT_ID, -1);
            modeModification = true;

            btnSaveSubject.setText(R.string.save_changes);
        }
    }

    private void chargerMatiere() {
        if (subjectId == -1) {
            Toast.makeText(
                    this,
                    R.string.subject_invalid_id,
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        Subject subject = databaseHelper.getSubjectByIdAndUserId(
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

        etSubjectName.setText(subject.getName());
        etSubjectCode.setText(subject.getCode());
        etSubjectTeacher.setText(subject.getTeacher());
        etSubjectDescription.setText(subject.getDescription());
    }

    private void enregistrerMatiere() {
        String name = etSubjectName.getText().toString().trim();
        String code = etSubjectCode.getText().toString().trim();
        String teacher = etSubjectTeacher.getText().toString().trim();
        String description = etSubjectDescription.getText().toString().trim();

        if (name.isEmpty()) {
            etSubjectName.setError(
                    getString(R.string.subject_name_required)
            );
            etSubjectName.requestFocus();
            return;
        }

        if (code.isEmpty()) {
            etSubjectCode.setError(
                    getString(R.string.subject_code_required)
            );
            etSubjectCode.requestFocus();
            return;
        }

        etSubjectCode.setError(null);
        int excludedSubjectId = modeModification ? subjectId : -1;
        if (databaseHelper.codeMatiereExiste(code, userId, excludedSubjectId)) {
            etSubjectCode.setError(getString(R.string.subject_code_duplicate));
            etSubjectCode.requestFocus();
            return;
        }

        Subject subject = new Subject(
                name,
                code,
                teacher,
                description,
                userId
        );

        if (modeModification) {
            subject.setId(subjectId);

            boolean resultat = databaseHelper.modifierMatiere(subject);

            if (resultat) {
                Toast.makeText(
                        this,
                        R.string.subject_updated,
                        Toast.LENGTH_SHORT
                ).show();

                finish();
            } else {
                Toast.makeText(
                        this,
                        R.string.subject_update_error,
                        Toast.LENGTH_SHORT
                ).show();
            }

        } else {
            boolean resultat = databaseHelper.ajouterMatiere(subject);

            if (resultat) {
                Toast.makeText(
                        this,
                        R.string.subject_added,
                        Toast.LENGTH_SHORT
                ).show();

                finish();
            } else {
                Toast.makeText(
                        this,
                        R.string.subject_add_error,
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }
}
