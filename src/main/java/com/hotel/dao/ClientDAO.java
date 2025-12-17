package com.hotel.dao;

import com.hotel.entity.Client;
import com.hotel.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour gérer les opérations CRUD sur les clients avec JDBC
 */
public class ClientDAO {
    
    /**
     * Sauvegarde un client dans la base de données
     * @param client Le client à sauvegarder
     * @return L'ID du client sauvegardé
     */
    public Long save(Client client) {
        // Validation des données
        if (client == null) {
            throw new IllegalArgumentException("Le client ne peut pas être null");
        }
        if (client.getNom() == null || client.getNom().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire");
        }
        
        String sql = "INSERT INTO clients (nom, telephone) VALUES (?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, client.getNom().trim());
            pstmt.setString(2, client.getTelephone() != null ? client.getTelephone().trim() : null);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("La création du client a échoué, aucune ligne affectée.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long id = generatedKeys.getLong(1);
                    client.setId(id);
                    return id;
                } else {
                    throw new SQLException("La création du client a échoué, aucun ID généré.");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la sauvegarde du client : " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de la sauvegarde du client : " + e.getMessage(), e);
        }
    }
    
    /**
     * Récupère tous les clients de la base de données
     * @return Liste de tous les clients
     */
    public List<Client> findAll() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients ORDER BY id";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Client client = new Client();
                client.setId(rs.getLong("id"));
                client.setNom(rs.getString("nom"));
                client.setTelephone(rs.getString("telephone"));
                clients.add(client);
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des clients : " + e.getMessage());
            e.printStackTrace();
        }
        
        return clients;
    }
    
    /**
     * Récupère un client par son ID
     * @param id L'ID du client
     * @return Le client trouvé ou null
     */
    public Client findById(Long id) {
        String sql = "SELECT * FROM clients WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Client client = new Client();
                client.setId(rs.getLong("id"));
                client.setNom(rs.getString("nom"));
                client.setTelephone(rs.getString("telephone"));
                return client;
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération du client : " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Met à jour un client dans la base de données
     * @param client Le client à mettre à jour
     * @return true si la mise à jour a réussi, false sinon
     */
    public boolean update(Client client) {
        // Validation
        if (client == null || client.getId() == null || client.getId() <= 0) {
            throw new IllegalArgumentException("Client invalide pour la mise à jour");
        }
        if (client.getNom() == null || client.getNom().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire");
        }
        
        String sql = "UPDATE clients SET nom = ?, telephone = ? WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, client.getNom().trim());
            pstmt.setString(2, client.getTelephone() != null ? client.getTelephone().trim() : null);
            pstmt.setLong(3, client.getId());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 1) {
                System.err.println("ATTENTION : Plus d'une ligne mise à jour ! (ID: " + client.getId() + ")");
            }
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour du client : " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de la mise à jour : " + e.getMessage(), e);
        }
    }
    
    /**
     * Supprime un client de la base de données
     * @param id L'ID du client à supprimer
     * @return true si la suppression a réussi, false sinon
     */
    public boolean delete(Long id) {
        // Vérification de sécurité : l'ID doit être valide
        if (id == null || id <= 0) {
            System.err.println("Erreur : ID invalide pour la suppression (ID: " + id + ")");
            return false;
        }
        
        String sql = "DELETE FROM clients WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            int affectedRows = pstmt.executeUpdate();
            
            // Vérification : on doit avoir supprimé exactement 1 ligne
            if (affectedRows > 1) {
                System.err.println("ATTENTION : Plus d'une ligne supprimée ! (ID: " + id + ", lignes affectées: " + affectedRows + ")");
                // Annuler la transaction si possible
                conn.rollback();
                return false;
            }
            
            System.out.println("Client supprimé avec succès (ID: " + id + ", lignes affectées: " + affectedRows + ")");
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression du client (ID: " + id + ") : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
