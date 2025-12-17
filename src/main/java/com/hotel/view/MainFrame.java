package com.hotel.view;

import com.hotel.Main;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Fenêtre principale de l'application de gestion d'hôtel
 */
public class MainFrame extends JFrame {
    
    private JButton btnChambres;
    private JButton btnClients;
    private JButton btnReservations;
    private JButton btnTheme;
    
    // Couleurs modernes
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219); // Bleu moderne
    private static final Color SECONDARY_COLOR = new Color(46, 204, 113); // Vert moderne
    private static final Color ACCENT_COLOR = new Color(241, 196, 15); // Jaune/Orange
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241); // Gris clair
    private static final Color TEXT_COLOR = new Color(44, 62, 80); // Gris foncé
    
    public MainFrame() {
        initializeComponents();
        setupLayout();
        setupListeners();
    }
    
    /**
     * Initialise les composants de l'interface
     */
    private void initializeComponents() {
        setTitle("🏨 Gestion Hôtel - Application de Réservation");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        btnChambres = createStyledButton("🛏️ Gérer les Chambres", PRIMARY_COLOR);
        btnClients = createStyledButton("👥 Gérer les Clients", SECONDARY_COLOR);
        btnReservations = createStyledButton("📅 Gérer les Réservations", ACCENT_COLOR);
        btnTheme = createStyledButton("🌙 Thème Sombre", new Color(44, 62, 80));
    }
    
    /**
     * Crée un bouton stylisé avec des couleurs modernes
     */
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setPreferredSize(new Dimension(280, 60));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Effet hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    /**
     * Configure la mise en page de l'interface
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Panel principal avec titre
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(40, 40, 40, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(25, 25, 25, 25);
        gbc.gridx = 0;
        gbc.gridy = 0;
        
        // Titre avec style moderne
        JLabel titleLabel = new JLabel("🏨 Système de Gestion Hôtel");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(TEXT_COLOR);
        mainPanel.add(titleLabel, gbc);
        
        // Sous-titre
        gbc.gridy = 1;
        gbc.insets = new Insets(10, 25, 30, 25);
        JLabel subtitleLabel = new JLabel("Gérez vos chambres, clients et réservations en toute simplicité");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(TEXT_COLOR.getRed(), TEXT_COLOR.getGreen(), TEXT_COLOR.getBlue(), 150));
        mainPanel.add(subtitleLabel, gbc);
        
        // Boutons
        gbc.insets = new Insets(15, 25, 15, 25);
        gbc.gridy = 2;
        mainPanel.add(btnChambres, gbc);
        
        gbc.gridy = 3;
        mainPanel.add(btnClients, gbc);
        
        gbc.gridy = 4;
        mainPanel.add(btnReservations, gbc);
        
        gbc.gridy = 5;
        gbc.insets = new Insets(30, 25, 15, 25);
        mainPanel.add(btnTheme, gbc);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    /**
     * Configure les écouteurs d'événements
     */
    private void setupListeners() {
        btnChambres.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ChambreForm().setVisible(true);
            }
        });
        
        btnClients.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ClientForm().setVisible(true);
            }
        });
        
        btnReservations.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ReservationForm().setVisible(true);
            }
        });
        
        btnTheme.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Main.toggleTheme();
                btnTheme.setText(Main.isDarkMode() ? "☀️ Thème Clair" : "🌙 Thème Sombre");
                // Mettre à jour les couleurs de cette fenêtre
                updateThemeColors();
            }
        });
    }
    
    /**
     * Met à jour les couleurs de la fenêtre selon le thème
     */
    private void updateThemeColors() {
        com.hotel.util.ThemeManager.applyThemeToComponent(this);
        repaint();
    }
}

