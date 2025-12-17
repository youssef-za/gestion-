package com.hotel.util;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import java.awt.*;

/**
 * Classe utilitaire pour styliser et améliorer les JTable
 */
public class TableUtils {
    
    /**
     * Applique un style moderne à une table avec lignes alternées
     * Garantit un texte foncé et visible dans toutes les cellules
     */
    public static void styleTable(JTable table) {
        // Style de base
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(32); // Légèrement augmenté pour meilleure lisibilité
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // FORCER la couleur de texte de la table à noir foncé
        table.setForeground(new Color(20, 20, 20)); // Noir très foncé
        
        // Style de l'en-tête
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setResizingAllowed(true);
        table.getTableHeader().setBackground(new Color(52, 152, 219));
        table.getTableHeader().setForeground(Color.WHITE);
        
        // Renderer personnalisé pour garantir un texte foncé et visible
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                // Couleur de texte TRÈS foncée pour une visibilité maximale
                Color darkTextColor = new Color(15, 15, 15); // Noir presque pur
                
                // Couleurs alternées pour les lignes
                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(new Color(248, 248, 248)); // Gris très clair
                    } else {
                        c.setBackground(Color.WHITE); // Blanc pur
                    }
                    // FORCER le texte en noir foncé pour les lignes non sélectionnées
                    c.setForeground(darkTextColor);
                } else {
                    // Ligne sélectionnée : fond bleu, texte blanc
                    c.setBackground(new Color(52, 152, 219));
                    c.setForeground(Color.WHITE);
                }
                
                // Alignement du texte
                if (value instanceof Number) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
                }
                
                // Police lisible et bien visible
                c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                
                // Forcer l'opacité pour garantir la visibilité
                if (c instanceof JLabel) {
                    ((JLabel) c).setOpaque(true);
                }
                
                return c;
            }
        });
        
        // S'assurer que la table elle-même a un texte foncé
        table.setForeground(new Color(20, 20, 20));
    }
    
    /**
     * Crée un champ de recherche pour filtrer une table
     */
    public static JTextField createSearchField(JTable table, DefaultTableModel model) {
        PlaceholderTextField searchField = new PlaceholderTextField();
        searchField.setPlaceholder("🔍 Rechercher...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            
            private void filter() {
                String text = searchField.getRealText();
                
                if (text == null || text.trim().isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    // Filtrer sur toutes les colonnes disponibles
                    int columnCount = model.getColumnCount();
                    int[] columns = new int[columnCount];
                    for (int i = 0; i < columnCount; i++) {
                        columns[i] = i;
                    }
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text), columns));
                }
            }
        });
        
        return searchField;
    }
}

