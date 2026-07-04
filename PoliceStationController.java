package com.womensafety.controller;

import com.womensafety.dto.PoliceStationResponse;
import com.womensafety.service.PoliceStationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Public endpoint that returns nearby police stations using the
 * OpenStreetMap Overpass API, given the user's current coordinates.
 */
@RestController
@RequestMapping("/api/police-stations")
public class PoliceStationController {

    private final PoliceStationService policeStationService;

    public PoliceStationController(PoliceStationService policeStationService) {
        this.policeStationService = policeStationService;
    }

    @GetMapping
    public ResponseEntity<List<PoliceStationResponse>> getNearby(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "5000") int radius) {
        return ResponseEntity.ok(policeStationService.findNearby(lat, lng, radius));
    }
}
