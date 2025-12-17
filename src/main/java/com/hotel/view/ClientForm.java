package com.hotel.view;

import com.hotel.dao.ClientDAO;
import com.hotel.entity.Client;
import com.hotel.util.TableUtils;
import com.hotel.util.ToastNotification;
import com.hotel.util.PlaceholderTextField;
import com.hotel.util.ErrorHandler;
import com.hotel.util.ExportUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Formulaire pour gérer les clients
 */
public class ClientForm extends JFrame {
    
    private PlaceholderTextField txtNom;
    private PlaceholderTextField txtTelephone;
    private JTable tableClients;
    private DefaultTableModel tableModel;
    private ClientDAO clientDAO;
    private JTextField searchField;
    private Long selectedClientId = null;
    private boolean isEditMode = false;
    
    // Couleurs modernes
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color SECONDARY_COLOR = new Color(46, 204, 113);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color PANEL_COLOR = Color.WHITE;
    private static final Color TEXT_COLOR = new Color(44, 62, 80);
    
    public ClientForm() {
        clientDAO = new ClientDAO();
        initializeComponents();
        setupLayout();
        setupListeners();
        loadClients();
    }
    
    /**
     * Initialise les composants de l'interface
     */
    private void initializeComponents() {
        setTitle("👥 Gestion des Clients");
        setSize(900, 650);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        txtNom = new PlaceholderTextField();
        txtNom.setPlaceholder("Ex: Dupont");
        txtNom.setEditable(true);
        txtNom.setEnabled(true);
        txtNom.setPreferredSize(new Dimension(400, 40)); // Agrandi pour meilleure saisie
        txtNom.setFont(new Font("Segoe UI", Font.PLAIN, 15)); // Police plus grande
        
        txtTelephone = new PlaceholderTextField();
        txtTelephone.setPlaceholder("Ex: 0123456789");
        txtTelephone.setEditable(true);
        txtTelephone.setEnabled(true);
        txtTelephone.setPreferredSize(new Dimension(400, 40)); // Agrandi pour meilleure saisie
        txtTelephone.setFont(new Font("Segoe UI", Font.PLAIN, 15)); // Police plus grande
        
        // Table pour afficher les clients
        String[] columnNames = {"ID", "Nom", "Téléphone"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableClients = new JTable(tableModel);
        TableUtils.styleTable(tableClients);
        
        // Champ de recherche
        searchField = TableUtils.createSearchField(tableClients, tableModel);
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
                BorderFactory.createLineBorder(SECONDARY_COLOR, 2),
                "➕ Nouveau Client",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14)
            ),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12); // Espacement augmenté
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(createStyledLabel("Nom:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL; // Permet au champ de s'étendre
        gbc.weightx = 1.0; // Prend tout l'espace disponible
        gbc.ipadx = 10; // Padding horizontal interne
        gbc.ipady = 5; // Padding vertical interne
        formPanel.add(txtNom, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.ipadx = 0;
        gbc.ipady = 0;
        formPanel.add(createStyledLabel("Téléphone:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.ipadx = 10;
        gbc.ipady = 5;
        formPanel.add(txtTelephone, gbc);
        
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
        menuItemCSV.addActionListener(e -> ExportUtil.exportToCSV(tableClients, "clients", this));
        menuItemPDF.addActionListener(e -> ExportUtil.exportToPDF(tableClients, "clients", "Liste des Clients", this));
        
        buttonPanel.add(btnAjouter);
        buttonPanel.add(btnModifier);
        buttonPanel.add(btnSupprimer);
        buttonPanel.add(btnAnnuler);
        buttonPanel.add(btnRafraichir);
        buttonPanel.add(btnExporter);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);
        
        // Panel de la table avec style moderne
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(PANEL_COLOR);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(SECONDARY_COLOR, 2),
                "📋 Liste des Clients",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14)
            ),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        // Ajouter le champ de recherche
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.add(searchField, BorderLayout.CENTER);
        tablePanel.add(searchPanel, BorderLayout.NORTH);
        
        JScrollPane scrollPane = new JScrollPane(tableClients);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        // Layout principal
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, formPanel, tablePanel);
        splitPane.setDividerLocation(200);
        splitPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(splitPane, BorderLayout.CENTER);
        
        // Écouteurs
        btnAjouter.addActionListener(e -> ajouterClient());
        btnModifier.addActionListener(e -> modifierClient());
        btnSupprimer.addActionListener(e -> supprimerClient());
        btnAnnuler.addActionListener(e -> annulerEdition());
        btnRafraichir.addActionListener(e -> loadClients());
        
        // Double-clic sur la table pour modifier
        tableClients.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    modifierClient();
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
     * Ajoute un nouveau client
     */
    private void ajouterClient() {
        if (isEditMode) {
            ToastNotification.showInfo(this, "Veuillez annuler l'édition en cours ou sauvegarder les modifications");
            return;
        }
        
        try {
            String nom = txtNom.getRealText().trim();
            String telephone = txtTelephone.getRealText().trim();
            
            if (nom.isEmpty()) {
                ToastNotification.showError(this, "Veuillez remplir le champ nom");
                return;
            }
            
            if (isEditMode && selectedClientId != null) {
                // Mode modification
                Client client = clientDAO.findById(selectedClientId);
                if (client != null) {
                    client.setNom(nom);
                    client.setTelephone(telephone);
                    
                    try {
                        if (clientDAO.update(client)) {
                            ToastNotification.showSuccess(this, "Client modifié avec succès !");
                            annulerEdition();
                            loadClients();
                        } else {
                            ToastNotification.showError(this, "Aucune modification effectuée");
                        }
                    } catch (IllegalArgumentException e) {
                        ToastNotification.showError(this, e.getMessage());
                    } catch (RuntimeException e) {
                        ErrorHandler.showDatabaseError(this, "modification du client", e);
                    }
                }
            } else {
                // Mode ajout
                Client client = new Client();
                client.setNom(nom);
                client.setTelephone(telephone);
                
                try {
                    Long id = clientDAO.save(client);
                    ToastNotification.showSuccess(this, "Client ajouté avec succès !");
                    clearForm();
                    loadClients();
                } catch (IllegalArgumentException e) {
                    ToastNotification.showError(this, e.getMessage());
                } catch (RuntimeException e) {
                    ErrorHandler.showDatabaseError(this, "ajout du client", e);
                }
            }
        } catch (IllegalArgumentException e) {
            ToastNotification.showError(this, e.getMessage());
        } catch (Exception e) {
            ErrorHandler.showError(this, "Erreur inattendue lors de l'ajout du client", e);
        }
    }
    
    private void modifierClient() {
        int selectedRow = tableClients.getSelectedRow();
        if (selectedRow == -1) {
            ToastNotification.showError(this, "Veuillez sélectionner un client à modifier");
            return;
        }
        
        int modelRow = tableClients.convertRowIndexToModel(selectedRow);
        Long id = (Long) tableModel.getValueAt(modelRow, 0);
        
        Client client = clientDAO.findById(id);
        if (client == null) {
            ToastNotification.showError(this, "Client introuvable");
            return;
        }
        
        selectedClientId = client.getId();
        isEditMode = true;
        txtNom.setText(client.getNom() != null ? client.getNom() : "");
        txtTelephone.setText(client.getTelephone() != null ? client.getTelephone() : "");
        
        ToastNotification.showInfo(this, "Mode édition activé. Modifiez les champs puis cliquez sur 'Ajouter' pour sauvegarder.");
    }
    
    private void supprimerClient() {
        int selectedRow = tableClients.getSelectedRow();
        if (selectedRow == -1) {
            ToastNotification.showError(this, "Veuillez sélectionner un client à supprimer");
            return;
        }
        
        // Convertir l'index de la vue vers le modèle (important si un filtre est actif)
        int modelRow = tableClients.convertRowIndexToModel(selectedRow);
        
        // Vérifier que la ligne est valide
        if (modelRow < 0 || modelRow >= tableModel.getRowCount()) {
            ToastNotification.showError(this, "Ligne invalide sélectionnée");
            return;
        }
        
        // Récupérer l'ID et le nom
        Object idObj = tableModel.getValueAt(modelRow, 0);
        Object nomObj = tableModel.getValueAt(modelRow, 1);
        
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
        
        String nom = nomObj != null ? nomObj.toString() : "ID " + id;
        
        // Confirmation avec l'ID affiché pour plus de sécurité
        int option = JOptionPane.showConfirmDialog(
            this,
            "Êtes-vous sûr de vouloir supprimer le client :\n" +
            "ID: " + id + "\n" +
            "Nom: " + nom + "\n\n" +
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
            
            boolean success = clientDAO.delete(id);
            if (success) {
                ToastNotification.showSuccess(this, "Client supprimé avec succès !");
                clearForm();
                loadClients();
            } else {
                ToastNotification.showError(this, "Erreur lors de la suppression du client");
            }
        }
    }
    
    private void annulerEdition() {
        isEditMode = false;
        selectedClientId = null;
        clearForm();
        ToastNotification.showInfo(this, "Édition annulée");
    }
    
    /**
     * Charge tous les clients dans la table
     */
    private void loadClients() {
        tableModel.setRowCount(0);
        List<Client> clients = clientDAO.findAll();
        for (Client client : clients) {
            Object[] row = {
                client.getId(),
                client.getNom(),
                client.getTelephone()
            };
            tableModel.addRow(row);
        }
    }
    
    /**
     * Vide le formulaire
     */
    private void clearForm() {
        isEditMode = false;
        selectedClientId = null;
        txtNom.setText("");
        txtTelephone.setText("");
        txtNom.setPlaceholder("Ex: Dupont");
        txtTelephone.setPlaceholder("Ex: 0123456789");
        tableClients.clearSelection();
    }
}

