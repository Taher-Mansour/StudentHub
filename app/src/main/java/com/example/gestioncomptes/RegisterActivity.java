
package com.example.gestioncomptes;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText etNom, etPrenom, etEmail;
    private EditText etPassword, etConfirmPassword;

    private Button btnRegister;
    private TextView tvLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        UserManager.initialiser(this);

        etNom = findViewById(R.id.etNom);
        etPrenom = findViewById(R.id.etPrenom);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);

        btnRegister.setOnClickListener(v -> verifierInscription());

        tvLogin.setOnClickListener(v -> {
            Intent intent = new Intent(
                    RegisterActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);
            finish();
        });
    }

    private void verifierInscription() {
        String nom = etNom.getText().toString().trim();
        String prenom = etPrenom.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmation = etConfirmPassword.getText().toString();

        if (nom.isEmpty()) {
            etNom.setError(getString(R.string.register_name_required));
            etNom.requestFocus();
            return;
        }

        if (prenom.isEmpty()) {
            etPrenom.setError(getString(R.string.register_firstname_required));
            etPrenom.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            etEmail.setError(getString(R.string.register_email_required));
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError(getString(R.string.register_password_required));
            etPassword.requestFocus();
            return;
        }

        if (confirmation.isEmpty()) {
            etConfirmPassword.setError(
                    getString(R.string.register_confirm_password)
            );
            etConfirmPassword.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.register_email_invalid));
            etEmail.requestFocus();
            return;
        }

        if (password.length() < 8) {
            etPassword.setError(
                    getString(R.string.register_password_minimum)
            );
            etPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmation)) {
            etConfirmPassword.setError(
                    getString(R.string.register_passwords_mismatch)
            );
            etConfirmPassword.requestFocus();
            return;
        }

        if (UserManager.emailExiste(email)) {
            etEmail.setError(
                    getString(R.string.register_email_used)
            );
            etEmail.requestFocus();
            return;
        }

        boolean resultat = UserManager.ajouterUser(
                nom,
                prenom,
                email,
                password
        );

        if (resultat) {
            Toast.makeText(
                    this,
                    R.string.register_success,
                    Toast.LENGTH_SHORT
            ).show();

            Intent intent = new Intent(
                    RegisterActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);
            finish();

        } else {
            Toast.makeText(
                    this,
                    R.string.register_error,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
