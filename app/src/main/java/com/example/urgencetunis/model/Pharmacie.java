package com.example.urgencetunis.model;

public class Pharmacie {
    private String id;
    private String nom;
    private String adresse;
    private String telephone;
    private double latitude;
    private double longitude;
    private String ville;
    private boolean deGarde;
    private String horaires;

    public Pharmacie() {}

    // Constructeur optionnel
    public Pharmacie(String id, String nom, String adresse, String telephone,
                     double latitude, double longitude, String ville,
                     boolean deGarde, String horaires) {
        this.id = id;
        this.nom = nom;
        this.adresse = adresse;
        this.telephone = telephone;
        this.latitude = latitude;
        this.longitude = longitude;
        this.ville = ville;
        this.deGarde = deGarde;
        this.horaires = horaires;
    }

    // Getters et setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    public boolean isDeGarde() { return deGarde; }
    public void setDeGarde(boolean deGarde) { this.deGarde = deGarde; }

    public String getHoraires() { return horaires; }
    public void setHoraires(String horaires) { this.horaires = horaires; }
}