package com.hotel.entity;

/**
 * Entité représentant un client
 * (Annotations JPA supprimées - utilisation de JDBC)
 */
public class Client {
    
    private Long id;
    private String nom;
    private String telephone;
    
    // Constructeurs
    public Client() {
    }
    
    public Client(String nom, String telephone) {
        this.nom = nom;
        this.telephone = telephone;
    }
    
    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNom() {
        return nom;
    }
    
    public void setNom(String nom) {
        this.nom = nom;
    }
    
    public String getTelephone() {
        return telephone;
    }
    
    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }
    
    @Override
    public String toString() {
        if (telephone != null && !telephone.isEmpty()) {
            return nom + " (Tel: " + telephone + ")";
        }
        return nom;
    }
}

