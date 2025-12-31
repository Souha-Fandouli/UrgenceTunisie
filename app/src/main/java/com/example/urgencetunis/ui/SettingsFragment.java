package com.example.urgencetunis.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.example.urgencetunis.databinding.FragmentSettingsBinding;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private SharedPreferences sharedPreferences;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sharedPreferences = requireContext().getSharedPreferences("app_settings", requireContext().MODE_PRIVATE);

        loadSettings();
        setupListeners();
    }

    private void loadSettings() {
        // Charger les paramètres sauvegardés
        boolean notifications = sharedPreferences.getBoolean("notifications", true);
        boolean darkMode = sharedPreferences.getBoolean("dark_mode", false);
        boolean gpsAuto = sharedPreferences.getBoolean("gps_auto", true);
        boolean vibration = sharedPreferences.getBoolean("vibration", true);

        binding.switchNotifications.setChecked(notifications);
        binding.switchDarkMode.setChecked(darkMode);
        binding.switchGpsAuto.setChecked(gpsAuto);
        binding.switchVibration.setChecked(vibration);
    }

    private void setupListeners() {
        // Switches
        binding.switchNotifications.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                sharedPreferences.edit().putBoolean("notifications", isChecked).apply();
                Toast.makeText(getContext(), "Notifications " + (isChecked ? "activées" : "désactivées"), Toast.LENGTH_SHORT).show();
            }
        });

        binding.switchDarkMode.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                sharedPreferences.edit().putBoolean("dark_mode", isChecked).apply();
                Toast.makeText(getContext(), "Redémarrez l'application pour appliquer le thème", Toast.LENGTH_LONG).show();
            }
        });

        binding.switchGpsAuto.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                sharedPreferences.edit().putBoolean("gps_auto", isChecked).apply();
            }
        });

        binding.switchVibration.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                sharedPreferences.edit().putBoolean("vibration", isChecked).apply();
            }
        });

        // Boutons
        binding.btnClearCache.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearCache();
            }
        });

        binding.btnResetSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetSettings();
            }
        });

        binding.btnContact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                contactSupport();
            }
        });

        binding.btnRateApp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rateApp();
            }
        });

        binding.btnShareApp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareApp();
            }
        });
    }

    private void clearCache() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());
        builder.setTitle("Effacer le cache")
                .setMessage("Voulez-vous effacer toutes les données mises en cache ?")
                .setPositiveButton("Effacer", (dialog, which) -> {
                    // Effacer les favoris et autres données cache
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.remove("favorites_hopitaux");
                    editor.remove("favorites_pharmacies");
                    editor.apply();
                    Toast.makeText(getContext(), "Cache effacé", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void resetSettings() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());
        builder.setTitle("Réinitialiser les paramètres")
                .setMessage("Voulez-vous restaurer les paramètres par défaut ?")
                .setPositiveButton("Réinitialiser", (dialog, which) -> {
                    sharedPreferences.edit().clear().apply();
                    loadSettings();
                    Toast.makeText(getContext(), "Paramètres réinitialisés", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void contactSupport() {
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:support@urgencetunisie.tn"));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Support - Urgence Tunisie");

        if (emailIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivity(emailIntent);
        } else {
            Toast.makeText(getContext(), "Aucune application email installée", Toast.LENGTH_SHORT).show();
        }
    }

    private void rateApp() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=" + requireContext().getPackageName())));
        } catch (android.content.ActivityNotFoundException e) {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + requireContext().getPackageName())));
        }
    }

    private void shareApp() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Urgence Tunisie");
        shareIntent.putExtra(Intent.EXTRA_TEXT,
                "Téléchargez l'application Urgence Tunisie - Votre compagnon de sécurité médicale\n\n" +
                        "https://play.google.com/store/apps/details?id=" + requireContext().getPackageName());

        startActivity(Intent.createChooser(shareIntent, "Partager l'application"));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}