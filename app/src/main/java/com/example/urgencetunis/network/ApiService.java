package com.example.urgencetunis.network;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.example.urgencetunis.model.*;
import org.json.*;
import java.util.*;

public class ApiService {
    private static final String TAG = "ApiService";
    private static final String BASE_URL = "http://192.168.43.149/urgence_tunisie/api/"; // REMOVED SPACE AND HTTPS
    private Context context;
    private SharedPreferences sharedPreferences;

    // Clés pour SharedPreferences
    private static final String PREF_NAME = "urgence_tunisie_prefs";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_PHONE = "user_phone";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    public ApiService(Context context) {
        this.context = context;
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // ========== INTERFACES DE CALLBACK ==========

    public interface HopitauxCallback {
        void onSuccess(List<Hopital> hopitaux);
        void onError(String error);
    }

    public interface PharmaciesCallback {
        void onSuccess(List<Pharmacie> pharmacies);
        void onError(String error);
    }

    public interface AuthCallback {
        void onSuccess(String message, User user);
        void onError(String error);
    }

    public interface SimpleCallback {
        void onSuccess(String message);
        void onError(String error);
    }

    // ========== MÉTHODES D'AUTHENTIFICATION ==========

    public void loginUser(String email, String password, AuthCallback callback) {
        String url = BASE_URL + "login.php";

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("email", email);
            jsonBody.put("password", password);
        } catch (JSONException e) {
            callback.onError("Erreur de création de la requête");
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, url, jsonBody,
                response -> {
                    try {
                        Log.d(TAG, "Login response: " + response.toString());
                        boolean success = response.getBoolean("success");
                        if (success) {
                            JSONObject userObj = response.getJSONObject("user");

                            // Créer l'objet User
                            User user = new User();
                            user.setId(String.valueOf(userObj.getInt("id")));
                            user.setFullName(userObj.getString("full_name"));
                            user.setEmail(userObj.getString("email"));
                            user.setPhone(userObj.getString("phone"));

                            // Sauvegarder dans SharedPreferences
                            saveUserData(user);

                            String message = response.getString("message");
                            callback.onSuccess(message, user);
                        } else {
                            callback.onError(response.getString("message"));
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Erreur parsing login: " + e.getMessage());
                        callback.onError("Erreur de format des données: " + e.getMessage());
                    }
                },
                error -> {
                    Log.e(TAG, "Erreur réseau login: " + error.toString());
                    if (error.networkResponse != null) {
                        callback.onError("Erreur serveur: " + error.networkResponse.statusCode);
                    } else {
                        callback.onError("Erreur de connexion au serveur");
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        ApiClient.getInstance(context).addToRequestQueue(request);
    }

    public void registerUser(String fullName, String email, String phone, String password, AuthCallback callback) {
        String url = BASE_URL + "register.php";

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("full_name", fullName);
            jsonBody.put("email", email);
            jsonBody.put("phone", phone);
            jsonBody.put("password", password);
        } catch (JSONException e) {
            callback.onError("Erreur de création de la requête");
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, url, jsonBody,
                response -> {
                    try {
                        Log.d(TAG, "Register response: " + response.toString());
                        boolean success = response.getBoolean("success");
                        if (success) {
                            JSONObject userObj = response.getJSONObject("user");

                            User user = new User();
                            user.setId(String.valueOf(userObj.getInt("id")));
                            user.setFullName(userObj.getString("full_name"));
                            user.setEmail(userObj.getString("email"));
                            user.setPhone(userObj.getString("phone"));

                            saveUserData(user);

                            String message = response.getString("message");
                            callback.onSuccess(message, user);
                        } else {
                            callback.onError(response.getString("message"));
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Erreur parsing register: " + e.getMessage());
                        callback.onError("Erreur de format des données: " + e.getMessage());
                    }
                },
                error -> {
                    Log.e(TAG, "Erreur réseau register: " + error.toString());
                    if (error.networkResponse != null) {
                        callback.onError("Erreur serveur: " + error.networkResponse.statusCode);
                    } else {
                        callback.onError("Erreur de connexion au serveur");
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        ApiClient.getInstance(context).addToRequestQueue(request);
    }

    public void logoutUser(SimpleCallback callback) {
        // Effacer les données locales
        clearUserData();
        callback.onSuccess("Déconnexion réussie");
    }

    // ========== MÉTHODES POUR LES DONNÉES ==========

    public void getHopitaux(HopitauxCallback callback) {
        String url = BASE_URL + "hopitaux.php";

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        Log.d(TAG, "Hôpitaux response: " + response.toString());
                        List<Hopital> hopitaux = new ArrayList<>();
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            Hopital hopital = new Hopital();
                            hopital.setId(String.valueOf(obj.getInt("id")));
                            hopital.setNom(obj.getString("nom"));
                            hopital.setAdresse(obj.getString("adresse"));
                            hopital.setTelephone(obj.getString("telephone"));
                            hopital.setLatitude(obj.getDouble("latitude"));
                            hopital.setLongitude(obj.getDouble("longitude"));
                            hopital.setVille(obj.getString("ville"));
                            hopital.setType(obj.getString("type"));
                            hopitaux.add(hopital);
                        }
                        callback.onSuccess(hopitaux);
                    } catch (JSONException e) {
                        Log.e(TAG, "Erreur parsing hôpitaux: " + e.getMessage());
                        callback.onError("Erreur de format des données: " + e.getMessage());
                    }
                },
                error -> {
                    Log.e(TAG, "Erreur réseau hôpitaux: " + error.toString());
                    callback.onError("Erreur de connexion: " + error.getMessage());
                }
        );

        ApiClient.getInstance(context).addToRequestQueue(request);
    }

    public void getPharmaciesDeGarde(PharmaciesCallback callback) {
        String url = BASE_URL + "pharmacies_de_garde.php";

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        Log.d(TAG, "Pharmacies response: " + response.toString());
                        List<Pharmacie> pharmacies = new ArrayList<>();
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            Pharmacie pharmacie = new Pharmacie();
                            pharmacie.setId(String.valueOf(obj.getInt("id")));
                            pharmacie.setNom(obj.getString("nom"));
                            pharmacie.setAdresse(obj.getString("adresse"));
                            pharmacie.setTelephone(obj.getString("telephone"));
                            pharmacie.setLatitude(obj.getDouble("latitude"));
                            pharmacie.setLongitude(obj.getDouble("longitude"));
                            pharmacie.setVille(obj.getString("ville"));
                            pharmacie.setDeGarde(obj.getBoolean("de_garde"));
                            pharmacie.setHoraires(obj.getString("horaires"));
                            pharmacies.add(pharmacie);
                        }
                        callback.onSuccess(pharmacies);
                    } catch (JSONException e) {
                        Log.e(TAG, "Erreur parsing pharmacies: " + e.getMessage());
                        callback.onError("Erreur de format des données: " + e.getMessage());
                    }
                },
                error -> {
                    Log.e(TAG, "Erreur réseau pharmacies: " + error.toString());
                    callback.onError("Erreur de connexion: " + error.getMessage());
                }
        );

        ApiClient.getInstance(context).addToRequestQueue(request);
    }

    // ========== GESTION DES DONNÉES LOCALES ==========

    private void saveUserData(User user) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("user_id", user.getId());
        editor.putString("user_name", user.getFullName());
        editor.putString("user_email", user.getEmail());
        editor.putString("user_phone", user.getPhone());
        editor.putBoolean("is_logged_in", true);
        editor.apply();
        Log.d(TAG, "Utilisateur sauvegardé: " + user.getEmail());
    }

    private void clearUserData() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove("user_id");
        editor.remove("user_name");
        editor.remove("user_email");
        editor.remove("user_phone");
        editor.putBoolean("is_logged_in", false);
        editor.apply();
        Log.d(TAG, "Données utilisateur effacées");
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean("is_logged_in", false);
    }

    public User getCurrentUser() {
        if (!isLoggedIn()) return null;

        User user = new User();
        user.setId(sharedPreferences.getString("user_id", ""));
        user.setFullName(sharedPreferences.getString("user_name", ""));
        user.setEmail(sharedPreferences.getString("user_email", ""));
        user.setPhone(sharedPreferences.getString("user_phone", ""));
        return user;
    }
}