package com.hotel.util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;

/**
 * JTextField avec support de placeholder (texte d'aide)
 * Le placeholder est uniquement visuel et n'interfère pas avec la saisie
 */
public class PlaceholderTextField extends JTextField {
    private String placeholder = "";
    private Color placeholderColor = new Color(150, 150, 150);
    private Color normalTextColor = new Color(30, 30, 30); // Noir foncé pour visibilité
    private boolean showingPlaceholder = false;

    public PlaceholderTextField() {
        super();
        setForeground(normalTextColor);
        setEditable(true); // S'assurer que le champ est éditable
        setEnabled(true);
        
        addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (showingPlaceholder) {
                    setText("");
                    setForeground(normalTextColor);
                    showingPlaceholder = false;
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (getText().trim().isEmpty() && placeholder != null && !placeholder.isEmpty()) {
                    showingPlaceholder = true;
                    setForeground(placeholderColor);
                    repaint(); // Redessiner pour afficher le placeholder
                } else {
                    showingPlaceholder = false;
                    setForeground(normalTextColor);
                }
            }
        });
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder != null ? placeholder : "";
        if (getText().trim().isEmpty() && !hasFocus()) {
            showingPlaceholder = true;
            repaint();
        }
    }

    public String getPlaceholder() {
        return placeholder;
    }

    @Override
    public void setText(String t) {
        super.setText(t);
        if (t == null || t.trim().isEmpty()) {
            if (placeholder != null && !placeholder.isEmpty() && !hasFocus()) {
                showingPlaceholder = true;
                setForeground(placeholderColor);
            } else {
                showingPlaceholder = false;
                setForeground(normalTextColor);
            }
        } else {
            showingPlaceholder = false;
            setForeground(normalTextColor);
        }
    }

    /**
     * Retourne le texte réel saisi (sans le placeholder)
     */
    public String getRealText() {
        if (showingPlaceholder) {
            return "";
        }
        return getText();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // Afficher le placeholder si le champ est vide et n'a pas le focus
        if (showingPlaceholder && (getText() == null || getText().trim().isEmpty()) && !hasFocus()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(placeholderColor);
            g2.setFont(getFont().deriveFont(Font.ITALIC));
            
            int x = getInsets().left;
            int y = (getHeight() / 2) + (g2.getFontMetrics().getAscent() / 2) - 2;
            
            g2.drawString(placeholder, x, y);
            g2.dispose();
        }
    }
}

