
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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private TextView navHome;
    private TextView navMatieres;
    private TextView navTaches;
    private TextView navProfil;
    private TextView navArchives;

    private TextView tvVoirMatieres;
    private TextView tvVoirTaches;
    private TextView tvVoirEcheances;

    private TextView tvNombreMatieres;
    private TextView tvTachesRestantes;

    private LinearLayout llMatieresContainer;
    private LinearLayout llTachesContainer;
    private LinearLayout llEcheancesContainer;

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

        navHome = findViewById(R.id.navHome);
        navMatieres = findViewById(R.id.navMatieres);
        navTaches = findViewById(R.id.navTaches);
        navProfil = findViewById(R.id.navProfil);
        navArchives = findViewById(R.id.navArchives);

        tvVoirMatieres = findViewById(R.id.tvVoirMatieres);
        tvVoirTaches = findViewById(R.id.tvVoirTaches);
        tvVoirEcheances = findViewById(R.id.tvVoirEcheances);

        tvNombreMatieres = findViewById(R.id.tvNombreMatieres);
        tvTachesRestantes = findViewById(R.id.tvTachesRestantes);

        llMatieresContainer = findViewById(R.id.llMatieresContainer);
        llTachesContainer = findViewById(R.id.llTachesContainer);
        llEcheancesContainer = findViewById(R.id.llEcheancesContainer);
    }

    private void configurerNavigation() {

        navHome.setOnClickListener(v ->
                Toast.makeText(
                        this,
                        R.string.home_already_open,
                        Toast.LENGTH_SHORT
                ).show()
        );

        navMatieres.setOnClickListener(v -> ouvrirMatieres());
        navTaches.setOnClickListener(v -> ouvrirTaches());

        navProfil.setOnClickListener(v ->
                Toast.makeText(
                        this,
                        R.string.profile_section,
                        Toast.LENGTH_SHORT
                ).show()
        );

        navArchives.setOnClickListener(v -> ouvrirArchives());

        tvVoirMatieres.setOnClickListener(v -> ouvrirMatieres());
        tvVoirTaches.setOnClickListener(v -> ouvrirTaches());
        tvVoirEcheances.setOnClickListener(v -> ouvrirTaches());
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

            afficherMessageVide(llEcheancesContainer,
                    getString(R.string.user_not_found));

            tvNombreMatieres.setText("0");
            tvTachesRestantes.setText("0");
            return;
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
        afficherEcheances(tasks);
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
        tvInitiale.setTextColor(Color.parseColor("#1565C0"));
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
        tvNom.setTextColor(Color.parseColor("#172B4D"));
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
            tvDetails.setTextColor(Color.parseColor("#68778D"));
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

        View point = new View(this);

        point.setLayoutParams(
                new LinearLayout.LayoutParams(dp(9), dp(9))
        );

        point.setBackgroundResource(R.drawable.bg_home_dot);
        ligne.addView(point);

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
        tvTitre.setTextColor(Color.parseColor("#172B4D"));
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
            tvMatiere.setTextColor(Color.parseColor("#68778D"));
            tvMatiere.setTextSize(12);

            informations.addView(tvMatiere);
        }

        ligne.addView(informations);

        TextView tvStatut = new TextView(this);
        tvStatut.setText(task.getStatus());
        tvStatut.setTextColor(Color.parseColor("#1565C0"));
        tvStatut.setTextSize(11);
        tvStatut.setTypeface(null, Typeface.BOLD);

        ligne.addView(tvStatut);

        conteneur.addView(ligne);
    }

    // ---------------- PROCHAINES ECHEANCES ----------------

    private void afficherEcheances(ArrayList<Task> tasks) {

        llEcheancesContainer.removeAllViews();

        String aujourdHui = formatDate.format(new Date());

        ArrayList<Task> prochainesEcheances = new ArrayList<>();

        for (Task task : tasks) {

            if (estTerminee(task)) {
                continue;
            }

            String date = task.getDueDate();

            if (date == null || date.trim().isEmpty()) {
                continue;
            }

            if (estDateValide(date) && date.compareTo(aujourdHui) >= 0) {
                prochainesEcheances.add(task);
            }
        }

        Collections.sort(prochainesEcheances,
                (t1, t2) -> t1.getDueDate().compareTo(t2.getDueDate())
        );

        if (prochainesEcheances.isEmpty()) {
            afficherMessageVide(
                    llEcheancesContainer,
                    "Aucune prochaine échéance."
            );
            return;
        }

        int nombreEcheances =
                Math.min(prochainesEcheances.size(), 2);

        for (int i = 0; i < nombreEcheances; i++) {

            ajouterEcheance(
                    prochainesEcheances.get(i)
            );

            if (i < nombreEcheances - 1) {
                ajouterSeparateur(llEcheancesContainer);
            }
        }
    }

    private void ajouterEcheance(Task task) {

        LinearLayout ligne = new LinearLayout(this);

        ligne.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        ligne.setOrientation(LinearLayout.HORIZONTAL);
        ligne.setGravity(Gravity.CENTER_VERTICAL);

        // Bloc date
        LinearLayout blocDate = new LinearLayout(this);

        blocDate.setLayoutParams(
                new LinearLayout.LayoutParams(dp(55), dp(60))
        );

        blocDate.setGravity(Gravity.CENTER);
        blocDate.setOrientation(LinearLayout.VERTICAL);
        blocDate.setBackgroundResource(R.drawable.bg_home_date);

        Date date = convertirDate(task.getDueDate());

        if (date != null) {

            TextView tvJour = new TextView(this);
            tvJour.setText(new SimpleDateFormat(
                    "dd", Locale.getDefault()
            ).format(date));

            tvJour.setTextColor(Color.parseColor("#1565C0"));
            tvJour.setTextSize(22);
            tvJour.setTypeface(null, Typeface.BOLD);

            blocDate.addView(tvJour);

            TextView tvMois = new TextView(this);
            tvMois.setText(new SimpleDateFormat(
                    "MMM", Locale.getDefault()
            ).format(date));

            tvMois.setTextColor(Color.parseColor("#68778D"));
            tvMois.setTextSize(10);
            tvMois.setTypeface(null, Typeface.BOLD);

            blocDate.addView(tvMois);
        }

        ligne.addView(blocDate);

        // Informations de l'échéance
        LinearLayout informations = new LinearLayout(this);

        LinearLayout.LayoutParams infoParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        infoParams.setMargins(dp(14), 0, 0, 0);

        informations.setLayoutParams(infoParams);
        informations.setOrientation(LinearLayout.VERTICAL);

        TextView tvTitre = new TextView(this);
        tvTitre.setText(task.getTitle());
        tvTitre.setTextColor(Color.parseColor("#172B4D"));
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

            params.topMargin = dp(5);

            tvMatiere.setLayoutParams(params);
            tvMatiere.setText(nomMatiere);
            tvMatiere.setTextColor(Color.parseColor("#68778D"));
            tvMatiere.setTextSize(12);

            informations.addView(tvMatiere);
        }

        ligne.addView(informations);

        llEcheancesContainer.addView(ligne);
    }

    // ---------------- METHODES UTILITAIRES ----------------

    private boolean estTerminee(Task task) {

        return task.getStatus() != null
                && task.getStatus().trim().equalsIgnoreCase("Terminée");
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

    private boolean estDateValide(String date) {

        return convertirDate(date) != null;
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
        separateur.setBackgroundColor(Color.parseColor("#E8EDF5"));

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
        tvMessage.setTextColor(Color.parseColor("#68778D"));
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
