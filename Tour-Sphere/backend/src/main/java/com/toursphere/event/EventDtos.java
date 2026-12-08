package com.toursphere.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public final class EventDtos {

    private EventDtos() {
    }

    public record EventDto(
            Long id,
            String name,
            String description,
            Long destinationId,
            String destinationName,
            Long organizerId,
            String venueName,
            Double latitude,
            Double longitude,
            LocalDate startDate,
            LocalDate endDate,
            LocalTime startTime,
            LocalTime endTime,
            Integer capacity,
            Integer bookedCount,
            Integer availableSeats,
            BigDecimal ticketPrice,
            String currency,
            String category,
            EventStatus status,
            String heroImageUrl
    ) {
    }

    public record CreateEventRequest(
            @NotBlank String name,
            String description,
            Long destinationId,
            Long organizerId,
            String venueName,
            Double latitude,
            Double longitude,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate,
            LocalTime startTime,
            LocalTime endTime,
            Integer capacity,
            BigDecimal ticketPrice,
            String currency,
            String category,
            String heroImageUrl,
            Boolean publish
    ) {
    }
}
