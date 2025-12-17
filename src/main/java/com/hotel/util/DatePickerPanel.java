package com.hotel.util;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Panneau de sélection de date simple et moderne
 */
public class DatePickerPanel extends JPanel {
    private JSpinner daySpinner;
    private JSpinner monthSpinner;
    private JSpinner yearSpinner;
    private DateTimeFormatter formatter;
    
    public DatePickerPanel() {
        this.formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        initializeComponents();
    }
    
    private void initializeComponents() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
        
        LocalDate today = LocalDate.now();
        
        // Jour (1-31)
        SpinnerNumberModel dayModel = new SpinnerNumberModel(today.getDayOfMonth(), 1, 31, 1);
        daySpinner = new JSpinner(dayModel);
        daySpinner.setPreferredSize(new Dimension(60, 30));
        daySpinner.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Mois (1-12)
        SpinnerNumberModel monthModel = new SpinnerNumberModel(today.getMonthValue(), 1, 12, 1);
        monthSpinner = new JSpinner(monthModel);
        monthSpinner.setPreferredSize(new Dimension(60, 30));
        monthSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Année
        SpinnerNumberModel yearModel = new SpinnerNumberModel(today.getYear(), 2020, 2100, 1);
        yearSpinner = new JSpinner(yearModel);
        yearSpinner.setPreferredSize(new Dimension(80, 30));
        yearSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        add(new JLabel("Jour:"));
        add(daySpinner);
        add(new JLabel("Mois:"));
        add(monthSpinner);
        add(new JLabel("Année:"));
        add(yearSpinner);
        
        // Mettre à jour les jours max selon le mois
        monthSpinner.addChangeListener(e -> updateMaxDays());
    }
    
    private void updateMaxDays() {
        int month = (Integer) monthSpinner.getValue();
        int year = (Integer) yearSpinner.getValue();
        int maxDays = LocalDate.of(year, month, 1).lengthOfMonth();
        
        SpinnerNumberModel dayModel = (SpinnerNumberModel) daySpinner.getModel();
        int currentDay = (Integer) daySpinner.getValue();
        dayModel.setMaximum(maxDays);
        if (currentDay > maxDays) {
            daySpinner.setValue(maxDays);
        }
    }
    
    public LocalDate getDate() {
        try {
            int day = (Integer) daySpinner.getValue();
            int month = (Integer) monthSpinner.getValue();
            int year = (Integer) yearSpinner.getValue();
            return LocalDate.of(year, month, day);
        } catch (Exception e) {
            return LocalDate.now();
        }
    }
    
    public void setDate(LocalDate date) {
        if (date != null) {
            daySpinner.setValue(date.getDayOfMonth());
            monthSpinner.setValue(date.getMonthValue());
            yearSpinner.setValue(date.getYear());
        }
    }
    
    public String getDateAsString() {
        return getDate().format(formatter);
    }
}

