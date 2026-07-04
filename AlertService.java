package com.womensafety.service;

import com.womensafety.dto.AlertRequest;
import com.womensafety.dto.AlertResponse;
import com.womensafety.exception.ResourceNotFoundException;
import com.womensafety.model.Alert;
import com.womensafety.model.User;
import com.womensafety.repository.AlertRepository;
import com.womensafety.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertService {

    private final AlertRepository alertRepository;
    private final UserRepository userRepository;

    public AlertService(AlertRepository alertRepository, UserRepository userRepository) {
        this.alertRepository = alertRepository;
        this.userRepository = userRepository;
    }

    public AlertResponse triggerSos(Long userId, AlertRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Alert alert = new Alert();
        alert.setUser(user);
        alert.setLatitude(request.getLatitude());
        alert.setLongitude(request.getLongitude());
        alert.setLocationLink(buildGoogleMapsLink(request.getLatitude(), request.getLongitude()));
        alert.setStatus(Alert.AlertStatus.ACTIVE);

        Alert saved = alertRepository.save(alert);
        return toResponse(saved);
    }

    public List<AlertResponse> getHistory(Long userId) {
        return alertRepository.findByUserIdOrderByTriggeredAtDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    public List<AlertResponse> getAllAlerts() {
        return alertRepository.findAllByOrderByTriggeredAtDesc()
                .stream().map(this::toResponse).toList();
    }

    public void deleteAlert(Long alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found"));
        alertRepository.delete(alert);
    }

    private String buildGoogleMapsLink(double lat, double lng) {
        return "https://www.google.com/maps?q=" + lat + "," + lng;
    }

    private AlertResponse toResponse(Alert alert) {
        return new AlertResponse(
                alert.getId(),
                alert.getUser().getId(),
                alert.getUser().getFullName(),
                alert.getLatitude(),
                alert.getLongitude(),
                alert.getLocationLink(),
                alert.getTriggeredAt(),
                alert.getStatus().name()
        );
    }
}
