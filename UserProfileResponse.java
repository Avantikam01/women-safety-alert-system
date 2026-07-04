package com.womensafety.dto;

import java.time.LocalDateTime;

public class UserProfileResponse {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String bloodGroup;
    private LocalDateTime createdAt;
    private int emergencyContactCount;
    private long totalAlertsSent;

    public UserProfileResponse() {
    }

    public UserProfileResponse(Long id, String fullName, String email, String phone, String bloodGroup,
                                LocalDateTime createdAt, int emergencyContactCount, long totalAlertsSent) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.bloodGroup = bloodGroup;
        this.createdAt = createdAt;
        this.emergencyContactCount = emergencyContactCount;
        this.totalAlertsSent = totalAlertsSent;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public int getEmergencyContactCount() {
        return emergencyContactCount;
    }

    public void setEmergencyContactCount(int emergencyContactCount) {
        this.emergencyContactCount = emergencyContactCount;
    }

    public long getTotalAlertsSent() {
        return totalAlertsSent;
    }

    public void setTotalAlertsSent(long totalAlertsSent) {
        this.totalAlertsSent = totalAlertsSent;
    }
}
