package com.hotel.entity;

import java.util.List;

/**
 * Entité représentant une chambre d'hôtel
 * (Annotations JPA supprimées - utilisation de JDBC)
 */
public class Chambre {
    
    private Long id;
    private String numero;
    private String type; // Simple, Double, Suite, etc.
    private Double prix;
    private Boolean disponible = true;
    private List<Reservation> reservations;
    
    // Constructeurs
    public Chambre() {
    }
    
    public Chambre(String numero, String type, Double prix) {
        this.numero = numero;
        this.type = type;
        this.prix = prix;
        this.disponible = true;
    }
    
    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNumero() {
        return numero;
    }
    
    public void setNumero(String numero) {
        this.numero = numero;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public Double getPrix() {
        return prix;
    }
    
    public void setPrix(Double prix) {
        this.prix = prix;
    }
    
    public Boolean getDisponible() {
        return disponible;
    }
    
    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
    }
    
    public List<Reservation> getReservations() {
        return reservations;
    }
    
    public void setReservations(List<Reservation> reservations) {
        this.reservations = reservations;
    }
    
    @Override
    public String toString() {
        if (prix != null) {
            return "Chambre " + numero + " - " + type + " (" + String.format("%.2f", prix) + " €/nuit)";
        }
        return "Chambre " + numero + " - " + type;
    }
}

