package com.toursphere.booking;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class BookingDtos {

    private BookingDtos() {
    }

    public record PaymentDto(
            Long id,
            String provider,
            PaymentStatus status,
            BigDecimal amount,
            String currency,
            String providerReference,
            String message
    ) {
    }

    public record ReservationDto(
            Long id,
            ReservationType type,
            ReservationStatus status,
            String confirmationCode,
            Long businessId,
            String businessName,
            Long destinationId,
            String destinationName,
            Long guideId,
            String guideName,
            Long eventId,
            String eventName,
            Long activityId,
            String activityName,
            Long itineraryId,
            LocalDate startDate,
            LocalDate endDate,
            Integer guests,
            BigDecimal totalAmount,
            String currency,
            String notes,
            String cancellationReason,
            Instant createdAt,
            PaymentStatus paymentStatus,
            String paymentMessage,
            List<PaymentDto> payments
    ) {
    }

    public record CreateReservationRequest(
            @NotNull ReservationType type,
            Long businessId,
            Long destinationId,
            Long guideId,
            Long eventId,
            Long activityId,
            Long accommodationId,
            Long itineraryId,
            LocalDate startDate,
            LocalDate endDate,
            @NotNull @Min(1) Integer guests,
            BigDecimal totalAmount,
            String currency,
            String notes
    ) {
    }

    public record CancelRequest(String reason) {
    }

    public record BookingRequestDto(
            Long id,
            Long businessId,
            String businessName,
            String message,
            LocalDate desiredDate,
            Integer partySize,
            BigDecimal budget,
            BookingRequestStatus status,
            String responseMessage,
            Instant createdAt
    ) {
    }

    public record CreateBookingRequestRequest(
            @NotNull Long businessId,
            @NotBlank String message,
            LocalDate desiredDate,
            @Min(1) Integer partySize,
            BigDecimal budget
    ) {
    }

    public record RespondBookingRequest(
            @NotNull BookingRequestStatus status,
            String responseMessage
    ) {
    }
}
