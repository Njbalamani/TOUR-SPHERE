package com.toursphere.itinerary;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.toursphere.common.GeoUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Estimates route distance between ordered points.
 * If an OSRM base URL is configured (toursphere.routing.osrm-base-url) a real
 * driving route is requested; otherwise a great-circle estimate is returned and
 * the result is flagged as approximate.
 */
@Service
public class RoutingService {

    private final String osrmBaseUrl;
    private final ObjectMapper objectMapper;
    private final RestClient restClient = RestClient.create();

    public RoutingService(@Value("${toursphere.routing.osrm-base-url:}") String osrmBaseUrl,
                          ObjectMapper objectMapper) {
        this.osrmBaseUrl = osrmBaseUrl == null ? "" : osrmBaseUrl.trim();
        this.objectMapper = objectMapper;
    }

    public RoutingService.RouteResult route(List<double[]> points) {
        if (points == null || points.size() < 2) {
            return new RoutingService.RouteResult(0.0, true, "none");
        }
        if (!osrmBaseUrl.isEmpty()) {
            try {
                return osrmRoute(points);
            } catch (Exception ex) {
                // Fall through to approximate estimate
            }
        }
        return haversineRoute(points);
    }

    private RouteResult haversineRoute(List<double[]> points) {
        double total = 0.0;
        for (int i = 1; i < points.size(); i++) {
            total += GeoUtils.haversineKm(points.get(i - 1)[0], points.get(i - 1)[1],
                    points.get(i)[0], points.get(i)[1]);
        }
        return new RouteResult(GeoUtils.round(total, 2), true, "haversine");
    }

    private RouteResult osrmRoute(List<double[]> points) throws Exception {
        StringBuilder coords = new StringBuilder();
        for (int i = 0; i < points.size(); i++) {
            if (i > 0) {
                coords.append(';');
            }
            coords.append(points.get(i)[1]).append(',').append(points.get(i)[0]);
        }
        String url = osrmBaseUrl + "/route/v1/driving/" + coords + "?overview=false";
        String body = restClient.get().uri(url).retrieve().body(String.class);
        JsonNode root = objectMapper.readTree(body == null ? "{}" : body);
        double meters = root.path("routes").path(0).path("distance").asDouble(0.0);
        if (meters <= 0) {
            return haversineRoute(points);
        }
        return new RouteResult(GeoUtils.round(meters / 1000.0, 2), false, "osrm");
    }

    public record RouteResult(double distanceKm, boolean approximate, String provider) {
    }
}
