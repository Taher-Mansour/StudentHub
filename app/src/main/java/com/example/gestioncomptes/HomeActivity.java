
package com.example.gestioncomptes;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gestioncomptes.models.Subject;

import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {

    private TextView navHome;
    private TextView navMatieres;
    private TextView navTaches;
    private TextView navProfil;

    private TextView tvVoirMatieres;
    private TextView tvVoirTaches;
    private TextView tvVoirEcheances;

    private LinearLayout llMatieresContainer;

    private DatabaseHelper databaseHelper;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        userId = getIntent().getIntExtra("USER_ID", -1);

        databaseHelper = new DatabaseHelper(this);

        initialiserComposants();
        configurerNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (llMatieresContainer != null) {
            afficherMatieres();
        }
    }

    private void initialiserComposants() {

        navHome = findViewById(R.id.navHome);
        navMatieres = findViewById(R.id.navMatieres);
        navTaches = findViewById(R.id.navTaches);
        navProfil = findViewById(R.id.navProfil);

        tvVoirMatieres = findViewById(R.id.tvVoirMatieres);
        tvVoirTaches = findViewById(R.id.tvVoirTaches);
        tvVoirEcheances = findViewById(R.id.tvVoirEcheances);

        llMatieresContainer = findViewById(R.id.llMatieresContainer);
    }

    private void configurerNavigation() {

        navHome.setOnClickListener(v ->
                Toast.makeText(
                        this,
                        R.string.home_already_open,
                        Toast.LENGTH_SHORT
                ).show()
        );

        navMatieres.setOnClickListener(v ->
                ouvrirMatieres()
        );

        navTaches.setOnClickListener(v ->
                ouvrirTaches()
        );

        navProfil.setOnClickListener(v ->
                Toast.makeText(
                        this,
                        R.string.profile_section,
                        Toast.LENGTH_SHORT
                ).show()
        );

        tvVoirMatieres.setOnClickListener(v ->
                ouvrirMatieres()
        );

        tvVoirTaches.setOnClickListener(v ->
                ouvrirTaches()
        );

        tvVoirEcheances.setOnClickListener(v ->
                ouvrirTaches()
        );
    }

    private void ouvrirMatieres() {

        Intent intent = new Intent(
                HomeActivity.this,
                SubjectsActivity.class
        );

        intent.putExtra("USER_ID", userId);

        startActivity(intent);
    }

    private void ouvrirTaches() {

        Intent intent = new Intent(
                HomeActivity.this,
                TasksActivity.class
        );

        intent.putExtra("USER_ID", userId);

        startActivity(intent);
    }

    private void afficherMatieres() {

        llMatieresContainer.removeAllViews();

        if (userId == -1) {
            afficherMessageVide(
                    getString(R.string.user_not_found)
            );
            return;
        }

        ArrayList<Subject> subjects =
                databaseHelper.getSubjectsByUserId(userId);

        if (subjects.isEmpty()) {
            afficherMessageVide(
                    getString(R.string.no_subjects_registered)
            );
            return;
        }

        int nombreMatieres = Math.min(subjects.size(), 2);

        for (int i = 0; i < nombreMatieres; i++) {

            ajouterMatiere(subjects.get(i));

            if (i < nombreMatieres - 1) {
                ajouterSeparateur();
            }
        }
    }

    private void ajouterMatiere(Subject subject) {

        LinearLayout ligne = new LinearLayout(this);

        ligne.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        ligne.setOrientation(LinearLayout.HORIZONTAL);
        ligne.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvIcone = new TextView(this);

        LinearLayout.LayoutParams iconParams =
                new LinearLayout.LayoutParams(dp(42), dp(42));

        tvIcone.setLayoutParams(iconParams);
        tvIcone.setGravity(Gravity.CENTER);
        tvIcone.setBackgroundResource(R.drawable.bg_home_icon);
        tvIcone.setTextColor(Color.parseColor("#1565C0"));
        tvIcone.setTextSize(18);
        tvIcone.setTypeface(null, Typeface.BOLD);

        String nom = subject.getName();

        if (nom != null && !nom.trim().isEmpty()) {
            tvIcone.setText(
                    nom.trim().substring(0, 1).toUpperCase()
            );
        }

        ligne.addView(tvIcone);

        LinearLayout informations = new LinearLayout(this);

        LinearLayout.LayoutParams infoParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        infoParams.setMargins(dp(13), 0, 0, 0);

        informations.setLayoutParams(infoParams);
        informations.setOrientation(LinearLayout.VERTICAL);

        TextView tvNom = new TextView(this);

        tvNom.setText(subject.getName());
        tvNom.setTextColor(Color.parseColor("#172B4D"));
        tvNom.setTextSize(15);
        tvNom.setTypeface(null, Typeface.BOLD);

        informations.addView(tvNom);

        TextView tvDetails = new TextView(this);

        LinearLayout.LayoutParams detailsParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        detailsParams.topMargin = dp(4);
        tvDetails.setLayoutParams(detailsParams);

        String code = subject.getCode();
        String teacher = subject.getTeacher();

        String details = "";

        if (code != null && !code.trim().isEmpty()) {
            details = code.trim();
        }

        if (teacher != null && !teacher.trim().isEmpty()) {

            if (!details.isEmpty()) {
                details += " • ";
            }

            details += teacher.trim();
        }

        tvDetails.setText(details);
        tvDetails.setTextColor(Color.parseColor("#68778D"));
        tvDetails.setTextSize(12);

        informations.addView(tvDetails);

        ligne.addView(informations);

        llMatieresContainer.addView(ligne);
    }

    private void ajouterSeparateur() {

        View separateur = new View(this);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(1)
                );

        params.setMargins(0, dp(13), 0, dp(13));

        separateur.setLayoutParams(params);

        separateur.setBackgroundColor(
                Color.parseColor("#E8EDF5")
        );

        llMatieresContainer.addView(separateur);
    }

    private void afficherMessageVide(String message) {

        TextView tvMessage = new TextView(this);

        tvMessage.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        tvMessage.setText(message);
        tvMessage.setTextColor(Color.parseColor("#68778D"));
        tvMessage.setTextSize(13);
        tvMessage.setGravity(Gravity.CENTER);
        tvMessage.setPadding(0, dp(12), 0, dp(12));

        llMatieresContainer.addView(tvMessage);
    }

    private int dp(int valeur) {

        return (int) (
                valeur * getResources().getDisplayMetrics().density + 0.5f
        );
    }
}
