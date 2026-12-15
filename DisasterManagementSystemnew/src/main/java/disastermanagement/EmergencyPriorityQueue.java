package com.disastermanagement;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

public class EmergencyPriorityQueue {

    private final PriorityQueue<RescueRequest> queue;

    public EmergencyPriorityQueue() {
        this.queue = new PriorityQueue<>();
    }

    public synchronized void reloadPendingFromDatabase() {
        queue.clear();
        String sql = "SELECT request_id, person_name, location, latitude, longitude, emergency_type, priority, description, status, created_at, team_id " +
                     "FROM rescue_requests WHERE status IN ('Pending', 'In Progress') ORDER BY priority ASC, created_at ASC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int teamId = rs.getInt("team_id");
                Integer boxedTeamId = rs.wasNull() ? null : teamId;

                double lat = rs.getDouble("latitude");
                Double boxedLat = rs.wasNull() ? null : lat;

                double lon = rs.getDouble("longitude");
                Double boxedLon = rs.wasNull() ? null : lon;

                RescueRequest req = new RescueRequest(
                        rs.getInt("request_id"),
                        rs.getString("person_name"),
                        rs.getString("location"),
                        boxedLat,
                        boxedLon,
                        rs.getString("emergency_type"),
                        rs.getInt("priority"),
                        rs.getString("description"),
                        rs.getString("status"),
                        rs.getTimestamp("created_at"),
                        boxedTeamId
                );
                queue.offer(req);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public synchronized RescueRequest peekNextHighestPriority() {
        return queue.peek();
    }

    public synchronized List<RescueRequest> getAllInPriorityOrder() {
        List<RescueRequest> sortedList = new ArrayList<>(queue);
        sortedList.sort(null);
        return sortedList;
    }

    public synchronized int size() {
        return queue.size();
    }
}
