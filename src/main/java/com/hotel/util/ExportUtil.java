package com.hotel.util;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Utilitaire pour exporter les données en CSV et PDF
 */
public class ExportUtil {
    
    /**
     * Exporte une table en CSV
     * @param table La table à exporter
     * @param fileName Le nom du fichier (sans extension)
     * @param parent Le composant parent pour les dialogues
     * @return true si l'export a réussi, false sinon
     */
    public static boolean exportToCSV(JTable table, String fileName, java.awt.Component parent) {
        try {
            // Ouvrir un dialogue pour choisir l'emplacement
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Exporter en CSV");
            fileChooser.setSelectedFile(new java.io.File(fileName + "_" + getTimestamp() + ".csv"));
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichiers CSV (*.csv)", "csv"));
            
            int userSelection = fileChooser.showSaveDialog(parent);
            if (userSelection != JFileChooser.APPROVE_OPTION) {
                return false; // Utilisateur a annulé
            }
            
            java.io.File file = fileChooser.getSelectedFile();
            String filePath = file.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".csv")) {
                filePath += ".csv";
            }
            
            // Obtenir le modèle de la table
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            
            // Créer le fichier CSV
            try (PrintWriter writer = new PrintWriter(new FileWriter(filePath, false), true)) {
                // Écrire les en-têtes
                int columnCount = model.getColumnCount();
                for (int i = 0; i < columnCount; i++) {
                    writer.print(model.getColumnName(i));
                    if (i < columnCount - 1) {
                        writer.print(",");
                    }
                }
                writer.println();
                
                // Écrire les données
                int rowCount = model.getRowCount();
                for (int i = 0; i < rowCount; i++) {
                    for (int j = 0; j < columnCount; j++) {
                        Object value = model.getValueAt(i, j);
                        String cellValue = (value != null) ? value.toString() : "";
                        // Échapper les virgules et guillemets dans les valeurs
                        if (cellValue.contains(",") || cellValue.contains("\"") || cellValue.contains("\n")) {
                            cellValue = "\"" + cellValue.replace("\"", "\"\"") + "\"";
                        }
                        writer.print(cellValue);
                        if (j < columnCount - 1) {
                            writer.print(",");
                        }
                    }
                    writer.println();
                }
            }
            
            ToastNotification.showSuccess(parent, "Export CSV réussi !\nFichier : " + filePath);
            return true;
            
        } catch (IOException e) {
            ErrorHandler.showError(parent, "Erreur lors de l'export CSV", e);
            return false;
        }
    }
    
    /**
     * Exporte une table en PDF (format HTML bien formaté, peut être imprimé en PDF depuis le navigateur)
     * @param table La table à exporter
     * @param fileName Le nom du fichier (sans extension)
     * @param title Le titre du document
     * @param parent Le composant parent pour les dialogues
     * @return true si l'export a réussi, false sinon
     */
    public static boolean exportToPDF(JTable table, String fileName, String title, java.awt.Component parent) {
        try {
            // Ouvrir un dialogue pour choisir l'emplacement
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Exporter en PDF");
            fileChooser.setSelectedFile(new java.io.File(fileName + "_" + getTimestamp() + ".html"));
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichiers HTML/PDF (*.html)", "html"));
            
            int userSelection = fileChooser.showSaveDialog(parent);
            if (userSelection != JFileChooser.APPROVE_OPTION) {
                return false; // Utilisateur a annulé
            }
            
            java.io.File file = fileChooser.getSelectedFile();
            String filePath = file.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".html") && !filePath.toLowerCase().endsWith(".pdf")) {
                filePath += ".html";
            }
            
            // Obtenir le modèle de la table
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            
            // Créer le fichier HTML bien formaté (peut être converti en PDF depuis le navigateur)
            createPDFViaHTML(filePath, table, model, title);
            
            // Ouvrir le fichier dans le navigateur par défaut
            try {
                java.awt.Desktop.getDesktop().open(new java.io.File(filePath));
            } catch (Exception e) {
                // Si l'ouverture automatique échoue, juste informer l'utilisateur
            }
            
            String message = "Export PDF réussi !\nFichier : " + filePath;
            message += "\n\nLe fichier HTML a été créé et ouvert dans votre navigateur.";
            message += "\nPour créer un PDF : Appuyez sur Ctrl+P et choisissez 'Enregistrer en PDF'.";
            ToastNotification.showSuccess(parent, message);
            return true;
            
        } catch (Exception e) {
            ErrorHandler.showError(parent, "Erreur lors de l'export PDF", e);
            return false;
        }
    }
    
    /**
     * Crée un fichier HTML bien formaté pour impression PDF
     */
    private static void createPDFViaHTML(String filePath, JTable table, DefaultTableModel model, String title) 
            throws IOException {
        // S'assurer que le fichier a l'extension .html
        if (filePath.toLowerCase().endsWith(".pdf")) {
            filePath = filePath.substring(0, filePath.length() - 4) + ".html";
        }
        if (!filePath.toLowerCase().endsWith(".html")) {
            filePath += ".html";
        }
        
        // Créer le fichier HTML bien formaté
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath, false), true)) {
            writer.println("<!DOCTYPE html>");
            writer.println("<html>");
            writer.println("<head>");
            writer.println("<meta charset='UTF-8'>");
            writer.println("<title>" + title + "</title>");
            writer.println("<style>");
            writer.println("@page { size: A4 landscape; margin: 1cm; }");
            writer.println("body { font-family: Arial, sans-serif; margin: 20px; }");
            writer.println("h1 { color: #3498db; margin-bottom: 10px; }");
            writer.println("table { border-collapse: collapse; width: 100%; margin-top: 20px; font-size: 11px; }");
            writer.println("th { background-color: #3498db; color: white; padding: 10px; text-align: left; font-weight: bold; }");
            writer.println("td { border: 1px solid #ddd; padding: 8px; }");
            writer.println("tr:nth-child(even) { background-color: #f2f2f2; }");
            writer.println("tr:hover { background-color: #e8f4f8; }");
            writer.println(".footer { margin-top: 30px; font-size: 11px; color: #666; }");
            writer.println("@media print { ");
            writer.println("  body { margin: 0; }");
            writer.println("  table { page-break-inside: auto; }");
            writer.println("  tr { page-break-inside: avoid; page-break-after: auto; }");
            writer.println("}");
            writer.println("</style>");
            writer.println("</head>");
            writer.println("<body>");
            writer.println("<h1>" + escapeHtml(title) + "</h1>");
            writer.println("<p><strong>Date d'export :</strong> " + new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()) + "</p>");
            writer.println("<table>");
            
            // En-têtes
            writer.println("<thead>");
            writer.println("<tr>");
            int columnCount = model.getColumnCount();
            for (int i = 0; i < columnCount; i++) {
                writer.println("<th>" + escapeHtml(model.getColumnName(i)) + "</th>");
            }
            writer.println("</tr>");
            writer.println("</thead>");
            
            // Données
            writer.println("<tbody>");
            int rowCount = model.getRowCount();
            for (int i = 0; i < rowCount; i++) {
                writer.println("<tr>");
                for (int j = 0; j < columnCount; j++) {
                    Object value = model.getValueAt(i, j);
                    String cellValue = (value != null) ? value.toString() : "";
                    writer.println("<td>" + escapeHtml(cellValue) + "</td>");
                }
                writer.println("</tr>");
            }
            writer.println("</tbody>");
            writer.println("</table>");
            
            writer.println("<div class='footer'>");
            writer.println("<p><strong>Total d'éléments :</strong> " + rowCount + "</p>");
            writer.println("<p>Généré par : Système de Gestion Hôtel</p>");
            writer.println("</div>");
            
            writer.println("</body>");
            writer.println("</html>");
        }
    }
    
    /**
     * Échappe les caractères HTML spéciaux
     */
    private static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
    
    /**
     * Génère un timestamp pour les noms de fichiers
     */
    private static String getTimestamp() {
        return new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
    }
}
