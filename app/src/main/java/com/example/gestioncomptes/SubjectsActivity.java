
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

        // Initialiser les composants
        rvSubjects = findViewById(R.id.rvSubjects);
        tvEmptySubjects = findViewById(R.id.tvEmptySubjects);
        btnAddSubject = findViewById(R.id.btnAddSubject);

        // Initialiser la base de données
        databaseHelper = new DatabaseHelper(this);

        // Récupérer l'identifiant de l'utilisateur connecté
        userId = getIntent().getIntExtra("USER_ID", -1);

        if (userId == -1) {
            Toast.makeText(this,
                    "Utilisateur non identifié",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        // Configurer RecyclerView
        rvSubjects.setLayoutManager(new LinearLayoutManager(this));

        subjectAdapter = new SubjectAdapter(new ArrayList<>());
        rvSubjects.setAdapter(subjectAdapter);

        // Ouvrir l'écran d'ajout
        btnAddSubject.setOnClickListener(v -> {

            Intent intent = new Intent(
                    SubjectsActivity.this,
                    AddSubjectActivity.class
            );

            intent.putExtra("USER_ID", userId);

            startActivity(intent);
        });

        // Charger les matières
        chargerMatieres();
    }

    // Charger les matières de l'utilisateur connecté
    private void chargerMatieres() {

        ArrayList<Subject> subjects =
                databaseHelper.getSubjectsByUserId(userId);

        subjectAdapter.updateSubjects(subjects);

        // Afficher un message si la liste est vide
        if (subjects.isEmpty()) {

            tvEmptySubjects.setVisibility(TextView.VISIBLE);
            rvSubjects.setVisibility(RecyclerView.GONE);

        } else {

            tvEmptySubjects.setVisibility(TextView.GONE);
            rvSubjects.setVisibility(RecyclerView.VISIBLE);
        }
    }

    // Actualiser la liste au retour de l'écran d'ajout
    @Override
    protected void onResume() {
        super.onResume();

        if (subjectAdapter != null && userId != -1) {
            chargerMatieres();
        }
    }
}
