package com.hotel.util;

import javax.swing.*;
import java.awt.*;

/**
 * Gestionnaire de thème pour l'application
 */
public class ThemeManager {
    
    private static boolean darkMode = false;
    
    // Couleurs thème clair
    private static final Color LIGHT_BG = new Color(236, 240, 241);
    private static final Color LIGHT_PANEL = Color.WHITE;
    private static final Color LIGHT_TEXT = new Color(30, 30, 30); // Noir foncé pour meilleure visibilité
    
    // Couleurs thème sombre
    private static final Color DARK_BG = new Color(30, 30, 30);
    private static final Color DARK_PANEL = new Color(45, 45, 45);
    private static final Color DARK_TEXT = new Color(220, 220, 220);
    private static final Color DARK_BORDER = new Color(70, 70, 70);
    
    /**
     * Bascule entre le thème clair et sombre
     */
    public static void toggleTheme() {
        darkMode = !darkMode;
        applyTheme();
    }
    
    /**
     * Applique le thème actuel à toutes les fenêtres
     */
    public static void applyTheme() {
        try {
            // Essayer d'abord FlatLaf
            if (darkMode) {
                try {
                    Class<?> flatLafClass = Class.forName("com.formdev.flatlaf.FlatDarkLaf");
                    Object flatLaf = flatLafClass.getDeclaredConstructor().newInstance();
                    UIManager.setLookAndFeel((javax.swing.LookAndFeel) flatLaf);
                    updateAllWindows();
                    return;
                } catch (Exception e) {
                    // FlatLaf non disponible, utiliser le thème personnalisé
                }
            } else {
                try {
                    Class<?> flatLafClass = Class.forName("com.formdev.flatlaf.FlatLightLaf");
                    Object flatLaf = flatLafClass.getDeclaredConstructor().newInstance();
                    UIManager.setLookAndFeel((javax.swing.LookAndFeel) flatLaf);
                    updateAllWindows();
                    return;
                } catch (Exception e) {
                    // FlatLaf non disponible, utiliser le thème personnalisé
                }
            }
            
            // Thème personnalisé (sans FlatLaf)
            if (darkMode) {
                applyDarkTheme();
            } else {
                applyLightTheme();
            }
            updateAllWindows();
            
        } catch (Exception e) {
            System.err.println("Erreur lors du changement de thème : " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Applique le thème clair personnalisé
     */
    private static void applyLightTheme() {
        UIManager.put("Panel.background", LIGHT_BG);
        UIManager.put("Label.foreground", LIGHT_TEXT);
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", LIGHT_TEXT);
        UIManager.put("TextField.border", BorderFactory.createLineBorder(new Color(189, 195, 199)));
        UIManager.put("TextArea.background", Color.WHITE);
        UIManager.put("TextArea.foreground", LIGHT_TEXT);
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.foreground", LIGHT_TEXT);
        UIManager.put("TableHeader.background", new Color(52, 152, 219));
        UIManager.put("TableHeader.foreground", Color.WHITE);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.foreground", LIGHT_TEXT);
        UIManager.put("CheckBox.background", LIGHT_BG);
        UIManager.put("CheckBox.foreground", LIGHT_TEXT);
    }
    
    /**
     * Applique le thème sombre personnalisé
     */
    private static void applyDarkTheme() {
        UIManager.put("Panel.background", DARK_BG);
        UIManager.put("Label.foreground", DARK_TEXT);
        UIManager.put("TextField.background", DARK_PANEL);
        UIManager.put("TextField.foreground", DARK_TEXT);
        UIManager.put("TextField.border", BorderFactory.createLineBorder(DARK_BORDER));
        UIManager.put("TextArea.background", DARK_PANEL);
        UIManager.put("TextArea.foreground", DARK_TEXT);
        UIManager.put("Table.background", DARK_PANEL);
        UIManager.put("Table.foreground", DARK_TEXT);
        UIManager.put("TableHeader.background", new Color(52, 152, 219));
        UIManager.put("TableHeader.foreground", Color.WHITE);
        UIManager.put("ComboBox.background", DARK_PANEL);
        UIManager.put("ComboBox.foreground", DARK_TEXT);
        UIManager.put("CheckBox.background", DARK_BG);
        UIManager.put("CheckBox.foreground", DARK_TEXT);
    }
    
    /**
     * Met à jour toutes les fenêtres ouvertes
     */
    private static void updateAllWindows() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                for (Window window : Window.getWindows()) {
                    if (window instanceof JFrame) {
                        JFrame frame = (JFrame) window;
                        applyThemeToComponent(frame.getContentPane());
                        SwingUtilities.updateComponentTreeUI(frame);
                        frame.repaint();
                    } else if (window instanceof JDialog) {
                        JDialog dialog = (JDialog) window;
                        applyThemeToComponent(dialog.getContentPane());
                        SwingUtilities.updateComponentTreeUI(dialog);
                        dialog.repaint();
                    }
                }
            }
        });
    }
    
    /**
     * Applique le thème à un composant et ses enfants
     */
    public static void applyThemeToComponent(Component component) {
        if (component == null) return;
        
        if (component instanceof JPanel) {
            JPanel panel = (JPanel) component;
            // Ne pas changer la couleur si c'est un panneau avec une couleur spécifique
            Color currentBg = panel.getBackground();
            if (currentBg == null || currentBg.equals(LIGHT_BG) || currentBg.equals(DARK_BG) || 
                currentBg.equals(Color.WHITE) || currentBg.equals(DARK_PANEL)) {
                panel.setBackground(darkMode ? DARK_BG : LIGHT_BG);
            }
        } else if (component instanceof JLabel) {
            JLabel label = (JLabel) component;
            // Ne pas changer si c'est un label avec une couleur spécifique (comme les titres)
            if (label.getForeground() == null || 
                label.getForeground().equals(LIGHT_TEXT) || 
                label.getForeground().equals(DARK_TEXT) ||
                label.getForeground().equals(new Color(44, 62, 80))) {
                label.setForeground(darkMode ? DARK_TEXT : LIGHT_TEXT);
            }
        } else if (component instanceof JTextField) {
            JTextField field = (JTextField) component;
            field.setBackground(darkMode ? DARK_PANEL : Color.WHITE);
            field.setForeground(darkMode ? DARK_TEXT : LIGHT_TEXT);
        } else if (component instanceof JComboBox) {
            JComboBox<?> combo = (JComboBox<?>) component;
            combo.setBackground(darkMode ? DARK_PANEL : Color.WHITE);
            combo.setForeground(darkMode ? DARK_TEXT : LIGHT_TEXT);
        } else if (component instanceof JCheckBox) {
            JCheckBox checkBox = (JCheckBox) component;
            checkBox.setBackground(darkMode ? DARK_BG : LIGHT_BG);
            checkBox.setForeground(darkMode ? DARK_TEXT : LIGHT_TEXT);
        } else if (component instanceof JTable) {
            JTable table = (JTable) component;
            table.setBackground(darkMode ? DARK_PANEL : Color.WHITE);
            // Texte TRÈS foncé (noir presque pur) pour une excellente visibilité en mode clair
            // Ne pas changer si c'est déjà très foncé pour éviter d'écraser le style
            Color currentForeground = table.getForeground();
            if (currentForeground == null || currentForeground.getRed() > 50) {
                table.setForeground(darkMode ? DARK_TEXT : new Color(15, 15, 15)); // Noir presque pur
            }
        } else if (component instanceof JScrollPane) {
            JScrollPane scrollPane = (JScrollPane) component;
            scrollPane.getViewport().setBackground(darkMode ? DARK_PANEL : Color.WHITE);
        }
        
        // Appliquer récursivement aux enfants
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                applyThemeToComponent(child);
            }
        }
    }
    
    public static boolean isDarkMode() {
        return darkMode;
    }
    
    public static Color getBackgroundColor() {
        return darkMode ? DARK_BG : LIGHT_BG;
    }
    
    public static Color getPanelColor() {
        return darkMode ? DARK_PANEL : LIGHT_PANEL;
    }
    
    public static Color getTextColor() {
        return darkMode ? DARK_TEXT : LIGHT_TEXT;
    }
}

