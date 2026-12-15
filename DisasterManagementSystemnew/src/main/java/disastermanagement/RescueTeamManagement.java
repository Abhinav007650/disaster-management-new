
package com.disastermanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class RescueTeamManagement extends JFrame {

    private JTextField teamNameField;
    private JTextField leaderField;
    private JTextField contactField;
    private JComboBox<String> availabilityBox;

    private JTable teamTable;
    private DefaultTableModel tableModel;

    public RescueTeamManagement() {
        setTitle("Rescue Team Management");
        setSize(850, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Team Details"));

        teamNameField = new JTextField();
        leaderField = new JTextField();
        contactField = new JTextField();

        availabilityBox = new JComboBox<>(
                new String[]{"Available", "Busy"}
        );

        formPanel.add(new JLabel("Team Name:"));
        formPanel.add(teamNameField);

        formPanel.add(new JLabel("Team Leader:"));
        formPanel.add(leaderField);

        formPanel.add(new JLabel("Contact Number:"));
        formPanel.add(contactField);

        formPanel.add(new JLabel("Availability:"));
        formPanel.add(availabilityBox);

        JButton addButton = new JButton("Add Team");
        JButton refreshButton = new JButton("Refresh");

        formPanel.add(addButton);
        formPanel.add(refreshButton);

        // Table
        tableModel = new DefaultTableModel(
                new String[]{"Team ID", "Team Name", "Team Leader",
                        "Contact Number", "Availability"}, 0
        );

        teamTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(teamTable);

        // Delete button
        JButton deleteButton = new JButton("Delete Selected Team");

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(deleteButton);

        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Button actions
        addButton.addActionListener(e -> addTeam());
        refreshButton.addActionListener(e -> loadTeams());
        deleteButton.addActionListener(e -> deleteTeam());

        loadTeams();
    }

    // Add new rescue team
    private void addTeam() {

        String teamName = teamNameField.getText().trim();
        String leader = leaderField.getText().trim();
        String contact = contactField.getText().trim();
        String availability =
                availabilityBox.getSelectedItem().toString();

        if (teamName.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Please enter team name."
            );
            return;
        }

        String sql = "INSERT INTO rescue_teams " +
                "(team_name, team_leader, contact_number, availability) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, teamName);
            ps.setString(2, leader);
            ps.setString(3, contact);
            ps.setString(4, availability);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this, "Rescue team added successfully!"
            );

            teamNameField.setText("");
            leaderField.setText("");
            contactField.setText("");
            availabilityBox.setSelectedIndex(0);

            loadTeams();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this, "Database Error: " + ex.getMessage()
            );
        }
    }

    // Load teams into table
    private void loadTeams() {

        tableModel.setRowCount(0);

        String sql = "SELECT * FROM rescue_teams ORDER BY team_id";

        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("team_id"),
                        rs.getString("team_name"),
                        rs.getString("team_leader"),
                        rs.getString("contact_number"),
                        rs.getString("availability")
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this, "Database Error: " + ex.getMessage()
            );
        }
    }

    // Delete selected team
    private void deleteTeam() {

        int selectedRow = teamTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a team to delete."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this team?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int modelRow = teamTable.convertRowIndexToModel(selectedRow);
        int teamId = (int) tableModel.getValueAt(modelRow, 0);

        String sql = "DELETE FROM rescue_teams WHERE team_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, teamId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this, "Team deleted successfully!"
            );

            loadTeams();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this, "Database Error: " + ex.getMessage()
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new RescueTeamManagement().setVisible(true)
        );
    }
}
