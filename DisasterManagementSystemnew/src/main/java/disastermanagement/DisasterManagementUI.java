package com.disastermanagement;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.*;
import java.util.List;

public class DisasterManagementUI extends JFrame {

    private final EmergencyPriorityQueue priorityQueueEngine = new EmergencyPriorityQueue();

    // Tabs
    private JTabbedPane masterTabs;

    // Dashboard metrics
    private JLabel totalRequestsCard;
    private JLabel pendingRequestsCard;
    private JLabel availableTeamsCard;
    private JLabel campsCapacityCard;
    private JLabel criticalInventoryCard;
    private JTextArea nextPriorityArea;

    // Request Form components
    private JTextField nameField, locationField, latField, lonField, searchField;
    private JComboBox<String> emergencyBox, priorityBox;
    private JTextArea descriptionArea;

    // Request Table components
    private DefaultTableModel tableModel;
    private JTable requestTable;
    private JComboBox<String> statusFilterBox;

    // Child Module Panels
    private RescueTeamPanel teamPanel;
    private ReliefCampPanel campPanel;
    private ResourceManagementPanel resourcePanel;

    public DisasterManagementUI() {
        setTitle("Centralized Disaster & Flood Rescue Management System");
        setSize(1220, 780);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        masterTabs = new JTabbedPane();

        teamPanel = new RescueTeamPanel();
        campPanel = new ReliefCampPanel();
        resourcePanel = new ResourceManagementPanel();

        masterTabs.addTab("📊 Operational Dashboard", createDashboard());
        masterTabs.addTab("📝 Register Rescue Request", createRequestForm());
        masterTabs.addTab("🚨 Manage Requests & Queue", createRequestTablePanel());
        masterTabs.addTab("🚤 Rescue Teams (Boat/Med/Ground)", teamPanel);
        masterTabs.addTab("🏕️ Relief Camps & Occupancy", campPanel);
        masterTabs.addTab("📦 Resources (Food/Water/Meds)", resourcePanel);

        // When switching tabs, auto-refresh relevant views
        masterTabs.addChangeListener(e -> {
            int idx = masterTabs.getSelectedIndex();
            if (idx == 0) refreshDashboard();
            else if (idx == 2) refreshRequests();
            else if (idx == 3) teamPanel.loadTeams();
            else if (idx == 4) campPanel.loadCamps();
            else if (idx == 5) {
                resourcePanel.loadCampDropdown();
                resourcePanel.loadResources();
            }
        });

        add(masterTabs);

        refreshDashboard();
        refreshRequests();
    }

    // 1. DASHBOARD
    private JPanel createDashboard() {
        // Custom background panel that renders the disaster theme image
        JPanel panel = new JPanel(new BorderLayout(15, 15)) {
            private Image bgImage;
            {
                try {
                    java.net.URL imgUrl = getClass().getResource("/dashboard_bg.jpg");
                    if (imgUrl != null) {
                        bgImage = new ImageIcon(imgUrl).getImage();
                    } else {
                        // Fallback to direct file path if running from classes dir
                        java.io.File file = new java.io.File("src/main/resources/dashboard_bg.jpg");
                        if (file.exists()) {
                            bgImage = new ImageIcon(file.getAbsolutePath()).getImage();
                        }
                    }
                } catch (Exception ignored) {}
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    // Draw image scaled to panel size
                    g2d.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                    // Add a semi-transparent light overlay for exactly 50% image visibility
                    g2d.setColor(new Color(255, 255, 255, 128));
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                    g2d.dispose();
                }
            }
        };
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));

        // Header
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        headerPanel.setOpaque(false);
        JLabel title = new JLabel("CENTRAL DISASTER & FLOOD RESCUE COMMAND", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(20, 45, 85));

        JLabel subtitle = new JLabel("Real-time Coordination: Requests, Priority Queue, Maps, Teams, Camps & Resources", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        subtitle.setForeground(new Color(50, 70, 100));
        headerPanel.add(title);
        headerPanel.add(subtitle);
        panel.add(headerPanel, BorderLayout.NORTH);

        // KPI Cards Panel
        JPanel cardsGrid = new JPanel(new GridLayout(1, 5, 12, 12));
        cardsGrid.setOpaque(false);
        totalRequestsCard = createKpiCard("Total Requests", "0", new Color(41, 128, 185));
        pendingRequestsCard = createKpiCard("Pending Critical", "0", new Color(192, 57, 43));
        availableTeamsCard = createKpiCard("Available Teams", "0", new Color(39, 174, 96));
        campsCapacityCard = createKpiCard("Camp Evacuees", "0", new Color(142, 68, 173));
        criticalInventoryCard = createKpiCard("Low Stock Alerts", "0", new Color(211, 84, 0));

        cardsGrid.add(totalRequestsCard);
        cardsGrid.add(pendingRequestsCard);
        cardsGrid.add(availableTeamsCard);
        cardsGrid.add(campsCapacityCard);
        cardsGrid.add(criticalInventoryCard);

        // Center: Next Top-Priority Queue Dispatcher Widget
        JPanel centerContainer = new JPanel(new BorderLayout(10, 10));
        centerContainer.setOpaque(false);
        centerContainer.add(cardsGrid, BorderLayout.NORTH);

        JPanel queueBox = new JPanel(new BorderLayout(10, 10));
        queueBox.setOpaque(false);
        queueBox.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(60, 100, 150), 1),
                "⚡ Immediate Priority Queue Action (Top Urgent Request to Dispatch)",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 13),
                new Color(20, 50, 90)
        ));

        nextPriorityArea = new JTextArea(8, 50);
        nextPriorityArea.setFont(new Font("Monospaced", Font.BOLD, 13));
        nextPriorityArea.setEditable(false);
        nextPriorityArea.setBackground(new Color(255, 255, 255, 220));
        nextPriorityArea.setForeground(new Color(25, 25, 25));

        JScrollPane queueScrollPane = new JScrollPane(nextPriorityArea);
        queueScrollPane.setOpaque(false);
        queueScrollPane.getViewport().setOpaque(false);
        queueBox.add(queueScrollPane, BorderLayout.CENTER);

        JPanel dispatchQuickBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        dispatchQuickBar.setOpaque(false);
        JButton openTopMapBtn = new JButton("🗺️ View Top Urgent on Map");
        JButton dispatchQuickBtn = new JButton("Go to Manage Requests & Dispatch");

        dispatchQuickBar.add(openTopMapBtn);
        dispatchQuickBar.add(dispatchQuickBtn);
        queueBox.add(dispatchQuickBar, BorderLayout.SOUTH);

        openTopMapBtn.addActionListener(e -> {
            RescueRequest top = priorityQueueEngine.peekNextHighestPriority();
            if (top != null) {
                if (top.getLatitude() != null && top.getLongitude() != null) {
                    MapService.openMapCoordinates(top.getLatitude(), top.getLongitude());
                } else {
                    MapService.openMapLocation(top.getLocation());
                }
            } else {
                JOptionPane.showMessageDialog(this, "No pending requests in the queue.");
            }
        });

        dispatchQuickBtn.addActionListener(e -> masterTabs.setSelectedIndex(2));

        centerContainer.add(queueBox, BorderLayout.CENTER);
        panel.add(centerContainer, BorderLayout.CENTER);

        // Bottom Controls
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        JButton refreshBtn = new JButton("Refresh Dashboard Metrics");
        refreshBtn.addActionListener(e -> refreshDashboard());
        footer.add(refreshBtn);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private JLabel createKpiCard(String title, String val, Color color) {
        JLabel card = new JLabel("<html><center><small>" + title + "</small><br><b>" + val + "</b></center></html>", SwingConstants.CENTER);
        card.setOpaque(true);
        card.setBackground(color);
        card.setForeground(Color.WHITE);
        card.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        card.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        return card;
    }

    private void refreshDashboard() {
        try (Connection con = DatabaseConnection.getConnection()) {
            // Total requests
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) AS total, SUM(CASE WHEN status='Pending' THEN 1 ELSE 0 END) AS pending FROM rescue_requests")) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    int pending = rs.getInt("pending");
                    totalRequestsCard.setText("<html><center><small>Total Requests</small><br><b style='font-size:22px'>" + total + "</b></center></html>");
                    pendingRequestsCard.setText("<html><center><small>Pending Rescues</small><br><b style='font-size:22px'>" + pending + "</b></center></html>");
                }
            }

            // Available Teams
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM rescue_teams WHERE availability='Available'")) {
                if (rs.next()) {
                    int avail = rs.getInt(1);
                    availableTeamsCard.setText("<html><center><small>Available Teams</small><br><b style='font-size:22px'>" + avail + "</b></center></html>");
                }
            }

            // Camp Occupancy
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(current_occupancy), 0), COALESCE(SUM(total_capacity), 0) FROM relief_camps")) {
                if (rs.next()) {
                    int occ = rs.getInt(1);
                    int cap = rs.getInt(2);
                    campsCapacityCard.setText("<html><center><small>Camp Occupancy</small><br><b style='font-size:20px'>" + occ + " / " + cap + "</b></center></html>");
                }
            }

            // Low Stock Items
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM resources WHERE quantity <= min_threshold")) {
                if (rs.next()) {
                    int low = rs.getInt(1);
                    criticalInventoryCard.setText("<html><center><small>Low Stock Alerts</small><br><b style='font-size:22px'>" + low + "</b></center></html>");
                }
            }

            // Priority Queue Peek
            priorityQueueEngine.reloadPendingFromDatabase();
            List<RescueRequest> list = priorityQueueEngine.getAllInPriorityOrder();
            if (list.isEmpty()) {
                nextPriorityArea.setText("No pending rescue requests in the Priority Queue. All clear!");
            } else {
                StringBuilder sb = new StringBuilder();
                sb.append(String.format("%-10s %-8s %-20s %-20s %-15s %s\n", "QUEUE POS", "REQ ID", "EMERGENCY TYPE", "AFFECTED PERSON", "LOCATION", "STATUS"));
                sb.append("=".repeat(85)).append("\n");
                int rank = 1;
                for (RescueRequest r : list) {
                    sb.append(String.format("#%-9d REQ-%-5d %-20s %-20s %-15s [Priority %d | %s]\n",
                            rank++, r.getRequestId(), r.getEmergencyType(), r.getPersonName(), r.getLocation(), r.getPriority(), r.getStatus()));
                }
                nextPriorityArea.setText(sb.toString());
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // 2. NEW RESCUE REQUEST FORM WITH MAP PICKER
    private JPanel createRequestForm() {
        JPanel panel = new BackgroundPanel(new GridBagLayout(), "/request_bg.jpg", 128); // 50% image visibility
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(40, 90, 150), 1),
                "Register Affected Person & Emergency Details",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 13),
                new Color(20, 50, 90)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = new JTextField(25);
        locationField = new JTextField(20);
        latField = new JTextField(9);
        lonField = new JTextField(9);

        // Location & Map buttons subpanel
        JPanel locationSubPanel = new JPanel(new BorderLayout(5, 5));
        locationSubPanel.setOpaque(false);
        locationSubPanel.add(locationField, BorderLayout.CENTER);

        JPanel mapBtnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        mapBtnBar.setOpaque(false);
        JButton openMapPickerBtn = new JButton("📍 Pick on Map");
        JButton viewCurrentLocBtn = new JButton("🗺️ Preview in Map");
        mapBtnBar.add(openMapPickerBtn);
        mapBtnBar.add(viewCurrentLocBtn);
        locationSubPanel.add(mapBtnBar, BorderLayout.EAST);

        // GPS Coordinates subpanel
        JPanel coordSubPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        coordSubPanel.setOpaque(false);
        coordSubPanel.add(new JLabel("Latitude:"));
        coordSubPanel.add(latField);
        coordSubPanel.add(new JLabel("Longitude:"));
        coordSubPanel.add(lonField);
        JButton pasteCoordBtn = new JButton("📋 Paste Coordinates");
        coordSubPanel.add(pasteCoordBtn);

        emergencyBox = new JComboBox<>(new String[]{
                "Flood Trapped (Requires Boat)",
                "Medical Emergency / Critical Injury",
                "Building Collapse / Debris Rescue",
                "Food & Water Shortage",
                "Elderly / Infant Rescue",
                "Other Urgent Assistance"
        });

        priorityBox = new JComboBox<>(new String[]{
                "1 - Critical (Immediate Threat to Life)",
                "2 - High (Injured / Rising Water)",
                "3 - Medium (Stranded Safe on Roof)",
                "4 - Low (Needs Supplies / Evacuation)",
                "5 - Non-emergency"
        });

        descriptionArea = new JTextArea(4, 25);

        addFormField(panel, gbc, 0, "Person / Family Name:", nameField);
        addFormField(panel, gbc, 1, "Location / Landmark:", locationSubPanel);
        addFormField(panel, gbc, 2, "GPS Coordinates (Optional):", coordSubPanel);
        addFormField(panel, gbc, 3, "Emergency & Medical Need:", emergencyBox);
        addFormField(panel, gbc, 4, "Priority Queue Level:", priorityBox);
        addFormField(panel, gbc, 5, "Medical Needs / Remarks:", new JScrollPane(descriptionArea));

        JButton submitButton = new JButton("Submit & Enqueue Rescue Request");
        submitButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        panel.add(submitButton, gbc);

        // Map Button Actions
        openMapPickerBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "Google Maps will open in your browser.\n1. Search or click on the exact location.\n2. Right-click on the map or pin to copy the coordinates (e.g. 9.4981, 76.3388).\n3. Use 'Paste Coordinates' or type them in.",
                    "Map Location Picker Guide",
                    JOptionPane.INFORMATION_MESSAGE);
            MapService.openGoogleMapsDefault();
        });

        viewCurrentLocBtn.addActionListener(e -> {
            String loc = locationField.getText().trim();
            String latStr = latField.getText().trim();
            String lonStr = lonField.getText().trim();

            if (!latStr.isEmpty() && !lonStr.isEmpty()) {
                try {
                    double lat = Double.parseDouble(latStr);
                    double lon = Double.parseDouble(lonStr);
                    MapService.openMapCoordinates(lat, lon);
                    return;
                } catch (NumberFormatException ignored) {}
            }

            if (!loc.isEmpty()) {
                MapService.openMapLocation(loc);
            } else {
                JOptionPane.showMessageDialog(this, "Enter a location or GPS coordinates first.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        pasteCoordBtn.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(this, "Paste copied coordinates (e.g. 9.4981, 76.3388):");
            if (input != null && input.contains(",")) {
                String[] parts = input.split(",");
                if (parts.length >= 2) {
                    latField.setText(parts[0].trim());
                    lonField.setText(parts[1].trim());
                    if (locationField.getText().trim().isEmpty()) {
                        locationField.setText("GPS (" + parts[0].trim() + ", " + parts[1].trim() + ")");
                    }
                }
            }
        });

        submitButton.addActionListener(e -> saveRequest());

        return panel;
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(20, 50, 90));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    // 3. MANAGE REQUESTS TABLE
    private JPanel createRequestTablePanel() {
        JPanel panel = new BackgroundPanel(new BorderLayout(10, 10), "/request_bg.jpg", 128); // 50% image visibility
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Table
        tableModel = new DefaultTableModel(
                new String[]{
                        "ID", "Name", "Location", "Coordinates", "Emergency Type", "Priority", "Status", "Assigned Team", "Created At"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        requestTable = new JTable(tableModel);
        requestTable.setRowHeight(25);
        requestTable.setAutoCreateRowSorter(true);
        requestTable.setBackground(new Color(255, 255, 255, 230));
        requestTable.getColumnModel().getColumn(5).setCellRenderer(new PriorityRenderer());
        requestTable.getColumnModel().getColumn(6).setCellRenderer(new StatusRenderer());

        JScrollPane scrollPane = new JScrollPane(requestTable);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Search & Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setOpaque(false);
        searchField = new JTextField(15);
        JButton searchButton = new JButton("Search");
        JButton resetButton = new JButton("Reset Search");

        statusFilterBox = new JComboBox<>(new String[]{"All Statuses", "Pending", "In Progress", "Completed"});
        statusFilterBox.addActionListener(e -> filterTableByStatus());

        JLabel sLabel = new JLabel("Search Location/Name:");
        sLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterPanel.add(sLabel);
        filterPanel.add(searchField);
        filterPanel.add(searchButton);
        filterPanel.add(resetButton);
        JLabel sfLabel = new JLabel(" | Status Filter:");
        sfLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterPanel.add(sfLabel);
        filterPanel.add(statusFilterBox);

        panel.add(filterPanel, BorderLayout.NORTH);

        // Action Toolbar
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        actionPanel.setOpaque(false);
        JButton openMapActionBtn = new JButton("🗺️ Open in Google Maps");
        JButton assignTeamButton = new JButton("🚤 Assign Rescue Team");
        JButton updateStatusButton = new JButton("Update Status");
        JButton deleteButton = new JButton("Delete Request");
        JButton refreshButton = new JButton("Refresh Table");

        actionPanel.add(openMapActionBtn);
        actionPanel.add(assignTeamButton);
        actionPanel.add(updateStatusButton);
        actionPanel.add(deleteButton);
        actionPanel.add(refreshButton);

        panel.add(actionPanel, BorderLayout.SOUTH);

        // Listeners
        searchButton.addActionListener(e -> searchRequests());
        resetButton.addActionListener(e -> {
            searchField.setText("");
            statusFilterBox.setSelectedIndex(0);
            TableRowSorter<?> sorter = (TableRowSorter<?>) requestTable.getRowSorter();
            if (sorter != null) sorter.setRowFilter(null);
        });

        openMapActionBtn.addActionListener(e -> openSelectedInMap());
        assignTeamButton.addActionListener(e -> assignTeamToRequest());
        updateStatusButton.addActionListener(e -> updateRequestStatus());
        deleteButton.addActionListener(e -> deleteRequest());
        refreshButton.addActionListener(e -> refreshRequests());

        return panel;
    }

    private void openSelectedInMap() {
        int selectedRow = requestTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a rescue request from the table first.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int modelRow = requestTable.convertRowIndexToModel(selectedRow);
        String location = (String) tableModel.getValueAt(modelRow, 2);
        String coord = (String) tableModel.getValueAt(modelRow, 3);

        if (coord != null && coord.contains(",")) {
            String[] parts = coord.split(",");
            try {
                double lat = Double.parseDouble(parts[0].trim());
                double lon = Double.parseDouble(parts[1].trim());
                MapService.openMapCoordinates(lat, lon);
                return;
            } catch (NumberFormatException ignored) {}
        }

        MapService.openMapLocation(location);
    }

    private void filterTableByStatus() {
        String selected = (String) statusFilterBox.getSelectedItem();
        TableRowSorter<DefaultTableModel> sorter = (TableRowSorter<DefaultTableModel>) requestTable.getRowSorter();
        if (sorter == null) return;

        if ("All Statuses".equals(selected)) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("^" + selected + "$", 6));
        }
    }

    private void saveRequest() {
        String name = nameField.getText().trim();
        String location = locationField.getText().trim();

        if (name.isEmpty() || location.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Person Name and Location.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Double lat = null;
        Double lon = null;
        String latStr = latField.getText().trim();
        String lonStr = lonField.getText().trim();
        if (!latStr.isEmpty() && !lonStr.isEmpty()) {
            try {
                lat = Double.parseDouble(latStr);
                lon = Double.parseDouble(lonStr);
            } catch (NumberFormatException ignored) {}
        }

        String rawPriority = (String) priorityBox.getSelectedItem();
        int priority = Integer.parseInt(rawPriority.substring(0, 1));
        String emergencyType = (String) emergencyBox.getSelectedItem();
        String desc = descriptionArea.getText().trim();

        String sql = "INSERT INTO rescue_requests (person_name, location, latitude, longitude, emergency_type, priority, description, status) VALUES (?, ?, ?, ?, ?, ?, ?, 'Pending')";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, location);
            if (lat != null) ps.setDouble(3, lat); else ps.setNull(3, Types.DOUBLE);
            if (lon != null) ps.setDouble(4, lon); else ps.setNull(4, Types.DOUBLE);
            ps.setString(5, emergencyType);
            ps.setInt(6, priority);
            ps.setString(7, desc);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Rescue Request successfully enqueued into Priority Queue with map location!");
            nameField.setText("");
            locationField.setText("");
            latField.setText("");
            lonField.setText("");
            descriptionArea.setText("");

            refreshRequests();
            refreshDashboard();
            masterTabs.setSelectedIndex(2);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshRequests() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);

        String sql = """
            SELECT r.request_id, r.person_name, r.location, r.latitude, r.longitude,
                   r.emergency_type, r.priority, r.status, r.created_at,
                   COALESCE(t.team_name, 'None Assigned') AS assigned_team
            FROM rescue_requests r
            LEFT JOIN rescue_teams t ON r.team_id = t.team_id
            ORDER BY r.priority ASC, r.created_at ASC
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                double lat = rs.getDouble("latitude");
                boolean hasLat = !rs.wasNull();
                double lon = rs.getDouble("longitude");
                boolean hasLon = !rs.wasNull();

                String coordText = (hasLat && hasLon) ? String.format(java.util.Locale.US, "%.4f, %.4f", lat, lon) : "—";

                tableModel.addRow(new Object[]{
                        rs.getInt("request_id"),
                        rs.getString("person_name"),
                        rs.getString("location"),
                        coordText,
                        rs.getString("emergency_type"),
                        rs.getInt("priority"),
                        rs.getString("status"),
                        rs.getString("assigned_team"),
                        rs.getTimestamp("created_at")
                });
            }

            priorityQueueEngine.reloadPendingFromDatabase();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchRequests() {
        String text = searchField.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter search text (Name or Location).");
            return;
        }

        TableRowSorter<DefaultTableModel> sorter = (TableRowSorter<DefaultTableModel>) requestTable.getRowSorter();
        if (sorter != null) {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text), 1, 2));
        }
    }

    private void assignTeamToRequest() {
        int selectedRow = requestTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a rescue request first.");
            return;
        }

        int modelRow = requestTable.convertRowIndexToModel(selectedRow);
        int requestId = (int) tableModel.getValueAt(modelRow, 0);
        String emergency = (String) tableModel.getValueAt(modelRow, 4);

        List<TeamSelectionItem> availableTeams = new java.util.ArrayList<>();
        String sql = "SELECT team_id, team_name, team_type, availability FROM rescue_teams WHERE availability = 'Available'";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                availableTeams.add(new TeamSelectionItem(
                        rs.getInt("team_id"),
                        rs.getString("team_name"),
                        rs.getString("team_type")
                ));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error fetching teams: " + e.getMessage());
            return;
        }

        if (availableTeams.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No rescue teams are currently available! Please add teams or free a busy team.", "Teams Unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }

        TeamSelectionItem chosenTeam = (TeamSelectionItem) JOptionPane.showInputDialog(
                this,
                "Emergency: " + emergency + "\nChoose an available rescue team to dispatch:",
                "Assign Rescue Team",
                JOptionPane.QUESTION_MESSAGE,
                null,
                availableTeams.toArray(),
                availableTeams.get(0)
        );

        if (chosenTeam == null) return;

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement updateReq = con.prepareStatement("UPDATE rescue_requests SET team_id = ?, status = 'In Progress' WHERE request_id = ?");
                 PreparedStatement updateTeam = con.prepareStatement("UPDATE rescue_teams SET availability = 'Busy' WHERE team_id = ?")) {

                updateReq.setInt(1, chosenTeam.teamId);
                updateReq.setInt(2, requestId);
                updateReq.executeUpdate();

                updateTeam.setInt(1, chosenTeam.teamId);
                updateTeam.executeUpdate();

                con.commit();
                JOptionPane.showMessageDialog(this, "Assigned " + chosenTeam.name + " (" + chosenTeam.type + ") to Request #" + requestId + "!");
                refreshRequests();
                refreshDashboard();
                teamPanel.loadTeams();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static class TeamSelectionItem {
        final int teamId;
        final String name;
        final String type;

        TeamSelectionItem(int teamId, String name, String type) {
            this.teamId = teamId;
            this.name = name;
            this.type = type;
        }

        @Override
        public String toString() {
            return name + " [" + type + "]";
        }
    }

    private void updateRequestStatus() {
        int selectedRow = requestTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a request first.");
            return;
        }

        int modelRow = requestTable.convertRowIndexToModel(selectedRow);
        int requestId = (int) tableModel.getValueAt(modelRow, 0);

        String[] statuses = {"Pending", "In Progress", "Completed"};
        String currentStatus = (String) tableModel.getValueAt(modelRow, 6);

        String newStatus = (String) JOptionPane.showInputDialog(
                this, "Select new status:", "Update Status",
                JOptionPane.QUESTION_MESSAGE, null, statuses, currentStatus
        );

        if (newStatus == null) return;

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                if ("Completed".equals(newStatus)) {
                    int assignedTeamId = 0;
                    try (PreparedStatement checkPs = con.prepareStatement("SELECT team_id FROM rescue_requests WHERE request_id = ?")) {
                        checkPs.setInt(1, requestId);
                        ResultSet rs = checkPs.executeQuery();
                        if (rs.next()) {
                            assignedTeamId = rs.getInt("team_id");
                        }
                    }
                    if (assignedTeamId > 0) {
                        try (PreparedStatement freeTeamPs = con.prepareStatement("UPDATE rescue_teams SET availability = 'Available' WHERE team_id = ?")) {
                            freeTeamPs.setInt(1, assignedTeamId);
                            freeTeamPs.executeUpdate();
                        }
                    }
                }

                try (PreparedStatement ps = con.prepareStatement("UPDATE rescue_requests SET status = ? WHERE request_id = ?")) {
                    ps.setString(1, newStatus);
                    ps.setInt(2, requestId);
                    ps.executeUpdate();
                }

                con.commit();
                JOptionPane.showMessageDialog(this, "Status updated to " + newStatus + "!");
                refreshRequests();
                refreshDashboard();
                teamPanel.loadTeams();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteRequest() {
        int selectedRow = requestTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a request first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this request?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        int modelRow = requestTable.convertRowIndexToModel(selectedRow);
        int requestId = (int) tableModel.getValueAt(modelRow, 0);

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM rescue_requests WHERE request_id = ?")) {
            ps.setInt(1, requestId);
            ps.executeUpdate();
            refreshRequests();
            refreshDashboard();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static class PriorityRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            int p = (int) value;
            if (p == 1) {
                c.setForeground(new Color(200, 0, 0));
                c.setFont(c.getFont().deriveFont(Font.BOLD));
            } else if (p == 2) {
                c.setForeground(new Color(220, 100, 0));
                c.setFont(c.getFont().deriveFont(Font.BOLD));
            } else {
                c.setForeground(Color.DARK_GRAY);
            }
            if (isSelected) c.setForeground(Color.WHITE);
            return c;
        }
    }

    static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            String status = String.valueOf(value);
            if ("Completed".equalsIgnoreCase(status)) {
                c.setForeground(new Color(0, 140, 30));
            } else if ("In Progress".equalsIgnoreCase(status)) {
                c.setForeground(new Color(30, 100, 220));
            } else {
                c.setForeground(new Color(220, 0, 0));
            }
            if (isSelected) c.setForeground(Color.WHITE);
            return c;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new DisasterManagementUI().setVisible(true);
        });
    }
}
