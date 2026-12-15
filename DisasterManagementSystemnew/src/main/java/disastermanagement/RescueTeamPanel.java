package com.disastermanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class RescueTeamPanel extends BackgroundPanel {

    private final DefaultTableModel tableModel;
    private final JTable teamTable;
    private final JTextField teamNameField = new JTextField(15);
    private final JTextField leaderField = new JTextField(15);
    private final JTextField contactField = new JTextField(12);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Boat Rescue", "Medical Unit", "Ground Rescue"});
    private final JComboBox<String> availabilityBox = new JComboBox<>(new String[]{"Available", "Busy"});

    public RescueTeamPanel() {
        super(new BorderLayout(15, 15), "/team_bg.jpg", 128); // 50% image visibility (128/255 overlay)
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form
        JPanel formContainer = new JPanel(new BorderLayout(10, 10));
        formContainer.setOpaque(false);
        formContainer.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(40, 90, 150), 1),
                "Register / Coordinate Rescue Teams (Boat, Medical, Ground)",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 13),
                new Color(20, 50, 90)
        ));

        JPanel formGrid = new JPanel(new GridLayout(3, 4, 10, 8));
        formGrid.setOpaque(false);
        formGrid.add(new JLabel("Team Name:"));
        formGrid.add(teamNameField);
        formGrid.add(new JLabel("Team Type:"));
        formGrid.add(typeBox);

        formGrid.add(new JLabel("Team Leader:"));
        formGrid.add(leaderField);
        formGrid.add(new JLabel("Contact Number:"));
        formGrid.add(contactField);

        formGrid.add(new JLabel("Initial Availability:"));
        formGrid.add(availabilityBox);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        JButton addBtn = new JButton("Add Rescue Team");
        JButton toggleStatusBtn = new JButton("Toggle Available / Busy");
        JButton refreshBtn = new JButton("Refresh Teams");
        JButton deleteBtn = new JButton("Delete Team");

        btnRow.add(addBtn);
        btnRow.add(toggleStatusBtn);
        btnRow.add(refreshBtn);
        btnRow.add(deleteBtn);

        formContainer.add(formGrid, BorderLayout.CENTER);
        formContainer.add(btnRow, BorderLayout.SOUTH);
        add(formContainer, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[]{
                "Team ID", "Team Name", "Team Type", "Team Leader", "Contact Number", "Availability"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        teamTable = new JTable(tableModel);
        teamTable.setRowHeight(25);
        teamTable.setBackground(new Color(255, 255, 255, 230));
        teamTable.getColumnModel().getColumn(5).setCellRenderer(new AvailabilityRenderer());

        JScrollPane scrollPane = new JScrollPane(teamTable);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        add(scrollPane, BorderLayout.CENTER);

        // Events
        addBtn.addActionListener(e -> addTeam());
        toggleStatusBtn.addActionListener(e -> toggleAvailability());
        refreshBtn.addActionListener(e -> loadTeams());
        deleteBtn.addActionListener(e -> deleteTeam());

        loadTeams();
    }

    public void loadTeams() {
        tableModel.setRowCount(0);
        String sql = "SELECT team_id, team_name, COALESCE(team_type, 'Ground Rescue') AS team_type, team_leader, contact_number, availability FROM rescue_teams ORDER BY team_id ASC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("team_id"),
                        rs.getString("team_name"),
                        rs.getString("team_type"),
                        rs.getString("team_leader"),
                        rs.getString("contact_number"),
                        rs.getString("availability")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading teams: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addTeam() {
        String name = teamNameField.getText().trim();
        String leader = leaderField.getText().trim();
        String contact = contactField.getText().trim();
        String type = (String) typeBox.getSelectedItem();
        String avail = (String) availabilityBox.getSelectedItem();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter team name.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "INSERT INTO rescue_teams (team_name, team_leader, contact_number, availability, team_type) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, leader);
            ps.setString(3, contact);
            ps.setString(4, avail);
            ps.setString(5, type);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Team registered successfully!");
            teamNameField.setText("");
            leaderField.setText("");
            contactField.setText("");
            loadTeams();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void toggleAvailability() {
        int row = teamTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a team from the table first.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int teamId = (int) tableModel.getValueAt(row, 0);
        String currentStatus = (String) tableModel.getValueAt(row, 5);
        String nextStatus = "Available".equalsIgnoreCase(currentStatus) ? "Busy" : "Available";

        String sql = "UPDATE rescue_teams SET availability = ? WHERE team_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nextStatus);
            ps.setInt(2, teamId);
            ps.executeUpdate();
            loadTeams();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteTeam() {
        int row = teamTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a team to delete.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int teamId = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this rescue team?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM rescue_teams WHERE team_id = ?")) {
            ps.setInt(1, teamId);
            ps.executeUpdate();
            loadTeams();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static class AvailabilityRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            String val = String.valueOf(value);
            if ("Available".equalsIgnoreCase(val)) {
                c.setForeground(new Color(0, 140, 20));
                c.setFont(c.getFont().deriveFont(Font.BOLD));
            } else {
                c.setForeground(new Color(200, 30, 30));
                c.setFont(c.getFont().deriveFont(Font.BOLD));
            }
            if (isSelected) {
                c.setForeground(Color.WHITE);
            }
            return c;
        }
    }
}
