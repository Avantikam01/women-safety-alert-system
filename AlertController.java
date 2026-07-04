package com.womensafety.controller;

import com.womensafety.dto.AlertRequest;
import com.womensafety.dto.AlertResponse;
import com.womensafety.security.AuthenticatedPrincipal;
import com.womensafety.service.AlertService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Handles the core SOS feature: triggering an emergency alert with the
 * user's GPS coordinates, and retrieving alert history for the dashboard.
 */
@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @PostMapping("/sos")
    public ResponseEntity<AlertResponse> triggerSos(@AuthenticationPrincipal AuthenticatedPrincipal principal,
                                                      @Valid @RequestBody AlertRequest request) {
        return ResponseEntity.ok(alertService.triggerSos(principal.getId(), request));
    }

    @GetMapping("/history")
    public ResponseEntity<List<AlertResponse>> getHistory(@AuthenticationPrincipal AuthenticatedPrincipal principal) {
        return ResponseEntity.ok(alertService.getHistory(principal.getId()));
    }
}
