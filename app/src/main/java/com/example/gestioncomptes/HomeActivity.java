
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
import com.example.gestioncomptes.models.Task;
import com.example.gestioncomptes.models.User;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {


    private TextView tvHomeAvatar;
    private TextView tvVoirMatieres;
    private TextView tvVoirTaches;

    private TextView tvNombreMatieres;
    private TextView tvTachesRestantes;

    private LinearLayout llMatieresContainer;
    private LinearLayout llTachesContainer;

    private DatabaseHelper databaseHelper;
    private int userId;

    private final SimpleDateFormat formatDate =
            new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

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
            afficherDonneesAccueil();
        }
    }

    private void initialiserComposants() {


        tvHomeAvatar = findViewById(R.id.tvHomeAvatar);
        tvVoirMatieres = findViewById(R.id.tvVoirMatieres);
        tvVoirTaches = findViewById(R.id.tvVoirTaches);

        tvNombreMatieres = findViewById(R.id.tvNombreMatieres);
        tvTachesRestantes = findViewById(R.id.tvTachesRestantes);

        llMatieresContainer = findViewById(R.id.llMatieresContainer);
        llTachesContainer = findViewById(R.id.llTachesContainer);
    }

    private void configurerNavigation() {
        BottomNavigation.configure(this, BottomNavigation.TAB_HOME);
        tvHomeAvatar.setOnClickListener(v -> ouvrirProfil());
        tvVoirMatieres.setOnClickListener(v -> ouvrirMatieres());
        tvVoirTaches.setOnClickListener(v -> ouvrirTaches());
    }

    private void ouvrirProfil() {
        if (userId == -1) {
            Toast.makeText(
                    this,
                    R.string.user_not_found,
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Intent intent = new Intent(
                HomeActivity.this,
                ProfileActivity.class
        );
        intent.putExtra("USER_ID", userId);
        startActivity(intent);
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

    private void ouvrirArchives() {

        if (userId == -1) {
            Toast.makeText(
                    this,
                    R.string.user_not_found,
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Intent intent = new Intent(
                HomeActivity.this,
                ArchivesActivity.class
        );

        intent.putExtra("USER_ID", userId);
        startActivity(intent);
    }

    private void afficherDonneesAccueil() {

        if (userId == -1) {
            afficherMessageVide(llMatieresContainer,
                    getString(R.string.user_not_found));

            afficherMessageVide(llTachesContainer,
                    getString(R.string.user_not_found));

            tvNombreMatieres.setText("0");
            tvTachesRestantes.setText("0");
            return;
        }

        User user = databaseHelper.getUserById(userId);
        if (user != null) {
            tvHomeAvatar.setText(
                    ProfileUtils.obtenirInitiales(user.getPrenom(), user.getNom())
            );
        } else {
            tvHomeAvatar.setText("?");
        }

        ArrayList<Subject> subjects =
                databaseHelper.getSubjectsByUserId(userId);

        ArrayList<Task> tasks =
                databaseHelper.getTasksByUserId(userId);

        if (subjects == null) {
            subjects = new ArrayList<>();
        }

        if (tasks == null) {
            tasks = new ArrayList<>();
        }

        afficherStatistiques(subjects, tasks);
        afficherMatieres(subjects);
        afficherTaches(tasks);
    }

    // ---------------- STATISTIQUES ----------------

    private void afficherStatistiques(
            ArrayList<Subject> subjects,
            ArrayList<Task> tasks
    ) {

        int nombreTachesRestantes = 0;

        for (Task task : tasks) {
            if (!estTerminee(task)) {
                nombreTachesRestantes++;
            }
        }

        tvNombreMatieres.setText(String.valueOf(subjects.size()));
        tvTachesRestantes.setText(
                String.valueOf(nombreTachesRestantes)
        );
    }

    // ---------------- MATIERES ----------------

    private void afficherMatieres(ArrayList<Subject> subjects) {

        llMatieresContainer.removeAllViews();

        if (subjects.isEmpty()) {
            afficherMessageVide(
                    llMatieresContainer,
                    getString(R.string.no_subjects_registered)
            );
            return;
        }

        int nombreMatieres = Math.min(subjects.size(), 2);

        for (int i = 0; i < nombreMatieres; i++) {

            ajouterMatiere(subjects.get(i));

            if (i < nombreMatieres - 1) {
                ajouterSeparateur(llMatieresContainer);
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

        TextView tvInitiale = new TextView(this);

        tvInitiale.setLayoutParams(
                new LinearLayout.LayoutParams(dp(42), dp(42))
        );

        tvInitiale.setGravity(Gravity.CENTER);
        tvInitiale.setBackgroundResource(R.drawable.bg_home_icon);
        tvInitiale.setTextColor(getColor(R.color.brand_primary));
        tvInitiale.setTextSize(18);
        tvInitiale.setTypeface(null, Typeface.BOLD);

        String nom = subject.getName();

        if (nom != null && !nom.trim().isEmpty()) {
            tvInitiale.setText(
                    nom.trim().substring(0, 1).toUpperCase()
            );
        }

        ligne.addView(tvInitiale);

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
        tvNom.setText(nom != null ? nom : "");
        tvNom.setTextColor(getColor(R.color.text_primary));
        tvNom.setTextSize(15);
        tvNom.setTypeface(null, Typeface.BOLD);

        informations.addView(tvNom);

        String code = subject.getCode();
        String enseignant = subject.getTeacher();

        StringBuilder details = new StringBuilder();

        if (code != null && !code.trim().isEmpty()) {
            details.append(code.trim());
        }

        if (enseignant != null && !enseignant.trim().isEmpty()) {

            if (details.length() > 0) {
                details.append(" - ");
            }

            details.append(enseignant.trim());
        }

        if (details.length() > 0) {

            TextView tvDetails = new TextView(this);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            params.topMargin = dp(4);

            tvDetails.setLayoutParams(params);
            tvDetails.setText(details.toString());
            tvDetails.setTextColor(getColor(R.color.text_secondary));
            tvDetails.setTextSize(12);

            informations.addView(tvDetails);
        }

        ligne.addView(informations);
        llMatieresContainer.addView(ligne);
    }

    // ---------------- TACHES ----------------

    private void afficherTaches(ArrayList<Task> tasks) {

        llTachesContainer.removeAllViews();

        ArrayList<Task> tachesActives = new ArrayList<>();

        for (Task task : tasks) {
            if (!estTerminee(task)) {
                tachesActives.add(task);
            }
        }

        Collections.sort(tachesActives, (premiere, deuxieme) -> {
            Date date1 = convertirDate(premiere.getDueDate());
            Date date2 = convertirDate(deuxieme.getDueDate());
            if (date1 == null && date2 == null) return 0;
            if (date1 == null) return 1;
            if (date2 == null) return -1;
            return date1.compareTo(date2);
        });

        if (tachesActives.isEmpty()) {
            afficherMessageVide(
                    llTachesContainer,
                    "Aucune tâche restante."
            );
            return;
        }

        int nombreTaches = Math.min(tachesActives.size(), 2);

        for (int i = 0; i < nombreTaches; i++) {

            ajouterTache(
                    llTachesContainer,
                    tachesActives.get(i)
            );

            if (i < nombreTaches - 1) {
                ajouterSeparateur(llTachesContainer);
            }
        }
    }

    private void ajouterTache(
            LinearLayout conteneur,
            Task task
    ) {

        LinearLayout ligne = new LinearLayout(this);

        ligne.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        ligne.setGravity(Gravity.CENTER_VERTICAL);
        ligne.setOrientation(LinearLayout.HORIZONTAL);

        Date dateLimite = convertirDate(task.getDueDate());
        if (dateLimite != null) {
            LinearLayout blocDate = new LinearLayout(this);
            blocDate.setLayoutParams(
                    new LinearLayout.LayoutParams(dp(55), dp(60))
            );
            blocDate.setGravity(Gravity.CENTER);
            blocDate.setOrientation(LinearLayout.VERTICAL);
            blocDate.setBackgroundResource(R.drawable.bg_home_date);
            blocDate.setContentDescription(getString(R.string.due_date) + ": "
                    + new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(dateLimite));

            TextView tvJour = new TextView(this);
            tvJour.setText(new SimpleDateFormat("dd", Locale.getDefault()).format(dateLimite));
            tvJour.setTextColor(getColor(R.color.brand_primary));
            tvJour.setTextSize(21);
            tvJour.setTypeface(null, Typeface.BOLD);
            blocDate.addView(tvJour);

            TextView tvMois = new TextView(this);
            tvMois.setText(new SimpleDateFormat("MMM", Locale.getDefault()).format(dateLimite));
            tvMois.setTextColor(getColor(R.color.text_secondary));
            tvMois.setTextSize(10);
            tvMois.setTypeface(null, Typeface.BOLD);
            blocDate.addView(tvMois);
            ligne.addView(blocDate);
        } else {
            View point = new View(this);
            LinearLayout.LayoutParams pointParams =
                    new LinearLayout.LayoutParams(dp(9), dp(9));
            pointParams.setMargins(dp(23), 0, dp(23), 0);
            point.setLayoutParams(pointParams);
            point.setBackgroundResource(R.drawable.bg_home_dot);
            ligne.addView(point);
        }

        LinearLayout informations = new LinearLayout(this);

        LinearLayout.LayoutParams infoParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        infoParams.setMargins(dp(12), 0, 0, 0);

        informations.setLayoutParams(infoParams);
        informations.setOrientation(LinearLayout.VERTICAL);

        TextView tvTitre = new TextView(this);
        tvTitre.setText(task.getTitle());
        tvTitre.setTextColor(getColor(R.color.text_primary));
        tvTitre.setTextSize(14);
        tvTitre.setTypeface(null, Typeface.BOLD);

        informations.addView(tvTitre);

        String nomMatiere = obtenirNomMatiere(task);

        if (!nomMatiere.isEmpty()) {

            TextView tvMatiere = new TextView(this);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            params.topMargin = dp(4);

            tvMatiere.setLayoutParams(params);
            tvMatiere.setText(nomMatiere);
            tvMatiere.setTextColor(getColor(R.color.text_secondary));
            tvMatiere.setTextSize(12);

            informations.addView(tvMatiere);
        }

        ligne.addView(informations);

        TextView tvStatut = new TextView(this);
        tvStatut.setText(TaskValues.statusForDisplay(this, task.getStatus()));
        tvStatut.setTextColor(getColor(R.color.brand_primary));
        tvStatut.setTextSize(11);
        tvStatut.setTypeface(null, Typeface.BOLD);

        ligne.addView(tvStatut);

        conteneur.addView(ligne);
    }

    // ---------------- METHODES UTILITAIRES ----------------

    private boolean estTerminee(Task task) {

        return TaskValues.STATUS_COMPLETED.equals(
                TaskValues.statusForStorage(task.getStatus())
        );
    }

    private String obtenirNomMatiere(Task task) {

        Subject subject = databaseHelper.getSubjectByIdAndUserId(
                task.getSubjectId(),
                userId
        );

        if (subject == null || subject.getName() == null) {
            return "";
        }

        return subject.getName();
    }

    private Date convertirDate(String date) {

        try {
            formatDate.setLenient(false);
            return formatDate.parse(date);
        } catch (ParseException | NullPointerException e) {
            return null;
        }
    }

    private void ajouterSeparateur(LinearLayout conteneur) {

        View separateur = new View(this);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(1)
                );

        params.setMargins(0, dp(13), 0, dp(13));

        separateur.setLayoutParams(params);
        separateur.setBackgroundColor(getColor(R.color.outline));

        conteneur.addView(separateur);
    }

    private void afficherMessageVide(
            LinearLayout conteneur,
            String message
    ) {

        conteneur.removeAllViews();

        TextView tvMessage = new TextView(this);

        tvMessage.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        tvMessage.setText(message);
        tvMessage.setTextColor(getColor(R.color.text_secondary));
        tvMessage.setTextSize(13);
        tvMessage.setGravity(Gravity.CENTER);
        tvMessage.setPadding(0, dp(12), 0, dp(12));

        conteneur.addView(tvMessage);
    }

    private int dp(int valeur) {

        return (int) (
                valeur * getResources().getDisplayMetrics().density + 0.5f
        );
    }
}
