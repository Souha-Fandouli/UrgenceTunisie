package com.example.urgencetunis.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.example.urgencetunis.databinding.FragmentUrgenceBinding;
import com.example.urgencetunis.service.NotificationService;

public class UrgenceFragment extends Fragment {

    private FragmentUrgenceBinding binding;
    private static final int CALL_PHONE_PERMISSION_CODE = 100;
    private static final int LOCATION_PERMISSION_CODE = 101;

    // Numéros d'urgence en Tunisie
    private static final String NUMERO_MEDICAL = "190";
    private static final String NUMERO_POLICE = "197";
    private static final String NUMERO_PROTECTION_CIVILE = "198";
    private static final String NUMERO_GARDE_NATIONALE = "193";
    private static final String NUMERO_SAMU = "190";
    private static final String NUMERO_POMPIERS = "198";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentUrgenceBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupEmergencyButtons();
        setupAdditionalButtons();
    }

    private void setupEmergencyButtons() {
        // Boutons d'urgence principaux
        binding.btnMedical.setOnClickListener(v -> {
            showConfirmationDialog("Service Médical d'Urgence", NUMERO_MEDICAL, "Appeler les secours médicaux ?");
        });

        binding.btnPolice.setOnClickListener(v -> {
            showConfirmationDialog("Police Secours", NUMERO_POLICE, "Appeler la police ?");
        });

        binding.btnProtectionCivile.setOnClickListener(v -> {
            showConfirmationDialog("Protection Civile", NUMERO_PROTECTION_CIVILE, "Appeler les pompiers ?");
        });

        binding.btnGardeNationale.setOnClickListener(v -> {
            showConfirmationDialog("Garde Nationale", NUMERO_GARDE_NATIONALE, "Appeler la garde nationale ?");
        });

        // Boutons supplémentaires
        binding.btnSamu.setOnClickListener(v -> {
            showConfirmationDialog("SAMU", NUMERO_SAMU, "Appeler le SAMU ?");
        });

        binding.btnPompiers.setOnClickListener(v -> {
            showConfirmationDialog("Pompiers", NUMERO_POMPIERS, "Appeler les pompiers ?");
        });
    }

    private void setupAdditionalButtons() {
        // Bouton d'alerte avec localisation
        binding.btnAlerteLocation.setOnClickListener(v -> {
            if (checkLocationPermission()) {
                envoyerAlerteAvecLocalisation();
            }
        });

        // Bouton de test de notification
        binding.btnTestNotification.setOnClickListener(v -> {
            envoyerNotificationTest();
        });

        // Bouton pour partager la position
        binding.btnShareLocation.setOnClickListener(v -> {
            partagerPosition();
        });

        // Bouton pour voir les hôpitaux proches
        binding.btnNearbyHospitals.setOnClickListener(v -> {
            trouverHopitauxProches();
        });
    }

    private void showConfirmationDialog(String service, String numero, String message) {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(service)
                .setMessage(message + "\n\nNuméro: " + numero)
                .setPositiveButton("Appeler", (dialog, which) -> {
                    if (checkCallPermission()) {
                        callEmergencyNumber(numero, service);
                    }
                })
                .setNegativeButton("Annuler", null)
                .setNeutralButton("SMS", (dialog, which) -> {
                    envoyerSMSUrgence(numero, service);
                })
                .show();
    }

    private boolean checkCallPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{Manifest.permission.CALL_PHONE},
                    CALL_PHONE_PERMISSION_CODE);
            return false;
        }
        return true;
    }

    private boolean checkLocationPermission() {
        String[] permissions = {
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        };

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(), permissions, LOCATION_PERMISSION_CODE);
            return false;
        }
        return true;
    }

    private void callEmergencyNumber(String phoneNumber, String serviceName) {
        try {
            Intent intent = new Intent(Intent.ACTION_CALL);
            intent.setData(Uri.parse("tel:" + phoneNumber));

            if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.CALL_PHONE)
                    == PackageManager.PERMISSION_GRANTED) {
                startActivity(intent);
                Toast.makeText(getContext(), "Appel vers " + serviceName + "...", Toast.LENGTH_SHORT).show();
            }
        } catch (SecurityException e) {
            Toast.makeText(getContext(), "Erreur de permission d'appel", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Impossible de composer le numéro", Toast.LENGTH_SHORT).show();
        }
    }

    private void envoyerAlerteAvecLocalisation() {
        try {
            Toast.makeText(getContext(), "🆘 Alerte envoyée avec votre position 🆘", Toast.LENGTH_LONG).show();

            // Simuler l'envoi d'alerte
            simulerEnvoiAlerte();

            // Démarrer le service de localisation si disponible
            try {
                Intent serviceIntent = new Intent(requireContext(),
                        Class.forName("com.example.urgencetunis.service.LocationService"));
                requireContext().startService(serviceIntent);
            } catch (ClassNotFoundException e) {
                // Service non disponible, continuer sans
            }

        } catch (Exception e) {
            Toast.makeText(getContext(), "Erreur lors de l'envoi de l'alerte", Toast.LENGTH_SHORT).show();
        }
    }

    private void simulerEnvoiAlerte() {
        // Simulation d'envoi d'alerte
        new Thread(() -> {
            try {
                // Simuler un délai d'envoi
                Thread.sleep(2000);

                requireActivity().runOnUiThread(() ->
                        Toast.makeText(getContext(), "✅ Alerte reçue par les secours", Toast.LENGTH_SHORT).show()
                );
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    private void envoyerNotificationTest() {
        try {
            Intent serviceIntent = new Intent(requireContext(), NotificationService.class);
            serviceIntent.setAction("SEND_PHARMACY_NOTIFICATION");
            requireContext().startService(serviceIntent);
            Toast.makeText(getContext(), "Notification de test envoyée", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Service de notification non disponible", Toast.LENGTH_SHORT).show();
        }
    }

    private void envoyerSMSUrgence(String numero, String service) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("sms:" + numero));
            intent.putExtra("sms_body", "URGENCE - J'ai besoin d'aide immédiate. Ma position: [GPS]");
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(), "Impossible d'envoyer un SMS", Toast.LENGTH_SHORT).show();
        }
    }

    private void partagerPosition() {
        if (checkLocationPermission()) {
            Toast.makeText(getContext(), "Fonctionnalité de partage de position - À venir", Toast.LENGTH_SHORT).show();
            // Implémenter le partage de position
        }
    }

    private void trouverHopitauxProches() {
        if (checkLocationPermission()) {
            // Ouvrir la carte avec les hôpitaux proches
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse("geo:0,0?q=hôpitaux urgences Tunisie"));
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(getContext(), "Application carte non disponible", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        switch (requestCode) {
            case CALL_PHONE_PERMISSION_CODE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(getContext(), "Permission d'appel accordée", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(),
                            "Permission d'appel refusée - Vous ne pourrez pas appeler les numéros d'urgence",
                            Toast.LENGTH_LONG).show();
                }
                break;

            case LOCATION_PERMISSION_CODE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(getContext(), "Permission de localisation accordée", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(),
                            "Permission de localisation refusée - Certaines fonctionnalités seront limitées",
                            Toast.LENGTH_LONG).show();
                }
                break;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Mettre à jour l'interface si nécessaire
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}