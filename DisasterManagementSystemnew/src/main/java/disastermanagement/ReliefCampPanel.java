package com.disastermanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReliefCampPanel extends BackgroundPanel {

    private final DefaultTableModel tableModel;
    private final JTable campTable;
    private final JTextField nameField = new JTextField(15);
    private final JTextField locationField = new JTextField(15);
    private final JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(100, 1, 10000, 10));
    private final JSpinner occupancySpinner = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 5));
    private final JTextField contactPersonField = new JTextField(15);
    private final JTextField contactPhoneField = new JTextField(12);
    private final JTextField facilitiesField = new JTextField(20);

    public ReliefCampPanel() {
        super(new BorderLayout(15, 15), "/camp_bg.jpg", 128); // 50% image visibility (128/255 overlay)
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top Form Panel
        JPanel formContainer = new JPanel(new BorderLayout(10, 10));
        formContainer.setOpaque(false);
        formContainer.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(40, 90, 150), 1),
                "Register / Update Relief Camp",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 13),
                new Color(20, 50, 90)
        ));

        JPanel formGrid = new JPanel(new GridLayout(4, 4, 10, 8));
        formGrid.setOpaque(false);
        formGrid.add(new JLabel("Camp Name:"));
        formGrid.add(nameField);
        formGrid.add(new JLabel("Location:"));
        formGrid.add(locationField);

        formGrid.add(new JLabel("Total Capacity:"));
        formGrid.add(capacitySpinner);
        formGrid.add(new JLabel("Current Occupancy:"));
        formGrid.add(occupancySpinner);

        formGrid.add(new JLabel("Contact Person:"));
        formGrid.add(contactPersonField);
        formGrid.add(new JLabel("Contact Phone:"));
        formGrid.add(contactPhoneField);

        formGrid.add(new JLabel("Facilities (e.g. Food, Water, Meds):"));
        formGrid.add(facilitiesField);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonRow.setOpaque(false);
        JButton addCampBtn = new JButton("Register Camp");
        JButton updateOccupancyBtn = new JButton("Update Occupancy for Selected");
        JButton refreshBtn = new JButton("Refresh Camps");
        JButton deleteBtn = new JButton("Delete Camp");

        buttonRow.add(addCampBtn);
        buttonRow.add(updateOccupancyBtn);
        buttonRow.add(refreshBtn);
        buttonRow.add(deleteBtn);

        formContainer.add(formGrid, BorderLayout.CENTER);
        formContainer.add(buttonRow, BorderLayout.SOUTH);
        add(formContainer, BorderLayout.NORTH);

        // Center Table Panel
        tableModel = new DefaultTableModel(new String[]{
                "Camp ID", "Camp Name", "Location", "Capacity", "Occupancy", "Occupancy %", "Status", "Contact", "Facilities"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        campTable = new JTable(tableModel);
        campTable.setRowHeight(25);
        campTable.setBackground(new Color(255, 255, 255, 230));
        campTable.getColumnModel().getColumn(5).setCellRenderer(new OccupancyRenderer());
        campTable.getColumnModel().getColumn(6).setCellRenderer(new OccupancyRenderer());

        JScrollPane scrollPane = new JScrollPane(campTable);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        add(scrollPane, BorderLayout.CENTER);

        // Listeners
        addCampBtn.addActionListener(e -> registerCamp());
        updateOccupancyBtn.addActionListener(e -> updateSelectedOccupancy());
        refreshBtn.addActionListener(e -> loadCamps());
        deleteBtn.addActionListener(e -> deleteSelectedCamp());

        loadCamps();
    }

    public void loadCamps() {
        tableModel.setRowCount(0);
        String sql = "SELECT * FROM relief_camps ORDER BY camp_id ASC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("camp_id");
                String name = rs.getString("camp_name");
                String loc = rs.getString("location");
                int cap = rs.getInt("total_capacity");
                int occ = rs.getInt("current_occupancy");
                double pct = cap > 0 ? ((double) occ / cap) * 100 : 0.0;
                String status = pct >= 100 ? "FULL" : (pct >= 80 ? "NEAR CAPACITY" : "AVAILABLE");
                String contact = rs.getString("contact_person") + " (" + rs.getString("contact_phone") + ")";
                String fac = rs.getString("facilities");

                tableModel.addRow(new Object[]{
                        id, name, loc, cap, occ, String.format("%.1f%%", pct), status, contact, fac
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading camps: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registerCamp() {
        String name = nameField.getText().trim();
        String loc = locationField.getText().trim();
        int cap = (int) capacitySpinner.getValue();
        int occ = (int) occupancySpinner.getValue();
        String person = contactPersonField.getText().trim();
        String phone = contactPhoneField.getText().trim();
        String facilities = facilitiesField.getText().trim();

        if (name.isEmpty() || loc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Camp Name and Location.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "INSERT INTO relief_camps (camp_name, location, total_capacity, current_occupancy, contact_person, contact_phone, facilities) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, loc);
            ps.setInt(3, cap);
            ps.setInt(4, occ);
            ps.setString(5, person);
            ps.setString(6, phone);
            ps.setString(7, facilities);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Relief Camp registered successfully!");
            nameField.setText("");
            locationField.setText("");
            contactPersonField.setText("");
            contactPhoneField.setText("");
            facilitiesField.setText("");
            loadCamps();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateSelectedOccupancy() {
        int row = campTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a relief camp from the table first.", "Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int campId = (int) tableModel.getValueAt(row, 0);
        String campName = (String) tableModel.getValueAt(row, 1);
        int currentOcc = (int) tableModel.getValueAt(row, 4);
        int capacity = (int) tableModel.getValueAt(row, 3);

        String input = JOptionPane.showInputDialog(this,
                "Enter updated occupancy for " + campName + " (Max Capacity: " + capacity + "):",
                currentOcc);
        if (input == null) return;

        try {
            int newOcc = Integer.parseInt(input.trim());
            if (newOcc < 0) throw new NumberFormatException();

            String sql = "UPDATE relief_camps SET current_occupancy = ? WHERE camp_id = ?";
            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, newOcc);
                ps.setInt(2, campId);
                ps.executeUpdate();
                loadCamps();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid positive integer.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedCamp() {
        int row = campTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a camp to delete.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int campId = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this relief camp?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM relief_camps WHERE camp_id = ?")) {
            ps.setInt(1, campId);
            ps.executeUpdate();
            loadCamps();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Color cell renderer for occupancy warning
    static class OccupancyRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            String val = String.valueOf(value);
            if (val.contains("FULL")) {
                c.setForeground(new Color(180, 0, 0));
                c.setFont(c.getFont().deriveFont(Font.BOLD));
            } else if (val.contains("NEAR CAPACITY")) {
                c.setForeground(new Color(200, 110, 0));
                c.setFont(c.getFont().deriveFont(Font.BOLD));
            } else {
                c.setForeground(new Color(0, 120, 0));
            }
            if (isSelected) {
                c.setForeground(Color.WHITE);
            }
            return c;
        }
    }
}
