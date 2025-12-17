package com.hotel.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe utilitaire pour gérer les connexions à la base de données MySQL avec JDBC
 * Version optimisée avec gestion d'erreurs améliorée
 */
public class DatabaseUtil {
    
    // Configuration de la base de données
    private static final String URL = "jdbc:mysql://localhost:4306/hotel_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&autoReconnect=true";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";
    
    // Charger le driver une seule fois
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("ERREUR CRITIQUE : Driver MySQL non trouvé !");
            System.err.println("Assurez-vous que mysql-connector-j-8.0.33.jar est dans le dossier lib/");
            e.printStackTrace();
        }
    }
    
    /**
     * Obtient une connexion à la base de données
     * @return Connection à la base de données
     * @throws SQLException si la connexion échoue
     */
    public static Connection getConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            // Vérifier que la connexion est valide
            if (conn == null || conn.isClosed()) {
                throw new SQLException("Connexion invalide ou fermée");
            }
            return conn;
        } catch (SQLException e) {
            System.err.println("Erreur de connexion à la base de données : " + e.getMessage());
            System.err.println("URL: " + URL);
            System.err.println("Vérifiez que MySQL est démarré sur le port 4306");
            throw e;
        }
    }
    
    /**
     * Teste la connexion à la base de données
     * @return true si la connexion réussit, false sinon
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                // Test simple pour vérifier que la connexion fonctionne
                conn.createStatement().execute("SELECT 1");
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("Erreur de connexion : " + e.getMessage());
            System.err.println("Code d'erreur SQL: " + e.getErrorCode());
            return false;
        }
    }
    
    /**
     * Vérifie si la base de données et les tables existent
     * @return true si tout est OK, false sinon
     */
    public static boolean verifyDatabase() {
        try (Connection conn = getConnection()) {
            // Vérifier que la base existe
            java.sql.Statement stmt = conn.createStatement();
            java.sql.ResultSet rs = stmt.executeQuery("SHOW TABLES LIKE 'clients'");
            boolean hasClients = rs.next();
            rs.close();
            
            rs = stmt.executeQuery("SHOW TABLES LIKE 'chambres'");
            boolean hasChambres = rs.next();
            rs.close();
            
            rs = stmt.executeQuery("SHOW TABLES LIKE 'reservations'");
            boolean hasReservations = rs.next();
            rs.close();
            
            if (!hasClients || !hasChambres || !hasReservations) {
                System.err.println("ATTENTION : Certaines tables sont manquantes !");
                System.err.println("Clients: " + hasClients + ", Chambres: " + hasChambres + ", Reservations: " + hasReservations);
                return false;
            }
            
            return true;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la vérification de la base de données : " + e.getMessage());
            return false;
        }
    }
}

