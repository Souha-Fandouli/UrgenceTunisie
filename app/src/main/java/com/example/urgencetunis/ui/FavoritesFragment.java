package com.example.urgencetunis.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.example.urgencetunis.databinding.FragmentFavoritesBinding;
import com.example.urgencetunis.model.Hopital;
import com.example.urgencetunis.model.Pharmacie;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class FavoritesFragment extends Fragment {

    private FragmentFavoritesBinding binding;
    private SharedPreferences sharedPreferences;
    private Gson gson;
    private List<Object> favoritesList;
    private ArrayAdapter<String> adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentFavoritesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sharedPreferences = requireContext().getSharedPreferences("app_prefs", requireContext().MODE_PRIVATE);
        gson = new Gson();
        favoritesList = new ArrayList<>();

        setupFavoritesList();
        loadFavorites();
    }

    private void setupFavoritesList() {
        adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_list_item_1,
                new ArrayList<String>()
        );
        binding.listViewFavorites.setAdapter(adapter);

        binding.listViewFavorites.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Object item = favoritesList.get(position);
                if (item instanceof Hopital) {
                    showHopitalOptions((Hopital) item);
                } else if (item instanceof Pharmacie) {
                    showPharmacieOptions((Pharmacie) item);
                }
            }
        });

        binding.listViewFavorites.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                showRemoveFavoriteDialog(position);
                return true;
            }
        });
    }

    private void loadFavorites() {
        // Charger les hôpitaux favoris
        String hopitauxJson = sharedPreferences.getString("favorites_hopitaux", "[]");
        Type hopitalListType = new TypeToken<List<Hopital>>(){}.getType();
        List<Hopital> hopitauxFavorites = gson.fromJson(hopitauxJson, hopitalListType);

        // Charger les pharmacies favorites
        String pharmaciesJson = sharedPreferences.getString("favorites_pharmacies", "[]");
        Type pharmacieListType = new TypeToken<List<Pharmacie>>(){}.getType();
        List<Pharmacie> pharmaciesFavorites = gson.fromJson(pharmaciesJson, pharmacieListType);

        favoritesList.clear();
        favoritesList.addAll(hopitauxFavorites);
        favoritesList.addAll(pharmaciesFavorites);

        updateFavoritesList();

        if (favoritesList.isEmpty()) {
            binding.textEmpty.setVisibility(View.VISIBLE);
            binding.listViewFavorites.setVisibility(View.GONE);
        } else {
            binding.textEmpty.setVisibility(View.GONE);
            binding.listViewFavorites.setVisibility(View.VISIBLE);
        }
    }

    private void updateFavoritesList() {
        List<String> favoriteStrings = new ArrayList<>();
        for (Object item : favoritesList) {
            if (item instanceof Hopital) {
                Hopital hopital = (Hopital) item;
                favoriteStrings.add("🏥 " + hopital.getNom() + " - " + hopital.getVille());
            } else if (item instanceof Pharmacie) {
                Pharmacie pharmacie = (Pharmacie) item;
                favoriteStrings.add("💊 " + pharmacie.getNom() + " - " + pharmacie.getVille());
            }
        }

        adapter.clear();
        adapter.addAll(favoriteStrings);
        adapter.notifyDataSetChanged();
    }

    private void showRemoveFavoriteDialog(int position) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());
        builder.setTitle("Retirer des favoris")
                .setMessage("Voulez-vous retirer cet élément de vos favoris ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    removeFavorite(position);
                })
                .setNegativeButton("Non", null)
                .show();
    }

    private void removeFavorite(int position) {
        Object item = favoritesList.get(position);
        favoritesList.remove(position);

        if (item instanceof Hopital) {
            saveHopitauxFavorites();
        } else if (item instanceof Pharmacie) {
            savePharmaciesFavorites();
        }

        updateFavoritesList();
        loadFavorites(); // Recharger pour mettre à jour l'affichage vide
        Toast.makeText(getContext(), "Retiré des favoris", Toast.LENGTH_SHORT).show();
    }

    private void saveHopitauxFavorites() {
        List<Hopital> hopitaux = new ArrayList<>();
        for (Object item : favoritesList) {
            if (item instanceof Hopital) {
                hopitaux.add((Hopital) item);
            }
        }
        String json = gson.toJson(hopitaux);
        sharedPreferences.edit().putString("favorites_hopitaux", json).apply();
    }

    private void savePharmaciesFavorites() {
        List<Pharmacie> pharmacies = new ArrayList<>();
        for (Object item : favoritesList) {
            if (item instanceof Pharmacie) {
                pharmacies.add((Pharmacie) item);
            }
        }
        String json = gson.toJson(pharmacies);
        sharedPreferences.edit().putString("favorites_pharmacies", json).apply();
    }

    private void showHopitalOptions(Hopital hopital) {
        // Similaire à la méthode dans HopitauxFragment
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());
        builder.setTitle(hopital.getNom())
                .setMessage(hopital.getAdresse() + "\n" + hopital.getTelephone())
                .setPositiveButton("Appeler", (dialog, which) -> {
                    // Implémenter l'appel
                })
                .setNegativeButton("Voir sur map", (dialog, which) -> {
                    // Implémenter l'ouverture de la carte
                })
                .setNeutralButton("Retirer des favoris", (dialog, which) -> {
                    removeFavorite(favoritesList.indexOf(hopital));
                })
                .show();
    }

    private void showPharmacieOptions(Pharmacie pharmacie) {
        // Similaire à la méthode dans PharmaciesFragment
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());
        builder.setTitle(pharmacie.getNom())
                .setMessage(pharmacie.getAdresse() + "\n" + pharmacie.getTelephone() + "\n\nHoraires: " + pharmacie.getHoraires())
                .setPositiveButton("Appeler", (dialog, which) -> {
                    // Implémenter l'appel
                })
                .setNegativeButton("Voir sur map", (dialog, which) -> {
                    // Implémenter l'ouverture de la carte
                })
                .setNeutralButton("Retirer des favoris", (dialog, which) -> {
                    removeFavorite(favoritesList.indexOf(pharmacie));
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}