package com.disastermanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class ResourceManagementPanel extends BackgroundPanel {

    private final DefaultTableModel tableModel;
    private final JTable resourceTable;
    private final JComboBox<CampItem> campComboBox = new JComboBox<>();
    private final JTextField itemNameField = new JTextField(15);
    private final JComboBox<String> categoryBox = new JComboBox<>(new String[]{"Water", "Food", "Medicine", "Shelter/Blankets", "Rescue Gear", "Other"});
    private final JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(50, 0, 100000, 10));
    private final JTextField unitField = new JTextField("Packets", 8);
    private final JSpinner thresholdSpinner = new JSpinner(new SpinnerNumberModel(20, 1, 10000, 5));

    static class CampItem {
        final Integer campId;
        final String name;

        CampItem(Integer campId, String name) {
            this.campId = campId;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public ResourceManagementPanel() {
        super(new BorderLayout(15, 15), "/resource_bg.jpg", 128); // 50% image visibility (128/255 overlay)
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form
        JPanel formContainer = new JPanel(new BorderLayout(10, 10));
        formContainer.setOpaque(false);
        formContainer.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(40, 90, 150), 1),
                "Register / Allocate Resources (Food, Water, Medicines, Blankets)",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 13),
                new Color(20, 50, 90)
        ));

        JPanel formGrid = new JPanel(new GridLayout(3, 4, 10, 8));
        formGrid.setOpaque(false);
        formGrid.add(new JLabel("Assigned Camp:"));
        formGrid.add(campComboBox);
        formGrid.add(new JLabel("Item Name:"));
        formGrid.add(itemNameField);

        formGrid.add(new JLabel("Category:"));
        formGrid.add(categoryBox);
        formGrid.add(new JLabel("Quantity:"));
        formGrid.add(quantitySpinner);

        formGrid.add(new JLabel("Unit (e.g. Kits, Packets, Pieces):"));
        formGrid.add(unitField);
        formGrid.add(new JLabel("Low Stock Threshold:"));
        formGrid.add(thresholdSpinner);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        JButton addBtn = new JButton("Add Resource Stock");
        JButton adjustQtyBtn = new JButton("Adjust Selected Stock (+ / -)");
        JButton refreshBtn = new JButton("Refresh Inventory");
        JButton deleteBtn = new JButton("Delete Item");

        btnRow.add(addBtn);
        btnRow.add(adjustQtyBtn);
        btnRow.add(refreshBtn);
        btnRow.add(deleteBtn);

        formContainer.add(formGrid, BorderLayout.CENTER);
        formContainer.add(btnRow, BorderLayout.SOUTH);
        add(formContainer, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[]{
                "Resource ID", "Item Name", "Category", "Quantity", "Unit", "Min Threshold", "Camp Location", "Stock Status", "Last Updated"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        resourceTable = new JTable(tableModel);
        resourceTable.setRowHeight(25);
        resourceTable.setBackground(new Color(255, 255, 255, 230));
        resourceTable.getColumnModel().getColumn(7).setCellRenderer(new StockStatusRenderer());

        JScrollPane scrollPane = new JScrollPane(resourceTable);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        add(scrollPane, BorderLayout.CENTER);

        // Events
        addBtn.addActionListener(e -> addResource());
        adjustQtyBtn.addActionListener(e -> adjustStock());
        refreshBtn.addActionListener(e -> {
            loadCampDropdown();
            loadResources();
        });
        deleteBtn.addActionListener(e -> deleteResource());

        loadCampDropdown();
        loadResources();
    }

    public void loadCampDropdown() {
        campComboBox.removeAllItems();
        campComboBox.addItem(new CampItem(null, "Central Depot / General"));

        String sql = "SELECT camp_id, camp_name FROM relief_camps ORDER BY camp_name ASC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                campComboBox.addItem(new CampItem(rs.getInt("camp_id"), rs.getString("camp_name")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void loadResources() {
        tableModel.setRowCount(0);
        String sql = """
            SELECT r.resource_id, r.item_name, r.category, r.quantity, r.unit, r.min_threshold,
                   COALESCE(c.camp_name, 'Central Depot') AS camp_name, r.last_updated
            FROM resources r
            LEFT JOIN relief_camps c ON r.camp_id = c.camp_id
            ORDER BY r.category ASC, r.item_name ASC
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("resource_id");
                String item = rs.getString("item_name");
                String cat = rs.getString("category");
                int qty = rs.getInt("quantity");
                String unit = rs.getString("unit");
                int thresh = rs.getInt("min_threshold");
                String camp = rs.getString("camp_name");
                Timestamp updated = rs.getTimestamp("last_updated");

                String status;
                if (qty <= 0) {
                    status = "OUT OF STOCK";
                } else if (qty <= thresh) {
                    status = "CRITICAL LOW";
                } else {
                    status = "ADEQUATE";
                }

                tableModel.addRow(new Object[]{
                        id, item, cat, qty, unit, thresh, camp, status, updated
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading resources: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addResource() {
        String item = itemNameField.getText().trim();
        String cat = (String) categoryBox.getSelectedItem();
        int qty = (int) quantitySpinner.getValue();
        String unit = unitField.getText().trim();
        int thresh = (int) thresholdSpinner.getValue();
        CampItem camp = (CampItem) campComboBox.getSelectedItem();

        if (item.isEmpty() || unit.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please provide Item Name and Unit.", "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "INSERT INTO resources (camp_id, item_name, category, quantity, unit, min_threshold) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (camp != null && camp.campId != null) {
                ps.setInt(1, camp.campId);
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, item);
            ps.setString(3, cat);
            ps.setInt(4, qty);
            ps.setString(5, unit);
            ps.setInt(6, thresh);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Resource added successfully!");
            itemNameField.setText("");
            loadResources();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void adjustStock() {
        int row = resourceTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a resource item first.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int resourceId = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        int currentQty = (int) tableModel.getValueAt(row, 3);
        String unit = (String) tableModel.getValueAt(row, 4);

        String input = JOptionPane.showInputDialog(this,
                "Enter quantity change for '" + name + "' (use positive to add, negative to deduct stock):",
                "0");
        if (input == null) return;

        try {
            int delta = Integer.parseInt(input.trim());
            int newTotal = currentQty + delta;
            if (newTotal < 0) {
                JOptionPane.showMessageDialog(this, "Cannot reduce stock below 0. Current available: " + currentQty + " " + unit, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String sql = "UPDATE resources SET quantity = ? WHERE resource_id = ?";
            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, newTotal);
                ps.setInt(2, resourceId);
                ps.executeUpdate();
                loadResources();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid integer (e.g. +50 or -20).", "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteResource() {
        int row = resourceTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a resource item to delete.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int resourceId = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this resource record?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM resources WHERE resource_id = ?")) {
            ps.setInt(1, resourceId);
            ps.executeUpdate();
            loadResources();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static class StockStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            String val = String.valueOf(value);
            if ("OUT OF STOCK".equals(val)) {
                c.setForeground(new Color(200, 0, 0));
                c.setFont(c.getFont().deriveFont(Font.BOLD));
            } else if ("CRITICAL LOW".equals(val)) {
                c.setForeground(new Color(220, 120, 0));
                c.setFont(c.getFont().deriveFont(Font.BOLD));
            } else {
                c.setForeground(new Color(0, 128, 0));
            }
            if (isSelected) {
                c.setForeground(Color.WHITE);
            }
            return c;
        }
    }
}
