package com.hotel.dao;

import com.hotel.entity.Chambre;
import com.hotel.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour gérer les opérations CRUD sur les chambres avec JDBC
 */
public class ChambreDAO {
    
    /**
     * Sauvegarde une chambre dans la base de données
     * @param chambre La chambre à sauvegarder
     * @return L'ID de la chambre sauvegardée
     */
    public Long save(Chambre chambre) {
        // Validation des données
        if (chambre == null) {
            throw new IllegalArgumentException("La chambre ne peut pas être null");
        }
        if (chambre.getNumero() == null || chambre.getNumero().trim().isEmpty()) {
            throw new IllegalArgumentException("Le numéro de chambre est obligatoire");
        }
        if (chambre.getType() == null || chambre.getType().trim().isEmpty()) {
            throw new IllegalArgumentException("Le type de chambre est obligatoire");
        }
        if (chambre.getPrix() == null || chambre.getPrix() <= 0) {
            throw new IllegalArgumentException("Le prix doit être supérieur à 0");
        }
        
        String sql = "INSERT INTO chambres (numero, type, prix, disponible) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, chambre.getNumero().trim());
            pstmt.setString(2, chambre.getType().trim());
            pstmt.setDouble(3, chambre.getPrix());
            pstmt.setBoolean(4, chambre.getDisponible() != null ? chambre.getDisponible() : true);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("La création de la chambre a échoué, aucune ligne affectée.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long id = generatedKeys.getLong(1);
                    chambre.setId(id);
                    return id;
                } else {
                    throw new SQLException("La création de la chambre a échoué, aucun ID généré.");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la sauvegarde de la chambre : " + e.getMessage());
            if (e.getErrorCode() == 1062) { // Duplicate entry
                throw new RuntimeException("Une chambre avec ce numéro existe déjà", e);
            }
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de la sauvegarde de la chambre : " + e.getMessage(), e);
        }
    }
    
    /**
     * Récupère toutes les chambres de la base de données
     * @return Liste de toutes les chambres
     */
    public List<Chambre> findAll() {
        List<Chambre> chambres = new ArrayList<>();
        String sql = "SELECT * FROM chambres ORDER BY id";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Chambre chambre = new Chambre();
                chambre.setId(rs.getLong("id"));
                chambre.setNumero(rs.getString("numero"));
                chambre.setType(rs.getString("type"));
                chambre.setPrix(rs.getDouble("prix"));
                chambre.setDisponible(rs.getBoolean("disponible"));
                chambres.add(chambre);
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des chambres : " + e.getMessage());
            e.printStackTrace();
        }
        
        return chambres;
    }
    
    /**
     * Récupère une chambre par son ID
     * @param id L'ID de la chambre
     * @return La chambre trouvée ou null
     */
    public Chambre findById(Long id) {
        String sql = "SELECT * FROM chambres WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Chambre chambre = new Chambre();
                chambre.setId(rs.getLong("id"));
                chambre.setNumero(rs.getString("numero"));
                chambre.setType(rs.getString("type"));
                chambre.setPrix(rs.getDouble("prix"));
                chambre.setDisponible(rs.getBoolean("disponible"));
                return chambre;
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération de la chambre : " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Met à jour une chambre dans la base de données
     * @param chambre La chambre à mettre à jour
     * @return true si la mise à jour a réussi, false sinon
     */
    public boolean update(Chambre chambre) {
        // Validation
        if (chambre == null || chambre.getId() == null || chambre.getId() <= 0) {
            throw new IllegalArgumentException("Chambre invalide pour la mise à jour");
        }
        if (chambre.getNumero() == null || chambre.getNumero().trim().isEmpty()) {
            throw new IllegalArgumentException("Le numéro de chambre est obligatoire");
        }
        if (chambre.getType() == null || chambre.getType().trim().isEmpty()) {
            throw new IllegalArgumentException("Le type de chambre est obligatoire");
        }
        if (chambre.getPrix() == null || chambre.getPrix() <= 0) {
            throw new IllegalArgumentException("Le prix doit être supérieur à 0");
        }
        
        String sql = "UPDATE chambres SET numero = ?, type = ?, prix = ?, disponible = ? WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, chambre.getNumero().trim());
            pstmt.setString(2, chambre.getType().trim());
            pstmt.setDouble(3, chambre.getPrix());
            pstmt.setBoolean(4, chambre.getDisponible() != null ? chambre.getDisponible() : true);
            pstmt.setLong(5, chambre.getId());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 1) {
                System.err.println("ATTENTION : Plus d'une ligne mise à jour ! (ID: " + chambre.getId() + ")");
            }
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour de la chambre : " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de la mise à jour : " + e.getMessage(), e);
        }
    }
    
    /**
     * Supprime une chambre de la base de données
     * @param id L'ID de la chambre à supprimer
     * @return true si la suppression a réussi, false sinon
     */
    public boolean delete(Long id) {
        // Vérification de sécurité : l'ID doit être valide
        if (id == null || id <= 0) {
            System.err.println("Erreur : ID invalide pour la suppression (ID: " + id + ")");
            return false;
        }
        
        String sql = "DELETE FROM chambres WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            int affectedRows = pstmt.executeUpdate();
            
            // Vérification : on doit avoir supprimé exactement 1 ligne
            if (affectedRows > 1) {
                System.err.println("ATTENTION : Plus d'une ligne supprimée ! (ID: " + id + ", lignes affectées: " + affectedRows + ")");
                return false;
            }
            
            System.out.println("Chambre supprimée avec succès (ID: " + id + ", lignes affectées: " + affectedRows + ")");
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression de la chambre (ID: " + id + ") : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
