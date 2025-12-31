package com.example.urgencetunis;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.urgencetunis.databinding.ActivityRegisterBinding;
import com.example.urgencetunis.model.User;
import com.example.urgencetunis.model.AuthTokens;
import com.example.urgencetunis.network.ApiService;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageHelper.applySavedLanguage(this);
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        apiService = new ApiService(this);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setupClickListeners();
    }

    private void setupClickListeners() {
        binding.buttonRegister.setOnClickListener(v -> attemptRegistration());
        binding.textViewLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void attemptRegistration() {
        String fullName = binding.editTextFullName.getText().toString().trim();
        String email = binding.editTextEmail.getText().toString().trim();
        String phone = binding.editTextPhone.getText().toString().trim();
        String password = binding.editTextPassword.getText().toString().trim();
        String confirmPassword = binding.editTextConfirmPassword.getText().toString().trim();

        if (!validateInputs(fullName, email, phone, password, confirmPassword)) {
            return;
        }

        registerUser(fullName, email, phone, password);
    }

    private boolean validateInputs(String fullName, String email, String phone,
                                   String password, String confirmPassword) {

        if (TextUtils.isEmpty(fullName)) {
            showError(getString(R.string.error_name_required));
            return false;
        }

        if (TextUtils.isEmpty(email)) {
            showError(getString(R.string.error_email_required));
            return false;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(getString(R.string.error_email_invalid));
            return false;
        }

        if (TextUtils.isEmpty(phone)) {
            showError(getString(R.string.error_phone_required));
            return false;
        }

        // Validation simple du téléphone tunisien
        String cleanPhone = phone.replaceAll("[^0-9+]", "");
        if (!cleanPhone.matches("^(\\+216|00216)?[2-9][0-9]{7}$")) {
            showError(getString(R.string.error_phone_invalid));
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            showError(getString(R.string.error_password_required));
            return false;
        }

        if (password.length() < 8) {
            showError(getString(R.string.error_password_min_length));
            return false;
        }

        if (!password.matches(".*[A-Z].*")) {
            showError(getString(R.string.error_password_uppercase));
            return false;
        }

        if (!password.matches(".*[a-z].*")) {
            showError(getString(R.string.error_password_lowercase));
            return false;
        }

        if (!password.matches(".*[0-9].*")) {
            showError(getString(R.string.error_password_number));
            return false;
        }

        if (!password.equals(confirmPassword)) {
            showError(getString(R.string.error_password_mismatch));
            return false;
        }

        return true;
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void registerUser(String fullName, String email, String phone, String password) {
        binding.buttonRegister.setEnabled(false);
        binding.buttonRegister.setText(getString(R.string.creating_account));

        apiService.registerUser(fullName, email, phone, password, new ApiService.AuthCallback() {
            @Override
            public void onSuccess(String message, User user, AuthTokens tokens) {
                runOnUiThread(() -> {
                    binding.buttonRegister.setEnabled(true);
                    binding.buttonRegister.setText(getString(R.string.register));

                    Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_SHORT).show();

                    // Rediriger vers MainActivity
                    Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    binding.buttonRegister.setEnabled(true);
                    binding.buttonRegister.setText(getString(R.string.register));
                    Toast.makeText(RegisterActivity.this, error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}