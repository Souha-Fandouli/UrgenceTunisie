package com.example.urgencetunis;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class LanguageSelectionActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "app_settings";
    private static final String KEY_LANGUAGE = "app_language";
    private static final String KEY_FIRST_LAUNCH = "first_launch";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Si ce n'est pas le premier lancement → aller directement à MainActivity
        if (!prefs.getBoolean(KEY_FIRST_LAUNCH, true)) {
            startMainActivity();
            return;
        }

        setContentView(R.layout.activity_language_selection);
        setupLanguageButtons();
    }

    private void setupLanguageButtons() {
        Button btnFrench = findViewById(R.id.btn_french);
        Button btnArabic = findViewById(R.id.btn_arabic);
        Button btnEnglish = findViewById(R.id.btn_english);

        btnFrench.setOnClickListener(v -> selectLanguage("fr"));
        btnArabic.setOnClickListener(v -> selectLanguage("ar"));
        btnEnglish.setOnClickListener(v -> selectLanguage("en"));
    }

    private void selectLanguage(String languageCode) {
        // Sauvegarder la langue choisie + marquer comme "premier lancement terminé"
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(KEY_LANGUAGE, languageCode);
        editor.putBoolean(KEY_FIRST_LAUNCH, false);
        editor.apply();

        // Appliquer la langue
        setLocaleAndRestart(languageCode);
    }

    private void setLocaleAndRestart(String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);

        Configuration config = new Configuration();
        config.setLocale(locale);

        // Android 13+ (API 33+) : méthode recommandée
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            getResources().updateConfiguration(config, getResources().getDisplayMetrics());
            recreate(); // Recrée l'activité avec la nouvelle langue
        } else {
            // Anciennes versions
            getResources().updateConfiguration(config, getResources().getDisplayMetrics());
            recreate();
        }

        // Démarrer MainActivity après changement de langue
        startMainActivity();
    }

    private void startMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        // Empêche de quitter l'app avant de choisir une langue
        moveTaskToBack(true);
    }
}