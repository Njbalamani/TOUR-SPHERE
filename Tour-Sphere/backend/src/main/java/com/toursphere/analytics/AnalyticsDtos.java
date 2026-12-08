package com.toursphere.analytics;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class AnalyticsDtos {

    private AnalyticsDtos() {
    }

    public record VisitorMetricDto(
            Long id,
            Long destinationId,
            String destinationName,
            LocalDate metricDate,
            Integer visitorCount,
            boolean simulated,
            String source,
            Double occupancyEstimate
    ) {
    }

    public record IngestVisitorMetricRequest(
            @NotNull Long destinationId,
            @NotNull LocalDate metricDate,
            @NotNull @Min(0) Integer visitorCount,
            Boolean simulated,
            @Size(max = 120) String source,
            Double occupancyEstimate
    ) {
    }

    public record TrendPoint(LocalDate date, int visitors, boolean simulated) {
    }

    public record CapacityDto(
            Long destinationId,
            String destinationName,
            Integer dailyCapacity,
            Integer currentOccupancy,
            double utilizationPct,
            CrowdingLevel crowdingLevel,
            Integer thresholdPct,
            boolean alert,
            Instant updatedAt
    ) {
    }

    public record SustainabilityDto(
            Long id,
            Long destinationId,
            String destinationName,
            LocalDate metricDate,
            Double visitorDistributionIndex,
            Double capacityUtilizationPct,
            Double seasonalPressureIndex,
            Double publicFacilityUtilizationPct,
            Double localBusinessParticipationPct,
            boolean estimated,
            String notes
    ) {
    }

    public record IngestSustainabilityRequest(
            @NotNull Long destinationId,
            @NotNull LocalDate metricDate,
            Double visitorDistributionIndex,
            Double capacityUtilizationPct,
            Double seasonalPressureIndex,
            Double publicFacilityUtilizationPct,
            Double localBusinessParticipationPct,
            Boolean estimated,
            @Size(max = 500) String notes
    ) {
    }

    public record DestinationVisitorSummary(
            Long destinationId,
            String destinationName,
            long totalVisitors,
            List<TrendPoint> trend
    ) {
    }
}
