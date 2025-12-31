package com.example.urgencetunis.model;

public class Hopital {
    private String id;
    private String nom;
    private String adresse;
    private String telephone;
    private double latitude;
    private double longitude;
    private String ville;
    private String type;

    public Hopital() {}

    // Constructeur optionnel avec paramètres
    public Hopital(String id, String nom, String adresse, String telephone,
                   double latitude, double longitude, String ville, String type) {
        this.id = id;
        this.nom = nom;
        this.adresse = adresse;
        this.telephone = telephone;
        this.latitude = latitude;
        this.longitude = longitude;
        this.ville = ville;
        this.type = type;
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

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}