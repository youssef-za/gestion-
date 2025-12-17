package com.hotel.dao;

import com.hotel.entity.Reservation;
import com.hotel.entity.Client;
import com.hotel.entity.Chambre;
import com.hotel.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour gérer les opérations CRUD sur les réservations avec JDBC
 */
public class ReservationDAO {
    
    /**
     * Sauvegarde une réservation dans la base de données
     * @param reservation La réservation à sauvegarder
     * @return L'ID de la réservation sauvegardée
     */
    public Long save(Reservation reservation) {
        // Validation des données
        if (reservation == null) {
            throw new IllegalArgumentException("La réservation ne peut pas être null");
        }
        if (reservation.getClient() == null || reservation.getClient().getId() == null) {
            throw new IllegalArgumentException("Le client est obligatoire");
        }
        if (reservation.getChambre() == null || reservation.getChambre().getId() == null) {
            throw new IllegalArgumentException("La chambre est obligatoire");
        }
        if (reservation.getDateDebut() == null) {
            throw new IllegalArgumentException("La date de début est obligatoire");
        }
        if (reservation.getDateFin() == null) {
            throw new IllegalArgumentException("La date de fin est obligatoire");
        }
        if (reservation.getDateFin().isBefore(reservation.getDateDebut()) || 
            reservation.getDateFin().isEqual(reservation.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début");
        }
        if (reservation.getMontantTotal() == null || reservation.getMontantTotal() < 0) {
            throw new IllegalArgumentException("Le montant total doit être positif");
        }
        
        String sql = "INSERT INTO reservations (client_id, chambre_id, date_debut, date_fin, montant_total, statut) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setLong(1, reservation.getClient().getId());
            pstmt.setLong(2, reservation.getChambre().getId());
            pstmt.setDate(3, java.sql.Date.valueOf(reservation.getDateDebut()));
            pstmt.setDate(4, java.sql.Date.valueOf(reservation.getDateFin()));
            pstmt.setDouble(5, reservation.getMontantTotal());
            pstmt.setString(6, reservation.getStatut() != null ? reservation.getStatut() : "En attente");
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("La création de la réservation a échoué, aucune ligne affectée.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long id = generatedKeys.getLong(1);
                    reservation.setId(id);
                    return id;
                } else {
                    throw new SQLException("La création de la réservation a échoué, aucun ID généré.");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la sauvegarde de la réservation : " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de la sauvegarde de la réservation : " + e.getMessage(), e);
        }
    }
    
    /**
     * Récupère toutes les réservations de la base de données
     * @return Liste de toutes les réservations
     */
    public List<Reservation> findAll() {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT r.*, c.nom as client_nom, c.telephone as client_telephone, " +
                     "ch.numero as chambre_numero, ch.type as chambre_type, ch.prix as chambre_prix, ch.disponible as chambre_disponible " +
                     "FROM reservations r " +
                     "INNER JOIN clients c ON r.client_id = c.id " +
                     "INNER JOIN chambres ch ON r.chambre_id = ch.id " +
                     "ORDER BY r.id";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                // Créer le client
                Client client = new Client();
                client.setId(rs.getLong("client_id"));
                client.setNom(rs.getString("client_nom"));
                client.setTelephone(rs.getString("client_telephone"));
                
                // Créer la chambre
                Chambre chambre = new Chambre();
                chambre.setId(rs.getLong("chambre_id"));
                chambre.setNumero(rs.getString("chambre_numero"));
                chambre.setType(rs.getString("chambre_type"));
                chambre.setPrix(rs.getDouble("chambre_prix"));
                chambre.setDisponible(rs.getBoolean("chambre_disponible"));
                
                // Créer la réservation
                Reservation reservation = new Reservation();
                reservation.setId(rs.getLong("id"));
                reservation.setClient(client);
                reservation.setChambre(chambre);
                reservation.setDateDebut(rs.getDate("date_debut").toLocalDate());
                reservation.setDateFin(rs.getDate("date_fin").toLocalDate());
                reservation.setMontantTotal(rs.getDouble("montant_total"));
                reservation.setStatut(rs.getString("statut"));
                
                reservations.add(reservation);
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des réservations : " + e.getMessage());
            e.printStackTrace();
        }
        
        return reservations;
    }
    
    /**
     * Récupère une réservation par son ID
     * @param id L'ID de la réservation
     * @return La réservation trouvée ou null
     */
    public Reservation findById(Long id) {
        String sql = "SELECT r.*, c.nom as client_nom, c.telephone as client_telephone, " +
                     "ch.numero as chambre_numero, ch.type as chambre_type, ch.prix as chambre_prix, ch.disponible as chambre_disponible " +
                     "FROM reservations r " +
                     "INNER JOIN clients c ON r.client_id = c.id " +
                     "INNER JOIN chambres ch ON r.chambre_id = ch.id " +
                     "WHERE r.id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Client client = new Client();
                client.setId(rs.getLong("client_id"));
                client.setNom(rs.getString("client_nom"));
                client.setTelephone(rs.getString("client_telephone"));
                
                Chambre chambre = new Chambre();
                chambre.setId(rs.getLong("chambre_id"));
                chambre.setNumero(rs.getString("chambre_numero"));
                chambre.setType(rs.getString("chambre_type"));
                chambre.setPrix(rs.getDouble("chambre_prix"));
                chambre.setDisponible(rs.getBoolean("chambre_disponible"));
                
                Reservation reservation = new Reservation();
                reservation.setId(rs.getLong("id"));
                reservation.setClient(client);
                reservation.setChambre(chambre);
                reservation.setDateDebut(rs.getDate("date_debut").toLocalDate());
                reservation.setDateFin(rs.getDate("date_fin").toLocalDate());
                reservation.setMontantTotal(rs.getDouble("montant_total"));
                reservation.setStatut(rs.getString("statut"));
                
                return reservation;
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération de la réservation : " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Met à jour une réservation dans la base de données
     * @param reservation La réservation à mettre à jour
     * @return true si la mise à jour a réussi, false sinon
     */
    public boolean update(Reservation reservation) {
        // Validation
        if (reservation == null || reservation.getId() == null || reservation.getId() <= 0) {
            throw new IllegalArgumentException("Réservation invalide pour la mise à jour");
        }
        if (reservation.getClient() == null || reservation.getClient().getId() == null) {
            throw new IllegalArgumentException("Le client est obligatoire");
        }
        if (reservation.getChambre() == null || reservation.getChambre().getId() == null) {
            throw new IllegalArgumentException("La chambre est obligatoire");
        }
        if (reservation.getDateDebut() == null || reservation.getDateFin() == null) {
            throw new IllegalArgumentException("Les dates sont obligatoires");
        }
        if (reservation.getDateFin().isBefore(reservation.getDateDebut()) || 
            reservation.getDateFin().isEqual(reservation.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début");
        }
        
        String sql = "UPDATE reservations SET client_id = ?, chambre_id = ?, date_debut = ?, date_fin = ?, montant_total = ?, statut = ? WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, reservation.getClient().getId());
            pstmt.setLong(2, reservation.getChambre().getId());
            pstmt.setDate(3, java.sql.Date.valueOf(reservation.getDateDebut()));
            pstmt.setDate(4, java.sql.Date.valueOf(reservation.getDateFin()));
            pstmt.setDouble(5, reservation.getMontantTotal() != null ? reservation.getMontantTotal() : 0.0);
            pstmt.setString(6, reservation.getStatut() != null ? reservation.getStatut() : "En attente");
            pstmt.setLong(7, reservation.getId());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 1) {
                System.err.println("ATTENTION : Plus d'une ligne mise à jour ! (ID: " + reservation.getId() + ")");
            }
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour de la réservation : " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de la mise à jour : " + e.getMessage(), e);
        }
    }
    
    /**
     * Supprime une réservation de la base de données
     * @param id L'ID de la réservation à supprimer
     * @return true si la suppression a réussi, false sinon
     */
    public boolean delete(Long id) {
        // Vérification de sécurité : l'ID doit être valide
        if (id == null || id <= 0) {
            System.err.println("Erreur : ID invalide pour la suppression (ID: " + id + ")");
            return false;
        }
        
        String sql = "DELETE FROM reservations WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            int affectedRows = pstmt.executeUpdate();
            
            // Vérification : on doit avoir supprimé exactement 1 ligne
            if (affectedRows > 1) {
                System.err.println("ATTENTION : Plus d'une ligne supprimée ! (ID: " + id + ", lignes affectées: " + affectedRows + ")");
                return false;
            }
            
            System.out.println("Réservation supprimée avec succès (ID: " + id + ", lignes affectées: " + affectedRows + ")");
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression de la réservation (ID: " + id + ") : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
