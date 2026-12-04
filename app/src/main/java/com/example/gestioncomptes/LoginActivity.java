
package com.example.gestioncomptes;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvCreateAccount;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        UserManager.initialiser(this);

        databaseHelper = new DatabaseHelper(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvCreateAccount = findViewById(R.id.tvCreateAccount);

        btnLogin.setOnClickListener(v -> verifierConnexion());

        tvCreateAccount.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            );

            startActivity(intent);
        });
    }

    private void verifierConnexion() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(
                    this,
                    R.string.login_fill_fields,
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        boolean utilisateurTrouve =
                UserManager.verifierConnexion(email, password);

        if (utilisateurTrouve) {
            int userId = databaseHelper.getUserId(email);

            if (userId == -1) {
                Toast.makeText(
                        this,
                        R.string.login_user_retrieval_error,
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            Toast.makeText(
                    this,
                    R.string.login_success,
                    Toast.LENGTH_SHORT
            ).show();

            Intent intent = new Intent(
                    LoginActivity.this,
                    HomeActivity.class
            );

            intent.putExtra("USER_ID", userId);
            intent.putExtra("USER_EMAIL", email);

            startActivity(intent);
            finish();

        } else {
            Toast.makeText(
                    this,
                    R.string.login_invalid_credentials,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
