package com.hotel.view;

import com.hotel.dao.ChambreDAO;
import com.hotel.dao.ClientDAO;
import com.hotel.dao.ReservationDAO;
import com.hotel.entity.Chambre;
import com.hotel.entity.Client;
import com.hotel.entity.Reservation;
import com.hotel.util.TableUtils;
import com.hotel.util.ToastNotification;
import com.hotel.util.PlaceholderTextField;
import com.hotel.util.ErrorHandler;
import com.hotel.util.ExportUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Formulaire pour gérer les réservations
 */
public class ReservationForm extends JFrame {
    
    private JComboBox<Client> comboClient;
    private JComboBox<Chambre> comboChambre;
    private PlaceholderTextField txtDateDebut;
    private PlaceholderTextField txtDateFin;
    private JLabel lblMontant;
    private JTable tableReservations;
    private DefaultTableModel tableModel;
    private ReservationDAO reservationDAO;
    private ClientDAO clientDAO;
    private ChambreDAO chambreDAO;
    private DateTimeFormatter dateFormatter;
    private JTextField searchField;
    private Long selectedReservationId = null;
    private boolean isEditMode = false;
    
    // Couleurs modernes
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color SECONDARY_COLOR = new Color(46, 204, 113);
    private static final Color ACCENT_COLOR = new Color(241, 196, 15);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color PANEL_COLOR = Color.WHITE;
    private static final Color TEXT_COLOR = new Color(44, 62, 80);
    
    public ReservationForm() {
        reservationDAO = new ReservationDAO();
        clientDAO = new ClientDAO();
        chambreDAO = new ChambreDAO();
        dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        initializeComponents();
        setupLayout();
        setupListeners();
        loadReservations();
        calculerMontant(); // Calcul initial du montant
    }
    
    /**
     * Initialise les composants de l'interface
     */
    private void initializeComponents() {
        setTitle("📅 Gestion des Réservations");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        comboClient = new JComboBox<>();
        comboChambre = new JComboBox<>();
        styleComboBox(comboClient);
        styleComboBox(comboChambre);
        
        txtDateDebut = new PlaceholderTextField();
        txtDateDebut.setPlaceholder("yyyy-MM-dd");
        txtDateDebut.setEditable(true);
        txtDateDebut.setEnabled(true);
        txtDateDebut.setPreferredSize(new Dimension(400, 40)); // Agrandi pour meilleure saisie
        txtDateDebut.setFont(new Font("Segoe UI", Font.PLAIN, 15)); // Police plus grande
        
        txtDateFin = new PlaceholderTextField();
        txtDateFin.setPlaceholder("yyyy-MM-dd");
        txtDateFin.setEditable(true);
        txtDateFin.setEnabled(true);
        txtDateFin.setPreferredSize(new Dimension(400, 40)); // Agrandi pour meilleure saisie
        txtDateFin.setFont(new Font("Segoe UI", Font.PLAIN, 15)); // Police plus grande
        
        // Format de date suggéré
        LocalDate aujourdhui = LocalDate.now();
        txtDateDebut.setText(aujourdhui.format(dateFormatter));
        txtDateFin.setText(aujourdhui.plusDays(1).format(dateFormatter));
        
        lblMontant = new JLabel("Montant total: 0.00 €");
        lblMontant.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblMontant.setForeground(new Color(231, 76, 60));
        
        // Table pour afficher les réservations
        String[] columnNames = {"ID", "Client", "Chambre", "Date Début", "Date Fin", "Montant", "Statut"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableReservations = new JTable(tableModel);
        TableUtils.styleTable(tableReservations);
        
        // Champ de recherche
        searchField = TableUtils.createSearchField(tableReservations, tableModel);
        
        // Charger les clients et chambres dans les combos
        loadClients();
        loadChambres();
    }
    
    /**
     * Style un combo box
     */
    private void styleComboBox(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }
    
    /**
     * Configure la mise en page de l'interface
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Panel de formulaire avec style moderne
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(PANEL_COLOR);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR, 2),
                "➕ Nouvelle Réservation",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14)
            ),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(createStyledLabel("Client:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(comboClient, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(createStyledLabel("Chambre:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(comboChambre, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(createStyledLabel("Date Début (yyyy-MM-dd):"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.ipadx = 10;
        gbc.ipady = 5;
        formPanel.add(txtDateDebut, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.ipadx = 0;
        gbc.ipady = 0;
        formPanel.add(createStyledLabel("Date Fin (yyyy-MM-dd):"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.ipadx = 10;
        gbc.ipady = 5;
        formPanel.add(txtDateFin, gbc);
        
        // Label pour afficher le montant calculé
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(lblMontant, gbc);
        
        // Boutons stylisés
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBackground(PANEL_COLOR);
        JButton btnAjouter = createStyledButton("✅ Ajouter", SECONDARY_COLOR);
        JButton btnModifier = createStyledButton("✏️ Modifier", new Color(241, 196, 15));
        JButton btnSupprimer = createStyledButton("🗑️ Supprimer", new Color(231, 76, 60));
        JButton btnAnnuler = createStyledButton("❌ Annuler", new Color(149, 165, 166));
        JButton btnRafraichir = createStyledButton("🔄 Rafraîchir", PRIMARY_COLOR);
        
        // Bouton Exporter avec menu déroulant
        JButton btnExporter = createStyledButton("📥 Exporter", new Color(155, 89, 182)); // Violet
        JPopupMenu exportMenu = new JPopupMenu();
        JMenuItem menuItemCSV = new JMenuItem("📄 Exporter en CSV");
        JMenuItem menuItemPDF = new JMenuItem("📑 Exporter en PDF");
        exportMenu.add(menuItemCSV);
        exportMenu.add(menuItemPDF);
        btnExporter.addActionListener(e -> {
            exportMenu.show(btnExporter, 0, btnExporter.getHeight());
        });
        menuItemCSV.addActionListener(e -> ExportUtil.exportToCSV(tableReservations, "reservations", this));
        menuItemPDF.addActionListener(e -> ExportUtil.exportToPDF(tableReservations, "reservations", "Liste des Réservations", this));
        
        buttonPanel.add(btnAjouter);
        buttonPanel.add(btnModifier);
        buttonPanel.add(btnSupprimer);
        buttonPanel.add(btnAnnuler);
        buttonPanel.add(btnRafraichir);
        buttonPanel.add(btnExporter);
        
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(buttonPanel, gbc);
        
        // Écouteur pour calculer automatiquement le montant
        ActionListener calculateMontant = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calculerMontant();
            }
        };
        txtDateDebut.addActionListener(calculateMontant);
        txtDateFin.addActionListener(calculateMontant);
        comboChambre.addActionListener(calculateMontant);
        
        // Écouteurs pour mettre à jour le montant en temps réel
        txtDateDebut.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { calculerMontant(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { calculerMontant(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { calculerMontant(); }
        });
        txtDateFin.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { calculerMontant(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { calculerMontant(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { calculerMontant(); }
        });
        
        // Panel de la table avec style moderne
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(PANEL_COLOR);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR, 2),
                "📋 Liste des Réservations",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14)
            ),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        // Ajouter le champ de recherche
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.add(searchField, BorderLayout.CENTER);
        tablePanel.add(searchPanel, BorderLayout.NORTH);
        
        JScrollPane scrollPane = new JScrollPane(tableReservations);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        // Layout principal
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, formPanel, tablePanel);
        splitPane.setDividerLocation(250);
        splitPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(splitPane, BorderLayout.CENTER);
        
        // Écouteurs
        btnAjouter.addActionListener(e -> ajouterReservation());
        btnModifier.addActionListener(e -> modifierReservation());
        btnSupprimer.addActionListener(e -> supprimerReservation());
        btnAnnuler.addActionListener(e -> annulerEdition());
        btnRafraichir.addActionListener(e -> {
            loadReservations();
            loadClients();
            loadChambres();
        });
        
        // Double-clic sur la table pour modifier
        tableReservations.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    modifierReservation();
                }
            }
        });
    }
    
    /**
     * Crée un label stylisé
     */
    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT_COLOR);
        return label;
    }
    
    /**
     * Crée un bouton stylisé
     */
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setPreferredSize(new Dimension(140, 35));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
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
     * Configure les écouteurs d'événements
     */
    private void setupListeners() {
        // Écouteurs déjà configurés dans setupLayout
    }
    
    /**
     * Charge les clients dans le combo box
     */
    private void loadClients() {
        comboClient.removeAllItems();
        List<Client> clients = clientDAO.findAll();
        for (Client client : clients) {
            comboClient.addItem(client);
        }
    }
    
    /**
     * Charge les chambres dans le combo box
     */
    private void loadChambres() {
        comboChambre.removeAllItems();
        List<Chambre> chambres = chambreDAO.findAll();
        for (Chambre chambre : chambres) {
            comboChambre.addItem(chambre);
        }
    }
    
    /**
     * Ajoute une nouvelle réservation
     */
    private void ajouterReservation() {
        try {
            Client client = (Client) comboClient.getSelectedItem();
            Chambre chambre = (Chambre) comboChambre.getSelectedItem();
            
            if (client == null || chambre == null) {
                ToastNotification.showError(this, "Veuillez sélectionner un client et une chambre");
                return;
            }
            
            if (isEditMode) {
                ToastNotification.showInfo(this, "Veuillez annuler l'édition en cours ou sauvegarder les modifications");
                return;
            }
            
            String dateDebutStr = txtDateDebut.getRealText().trim();
            String dateFinStr = txtDateFin.getRealText().trim();
            
            if (dateDebutStr.isEmpty() || dateFinStr.isEmpty()) {
                ToastNotification.showError(this, "Veuillez remplir les dates");
                return;
            }
            
            LocalDate dateDebut = LocalDate.parse(dateDebutStr, dateFormatter);
            LocalDate dateFin = LocalDate.parse(dateFinStr, dateFormatter);
            
            if (dateFin.isBefore(dateDebut) || dateFin.isEqual(dateDebut)) {
                ToastNotification.showError(this, "La date de fin doit être après la date de début");
                return;
            }
            
            // Calcul du montant total (nombre de nuits * prix de la chambre)
            long diffDays = ChronoUnit.DAYS.between(dateDebut, dateFin);
            double montantTotal = diffDays * chambre.getPrix();
            
            if (isEditMode && selectedReservationId != null) {
                // Mode modification
                Reservation reservation = reservationDAO.findById(selectedReservationId);
                if (reservation != null) {
                    reservation.setClient(client);
                    reservation.setChambre(chambre);
                    reservation.setDateDebut(dateDebut);
                    reservation.setDateFin(dateFin);
                    reservation.setMontantTotal(montantTotal);
                    
                    try {
                        if (reservationDAO.update(reservation)) {
                            ToastNotification.showSuccess(this, 
                                "Réservation modifiée avec succès !\nMontant total: " + String.format("%.2f", montantTotal) + " €");
                            annulerEdition();
                            loadReservations();
                        } else {
                            ToastNotification.showError(this, "Aucune modification effectuée");
                        }
                    } catch (IllegalArgumentException e) {
                        ToastNotification.showError(this, e.getMessage());
                    } catch (RuntimeException e) {
                        ErrorHandler.showDatabaseError(this, "modification de la réservation", e);
                    }
                }
            } else {
                // Mode ajout
                Reservation reservation = new Reservation(client, chambre, dateDebut, dateFin);
                reservation.setMontantTotal(montantTotal);
                
                try {
                    Long id = reservationDAO.save(reservation);
                    ToastNotification.showSuccess(this, 
                        "Réservation ajoutée avec succès !\nMontant total: " + String.format("%.2f", montantTotal) + " €");
                    clearForm();
                    loadReservations();
                } catch (IllegalArgumentException e) {
                    ToastNotification.showError(this, e.getMessage());
                } catch (RuntimeException e) {
                    ErrorHandler.showDatabaseError(this, "ajout de la réservation", e);
                }
            }
        } catch (java.time.format.DateTimeParseException e) {
            ToastNotification.showError(this, "Format de date invalide. Utilisez yyyy-MM-dd (ex: 2024-12-25)");
        } catch (IllegalArgumentException e) {
            ToastNotification.showError(this, e.getMessage());
        } catch (Exception e) {
            ErrorHandler.showError(this, "Erreur inattendue lors de l'ajout de la réservation", e);
        }
    }
    
    private void modifierReservation() {
        int selectedRow = tableReservations.getSelectedRow();
        if (selectedRow == -1) {
            ToastNotification.showError(this, "Veuillez sélectionner une réservation à modifier");
            return;
        }
        
        int modelRow = tableReservations.convertRowIndexToModel(selectedRow);
        Long id = (Long) tableModel.getValueAt(modelRow, 0);
        
        Reservation reservation = reservationDAO.findById(id);
        if (reservation == null) {
            ToastNotification.showError(this, "Réservation introuvable");
            return;
        }
        
        selectedReservationId = reservation.getId();
        isEditMode = true;
        
        // Sélectionner le client dans le combo
        for (int i = 0; i < comboClient.getItemCount(); i++) {
            Client c = comboClient.getItemAt(i);
            if (c.getId().equals(reservation.getClient().getId())) {
                comboClient.setSelectedIndex(i);
                break;
            }
        }
        
        // Sélectionner la chambre dans le combo
        for (int i = 0; i < comboChambre.getItemCount(); i++) {
            Chambre ch = comboChambre.getItemAt(i);
            if (ch.getId().equals(reservation.getChambre().getId())) {
                comboChambre.setSelectedIndex(i);
                break;
            }
        }
        
        txtDateDebut.setText(reservation.getDateDebut().format(dateFormatter));
        txtDateFin.setText(reservation.getDateFin().format(dateFormatter));
        calculerMontant();
        
        ToastNotification.showInfo(this, "Mode édition activé. Modifiez les champs puis cliquez sur 'Ajouter' pour sauvegarder.");
    }
    
    private void supprimerReservation() {
        int selectedRow = tableReservations.getSelectedRow();
        if (selectedRow == -1) {
            ToastNotification.showError(this, "Veuillez sélectionner une réservation à supprimer");
            return;
        }
        
        // Convertir l'index de la vue vers le modèle (important si un filtre est actif)
        int modelRow = tableReservations.convertRowIndexToModel(selectedRow);
        
        // Vérifier que la ligne est valide
        if (modelRow < 0 || modelRow >= tableModel.getRowCount()) {
            ToastNotification.showError(this, "Ligne invalide sélectionnée");
            return;
        }
        
        // Récupérer l'ID et les informations
        Object idObj = tableModel.getValueAt(modelRow, 0);
        Object clientNomObj = tableModel.getValueAt(modelRow, 1);
        Object chambreNumeroObj = tableModel.getValueAt(modelRow, 2);
        
        // Vérifier que l'ID est valide
        if (idObj == null) {
            ToastNotification.showError(this, "ID invalide - impossible de supprimer");
            return;
        }
        
        Long id;
        try {
            if (idObj instanceof Long) {
                id = (Long) idObj;
            } else if (idObj instanceof Number) {
                id = ((Number) idObj).longValue();
            } else {
                id = Long.parseLong(idObj.toString());
            }
        } catch (Exception e) {
            ToastNotification.showError(this, "Erreur : ID invalide - " + e.getMessage());
            return;
        }
        
        // Vérifier que l'ID est positif
        if (id <= 0) {
            ToastNotification.showError(this, "ID invalide - l'ID doit être supérieur à 0");
            return;
        }
        
        String clientNom = clientNomObj != null ? clientNomObj.toString() : "N/A";
        String chambreNumero = chambreNumeroObj != null ? chambreNumeroObj.toString() : "N/A";
        
        // Confirmation avec l'ID affiché pour plus de sécurité
        int option = JOptionPane.showConfirmDialog(
            this,
            "Êtes-vous sûr de vouloir supprimer la réservation :\n" +
            "ID: " + id + "\n" +
            "Client: " + clientNom + "\n" +
            "Chambre: " + chambreNumero + "\n\n" +
            "Cette action est irréversible !",
            "Confirmation de suppression",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (option == JOptionPane.YES_OPTION) {
            // Vérifier une dernière fois que l'ID est valide avant suppression
            if (id == null || id <= 0) {
                ToastNotification.showError(this, "Erreur : ID invalide avant suppression");
                return;
            }
            
            boolean success = reservationDAO.delete(id);
            if (success) {
                ToastNotification.showSuccess(this, "Réservation supprimée avec succès !");
                clearForm();
                loadReservations();
            } else {
                ToastNotification.showError(this, "Erreur lors de la suppression de la réservation");
            }
        }
    }
    
    private void annulerEdition() {
        isEditMode = false;
        selectedReservationId = null;
        clearForm();
        ToastNotification.showInfo(this, "Édition annulée");
    }
    
    /**
     * Charge toutes les réservations dans la table
     */
    private void loadReservations() {
        tableModel.setRowCount(0);
        List<Reservation> reservations = reservationDAO.findAll();
        for (Reservation reservation : reservations) {
            Object[] row = {
                reservation.getId(),
                reservation.getClient().getNom(),
                reservation.getChambre().getNumero(),
                reservation.getDateDebut().format(dateFormatter),
                reservation.getDateFin().format(dateFormatter),
                reservation.getMontantTotal() != null ? String.format("%.2f", reservation.getMontantTotal()) : "N/A",
                reservation.getStatut()
            };
            tableModel.addRow(row);
        }
    }
    
    /**
     * Vide le formulaire
     */
    /**
     * Calcule et affiche le montant total automatiquement
     */
    private void calculerMontant() {
        try {
            Chambre chambre = (Chambre) comboChambre.getSelectedItem();
            if (chambre == null) {
                lblMontant.setText("Montant total: 0.00 €");
                return;
            }
            
            String dateDebutStr = txtDateDebut.getRealText().trim();
            String dateFinStr = txtDateFin.getRealText().trim();
            
            if (dateDebutStr.isEmpty() || dateFinStr.isEmpty()) {
                lblMontant.setText("Montant total: 0.00 €");
                return;
            }
            
            LocalDate dateDebut = LocalDate.parse(dateDebutStr, dateFormatter);
            LocalDate dateFin = LocalDate.parse(dateFinStr, dateFormatter);
            
            if (dateFin.isBefore(dateDebut) || dateFin.isEqual(dateDebut)) {
                lblMontant.setText("Montant total: 0.00 € (dates invalides)");
                return;
            }
            
            long diffDays = ChronoUnit.DAYS.between(dateDebut, dateFin);
            double montantTotal = diffDays * chambre.getPrix();
            lblMontant.setText(String.format("Montant total: %.2f € (%d nuit(s))", montantTotal, diffDays));
        } catch (Exception e) {
            lblMontant.setText("Montant total: 0.00 €");
        }
    }
    
    /**
     * Vide le formulaire
     */
    private void clearForm() {
        isEditMode = false;
        selectedReservationId = null;
        LocalDate aujourdhui = LocalDate.now();
        txtDateDebut.setText(aujourdhui.format(dateFormatter));
        txtDateFin.setText(aujourdhui.plusDays(1).format(dateFormatter));
        if (comboClient.getItemCount() > 0) comboClient.setSelectedIndex(0);
        if (comboChambre.getItemCount() > 0) comboChambre.setSelectedIndex(0);
        calculerMontant();
        tableReservations.clearSelection();
    }
}

