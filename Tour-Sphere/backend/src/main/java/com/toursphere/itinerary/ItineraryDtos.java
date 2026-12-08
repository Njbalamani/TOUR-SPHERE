package com.toursphere.itinerary;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public final class ItineraryDtos {

    private ItineraryDtos() {
    }

    public record ItemDto(
            Long id,
            Integer dayNumber,
            LocalTime startTime,
            LocalTime endTime,
            ItineraryItemType type,
            Long refId,
            String title,
            String notes,
            Double latitude,
            Double longitude,
            BigDecimal estimatedCost,
            Double travelDistanceKm,
            Integer sortOrder
    ) {
    }

    public record ItinerarySummary(
            Long id,
            String title,
            String destinationName,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal totalBudget,
            Double estimatedDistanceKm,
            boolean distanceApproximate,
            boolean shared,
            ItineraryStatus status,
            int itemCount
    ) {
    }

    public record ItineraryDetail(
            ItinerarySummary summary,
            Long destinationId,
            String notes,
            String shareToken,
            List<ItemDto> items
    ) {
    }

    public record CreateItineraryRequest(
            @NotBlank String title,
            Long destinationId,
            LocalDate startDate,
            LocalDate endDate,
            String notes
    ) {
    }

    public record AddItemRequest(
            @NotNull Integer dayNumber,
            LocalTime startTime,
            LocalTime endTime,
            @NotNull ItineraryItemType type,
            Long refId,
            @NotBlank String title,
            String notes,
            Double latitude,
            Double longitude,
            BigDecimal estimatedCost
    ) {
    }

    public record ShareResponse(Long itineraryId, boolean shared, String shareToken) {
    }

    public record RoutingInfo(double distanceKm, boolean approximate, String provider) {
    }

    public record GenerateItineraryRequest(
            @NotBlank String title,
            @NotNull Long destinationId,
            LocalDate startDate,
            Integer days,
            Integer travelers,
            java.math.BigDecimal budget,
            List<String> interests,
            List<String> preferredActivities,
            String pace
    ) {
    }

    public record GeneratedItineraryResponse(
            ItinerarySummary summary,
            Long itineraryId,
            List<String> explanations
    ) {
    }
}
