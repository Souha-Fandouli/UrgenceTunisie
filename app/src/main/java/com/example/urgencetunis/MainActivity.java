package com.example.urgencetunis;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.urgencetunis.databinding.ActivityMainBinding;
import com.example.urgencetunis.ui.*;
import com.example.urgencetunis.LanguageHelper;
import com.example.urgencetunis.network.ApiService;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private ApiService apiService;
    private boolean isGuestMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageHelper.applySavedLanguage(this);
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        apiService = new ApiService(this);

        // Vérifier le mode (connecté ou invité)
        isGuestMode = !apiService.isLoggedIn();

        initViews();
        setupListeners();
        showUrgenceFragment();
        showWelcomeMessage();
    }

    private void initViews() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.app_name));
        }
        updateButtonStates(binding.btnUrgence);
        updateButtonTexts();
    }

    private void updateButtonTexts() {
        binding.btnUrgence.setText(getString(R.string.emergency));
        binding.btnHopitaux.setText(getString(R.string.hospitals));
        binding.btnPharmacies.setText(getString(R.string.pharmacies));
        binding.btnFirstAid.setText(getString(R.string.first_aid));
    }

    private void setupListeners() {
        binding.btnUrgence.setOnClickListener(v -> {
            showUrgenceFragment();
            updateButtonStates(binding.btnUrgence);
        });
        binding.btnHopitaux.setOnClickListener(v -> {
            showHopitauxFragment();
            updateButtonStates(binding.btnHopitaux);
        });
        binding.btnPharmacies.setOnClickListener(v -> {
            showPharmaciesFragment();
            updateButtonStates(binding.btnPharmacies);
        });
        binding.btnFirstAid.setOnClickListener(v -> {
            showFirstAidFragment();
            updateButtonStates(binding.btnFirstAid);
        });
    }

    private void showWelcomeMessage() {
        if (isGuestMode) {
            Toast.makeText(this, getString(R.string.guest_mode_welcome), Toast.LENGTH_LONG).show();
        } else {
            com.example.urgencetunis.model.User user = apiService.getCurrentUser();
            if (user != null) {
                String welcome = getString(R.string.welcome_message, user.getFullName());
                Toast.makeText(this, welcome, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showUrgenceFragment() {
        replaceFragment(new UrgenceFragment());
        updateActionBarTitle(getString(R.string.emergency));
        updateButtonStates(binding.btnUrgence);
    }

    private void showHopitauxFragment() {
        replaceFragment(new HopitauxFragment());
        updateActionBarTitle(getString(R.string.hospitals));
        updateButtonStates(binding.btnHopitaux);
    }

    private void showPharmaciesFragment() {
        replaceFragment(new PharmaciesFragment());
        updateActionBarTitle(getString(R.string.pharmacies));
        updateButtonStates(binding.btnPharmacies);
    }

    private void showFirstAidFragment() {
        replaceFragment(new FirstAidFragment());
        updateActionBarTitle(getString(R.string.first_aid));
        updateButtonStates(binding.btnFirstAid);
    }

    private void showSettingsFragment() {
        replaceFragment(new SettingsFragment());
        updateActionBarTitle(getString(R.string.settings));
        updateButtonStates(null);
    }

    private void updateActionBarTitle(String title) {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
        }
    }

    private void replaceFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void updateButtonStates(Button activeButton) {
        binding.btnUrgence.setBackgroundColor(Color.parseColor("#666666"));
        binding.btnHopitaux.setBackgroundColor(Color.parseColor("#666666"));
        binding.btnPharmacies.setBackgroundColor(Color.parseColor("#666666"));
        binding.btnFirstAid.setBackgroundColor(Color.parseColor("#666666"));

        if (activeButton != null) {
            activeButton.setBackgroundColor(Color.parseColor("#1976D2"));
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);

        MenuItem profileItem = menu.findItem(R.id.menu_profile);
        MenuItem logoutItem = menu.findItem(R.id.menu_logout);

        if (isGuestMode) {
            if (profileItem != null) profileItem.setVisible(false);
            if (logoutItem != null) logoutItem.setTitle(getString(R.string.login));
        } else {
            if (profileItem != null) {
                profileItem.setVisible(true);
                profileItem.setTitle(getString(R.string.profile));
            }
            if (logoutItem != null) logoutItem.setTitle(getString(R.string.logout));
        }

        MenuItem settingsItem = menu.findItem(R.id.menu_settings);
        MenuItem aboutItem = menu.findItem(R.id.menu_about);

        if (settingsItem != null) settingsItem.setTitle(getString(R.string.settings));
        if (aboutItem != null) aboutItem.setTitle(getString(R.string.about));

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.lang_fr) {
            changeLanguage("fr");
            return true;
        }
        else if (id == R.id.lang_ar) {
            changeLanguage("ar");
            return true;
        }
        else if (id == R.id.lang_en) {
            changeLanguage("en");
            return true;
        }
        else if (id == R.id.menu_profile) {
            showProfile();
            return true;
        }
        else if (id == R.id.menu_logout) {
            if (isGuestMode) navigateToLogin();
            else logout();
            return true;
        }
        else if (id == R.id.menu_about) {
            showAbout();
            return true;
        }
        else if (id == R.id.menu_settings) {
            showSettingsFragment();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void changeLanguage(String lang) {
        LanguageHelper.setLocale(MainActivity.this, lang);
        restartActivity();
        Toast.makeText(this, getLanguageChangeMessage(lang), Toast.LENGTH_SHORT).show();
    }

    private void restartActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    private String getLanguageChangeMessage(String languageCode) {
        switch (languageCode) {
            case "fr": return "Langue changée en Français";
            case "ar": return "تم تغيير اللغة إلى العربية";
            case "en": return "Language changed to English";
            default: return getString(R.string.language_changed);
        }
    }

    private void showProfile() {
        com.example.urgencetunis.model.User user = apiService.getCurrentUser();
        if (user != null) {
            String userEmail = user.getEmail();
            String status = isGuestMode ? getString(R.string.guest) : getString(R.string.connected);

            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.profile))
                    .setMessage(getString(R.string.profile_details, userEmail, status))
                    .setPositiveButton(getString(R.string.ok), null)
                    .show();
        }
    }

    private void logout() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.logout))
                .setMessage(getString(R.string.confirm_logout))
                .setPositiveButton(getString(R.string.yes), (d, w) -> {
                    apiService.logoutUser(new ApiService.SimpleCallback() {
                        @Override
                        public void onSuccess(String message) {
                            Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                            navigateToLogin();
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show();
                            navigateToLogin();
                        }
                    });
                })
                .setNegativeButton(getString(R.string.no), null)
                .show();
    }

    private void navigateToLogin() {
        startActivity(new Intent(this, LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }

    private void showAbout() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.about))
                .setMessage(getString(R.string.about_message))
                .setPositiveButton(getString(R.string.ok), null)
                .show();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
        if (current instanceof SettingsFragment || !(current instanceof UrgenceFragment)) {
            showUrgenceFragment();
        } else {
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.exit))
                    .setMessage(getString(R.string.confirm_exit))
                    .setPositiveButton(getString(R.string.yes), (d, w) -> finish())
                    .setNegativeButton(getString(R.string.no), null)
                    .show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}