package com.example.gestioncomptes;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gestioncomptes.models.Subject;
import com.example.gestioncomptes.models.Task;
import com.example.gestioncomptes.models.User;

import java.util.ArrayList;
import java.util.function.Consumer;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileAvatar;
    private TextView tvProfileFullName;
    private TextView tvProfileEmail;
    private TextView tvProfileSubjectsCount;
    private TextView tvProfileTasksCount;
    private TextView tvProfileFirstName;
    private TextView tvProfileLastName;
    private TextView tvProfileEmailDetail;
    private TextView tvProfileThemeValue;
    private TextView tvProfileLanguageValue;

    private LinearLayout llThemePreference;
    private LinearLayout llLanguagePreference;

    private Button btnEditProfile;
    private Button btnChangePassword;
    private Button btnLogout;

    private DatabaseHelper databaseHelper;
    private int userId;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        BottomNavigation.configure(this, BottomNavigation.TAB_PROFILE);

        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, R.string.user_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        databaseHelper = new DatabaseHelper(this);

        initialiserComposants();
        configurerActions();
        chargerProfil();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (databaseHelper != null && userId != -1) {
            chargerProfil();
        }
    }

    private void initialiserComposants() {
        tvProfileAvatar = findViewById(R.id.tvProfileAvatar);
        tvProfileFullName = findViewById(R.id.tvProfileFullName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvProfileSubjectsCount = findViewById(R.id.tvProfileSubjectsCount);
        tvProfileTasksCount = findViewById(R.id.tvProfileTasksCount);
        tvProfileFirstName = findViewById(R.id.tvProfileFirstName);
        tvProfileLastName = findViewById(R.id.tvProfileLastName);
        tvProfileEmailDetail = findViewById(R.id.tvProfileEmailDetail);
        tvProfileThemeValue = findViewById(R.id.tvProfileThemeValue);
        tvProfileLanguageValue = findViewById(R.id.tvProfileLanguageValue);

        llThemePreference = findViewById(R.id.llThemePreference);
        llLanguagePreference = findViewById(R.id.llLanguagePreference);

        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void configurerActions() {
        llThemePreference.setOnClickListener(v -> ouvrirDialogueTheme());
        llLanguagePreference.setOnClickListener(v -> ouvrirDialogueLangue());
        btnEditProfile.setOnClickListener(v -> ouvrirDialogueModificationProfil());
        btnChangePassword.setOnClickListener(v -> ouvrirDialogueMotDePasse());
        btnLogout.setOnClickListener(v -> confirmerDeconnexion());
    }

    private void chargerProfil() {
        currentUser = databaseHelper.getUserById(userId);
        if (currentUser == null) {
            Toast.makeText(this, R.string.user_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvProfileAvatar.setText(ProfileUtils.obtenirInitiales(
                currentUser.getPrenom(),
                currentUser.getNom()
        ));
        tvProfileFullName.setText(ProfileUtils.formaterNomComplet(
                currentUser.getPrenom(),
                currentUser.getNom()
        ));
        tvProfileEmail.setText(currentUser.getEmail());
        tvProfileFirstName.setText(currentUser.getPrenom());
        tvProfileLastName.setText(currentUser.getNom());
        tvProfileEmailDetail.setText(currentUser.getEmail());

        ArrayList<Subject> subjects = databaseHelper.getSubjectsByUserId(userId);
        ArrayList<Task> tasks = databaseHelper.getTasksByUserId(userId);
        tvProfileSubjectsCount.setText(String.valueOf(subjects != null ? subjects.size() : 0));
        tvProfileTasksCount.setText(String.valueOf(tasks != null ? tasks.size() : 0));
        afficherPreferences();
    }

    private void afficherPreferences() {
        tvProfileThemeValue.setText(libelleTheme(AppPreferences.getTheme(this)));
        tvProfileLanguageValue.setText(libelleLangue(AppPreferences.getLangue(this)));
    }

    private String libelleTheme(String theme) {
        if (AppPreferences.THEME_LIGHT.equals(theme)) {
            return getString(R.string.theme_light);
        }
        if (AppPreferences.THEME_DARK.equals(theme)) {
            return getString(R.string.theme_dark);
        }
        return getString(R.string.theme_system);
    }

    private String libelleLangue(String langue) {
        if (AppPreferences.LANGUAGE_FRENCH.equals(langue)) {
            return getString(R.string.language_french);
        }
        if (AppPreferences.LANGUAGE_ENGLISH.equals(langue)) {
            return getString(R.string.language_english);
        }
        return getString(R.string.language_system);
    }

    private void ouvrirDialogueTheme() {
        String[] codes = {
                AppPreferences.THEME_SYSTEM,
                AppPreferences.THEME_LIGHT,
                AppPreferences.THEME_DARK
        };
        String[] libelles = {
                getString(R.string.theme_system),
                getString(R.string.theme_light),
                getString(R.string.theme_dark)
        };
        ouvrirDialogueSelection(
                R.string.profile_theme_dialog_title,
                codes,
                libelles,
                AppPreferences.getTheme(this),
                code -> {
                    AppPreferences.setTheme(this, code);
                    afficherPreferences();
                    Toast.makeText(this, R.string.profile_theme_updated, Toast.LENGTH_SHORT).show();
                }
        );
    }

    private void ouvrirDialogueLangue() {
        String[] codes = {
                AppPreferences.LANGUAGE_SYSTEM,
                AppPreferences.LANGUAGE_FRENCH,
                AppPreferences.LANGUAGE_ENGLISH
        };
        String[] libelles = {
                getString(R.string.language_system),
                getString(R.string.language_french),
                getString(R.string.language_english)
        };
        ouvrirDialogueSelection(
                R.string.profile_language_dialog_title,
                codes,
                libelles,
                AppPreferences.getLangue(this),
                code -> {
                    AppPreferences.setLangue(this, code);
                    afficherPreferences();
                    Toast.makeText(this, R.string.profile_language_updated, Toast.LENGTH_SHORT).show();
                }
        );
    }

    private void ouvrirDialogueSelection(
            int titleResId,
            String[] codes,
            String[] libelles,
            String valeurActuelle,
            Consumer<String> onSelected
    ) {
        int selection = indexDansTableau(codes, valeurActuelle);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(titleResId)
                .setSingleChoiceItems(libelles, selection, (d, which) -> {
                    d.dismiss();
                    onSelected.accept(codes[which]);
                })
                .setNegativeButton(R.string.cancel, (d, which) -> d.dismiss())
                .create();

        styliserDialogue(dialog, getColor(R.color.brand_primary));
        dialog.show();
    }

    private int indexDansTableau(String[] valeurs, String cible) {
        for (int i = 0; i < valeurs.length; i++) {
            if (valeurs[i].equals(cible)) {
                return i;
            }
        }
        return 0;
    }

    private void ouvrirDialogueModificationProfil() {
        if (currentUser == null) {
            return;
        }

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_profile, null);
        EditText etPrenom = dialogView.findViewById(R.id.etEditPrenom);
        EditText etNom = dialogView.findViewById(R.id.etEditNom);
        EditText etEmail = dialogView.findViewById(R.id.etEditEmail);

        etPrenom.setText(currentUser.getPrenom());
        etNom.setText(currentUser.getNom());
        etEmail.setText(currentUser.getEmail());

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.profile_edit_info)
                .setView(dialogView)
                .setNegativeButton(R.string.cancel, (d, which) -> d.dismiss())
                .setPositiveButton(R.string.save_changes, null)
                .create();

        dialog.setOnShowListener(d -> {
            appliquerStyleDialogue(dialog, getColor(R.color.brand_primary));
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String prenom = etPrenom.getText().toString().trim();
                String nom = etNom.getText().toString().trim();
                String email = etEmail.getText().toString().trim();

                if (prenom.isEmpty()) {
                    etPrenom.setError(getString(R.string.register_firstname_required));
                    etPrenom.requestFocus();
                    return;
                }
                if (nom.isEmpty()) {
                    etNom.setError(getString(R.string.register_name_required));
                    etNom.requestFocus();
                    return;
                }
                if (email.isEmpty()) {
                    etEmail.setError(getString(R.string.register_email_required));
                    etEmail.requestFocus();
                    return;
                }
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    etEmail.setError(getString(R.string.register_email_invalid));
                    etEmail.requestFocus();
                    return;
                }
                if (databaseHelper.emailExistePourAutreUtilisateur(email, userId)) {
                    etEmail.setError(getString(R.string.register_email_used));
                    etEmail.requestFocus();
                    return;
                }

                boolean succes = databaseHelper.modifierProfilUtilisateur(userId, nom, prenom, email);
                if (succes) {
                    Toast.makeText(this, R.string.profile_updated, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    chargerProfil();
                } else {
                    Toast.makeText(this, R.string.profile_update_error, Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void ouvrirDialogueMotDePasse() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_change_password, null);
        EditText etCurrentPassword = dialogView.findViewById(R.id.etCurrentPassword);
        EditText etNewPassword = dialogView.findViewById(R.id.etNewPassword);
        EditText etConfirmNewPassword = dialogView.findViewById(R.id.etConfirmNewPassword);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.profile_change_password)
                .setView(dialogView)
                .setNegativeButton(R.string.cancel, (d, which) -> d.dismiss())
                .setPositiveButton(R.string.save_changes, null)
                .create();

        dialog.setOnShowListener(d -> {
            appliquerStyleDialogue(dialog, getColor(R.color.brand_primary));
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String currentPassword = etCurrentPassword.getText().toString();
                String newPassword = etNewPassword.getText().toString();
                String confirmPassword = etConfirmNewPassword.getText().toString();

                if (currentPassword.isEmpty()) {
                    etCurrentPassword.setError(getString(R.string.profile_current_password_required));
                    etCurrentPassword.requestFocus();
                    return;
                }
                if (newPassword.isEmpty()) {
                    etNewPassword.setError(getString(R.string.register_password_required));
                    etNewPassword.requestFocus();
                    return;
                }
                if (!ProfileUtils.estMotDePasseValide(newPassword)) {
                    etNewPassword.setError(getString(R.string.register_password_minimum));
                    etNewPassword.requestFocus();
                    return;
                }
                if (confirmPassword.isEmpty()) {
                    etConfirmNewPassword.setError(getString(R.string.register_confirm_password));
                    etConfirmNewPassword.requestFocus();
                    return;
                }
                if (!ProfileUtils.motsDePasseIdentiques(newPassword, confirmPassword)) {
                    etConfirmNewPassword.setError(getString(R.string.register_passwords_mismatch));
                    etConfirmNewPassword.requestFocus();
                    return;
                }
                if (!databaseHelper.verifierMotDePasse(userId, currentPassword)) {
                    etCurrentPassword.setError(getString(R.string.profile_current_password_invalid));
                    etCurrentPassword.requestFocus();
                    return;
                }

                boolean succes = databaseHelper.modifierMotDePasse(userId, currentPassword, newPassword);
                if (succes) {
                    Toast.makeText(this, R.string.profile_password_updated, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, R.string.profile_password_update_error, Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void confirmerDeconnexion() {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.profile_logout_title)
                .setMessage(R.string.profile_logout_message)
                .setNegativeButton(R.string.cancel, (d, which) -> d.dismiss())
                .setPositiveButton(R.string.logout, (d, which) -> deconnecter())
                .create();

        styliserDialogue(dialog, getColor(R.color.subject_delete));
        dialog.show();
    }

    private void deconnecter() {
        Toast.makeText(this, R.string.profile_logout_success, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void styliserDialogue(AlertDialog dialog, int positiveButtonColor) {
        dialog.setOnShowListener(d -> appliquerStyleDialogue(dialog, positiveButtonColor));
    }

    private void appliquerStyleDialogue(AlertDialog dialog, int positiveButtonColor) {
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(R.drawable.bg_dialog_subject);
        }

        int titleId = getResources().getIdentifier("alertTitle", "id", "android");
        TextView title = dialog.findViewById(titleId);
        if (title != null) {
            title.setTextColor(getColor(R.color.text_primary));
            title.setTextSize(20);
        }

        int messageId = getResources().getIdentifier("message", "id", "android");
        TextView message = dialog.findViewById(messageId);
        if (message != null) {
            message.setTextColor(getColor(R.color.text_secondary));
            message.setTextSize(15);
        }

        Button negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        if (negativeButton != null) {
            negativeButton.setTextColor(getColor(R.color.text_secondary));
        }

        Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (positiveButton != null) {
            positiveButton.setTextColor(positiveButtonColor);
        }
    }
}
