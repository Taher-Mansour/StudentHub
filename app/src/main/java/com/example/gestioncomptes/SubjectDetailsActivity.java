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
    private Button btnDeleteSubject;

    private DatabaseHelper databaseHelper;

    private int subjectId;
    private int userId;

    private Subject subject;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_details);

        // Initialiser les composants
        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailCode = findViewById(R.id.tvDetailCode);
        tvDetailTeacher = findViewById(R.id.tvDetailTeacher);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);

        btnEditSubject = findViewById(R.id.btnEditSubject);
        btnDeleteSubject = findViewById(R.id.btnDeleteSubject);

        // Initialiser la base de données
        databaseHelper = new DatabaseHelper(this);

        // Récupérer les identifiants transmis
        subjectId = getIntent().getIntExtra("SUBJECT_ID", -1);
        userId = getIntent().getIntExtra("USER_ID", -1);

        if (subjectId == -1 || userId == -1) {
            Toast.makeText(this,
                    "Informations manquantes",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Charger les détails
        chargerDetails();

        // Bouton Modifier : sera relié au formulaire à l'étape suivante
        btnEditSubject.setOnClickListener(v -> modifierMatiere());

        // Bouton Supprimer
        btnDeleteSubject.setOnClickListener(v -> confirmerSuppression());
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && subjectId != -1 && userId != -1) {
            chargerDetails();
        }
    }

    // Récupérer et afficher les informations
    private void chargerDetails() {

        subject = databaseHelper.getSubjectByIdAndUserId(
                subjectId,
                userId
        );

        if (subject == null) {
            Toast.makeText(this,
                    "Matière introuvable",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvDetailName.setText(subject.getName());
        tvDetailCode.setText(subject.getCode());

        String teacher = subject.getTeacher();

        if (teacher == null || teacher.trim().isEmpty()) {
            teacher = "Non renseigné";
        }

        tvDetailTeacher.setText(teacher);

        String description = subject.getDescription();

        if (description == null || description.trim().isEmpty()) {
            description = "Aucune description";
        }

        tvDetailDescription.setText(description);
    }

    // Confirmer la suppression

    private void confirmerSuppression() {

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Supprimer cette matière ?")
                .setMessage("Voulez-vous vraiment supprimer cette matière ? Cette action est irréversible.")
                .setNegativeButton("Annuler", (dialogInterface, which) -> {
                    dialogInterface.dismiss();
                })
                .setPositiveButton("Supprimer", (dialogInterface, which) -> {
                    boolean resultat = databaseHelper.supprimerMatiere(
                            subjectId, userId
                    );

                    if (resultat) {
                        Toast.makeText(this,
                                "Matière supprimée avec succès.",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this,
                                "Erreur lors de la suppression.",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .create();

        dialog.setOnShowListener(dialogInterface -> {

            dialog.getWindow().setBackgroundDrawableResource(
                    R.drawable.bg_dialog_subject
            );

            // Couleur du titre
            int titleId = getResources().getIdentifier(
                    "alertTitle", "id", "android"
            );

            TextView title = dialog.findViewById(titleId);

            if (title != null) {
                title.setTextColor(Color.parseColor("#102A43"));
                title.setTextSize(20);
            }

            // Couleur du message
            int messageId = getResources().getIdentifier(
                    "message", "id", "android"
            );

            TextView message = dialog.findViewById(messageId);

            if (message != null) {
                message.setTextColor(Color.parseColor("#64748B"));
                message.setTextSize(15);
            }

            // Couleur des boutons
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                    .setTextColor(Color.parseColor("#1565C0"));

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setTextColor(Color.parseColor("#C62828"));
        });
        dialog.show();
    }

    // Supprimer la matière
    private void supprimerMatiere() {

        boolean resultat = databaseHelper.supprimerMatiere(
                subjectId,
                userId
        );

        if (resultat) {
            Toast.makeText(this,
                    "Matière supprimée avec succès",
                    Toast.LENGTH_SHORT).show();

            finish();

        } else {
            Toast.makeText(this,
                    "Erreur lors de la suppression",
                    Toast.LENGTH_SHORT).show();
        }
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
