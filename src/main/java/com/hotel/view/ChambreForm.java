package com.hotel.view;

import com.hotel.dao.ChambreDAO;
import com.hotel.entity.Chambre;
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
 * Formulaire pour gérer les chambres
 */
public class ChambreForm extends JFrame {
    
    private PlaceholderTextField txtNumero;
    private PlaceholderTextField txtType;
    private PlaceholderTextField txtPrix;
    private JCheckBox chkDisponible;
    private JTable tableChambres;
    private DefaultTableModel tableModel;
    private ChambreDAO chambreDAO;
    private JTextField searchField;
    private Long selectedChambreId = null;
    private boolean isEditMode = false;
    
    public ChambreForm() {
        chambreDAO = new ChambreDAO();
        initializeComponents();
        setupLayout();
        setupListeners();
        loadChambres();
    }
    
    // Couleurs modernes
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color SECONDARY_COLOR = new Color(46, 204, 113);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color PANEL_COLOR = Color.WHITE;
    private static final Color TEXT_COLOR = new Color(44, 62, 80);
    
    /**
     * Initialise les composants de l'interface
     */
    private void initializeComponents() {
        setTitle("🛏️ Gestion des Chambres");
        setSize(900, 650);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        // Champs de texte avec placeholders - S'assurer qu'ils sont éditables et de bonne taille
        txtNumero = new PlaceholderTextField();
        txtNumero.setPlaceholder("Ex: 101");
        txtNumero.setEditable(true);
        txtNumero.setEnabled(true);
        txtNumero.setPreferredSize(new Dimension(400, 40)); // Agrandi pour meilleure saisie
        txtNumero.setFont(new Font("Segoe UI", Font.PLAIN, 15)); // Police plus grande
        
        txtType = new PlaceholderTextField();
        txtType.setPlaceholder("Ex: Simple, Double, Suite");
        txtType.setEditable(true);
        txtType.setEnabled(true);
        txtType.setPreferredSize(new Dimension(400, 40)); // Agrandi pour meilleure saisie
        txtType.setFont(new Font("Segoe UI", Font.PLAIN, 15)); // Police plus grande
        
        txtPrix = new PlaceholderTextField();
        txtPrix.setPlaceholder("Ex: 50.00");
        txtPrix.setEditable(true);
        txtPrix.setEnabled(true);
        txtPrix.setPreferredSize(new Dimension(400, 40)); // Agrandi pour meilleure saisie
        txtPrix.setFont(new Font("Segoe UI", Font.PLAIN, 15)); // Police plus grande
        
        chkDisponible = new JCheckBox("Disponible", true);
        chkDisponible.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        // Table pour afficher les chambres
        String[] columnNames = {"ID", "Numéro", "Type", "Prix", "Disponible"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableChambres = new JTable(tableModel);
        TableUtils.styleTable(tableChambres);
        
        // Champ de recherche
        searchField = TableUtils.createSearchField(tableChambres, tableModel);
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
                BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                "➕ Nouvelle Chambre",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14)
            ),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12); // Espacement augmenté
        gbc.anchor = GridBagConstraints.WEST;
        
        // Labels stylisés
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(createStyledLabel("Numéro:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL; // Permet au champ de s'étendre
        gbc.weightx = 1.0; // Prend tout l'espace disponible
        gbc.ipadx = 10; // Padding horizontal interne
        gbc.ipady = 5; // Padding vertical interne
        formPanel.add(txtNumero, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.ipadx = 0;
        gbc.ipady = 0;
        formPanel.add(createStyledLabel("Type:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.ipadx = 10;
        gbc.ipady = 5;
        formPanel.add(txtType, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.ipadx = 0;
        gbc.ipady = 0;
        formPanel.add(createStyledLabel("Prix:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.ipadx = 10;
        gbc.ipady = 5;
        formPanel.add(txtPrix, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        formPanel.add(chkDisponible, gbc);
        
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
        menuItemCSV.addActionListener(e -> ExportUtil.exportToCSV(tableChambres, "chambres", this));
        menuItemPDF.addActionListener(e -> ExportUtil.exportToPDF(tableChambres, "chambres", "Liste des Chambres", this));
        
        buttonPanel.add(btnAjouter);
        buttonPanel.add(btnModifier);
        buttonPanel.add(btnSupprimer);
        buttonPanel.add(btnAnnuler);
        buttonPanel.add(btnRafraichir);
        buttonPanel.add(btnExporter);
        
        gbc.gridy = 4;
        formPanel.add(buttonPanel, gbc);
        
        // Panel de la table avec style moderne
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(PANEL_COLOR);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                "📋 Liste des Chambres",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14)
            ),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        // Ajouter le champ de recherche
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.add(searchField, BorderLayout.CENTER);
        tablePanel.add(searchPanel, BorderLayout.NORTH);
        
        JScrollPane scrollPane = new JScrollPane(tableChambres);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        // Layout principal
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, formPanel, tablePanel);
        splitPane.setDividerLocation(220);
        splitPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(splitPane, BorderLayout.CENTER);
        
        // Écouteurs
        btnAjouter.addActionListener(e -> ajouterChambre());
        btnModifier.addActionListener(e -> modifierChambre());
        btnSupprimer.addActionListener(e -> supprimerChambre());
        btnAnnuler.addActionListener(e -> annulerEdition());
        btnRafraichir.addActionListener(e -> loadChambres());
        
        // Double-clic sur la table pour modifier
        tableChambres.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    modifierChambre();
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
     * Ajoute une nouvelle chambre
     */
    private void ajouterChambre() {
        if (isEditMode) {
            ToastNotification.showInfo(this, "Veuillez annuler l'édition en cours ou sauvegarder les modifications");
            return;
        }
        
        try {
            String numero = txtNumero.getRealText().trim();
            String type = txtType.getRealText().trim();
            String prixText = txtPrix.getRealText().trim();
            
            if (numero.isEmpty() || type.isEmpty() || prixText.isEmpty()) {
                ToastNotification.showError(this, "Veuillez remplir tous les champs");
                return;
            }
            
            Double prix = Double.parseDouble(prixText);
            if (prix <= 0) {
                ToastNotification.showError(this, "Le prix doit être supérieur à 0");
                return;
            }
            
            Boolean disponible = chkDisponible.isSelected();
            
            if (isEditMode && selectedChambreId != null) {
                // Mode modification
                Chambre chambre = chambreDAO.findById(selectedChambreId);
                if (chambre != null) {
                    chambre.setNumero(numero);
                    chambre.setType(type);
                    chambre.setPrix(prix);
                    chambre.setDisponible(disponible);
                    
                    try {
                        if (chambreDAO.update(chambre)) {
                            ToastNotification.showSuccess(this, "Chambre modifiée avec succès !");
                            annulerEdition();
                            loadChambres();
                        } else {
                            ToastNotification.showError(this, "Aucune modification effectuée");
                        }
                    } catch (IllegalArgumentException e) {
                        ToastNotification.showError(this, e.getMessage());
                    } catch (RuntimeException e) {
                        ErrorHandler.showDatabaseError(this, "modification de la chambre", e);
                    }
                }
            } else {
                // Mode ajout
                Chambre chambre = new Chambre(numero, type, prix);
                chambre.setDisponible(disponible);
                
                try {
                    Long id = chambreDAO.save(chambre);
                    ToastNotification.showSuccess(this, "Chambre ajoutée avec succès !");
                    clearForm();
                    loadChambres();
                } catch (IllegalArgumentException e) {
                    ToastNotification.showError(this, e.getMessage());
                } catch (RuntimeException e) {
                    if (e.getMessage() != null && e.getMessage().contains("existe déjà")) {
                        ToastNotification.showError(this, "Une chambre avec ce numéro existe déjà !");
                    } else {
                        ErrorHandler.showDatabaseError(this, "ajout de la chambre", e);
                    }
                }
            }
        } catch (NumberFormatException e) {
            ToastNotification.showError(this, "Le prix doit être un nombre valide (ex: 50.00)");
        } catch (IllegalArgumentException e) {
            ToastNotification.showError(this, e.getMessage());
        } catch (Exception e) {
            ErrorHandler.showError(this, "Erreur inattendue lors de l'ajout de la chambre", e);
        }
    }
    
    private void modifierChambre() {
        int selectedRow = tableChambres.getSelectedRow();
        if (selectedRow == -1) {
            ToastNotification.showError(this, "Veuillez sélectionner une chambre à modifier");
            return;
        }
        
        // Récupérer l'ID depuis la table (en tenant compte du filtre)
        int modelRow = tableChambres.convertRowIndexToModel(selectedRow);
        Long id = (Long) tableModel.getValueAt(modelRow, 0);
        
        Chambre chambre = chambreDAO.findById(id);
        if (chambre == null) {
            ToastNotification.showError(this, "Chambre introuvable");
            return;
        }
        
        // Remplir le formulaire
        selectedChambreId = chambre.getId();
        isEditMode = true;
        txtNumero.setText(chambre.getNumero() != null ? chambre.getNumero() : "");
        txtType.setText(chambre.getType() != null ? chambre.getType() : "");
        txtPrix.setText(chambre.getPrix() != null ? String.format("%.2f", chambre.getPrix()) : "");
        chkDisponible.setSelected(chambre.getDisponible() != null ? chambre.getDisponible() : true);
        
        ToastNotification.showInfo(this, "Mode édition activé. Modifiez les champs puis cliquez sur 'Ajouter' pour sauvegarder.");
    }
    
    private void supprimerChambre() {
        int selectedRow = tableChambres.getSelectedRow();
        if (selectedRow == -1) {
            ToastNotification.showError(this, "Veuillez sélectionner une chambre à supprimer");
            return;
        }
        
        // Convertir l'index de la vue vers le modèle (important si un filtre est actif)
        int modelRow = tableChambres.convertRowIndexToModel(selectedRow);
        
        // Vérifier que la ligne est valide
        if (modelRow < 0 || modelRow >= tableModel.getRowCount()) {
            ToastNotification.showError(this, "Ligne invalide sélectionnée");
            return;
        }
        
        // Récupérer l'ID et le numéro
        Object idObj = tableModel.getValueAt(modelRow, 0);
        Object numeroObj = tableModel.getValueAt(modelRow, 1);
        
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
        
        String numero = numeroObj != null ? numeroObj.toString() : "ID " + id;
        
        // Confirmation avec l'ID affiché pour plus de sécurité
        int option = JOptionPane.showConfirmDialog(
            this,
            "Êtes-vous sûr de vouloir supprimer la chambre :\n" +
            "ID: " + id + "\n" +
            "Numéro: " + numero + "\n\n" +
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
            
            boolean success = chambreDAO.delete(id);
            if (success) {
                ToastNotification.showSuccess(this, "Chambre supprimée avec succès !");
                clearForm();
                loadChambres();
            } else {
                ToastNotification.showError(this, "Erreur lors de la suppression de la chambre");
            }
        }
    }
    
    private void annulerEdition() {
        isEditMode = false;
        selectedChambreId = null;
        clearForm();
        ToastNotification.showInfo(this, "Édition annulée");
    }
    
    /**
     * Charge toutes les chambres dans la table
     */
    private void loadChambres() {
        tableModel.setRowCount(0);
        List<Chambre> chambres = chambreDAO.findAll();
        for (Chambre chambre : chambres) {
            Object[] row = {
                chambre.getId(),
                chambre.getNumero(),
                chambre.getType(),
                chambre.getPrix() != null ? String.format("%.2f", chambre.getPrix()) + " €" : "N/A",
                chambre.getDisponible() != null && chambre.getDisponible() ? "Oui" : "Non"
            };
            tableModel.addRow(row);
        }
    }
    
    /**
     * Vide le formulaire
     */
    private void clearForm() {
        isEditMode = false;
        selectedChambreId = null;
        txtNumero.setText("");
        txtType.setText("");
        txtPrix.setText("");
        chkDisponible.setSelected(true);
        txtNumero.setPlaceholder("Ex: 101");
        txtType.setPlaceholder("Ex: Simple, Double, Suite");
        txtPrix.setPlaceholder("Ex: 50.00");
        tableChambres.clearSelection();
    }
}

