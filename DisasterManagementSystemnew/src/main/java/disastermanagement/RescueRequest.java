package com.disastermanagement;

import java.sql.Timestamp;

public class RescueRequest implements Comparable<RescueRequest> {
    private int requestId;
    private String personName;
    private String location;
    private Double latitude;
    private Double longitude;
    private String emergencyType;
    private int priority; // 1 = Highest (Critical), 5 = Lowest
    private String description;
    private String status;
    private Timestamp createdAt;
    private Integer teamId;

    public RescueRequest(int requestId, String personName, String location, Double latitude, Double longitude,
                         String emergencyType, int priority, String description, String status, Timestamp createdAt, Integer teamId) {
        this.requestId = requestId;
        this.personName = personName;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.emergencyType = emergencyType;
        this.priority = priority;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
        this.teamId = teamId;
    }

    public int getRequestId() { return requestId; }
    public String getPersonName() { return personName; }
    public String getLocation() { return location; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public String getEmergencyType() { return emergencyType; }
    public int getPriority() { return priority; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public Timestamp getCreatedAt() { return createdAt; }
    public Integer getTeamId() { return teamId; }

    @Override
    public int compareTo(RescueRequest other) {
        int priorityComparison = Integer.compare(this.priority, other.priority);
        if (priorityComparison != 0) {
            return priorityComparison;
        }
        if (this.createdAt != null && other.createdAt != null) {
            return this.createdAt.compareTo(other.createdAt);
        }
        return Integer.compare(this.requestId, other.requestId);
    }

    @Override
    public String toString() {
        return String.format("[P%d] #%d - %s (%s at %s)", priority, requestId, emergencyType, personName, location);
    }
}
