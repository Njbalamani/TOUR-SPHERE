package com.toursphere.analytics;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Analytics", description = "Visitor flow intelligence and sustainability analytics")
@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @Operation(summary = "Get visitor metrics for a destination and date range")
    @GetMapping("/visitors")
    public List<AnalyticsDtos.VisitorMetricDto> visitors(
            @RequestParam Long destinationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return analyticsService.visitors(destinationId, from, to);
    }

    @Operation(summary = "Destination visitor summary with trend")
    @GetMapping("/visitors/summary")
    public AnalyticsDtos.DestinationVisitorSummary visitorSummary(
            @RequestParam Long destinationId,
            @RequestParam(defaultValue = "30") int days) {
        return analyticsService.destinationSummary(destinationId, days);
    }

    @Operation(summary = "Ingest a visitor metric (declared simulated unless stated otherwise)")
    @PreAuthorize("hasAnyRole('DESTINATION_MANAGER','TOURISM_AUTHORITY','ADMIN')")
    @PostMapping("/visitors")
    public ResponseEntity<AnalyticsDtos.VisitorMetricDto> ingestVisitor(
            @Valid @RequestBody AnalyticsDtos.IngestVisitorMetricRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(analyticsService.ingestVisitorMetric(request));
    }

    @Operation(summary = "Destination capacity and crowding indicators")
    @GetMapping("/capacity")
    public List<AnalyticsDtos.CapacityDto> capacities() {
        return analyticsService.capacities();
    }

    @Operation(summary = "Latest sustainability indicators per destination")
    @GetMapping("/sustainability")
    public List<AnalyticsDtos.SustainabilityDto> sustainability() {
        return analyticsService.sustainabilityLatest();
    }

    @Operation(summary = "Sustainability history for a destination")
    @GetMapping("/sustainability/history")
    public List<AnalyticsDtos.SustainabilityDto> sustainabilityHistory(@RequestParam Long destinationId) {
        return analyticsService.sustainabilityHistory(destinationId);
    }

    @Operation(summary = "Ingest sustainability indicators (estimated unless stated otherwise)")
    @PreAuthorize("hasAnyRole('DESTINATION_MANAGER','TOURISM_AUTHORITY','ADMIN')")
    @PostMapping("/sustainability")
    public ResponseEntity<AnalyticsDtos.SustainabilityDto> ingestSustainability(
            @Valid @RequestBody AnalyticsDtos.IngestSustainabilityRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(analyticsService.ingestSustainability(request));
    }
}
