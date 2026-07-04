package com.womensafety.dto;

import java.time.LocalDateTime;

public class AlertResponse {
    private Long id;
    private Long userId;
    private String userFullName;
    private Double latitude;
    private Double longitude;
    private String locationLink;
    private LocalDateTime triggeredAt;
    private String status;

    public AlertResponse() {
    }

    public AlertResponse(Long id, Long userId, String userFullName, Double latitude, Double longitude,
                          String locationLink, LocalDateTime triggeredAt, String status) {
        this.id = id;
        this.userId = userId;
        this.userFullName = userFullName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.locationLink = locationLink;
        this.triggeredAt = triggeredAt;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserFullName() {
        return userFullName;
    }

    public void setUserFullName(String userFullName) {
        this.userFullName = userFullName;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getLocationLink() {
        return locationLink;
    }

    public void setLocationLink(String locationLink) {
        this.locationLink = locationLink;
    }

    public LocalDateTime getTriggeredAt() {
        return triggeredAt;
    }

    public void setTriggeredAt(LocalDateTime triggeredAt) {
        this.triggeredAt = triggeredAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
