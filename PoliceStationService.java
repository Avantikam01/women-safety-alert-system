package com.womensafety.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.womensafety.dto.PoliceStationResponse;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Finds nearby police stations using the free OpenStreetMap Overpass API
 * (no API key required). Results are sorted by straight-line distance
 * (Haversine formula) from the user's current location.
 */
@Service
public class PoliceStationService {

    private static final String OVERPASS_URL = "https://overpass-api.de/api/interpreter";
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final ObjectMapper mapper = new ObjectMapper();

    public List<PoliceStationResponse> findNearby(double lat, double lng, int radiusMeters) {
        String query = String.format(
                "[out:json][timeout:15];node[\"amenity\"=\"police\"](around:%d,%f,%f);out body;",
                radiusMeters, lat, lng);

        List<PoliceStationResponse> stations = new ArrayList<>();

        try {
            String body = "data=" + URLEncoder.encode(query, StandardCharsets.UTF_8);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(OVERPASS_URL))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonNode root = mapper.readTree(response.body());
                for (JsonNode element : root.path("elements")) {
                    double stationLat = element.path("lat").asDouble();
                    double stationLng = element.path("lon").asDouble();
                    String name = element.path("tags").path("name").asText("Police Station");

                    double distance = haversine(lat, lng, stationLat, stationLng);
                    stations.add(new PoliceStationResponse(name, stationLat, stationLng, "Nearby", distance));
                }
            }
        } catch (Exception e) {
            // Overpass API may be temporarily unavailable; return empty list gracefully
            System.err.println("Failed to fetch police stations: " + e.getMessage());
        }

        stations.sort(Comparator.comparingDouble(PoliceStationResponse::getDistanceKm));
        return stations;
    }

    /** Distance between two lat/lng points in kilometers. */
    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
