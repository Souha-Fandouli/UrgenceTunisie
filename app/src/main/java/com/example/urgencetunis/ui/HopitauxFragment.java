package com.example.urgencetunis.ui;
import android.os.Handler;
import android.os.Looper;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import android.Manifest;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import com.example.urgencetunis.databinding.FragmentHopitauxBinding;
import com.example.urgencetunis.model.Hopital;
import com.example.urgencetunis.network.ApiService;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class HopitauxFragment extends Fragment {

    private FragmentHopitauxBinding binding;
    private static final int LOCATION_PERMISSION_CODE = 102;
    private static final int GPS_REQUEST_CODE = 201;
    private List<Hopital> hopitauxList = new ArrayList<>();
    private List<Hopital> hopitauxListTrie = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private FusedLocationProviderClient fusedLocationClient;
    private double currentLatitude = 0;
    private double currentLongitude = 0;
    private ApiService apiService;
    private boolean locationDisponible = false;
    private LocationManager locationManager;
    private LocationCallback locationCallback;
    private Handler locationHandler = new Handler();
    private static final long LOCATION_TIMEOUT = 15000; // 15 secondes timeout

    // Données statiques en cas d'erreur réseau
    private final Hopital[] hopitauxStatiques = {
            new Hopital(1, "Hôpital Charles Nicolle", "Boulevard du 9 Avril, Tunis", "71578900", 36.8065, 10.1815, "Tunis", "CHU"),
            new Hopital(2, "Hôpital La Rabta", "Rue Jebel Lakhdhar, Tunis", "71578000", 36.8135, 10.1632, "Tunis", "CHU"),
            new Hopital(3, "Hôpital Habib Thameur", "Avenue de Carthage, Tunis", "71391000", 36.8000, 10.1833, "Tunis", "CHU"),
            new Hopital(4, "Hôpital Mongi Slim", "La Marsa, Tunis", "71748100", 36.8782, 10.3243, "Tunis", "CHU"),
            new Hopital(5, "CHU Farhat Hached", "Avenue Ibn El Jazzar, Sousse", "73222000", 35.8254, 10.6360, "Sousse", "CHU"),
            new Hopital(6, "CHU Tahar Sfar", "Mahdia", "73681000", 35.5047, 11.0622, "Mahdia", "CHU"),
            new Hopital(7, "CHU Hédi Chaker", "Route El Ain, Sfax", "74246000", 34.7406, 10.7603, "Sfax", "CHU"),
            new Hopital(8, "Hôpital Régional de Gabès", "Gabès", "75270000", 33.8815, 10.0982, "Gabès", "Régional"),
            new Hopital(9, "Hôpital Régional de Gafsa", "Gafsa", "76220000", 34.4259, 8.7842, "Gafsa", "Régional"),
            new Hopital(10, "Hôpital Régional de Médenine", "Médenine", "75640000", 33.3549, 10.5055, "Médenine", "Régional")
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHopitauxBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext());
        apiService = new ApiService(requireContext());
        locationManager = (LocationManager) requireContext().getSystemService(android.content.Context.LOCATION_SERVICE);

        setupLocationCallback();
        setupHopitauxList();
        setupSearchFunctionality();
        setupLocationFunctionality();
        loadHopitauxFromAPI();
    }

    private void setupLocationCallback() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null) {
                    return;
                }
                for (Location location : locationResult.getLocations()) {
                    if (location != null) {
                        handleLocationSuccess(location);
                        // Arrêter les mises à jour après avoir obtenu une localisation
                        fusedLocationClient.removeLocationUpdates(locationCallback);
                        locationHandler.removeCallbacksAndMessages(null);
                        return;
                    }
                }
            }
        };
    }

    private void setupHopitauxList() {
        adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_list_item_1,
                new ArrayList<String>()
        );
        binding.listViewHopitaux.setAdapter(adapter);

        binding.listViewHopitaux.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Hopital hopital = hopitauxListTrie.get(position);
                showHopitalOptions(hopital);
            }
        });
    }

    private void setupSearchFunctionality() {
        binding.btnSearch.setOnClickListener(v -> {
            String query = binding.editTextSearch.getText().toString().trim();
            filterHopitaux(query);
        });

        binding.editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                filterHopitaux(query);
            }
        });
    }

    private void setupLocationFunctionality() {
        binding.btnLocalisation.setOnClickListener(v -> {
            checkGPSAndLocationPermission();
        });

        // Vérifier automatiquement l'état du GPS au démarrage
        checkGPSStatus();
    }

    private void checkGPSStatus() {
        if (locationManager != null) {
            boolean gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
            boolean networkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

            if (!gpsEnabled && !networkEnabled) {
                binding.textLocalisation.setText("📍 GPS désactivé - Cliquez pour activer");
                binding.textLocalisation.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            } else {
                binding.textLocalisation.setText("📍 Cliquez pour activer le tri par distance");
                binding.textLocalisation.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
            }
        }
    }

    private void checkGPSAndLocationPermission() {
        // Vérifier d'abord si le GPS est activé
        if (locationManager != null) {
            boolean gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
            boolean networkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

            if (!gpsEnabled && !networkEnabled) {
                // GPS désactivé, demander à l'utilisateur de l'activer
                showEnableGPSDialog();
                return;
            }
        }

        // GPS activé, vérifier les permissions de localisation
        checkLocationPermission();
    }

    private void showEnableGPSDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());
        builder.setTitle("GPS désactivé")
                .setMessage("Le GPS est nécessaire pour trouver les hôpitaux les plus proches. Voulez-vous l'activer?")
                .setCancelable(false)
                .setPositiveButton("Activer GPS", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        // Ouvrir les paramètres de localisation
                        Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                        startActivityForResult(intent, GPS_REQUEST_CODE);
                    }
                })
                .setNegativeButton("Annuler", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                        Toast.makeText(getContext(), "Tri par distance non disponible", Toast.LENGTH_SHORT).show();
                    }
                });
        androidx.appcompat.app.AlertDialog alert = builder.create();
        alert.show();
    }

    private void checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            // Demander la permission
            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE);
        } else {
            // Permission déjà accordée, récupérer la localisation
            getCurrentLocation();
        }
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        binding.progressBarLocalisation.setVisibility(View.VISIBLE);
        binding.textLocalisation.setText("📍 Recherche de la position en cours...");

        // Essayer d'abord d'obtenir la dernière position connue
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(requireActivity(), new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        if (location != null) {
                            handleLocationSuccess(location);
                        } else {
                            // Si aucune dernière position n'est disponible, demander des mises à jour en temps réel
                            requestFreshLocation();
                        }
                    }
                });
    }

    private void requestFreshLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        binding.textLocalisation.setText("📍 Acquisition du signal GPS...");

        // Créer une demande de localisation précise
        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(10000);
        locationRequest.setFastestInterval(5000);
        locationRequest.setNumUpdates(1); // On veut juste une mise à jour

        // Démarrer les mises à jour de localisation
        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());

        // Timeout après 15 secondes
        locationHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                fusedLocationClient.removeLocationUpdates(locationCallback);
                binding.progressBarLocalisation.setVisibility(View.GONE);
                binding.textLocalisation.setText("📍 Timeout - Réessayez en extérieur");
                binding.textLocalisation.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                Toast.makeText(getContext(),
                        "Impossible d'obtenir la position. Vérifiez que vous êtes en extérieur et que le GPS est activé.",
                        Toast.LENGTH_LONG).show();
            }
        }, LOCATION_TIMEOUT);
    }

    private void handleLocationSuccess(Location location) {
        binding.progressBarLocalisation.setVisibility(View.GONE);
        currentLatitude = location.getLatitude();
        currentLongitude = location.getLongitude();
        locationDisponible = true;

        // Afficher les coordonnées
        String coords = String.format("(%.4f, %.4f)", currentLatitude, currentLongitude);
        binding.textLocalisation.setText("📍 Position trouvée " + coords);
        binding.textLocalisation.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

        // Trier les hôpitaux par distance
        trierHopitauxParDistance();

        Toast.makeText(getContext(), "Localisation trouvée - Tri par distance activé", Toast.LENGTH_SHORT).show();
    }

    private void filterHopitaux(String query) {
        if (query.isEmpty()) {
            trierHopitauxParDistance();
        } else {
            List<Hopital> filteredList = new ArrayList<>();
            String lowerCaseQuery = query.toLowerCase();

            for (Hopital hopital : hopitauxList) {
                if (hopital.getNom().toLowerCase().contains(lowerCaseQuery) ||
                        hopital.getVille().toLowerCase().contains(lowerCaseQuery) ||
                        hopital.getType().toLowerCase().contains(lowerCaseQuery) ||
                        hopital.getAdresse().toLowerCase().contains(lowerCaseQuery)) {
                    filteredList.add(hopital);
                }
            }

            // Trier les résultats filtrés par distance
            if (locationDisponible) {
                Collections.sort(filteredList, new Comparator<Hopital>() {
                    @Override
                    public int compare(Hopital h1, Hopital h2) {
                        double dist1 = calculateDistance(currentLatitude, currentLongitude, h1.getLatitude(), h1.getLongitude());
                        double dist2 = calculateDistance(currentLatitude, currentLongitude, h2.getLatitude(), h2.getLongitude());
                        return Double.compare(dist1, dist2);
                    }
                });
            }

            updateFilteredHopitauxList(filteredList);

            if (filteredList.isEmpty()) {
                Toast.makeText(getContext(), "Aucun hôpital trouvé pour : " + query, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void loadHopitauxFromAPI() {
        binding.progressBar.setVisibility(View.VISIBLE);

        apiService.getHopitaux(new ApiService.HopitauxCallback() {
            @Override
            public void onSuccess(List<Hopital> hopitaux) {
                binding.progressBar.setVisibility(View.GONE);
                hopitauxList.clear();
                hopitauxList.addAll(hopitaux);
                trierHopitauxParDistance();
            }

            @Override
            public void onError(String error) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Chargement des données locales", Toast.LENGTH_SHORT).show();
                loadStaticHopitaux();
            }
        });
    }

    private void loadStaticHopitaux() {
        hopitauxList.clear();
        for (Hopital hopital : hopitauxStatiques) {
            hopitauxList.add(hopital);
        }
        trierHopitauxParDistance();
    }

    private void trierHopitauxParDistance() {
        hopitauxListTrie.clear();
        hopitauxListTrie.addAll(hopitauxList);

        if (locationDisponible) {
            // Trier par distance
            Collections.sort(hopitauxListTrie, new Comparator<Hopital>() {
                @Override
                public int compare(Hopital h1, Hopital h2) {
                    double dist1 = calculateDistance(currentLatitude, currentLongitude, h1.getLatitude(), h1.getLongitude());
                    double dist2 = calculateDistance(currentLatitude, currentLongitude, h2.getLatitude(), h2.getLongitude());
                    return Double.compare(dist1, dist2);
                }
            });
            binding.textLocalisation.setText("📍 Tri par distance activé");
            binding.textLocalisation.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else {
            checkGPSStatus();
        }

        updateHopitauxList();
    }

    private void updateHopitauxList() {
        List<String> hopitauxStrings = new ArrayList<>();
        for (Hopital hopital : hopitauxListTrie) {
            String distance = "";
            if (locationDisponible) {
                double dist = calculateDistance(currentLatitude, currentLongitude, hopital.getLatitude(), hopital.getLongitude());
                distance = String.format(" - %.1f km", dist);
            }

            String indication = locationDisponible ? "📍 " : "";
            hopitauxStrings.add(indication + hopital.getNom() + " - " + hopital.getVille() + distance);
        }

        adapter.clear();
        adapter.addAll(hopitauxStrings);
        adapter.notifyDataSetChanged();

        // Afficher le nombre d'hôpitaux
        binding.textResultsCount.setText(hopitauxListTrie.size() + " hôpitaux" +
                (locationDisponible ? " (triés par distance)" : ""));
    }

    private void updateFilteredHopitauxList(List<Hopital> filteredList) {
        List<String> hopitauxStrings = new ArrayList<>();
        for (Hopital hopital : filteredList) {
            String distance = "";
            if (locationDisponible) {
                double dist = calculateDistance(currentLatitude, currentLongitude, hopital.getLatitude(), hopital.getLongitude());
                distance = String.format(" - %.1f km", dist);
            }

            String indication = locationDisponible ? "📍 " : "";
            hopitauxStrings.add(indication + hopital.getNom() + " - " + hopital.getVille() + distance + "\n" + hopital.getTelephone());
        }

        adapter.clear();
        adapter.addAll(hopitauxStrings);
        adapter.notifyDataSetChanged();

        binding.textResultsCount.setText(filteredList.size() + " résultats" +
                (locationDisponible ? " (triés par distance)" : ""));
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double earthRadius = 6371;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat/2) * Math.sin(dLat/2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon/2) * Math.sin(dLon/2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));

        return earthRadius * c;
    }

    private void showHopitalOptions(Hopital hopital) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());
        builder.setTitle(hopital.getNom());

        String distanceInfo = "";
        if (locationDisponible) {
            double distance = calculateDistance(currentLatitude, currentLongitude, hopital.getLatitude(), hopital.getLongitude());
            distanceInfo = String.format("\n📏 Distance: %.1f km", distance);
        }

        builder.setMessage(hopital.getAdresse() + "\n" + hopital.getTelephone() + distanceInfo);

        builder.setPositiveButton("Appeler", (dialog, which) -> {
            if (checkCallPermission()) {
                callHopital(hopital.getTelephone());
            }
        });

        builder.setNegativeButton("Voir sur map", (dialog, which) -> {
            openMap(hopital);
        });

        builder.setNeutralButton("Itinéraire", (dialog, which) -> {
            openNavigation(hopital);
        });

        builder.show();
    }

    private boolean checkCallPermission() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{Manifest.permission.CALL_PHONE},
                    101);
            return false;
        }
        return true;
    }

    private void callHopital(String telephone) {
        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:" + telephone));

        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.CALL_PHONE)
                == PackageManager.PERMISSION_GRANTED) {
            startActivity(intent);
        }
    }

    private void openMap(Hopital hopital) {
        String uri = "geo:0,0?q=" + Uri.encode(hopital.getNom() + ", " + hopital.getAdresse());
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));

        if (mapIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Toast.makeText(getContext(), "Aucune application de carte installée", Toast.LENGTH_SHORT).show();
        }
    }

    private void openNavigation(Hopital hopital) {
        String uri = "google.navigation:q=" + hopital.getLatitude() + "," + hopital.getLongitude();
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        mapIntent.setPackage("com.google.android.apps.maps");

        if (mapIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            String fallbackUri = "geo:" + hopital.getLatitude() + "," + hopital.getLongitude() + "?q=" +
                    Uri.encode(hopital.getNom());
            Intent fallbackIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUri));
            if (fallbackIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
                startActivity(fallbackIntent);
            } else {
                Toast.makeText(getContext(), "Aucune application de carte installée", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        if (requestCode == LOCATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission accordée, vérifier à nouveau le GPS
                checkGPSAndLocationPermission();
            } else {
                Toast.makeText(getContext(), "Permission de localisation refusée", Toast.LENGTH_SHORT).show();
                binding.textLocalisation.setText("📍 Permission refusée");
                binding.textLocalisation.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GPS_REQUEST_CODE) {
            // L'utilisateur est revenu des paramètres GPS
            checkGPSStatus();

            // Vérifier à nouveau si le GPS est maintenant activé
            if (locationManager != null) {
                boolean gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
                boolean networkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

                if (gpsEnabled || networkEnabled) {
                    // GPS activé, maintenant vérifier les permissions
                    checkLocationPermission();
                } else {
                    Toast.makeText(getContext(), "GPS toujours désactivé", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Vérifier l'état du GPS à chaque retour sur le fragment
        checkGPSStatus();
    }

    @Override
    public void onPause() {
        super.onPause();
        // Nettoyer les ressources de localisation
        if (locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
        locationHandler.removeCallbacksAndMessages(null);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Nettoyer les ressources
        if (locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
        locationHandler.removeCallbacksAndMessages(null);
        binding = null;
    }
}