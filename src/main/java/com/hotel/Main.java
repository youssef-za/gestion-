package com.hotel;

import com.hotel.view.MainFrame;
import com.hotel.util.DatabaseUtil;
import com.hotel.util.ThemeManager;

import javax.swing.*;

/**
 * Classe principale pour lancer l'application de gestion d'hôtel
 */
public class Main {
    
    public static void main(String[] args) {
        // Tester la connexion à la base de données
        if (!DatabaseUtil.testConnection()) {
            JOptionPane.showMessageDialog(null, 
                    "Erreur de connexion à la base de données.\n" +
                    "Vérifiez que :\n" +
                    "1. MySQL est démarré sur le port 4306\n" +
                    "2. La base 'hotel_db' existe\n" +
                    "3. Le driver MySQL est dans le classpath\n" +
                    "4. Les tables sont créées (voir database.sql)",
                    "Erreur de Connexion", 
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        
        System.out.println("Connexion à la base de données réussie !");
        
        // Vérifier que les tables existent
        if (!com.hotel.util.DatabaseUtil.verifyDatabase()) {
            JOptionPane.showMessageDialog(null, 
                    "ATTENTION : Certaines tables sont manquantes dans la base de données.\n" +
                    "Veuillez exécuter le script database.sql pour créer les tables.\n\n" +
                    "L'application peut continuer, mais certaines fonctionnalités peuvent ne pas fonctionner.",
                    "Avertissement", 
                    JOptionPane.WARNING_MESSAGE);
        }
        
        // Lancer l'interface Swing
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    // Essayer de charger FlatLaf si disponible
                    try {
                        Class<?> flatLafClass = Class.forName("com.formdev.flatlaf.FlatLightLaf");
                        Object flatLaf = flatLafClass.getDeclaredConstructor().newInstance();
                        UIManager.setLookAndFeel((javax.swing.LookAndFeel) flatLaf);
                        System.out.println("FlatLaf chargé avec succès !");
                    } catch (ClassNotFoundException | NoClassDefFoundError e) {
                        // FlatLaf non disponible, utiliser le look and feel système
                        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                        System.out.println("Utilisation du Look and Feel système (FlatLaf non disponible)");
                    }
                    
                    // Initialiser le thème
                    ThemeManager.applyTheme();
                } catch (Exception e) {
                    System.err.println("Erreur lors du chargement du Look and Feel : " + e.getMessage());
                    try {
                        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                        ThemeManager.applyTheme();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
                
                MainFrame mainFrame = new MainFrame();
                mainFrame.setVisible(true);
            }
        });
    }
    
    /**
     * Bascule entre le thème clair et sombre
     */
    public static void toggleTheme() {
        ThemeManager.toggleTheme();
    }
    
    public static boolean isDarkMode() {
        return ThemeManager.isDarkMode();
    }
}

