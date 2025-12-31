package com.example.urgencetunis;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.urgencetunis.databinding.ActivityLoginBinding;
import com.example.urgencetunis.model.User;
import com.example.urgencetunis.model.AuthTokens;
import com.example.urgencetunis.network.ApiService;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageHelper.applySavedLanguage(this);
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        apiService = new ApiService(this);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Vérifier si déjà connecté
        if (apiService.isLoggedIn()) {
            navigateToMainActivity();
            return;
        }

        setupClickListeners();
    }

    private void setupClickListeners() {
        binding.buttonLogin.setOnClickListener(v -> attemptLogin());
        binding.textViewRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
        binding.buttonGuest.setOnClickListener(v -> navigateAsGuest());
        binding.textViewForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());
    }

    private void attemptLogin() {
        String email = binding.editTextEmail.getText().toString().trim();
        String password = binding.editTextPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            showError(getString(R.string.error_email_required));
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(getString(R.string.error_email_invalid));
            return;
        }

        if (TextUtils.isEmpty(password)) {
            showError(getString(R.string.error_password_required));
            return;
        }

        loginUser(email, password);
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void loginUser(String email, String password) {
        binding.buttonLogin.setEnabled(false);
        binding.buttonLogin.setText(getString(R.string.logging_in));

        apiService.loginUser(email, password, new ApiService.AuthCallback() {
            @Override
            public void onSuccess(String message, User user, AuthTokens tokens) {
                runOnUiThread(() -> {
                    binding.buttonLogin.setEnabled(true);
                    binding.buttonLogin.setText(getString(R.string.login));
                    Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
                    navigateToMainActivity();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    binding.buttonLogin.setEnabled(true);
                    binding.buttonLogin.setText(getString(R.string.login));
                    Toast.makeText(LoginActivity.this, error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void showForgotPasswordDialog() {
        // Implémentez cette fonction si votre API la supporte
        Toast.makeText(this, "Fonctionnalité à venir", Toast.LENGTH_SHORT).show();
    }

    private void navigateAsGuest() {
        // Pour le mode invité, on ne sauvegarde pas de token
        Toast.makeText(this, getString(R.string.guest_mode_activated), Toast.LENGTH_SHORT).show();
        navigateToMainActivity();
    }

    private void navigateToMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finishAffinity();
    }
}