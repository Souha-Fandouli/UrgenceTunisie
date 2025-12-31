package com.example.urgencetunis.ui;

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
import com.example.urgencetunis.databinding.FragmentPharmaciesBinding;
import com.example.urgencetunis.model.Pharmacie;
import com.example.urgencetunis.network.ApiService;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;


public class PharmaciesFragment extends Fragment {

    private FragmentPharmaciesBinding binding;
    private static final int LOCATION_PERMISSION_CODE = 103;
    private static final int GPS_REQUEST_CODE = 202;
    private List<Pharmacie> pharmaciesList = new ArrayList<>();
    private List<Pharmacie> pharmaciesListTrie = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private FusedLocationProviderClient fusedLocationClient;
    private double currentLatitude = 0;
    private double currentLongitude = 0;
    private ApiService apiService;
    private boolean locationDisponible = false;
    private LocationManager locationManager;
    private LocationCallback locationCallback;
    private Handler locationHandler = new Handler();
    private static final long LOCATION_TIMEOUT = 15000;

    // Données statiques
    private final Pharmacie[] pharmaciesStatiques = {
            new Pharmacie(1, "Pharmacie de Garde Centre Ville", "Avenue Habib Bourguiba, Tunis", "71256900", 36.7989, 10.1765, "Tunis", true, "24h/24"),
            new Pharmacie(2, "Pharmacie de Garde Ariana", "Avenue de la République, Ariana", "71706500", 36.8625, 10.1956, "Ariana", true, "24h/24"),
            new Pharmacie(3, "Pharmacie de Garde Sousse", "Avenue Taïeb Mhiri, Sousse", "73225000", 35.8288, 10.6405, "Sousse", true, "24h/24"),
            new Pharmacie(4, "Pharmacie de Garde Sfax", "Route de Tunis, Sfax", "74220500", 34.7406, 10.7603, "Sfax", true, "24h/24"),
            new Pharmacie(5, "Pharmacie de Garde Nabeul", "Avenue Habib Thameur, Nabeul", "72286000", 36.4561, 10.7376, "Nabeul", true, "24h/24"),
            new Pharmacie(6, "Pharmacie de Garde Bizerte", "Rue de Marseille, Bizerte", "72432100", 37.2747, 9.8739, "Bizerte", true, "24h/24"),
            new Pharmacie(7, "Pharmacie de Garde Monastir", "Avenue de l'Indépendance, Monastir", "73521000", 35.7770, 10.8261, "Monastir", true, "24h/24"),
            new Pharmacie(8, "Pharmacie de Garde Kairouan", "Rue Ali Belhouane, Kairouan", "77231500", 35.6781, 10.0964, "Kairouan", true, "24h/24"),
            new Pharmacie(9, "Pharmacie de Garde Gabès", "Avenue Farhat Hached, Gabès", "75270800", 33.8815, 10.0982, "Gabès", true, "24h/24"),
            new Pharmacie(10, "Pharmacie de Garde Médenine", "Rue de la République, Médenine", "75640800", 33.3549, 10.5055, "Médenine", true, "24h/24")
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPharmaciesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext());
        apiService = new ApiService(requireContext());
        locationManager = (LocationManager) requireContext().getSystemService(android.content.Context.LOCATION_SERVICE);

        setupLocationCallback();
        setupPharmaciesList();
        setupSearchFunctionality();
        setupLocationFunctionality();
        loadPharmaciesFromAPI();
    }

    private void setupLocationCallback() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null) return;
                for (Location location : locationResult.getLocations()) {
                    if (location != null) {
                        handleLocationSuccess(location);
                        fusedLocationClient.removeLocationUpdates(locationCallback);
                        locationHandler.removeCallbacksAndMessages(null);
                        return;
                    }
                }
            }
        };
    }

    private void setupPharmaciesList() {
        adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_list_item_1,
                new ArrayList<String>()
        );
        binding.listViewPharmacies.setAdapter(adapter);

        binding.listViewPharmacies.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Pharmacie pharmacie = pharmaciesListTrie.get(position);
                showPharmacieOptions(pharmacie);
            }
        });
    }

    private void setupSearchFunctionality() {
        binding.btnSearch.setOnClickListener(v -> {
            String query = binding.editTextSearch.getText().toString().trim();
            filterPharmacies(query);
        });

        binding.editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                filterPharmacies(query);
            }
        });
    }

    private void setupLocationFunctionality() {
        binding.btnLocalisation.setOnClickListener(v -> {
            checkGPSAndLocationPermission();
        });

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
        if (locationManager != null) {
            boolean gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
            boolean networkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

            if (!gpsEnabled && !networkEnabled) {
                showEnableGPSDialog();
                return;
            }
        }
        checkLocationPermission();
    }

    private void showEnableGPSDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());
        builder.setTitle("GPS désactivé")
                .setMessage("Le GPS est nécessaire pour trouver les pharmacies les plus proches. Voulez-vous l'activer?")
                .setCancelable(false)
                .setPositiveButton("Activer GPS", (dialog, id) -> {
                    Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                    startActivityForResult(intent, GPS_REQUEST_CODE);
                })
                .setNegativeButton("Annuler", (dialog, id) -> {
                    dialog.cancel();
                    Toast.makeText(getContext(), "Tri par distance non disponible", Toast.LENGTH_SHORT).show();
                });
        builder.create().show();
    }

    private void checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE);
        } else {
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

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(requireActivity(), location -> {
                    if (location != null) {
                        handleLocationSuccess(location);
                    } else {
                        requestFreshLocation();
                    }
                });
    }

    private void requestFreshLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        binding.textLocalisation.setText("📍 Acquisition du signal GPS...");

        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(10000);
        locationRequest.setFastestInterval(5000);
        locationRequest.setNumUpdates(1);

        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());

        locationHandler.postDelayed(() -> {
            fusedLocationClient.removeLocationUpdates(locationCallback);
            binding.progressBarLocalisation.setVisibility(View.GONE);
            binding.textLocalisation.setText("📍 Timeout - Réessayez en extérieur");
            binding.textLocalisation.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            Toast.makeText(getContext(),
                    "Impossible d'obtenir la position. Vérifiez que vous êtes en extérieur.",
                    Toast.LENGTH_LONG).show();
        }, LOCATION_TIMEOUT);
    }

    private void handleLocationSuccess(Location location) {
        binding.progressBarLocalisation.setVisibility(View.GONE);
        currentLatitude = location.getLatitude();
        currentLongitude = location.getLongitude();
        locationDisponible = true;

        String coords = String.format("(%.4f, %.4f)", currentLatitude, currentLongitude);
        binding.textLocalisation.setText("📍 Position trouvée " + coords);
        binding.textLocalisation.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

        trierPharmaciesParDistance();
        Toast.makeText(getContext(), "Localisation trouvée - Tri par distance activé", Toast.LENGTH_SHORT).show();
    }

    private void filterPharmacies(String query) {
        if (query.isEmpty()) {
            trierPharmaciesParDistance();
        } else {
            List<Pharmacie> filteredList = new ArrayList<>();
            String lowerCaseQuery = query.toLowerCase();

            for (Pharmacie pharmacie : pharmaciesList) {
                if (pharmacie.getNom().toLowerCase().contains(lowerCaseQuery) ||
                        pharmacie.getVille().toLowerCase().contains(lowerCaseQuery) ||
                        pharmacie.getAdresse().toLowerCase().contains(lowerCaseQuery)) {
                    filteredList.add(pharmacie);
                }
            }

            if (locationDisponible) {
                Collections.sort(filteredList, (p1, p2) -> {
                    double dist1 = calculateDistance(currentLatitude, currentLongitude, p1.getLatitude(), p1.getLongitude());
                    double dist2 = calculateDistance(currentLatitude, currentLongitude, p2.getLatitude(), p2.getLongitude());
                    return Double.compare(dist1, dist2);
                });
            }

            updateFilteredPharmaciesList(filteredList);

            if (filteredList.isEmpty()) {
                Toast.makeText(getContext(), "Aucune pharmacie trouvée pour : " + query, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void loadPharmaciesFromAPI() {
        binding.progressBar.setVisibility(View.VISIBLE);

        apiService.getPharmaciesDeGarde(new ApiService.PharmaciesCallback() {
            @Override
            public void onSuccess(List<Pharmacie> pharmacies) {
                binding.progressBar.setVisibility(View.GONE);
                pharmaciesList.clear();
                pharmaciesList.addAll(pharmacies);
                trierPharmaciesParDistance();
            }

            @Override
            public void onError(String error) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Chargement des données locales", Toast.LENGTH_SHORT).show();
                loadStaticPharmacies();
            }
        });
    }

    private void loadStaticPharmacies() {
        pharmaciesList.clear();
        for (Pharmacie pharmacie : pharmaciesStatiques) {
            pharmaciesList.add(pharmacie);
        }
        trierPharmaciesParDistance();
    }

    private void trierPharmaciesParDistance() {
        pharmaciesListTrie.clear();
        pharmaciesListTrie.addAll(pharmaciesList);

        if (locationDisponible) {
            Collections.sort(pharmaciesListTrie, (p1, p2) -> {
                double dist1 = calculateDistance(currentLatitude, currentLongitude, p1.getLatitude(), p1.getLongitude());
                double dist2 = calculateDistance(currentLatitude, currentLongitude, p2.getLatitude(), p2.getLongitude());
                return Double.compare(dist1, dist2);
            });
            binding.textLocalisation.setText("📍 Tri par distance activé");
            binding.textLocalisation.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else {
            checkGPSStatus();
        }

        updatePharmaciesList();
    }

    private void updatePharmaciesList() {
        List<String> pharmaciesStrings = new ArrayList<>();
        for (Pharmacie pharmacie : pharmaciesListTrie) {
            String distance = "";
            if (locationDisponible) {
                double dist = calculateDistance(currentLatitude, currentLongitude, pharmacie.getLatitude(), pharmacie.getLongitude());
                distance = String.format(" - %.1f km", dist);
            }

            String status = pharmacie.isDeGarde() ? "🟢 DE GARDE" : "🔴 Fermée";
            String indication = locationDisponible ? "📍 " : "";
            pharmaciesStrings.add(indication + pharmacie.getNom() + " - " + pharmacie.getVille() + distance + "\n" + status + " - " + pharmacie.getHoraires());
        }

        adapter.clear();
        adapter.addAll(pharmaciesStrings);
        adapter.notifyDataSetChanged();

        binding.textResultsCount.setText(pharmaciesListTrie.size() + " pharmacies" +
                (locationDisponible ? " (triées par distance)" : ""));
    }

    private void updateFilteredPharmaciesList(List<Pharmacie> filteredList) {
        List<String> pharmaciesStrings = new ArrayList<>();
        for (Pharmacie pharmacie : filteredList) {
            String distance = "";
            if (locationDisponible) {
                double dist = calculateDistance(currentLatitude, currentLongitude, pharmacie.getLatitude(), pharmacie.getLongitude());
                distance = String.format(" - %.1f km", dist);
            }

            String status = pharmacie.isDeGarde() ? "🟢 DE GARDE" : "🔴 Fermée";
            String indication = locationDisponible ? "📍 " : "";
            pharmaciesStrings.add(indication + pharmacie.getNom() + " - " + pharmacie.getVille() + distance + "\n" + status + " - " + pharmacie.getHoraires());
        }

        adapter.clear();
        adapter.addAll(pharmaciesStrings);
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

    private void showPharmacieOptions(Pharmacie pharmacie) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());
        builder.setTitle(pharmacie.getNom());

        String distanceInfo = "";
        if (locationDisponible) {
            double distance = calculateDistance(currentLatitude, currentLongitude, pharmacie.getLatitude(), pharmacie.getLongitude());
            distanceInfo = String.format("\n📏 Distance: %.1f km", distance);
        }

        String status = pharmacie.isDeGarde() ? "🟢 DE GARDE" : "🔴 Fermée";
        builder.setMessage(pharmacie.getAdresse() + "\n" + pharmacie.getTelephone() +
                "\n\n" + status + " - " + pharmacie.getHoraires() + distanceInfo);

        builder.setPositiveButton("Appeler", (dialog, which) -> {
            if (checkCallPermission()) {
                callPharmacie(pharmacie.getTelephone());
            }
        });

        builder.setNegativeButton("Voir sur map", (dialog, which) -> {
            openMap(pharmacie);
        });

        builder.setNeutralButton("Itinéraire", (dialog, which) -> {
            openNavigation(pharmacie);
        });

        builder.show();
    }

    private boolean checkCallPermission() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{Manifest.permission.CALL_PHONE},
                    104);
            return false;
        }
        return true;
    }

    private void callPharmacie(String telephone) {
        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:" + telephone));

        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.CALL_PHONE)
                == PackageManager.PERMISSION_GRANTED) {
            startActivity(intent);
        }
    }

    private void openMap(Pharmacie pharmacie) {
        String uri = "geo:0,0?q=" + Uri.encode(pharmacie.getNom() + ", " + pharmacie.getAdresse());
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));

        if (mapIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Toast.makeText(getContext(), "Aucune application de carte installée", Toast.LENGTH_SHORT).show();
        }
    }

    private void openNavigation(Pharmacie pharmacie) {
        String uri = "google.navigation:q=" + pharmacie.getLatitude() + "," + pharmacie.getLongitude();
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        mapIntent.setPackage("com.google.android.apps.maps");

        if (mapIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            String fallbackUri = "geo:" + pharmacie.getLatitude() + "," + pharmacie.getLongitude() + "?q=" +
                    Uri.encode(pharmacie.getNom());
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
            checkGPSStatus();

            if (locationManager != null) {
                boolean gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
                boolean networkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

                if (gpsEnabled || networkEnabled) {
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
        checkGPSStatus();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
        locationHandler.removeCallbacksAndMessages(null);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
        locationHandler.removeCallbacksAndMessages(null);
        binding = null;
    }
}