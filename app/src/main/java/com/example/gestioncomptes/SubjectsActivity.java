
package com.example.gestioncomptes;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestioncomptes.models.Subject;

import java.util.ArrayList;

public class SubjectsActivity extends AppCompatActivity {

    private RecyclerView rvSubjects;
    private TextView tvEmptySubjects;
    private Button btnAddSubject;

    private DatabaseHelper databaseHelper;
    private SubjectAdapter subjectAdapter;

    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subjects);
        BottomNavigation.configure(this, BottomNavigation.TAB_SUBJECTS);

        rvSubjects = findViewById(R.id.rvSubjects);
        tvEmptySubjects = findViewById(R.id.tvEmptySubjects);
        btnAddSubject = findViewById(R.id.btnAddSubject);

        databaseHelper = new DatabaseHelper(this);

        userId = getIntent().getIntExtra("USER_ID", -1);

        if (userId == -1) {
            Toast.makeText(this,
                    "Utilisateur non identifié",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        rvSubjects.setLayoutManager(new LinearLayoutManager(this));

        // Initialiser l'adaptateur avec le gestionnaire de clic
        subjectAdapter = new SubjectAdapter(
                new ArrayList<>(),
                subject -> ouvrirDetailsMatiere(subject)
        );

        rvSubjects.setAdapter(subjectAdapter);

        // Bouton Ajouter
        btnAddSubject.setOnClickListener(v -> {
            Intent intent = new Intent(
                    SubjectsActivity.this,
                    AddSubjectActivity.class
            );

            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        chargerMatieres();
    }

    // Ouvrir les détails d'une matière
    private void ouvrirDetailsMatiere(Subject subject) {

        Intent intent = new Intent(
                SubjectsActivity.this,
                SubjectDetailsActivity.class
        );

        intent.putExtra("SUBJECT_ID", subject.getId());
        intent.putExtra("USER_ID", userId);

        startActivity(intent);
    }

    // Charger les matières de l'utilisateur connecté
    private void chargerMatieres() {

        ArrayList<Subject> subjects =
                databaseHelper.getSubjectsByUserId(userId);

        subjectAdapter.updateSubjects(subjects);

        if (subjects.isEmpty()) {
            tvEmptySubjects.setVisibility(TextView.VISIBLE);
            rvSubjects.setVisibility(RecyclerView.GONE);
        } else {
            tvEmptySubjects.setVisibility(TextView.GONE);
            rvSubjects.setVisibility(RecyclerView.VISIBLE);
        }
    }

    // Actualiser la liste au retour
    @Override
    protected void onResume() {
        super.onResume();

        if (subjectAdapter != null && userId != -1) {
            chargerMatieres();
        }
    }
}
