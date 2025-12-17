package com.hotel.util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Classe utilitaire pour afficher des notifications toast modernes
 */
public class ToastNotification {
    
    /**
     * Affiche une notification toast de succès
     */
    public static void showSuccess(Component parent, String message) {
        showToast(parent, message, new Color(46, 204, 113), Color.WHITE);
    }
    
    /**
     * Affiche une notification toast d'erreur
     */
    public static void showError(Component parent, String message) {
        showToast(parent, message, new Color(231, 76, 60), Color.WHITE);
    }
    
    /**
     * Affiche une notification toast d'information
     */
    public static void showInfo(Component parent, String message) {
        showToast(parent, message, new Color(52, 152, 219), Color.WHITE);
    }
    
    /**
     * Affiche une notification toast avec les paramètres spécifiés
     */
    private static void showToast(Component parent, String message, Color bgColor, Color fgColor) {
        JDialog dialog = new JDialog();
        dialog.setUndecorated(true);
        dialog.setAlwaysOnTop(true);
        dialog.setFocusableWindowState(false);
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bgColor.darker(), 2),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        panel.setBackground(bgColor);
        
        JLabel label = new JLabel(message);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(fgColor);
        panel.add(label, BorderLayout.CENTER);
        
        dialog.add(panel);
        dialog.pack();
        
        // Positionner au centre de l'écran ou du parent
        if (parent != null && parent.isShowing()) {
            Point parentLocation = parent.getLocationOnScreen();
            Dimension parentSize = parent.getSize();
            dialog.setLocation(
                parentLocation.x + (parentSize.width - dialog.getWidth()) / 2,
                parentLocation.y + 50
            );
        } else {
            dialog.setLocationRelativeTo(null);
        }
        
        dialog.setVisible(true);
        
        // Fermer automatiquement après 3 secondes
        Timer timer = new Timer(3000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }
}

