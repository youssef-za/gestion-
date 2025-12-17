package com.hotel.util;

import javax.swing.*;
import java.awt.Component;
import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Gestionnaire centralisé des erreurs de l'application
 */
public class ErrorHandler {
    
    /**
     * Affiche une erreur à l'utilisateur de manière professionnelle
     */
    public static void showError(Component parent, String message, Exception e) {
        String errorMessage = message;
        if (e != null) {
            errorMessage += "\n\nDétails techniques :\n" + e.getMessage();
        }
        
        JOptionPane.showMessageDialog(
            parent,
            errorMessage,
            "Erreur",
            JOptionPane.ERROR_MESSAGE
        );
        
        // Logger l'erreur complète
        if (e != null) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            System.err.println("ERREUR DÉTAILLÉE :\n" + sw.toString());
        }
    }
    
    /**
     * Affiche une erreur de base de données
     */
    public static void showDatabaseError(Component parent, String operation, Exception e) {
        String message = "Erreur lors de l'opération : " + operation + "\n\n";
        
        if (e instanceof java.sql.SQLException) {
            java.sql.SQLException sqlEx = (java.sql.SQLException) e;
            message += "Erreur SQL : " + sqlEx.getMessage() + "\n";
            message += "Code d'erreur : " + sqlEx.getErrorCode() + "\n\n";
            message += "Vérifiez que :\n";
            message += "1. MySQL est démarré sur le port 4306\n";
            message += "2. La base 'hotel_db' existe\n";
            message += "3. Les tables sont créées\n";
            message += "4. Les données sont valides";
        } else {
            message += "Erreur : " + e.getMessage();
        }
        
        showError(parent, message, e);
    }
    
    /**
     * Affiche une erreur de validation
     */
    public static void showValidationError(Component parent, String field, String reason) {
        ToastNotification.showError(parent, "Erreur de validation : " + field + "\n" + reason);
    }
}

